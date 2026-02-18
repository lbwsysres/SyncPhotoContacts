package com.lbw.syncphotocontacts.service;

import java.util.concurrent.TimeUnit;
import android.content.Context;
import android.app.IntentService;
import android.content.Intent;
import android.app.PendingIntent;
import android.app.Notification;
import android.app.NotificationManager;
import android.net.Uri;
import android.util.Log;
import android.graphics.Bitmap;
import java.io.IOException;
import java.io.FileNotFoundException;
import android.os.Environment;
import java.io.File;
import java.io.FileOutputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.FileWriter;
import android.provider.MediaStore;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;

import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.utils.Function;

public class ExportRingToneService extends IntentService {
	private static final int NOTIFICATION_ID = 10000;
	private NotificationManager mNotificationManager;
	private Notification mNotification;

	public static final String ACTION_EXPORTRINGTONEINTENTSERVICE = "com.lbw.syncphotocontacts.service.ExportRingToneService.RESPONSE";
	public static final String EXTRA_KEY_OUT = "EXTRA_OUT";
	public static final String EXTRA_KEY_ID = "EXTRA_ID";
	private WakeLock wakeLock;
	String extraOut = "end";

	public final static String BROADCAST_ACTION = "com.lbw.syncphotocontacts.service.ExportRingToneService.Broadcast";
	BroadcastReceiver br;

	public ExportRingToneService() {
		super("ExportRingToneService");
	}

	public void onCreate() {
		super.onCreate();
		mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
		PowerManager powerManager = (PowerManager)getSystemService(Context.POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(PowerManager.FULL_WAKE_LOCK, "Full Wake Lock");
		wakeLock.acquire();

		br = new BroadcastReceiver() {
			public void onReceive(Context context, Intent intent) {
				if (intent.getStringExtra(EXTRA_KEY_OUT).equals("isStop")){
					stopSelf();
				}
			}
		};
		IntentFilter intFilt = new IntentFilter(BROADCAST_ACTION);
		intFilt.addCategory(Intent.CATEGORY_DEFAULT);
		registerReceiver(br, intFilt);

		Function.writeLog("ExportRingToneService > onCreate");
	}

	@Override
	public void onDestroy()
	{
		mNotificationManager.cancel(NOTIFICATION_ID);
		Function.showNotif(this,getString(R.string.service_string_done, getString(R.string.service_name_exp_ringtone)).toUpperCase(), NOTIFICATION_ID);
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_EXPORTRINGTONEINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Destroy");
		intentResponse.putExtra(EXTRA_KEY_ID, "0");
		sendBroadcast(intentResponse);
		wakeLock.release();

		unregisterReceiver(br);

		Function.writeLog("ExportRingToneService > onDestroy");
		super.onDestroy();
	}

	@Override
	protected void onHandleIntent(Intent intent) {
		String _id = intent.getStringExtra("_id");
		String _name = intent.getStringExtra("_name");
		String _ringtone = intent.getStringExtra("_ringtone");
		int _count = intent.getIntExtra("_count", 0);
		int _index = intent.getIntExtra("_index", 0);

		Intent in = new Intent();
		//in.setAction(ACTION_EXPORTPHOTOINTENTSERVICE);
		in.setAction(BROADCAST_ACTION);
		in.addCategory(Intent.CATEGORY_DEFAULT);
		in.putExtra(EXTRA_KEY_OUT, "isStop");
		in.putExtra(EXTRA_KEY_ID, "0");
		PendingIntent pIntent = PendingIntent.getBroadcast(this, 911, in, PendingIntent.FLAG_UPDATE_CURRENT);
		mNotification = new Notification.Builder(getApplicationContext())
			.addAction(R.drawable.ic_close, getString(R.string.service_string_stop, "").toUpperCase(), pIntent)
			.setContentTitle(getString(R.string.app_name))
			.setContentText(getString(R.string.service_name_exp_ringtone) + " " + Integer.toString(_index) + "/" + Integer.toString(_count))
			.setWhen(System.currentTimeMillis())
			.setAutoCancel(true)
			.setProgress(_count, _index, false)
			.setSmallIcon(R.drawable.ic_upload)
			.build();
		mNotification.flags |= Notification.FLAG_FOREGROUND_SERVICE;
		startForeground(NOTIFICATION_ID, mNotification);

		if (!_ringtone.isEmpty()){
			//storeImage(getPhoto(_photouri), _name);
			storeRingTone(_name, _ringtone);
		}
		/*try {
		 TimeUnit.MILLISECONDS.sleep(2000);
		 } catch (InterruptedException e) {
		 e.printStackTrace();
		 }*/
		Function.writeLog("ExportRingToneService > onHandleIntent end " + _id + " | " + Integer.toString(_index) + "/" + Integer.toString(_count));
	}
	
	private void storeRingTone(String _name, String _ringtone){
		Function.writeLog("ExportRingToneService > storeRingTone > Name = " + _name);
		Function.writeLog("ExportRingToneService > storeRingTone > Ringtone = [" + _ringtone + "]");
		
		if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
			Function.writeLog("ExportRingToneService > no SD: " + Environment.getExternalStorageState());
			return;
		}																		// проверяем доступность SD
		File sdPath = Environment.getExternalStorageDirectory(); 				// получаем путь к SD
		sdPath = new File(sdPath.getAbsolutePath() + Function.RingtoneDir);		// добавляем свой каталог к пути
		sdPath.mkdirs(); 														// создаем каталог
		//String filename = "";
		try {
			String filename = Function.stringToHex(_name);
			String filePath = sdPath.toString() + "/" + filename + ".lnk";
			//Uri f = Uri..parse(_ringtone);
			
			//Function.writeLog(f.toString());
			//Function.writeLog(Function.stringToHex(_ringtone));
		
			File file = new File(filePath);
			if (file.exists()){
				file.delete();
			}
			try{
				BufferedWriter bw = new BufferedWriter(new FileWriter(file, true));		// открываем поток для записи
				bw.write(_ringtone);														// пишем данные
				bw.close();
			}
			catch(IOException e){
				Function.writeLog("ExportRingToneService >" + e.getMessage());
			}
		
		} catch (Exception e) {
			Function.writeLog("ExportRingToneService > " + e.getMessage());
			return;
		}
		
	}

}
