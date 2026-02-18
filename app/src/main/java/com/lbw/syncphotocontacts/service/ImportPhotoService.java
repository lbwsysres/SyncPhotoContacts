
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

import android.content.BroadcastReceiver;
import android.content.IntentFilter;

import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.utils.Function;

public class ImportPhotoService extends IntentService {
	
	private static final int NOTIFICATION_ID = 3000;
	private NotificationManager mNotificationManager;
	private Notification mNotification;

	public static final String ACTION_IMPORTPHOTOINTENTSERVICE = "com.lbw.syncphotocontacts.service.ImportPhotoService.RESPONSE";
	public static final String EXTRA_KEY_OUT = "EXTRA_OUT";
	public static final String EXTRA_KEY_ID = "EXTRA_ID";
	private WakeLock wakeLock;
	
	public final static String BROADCAST_ACTION = "com.lbw.syncphotocontacts.service.UpdateService.Broadcast";
	BroadcastReceiver br;
	
	public ImportPhotoService() {
		super("ImportPhotoService");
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
		
		Function.writeLog("ImportPhotoService > onCreate");
	}

	@Override
	public void onDestroy()
	{
		mNotificationManager.cancel(NOTIFICATION_ID);
		Function.showNotif(this,getString(R.string.service_string_done, getString(R.string.service_name_imp_photo)).toUpperCase(), NOTIFICATION_ID);
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_IMPORTPHOTOINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Destroy");
		intentResponse.putExtra(EXTRA_KEY_ID, "0");
		sendBroadcast(intentResponse);
		wakeLock.release();
		unregisterReceiver(br);
		Function.writeLog("ImportPhotoService > onDestroy");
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
			.setContentText(getString(R.string.service_name_imp_photo) + " " + Integer.toString(_index) + "/" + Integer.toString(_count))
			.setWhen(System.currentTimeMillis())
			.setSmallIcon(R.drawable.ic_download)
			.setProgress(_count, _index, false)
			.setAutoCancel(true)
			.build();
		mNotification.flags |= Notification.FLAG_FOREGROUND_SERVICE;
		startForeground(NOTIFICATION_ID,mNotification);
		setPhoto(getContentResolver(), name, id);
		/*try {
			TimeUnit.MILLISECONDS.sleep(1000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}*/
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_IMPORTPHOTOINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Handle");
		intentResponse.putExtra(EXTRA_KEY_ID, id);
		sendBroadcast(intentResponse);
		Function.writeLog("ImportPhotoService > onHandleIntent end > " + id);
	}
	
	public void setPhoto(ContentResolver cr, String name, String contactId)
	{
		String filePath = Environment.getExternalStorageDirectory() + Function.PhotoDir + "/";
		String fileName = Function.stringToHex(name) + ".png";
		
		if(!Function.fileExternalExists(filePath, fileName)){
			Function.writeLog("ImportPhotoService > setPhoto no file > " + filePath + fileName);
			return;
		}
		fileName = Environment.getExternalStorageDirectory() + Function.PhotoDir + "/" + Function.stringToHex(name) + ".png";
		Function.writeLog("ImportPhotoService > setPhoto file > " + fileName);
		Bitmap bm = BitmapFactory.decodeFile(fileName);
		ByteArrayOutputStream stream = new ByteArrayOutputStream();
		bm.compress(Bitmap.CompressFormat.PNG, 100, stream);
		byte[] bytes = stream.toByteArray();
		ContentValues values = new ContentValues();
		String where;
		Cursor cursor;
		int _id = -1;
		int _raw = -1;
		where = ContactsContract.Data.CONTACT_ID + " = " + contactId + " AND " + ContactsContract.Data.MIMETYPE + "=='" + ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE + "'";
		cursor = cr.query(ContactsContract.Data.CONTENT_URI, null, where, null, null);
		if (cursor.getCount()  > 0)
		{
			cursor.moveToFirst();
			_id = cursor.getInt(cursor.getColumnIndexOrThrow(ContactsContract.Data._ID));
			_raw = cursor.getInt(cursor.getColumnIndexOrThrow(ContactsContract.Data.RAW_CONTACT_ID));
		}
		else
		{
			cursor.close();
			where = ContactsContract.Data.CONTACT_ID + " = " + contactId;
			cursor = cr.query(ContactsContract.Data.CONTENT_URI, null, where, null, null);
			cursor.moveToFirst();
			_id = -1;
			_raw = cursor.getInt(cursor.getColumnIndexOrThrow(ContactsContract.Data.RAW_CONTACT_ID));
		}
		cursor.close();
		values.put(ContactsContract.Data.RAW_CONTACT_ID, _raw);
		values.put(ContactsContract.CommonDataKinds.Photo.PHOTO, bytes);
		values.put(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE);
		if (_id >= 0)
		{
			cr.update(ContactsContract.Data.CONTENT_URI, values, ContactsContract.Data._ID + " = " + _id, null);
			Function.writeLog("ImportPhotoService > setPhoto > Update > " + fileName);
		}
		else
		{
			cr.insert(ContactsContract.Data.CONTENT_URI, values);
			Function.writeLog("ImportPhotoService > setPhoto > Insert >" + fileName);
		}
	}
}
