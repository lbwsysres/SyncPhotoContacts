package com.lbw.syncphotocontacts;

import android.os.Bundle;
import android.preference.PreferenceActivity;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.SharedPreferences.Editor;
import android.preference.PreferenceManager;
import android.content.SharedPreferences;
import android.preference.EditTextPreference;
import android.preference.Preference;
import android.util.Log;
import android.app.TimePickerDialog;
import java.util.Date;

import android.preference.*;
import android.widget.*;
import java.sql.*;



import com.lbw.syncphotocontacts.AlarmReceiver;
import com.lbw.syncphotocontacts.utils.OpenFileDialog;
import com.lbw.syncphotocontacts.utils.Function;

public class PrefActivity extends PreferenceActivity implements TimePickerDialog.OnTimeSetListener, OnSharedPreferenceChangeListener{
	private static final String KEY_TIME_CONTACT = "timeShowContact";
	private static final String KEY_MACROS_TIME = "macrosTime";
	private static final String KEY_MACROS_NAME = "macrosName";
	
	private AlarmReceiver alarm;
	private SharedPreferences sp;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		alarm = new AlarmReceiver();
		sp = PreferenceManager.getDefaultSharedPreferences(this);
		addPreferencesFromResource(R.xml.pref);
	}

	@Override
    protected void onResume(){
        super.onResume();
        getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
        updatePreference(KEY_TIME_CONTACT);
		updatePreference(KEY_MACROS_TIME);
		updatePreference(KEY_MACROS_NAME);
    }

    @Override
    protected void onPause() {
        super.onPause();
        getPreferenceScreen().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences,String key) {
        updatePreference(key);
    }

	@Override
	protected void onDestroy() {
		//Toast.makeText(this, "onDestroy", Toast.LENGTH_SHORT).show();
		//alarm.setAlarm(this, "alarmMacros");
		super.onDestroy();
	}

    private void updatePreference(String key){
        if (key.equals(KEY_TIME_CONTACT)){
            Preference preference = findPreference(key);
            if (preference instanceof EditTextPreference){
                EditTextPreference editTextPreference =  (EditTextPreference)preference;
                if (editTextPreference.getText().trim().length() > 0){
					int time = Integer.parseInt(editTextPreference.getText());
					if (time < 2) time = 2;
					editTextPreference.setText(String.valueOf(time));
                    editTextPreference.setSummary(getString(R.string.pref_timeShowContact_summary) 
												  + " " + editTextPreference.getText()
												  + " " + getString(R.string.pref_timeShowContact_post));
                }else{
                    editTextPreference.setSummary("");
                }
            }
        }
		
		if (key.equals(KEY_MACROS_TIME)){
            Preference preference = findPreference("macrosTime");
            if (preference instanceof Preference){
                Preference editPreference = (Preference)preference;
				//long time = sp.getLong("macrosTime", 0);
				Time t = new Time(sp.getLong("macrosTime", 0));
				editPreference.setSummary(getString(R.string.pref_macros_time_summarry) + " " + t.toString());
            }
        }
		
		if (key.equals(KEY_MACROS_NAME)){
            Preference preference = findPreference("macrosName");
            if (preference instanceof Preference){
				Preference editPreference = (Preference)preference;
				if (sp.getString("macrosName", "").isEmpty()){
					editPreference.setSummary(getString(R.string.pref_macros_name_summarry));
				}else{
					editPreference.setSummary(sp.getString("macrosName", ""));
				}
            }
        }
    }

	@Override
	public boolean onPreferenceTreeClick(PreferenceScreen preferenceScreen, Preference preference) {
		if (preference.getKey().equals("macrosTime")){
			Time t = new Time(sp.getLong("macrosTime", 0));
			new TimePickerDialog(this, this, t.getHours(), t.getMinutes(), true).show();
		}
		if (preference.getKey().equals("macrosName")){
			//Time t = new Time(sp.getLong("macrosTime", 0));
			//new TimePickerDialog(this, this, t.getHours(), t.getMinutes(), true).show();
			OpenFileDialog fileDialogMacros = new OpenFileDialog(this)
				.setFilter(".*\\.txt")
				.setPath(Function.MacrosDir)
				.setOpenDialogListener(new OpenFileDialog.OpenDialogListener() {
					@Override
					public void OnSelectedFile(String fileName) {
						Editor editor = sp.edit();
						editor.putString("macrosName", fileName);
						editor.apply();
					}
				});
			fileDialogMacros.show();
		}
		
		return super.onPreferenceTreeClick(preferenceScreen, preference);
	}
	
	@Override
	public void onTimeSet(TimePicker p1, int p2, int p3) {
		Time t = new Time(0);
		t.setHours(p2);
		t.setMinutes(p3);
		Editor editor = sp.edit();
		editor.putLong("macrosTime", t.getTime());
		editor.apply();
	}
	
	
	
	
	
}
