package com.lbw.syncphotocontacts.run;

import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.service.*;
import com.lbw.syncphotocontacts.getset.SelectUser;
import com.lbw.syncphotocontacts.utils.Function;

import android.content.Context;
import android.content.Intent;
import android.accounts.Account;

import android.provider.CallLog;
import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;


import java.util.ArrayList;

public class Run
{
	public static void Sync(final ArrayList<SelectUser> contactList, final Context context)
	{
		int _count = 0;
		int _index = 0;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_count++;
			}
		}
		if (_count == 0) return;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_index++;
				context.startService(new Intent(context, UpdateService.class)
									 .putExtra("_id", data.getId())
									 .putExtra("_count", _count)
									 .putExtra("_index", _index)
									 );
			}
		}
	}
	//********************************************************************************************************************************************
	public static void ExportPhoto(final ArrayList<SelectUser> contactList, final Context context)
	{
		int _count = 0;
		int _index = 0;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_count++;
			}
		}
		if (_count == 0) return;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if ((data.getCheckedBox()) && (data.getPhotoUri() != ""))
			{
				_index++;
				context.startService(new Intent(context, ExportPhotoService.class)
									 .putExtra("_id", data.getId())
									 .putExtra("_name", data.getName())
									 .putExtra("_photouri", data.getPhotoUri())
									 .putExtra("_count", _count)
									 .putExtra("_index", _index));
			}
		}
	}
	//********************************************************************************************************************************************
	public static void ExportRingTone(final ArrayList<SelectUser> contactList, final Context context)
	{
		int _count = 0;
		int _index = 0;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_count++;
			}
		}
		if (_count == 0) return;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if ((data.getCheckedBox()) && (data.getRingtone() != ""))
			{
				_index++;
				context.startService(new Intent(context, ExportRingToneService.class)
									 .putExtra("_id", data.getId())
									 .putExtra("_name", data.getName())
									 .putExtra("_ringtone", data.getRingtone())
									 .putExtra("_count", _count)
									 .putExtra("_index", _index));
			}
		}
	}
	//********************************************************************************************************************************************
	public static void ExportVcf(final ArrayList<SelectUser> contactList, final Context context, final String _filename)
	{
		int _count = 0;
		int _index = 0;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_count++;
			}
		}
		if (_count == 0) return;
		//String _filenameoutvcf = Function.getVcfFileDateTime();
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_index++;
				context.startService(new Intent(context, ExportVcfService.class)
									 .putExtra("_id", data.getId())
									 .putExtra("_filename", _filename)
									 .putExtra("_count", _count)
									 .putExtra("_index", _index));
			}
		}
	}
	//********************************************************************************************************************************************
	public static void ImportPhoto(final ArrayList<SelectUser> contactList, final Context context)
	{
		int _count = 0;
		int _index = 0;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_count++;
			}
		}
		if (_count == 0) return;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_index++;
				context.startService(new Intent(context, ImportPhotoService.class)
									 .putExtra("_id", data.getId())
									 .putExtra("_name", data.getName())
									 .putExtra("_count", _count)
									 .putExtra("_index", _index));
			}
		}
	}
	//********************************************************************************************************************************************
	public static void ImportRingTone(final ArrayList<SelectUser> contactList, final Context context)
	{
		int _count = 0;
		int _index = 0;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_count++;
			}
		}
		if (_count == 0) return;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if ((data.getCheckedBox()) && (data.getRingtone() != ""))
			{
				_index++;
				context.startService(new Intent(context, ImportRingToneService.class)
									 .putExtra("_id", data.getId())
									 .putExtra("_name", data.getName())
									 .putExtra("_count", _count)
									 .putExtra("_index", _index));
			}
		}
	}
	//********************************************************************************************************************************************
	public static void importVcf(final Context context, final String _filename, final String _account)
	{
		context.startService(new Intent(context, ImportVcfService.class)
							 .putExtra("_time", 100)
							 .putExtra("_id", 1)
							 .putExtra("_filename", _filename)
							 .putExtra("_account", _account));
	}
	//********************************************************************************************************************************************
	public static void setPhoto(final ArrayList<SelectUser> contactList, final Context context, final String _filename, boolean _isdelete)
	{
		int _count = 0;
		int _index = 0;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_count++;
			}
		}
		if (_count == 0) return;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser usdata = contactList.get(counter);
			if (usdata.getCheckedBox())
			{
				_index++;
				context.startService(new Intent(context, BatchPhotoService.class)
									 .putExtra("_id", usdata.getId())
									 .putExtra("_namefile", _filename)
									 .putExtra("_count", _count)
									 .putExtra("_index", _index)
									 .putExtra("_isdelete", _isdelete));
			}
		}
	}
	//********************************************************************************************************************************************
	public static void setRingtone(final ArrayList<SelectUser> contactList, final Context context, final String _filename)
	{
		int _count = 0;
		int _index = 0;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox())
			{
				_count++;
			}
		}
		if (_count == 0) return;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser usdata = contactList.get(counter);
			if (usdata.getCheckedBox())
			{
				_index++;
				context.startService(new Intent(context, RingtoneService.class)
									 .putExtra("_id", usdata.getId())
									 .putExtra("_filename", _filename)
									 .putExtra("_count", _count)
									 .putExtra("_index", _index));
			}
		}
	}
	//********************************************************************************************************************************************
	public static void logCallLog(final Context context) {
		long dialed;
		String columns[]=new String[] {
			CallLog.Calls._ID, 
			CallLog.Calls.NUMBER, 
			CallLog.Calls.DATE, 
			CallLog.Calls.DURATION, 
			CallLog.Calls.TYPE,
			CallLog.Calls.PHONE_ACCOUNT_ID};
		Cursor c;
		c = context.getContentResolver().query(Uri.parse("content://call_log/calls"),
									   columns, null, null, "Calls._ID DESC"); //last record first
		while (c.moveToNext()) {
			dialed=c.getLong(c.getColumnIndex(CallLog.Calls.DATE));                 
			Function.writeLog("type: " + c.getString(4) + "Call to number: "+c.getString(1)+" ID: " + c.getString(5));
		
		}
	}
	//********************************************************************************************************************************************

	//********************************************************************************************************************************************

	//********************************************************************************************************************************************
}
