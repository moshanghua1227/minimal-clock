package org.minimalclock.app;
import android.app.*;
import android.content.*;
import android.os.*;
import org.json.*;
import java.util.*;
public class Live extends BroadcastReceiver {
 static final String RUN="timer", END="complete", QUIET="silent";
 static final int FLAGS=PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT;
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("live13",0);}
 static NotificationManager nm(Context c){return c.getSystemService(NotificationManager.class);}
 static void channels(Context c){
  for(String id:new String[]{RUN,END,QUIET}){
   NotificationChannel ch=new NotificationChannel(id,id.equals(RUN)?"实时计时":id.equals(END)?"计时完成":"静默完成",id.equals(END)?4:3);
   if(!id.equals(END)){ch.setSound(null,null);ch.enableVibration(false);}
   ch.setShowBadge(false);nm(c).createNotificationChannel(ch);
  }
 }
 static PendingIntent action(Context c,int j,String op){
  return PendingIntent.getBroadcast(c,j,new Intent(c,Live.class).setAction(op).putExtra("timer",j),FLAGS);
 }
 static long duration(JSONObject data,int j,JSONObject t){return j==2?0:60000L*data.optInt(j==3?"count":t.optBoolean("rest")?"rest":"study",10);}
 static String label(int j,JSONObject t){return j==1?(t.optBoolean("rest")?"休息":"专注"):j==2?"正计时":"倒计时";}
 static void publish(Context c,int j,JSONObject data,JSONObject t,boolean done){
  long start=t.optLong("start"),used=t.optLong("used"),len=duration(data,j,t),at=start-used+len;
  boolean running=start>0;
  AlarmManager am=c.getSystemService(AlarmManager.class);
  if(j!=2){
   PendingIntent pi=action(c,j,"due");am.cancel(pi);
   if(running&&!done){
    try{am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);}
    catch(SecurityException e){am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);}
   }
  }
  NotificationManager manager=nm(c);
  int id=100+j;
  if(done||(!running&&used==0))manager.cancel(id);
  if(!done)manager.cancel(200+j);
  if(!manager.areNotificationsEnabled()||(!done&&!running&&used==0))return;
  String title=label(j,t);
  PendingIntent open=PendingIntent.getActivity(c,j,new Intent(c,Main.class).setAction("clock.open").putExtra("timer",j).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),FLAGS);
  Notification.Builder b=new Notification.Builder(c,done?(data.optBoolean("sound",true)?END:QUIET):RUN)
   .setSmallIcon(c.getResources().getIdentifier("timer","drawable",c.getPackageName()))
   .setContentIntent(open).setVisibility(Notification.VISIBILITY_PUBLIC).setCategory(Notification.CATEGORY_STOPWATCH)
   .setContentTitle(title+(done?"已完成":running?"进行中":"已暂停"));
  if(done){b.setAutoCancel(true).setContentText(j==1&&!t.optBoolean("rest")?"这一轮结束了，休息一下吧":"点击返回极简时钟");}
  else{
   b.setOnlyAlertOnce(true).setOngoing(running)
    .addAction(new Notification.Action.Builder(null,running?"暂停":"继续",action(c,j,running?"pause":"resume")).build())
    .addAction(new Notification.Action.Builder(null,"结束",action(c,j,"stop")).build());
   if(running){
    b.setWhen(at).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(j!=2)
     .setContentText(j==2?"已用时间":"剩余时间");
    if(Build.VERSION.SDK_INT>=36){
     Bundle extras=new Bundle();extras.putBoolean("android.requestPromotedOngoing",true);b.addExtras(extras);
    }
   }else{
    long v=j==2?used/1000:Math.max(0,(len-used+999)/1000);
    b.setShowWhen(false).setContentText(String.format(Locale.ROOT,"%s %02d:%02d",j==2?"已用":"剩余",v/60,v%60));
   }
  }
  try{manager.notify(done?200+j:id,b.build());}catch(SecurityException ignored){}
 }
 static synchronized String update(Context c,String op,int j,String json){
  SharedPreferences p=prefs(c);
  try{
   JSONObject data=new JSONObject(p.getString("data",json));
   JSONArray timers=data.getJSONArray("t");
   if(op.equals("settings")||op.equals("reset")){
    JSONObject cfg=new JSONObject(json);
    for(String k:new String[]{"sound","count","study","rest"})data.put(k,cfg.get(k));
   }
   long now=System.currentTimeMillis();
   for(int i=1;i<=3;i++){
    JSONObject t=timers.getJSONObject(i);
    long start=t.optLong("start"),used=t.optLong("used"),len=duration(data,i,t);
    if(start>0&&i!=2&&now>=start+len-used&&!(i==j&&op.equals("reset"))){
     if(i==1&&!t.optBoolean("rest")){
      String day=new java.text.SimpleDateFormat("yyyy-M-d",Locale.US).format(new Date(start+len-used));
      JSONObject h=data.getJSONObject("history");h.put(day,h.optInt(day)+data.getInt("study"));
     }
     timers.put(i,new JSONObject().put("rest",i==1&&!t.optBoolean("rest")).put("done",true));
     publish(c,i,data,t,true);continue;
    }
    if(i==j){
     if(op.equals("reset")||op.equals("stop"))timers.put(i,t=new JSONObject());
     else if(op.equals("pause")&&start>0)t.put("used",Math.max(1,used+now-start)).put("start",0);
     else if(op.equals("resume")&&start==0&&!t.optBoolean("done"))t.put("start",now);
     else if(op.equals("start")&&start==0)t.put("done",false).put("start",now);
     else if(!op.equals("due"))continue;
    }else if(!op.equals("init")&&!op.equals("refresh")||start==0&&used==0)continue;
    publish(c,i,data,t,false);
   }
   String out=data.toString();p.edit().putString("data",out).apply();return out;
  }catch(Exception e){android.util.Log.e("MinimalClock","Timer update",e);return "";}
 }
 public void onReceive(Context c,Intent i){int j=i.getIntExtra("timer",0);if(j>=1&&j<=3)update(c,i.getAction(),j,"{}");}
}
