package com.lbw.syncphotocontacts.service;

import java.util.concurrent.TimeUnit;
import android.provider.ContactsContract;
import android.content.Context;
import android.app.IntentService;
import android.content.Intent;
import android.database.Cursor;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.net.Uri;
import android.util.Log;
import android.graphics.Bitmap;
import java.io.IOException;
import java.io.FileNotFoundException;
import android.provider.MediaStore;
import android.os.Build;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;

import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.utils.Function;
import com.lbw.syncphotocontacts.MainActivity;
import android.widget.*;

public class UpdateService extends IntentService {
	private int curTime = 0;
	private long oldSize;
	private long newSize;
	final String LOG_TAG = "lbw";
	private static final int NOTIFICATION_ID = 1000;
	private NotificationManager mNotificationManager;
	private Notification mNotification;
	private SharedPreferences sp;
	public static final String ACTION_UPDATEINTENTSERVICE = "com.lbw.syncphotocontacts.service.UpdateService.RESPONSE";
	public static final String EXTRA_KEY_OUT = "EXTRA_OUT";
	public static final String EXTRA_KEY_ID = "EXTRA_ID";
	private WakeLock wakeLock;
	
	public final static String BROADCAST_ACTION = "com.lbw.syncphotocontacts.service.UpdateService.Broadcast";
	BroadcastReceiver br;
	
	public UpdateService() {
		super("UpdateService");
		// TODO Auto-generated constructor stub
	}

	public void onCreate() {
		super.onCreate();
		mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
		sp = PreferenceManager.getDefaultSharedPreferences(this);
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
		
		Function.writeLog("UpdateService > onCreate");
	}
	
	@Override
	public void onDestroy() {
		mNotificationManager.cancel(NOTIFICATION_ID);
		Function.showNotif(this,getString(R.string.service_string_done, getString(R.string.service_name_sync)).toUpperCase(), NOTIFICATION_ID);
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_UPDATEINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Destroy");
		intentResponse.putExtra(EXTRA_KEY_ID, "0");
		sendBroadcast(intentResponse);
		wakeLock.release();
		
		unregisterReceiver(br);
		
		Function.writeLog("UpdateService > onDestroy");
		super.onDestroy();
	}
	
	@Override
	protected void onHandleIntent(Intent intent) {
		curTime = 0;
		String isStop = intent.getStringExtra("_isstop");
		if ((isStop != null) && (isStop == "true")){
			this.stopSelf();
			Toast.makeText(getApplicationContext(), isStop, Toast.LENGTH_LONG).show();
		}
		int tm = intent.getIntExtra("_time", 2000);
		String id = intent.getStringExtra("_id");
		int _count = intent.getIntExtra("_count", 0);
		int _index = intent.getIntExtra("_index", 0);
		int minTime = 1;
		int maxTime = Integer.parseInt(sp.getString("timeShowContact","10"));
		boolean _isAuto = sp.getBoolean("autoDetectChangePhoto", false);
		oldSize = getPhotoSize(id);
		
		
		Intent in = new Intent();
		//in.setAction(ACTION_UPDATEINTENTSERVICE);
		in.setAction(BROADCAST_ACTION);
		in.addCategory(Intent.CATEGORY_DEFAULT);
		in.putExtra(EXTRA_KEY_OUT, "isStop");
		in.putExtra(EXTRA_KEY_ID, "0");
		
		PendingIntent pIntent = PendingIntent.getBroadcast(this, 911, in, PendingIntent.FLAG_UPDATE_CURRENT);
		mNotification = new Notification.Builder(this)
			.setContentIntent(pIntent)
			.addAction(R.drawable.ic_close, getString(R.string.service_string_stop, "").toUpperCase(), pIntent)
			.setContentTitle(getString(R.string.app_name))
			.setContentText(getString(R.string.service_name_sync).toUpperCase() + " " + Integer.toString(_index) + "/" + Integer.toString(_count))
			.setWhen(System.currentTimeMillis())
			.setSmallIcon(R.drawable.ic_cached)
			.setProgress(_count, _index, false)
			.setAutoCancel(true)
			.build();
		mNotification.flags |= Notification.FLAG_FOREGROUND_SERVICE;// | Notification.FLAG_AUTO_CANCEL;
		//mNotificationManager.notify(NOTIFICATION_ID, mNotification);
		startForeground(NOTIFICATION_ID,mNotification);
		
		
		Intent inten = new Intent(Intent.ACTION_VIEW);
		Uri uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_URI, String.valueOf(id));
		inten.setData(uri);
		inten.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		getApplicationContext().startActivity(inten);

		for (int counter = 0; counter < maxTime; counter++) { 		      
			try {
				TimeUnit.MILLISECONDS.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			curTime ++;
			if (curTime >= minTime) {
				if (_isAuto) {
					newSize = getPhotoSize(id);
					if (oldSize != newSize) {
						Log.w("lbw", counter + " > " + oldSize + " != " + newSize);
						counter = maxTime;
					}
					else {
						Log.w("lbw", counter + " > " + oldSize + " == " + newSize);
					}
				}
			}
		}

		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_UPDATEINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Handle");
		intentResponse.putExtra(EXTRA_KEY_ID, id);
		sendBroadcast(intentResponse);
		Function.writeLog("UpdateService > onHandleIntent end > " + id + " | " + Integer.toString(_index) + "/" + Integer.toString(_count));
	}

	public long getPhotoSize(String _id) {
		Bitmap bit_uri = null;
		String selection = ContactsContract.Data.MIMETYPE + " = 'vnd.android.cursor.item/name'" +
			" AND " + ContactsContract.Data.CONTACT_ID + " = " + _id;
		Cursor cursorUser = getContentResolver().query(ContactsContract.Data.CONTENT_URI,
													   null ,
													   selection ,
													   null ,
													   ContactsContract.Contacts.DISPLAY_NAME + " ASC");

		if (cursorUser != null) {
			cursorUser.moveToFirst();
			String uri = cursorUser.getString(cursorUser.getColumnIndex(ContactsContract.Contacts.PHOTO_URI));
			if (uri == null) return 0;
			try {
				bit_uri = MediaStore.Images.Media.getBitmap(getContentResolver(), Uri.parse(uri));

			} catch (FileNotFoundException e) {
					return 0;
			} catch (IOException e) {
					return 0;
				}
		}
		cursorUser.close();
		
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.HONEYCOMB_MR1)
			return bit_uri.getRowBytes() * bit_uri.getHeight();
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT)
			return bit_uri.getByteCount();
		return bit_uri.getAllocationByteCount();
	
	}
}
