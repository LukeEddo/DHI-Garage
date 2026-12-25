package com.deathhound.garage;
import android.app.*;
import android.os.*;
import android.webkit.*;
import android.content.*;
public class Main extends Activity {
 WebView w;
 ValueCallback<android.net.Uri[]> chooser;
 public void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);
  if(code!=73||chooser==null)return;
  ValueCallback<android.net.Uri[]> callback=chooser;
  chooser=null;
  android.net.Uri uri=result==RESULT_OK && data!=null?data.getData():null;
  callback.onReceiveValue(uri!=null && "content".equals(uri.getScheme())?new android.net.Uri[]{uri}:null);
 }
 protected void onDestroy(){
  if(chooser!=null){chooser.onReceiveValue(null);chooser=null;}
  super.onDestroy();
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  w=new WebView(this);
  w.setBackgroundColor(0xff101215);
  android.widget.FrameLayout root=new android.widget.FrameLayout(this); root.addView(w); root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});
  setContentView(root);
  w.getSettings().setJavaScriptEnabled(true);
  w.getSettings().setAllowFileAccess(false);
  w.getSettings().setAllowContentAccess(true);
  w.setWebChromeClient(new WebChromeClient(){
   public boolean onShowFileChooser(WebView view,ValueCallback<android.net.Uri[]> cb,FileChooserParams params){
    if(chooser!=null)chooser.onReceiveValue(null);
    chooser=cb;
    Intent pick=new Intent(Build.VERSION.SDK_INT>=33?"android.provider.action.PICK_IMAGES":Intent.ACTION_GET_CONTENT).setType("image/*");
    try{startActivityForResult(pick,73);}
    catch(ActivityNotFoundException e){
     try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),73);}
     catch(ActivityNotFoundException ex){chooser=null;cb.onReceiveValue(null);android.widget.Toast.makeText(Main.this,"No image picker available",1).show();}
    }
    return true;
   }
  });
  w.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
  w.addJavascriptInterface(new Bridge(),"Garage");
  w.loadUrl("file:///android_asset/index.html");
  Reminder.schedule(this);
 }
 public void onResume(){super.onResume(); w.evaluateJavascript("window.refresh && refresh()",null);}
 public void onBackPressed(){w.evaluateJavascript("window.dismiss && dismiss()",r->{if(!"true".equals(r))finish();});}
 public class Bridge {
  @JavascriptInterface public String read(){return getSharedPreferences("garage",0).getString("data","");}
  @JavascriptInterface public boolean save(String data){
   boolean ok=getSharedPreferences("garage",0).edit().putString("data",data).commit();
   if(ok)runOnUiThread(()->Reminder.schedule(Main.this));
   return ok;
  }
  @JavascriptInterface public boolean enabled(){return getSystemService(NotificationManager.class).areNotificationsEnabled();}
  @JavascriptInterface public void alerts(){runOnUiThread(()->{
   if(Build.VERSION.SDK_INT>=33 && !getPreferences(0).getBoolean("asked",false)){
    getPreferences(0).edit().putBoolean("asked",true).apply();
    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
   }else startActivity(new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE",getPackageName()));
  });}
 }
 public void onRequestPermissionsResult(int c,String[] p,int[] g){w.evaluateJavascript("refresh()",null);}
}
