package com.lbw.syncphotocontacts.service;

import java.util.concurrent.TimeUnit;
import android.content.Context;
import android.content.ContentResolver;
import android.content.ContentProviderOperation;
import android.app.IntentService;
import android.content.Intent;
import android.app.PendingIntent;
import android.app.Notification;
import android.app.NotificationManager;
//import android.net.Uri;
//import android.util.Log;
//import java.io.BufferedReader;
//import java.io.FileNotFoundException;
//import java.io.FileReader;
//import java.io.File;
import java.io.IOException;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

//import android.os.AsyncTask;
import android.os.PowerManager;
import android.os.PowerManager.WakeLock;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;

import android.accounts.AccountManager;
import android.accounts.Account;

import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.utils.Function;
//import com.lbw.syncphotocontacts.vcf.Contact;

import com.android.vcard.*;
import com.android.vcard.exception.*;
//import java.io.ByteArrayInputStream;
import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
//import java.util.List;

import android.provider.ContactsContract;
import android.support.v4.util.*;

public class ImportVcfService extends IntentService
{

	private static final int NOTIFICATION_ID = 6000;
	private NotificationManager mNotificationManager;
	private Notification mNotification;
	public static final String ACTION_IMPORTVCFINTENTSERVICE = "com.lbw.syncphotocontacts.service.ImportVcfService.RESPONSE";
	public static final String EXTRA_KEY_OUT = "EXTRA_OUT";
	public static final String EXTRA_KEY_ID = "EXTRA_ID";
	String extraOut = "end";

	public int _index = 0;
	public int _count = 0;
	public final static String BROADCAST_ACTION = "com.lbw.syncphotocontacts.service.ImportVcfService.Broadcast";
	BroadcastReceiver br;


	private SharedPreferences sp;
	private WakeLock wakeLock;
	private boolean isStop = false;

	public ImportVcfService()
	{
		super("ImportVcfService");
	}

	public void onCreate()
	{
		super.onCreate();
		mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
		sp = PreferenceManager.getDefaultSharedPreferences(this);
		PowerManager powerManager = (PowerManager)getSystemService(Context.POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(PowerManager.FULL_WAKE_LOCK, "Full Wake Lock");
		wakeLock.acquire();

		br = new BroadcastReceiver() {
			public void onReceive(Context context, Intent intent)
			{
				if (intent.getStringExtra(EXTRA_KEY_OUT).equals("isStop"))
				{
					isStop = true;
					stopSelf();
				}
			}
		};
		IntentFilter intFilt = new IntentFilter(BROADCAST_ACTION);
		intFilt.addCategory(Intent.CATEGORY_DEFAULT);
		registerReceiver(br, intFilt);

		Function.writeLog("ImportVcfService > onCreate");
	}

	@Override
	public void onDestroy()
	{
		isStop = true;
		mNotificationManager.cancel(NOTIFICATION_ID);
		Function.showNotif(this, getString(R.string.service_string_done, getString(R.string.service_name_sync)).toUpperCase(), NOTIFICATION_ID + 1);
		Intent intentResponse = new Intent();
		intentResponse.setAction(ACTION_IMPORTVCFINTENTSERVICE);
		intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
		intentResponse.putExtra(EXTRA_KEY_OUT, "Destroy");
		intentResponse.putExtra(EXTRA_KEY_ID, "0");
		sendBroadcast(intentResponse);
		Function.writeLog("ImportVcfService > onDestroy");
		unregisterReceiver(br);
		wakeLock.release();
		super.onDestroy();
	}

	@Override
	protected void onHandleIntent(Intent intent)
	{
		String _filename = intent.getStringExtra("_filename");
		String _account = intent.getStringExtra("_account");
		notif(0, 0);
		importVcfNew(_filename, _account);
		Function.writeLog("ImportVcfService > onHandleIntent end " + _filename);
	}

	public void notif(int _count, int _index)
	{
		Intent in = new Intent();
		//in.setAction(ACTION_IMPORTVCFINTENTSERVICE);
		in.setAction(BROADCAST_ACTION);
		in.addCategory(Intent.CATEGORY_DEFAULT);
		in.putExtra(EXTRA_KEY_OUT, "isStop");
		in.putExtra(EXTRA_KEY_ID, "0");
		PendingIntent pIntent = PendingIntent.getBroadcast(this, 911, in, PendingIntent.FLAG_UPDATE_CURRENT);
		mNotification = new Notification.Builder(this)
			.setContentIntent(pIntent)
			.addAction(R.drawable.ic_close, getString(R.string.service_string_stop, "").toUpperCase(), pIntent)
			.setContentTitle(getString(R.string.app_name))
			.setContentText(getString(R.string.service_name_imp_vcf) + " " + Integer.toString(_index) + "/" + Integer.toString(_count))
			.setWhen(System.currentTimeMillis())
			.setSmallIcon(R.drawable.ic_download)
			.setProgress(_count, _index, false)
			.setAutoCancel(true)
			.build();
		mNotification.flags |= Notification.FLAG_FOREGROUND_SERVICE;
		startForeground(NOTIFICATION_ID, mNotification);
		///Function.writeLog("ImportVcfService > notif " + Integer.toString(_index) + "/" + Integer.toString(_count));
	}

	private void importVcfNew(String _filename, String _account)
	{
		Function.writeLog("ImportVcfService > importVcf > start");
		Function.writeLog("ImportVcfService > importVcf > file > [" + _filename + "]");
		Function.writeLog("ImportVcfService > importVcf > account > [" + _account + "]");
		if (_account.isEmpty()) _account = "1|1";
		String aTok[] = _account.split("\\|");
		String _acName = aTok[0];
		String _acType = aTok[1];
		AccountManager am = AccountManager.get(this);
		Account[] accounts = am.getAccounts();
		Account vcfAccount = null;

		final ArrayList<ArrayList<ContentProviderOperation>> operationsList= new ArrayList<ArrayList<ContentProviderOperation>>();
		operationsList.clear();
		for (Account account: accounts)
		{
			if (account.name.equals(_acName) && account.type.equals(_acType))
			{
				vcfAccount = account;
				break;
			}
		}
		if (vcfAccount != null)
		{
			Function.writeLog("ImportVcfService > importVcf > vcfAccount > [" + vcfAccount.name + " <> " + vcfAccount.type + "]");
		}
		else
		{
			Function.writeLog("ImportVcfService > importVcf > vcfAccount > null");
		}
		InputStream is = null;
		try
		{
			is = new BufferedInputStream(new FileInputStream(_filename));
			if (is != null)
			{
				final VCardParser_V21 vcf = new VCardParser_V21();
				final VCardEntryConstructor constructor = new VCardEntryConstructor(VCardConfig.VCARD_TYPE_V21_GENERIC, vcfAccount);
				constructor.addEntryHandler(new VCardEntryHandler() {
						@Override public void onStart()
						{
						}
						@Override public void onEnd()
						{
						}
						@Override
						public void onEntryCreated(VCardEntry entry)
						{
							ContentResolver resolver = getContentResolver();
							final ArrayList<ContentProviderOperation> operationList = new ArrayList<ContentProviderOperation>();
							entry.constructInsertOperations(resolver, operationList);
							operationsList.add(operationList);
						}
					});
				try
				{
					vcf.parse(is, constructor);
				}
				catch (VCardException e)
				{
				}
			}
		}
		catch (IOException e)
		{
			Function.writeLog("ImportVcfService > importVcf > IOException " + e.toString());
		}
		finally
		{
			if (is != null)
			{
				try
				{
					is.close();
				}
				catch (Exception e)
				{
				}
			}
		}

		if (operationsList != null)
		{
			for (int counter = 0; counter < operationsList.size(); counter++)
			{
				notif(operationsList.size(), counter);
				try
				{
					getContentResolver().applyBatch(ContactsContract.AUTHORITY, operationsList.get(counter));
				}
				catch (Exception e)
				{
					Function.writeLog("ImportVcfService > onEntryCreated > IOException " + e.toString());
				}
				if (isStop)
				{
					wakeLock.release();
					Intent intentResponse = new Intent();
					intentResponse.setAction(ACTION_IMPORTVCFINTENTSERVICE);
					intentResponse.addCategory(Intent.CATEGORY_DEFAULT);
					intentResponse.putExtra(EXTRA_KEY_OUT, "END_IMPORT");
					sendBroadcast(intentResponse);
					Function.writeLog("ImportVcfService > importVcf > User is stop !");
					break;
				}
				else
				{
					wakeLock.acquire();
				}
				//try { TimeUnit.MILLISECONDS.sleep(5000); } catch (InterruptedException e) { e.printStackTrace(); }
			}
		}
		else
		{
			Function.writeLog("ImportVcfService > importVcf > operationsList is null !!!");
		}
		wakeLock.release();
		Function.writeLog("ImportVcfService > importVcf > stop");
	}
}

