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
import android.provider.MediaStore;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;

import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.utils.Function;

public class ExportPhotoService extends IntentService {
	private static final int NOTIFICATION_ID = 2000;
	private NotificationManager mNotificationManager;
	private Notification mNotification;
	
	public static final String ACTION_EXPORTPHOTOINTENTSERVICE = "com.lbw.syncphotocontacts.service.ExportPhotoService.RESPONSE";
	public static final String EXTRA_KEY_OUT = "EXTRA_OUT";
	public static final String EXTRA_KEY_ID = "EXTRA_ID";
	private WakeLock wakeLock;
	String extraOut = "end";
	
	public final static String BROADCAST_ACTION = "com.lbw.syncphotocontacts.service.ExportPhotoService.Broadcast";
	BroadcastReceiver br;

	public ExportPhotoService() {
		super("ExportPhotoService");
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
		
		Function.writeLog("ExportPhotoService > onCreate");
	}

	@Override
	public void onDestroy()
	{
		mNotificationManager.cancel(NOTIFICATION_ID);
		Function.showNotif(this,getString(R.string.service_string_done, getString(R.string.service_name_exp_photo)).toUpperCase(), NOTIFICATION_ID);
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_EXPORTPHOTOINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Destroy");
		intentResponse.putExtra(EXTRA_KEY_ID, "0");
		sendBroadcast(intentResponse);
		wakeLock.release();
		
		unregisterReceiver(br);
		
		Function.writeLog("ExportPhotoService > onDestroy");
		super.onDestroy();
	}

	@Override
	protected void onHandleIntent(Intent intent) {
		String _id = intent.getStringExtra("_id");
		String _name = intent.getStringExtra("_name");
		String _photouri = intent.getStringExtra("_photouri");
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
			.setContentText(getString(R.string.service_name_exp_photo) + " " + Integer.toString(_index) + "/" + Integer.toString(_count))
			.setWhen(System.currentTimeMillis())
			.setAutoCancel(true)
			.setProgress(_count, _index, false)
			.setSmallIcon(R.drawable.ic_upload)
			.build();
		mNotification.flags |= Notification.FLAG_FOREGROUND_SERVICE;
		startForeground(NOTIFICATION_ID, mNotification);
		
		if ((_photouri != "") && (_photouri != null)){
			storeImage(getPhoto(_photouri), _name);
		}
		/*try {
			TimeUnit.MILLISECONDS.sleep(2000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}*/
		Function.writeLog("ExportPhotoService > onHandleIntent end " + _id + " | " + Integer.toString(_index) + "/" + Integer.toString(_count));
	}
	
	public Bitmap getPhoto(String uri){
		Bitmap bit_uri = null;
		try{
			bit_uri = MediaStore.Images.Media.getBitmap(getContentResolver(),Uri.parse(uri));
		}catch (FileNotFoundException e) {
			Function.writeLog("ExportPhotoService > getPhoto > " + e.getMessage());
			return null;
		} catch (IOException e) {
			Function.writeLog("ExportPhotoService > getPhoto > " + e.getMessage());
			return null;
		}
		
		return bit_uri;
	}
		
	public boolean storeImage(Bitmap imageData, String filename) {
		if(imageData == null){
			Function.writeLog("ExportPhotoService > storeImage > imageData == null");
			return false;
		}
		if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
			Function.writeLog("ExportPhotoService > storeImage > no SD: " + Environment.getExternalStorageState());
			return false;
		}																		// проверяем доступность SD
		File sdPath = Environment.getExternalStorageDirectory(); 				// получаем путь к SD
		sdPath = new File(sdPath.getAbsolutePath() + Function.PhotoDir);		// добавляем свой каталог к пути
		sdPath.mkdirs(); 														// создаем каталог
		
		try {
			filename = Function.stringToHex(filename);
			String filePath = sdPath.toString() + "/" + filename + ".png";
			FileOutputStream fileOutputStream = new FileOutputStream(filePath);
			BufferedOutputStream bos = new BufferedOutputStream(fileOutputStream);
			imageData.compress(Bitmap.CompressFormat.PNG, 100, bos);
			Function.writeLog("ExportPhotoService > storeImage > saving image file: " + filePath);
			bos.flush();
			bos.close();
		} catch (FileNotFoundException e) {
			Function.writeLog("ExportPhotoService > storeImage > " + e.getMessage());
			return false;
		} catch (IOException e) {
			Function.writeLog("ExportPhotoService > storeImage > " + e.getMessage());
			return false;
		}
		return true;
	}
}
