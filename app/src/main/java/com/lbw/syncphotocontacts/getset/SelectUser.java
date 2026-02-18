package com.lbw.syncphotocontacts.getset;

import android.graphics.Bitmap;


public class SelectUser {
    String name;
	//************************************************************************
    public Bitmap getThumb() {
        return thumb;
    }
    public void setThumb(Bitmap thumb) {
        this.thumb = thumb;
    }
    Bitmap thumb;
	//************************************************************************
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    String phone;
	//************************************************************************
    public Boolean getCheckedBox() {
        return checkedBox;
    }
    public void setCheckedBox(Boolean checkedBox) {
        this.checkedBox = checkedBox;
    }
    Boolean checkedBox = false;
	//************************************************************************
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
	//************************************************************************
    String email;
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
	//************************************************************************
	Boolean isTrumb = true;
	public void setIsTrumb(Boolean trumb){
		isTrumb = trumb;
	}
	public Boolean getIsTrumb(){
		return isTrumb;
	}
	//************************************************************************
	String id;
	public void setId(String _id){
		id = _id;
	}
	public String getId(){
		return id;
	}
	//************************************************************************
	int width = 0;
	public void setWidth(int _width){
		width = _width;
	}
	public int getWidth(){
		return width;
	}
	//************************************************************************
	int height = 0;
	public void setHeight(int _height){
		height = _height;
	} 
	public int getHeight(){
		return height;
	}
	//************************************************************************
	String photo_id = "";
	public void setPhotoId(String id){
		photo_id = id;
	}
	public String getPhotoId(){
		return(photo_id);
	}
	//************************************************************************
	String photo_file_id = "";
	public void setPhotoFileId(String id){
		photo_file_id = id;
	}
	public String getPhotoFileId(){
		return photo_file_id;
	}
	//************************************************************************
	String photo_uri = "";
	public void setPhotoUri(String uri){
		photo_uri = uri;
	}
	public String getPhotoUri(){
		return photo_uri;
	}
	//************************************************************************
	String accountType ="";
	public void setAccountType(String type){
		accountType = type;
	}
	public String getAccountType(){
		return accountType;
	}
	//************************************************************************
	String accountName = "";
	public void setAccountName(String type){
		accountName = type;
	}
	public String getAccountName(){
		return accountName;
	}
	//************************************************************************
	
	String image_thumb = null;
	public void setImageThumb(String image){
		image_thumb = image;
	}
	public String getImageThumb(){
		return image_thumb;
	}
	String ringtone = "";
	public void setRingtone(String _value)
	{
		ringtone = _value;
	}
	public String getRingtone()
	{
		return ringtone;
	}
	
	boolean starred = false;
	public void setStarred(boolean _value){
		starred = _value;
	}
	public boolean getStarred(){
		return starred;
	}
	
	String note  = "";
	public void setNote(String _value){
		note = _value;
	}
	public String getNote(){
		return note;
	}
}
