package org.minimalclock.app;
import android.app.*;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.content.*;
import android.media.*;
public class Main extends Activity {
 WebView w;
 volatile int jump;
 void route(Intent i){if("clock.open".equals(i.getAction())){int n=i.getIntExtra("timer",0);if(n>0&&n<=3)jump=n;}}
 protected void onNewIntent(Intent i){super.onNewIntent(i);route(i);}
 void ask(){
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&!Live.prefs(this).getBoolean("asked",false)){
   Live.prefs(this).edit().putBoolean("asked",true).apply();
   requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},13);
  }
 }
 public void onRequestPermissionsResult(int code,String[] keys,int[] granted){
  super.onRequestPermissionsResult(code,keys,granted);
  if(code==13)Live.update(this,"refresh",0,"{}");
 }
 protected void onResume(){super.onResume();if(Live.prefs(this).contains("data"))Live.update(this,"refresh",0,"{}");}
 
 ToneGenerator tone;
 void full(){
  getWindow().getDecorView().setSystemUiVisibility(5894);
 }
 public void onWindowFocusChanged(boolean b){super.onWindowFocusChanged(b);if(b)full();}
 public void onCreate(Bundle state){
  super.onCreate(state);full();Live.channels(this);route(getIntent());
  w=new WebView(this); w.setBackgroundColor(0xff000000);setContentView(w);
  WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);
  s.setAllowFileAccess(false);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);s.setBlockNetworkLoads(true);
  w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
  w.addJavascriptInterface(new Object(){
   @JavascriptInterface public String timers(String op,int j,String json){
    String result=Live.update(Main.this,op,j,json);
    if(op.equals("start"))runOnUiThread(()->ask());
    return result;
   }
   @JavascriptInterface public String latest(){return Live.prefs(Main.this).getString("data","");}
   @JavascriptInterface public int target(){int n=jump;jump=0;return n;}
   @JavascriptInterface public String status(){
    NotificationManager n=Live.nm(Main.this);
    if(!n.areNotificationsEnabled()||n.getNotificationChannel(Live.RUN).getImportance()==0)return "通知未开启";
    if(Build.VERSION.SDK_INT>=36&&n.canPostPromotedNotifications())return "实时通知已允许";
    return "普通计时通知";
   }
   @JavascriptInterface public void preferences(){runOnUiThread(()->{
    Intent i=new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName());
    try{startActivity(i);}catch(Exception ignored){}
   });}
   @JavascriptInterface public void awake(boolean b){runOnUiThread(()->w.setKeepScreenOn(b));}
   @JavascriptInterface public void ring(){runOnUiThread(()->{try{if(tone==null)tone=new ToneGenerator(AudioManager.STREAM_MUSIC,80);tone.startTone(ToneGenerator.TONE_PROP_ACK,650);}catch(Exception ignored){}});}
  },"Pad");
  w.loadUrl("file:///android_asset/index.html");
 }
 public void onBackPressed(){w.evaluateJavascript("back()",v->{if(!"true".equals(v))moveTaskToBack(true);});}
 protected void onDestroy(){if(tone!=null)tone.release();w.destroy();super.onDestroy();}
}
