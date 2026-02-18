package com.lbw.syncphotocontacts.getset;
import java.util.*;

public class SelectAccount
{
	public static int TYPE_ACCOUNT = 0;
	public static int TYPE_MENU = 1;

	//************************************************************************
	int idResource = 0;
	public void setResource(int _set)
	{
		idResource = _set;
	}
	public int getResource()
	{
		return idResource;
	}
	//************************************************************************
	public String getName()
	{
		return (accountName + " | " + accountType);
	}
	//************************************************************************
	int type = TYPE_MENU;
	public void setType(int _set)
	{
		type = _set;
	}
	public int getType()
	{
		return type;
	}
	//************************************************************************
    String accountType ="";
	public void setAccountType(String _set)
	{
		accountType = _set;
	}
	public String getAccountType()
	{
		return accountType;
	}
	//************************************************************************
	String accountName = "";
	public void setAccountName(String _set)
	{
		accountName = _set;
	}
	public String getAccountName()
	{
		return accountName;
	}
	//************************************************************************
	Boolean checkedBox = false;
	public Boolean getCheckedBox()
	{
        return checkedBox;
    }
    public void setCheckedBox(Boolean checkedBox)
	{
        this.checkedBox = checkedBox;
    }
}
