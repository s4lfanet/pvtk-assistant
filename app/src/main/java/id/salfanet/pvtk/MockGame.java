package id.salfanet.pvtk;
public final class MockGame implements Engine.Adapter {
 public boolean online=true,manual=false,stalled=false; private int hp=1547,mp=1375,bag=20,kills,walk; private long exp=0,copper=145137; private Engine.Quest quest;
 public boolean connected(){return online;}public boolean manual(){return manual;}public int hp(){return hp;}public int mp(){return mp;}public int bag(){return bag;}public int capacity(){return 60;}public long exp(){return exp;}public long copper(){return copper;}public int progress(){return kills;}
 public boolean accept(Engine.Quest q){if(stalled)return false;quest=q;kills=walk=0;return true;}public boolean navigate(){return !stalled&&++walk>=3;}public boolean battle(){if(stalled||quest==null)return false;if(kills<quest.target()){kills++;hp=Math.max(0,hp-12);mp=Math.max(0,mp-8);exp+=120;copper+=45;bag++;}return kills>=quest.target();}public boolean submit(){if(stalled||quest==null||kills<quest.target())return false;exp+=500;copper+=250;quest=null;return true;}public void cancel(){quest=null;}
}
