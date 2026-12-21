from pathlib import Path
s=(Path(__file__).resolve().parents[1] / 'app/src/main/java/org/minimalclock/app/Live.java').read_text()
core=s[s.index(' static long duration'):s.index(' static String label')]+s[s.index(' static synchronized'):s.index(' public void onReceive')]
core=core.replace('Context c','Object c').replace('SharedPreferences p=prefs(c);','').replace('p.getString("data",json)','store==null?json:store').replace('p.edit().putString("data",out).apply();','store=out;').replace('android.util.Log.e("MinimalClock","Timer update",e);return "";','throw new RuntimeException(e);').replace('System.currentTimeMillis()','clock')
Path("Check.java").write_text('''import org.json.*; import java.util.*;
class Check{
 static String store; static long clock=1700000000000L; static int alerts;
 static void publish(Object c,int j,JSONObject d,JSONObject t,boolean done){if(done)alerts++;}
 static JSONObject step(String op,int j){return new JSONObject(update(null,op,j,store));}
 static JSONObject t(int j){return new JSONObject(store).getJSONArray("t").getJSONObject(j);}
'''+core+'''
 public static void main(String[] args){
 update(null,"init",0,"{t:[null,{},{},{}],history:{},study:25,rest:5,count:10,sound:true}");
 step("start",1);step("start",2);step("start",3);clock+=10000;step("pause",1);assert t(1).getLong("used")==10000;
 clock+=590000;step("due",3);assert t(3).getBoolean("done")&&alerts==1;
 step("stop",2);assert t(2).length()==0;step("resume",1);clock+=1490000;
 JSONObject d=step("due",1);assert t(1).getBoolean("rest")&&alerts==2;
 assert d.getJSONObject("history").toString().contains(":25");
 step("due",1);assert alerts==2;step("start",1);clock+=300000;step("due",1);assert !t(1).getBoolean("rest")&&alerts==3;
 step("reset",1);assert t(1).length()==0;
 System.out.println("Timer transitions and history passed");
 }
}''')
