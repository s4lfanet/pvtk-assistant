import id.salfanet.pvtk.PresenceDisplay;
public class PresenceTest {
 static void check(boolean v,String label){if(!v)throw new AssertionError(label);System.out.println("PASS: "+label);}
 public static void main(String[] args){
  PresenceDisplay d=new PresenceDisplay();
  check(d.update("DETECTED / FOREGROUND",1000).equals("DETECTED / FOREGROUND"),"active confirmed");
  check(d.update("UNKNOWN",2000).startsWith("RECHECKING"),"temporary focus loss clearly labeled");
  check(d.update("DETECTED / FOREGROUND",4000).equals("DETECTED / FOREGROUND"),"recovery");
  d.update("NOT IN FOREGROUND",6000);
  check(d.update("NOT IN FOREGROUND",12000).equals("NOT IN FOREGROUND"),"sustained background confirmed");
  d.update("DETECTED / FOREGROUND",14000);
  check(d.update("SCREEN OFF",15000).equals("SCREEN OFF"),"screen off immediate");
  check(d.update("USAGE ACCESS REQUIRED",16000).equals("USAGE ACCESS REQUIRED"),"permission loss immediate");
 }
}
