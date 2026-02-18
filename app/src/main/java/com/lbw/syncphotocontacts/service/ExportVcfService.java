package com.lbw.syncphotocontacts.service;

import java.util.concurrent.TimeUnit;
import android.provider.ContactsContract;
import android.content.Context;
import android.app.IntentService;
import android.content.Intent;
import android.app.PendingIntent;
import android.app.Notification;
import android.app.NotificationManager;
import android.net.Uri;
import android.util.Log;
import android.os.Environment;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import android.content.ContentResolver;
import android.database.Cursor;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;

import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.utils.Function;

import com.android.vcard.VCardComposer;

public class ExportVcfService extends IntentService
{
	private static final int NOTIFICATION_ID = 5000;
	private NotificationManager mNotificationManager;
	private Notification mNotification;

	public static final String ACTION_EXPORTVCFINTENTSERVICE = "com.lbw.syncphotocontacts.service.ExportVcfService.RESPONSE";
	public static final String EXTRA_KEY_OUT = "EXTRA_OUT";
	public static final String EXTRA_KEY_ID = "EXTRA_ID";
	private WakeLock wakeLock;
	String extraOut = "end";
	
	public final static String BROADCAST_ACTION = "com.lbw.syncphotocontacts.service.ExportVcfService.Broadcast";
	BroadcastReceiver br;

	public ExportVcfService()
	{
		super("ExportVcfService");
	}

	public void onCreate()
	{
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
		
		Function.writeLog("ExportVcfService > onCreate");
	}

	@Override
	public void onDestroy()
	{
		mNotificationManager.cancel(NOTIFICATION_ID);
		Function.showNotif(this,getString(R.string.service_string_done, getString(R.string.service_name_exp_vcf)).toUpperCase(), NOTIFICATION_ID);
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_EXPORTVCFINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Destroy");
		intentResponse.putExtra(EXTRA_KEY_ID, "0");
		sendBroadcast(intentResponse);
		wakeLock.release();
		unregisterReceiver(br);
		Function.writeLog("ExportVcfService > onDestroy");
		super.onDestroy();
	}

	@Override
	protected void onHandleIntent(Intent intent)
	{
		String _id = intent.getStringExtra("_id");
		String _filename = intent.getStringExtra("_filename");
		int _count = intent.getIntExtra("_count", 0);
		int _index = intent.getIntExtra("_index", 0);
		
		Intent in = new Intent();
		//in.setAction(ACTION_EXPORTVCFINTENTSERVICE);
		in.setAction(BROADCAST_ACTION);
		in.addCategory(Intent.CATEGORY_DEFAULT);
		in.putExtra(EXTRA_KEY_OUT, "isStop");
		in.putExtra(EXTRA_KEY_ID, "0");
		PendingIntent pIntent = PendingIntent.getBroadcast(this, 911, in, PendingIntent.FLAG_UPDATE_CURRENT);
		mNotification = new Notification.Builder(this)
			.setContentIntent(pIntent)
			.addAction(R.drawable.ic_close, getString(R.string.service_string_stop, "").toUpperCase(), pIntent)
			.setContentTitle(getString(R.string.app_name))
			.setContentText(getString(R.string.service_name_exp_vcf) + " " + Integer.toString(_index) + "/" + Integer.toString(_count))
			.setWhen(System.currentTimeMillis())
			.setSmallIcon(R.drawable.ic_upload)
			.setProgress(_count, _index, false)
			.setAutoCancel(true)
			.build();
		mNotification.flags |= Notification.FLAG_FOREGROUND_SERVICE;
		startForeground(NOTIFICATION_ID,mNotification);
		saveVcfNew(_id, _filename);
		/*try
		{
			TimeUnit.MILLISECONDS.sleep(2000);
		}
		catch (InterruptedException e)
		{
			e.printStackTrace();
		}*/
		Function.writeLog("ExportVcfService > onHandleIntent end " + _id + " | " + Integer.toString(_index) + "/" + Integer.toString(_count));
	}

	
	private boolean saveVcfNew(String _id, String _filename)
	{
		if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED))
		{
			Function.writeLog("ExportVcfService > no SD: " + Environment.getExternalStorageState());
			return false;
		}		
		File sdPath = Environment.getExternalStorageDirectory();
		sdPath = new File(sdPath.getAbsolutePath() + Function.VcfDir);
		sdPath.mkdirs();
		String fileName = sdPath.toString() + "/" + _filename + ".vcf";
		try
		{
			final BufferedWriter vcfBuffer = new BufferedWriter(new FileWriter(fileName, true));
			final ContentResolver cResolver = getContentResolver(); 							   
			String selection = ContactsContract.Data.MIMETYPE + " = 'vnd.android.cursor.item/name'"
				+ " AND " + ContactsContract.Data.CONTACT_ID + " = " + _id;
			final Cursor allContacts = cResolver.query(ContactsContract.Data.CONTENT_URI,//  CONTENT_URI, 
													   null ,
													   selection ,
													   null ,
													   null);
			if (allContacts == null || !allContacts.moveToFirst())
			{
				allContacts.close();
				Function.writeLog("ExportVcfService > No contact find " + _id);
				return false;
			}
			try
			{
				VCardComposer vcf = new VCardComposer(this);
				if (!vcf.init(allContacts)){
					
				}
				else{
					int _count = vcf.getCount();
					if (_count == 0){
						
					}else{
						String v;
						while (!vcf.isAfterLast()) {
							v = vcf.createOneEntry();
							vcfBuffer.append(v);
						}
					}
				}
				vcfBuffer.close();
			}
			catch (IOException e)
			{
				Function.writeLog("ExportVcfService > IOException " + e.toString());
			}
		}
		catch (IOException e)
		{
			Function.writeLog("ExportVcfService > IOException " + e.toString());
			return false;
		}
		return true;
	}
}
