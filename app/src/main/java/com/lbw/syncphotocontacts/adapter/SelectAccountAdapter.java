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
import com.lbw.syncphotocontacts.getset.SelectAccount;
import com.lbw.syncphotocontacts.utils.RoundImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.content.Context;
import com.lbw.syncphotocontacts.utils.Function;
import android.transition.*;

public class SelectAccountAdapter extends BaseAdapter
{
	public List<SelectAccount> _data;
    private ArrayList<SelectAccount> arraylist;
    Context _c;
    ViewHolder v;
	
	public SelectAccountAdapter(List<SelectAccount> selectAccount, Context context)
	{
        _data = selectAccount;
        _c = context;
        this.arraylist = new ArrayList<SelectAccount>();
        this.arraylist.addAll(_data);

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
	
	static class ViewHolder
	{
        ImageView imageView;
        TextView title, status;
        CheckBox check;
    }
	
	public void search(String charText)
	{
        charText = charText.toLowerCase(Locale.getDefault());
        _data.clear();
        if (charText.length() == 0)
		{
            _data.addAll(arraylist);
        }
		else
		{
            for (SelectAccount wp : arraylist)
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
	
	@Override
    public View getView(int i, View convertView, ViewGroup viewGroup)
	{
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
        final SelectAccount data = _data.get(i);
       
		v.title.setText(data.getAccountName());
		v.status.setText(data.getAccountType());

		if (data.getResource() != 0)
		{
			//v.imageView.setImageBitmap(data.getThumb());
			v.imageView.setImageResource(data.getResource());
		}
        v.check.setVisibility(View.INVISIBLE);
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
	
}
