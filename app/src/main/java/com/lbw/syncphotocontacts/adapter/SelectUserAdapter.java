package com.lbw.syncphotocontacts.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.provider.MediaStore;
import java.io.IOException;
import android.net.Uri;
import com.lbw.syncphotocontacts.R;
import com.lbw.syncphotocontacts.getset.SelectUser;
import com.lbw.syncphotocontacts.utils.RoundImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.content.Context;
import android.util.Log;
import com.lbw.syncphotocontacts.utils.Function;
import java.sql.*;
import android.util.*;
import android.graphics.*;

public class SelectUserAdapter extends BaseAdapter
{

	//private int icon_avatar = R.drawable.ic_no_photo;

	public List<SelectUser> _data;
    private ArrayList<SelectUser> arraylist;
    Context _c;
    ViewHolder v;
    RoundImage roundedImage;
	public boolean isStop = false;
	public int[] rainbow ;
	
	public Typeface avatarFont;


    public SelectUserAdapter(List<SelectUser> selectUsers, Context context)
	{
        _data = selectUsers;
        _c = context;
        this.arraylist = new ArrayList<SelectUser>();
        this.arraylist.addAll(_data);
		rainbow = context.getResources().getIntArray(R.array.avatar_colors);
		try{
			avatarFont = Typeface.createFromAsset(_c.getAssets(), "fonts/Roboto-Light.ttf");
		}catch(Exception e){
			avatarFont = Typeface.DEFAULT;
		}
    }

    @Override
    public int getCount()
	{
        return _data.size();
    }

    @Override
    public Object getItem(int i)
	{
        return _data.get(i);
    }

    @Override
    public long getItemId(int i)
	{
        return i;
    }

	// @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    @Override
    public View getView(int i, View convertView, ViewGroup viewGroup)
	{
        Bitmap bit_thumb = null;
		View view = convertView;
        if (view == null)
		{
            LayoutInflater li = (LayoutInflater) _c.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = li.inflate(R.layout.contact_info, null);
        }
		else
		{
            view = convertView;
        }
        v = new ViewHolder();
        v.title = (TextView) view.findViewById(R.id.name);
		v.status = (TextView) view.findViewById(R.id.status);
        v.check = (CheckBox) view.findViewById(R.id.check);
        v.imageView = (ImageView) view.findViewById(R.id.pic);
		v.imageViewRingtone = (ImageView) view.findViewById(R.id.ringtone);
		v.imageViewQuality = (ImageView) view.findViewById(R.id.quality);
		
        final SelectUser data = _data.get(i);
		v.title.setTypeface(avatarFont);
        v.title.setText(data.getName());
		String _status = "";
		/*if ((data.getPhotoId() != "") && (data.getPhotoFileId() != "")) { // BIG_PHOTO
			_status += "HQ " ;}
		if ((data.getPhotoId() != "") && (data.getPhotoFileId() == "")) { // FILTER_SMALL_PHOTO
			_status += "LQ ";}
		if (!data.getRingtone().isEmpty()){
			_status += "RINGTONE ";
		}
		if (data.getStarred()){
			_status += "STARRED ";
		}
		if (!data.getNote().isEmpty()){
		_status += "NOTE ";
		}*/
		v.status.setText("");
		//v.status.setText(data.getWidth() + "x" + data.getHeight());
		//v.status.setText(_status);
		
		if (!data.getRingtone().isEmpty()){
			v.imageViewRingtone.setImageResource(R.drawable.ic_music_note);
		}else{
			v.imageViewRingtone.setImageResource(R.drawable.ic_no);
		}
		if ((data.getPhotoId() != "") && (data.getPhotoFileId() != "")) { // BIG_PHOTO
			v.imageViewQuality.setImageResource(R.drawable.ic_quality_high);
		}else{
			v.imageViewQuality.setImageResource(R.drawable.ic_no);
		}
		
		if (!isStop)
		{
			if (data.getImageThumb() != null)
			{
				try
				{
					bit_thumb = MediaStore.Images.Media.getBitmap(_c.getContentResolver(), Uri.parse(data.getImageThumb()));
					v.imageView.setImageBitmap(bit_thumb);
					roundedImage = new RoundImage(bit_thumb);
					v.imageView.setImageDrawable(new RoundImage(bit_thumb));
				}
				catch (IOException e)
				{
					v.imageView.setImageResource(R.drawable.ic_no);
					Function.writeLog("bit_thumb - " + e.toString());
					e.printStackTrace();
				}
			}
			else
			{
				Bitmap bitmap = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);    
				Canvas canvas = new Canvas(bitmap);
				Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
				int _color = ((int)data.getName().hashCode()) & 0x0F;
				try{
					paint.setColor(rainbow[_color]);
				}catch(Exception e){
					paint.setColor(rainbow[0]);
				}
				canvas.drawCircle(64, 64, 64, paint);
				
				paint.setColor(Color.WHITE);
				paint.setTextSize(64);
				paint.setTypeface(avatarFont);
				
				paint.setShadowLayer(2f, 2f, 2f, Color.GRAY);
				
				Rect _rect = new Rect();
				paint.getTextBounds(data.getName().toUpperCase(), 0, 1, _rect);
				
				int _charX = (bitmap.getWidth() - _rect.width()) / 2;
				int _charY = (bitmap.getHeight() + _rect.height()) / 2;
				canvas.drawText(data.getName().toUpperCase(),0 , 1, _charX, _charY, paint);
				v.imageView.setImageBitmap(bitmap);
			}
		}else{
			v.imageView.setImageResource(R.drawable.ic_no);
		}
        v.check.setChecked(data.getCheckedBox());
        v.check.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View view)
				{
					CheckBox checkBox = (CheckBox) view;
					if (checkBox.isChecked())
					{
						data.setCheckedBox(true);
					}
					else
					{
						data.setCheckedBox(false);
					}
				}
			});

        view.setTag(data);
        return view;
    }

    // Filter Class
    public void search(String charText)
	{
		
		//charText = charText.toLowerCase(Locale.getDefault()); вылит у некоторых
		charText = charText.toLowerCase();
        _data.clear();
        if (charText.length() == 0)
		{
            _data.addAll(arraylist);
        }
		else
		{
            for (SelectUser wp : arraylist)
			{
                if (wp.getName().toLowerCase(Locale.getDefault())
					.contains(charText))
				{
                    _data.add(wp);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class ViewHolder
	{
        ImageView imageView;
		ImageView imageViewRingtone;
		ImageView imageViewQuality;
		
        TextView title, status;
        CheckBox check;
    }
}
