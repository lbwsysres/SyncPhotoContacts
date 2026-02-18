
package com.lbw.syncphotocontacts.service;

import java.util.concurrent.TimeUnit;
import android.provider.ContactsContract;
import android.content.Context;
import android.content.ContentValues;
import android.content.ContentResolver;
import android.content.ContentProviderOperation;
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
import android.os.Environment;
import android.app.PendingIntent;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;
import java.util.ArrayList;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;

import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.utils.Function;

public class BatchPhotoService extends IntentService
{

	private static final int NOTIFICATION_ID = 4000;
	private NotificationManager mNotificationManager;
	private Notification mNotification;

	public static final String ACTION_BATCHPHOTOINTENTSERVICE = "com.lbw.syncphotocontacts.service.BatchPhotoService.RESPONSE";
	public static final String EXTRA_KEY_OUT = "EXTRA_OUT";
	public static final String EXTRA_KEY_ID = "EXTRA_ID";
	private WakeLock wakeLock;

	public final static String BROADCAST_ACTION = "com.lbw.syncphotocontacts.service.BatchPhotoService.Broadcast";
	BroadcastReceiver br;

	public BatchPhotoService()
	{
		super("BatchPhotoService");
	}

	public void onCreate()
	{
		super.onCreate();
		mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
		PowerManager powerManager = (PowerManager)getSystemService(Context.POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(PowerManager.FULL_WAKE_LOCK, "Full Wake Lock");
		wakeLock.acquire();

		br = new BroadcastReceiver() {
			public void onReceive(Context context, Intent intent)
			{
				if (intent.getStringExtra(EXTRA_KEY_OUT).equals("isStop"))
				{
					stopSelf();
				}
			}
		};
		IntentFilter intFilt = new IntentFilter(BROADCAST_ACTION);
		intFilt.addCategory(Intent.CATEGORY_DEFAULT);
		registerReceiver(br, intFilt);

		Function.writeLog("BatchPhotoService > onCreate");
	}

	@Override
	public void onDestroy()
	{
		mNotificationManager.cancel(NOTIFICATION_ID);
		Function.showNotif(this,getString(R.string.service_string_done, getString(R.string.service_name_sync)).toUpperCase(), NOTIFICATION_ID);
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_BATCHPHOTOINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Destroy");
		intentResponse.putExtra(EXTRA_KEY_ID, "0");
		sendBroadcast(intentResponse);
		wakeLock.release();

		unregisterReceiver(br);

		Function.writeLog("BatchPhotoService > onDestroy");
		super.onDestroy();
	}

	@Override
	protected void onHandleIntent(Intent intent)
	{
		String name = intent.getStringExtra("_namefile");
		String id = intent.getStringExtra("_id");
		int _count = intent.getIntExtra("_count", 0);
		int _index = intent.getIntExtra("_index", 0);
		boolean _isdelete = intent.getBooleanExtra("_isdelete", false);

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
			.setContentText(getString(R.string.service_name_set_photo) + " " + Integer.toString(_index) + "/" + Integer.toString(_count))
			.setWhen(System.currentTimeMillis())
			.setAutoCancel(true)
			.setProgress(_count, _index, false)
			.setSmallIcon(R.drawable.ic_quality_high)
			.build();
		mNotification.flags |= Notification.FLAG_FOREGROUND_SERVICE;
		startForeground(NOTIFICATION_ID, mNotification);

		setPhoto(getContentResolver(), name, id, _isdelete);
		/*try {
		 TimeUnit.MILLISECONDS.sleep(2000);
		 } catch (InterruptedException e) {
		 e.printStackTrace();
		 }*/
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_BATCHPHOTOINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Handle");
		intentResponse.putExtra(EXTRA_KEY_ID, id);
		sendBroadcast(intentResponse);
		Function.writeLog("BatchPhotoService > onHandleIntent end > " + id + " | " + Integer.toString(_index) + "/" + Integer.toString(_count));
	}

	public void setPhoto(ContentResolver cr, String name, String contactId, boolean isDelete)
	{
		byte[] bytes;
		if (!isDelete)
		{
			String filePath = Environment.getExternalStorageDirectory() + Function.PhotoDir + "/";
			String fileName = name + ".png";
			if (!Function.fileExternalExists(filePath, fileName))
			{
				Function.writeLog("BatchPhotoService > setPhoto no file > " + filePath + fileName);
				return;
			}

			fileName = Environment.getExternalStorageDirectory() + Function.PhotoDir + "/" + name + ".png";
			Function.writeLog("BatchPhotoService > setPhoto file > " + fileName);
			Bitmap bm = BitmapFactory.decodeFile(fileName);

			ByteArrayOutputStream stream = new ByteArrayOutputStream();
			bm.compress(Bitmap.CompressFormat.PNG, 100, stream);
			bytes = stream.toByteArray();
		}
		else
		{
			bytes = null;
		}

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
			Function.writeLog("BatchPhotoService > setPhoto > Update > ");
		}
		else
		{
			if (!isDelete)
			{
				cr.insert(ContactsContract.Data.CONTENT_URI, values);
				Function.writeLog("BatchPhotoService > setPhoto > Insert >");
			}
		}
	}
	private void deletePhoto(String contactId)
	{
		/*ContentProviderOperation.Builder builder = ContentProviderOperation.newUpdate(ContactsContract.Data.CONTENT_URI);

		 builder.withSelection(ContactsContract.Data.CONTACT_ID + "=?" + " AND " + ContactsContract.Data.MIMETYPE + "=?",
		 new String[] { ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE });
		 builder.withValue(contactId,ContactsContract.CommonDataKinds.Photo.PHOTO, (byte[0])null);

		 final ArrayList<ContentProviderOperation> ops = new ArrayList<ContentProviderOperation>();
		 ops.add(builder.build());
		 getContentResolver().applyBatch(ContactsContract.AUTHORITY, ops);*/
	}
}
