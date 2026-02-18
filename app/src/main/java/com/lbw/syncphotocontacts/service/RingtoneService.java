
package com.lbw.syncphotocontacts.service;

import java.util.concurrent.TimeUnit;
import android.provider.ContactsContract;
import android.provider.Contacts;
import android.content.Context;
import android.content.ContentValues;
import android.content.ContentResolver;
import android.app.IntentService;
import android.content.Intent;
import android.app.Notification;
import android.app.NotificationManager;
import android.net.Uri;
import android.util.Log;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.ByteArrayOutputStream;
import java.io.File;
import android.os.Environment;
import android.app.PendingIntent;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;

import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.utils.Function;

public class RingtoneService extends IntentService {

	private static final int NOTIFICATION_ID = 7000;
	private NotificationManager mNotificationManager;
	private Notification mNotification;

	public static final String ACTION_RINGTONEINTENTSERVICE = "com.lbw.syncphotocontacts.service.RingtoneService.RESPONSE";
	public static final String EXTRA_KEY_OUT = "EXTRA_OUT";
	public static final String EXTRA_KEY_ID = "EXTRA_ID";
	private WakeLock wakeLock;

	public final static String BROADCAST_ACTION = "com.lbw.syncphotocontacts.service.RingtoneService.Broadcast";
	BroadcastReceiver br;

	public RingtoneService() {
		super("RingtoneService");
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

		Function.writeLog("RingtoneService > onCreate");
	}

	@Override
	public void onDestroy()
	{
		mNotificationManager.cancel(NOTIFICATION_ID);
		Function.showNotif(this,getString(R.string.service_string_done, getString(R.string.service_name_set_ringtone)).toUpperCase(), NOTIFICATION_ID);
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_RINGTONEINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Destroy");
		intentResponse.putExtra(EXTRA_KEY_ID, "0");
		sendBroadcast(intentResponse);
		wakeLock.release();

		unregisterReceiver(br);

		Function.writeLog("RingtoneService > onDestroy");
		super.onDestroy();
	}

	@Override
	protected void onHandleIntent(Intent intent) {
		String _filename = intent.getStringExtra("_filename");
		String _id = intent.getStringExtra("_id");
		int _count = intent.getIntExtra("_count", 0);
		int _index = intent.getIntExtra("_index", 0);

		Intent in = new Intent();
		//in.setAction(ACTION_BATCHPHOTOINTENTSERVICE);
		in.setAction(BROADCAST_ACTION);
		in.addCategory(Intent.CATEGORY_DEFAULT);
		in.putExtra(EXTRA_KEY_OUT, "isStop");
		in.putExtra(EXTRA_KEY_ID, "0");
		PendingIntent pIntent = PendingIntent.getBroadcast(this, 911, in, PendingIntent.FLAG_UPDATE_CURRENT);
		mNotification = new Notification.Builder(getApplicationContext())
			.addAction(R.drawable.ic_close, getString(R.string.service_string_stop, "").toUpperCase(), pIntent)
			.setContentTitle(getString(R.string.app_name))
			.setContentText(getString(R.string.service_name_set_ringtone) + " " + Integer.toString(_index) + "/" + Integer.toString(_count))
			.setWhen(System.currentTimeMillis())
			.setAutoCancel(true)
			.setProgress(_count, _index, false)
			.setSmallIcon(R.drawable.ic_music_circle)
			.build();
		mNotification.flags |= Notification.FLAG_FOREGROUND_SERVICE;
		startForeground(NOTIFICATION_ID, mNotification);

		if (_filename.equals("delete")){
			delRingtone(_id);
		}else{
			setRingtone(_filename, _id);
		}
		
		/*try {
		 TimeUnit.MILLISECONDS.sleep(2000);
		 } catch (InterruptedException e) {
		 e.printStackTrace();
		 }*/
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_RINGTONEINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Handle");
		intentResponse.putExtra(EXTRA_KEY_ID, _id);
		sendBroadcast(intentResponse);
		Function.writeLog("RingtoneService > onHandleIntent end > " + _id + " | " + Integer.toString(_index) + "/" + Integer.toString(_count));
	}
	private void delRingtone(String _contactId){
		Function.writeLog("RingtoneService > clearRingtone Id > " + _contactId);
		final ContentValues values = new ContentValues(1);
		values.put(ContactsContract.Contacts.CUSTOM_RINGTONE, "");
		getContentResolver().update(ContactsContract.Contacts.CONTENT_URI, values, ContactsContract.Data._ID + " = " + _contactId, null);
	}
	
	private void setRingtone(String _filename, String _contactId){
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
