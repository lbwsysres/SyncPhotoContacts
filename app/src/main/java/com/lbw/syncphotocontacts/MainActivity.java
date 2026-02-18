package com.lbw.syncphotocontacts;
//android:background="?attr/colorPrimary" 
import android.accounts.AccountManager;
import android.accounts.Account;
import android.content.ContentResolver;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.ContactsContract;
import android.util.Log;
import android.widget.AbsListView.OnScrollListener;
import android.app.Activity;
import android.app.NotificationManager;
import android.app.Notification;
import android.support.v7.app.ActionBar;
import android.app.ProgressDialog;
import android.app.ActivityManager;
import android.os.Bundle;
import android.os.AsyncTask;
import android.widget.ListView;
import android.widget.ArrayAdapter;
//import android.widget.SearchView;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.AdapterView;
import android.widget.Toast;
import android.widget.AbsListView;
import android.widget.PopupMenu;
import android.view.View;
import android.view.Menu;
import android.view.MenuItem;
import android.support.v4.view.MenuItemCompat;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.lbw.syncphotocontacts.adapter.SelectUserAdapter;
import com.lbw.syncphotocontacts.adapter.SelectAccountAdapter;
import com.lbw.syncphotocontacts.getset.SelectUser;
import com.lbw.syncphotocontacts.getset.SelectAccount;
import com.lbw.syncphotocontacts.utils.Function;
import com.lbw.syncphotocontacts.utils.OpenFileDialog;

import com.lbw.syncphotocontacts.AlarmReceiver;
import com.lbw.syncphotocontacts.service.UpdateService;
import com.lbw.syncphotocontacts.service.ExportPhotoService;
import com.lbw.syncphotocontacts.service.ExportRingToneService;
import com.lbw.syncphotocontacts.service.ExportVcfService;
import com.lbw.syncphotocontacts.service.ImportPhotoService;
import com.lbw.syncphotocontacts.service.ImportRingToneService;
import com.lbw.syncphotocontacts.service.ImportVcfService;
import com.lbw.syncphotocontacts.service.BatchPhotoService;

import com.lbw.syncphotocontacts.run.Run;

import java.io.IOException;
import java.util.ArrayList;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import android.content.Context;
import android.content.IntentFilter;
import android.content.Intent;
import android.content.BroadcastReceiver;
import java.util.Collections;
import android.graphics.Color;
import java.lang.ArrayIndexOutOfBoundsException;

import android.support.v7.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.support.v7.app.ActionBarActivity;
import android.support.v7.widget.SearchView;
import android.support.v7.widget.SearchView.OnQueryTextListener;

import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarActivity;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.widget.Toolbar;
import android.content.res.Configuration;
import android.support.v7.widget.*;
import android.support.v7.app.AlertDialog;


import com.lbw.syncphotocontacts.service.*;
import android.provider.*;
import java.text.*;
import android.os.*;

public class MainActivity extends ActionBarActivity /*Activity */{
	public final static int SELECT_ALL = 0;
	public final static int SELECT_CLEAR = 1;
	public final static int SELECT_INVERT = 2;
	public final static int FILTER_ALL = 0;
	public final static int FILTER_ALL_PHOTO = 1;
	public final static int FILTER_BIG_PHOTO = 2;
	public final static int FILTER_SMALL_PHOTO = 3;
	public final static int FILTER_NO_PHOTO = 4;
	public final static int FILTER_YES_RINGTONE = 5;
	public final static int FILTER_NO_RINGTONE = 6;
	
	private static final int REQ_CODE_PICK_IMAGE = 1000;
	private static final int REQ_CODE_QUICK_VIEW = 2000;
	private static final int PICKVCFFILE_RESULT_CODE = 3000;

	public static final String UPDATE_SERTVICE_RUN = "ISRUN";

	private NotificationManager mNotificationManager;
	private Notification mNotification;
	private AlarmReceiver alarm;

	ArrayList<SelectUser> allContactList;
	SelectUserAdapter allContactAdapter;

	ArrayList<SelectUser> contactList;
	SelectUserAdapter contactAdapter;
	ListView contactListView;

	ArrayList<SelectAccount> accountList;
	SelectAccountAdapter accountAdapter;
	ListView accountListView;

	//ArrayList<String> macrosList;
	//int macrosIndex;
	//boolean macrosIsWait = false;

	String macrosAccount ="none";
	String macrosFilter = "none";
	String macrosSelect = "none";
	String macrosService = "none";


    Cursor phones;
    ContentResolver resolver;
    SearchView search;

	//ActionBar actBar;

	public String GLOBAL_ACCOUNT = "All";
	public int GLOBAL_FILTER = FILTER_ALL;

	public ProgressDialog mainProgress;

	//TextView timeView;
	public long startTime = 0;
	public long stopTime = 0;
	//public LinearLayout topLay;

	public String oldViewContactId = "0";
	
	private ActionBarDrawerToggle toggle;
	private Toolbar toolbar;
	DrawerLayout drawerLayout;
	

    @Override
    protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
		
		GLOBAL_ACCOUNT = getString(R.string.account_all);
		GLOBAL_FILTER = FILTER_ALL;
		
		toolbar = (Toolbar) findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		drawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
		toggle = new ActionBarDrawerToggle(
			this, 
			drawerLayout,
			//R.drawable.ic_action_action_cached,
			R.string.navigation_drawer_open, 
			R.string.navigation_drawer_close);
		toggle.setDrawerIndicatorEnabled(true);
		
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		getSupportActionBar().setHomeButtonEnabled(true);
		drawerLayout.setDrawerListener(toggle);
		drawerLayout.closeDrawers();
		
		toolbar.setSubtitle(GLOBAL_ACCOUNT);
		//toolbar.setSubtitle("Sub title");
		
		
		mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

		Function.createMyFolder();
		
		Function.writeLog("*************************************");
		Function.writeLog("onCreate");

		mainProgress = new ProgressDialog(this);
		mainProgress.setCancelable(false);
		mainProgress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);

        resolver = this.getContentResolver();
		allContactList = new ArrayList<SelectUser>();

		accountList = new ArrayList<SelectAccount>();
		accountListView = (ListView)findViewById(R.id.account_list);

		contactList = new ArrayList<SelectUser>();
		contactListView = (ListView)findViewById(R.id.contacts_list);

		//Intent i = getIntent();
		//String macros = i.getStringExtra("com.lbw.syncphotocontacts.macros");
		//workMacros(macros);

		getAllContact();
	}

	@Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        toggle.syncState();
    }

	@Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        toggle.onConfigurationChanged(newConfig);
    }
	
	protected void onRestoreInstanceState(Bundle savedInstanceState) {
		super.onRestoreInstanceState(savedInstanceState);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.menu_main, menu);
		search = (SearchView) MenuItemCompat.getActionView(menu.findItem(R.id.searchView));
		search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
				@Override
				public boolean onQueryTextSubmit(String query) {
					return false;
				}
				@Override
				public boolean onQueryTextChange(String newText) {
					contactAdapter.search(newText);
					return false;
				}
			});
		return true;
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		Function.writeLog("onDestroy");
		Function.writeLog("*************************************");
	}

	@Override protected void onResume()
	{
		super.onResume();    
		IntentFilter intentFilter = new IntentFilter();
		intentFilter.addAction(UpdateService.ACTION_UPDATEINTENTSERVICE);
		intentFilter.addAction(ExportPhotoService.ACTION_EXPORTPHOTOINTENTSERVICE);
		intentFilter.addAction(ExportVcfService.ACTION_EXPORTVCFINTENTSERVICE);
		intentFilter.addAction(ExportRingToneService.ACTION_EXPORTRINGTONEINTENTSERVICE);
		intentFilter.addAction(ImportPhotoService.ACTION_IMPORTPHOTOINTENTSERVICE);
		intentFilter.addAction(ImportVcfService.ACTION_IMPORTVCFINTENTSERVICE);
		intentFilter.addAction(ImportRingToneService.ACTION_IMPORTRINGTONEINTENTSERVICE);
		intentFilter.addAction(BatchPhotoService.ACTION_BATCHPHOTOINTENTSERVICE);
		intentFilter.addAction(RingtoneService.ACTION_RINGTONEINTENTSERVICE);
		intentFilter.addAction(AlarmReceiver.ACTION_ALARMINTENTSERVICE);
		intentFilter.addCategory(Intent.CATEGORY_DEFAULT);
		registerReceiver(innerReceiver, intentFilter);
	}

	@Override protected void onPause()
	{
		super.onPause();
		unregisterReceiver(innerReceiver);
	}

	@Override
    protected void onStop() {
        super.onStop();
    }
	
	
	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	public void workMacros(String fileName) {
		
		//Intent intent = new Intent(this, MacrosActivity.class);
		//startActivity(intent);
		
		Function.writeLog("workMacros > fileName > " + fileName);
		macrosAccount = "";
		macrosFilter = "";
		macrosSelect = "";
		macrosService = "";
		if ((fileName == null) || (fileName == "")) return;
		if (!Function.fileExternalExists(fileName)) return;
		File file = new File(fileName);
		try {
			BufferedReader br = new BufferedReader(new FileReader(file));
			String line;
			while ((line = br.readLine()) != null) {
				String aTok[] = line.split("\\$");
				try {
					if (aTok[0].equalsIgnoreCase("account"))	macrosAccount = aTok[1];
					if (aTok[0].equalsIgnoreCase("filter"))		macrosFilter = aTok[1].toLowerCase();
					if (aTok[0].equalsIgnoreCase("select"))		macrosSelect = aTok[1].toLowerCase();
					if (aTok[0].equalsIgnoreCase("service"))	macrosService = aTok[1].toLowerCase();
				} catch (ArrayIndexOutOfBoundsException e) {
					Function.writeLog("workMacros > ArrayIndexOutOfBoundsException > " + e.toString());
				}
			}
			br.close();
		} catch (IOException e) {
			Function.writeLog("workMacros > IOException > " + e.toString());
		}
		Function.writeLog("workMacros > macros > " +  macrosAccount + " | " + macrosFilter + " | " + macrosSelect + " | " + macrosService);

		GLOBAL_ACCOUNT = getString(R.string.account_all);
		GLOBAL_FILTER = FILTER_ALL;

		if ((!macrosAccount.isEmpty()) || (!macrosFilter.isEmpty()) || (!macrosSelect.isEmpty()) || (!macrosService.isEmpty())) {
			// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
			if (macrosAccount.contains("all")) {
				GLOBAL_ACCOUNT = getString(R.string.account_all);
			}
			else {
				GLOBAL_ACCOUNT = macrosAccount;
			}
			// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
			if (macrosFilter.equals("all")) GLOBAL_FILTER = FILTER_ALL;
			if (macrosFilter.equals("allphoto")) GLOBAL_FILTER = FILTER_ALL_PHOTO;
			if (macrosFilter.equals("bigphoto")) GLOBAL_FILTER = FILTER_BIG_PHOTO;
			if (macrosFilter.equals("smallphoto")) GLOBAL_FILTER = FILTER_SMALL_PHOTO;
			if (macrosFilter.equals("nophoto")) GLOBAL_FILTER = FILTER_NO_PHOTO;
			if (macrosFilter.equals("ring")) GLOBAL_FILTER = FILTER_YES_RINGTONE;
			if (macrosFilter.equals("noring")) GLOBAL_FILTER = FILTER_NO_RINGTONE;
			// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
		}
	}

	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	// Get all contact
	public void getAllContact() {

		Function.writeLog("getAllContact > Start");
		String selection = ContactsContract.Data.MIMETYPE + " = 'vnd.android.cursor.item/name'";
		phones = getContentResolver().query(ContactsContract.Data.CONTENT_URI,//  CONTENT_URI, 
											null ,
											selection ,
											null ,
											ContactsContract.Contacts.DISPLAY_NAME + " ASC");
		if (allContactList == null) {
			allContactList = new ArrayList<SelectUser>();
		}
		allContactList.clear();
		Function.writeLog("getAllContact > End");
		getAllContactTask task = new getAllContactTask();
		task.execute();
	}

	public SelectUser getUser(Cursor cur, boolean isCheck) {
		SelectUser user = new SelectUser();
		Bitmap bit_thumb = null;

		String id = cur.getString(cur.getColumnIndex(ContactsContract.Data.CONTACT_ID));
		String name = cur.getString(cur.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));
		String ringtone = cur.getString(cur.getColumnIndex(ContactsContract.Contacts.CUSTOM_RINGTONE));
		String image_photo = cur.getString(cur.getColumnIndex(ContactsContract.Contacts.PHOTO_URI));
		String image_thumb = cur.getString(cur.getColumnIndex(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI));
		String photo_id = cur.getString(cur.getColumnIndex(ContactsContract.Contacts.PHOTO_ID));
		String photo_file_id = cur.getString(cur.getColumnIndex(ContactsContract.Contacts.PHOTO_FILE_ID));
		
		String starred = cur.getString(cur.getColumnIndex(ContactsContract.Contacts.STARRED));
		//String note = cur.getString(cur.getColumnIndex(ContactsContract));

		String account_type = cur.getString(cur.getColumnIndex(ContactsContract.Groups.ACCOUNT_TYPE));
		String account_name = cur.getString(cur.getColumnIndex(ContactsContract.Groups.ACCOUNT_NAME));
		//String account_name = cur.getString(cur.getColumnIndex(ContactsContract.Data.RAW_CONTACT_ID));//   .Contacts.NAME_RAW_CONTACT_ID ));
		String note = "";
		/*try
		{
			String noteWhere = ContactsContract.Data.CONTACT_ID + " = ? AND " + ContactsContract.Data.MIMETYPE + " = ?";
			String[] noteWhereParams = new String[] { id,ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE };
			Cursor cursor = getContentResolver().query(ContactsContract.Data.CONTENT_URI, null,noteWhere, noteWhereParams, null);
			if (cursor.moveToFirst())
			{
				note = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Note.NOTE));
			}

			if (cursor != null && !cursor.isClosed())
			{
				cursor.close();
			}
		}
		catch (Exception e)
		{
		}*/
		
		user.setId(id);
		user.setImageThumb(image_thumb);


		user.setThumb(bit_thumb);
		user.setName(name);

		if ((image_photo == null) || (image_thumb == null)) {
			user.setIsTrumb(true);
		}
		else {
			if (image_photo.equals(image_thumb)) {
				user.setIsTrumb(true);
			}
			else {
				user.setIsTrumb(false);
			}
		}

		if (bit_thumb != null) {
			user.setWidth(bit_thumb.getWidth());
			user.setHeight(bit_thumb.getHeight());
		}

		if (photo_id != null) {
			user.setPhotoId(photo_id);
		}
		else {
			user.setPhotoId("");
		}

		if (photo_file_id != null) {
			user.setPhotoFileId(photo_file_id);
		}
		else {
			user.setPhotoFileId("");
		}
		if (image_photo != null) {
			user.setPhotoUri(image_photo);
		}
		else {
			user.setPhotoUri("");
		}

		if (account_type != null) {
			user.setAccountType(account_type);
		}
		else {
			user.setAccountType("None");
		}
		if (account_name != null) {
			user.setAccountName(account_name);
		}
		else {
			user.setAccountName("None");
		}
		if (ringtone != null){
			user.setRingtone(ringtone);
		}else{
			user.setRingtone("");
		}
		
		if ((starred != null) && (!starred.isEmpty()) && (!starred.equals("0"))){
			user.setStarred(true);
		}else{
			user.setStarred(false);
		}
		
		if ((note != null) && (!note.isEmpty())){
			user.setNote(note);
		}else{
			user.setNote("");
		}
		
		user.setCheckedBox(isCheck);
		return user;
	}

	class getAllContactTask extends AsyncTask<Void, Void, Void> {
		private ArrayList<String> _ac = new ArrayList<String>();
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
			Function.writeLog("getAllContactTask > onPreExecute");
			mainProgress.setTitle(getString(R.string.read_contact));
			mainProgress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
			mainProgress.show();
			startTime = System.currentTimeMillis(); 
        }

        @Override
        protected Void doInBackground(Void... voids) {
			Function.writeLog("getAllContactTask > doInBackground > Start");
			
			_ac.clear();
            if (phones != null) {
				Function.writeLog("getAllContactTask > Contact count - " + phones.getCount());
				_ac.clear();
				//_ac.add(getString(R.string.account_all));
				mainProgress.setMax(phones.getCount());

                while (phones.moveToNext()) {
                    mainProgress.incrementProgressBy(1);
					SelectUser user = getUser(phones, false);
                    allContactList.add(user);
					if (!_ac.contains(user.getAccountName() + "|" + user.getAccountType())) {
						_ac.add(user.getAccountName() + "|" + user.getAccountType());
					}
                }
            }
			else {

            }
            phones.close();

			Function.writeLog("getAllContactTask > doInBackground > End");
            return null;

        }

        @Override
        protected void onPostExecute(Void aVoid) {
			super.onPostExecute(aVoid);
			if (accountList == null) {
				accountList = new ArrayList<SelectAccount>();
			}
			accountList.clear();
			Collections.sort(_ac);
			SelectAccount _account = new SelectAccount();
			_account.setType(SelectAccount.TYPE_MENU);
			_account.setResource(R.drawable.ic_autorenew);
			_account.setAccountName(getString(R.string.account_refresh));
			accountList.add(_account);
			
			_account = new SelectAccount();
			_account.setResource(R.drawable.ic_no);
			_account.setType(SelectAccount.TYPE_ACCOUNT);
			_account.setAccountName(getString(R.string.account_all));
			_account.setAccountType(getString(R.string.account_all_summary));
			accountList.add(_account);
			
			for (int counter = 0; counter < _ac.size(); counter++){
				String _name = "";
				String _type = "";
				String aTok[] = _ac.get(counter).split("\\|");
				try {
					_name = aTok[0];
					_type = aTok[1];
				} catch (ArrayIndexOutOfBoundsException e) {
					Function.writeLog("_account > ArrayIndexOutOfBoundsException > " + e.toString());
				}
				_account = new SelectAccount();
				_account.setResource(R.drawable.ic_no);
				_account.setType(SelectAccount.TYPE_ACCOUNT);
				_account.setAccountName(_name);
				_account.setAccountType(_type);
				accountList.add(_account);
			}
			
			accountAdapter = new SelectAccountAdapter(accountList, MainActivity.this);
			accountListView.setAdapter(accountAdapter);
			
			Function.writeLog("getAllContactTask > onPostExecute > Count = " + allContactList.size());
			stopTime = System.currentTimeMillis();
			//timeView.setText("Time : " + Long.toString(stopTime - startTime) + " ms");
			mainProgress.dismiss();
			createContactList();
			accountListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
					@Override
					public void onItemClick(AdapterView<?> parent, View view, int i, long l) {
						String acc = accountList.get(i).getAccountName();
						if (acc.equals(getString(R.string.account_refresh))){
							getAllContact();
						}else{
							toolbar.setSubtitle(acc + " | " + accountList.get(i).getAccountType());
							GLOBAL_ACCOUNT = acc;
							createContactList();
						}
						drawerLayout.closeDrawers();
					}
				});
        }
    }
	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	public void createContactList() {
		if (contactList == null) {
			contactList = new ArrayList<SelectUser>();
		}
		contactListView.setAdapter(null);
		contactList.clear();
		Function.writeLog("getAllContact > End");
		createContactTask task = new createContactTask();
		//toolbar.setSubtitle(acc + " | " + accountList.get(i).getAccountType())
		task.execute();
	}

	class createContactTask extends AsyncTask<Void, Void, Void> {
		boolean isAccount(SelectUser data) {
			if (GLOBAL_ACCOUNT.contains(getString(R.string.account_all))) {
				return true;
			}
			else {
				if (data.getAccountName().equals(GLOBAL_ACCOUNT)) {
					return true;
				}
			}

			return false;
		}

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
			Function.writeLog("createContactTask > onPreExecute");
			startTime = System.currentTimeMillis();
        }

        @Override
        protected Void doInBackground(Void... voids) {
			Function.writeLog("createContactTask > doInBackground > Start");
			if (contactList == null) {
				contactList = new ArrayList<SelectUser>();
			}
			contactList.clear();
			for (int counter = 0; counter < allContactList.size(); counter++) { 		      
				SelectUser data = allContactList.get(counter);
				switch (GLOBAL_FILTER) {
					case FILTER_ALL:
						if (isAccount(data)) {
							contactList.add(data);
						}
						break;
					case FILTER_ALL_PHOTO:
						if (isAccount(data) && (data.getPhotoId() != "")) { contactList.add(data); }
						break;
					case FILTER_BIG_PHOTO:
						if (isAccount(data) && (data.getPhotoId() != "") && (data.getPhotoFileId() != "")) { contactList.add(data); }
						break;
					case FILTER_SMALL_PHOTO:
						if (isAccount(data) && (data.getPhotoId() != "") && (data.getPhotoFileId() == "")) { contactList.add(data); }
						break;
					case FILTER_NO_PHOTO:
						if (isAccount(data) && (data.getPhotoId() == "") && (data.getPhotoFileId() == "")) { contactList.add(data); }
						break;
					case FILTER_YES_RINGTONE:
						if (isAccount(data) && (!data.getRingtone().isEmpty())) { contactList.add(data); }
						break;
					case FILTER_NO_RINGTONE:
						if (isAccount(data) && (data.getRingtone().isEmpty())) { contactList.add(data); }
						break;
				}
			}
			Function.writeLog("createContactTask > doInBackground > End");
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
			super.onPostExecute(aVoid);
			Function.writeLog("createContactTask > onPostExecute > Start");
			contactAdapter = new SelectUserAdapter(contactList, MainActivity.this);
			contactListView.setAdapter(contactAdapter);
			Function.writeLog("createContactTask > onPostExecute - " + contactList.size());

			stopTime = System.currentTimeMillis();
			//timeView.setText("Time : " + Long.toString(stopTime - startTime) + " ms");

			contactListView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener(){
					@Override
					public boolean onItemLongClick(AdapterView<?> parent, View view, int i, long l) {
						Intent inten = new Intent(Intent.ACTION_VIEW);
						Uri uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_URI, String.valueOf(contactList.get(i).getId()));
						inten.setData(uri);
						inten.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
						inten.putExtra("return-data", true);
						oldViewContactId = contactList.get(i).getId();
						startActivityForResult(inten, REQ_CODE_QUICK_VIEW);
						//getApplicationContext().startActivity(inten);
						return false;
					}
				});


			contactListView.setOnScrollListener(new OnScrollListener() {
					public void onScrollStateChanged(AbsListView view, int scrollState) {
						if (scrollState == AbsListView.OnScrollListener.SCROLL_STATE_FLING) {
							contactAdapter.isStop = true;
						}
						else {
							contactAdapter.isStop = false;
							contactListView.invalidateViews();
						}
					}
					public void onScroll(AbsListView view, int firstVisibleItem,
										 int visibleItemCount, int totalItemCount) {
					}
				});
			Function.writeLog("createContactTask > onPostExecute > End > " + contactList.size());

			if (!macrosSelect.isEmpty()) {
				if (macrosSelect.equals("all")) Select(SELECT_ALL);
				if (macrosSelect.equals("clear")) Select(SELECT_CLEAR);
				if (macrosSelect.equals("invert")) Select(SELECT_INVERT);
				Function.writeLog("createContactTask > onPostExecute > macrosSelect > " + macrosSelect);
			}

			if (!macrosService.isEmpty()) {
				//R.id.menu_run_item_sync:
				//R.id.menu_run_item_export_photo:
				//R.id.menu_run_item_export_vcf:
				//R.id.menu_run_item_import_photo:
				//R.id.menu_run_item_import_vcf:
				//R.id.menu_run_item_set_photo:
				//R.id.menu_run_item_set_ringtone:
				//R.id.menu_run_item_del_photo:
				//R.id.menu_run_item_del_ringtone:
				
				if (macrosService.equals("sync")) runService(R.id.menu_run_item_sync);
				if (macrosService.equals("exportphoto")) runService(R.id.menu_run_item_export_photo);
				if (macrosService.equals("exportvcf")) runService(R.id.menu_run_item_export_vcf);
				if (macrosService.equals("exportring")) runService(R.id.menu_run_item_export_ringtone);
				if (macrosService.equals("importphoto")) runService(R.id.menu_run_item_import_photo);
				if (macrosService.equals("importring")) runService(R.id.menu_run_item_import_ringtone);
				
				//if (macrosService.equals("importvcf")) runImportVcf(file
				//if (macrosService.equals("setphoto")) runService(R.id.menu_run_item_set_photo);
				Function.writeLog("createContactTask > onPostExecute > macrosService > " + macrosService);
				macrosService = "";
			}
        }
    }


	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	class getUpdateContactTask extends AsyncTask<String, Void, Void> {

		@Override
        protected void onPreExecute() {
			Function.writeLog("getUpdateContactTask > onPreExecute");
		}
		@Override
        protected Void doInBackground(String... _id) {
			//Log.e("lbw", _id[0]);
			Function.writeLog("getUpdateContactTask > doInBackground");
			String selection = ContactsContract.Data.MIMETYPE + " = 'vnd.android.cursor.item/name'" +
				" AND " + ContactsContract.Data.CONTACT_ID + " = " + _id[0];
			Cursor cursorUser = getContentResolver().query(ContactsContract.Data.CONTENT_URI,//  CONTENT_URI, 
														   null ,
														   selection ,
														   null ,
														   ContactsContract.Contacts.DISPLAY_NAME + " ASC");

			if (cursorUser != null) {
				cursorUser.moveToFirst();

				SelectUser user = getUser(cursorUser, false);
				for (int counter = 0; counter < contactList.size(); counter++) { 		      
					SelectUser item = contactList.get(counter);

					if (item.getId().equals(user.getId())) {
						if (item.getCheckedBox()) {
							user.setCheckedBox(true);
						}
						contactList.set(counter, user);
						break;
					}
				}
				for (int counter = 0; counter < allContactList.size(); counter++) { 		      
					SelectUser item = allContactList.get(counter);
					if (item.getId().equals(user.getId())) {
						allContactList.set(counter, user);
						break;
					}
				}
			}
			cursorUser.close();
			return null;
		}
		@Override
        protected void onPostExecute(Void aVoid) {
			Function.writeLog("getUpdateContactTask > onPostExecute");
			contactListView.invalidateViews();
		}
	}
	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	public BroadcastReceiver innerReceiver = new BroadcastReceiver(){
		@Override public void onReceive(Context context, Intent intent) {
			//**********************************************************************************
			if (intent.getAction().equals(UpdateService.ACTION_UPDATEINTENTSERVICE)){
				if (intent.getStringExtra(UpdateService.EXTRA_KEY_OUT).equals("Handle")){
					getUpdateContactTask task = new getUpdateContactTask();
					task.execute(intent.getStringExtra(UpdateService.EXTRA_KEY_ID));
					Function.writeLog("onReceive innerReceiver > UpdateService > Handle");
				}
			}
			//**********************************************************************************
			if (intent.getAction().equals(ExportPhotoService.ACTION_EXPORTPHOTOINTENTSERVICE)){
				
			}
			//**********************************************************************************
			if (intent.getAction().equals(ExportVcfService.ACTION_EXPORTVCFINTENTSERVICE)){

			}
			//**********************************************************************************
			if (intent.getAction().equals(ImportPhotoService.ACTION_IMPORTPHOTOINTENTSERVICE)){
				if (intent.getStringExtra(ImportPhotoService.EXTRA_KEY_OUT).equals("Handle")){
					getUpdateContactTask task = new getUpdateContactTask();
					task.execute(intent.getStringExtra(ImportPhotoService.EXTRA_KEY_ID));
					Function.writeLog("onReceive innerReceiver > ImportPhotoService > Handle");
				}
			}
			//**********************************************************************************
			if (intent.getAction().equals(ImportRingToneService.ACTION_IMPORTRINGTONEINTENTSERVICE)){
				if (intent.getStringExtra(ImportRingToneService.EXTRA_KEY_OUT).equals("Handle")){
					getUpdateContactTask task = new getUpdateContactTask();
					task.execute(intent.getStringExtra(ImportRingToneService.EXTRA_KEY_ID));
					Function.writeLog("onReceive innerReceiver > ImportRingToneService > Handle");
				}
			}
			//**********************************************************************************
			if (intent.getAction().equals(ImportVcfService.ACTION_IMPORTVCFINTENTSERVICE)){
				if (intent.getStringExtra(ImportVcfService.EXTRA_KEY_OUT).equals("END_IMPORT")){
					getAllContact();
					Function.writeLog("onReceive innerReceiver > ImportVcfService > END_IMPORT");
				}
			}
			//**********************************************************************************
			if (intent.getAction().equals(BatchPhotoService.ACTION_BATCHPHOTOINTENTSERVICE)){
				if (intent.getStringExtra(BatchPhotoService.EXTRA_KEY_OUT).equals("Handle")){
					getUpdateContactTask task = new getUpdateContactTask();
					task.execute(intent.getStringExtra(BatchPhotoService.EXTRA_KEY_ID));
					Function.writeLog("onReceive innerReceiver > BatchPhotoService > Handle");
				}
			}
			//**********************************************************************************
			if (intent.getAction().equals(RingtoneService.ACTION_RINGTONEINTENTSERVICE)){
				if (intent.getStringExtra(RingtoneService.EXTRA_KEY_OUT).equals("Handle")){
					getUpdateContactTask task = new getUpdateContactTask();
					task.execute(intent.getStringExtra(RingtoneService.EXTRA_KEY_ID));
					Function.writeLog("onReceive innerReceiver > BatchPhotoService > Handle");
				}
			}
			//**********************************************************************************
			if (intent.getAction().equals(AlarmReceiver.ACTION_ALARMINTENTSERVICE)){
				workMacros(intent.getStringExtra(AlarmReceiver.EXTRA_KEY_OUT));
				getAllContact();
				Function.writeLog("onReceive innerReceiver > AlarmReceiver");
			}
			//**********************************************************************************
			
			Function.writeLog("onReceive innerReceiver - " + intent.getAction());
		}
	};
	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		switch (requestCode) {
			case REQ_CODE_PICK_IMAGE:
				if (resultCode == RESULT_OK) {
					/*final Bundle extras = data.getExtras();
					Bitmap photo = extras.getParcelable("data");
					Function.storeImage(photo, "batchphoto");*/
					Run.setPhoto(contactList, this, "batchphoto", false);
				}
				break;
		}
	}
	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	public boolean runServiceQuery(final int _service, final boolean _return0)
	{
		Function.writeLog("runServiceQuery [" + Integer.toString(_service) + "],[" + Boolean.toString(_return0) + "]");
		int _countselect = 0;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox()) _countselect++;
		}
		Function.writeLog("runServiceQuery > _countselect [" + Integer.toString(_countselect) + "]");
		if ((_return0) && (_countselect < 1))
		{
			Toast.makeText(this, getString(R.string.no_contact_select), Toast.LENGTH_SHORT).show();
			Function.writeLog("runServiceQuery > _return0 RETURN");
			return false;
		}
		String _message = "";
		switch (_service)
		{
			case R.id.menu_run_item_sync:
				_message = getString(R.string.service_name_sync);
				break;
			case R.id.menu_run_item_export_photo:
				_message = getString(R.string.service_name_exp_photo);
				break;
			case R.id.menu_run_item_export_vcf:
				_message = getString(R.string.service_name_exp_vcf);
				break;
			case R.id.menu_run_item_export_ringtone:
				_message = getString(R.string.service_name_exp_ringtone);
				break;
			/*case R.id.menu_run_item_export_calllog:
				_message = getString(R.string.service_name_exp_calllog);
				break;
			case R.id.menu_run_item_export_smslog:
				_message = getString(R.string.service_name_exp_smslog);
				break;*/
			case R.id.menu_run_item_import_photo:
				_message = getString(R.string.service_name_imp_photo);
				break;
			case R.id.menu_run_item_import_vcf:
				_message = getString(R.string.service_name_imp_vcf);
				break;
			case R.id.menu_run_item_import_ringtone:
				_message = getString(R.string.service_name_imp_ringtone);
				break;
			case R.id.menu_run_item_set_photo:
				_message = getString(R.string.service_name_set_photo);
				break;
			case R.id.menu_run_item_set_ringtone:
				_message = getString(R.string.service_name_set_photo);
				break;
			case R.id.menu_run_item_del_photo:
				_message = getString(R.string.service_name_del_ringtone);
				break;
			case R.id.menu_run_item_del_ringtone:
				_message = getString(R.string.service_name_set_ringtone);
				break;
			default:
				_message = "";
		}
		if (_message.isEmpty())
		{
			Function.writeLog("runServiceQuery > _message isEmpty RETURN");
			return false;
		}
		_message = _message.toUpperCase();
		AlertDialog.Builder adb = new AlertDialog.Builder(this);
		adb.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
				public void onClick(DialogInterface dialog, int which){
					Function.writeLog("runServiceQuery > onClicPositive");
					runService(_service);
				}});
		adb.setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() { 
				public void onClick(DialogInterface dialog, int which){ 
					Function.writeLog("runServiceQuery > onClicNegative");
				}});
		adb.setMessage(getString(R.string.service_string_query, _message).toUpperCase());
		adb.show();
		Function.writeLog("runServiceQuery > END");
		return true;
	}
	
	public void runService(final int _service){
		Function.writeLog("runService [" + Integer.toString(_service) + "]");
		int _cselect = 0;
		int _index = 0;
		for (int counter = 0; counter < contactList.size(); counter++)
		{ 		      
			SelectUser data = contactList.get(counter);
			if (data.getCheckedBox()) _cselect++;
		}
		final int _countselect = _cselect;
		switch (_service)
		{
			case R.id.menu_run_item_sync:
				Run.Sync(contactList, this);
				break;
			case R.id.menu_run_item_export_photo:
				Run.ExportPhoto(contactList, this);
				break;
			case R.id.menu_run_item_export_vcf:
				String _filename = Function.getVcfFileDateTime();
				Run.ExportVcf(contactList, this, _filename);
				break;
			case R.id.menu_run_item_export_ringtone:
				Run.ExportRingTone(contactList, this);
				break;
			/*case R.id.menu_run_item_export_calllog:
				//Run.ExportRingTone(contactList, this);
				Run.logCallLog(this);
				break;
			case R.id.menu_run_item_export_smslog:
				///Run.ExportRingTone(contactList, this);
				break;*/
			case R.id.menu_run_item_import_photo:
				Run.ImportPhoto(contactList, this);
				break;
			case R.id.menu_run_item_import_vcf:
				final ArrayList<String> _ac = new ArrayList<String>();
				AccountManager am = AccountManager.get(this);
				Account[] accounts = am.getAccounts();
				_ac.clear();
				_ac.add(getString(R.string.service_imp_vcf_account_phone));
				for(Account account: accounts)
				{
					_ac.add(account.name +"|" + account.type);
					if(account.type.equalsIgnoreCase("com.google"))
					{
						//Function.writeLog(_ac);
					}
				}
				OpenFileDialog fileDialogVcf = new OpenFileDialog(this)
                    .setFilter(".*\\.vcf")
					.setPath(Function.VcfDir)
                    .setOpenDialogListener(new OpenFileDialog.OpenDialogListener() {
                        @Override
                        public void OnSelectedFile(final String fileName) {
							if ((_ac != null) || (_ac.size()> 0)){
								AlertDialog.Builder adb = new AlertDialog.Builder(getApplicationContext());
								ArrayAdapter<String> _adapter = new ArrayAdapter<String>(getApplicationContext(), R.layout.account_vcf, _ac);
								adb.setSingleChoiceItems(_adapter, -1, new DialogInterface.OnClickListener() {
										public void onClick(DialogInterface dialog, int which)
										{

										}});
								adb.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
										public void onClick(DialogInterface dialog, int which)
										{
											ListView lv = ((AlertDialog) dialog).getListView();
											String _getacc = _ac.get(lv.getCheckedItemPosition());
											if (_getacc.equals(getString(R.string.service_imp_vcf_account_phone))){
												_getacc = "";
											}
											Run.importVcf(getApplicationContext(), fileName, _getacc);
										}});
								adb.setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() {
										public void onClick(DialogInterface dialog, int which)
										{

										}});

								adb.show();
							}else{
								Run.importVcf(getApplicationContext(), fileName, "");
							}
                        }
                    });
				fileDialogVcf.show();
				break;
			case R.id.menu_run_item_import_ringtone:
				Run.ImportRingTone(contactList, this);
				//Function.showProDialog(this);
				//String _filename = Function.getVcfFileDateTime();
				//Run.ExportVcf(contactList, this, _filename);
				break;
			case R.id.menu_run_item_set_photo:
				int width = getWindowManager().getDefaultDisplay().getWidth();
				int height = getWindowManager().getDefaultDisplay().getHeight();
				int size = 0;
				if (width < height) {size = width;} else {size = height;}
				Toast.makeText(this, Integer.toString(size), Toast.LENGTH_SHORT).show();
				Intent i = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
				i.putExtra("output", Uri.fromFile(new File(Environment.getExternalStorageDirectory() + Function.PhotoDir,"batchphoto.png")));
				i.putExtra("crop", "true");
				i.putExtra("aspectX", 0);
				i.putExtra("aspectY", 0);
				i.putExtra("outputX", size);
				i.putExtra("outputY", size);
				//i.putExtra("scale", true);
				//i.putExtra("outputFormat", Bitmap.CompressFormat.PNG.toString());
				//i.putExtra("noFaceDetection", false); 
				//i.putExtra("return-data", true);
				startActivityForResult(i, REQ_CODE_PICK_IMAGE);
				break;
			case R.id.menu_run_item_set_ringtone:
				OpenFileDialog fileDialogRingtone = new OpenFileDialog(this)
                    .setFilter(".*\\.mp3")
                    .setOpenDialogListener(new OpenFileDialog.OpenDialogListener() {
                        @Override
                        public void OnSelectedFile(final String fileName) {
							int _index = 0;
							for (int counter = 0; counter < contactList.size(); counter++) { 		      
								SelectUser usdata = contactList.get(counter);
								if (usdata.getCheckedBox()) {
									_index++;
									Run.setRingtone(contactList, getApplicationContext(), fileName);
								}
							}
                        }
                    });
				fileDialogRingtone.show();
				break;
			case R.id.menu_run_item_del_photo:
				//Run.setRingtone(contactList, getApplicationContext(), "delete");
				Run.setPhoto(contactList, this, "batchphoto", true);
				break;
			case R.id.menu_run_item_del_ringtone:
				Run.setRingtone(contactList, getApplicationContext(), "delete");
				break;
			case R.id.menu_run_item_run_macros:
				OpenFileDialog fileDialogMacros = new OpenFileDialog(this)
                    .setFilter(".*\\.txt")
					.setPath(Function.MacrosDir)
                    .setOpenDialogListener(new OpenFileDialog.OpenDialogListener() {
                        @Override
                        public void OnSelectedFile(String fileName) {
							workMacros(fileName);
							createContactList();
                        }
                    });
				fileDialogMacros.show();
				break;
			default:
				
		}
		Function.writeLog("runService > END");
	}
	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		if (toggle.onOptionsItemSelected(item))
			return true;
		
		switch (item.getItemId()) {
			case android.R.id.home:
				break;
			//**********************************************************************
			case R.id.menu_filter_item_all_contact:
				GLOBAL_FILTER = FILTER_ALL; createContactList();
				break;
			case R.id.menu_filter_item_all_photo:
				GLOBAL_FILTER = FILTER_ALL_PHOTO; createContactList();
				break;
			case R.id.menu_filter_item_big_photo:
				GLOBAL_FILTER = FILTER_BIG_PHOTO; createContactList();
				break;
			case R.id.menu_filter_item_small_photo:
				GLOBAL_FILTER = FILTER_SMALL_PHOTO; createContactList();
				break;
			case R.id.menu_filter_item_no_photo:
				GLOBAL_FILTER = FILTER_NO_PHOTO; createContactList();
				break;
			case R.id.menu_filter_item_yes_ringtone:
				GLOBAL_FILTER = FILTER_YES_RINGTONE; createContactList();
				break;
			case R.id.menu_filter_item_no_ringtone:
				GLOBAL_FILTER = FILTER_NO_RINGTONE; createContactList();
				break;
			//**********************************************************************
			case R.id.menu_select_item_all:
				Select(SELECT_ALL);
				break;
			case R.id.menu_select_item_clear:
				Select(SELECT_CLEAR);
				break;
			case R.id.menu_select_item_invert:
				Select(SELECT_INVERT);
				break;
			//**********************************************************************
			case R.id.menu_run_item_sync:
			case R.id.menu_run_item_export_photo:
			case R.id.menu_run_item_export_vcf:
			case R.id.menu_run_item_export_ringtone:
			case R.id.menu_run_item_import_photo:
			case R.id.menu_run_item_import_ringtone:
			case R.id.menu_run_item_set_photo:
			case R.id.menu_run_item_del_photo:
			case R.id.menu_run_item_set_ringtone:
			case R.id.menu_run_item_del_ringtone:
				runServiceQuery(item.getItemId(), true);
				break;
			case R.id.menu_run_item_import_vcf:
				runServiceQuery(item.getItemId(), false);
				break;
			case R.id.menu_run_item_run_macros:
				runService(item.getItemId());
				break;
			//**********************************************************************
			case R.id.menu_main_item_setting:
				startActivity(new Intent(this, PrefActivity.class));
				break;
			case R.id.menu_main_item_about:
				Function.showAboutDialog(this);
				break;
		}
		return super.onOptionsItemSelected(item);
	}
	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	public void Select(int type) {
		if (contactList.size() < 0) {return;}
		for (int counter = 0; counter < contactList.size(); counter++) { 		      
			SelectUser data = contactList.get(counter);
			switch (type) {
				case SELECT_ALL:
					data.setCheckedBox(true);
					break;
				case SELECT_CLEAR:
					data.setCheckedBox(false);
					break;
				case SELECT_INVERT:
					if (data.getCheckedBox()) {
						data.setCheckedBox(false);
					}
					else {
						data.setCheckedBox(true);
					}
					break;
			}
			contactList.set(counter, data);
		}
		contactListView.invalidateViews();
	}
	//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
	private boolean isMyServiceRunning(Class<?> serviceClass) {
		ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
		for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
			if (serviceClass.getName().equals(service.service.getClassName())) {
				return true;
			}
		}
		return false;
	}
}
