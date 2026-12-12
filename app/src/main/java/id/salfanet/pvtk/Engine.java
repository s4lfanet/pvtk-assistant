package id.salfanet.pvtk;
import java.util.*;
public final class Engine {
 public enum Phase { IDLE, ACCEPT, NAVIGATE, BATTLE, SUBMIT, STOPPED }
 public record Quest(String name,int target) { public Quest { if(target<1) throw new IllegalArgumentException(); } }
 public interface Adapter { boolean connected(); boolean manual(); int hp(); int mp(); int bag(); int capacity(); long exp(); long copper(); int progress(); boolean accept(Quest q); boolean navigate(); boolean battle(); boolean submit(); void cancel(); }
 public final Adapter game; public Phase phase=Phase.IDLE; public boolean running=false; public String reason="Ready"; public Quest current; public int completed; public final Deque<Quest> queue=new ArrayDeque<>(); public final Deque<String> log=new ArrayDeque<>(); private long started,lastProgress,baseExp,baseCopper,ended; private boolean session; private int lastKills; private long finalExp,finalCopper,lastTick; public long timeout=30000;
 public Engine(Adapter game){this.game=game;}
 public void add(Quest q){queue.add(q); note("Queued: "+q.name());}
 public void start(long now){if(running)return; if(queue.isEmpty() && current==null){reason="Queue empty";note(reason);return;} if(!game.connected()){stop("Lab offline: reset test faults",now);return;}if(game.manual()){stop("Lab manual flag enabled",now);return;}if(game.hp()<=0){stop("Lab HP depleted",now);return;}if(game.bag()>=game.capacity()){stop("Lab bag full",now);return;} running=true; session=true; ended=0; started=lastProgress=lastTick=now; baseExp=game.exp();baseCopper=game.copper(); phase=current==null?Phase.IDLE:Phase.ACCEPT;reason="Running";note(reason);}
 public void stop(String why){stop(why,lastTick); } public void stop(String why,long now){if(running){ended=now;finalExp=game.exp();finalCopper=game.copper();}running=false;game.cancel();if(current!=null){queue.addFirst(current);current=null;}phase=Phase.STOPPED;reason=why;note(why);}
 public void note(String s){log.addFirst(s);while(log.size()>40)log.removeLast();}
 private void next(Phase p,long now){phase=p;lastProgress=now;note(p.name());}
 public void tick(long now){if(!running)return; lastTick=now; if(!game.connected()){stop("Disconnected",now);return;}if(game.manual()){stop("Manual control",now);return;}if(game.hp()<=0||game.bag()>=game.capacity()){stop("HP depleted / bag full",now);return;}if(now-lastProgress>=timeout){stop("Quest stalled (timeout)",now);return;}
 switch(phase){case IDLE: current=queue.poll();if(current==null){stop("Queue complete",now);return;}next(Phase.ACCEPT,now);break;case ACCEPT:if(game.accept(current)){lastKills=game.progress();next(Phase.NAVIGATE,now);}break;case NAVIGATE:if(game.navigate())next(Phase.BATTLE,now);break;case BATTLE: boolean done=game.battle();int p=game.progress();if(p>lastKills){lastKills=p;lastProgress=now;}if(done&&p>=current.target())next(Phase.SUBMIT,now);break;case SUBMIT:if(game.submit()){completed++;note("Completed: "+current.name());current=null;next(Phase.IDLE,now);}break;default:break;}}
 public double expRate(long now){return !session?0:((running?game.exp():finalExp)-baseExp)*60000.0/Math.max(1000,(ended==0?now:ended)-started);}
 public double copperRate(long now){return !session?0:((running?game.copper():finalCopper)-baseCopper)*60000.0/Math.max(1000,(ended==0?now:ended)-started);}
}
