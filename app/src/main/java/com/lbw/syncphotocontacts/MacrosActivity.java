package com.lbw.syncphotocontacts;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.os.Environment;
import android.util.Log;

import com.lbw.syncphotocontacts.MainActivity;
import com.lbw.syncphotocontacts.utils.Function;

import com.android.vcard.VCardComposer;
import android.provider.ContactsContract;
import android.provider.ContactsContract.Contacts;
import android.provider.ContactsContract.RawContactsEntity;
import android.net.Uri;
import android.content.ContentResolver;
import android.database.Cursor;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;


import android.widget.*;

public class MacrosActivity extends  Activity
{
	@Override
    protected void onCreate(Bundle savedInstanceState) 
    {
        super.onCreate(savedInstanceState);
		if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
			String fileName = Environment.getExternalStorageDirectory().getAbsolutePath();
			fileName = fileName + Function.MacrosDir + "/main.txt";
			Intent intent = new Intent(MacrosActivity.this, MainActivity.class);
			intent.putExtra("com.lbw.syncphotocontacts.macros", fileName);
			startActivity(intent);
		}
		finish();
    }
}
