package com.lbw.syncphotocontacts.utils;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Button;
import com.lbw.syncphotocontacts.R;
import java.io.File;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.FileOutputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.io.OutputStream;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.view.View.OnClickListener;
import android.app.Notification;
import android.app.NotificationManager;

import android.support.v7.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import java.nio.channels.*;
import java.io.*;
//import android.content.DialogInterface.OnClickListener;

public class Function{
	
	final String LOG_TAG = "lbw";

	final String FILENAME = "file";

	final String DIR_SD = "MyFiles";
	final String FILENAME_SD = "fileSD";
	
	
	public static String AppDir = "/SyncPhotoContacts";
	public static String PhotoDir = AppDir + "/Photo";
	public static String LogDir = AppDir + "/Log";
	public static String VcfDir = AppDir + "/Vcf";
	public static String ZipDir = AppDir + "/Zip";
	public static String CloudDir = AppDir + "/Cloud";
	public static String ContactsDir = AppDir + "/Contact";
	public static String MacrosDir = AppDir + "/Macros";
	public static String RingtoneDir = AppDir + "/Ringtone";
	
	public static String LogFileName = "log.txt";
	
	
	
	public static void showNotif(Context context, String text, int number) {
		//mNotificationManager.cancel(NOTIFICATION_ID);
		NotificationManager mNotificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
		Notification mNotification = new Notification.Builder(context.getApplicationContext())
			.setContentTitle(context.getString(R.string.app_name))
			.setContentText(text)
			.setWhen(System.currentTimeMillis())
			.setAutoCancel(true)
			.setSmallIcon(R.drawable.ic_check)
			.setDefaults(Notification.DEFAULT_ALL)
			.build();
		mNotificationManager.notify(number, mNotification);
	}
	
	public static boolean fileExternalExists(String sdPath, String file){
		if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
			Log.d("lbw", "No SD: " + Environment.getExternalStorageState());
			return false;
		}
		//File sdPath = Environment.getExternalStorageDirectory(); 				// получаем путь к SD
		//sdPath = new File(sdPath.getAbsolutePath());
		File sdFile = new  File(sdPath, file);
		return (sdFile.exists());
	}
	
	public static boolean fileExternalExists(String file){
		if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
			Log.d("lbw", "No SD: " + Environment.getExternalStorageState());
			return false;
		}
		//File sdPath = Environment.getExternalStorageDirectory(); 				// получаем путь к SD
		//sdPath = new File(sdPath.getAbsolutePath());
		File sdFile = new  File(file);
		return (sdFile.exists());
	}
	
	
	public static boolean createDir(String dir){
		if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
			Log.d("lbw", "SD-карта не доступна: " + Environment.getExternalStorageState());
			return false;
		}																		// проверяем доступность SD
		File sdPath = Environment.getExternalStorageDirectory(); 				// получаем путь к SD
		sdPath = new File(sdPath.getAbsolutePath() + dir);				// добавляем свой каталог к пути
		sdPath.mkdirs();
		return true;
	}
	
	public static void writeLog(String str){
		final String LOG_TAG = "lbw";
	
		if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
			Log.d(LOG_TAG, "No SD : " + Environment.getExternalStorageState());
			return;
		}																		// проверяем доступность SD
		File sdPath = Environment.getExternalStorageDirectory(); 				// получаем путь к SD
		sdPath = new File(sdPath.getAbsolutePath() + LogDir);				// добавляем свой каталог к пути
		sdPath.mkdirs(); 														// создаем каталог
		File sdFile = new  File(sdPath, LogFileName); 						// формируем объект File, который содержит путь к файлу
		if(sdFile.length() > (64 * 1024)){
			sdFile.delete();
		}
		try {
			BufferedWriter bw = new BufferedWriter(new FileWriter(sdFile, true));		// открываем поток для записи
			bw.write(getDateTime() + " | " + str + "\r\n");														// пишем данные
			bw.close();															// закрываем поток
			//Log.d(LOG_TAG, "File save : " + sdFile.getAbsolutePath());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public static String getDateTime() {
		// get date time in custom format
		SimpleDateFormat sdf = new SimpleDateFormat(
			//"[dd/MM/yyyy - HH:mm:ss:ssss]", Locale.getDefault());
			"[HH:mm:ss:SSS]", Locale.getDefault());
			
		return sdf.format(new Date());
	}
	
	public static String getVcfFileDateTime() {
		// get date time in custom format
		SimpleDateFormat sdf = new SimpleDateFormat(
			//"[dd/MM/yyyy - HH:mm:ss:ssss]", Locale.getDefault());
			"ddMMyy_HHmmss", Locale.getDefault());

		return sdf.format(new Date());
	}
	
	public static boolean storeImage(Bitmap imageData, String filename) {
		if(imageData == null){
			Function.writeLog("Function > storeImage > imageData == null");
			return false;
		}

		if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
			//Log.d(LOG_TAG, "No SD : " + Environment.getExternalStorageState());
			Function.writeLog("Function > storeImage > no SD: " + Environment.getExternalStorageState());
			return false;
		}																		// проверяем доступность SD
		File sdPath = Environment.getExternalStorageDirectory(); 				// получаем путь к SD
		sdPath = new File(sdPath.getAbsolutePath() + Function.PhotoDir);		// добавляем свой каталог к пути
		sdPath.mkdirs(); 														// создаем каталог

		try {
			String filePath = sdPath.toString() + "/" + filename + ".png";
			FileOutputStream fileOutputStream = new FileOutputStream(filePath);
			BufferedOutputStream bos = new BufferedOutputStream(fileOutputStream);
			imageData.compress(Bitmap.CompressFormat.PNG, 100, bos);
			//Log.i(LOG_TAG, "saving image file: " + filePath);
			Function.writeLog("Function > storeImage > saving image file: " + filePath);
			bos.flush();
			bos.close();
		} catch (FileNotFoundException e) {
			//Log.w(LOG_TAG, "Error saving image file: " + e.getMessage());
			Function.writeLog("Function > storeImage > " + e.getMessage());
			return false;
		} catch (IOException e) {
			//Log.w(LOG_TAG, "Error saving image file: " + e.getMessage());
			Function.writeLog("Function > storeImage > " + e.getMessage());
			return false;
		}
		return true;
	}
	
	public static void writeNoMedia(String path){
		final String LOG_TAG = "lbw";

		if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
			Log.d(LOG_TAG, "No SD : " + Environment.getExternalStorageState());
			return;
		}																		// проверяем доступность SD
		File sdPath = Environment.getExternalStorageDirectory(); 				// получаем путь к SD
		sdPath = new File(sdPath.getAbsolutePath() + path);				// добавляем свой каталог к пути
		sdPath.mkdirs(); 														// создаем каталог
		File sdFile = new  File(sdPath, ".nomedia"); 							// формируем объект File, который содержит путь к файлу
		try {
			BufferedWriter bw = new BufferedWriter(new FileWriter(sdFile));		// открываем поток для записи
			bw.close();															// закрываем поток
			Log.d(LOG_TAG, "File save : " + sdFile.getAbsolutePath());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	
	public static void createMyFolder(){
		writeNoMedia(PhotoDir);
		writeNoMedia(LogDir);
		writeNoMedia(VcfDir);
		writeNoMedia(RingtoneDir);
		//writeNoMedia(ZipDir);
		//writeNoMedia(CloudDir);
		//writeNoMedia(ContactsDir);
		writeNoMedia(MacrosDir);
	}
	
	
	public static void getRoot(){
		final String LOG_TAG = "lbw";
		final String cmd = "su";
		try {
            Process c = Runtime.getRuntime().exec(cmd);
        } catch (IOException e1) {
            // TODO Auto-generated catch block
            Log.d(LOG_TAG, "getRoot" + e1.toString());
			//e1.printStackTrace();
        }

        try {
            Thread.currentThread().sleep(10000);
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
			Log.d(LOG_TAG, "getRoot" + e.toString());
            //e.printStackTrace();
        }
	}
	
	public static void press26(){
		try{
		Process sh = Runtime.getRuntime().exec("su");
		OutputStream os = sh.getOutputStream();
		os.write(("input keyevent 26\n").getBytes());
		os.flush();
		os.write("exit\n".getBytes());
		os.flush();
		
		//sh.waitFor(); ??????
		os.close();
		}
		catch(IOException e){
			
		}
	}
	
	public static void runCommand(final String command) {

        // Чтобы не вис интерфейс, запускаем в другом потоке
        new Thread(new Runnable() {
				public void run() {
					OutputStream out = null;
					InputStream in = null;
					try {
						// Отправляем скрипт в рантайм процесс
						Process child = Runtime.getRuntime().exec(command);
						// Выходной и входной потоки
						out = child.getOutputStream();
						in = child.getInputStream();

						//Входной поток может что-нибудь вернуть
						BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(in));
						String line;
						String result = "";
						while ((line = bufferedReader.readLine()) != null)
							result += line;

						//Обработка того, что он вернул
						//handleBashCommandsResult(result);
						writeLog("runCommand > result > " + result);

					} catch (IOException e) {
						writeLog("runCommand > " + e.toString());
						e.printStackTrace();
					} finally {
						if (in != null) {
							try {
								in.close();
							} catch (IOException e) {
								writeLog("runCommand > " + e.toString());
								e.printStackTrace();
							}
						}
						if (out != null) {
							try {
								out.flush();
								out.close();
							} catch (IOException e) {
								writeLog("runCommand > " + e.toString());
								e.printStackTrace();
							}
						}
					}
				}
			}).start();
    }
	
	
	public static void showAboutDialog(Context context) {
		AlertDialog.Builder adb = new AlertDialog.Builder(context);
		adb.setTitle(context.getString(R.string.app_name));
		adb.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
				public void onClick(DialogInterface dialog, int which)
				{
				}});
		String content = "";
		content += "Created by: MicronSys\r\n\r\n";
		content += "Email: lbw.SysRes@gmail.com\r\n\r\n";
		content += "Feel free to email me comments, suggestions or bugs :) \r\n\r\nThanks!";
		adb.setMessage(content);
		adb.show();
	}
	
	public static void showProDialog(Context context) {
		AlertDialog.Builder adb = new AlertDialog.Builder(context);
		adb.setTitle(context.getString(R.string.app_name));
		adb.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
				public void onClick(DialogInterface dialog, int which)
				{
				}});
		String content = context.getString(R.string.sorry_pro_version);
		adb.setMessage(content);
		adb.show();
	}
	
	public static String stringToHex(String base)
    {
		StringBuffer buffer = new StringBuffer();
		int intValue;
		for(int x = 0; x < base.length(); x++)
		{
			int cursor = 0;
			intValue = base.charAt(x);
			String binaryChar = new String(Integer.toBinaryString(base.charAt(x)));
			for(int i = 0; i < binaryChar.length(); i++)
			{
				if(binaryChar.charAt(i) == '1')
				{
					cursor += 1;
				}
			}
			if((cursor % 2) > 0)
			{
				intValue += 128;
			}
			buffer.append("x" + Integer.toHexString(intValue));
		}
		return buffer.toString();
	}
	public void CopyFile(File sourceFile, File destFile) throws IOException{
		
		
		if (!destFile.exists()){
			destFile.createNewFile();
		}
		
		FileChannel source = null;
		FileChannel destination = null;
		
		try{
			source = new FileInputStream(sourceFile).getChannel();
			destination = new FileOutputStream(destFile).getChannel();
			destination.transferFrom(source, 0, source.size());
		}
		finally{
			if(source != null){
				source.close();
			}
			if(destination != null){
				destination.close();
			}
		}
	}
}
