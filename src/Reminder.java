package com.deathhound.garage;
import android.app.*;
import android.content.*;
import org.json.*;
import java.time.*;
public class Reminder extends BroadcastReceiver {
 static void schedule(Context c){
  AlarmManager a=c.getSystemService(AlarmManager.class);
  PendingIntent p=PendingIntent.getBroadcast(c,0,new Intent(c,Reminder.class),PendingIntent.FLAG_IMMUTABLE);
  ZonedDateTime now=ZonedDateTime.now(),next=now.toLocalDate().atTime(9,0).atZone(now.getZone());
  if(!next.isAfter(now))next=next.plusDays(1);
  a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.toInstant().toEpochMilli(),p);
 }
 public void onReceive(Context c,Intent i){
  schedule(c);
  NotificationManager n=c.getSystemService(NotificationManager.class);
  if(!n.areNotificationsEnabled())return;
  n.createNotificationChannel(new NotificationChannel("due","Garage reminders",3));
  try{
   JSONObject root=new JSONObject(c.getSharedPreferences("garage",0).getString("data","{}"));
   JSONArray cars=root.optJSONArray("cars");
   if(cars==null)cars=new JSONArray().put(root);
   for(int j=0;j<cars.length();j++){
    JSONObject d=cars.getJSONObject(j);
   for(String key:new String[]{"rego","service"}){
    String date=d.optString(key);
    if(date.isEmpty())continue;
    long days=LocalDate.parse(date).toEpochDay()-LocalDate.now().toEpochDay();
    if(days==30||days==7||days==1||days==0){
     PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,Main.class),PendingIntent.FLAG_IMMUTABLE);
     n.notify("car-"+j,key.hashCode(),new Notification.Builder(c,"due").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(d.optString("car")).setContentText((key.equals("rego")?"Rego":"Service")+" due "+(days==0?"today":days==1?"tomorrow":"in "+days+" days")).setContentIntent(open).setAutoCancel(true).build());
    }
   }
   }
  }catch(Exception ignored){}
 }
}
