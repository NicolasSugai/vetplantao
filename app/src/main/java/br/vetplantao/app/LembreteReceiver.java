package br.vetplantao.app;
import android.app.*;import android.content.*;import android.os.Build;
public class LembreteReceiver extends BroadcastReceiver{
 public void onReceive(Context c,Intent i){
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(
   new NotificationChannel("meds","Medicações",NotificationManager.IMPORTANCE_HIGH));
  PendingIntent pi=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),
   PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(c,"meds")
   .setSmallIcon(android.R.drawable.ic_dialog_info)
   .setContentTitle(i.getStringExtra("titulo")).setContentText(i.getStringExtra("texto"))
   .setContentIntent(pi).setAutoCancel(true).build();
  nm.notify((int)(System.currentTimeMillis()%100000),n);}}
