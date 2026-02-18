package com.lbw.syncphotocontacts;

import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.Date;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.PowerManager;
import android.app.KeyguardManager.*;
import android.widget.Toast;
import java.sql.*;
import android.app.*;
import android.os.Build;

import android.app.Notification;
import android.app.NotificationManager;

import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.lbw.syncphotocontacts.MacrosActivity;

public class AlarmReceiver extends BroadcastReceiver {
	
	//private NotificationManager mNotificationManager;
	//private Notification mNotification;
	
	final public static String EXTRA_NAME = "com.lbw.syncphotocontacts.AlarmReceiver";
	public static final String ACTION_ALARMINTENTSERVICE = "com.lbw.syncphotocontacts.AlarmReceiver.RESPONSE";
	public static final String EXTRA_KEY_OUT = "FILENAME";
	
	@Override
	public void onReceive(Context context, Intent intent) {
		PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
		PowerManager.WakeLock wl = pm.newWakeLock((PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.FULL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP), EXTRA_NAME);
		wl.acquire();

		KeyguardManager keyguardManager = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
		KeyguardLock keyguardLock = keyguardManager.newKeyguardLock("TAG");
		keyguardLock.disableKeyguard();
		
		Bundle extras = intent.getExtras();
		if (extras != null){
			String tag = extras.getString(EXTRA_NAME, "");
			if (tag != null){
				if (tag != ""){
					SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(context);
					String fileName = sp.getString("macrosName", "");
					
					Intent in = new Intent(context, MainActivity.class);
					in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					in.putExtra("com.lbw.syncphotocontacts.macros", fileName);
					context.startActivity(in);
					
					/*Intent intentResponse = new Intent();
					intentResponse.setAction(ACTION_ALARMINTENTSERVICE);
					intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
					intentResponse.putExtra(EXTRA_KEY_OUT, fileName);
					context.sendBroadcast(intentResponse);*/
					
					//Toast.makeText(context, tag, Toast.LENGTH_LONG).show();
				}
			}
		}
		//keyguardLock.reenableKeyguard();
		//wl.release();// Разблокируем поток.
	}
	
	public void setAlarm(Context context, String tag){
		CancelAlarm(context);
		SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(context);
		boolean ismacroswork = sp.getBoolean("macrosIsWork", false);
		if (ismacroswork){ 										// разрашить макрос
			Time t = new Time(sp.getLong("macrosTime", 0));
			long macrostime = ((t.getHours() * 3600000l) + (t.getMinutes() * 60000l));
			if (macrostime > 0){ 								// есть время
				String macrosname = sp.getString("macrosName", "");
				if (!macrosname.isEmpty()){						// есть макрос
					
					setUpAlarm(context, 10000, tag);
					Toast.makeText(context, "Alarm set", Toast.LENGTH_SHORT).show();
				}else{
					//Toast.makeText(context, "macrosName isEmpty", Toast.LENGTH_SHORT).show();
				}
			}else{
				//Toast.makeText(context, "macrosTime " + t.toString() + " | " +  Long.toString(macrostime), Toast.LENGTH_SHORT).show();
			}
		}else{
			//Toast.makeText(context, "macrosIsWork false", Toast.LENGTH_SHORT).show();
		}
	}
	
	
	private static void setUpAlarm(final Context context, final int timeInterval, String tag)
	{
		final AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
		Intent intent = new Intent(context, AlarmReceiver.class);
		intent.putExtra(EXTRA_NAME, tag);// Задаем параметр интента
		final PendingIntent pi = PendingIntent.getBroadcast(context, timeInterval, intent, 0);
		am.cancel(pi);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
		{
			final AlarmManager.AlarmClockInfo alarmClockInfo = new AlarmManager.AlarmClockInfo(System.currentTimeMillis() + timeInterval, pi);
			am.setAlarmClock(alarmClockInfo, pi);
		}
		else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT)
			am.setExact(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + timeInterval, pi);
		else
			am.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + timeInterval, pi);
	}
	
	private void CancelAlarm(Context context) {	// Отменяем будильник, связанный с интентом данного класса
		Intent intent = new Intent(context, AlarmReceiver.class);
		PendingIntent sender = PendingIntent.getBroadcast(context, 0, intent, 0);
		AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
		alarmManager.cancel(sender);
	}
}
