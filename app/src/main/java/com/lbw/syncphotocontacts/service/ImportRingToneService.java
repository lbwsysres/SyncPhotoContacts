package com.lbw.syncphotocontacts.service;

import java.util.concurrent.TimeUnit;
import android.provider.ContactsContract;
import android.content.Context;
import android.content.ContentValues;
import android.content.ContentResolver;
import android.app.IntentService;
import android.content.Intent;
import android.app.PendingIntent;
import android.app.Notification;
import android.app.NotificationManager;
import android.net.Uri;
import android.util.Log;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.ByteArrayOutputStream;
import android.os.Environment;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.BufferedReader;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;

import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.utils.Function;

public class ImportRingToneService extends IntentService {

	private static final int NOTIFICATION_ID = 10100;
	private NotificationManager mNotificationManager;
	private Notification mNotification;

	public static final String ACTION_IMPORTRINGTONEINTENTSERVICE = "com.lbw.syncphotocontacts.service.ImportRingToneService.RESPONSE";
	public static final String EXTRA_KEY_OUT = "EXTRA_OUT";
	public static final String EXTRA_KEY_ID = "EXTRA_ID";
	private WakeLock wakeLock;

	public final static String BROADCAST_ACTION = "com.lbw.syncphotocontacts.service.UpdateService.Broadcast";
	BroadcastReceiver br;

	public ImportRingToneService() {
		super("ImportRingToneService");
	}

	public void onCreate() {
		super.onCreate();
		mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
		/*mNotification = new Notification.Builder(getApplicationContext())
		 .setContentTitle(getString(R.string.app_name))
		 .setContentText(getString(R.string.service_imp_photo))
		 .setWhen(System.currentTimeMillis())
		 .setAutoCancel(true)
		 .setProgress(100, 0, true)
		 .setSmallIcon(R.drawable.ic_download)
		 .build();
		 mNotification.flags |= Notification.FLAG_NO_CLEAR;
		 mNotificationManager.notify(NOTIFICATION_ID, mNotification);*/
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

		Function.writeLog("ImportRingToneService > onCreate");
	}

	@Override
	public void onDestroy()
	{
		mNotificationManager.cancel(NOTIFICATION_ID);
		Function.showNotif(this,getString(R.string.service_string_done, getString(R.string.service_name_imp_ringtone)).toUpperCase(), NOTIFICATION_ID);
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_IMPORTRINGTONEINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Destroy");
		intentResponse.putExtra(EXTRA_KEY_ID, "0");
		sendBroadcast(intentResponse);
		wakeLock.release();
		unregisterReceiver(br);
		Function.writeLog("ImportRingToneService > onDestroy");
		super.onDestroy();
	}

	@Override
	protected void onHandleIntent(Intent intent) {
		String name = intent.getStringExtra("_name");
		String id = intent.getStringExtra("_id");
		int _count = intent.getIntExtra("_count", 0);
		int _index = intent.getIntExtra("_index", 0);

		Intent in = new Intent();
		//in.setAction(ACTION_IMPORTPHOTOINTENTSERVICE);
		in.setAction(BROADCAST_ACTION);
		in.addCategory(Intent.CATEGORY_DEFAULT);
		in.putExtra(EXTRA_KEY_OUT, "isStop");
		in.putExtra(EXTRA_KEY_ID, "0");
		PendingIntent pIntent = PendingIntent.getBroadcast(this, 911, in, PendingIntent.FLAG_UPDATE_CURRENT);
		mNotification = new Notification.Builder(this)
			.setContentIntent(pIntent)
			.addAction(R.drawable.ic_close, getString(R.string.service_string_stop, "").toUpperCase(), pIntent)
			.setContentTitle(getString(R.string.app_name))
			.setContentText(getString(R.string.service_name_imp_ringtone) + " " + Integer.toString(_index) + "/" + Integer.toString(_count))
			.setWhen(System.currentTimeMillis())
			.setSmallIcon(R.drawable.ic_download)
			.setProgress(_count, _index, false)
			.setAutoCancel(true)
			.build();
		mNotification.flags |= Notification.FLAG_FOREGROUND_SERVICE;
		startForeground(NOTIFICATION_ID,mNotification);
		setRingTone(name, id);
		//setPhoto(getContentResolver(), name, id);
		/*try {
		 TimeUnit.MILLISECONDS.sleep(1000);
		 } catch (InterruptedException e) {
		 e.printStackTrace();
		 }*/
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_IMPORTRINGTONEINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Handle");
		intentResponse.putExtra(EXTRA_KEY_ID, id);
		sendBroadcast(intentResponse);
		Function.writeLog("ImportRingToneService > onHandleIntent end > " + id);
	}

	public void setRingTone(String _name, String _id){
		Function.writeLog("ImportRingToneService > setRingTone > Name = " + _name);

		if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
			Function.writeLog("ImportRingToneService > no SD: " + Environment.getExternalStorageState());
			return;
		}																		// проверяем доступность SD
		File sdPath = Environment.getExternalStorageDirectory(); 				// получаем путь к SD
		sdPath = new File(sdPath.getAbsolutePath() + Function.RingtoneDir);		// добавляем свой каталог к пути
		sdPath.mkdirs(); 														// создаем каталог
		//String filename = "";
		try {
			String filename = Function.stringToHex(_name);
			String filePath = sdPath.toString() + "/" + filename + ".lnk";
			
			File file = new File(filePath);
			if (file.exists()){
				String value = getContent(file);
				if (!value.isEmpty()){
					final ContentValues values = new ContentValues(1);
					values.put(ContactsContract.Contacts.CUSTOM_RINGTONE, value);
					getContentResolver().update(ContactsContract.Contacts.CONTENT_URI, values, ContactsContract.Data._ID + " = " + _id, null);
					Function.writeLog("ImportRingToneService > value > " + value);
				}
				else{
					Function.writeLog("ImportRingToneService > isEmpty file");
				}
			}

		} catch (Exception e) {
			Function.writeLog("ImportRingToneService > " + e.getMessage());
			return;
		}
		
	}
	
	static public String getContent(File file) {
		StringBuilder content = new StringBuilder();

		try {
			// Считываем по одной строке
			BufferedReader input = new BufferedReader(new FileReader(file));

			try {
				String line = null;

				while ((line = input.readLine()) != null){
					// прочитанную строку добавляем в буфер
					// после каждой строки добавляем разделитель строк
					content.append(line);
					//content.append(System.getProperty("line.separator"));
				}
			}
			finally {
				input.close();
			}
		}
		catch (IOException e){
			Function.writeLog("ImportRingToneService > getContent > " + e.getMessage());
		}
		// возвращаем буфер строк как одну больщую строку
		Function.writeLog("ImportRingToneService > getContent > " + content.toString());
		return content.toString();
	}
	
	private void setRingtones(String _filename, String _contactId){
		if(!Function.fileExternalExists(_filename)){
			Function.writeLog("RingtoneService > setRingtone no file > " + _filename);
			return;
		}
		Function.writeLog("RingtoneService > setRingtone file > " + _filename);
		final File file = new File(_filename);
		final String value = Uri.fromFile(file).toString();
		final ContentValues values = new ContentValues(1);
		values.put(ContactsContract.Contacts.CUSTOM_RINGTONE, value);
		getContentResolver().update(ContactsContract.Contacts.CONTENT_URI, values, ContactsContract.Data._ID + " = " + _contactId, null);
		Function.writeLog("RingtoneService > setRingtone > Update > " + _filename);
	}
}


