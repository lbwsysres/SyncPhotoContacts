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

public class MainService extends IntentService {
	private Context _context;
	private boolean _serviceIsStop = false;
	
	
	
	
	
	
	private static final int NOTIFICATION_ID = 1000;
	private static final int NOTIFICATION_ID_END = 2000;
	private static final int NOTIFICATION_ID_STOP = 3000;
	private NotificationManager mNotificationManager;
	private Notification mNotification;
	private SharedPreferences sp;
	public static final String ACTION_MAININTENTSERVICE = "com.lbw.syncphotocontacts.service.MainService.RESPONSE";
	public static final String EXTRA_KEY_OUT = "EXTRA_OUT";
	public static final String EXTRA_KEY_ID = "EXTRA_ID";
	
	
	private WakeLock wakeLock;

	public final static String BROADCAST_ACTION = "com.lbw.syncphotocontacts.service.MainService.Broadcast";
	BroadcastReceiver br;

	public MainService() {
		super("MainService");
	}

	public void onCreate() {
		super.onCreate();
		_context = this;
		sp = PreferenceManager.getDefaultSharedPreferences(this);
		PowerManager powerManager = (PowerManager)getSystemService(Context.POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(PowerManager.FULL_WAKE_LOCK, "Full Wake Lock");
		wakeLock.acquire();
		br = new BroadcastReceiver() {
			public void onReceive(Context context, Intent intent) {
				if (intent.getStringExtra(EXTRA_KEY_OUT).equals("isStop")){
					_serviceIsStop = true;
					stopSelf();
				}
			}
		};
		IntentFilter intFilter = new IntentFilter(BROADCAST_ACTION);
		intFilter.addCategory(Intent.CATEGORY_DEFAULT);
		registerReceiver(br, intFilter);
		Function.writeLog("MainService > onCreate");
	}

	@Override
	public void onDestroy() {
		//mNotificationManager.cancel(NOTIFICATION_ID);
		//Function.showNotif(this,"SERVICE END",NOTIFICATION_ID_END);
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_MAININTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Destroy");
		sendBroadcast(intentResponse);
		wakeLock.release();
		unregisterReceiver(br);
		Function.writeLog("MainService > onDestroy");
		super.onDestroy();
	}

	@Override
	protected void onHandleIntent(Intent intent) {
		wakeLock.acquire();
		//String _typeHandle = intent.getStringExtra("_typeHandle"); // first , next, end
		int _idService = intent.getIntExtra("_idService", 0);
		String _idContact = intent.getStringExtra("_idContact");
		int _count = intent.getIntExtra("_count", 0);
		int _index = intent.getIntExtra("_index", 0);
		
		
		switch (_idService)
		{
			case R.id.menu_run_item_sync:
				Function.writeLog("MainService > onHandleIntent > serviceId > " + Integer.toString(_idService));
				int _timeShowContact = Integer.parseInt(sp.getString("timeShowContact","10"));
				boolean _autoDetectChangePhoto = sp.getBoolean("autoDetectChangePhoto", false);
				int _timeShowContactCount = 0;
				long _sizePhotoOld = getPhotoSize(_idContact);
				showNotification(_idService, _count, _index);
				
				for (int _counter = 0; _counter < _timeShowContact; _counter++) { 		      
					try {
						TimeUnit.MILLISECONDS.sleep(1000);
					} catch (InterruptedException e) {
						Function.writeLog("MainService > onHandleIntent > SYNC SLEEP ERROR > " + e.toString());
						e.printStackTrace();
					}
					_timeShowContactCount ++;
					if (_autoDetectChangePhoto){
						long _sizePhotoNew = getPhotoSize(_idContact);
						if (_sizePhotoNew != _sizePhotoOld){
							Function.writeLog("MainService > onHandleIntent > SYNC NEW PHOTO");
							break;
						}
					}
					if (_serviceIsStop){
						Function.writeLog("MainService > onHandleIntent > SYNC IS STOP");
						Function.showNotif(_context,"SERVICE STOP !!!",NOTIFICATION_ID_STOP);
						break;
					}
				}
				
				break;
			case R.id.menu_run_item_export_photo:
				
				break;
			case R.id.menu_run_item_export_vcf:
				
				break;
			case R.id.menu_run_item_import_photo:
				
				break;
			case R.id.menu_run_item_import_vcf:
				
				break;
			case R.id.menu_run_item_set_photo:
				
				break;
			case R.id.menu_run_item_set_ringtone:
				
				break;
			case R.id.menu_run_item_del_photo:
				
				break;
			case R.id.menu_run_item_del_ringtone:
				
				break;
			default:
				
		}
		
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_MAININTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "onHandleIntent");
		intentResponse.putExtra(EXTRA_KEY_ID, _idContact);
		sendBroadcast(intentResponse);
		Function.writeLog("MainService > onHandleIntent end > " + _idContact + " | " + Integer.toString(_index) + "/" + Integer.toString(_count));
}

private void showNotification(int _currentIdService,int _count, int _index){
	Intent in = new Intent();
	in.setAction(BROADCAST_ACTION);
	in.addCategory(Intent.CATEGORY_DEFAULT);
	in.putExtra(EXTRA_KEY_OUT, "isStop");
	in.putExtra(EXTRA_KEY_ID, "0");

	PendingIntent pIntent = PendingIntent.getBroadcast(this, 911, in, PendingIntent.FLAG_UPDATE_CURRENT);
	mNotification = new Notification.Builder(this)
		.setContentIntent(pIntent)
		//.addAction(R.drawable.ic_close , getString(R.string.service_), pIntent)
		.setContentTitle(getString(R.string.app_name))
		//.setContentText(getString(R.string.service_sync) + " " + Integer.toString(_index) + "/" + Integer.toString(_count))
		.setWhen(System.currentTimeMillis())
		.setSmallIcon(R.drawable.ic_cached)
		//.setProgress(_count, _index, false)
		.setAutoCancel(true)
		.build();
	mNotification.flags |= Notification.FLAG_FOREGROUND_SERVICE;// | Notification.FLAG_AUTO_CANCEL;
	startForeground(NOTIFICATION_ID,mNotification);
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
