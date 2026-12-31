package com.antutu.ABenchMark;

import android.app.*;
import android.content.*;
import android.os.*;

public class EngineService extends Service {
    public static final String ACTION_START="com.antutu.ABenchMark.START";
    private static final int NOTIFICATION_ID=41;
    @Override public void onCreate() { super.onCreate(); createChannel(); }
    private void createChannel() {
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("perfspoof_session","Gaming session",NotificationManager.IMPORTANCE_LOW));
    }
    private Notification notification() {
        Intent stop=new Intent(this,EngineService.class).setAction("STOP");
        PendingIntent pi=PendingIntent.getService(this,1,stop,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this,"perfspoof_session")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("Perfspoof session active")
            .setContentText("Background session is running. OEM boost is not verified.")
            .setOngoing(true)
            .addAction(new Notification.Action.Builder(null,"Stop",pi).build())
            .build();
    }
    @Override public int onStartCommand(Intent intent,int flags,int startId) {
        if(intent!=null && "STOP".equals(intent.getAction())) { stopSelf(); return START_NOT_STICKY; }
        startForeground(NOTIFICATION_ID,notification());
        getSharedPreferences("session",0).edit().putBoolean("running",true).apply();
        return START_STICKY;
    }
    @Override public void onTaskRemoved(Intent rootIntent) { /* Service intentionally outlives the activity task. */ super.onTaskRemoved(rootIntent); }
    @Override public void onDestroy() { getSharedPreferences("session",0).edit().putBoolean("running",false).apply(); super.onDestroy(); }
    @Override public IBinder onBind(Intent intent) { return null; }
}
