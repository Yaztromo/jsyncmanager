// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This library is free software; you can redistribute it and/or modify it
// under the terms of the GNU Lesser General Public License as published 
// by the Free Software Foundation; either version 2.1 of the License, or 
// (at your option) any later version.
//
// This library is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of 
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU 
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public 
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: DLPUserInfo.java,v 1.3 2003/01/17 10:12:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
import java.security.*;

// ==========================================================================

/** DLPUserInfo class.
  * This class holds the user information.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/01/17 10:12:08 $.
  * @version $Revision: 1.3 $
  */

public class DLPUserInfo implements Serializable {
	private int userID;
	private int viewerID;
	private int lastSyncHostID;
	private Calendar lastGoodSync;
	private Calendar lastSync;
	private String userName;
	private byte[] password;
	private boolean uidChanged;
	private boolean vidChanged;
	private boolean lastPCIDChanged;
	private boolean uNameChanged;
	private boolean lastSyncDateChanged;

	private static final byte CHANGE_USER_ID = -128;
	private static final byte CHANGE_PC_ID = 64;
	private static final byte CHANGE_SYNC_DATE = 32;
	private static final byte CHANGE_USERNAME = 16;
	private static final byte CHANGE_VIEWER_ID = 8;

// ==========================================================================

private DLPUserInfo() {
	uidChanged = false;
	vidChanged = false;
	lastPCIDChanged = false;
	uNameChanged = false;
	lastSyncDateChanged = false;
} // end-constructor

// --------------------------------------------------------------------------

public DLPUserInfo(int i, int j, int k, String s) {
	uidChanged = false;
	vidChanged = false;
	lastPCIDChanged = false;
	uNameChanged = false;
	lastSyncDateChanged = false;
	setUserID(i);
	setViewerID(j);
	setLastHostID(k);

	try {
		setUserName(s);
	} catch(Exception ex) {
		try {
			setUserName(s.substring(0, 40));
		} catch(Exception ex2) {}
	}
} // end-constructor

// --------------------------------------------------------------------------

public DLPUserInfo(byte userBlock[]) throws DLPFunctionCallException {
	uidChanged = false;
	vidChanged = false;
	lastPCIDChanged = false;
	uNameChanged = false;
	lastSyncDateChanged = false;
	int i = 0;
	boolean flag = false;
	boolean flag1 = false;
	boolean flag2 = false;

	try {
		userID = UnsignedByte.unsignedBytes2Int(userBlock[i++], userBlock[i++], userBlock[i++], userBlock[i++]);
		viewerID = UnsignedByte.unsignedBytes2Int(userBlock[i++], userBlock[i++], userBlock[i++], userBlock[i++]);
		lastSyncHostID = UnsignedByte.unsignedBytes2Int(userBlock[i++], userBlock[i++], userBlock[i++], userBlock[i++]);
		byte temp[] = new byte[8];
		int j1 = 12;
		//for(int j = 0; j < 8; j++) temp[j] = userBlock[j1++];
		System.arraycopy(userBlock, j1, temp, 0, 8);
		j1+=8;

		lastGoodSync = new DLP_Date(temp).convertToCalendar();
		temp = new byte[8];
		//for(int k = 0; k < 8; k++) temp[k] = userBlock[j1++];
		System.arraycopy(userBlock, j1, temp, 0, 8);
		j1+=8;

		lastSync = new DLP_Date(temp).convertToCalendar();
		byte firstUNameByte = userBlock[j1++];
		byte firstPasswdByte = userBlock[j1++];

		if(firstUNameByte == 0) {
			userName = null;
		} else {
			byte abyte2[] = new byte[firstUNameByte - 1];
			for(int l = 0; l < abyte2.length; l++) abyte2[l] = userBlock[j1++];
			userName = new String(abyte2);
			j1++;
		}

		if(firstPasswdByte == 0) {
			password = null;
		} else {
			byte password[] = new byte[firstPasswdByte];
			for(int i1 = 0; i1 < password.length; i1++) password[i1] = userBlock[j1++];
		}
	} catch(InvalidDLPDateException invaliddlpdateexception) {
		throw new DLPFunctionCallException("Invalid parameter present: " + invaliddlpdateexception.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
} // end-constructor

// ==========================================================================

public byte[] getEncryptedPassword() {
	return password;
} // end-method

// --------------------------------------------------------------------------

public int getLastHostID() {
	return lastSyncHostID;
} // end-method

// --------------------------------------------------------------------------

public Calendar getLastSuccessfulSyncDate() {
	return lastGoodSync;
} // end-method

// --------------------------------------------------------------------------

public Calendar getLastSyncDate() {
	return lastSync;
} // end-method

// --------------------------------------------------------------------------

public int getUserID() {
	return userID;
} // end-method

// --------------------------------------------------------------------------

public String getUserName() {
	return userName;
} // end-method

// --------------------------------------------------------------------------

public int getViewerID() {
	return viewerID;
} // end-method

// --------------------------------------------------------------------------

public byte[] object2Bytes() {
	byte data[] = new byte[22 + userName.length() + 1];
	int i = 0;
	data[i++] = (byte)(userID / 0x1000000);
	data[i++] = (byte)((userID & 0xff0000) / 0x10000);
	data[i++] = (byte)((userID & 0xff00) / 256);
	data[i++] = (byte)(userID & 0xff);
	data[i++] = (byte)(viewerID / 0x1000000);
	data[i++] = (byte)((viewerID & 0xff0000) / 0x10000);
	data[i++] = (byte)((viewerID & 0xff00) / 256);
	data[i++] = (byte)(viewerID & 0xff);
	data[i++] = (byte)(lastSyncHostID / 0x1000000);
	data[i++] = (byte)((lastSyncHostID & 0xff0000) / 0x10000);
	data[i++] = (byte)((lastSyncHostID & 0xff00) / 256);
	data[i++] = (byte)(lastSyncHostID & 0xff);
	for(int j = 0; j < 8; j++) data[i++] = 0;

	if(uidChanged) data[i] += -128;
	if(vidChanged) data[i] += 8;
	if(lastPCIDChanged) data[i] += 64;
	if(uNameChanged) data[i] += 16;
	if(lastSyncDateChanged) data[i] += 32;

	i++;
	data[i++] = (byte)(userName.length() + 1);
	byte temp[] = userName.getBytes();
	//for(int k = 0; k < temp.length; k++) data[i++] = temp[k];
	System.arraycopy(temp, 0, data, i, temp.length);
	i+=temp.length;

	data[i++] = 0;
	return data;
} // end-method

// --------------------------------------------------------------------------

public void setLastHostID(int i) {
	lastSyncHostID = i;
	lastPCIDChanged = true;
} // end-method

// --------------------------------------------------------------------------

public void setLastSyncDate(Calendar calendar) {
	lastSync = calendar;
	lastSyncDateChanged = true;
} // end-method

// --------------------------------------------------------------------------

public void setUserID(int i) {
	userID = i;
	uidChanged = true;
} // end-method

// --------------------------------------------------------------------------

public void setUserName(String s) throws DLPFunctionCallException {
	if(s.length() > 41) {
		throw new DLPFunctionCallException("User Name is too long (" + s.length() + " > 41)", DLPFunctionCallException.NO_DLP_ERROR);
	} else {
		userName = s;
		uNameChanged = true;
		return;
	}
} // end-method

// --------------------------------------------------------------------------

public void setViewerID(int i) {
	viewerID = i;
	vidChanged = true;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
	String s;

	if(lastGoodSync.get(1) < 1900) s = new String("No Last Successful Sync Date.");
	else s = lastGoodSync.getTime().toString();

	String s1;

	if(lastSync.get(1) < 1900) s1 = new String("No Last Sync Date.");
	else s1 = lastSync.getTime().toString();

	try {
		return new String("User ID: " + userID + "\nViewer ID: " + viewerID + "\nLast Sync Host ID: " + lastSyncHostID + "\nLast Successful Sync: " + s + "\nLast Sync: " + s1 + "\nUsername: " + userName);
	} catch(NullPointerException nullpointerexception) {
		return nullpointerexception.toString();
	}
} // end-method

// --------------------------------------------------------------------------

/** Method to encrypt a password String.
  * This method will encrypt a password in the manner used by the PalmOS v4.
  * @param passwd the plain-text password to encrypt.
  * @return an array of bytes containing the encrypted password.
  */
public static byte[] encryptPasswordV4(String passwd) throws EncryptionNotSupportedException {
   MessageDigest md;

   try {
      md = java.security.MessageDigest.getInstance("MD5");
   } catch (java.security.NoSuchAlgorithmException na) {
      throw new EncryptionNotSupportedException("MD5 encryption not supported on this system.");
   }

   md.update(passwd.getBytes());

   return md.digest();
} // end-method

// --------------------------------------------------------------------------

/** This method is called to test to see if the supplied password matches the
  * password stored within this DLPUserInfo object.
  * Note that at this time this method only uses PalmOS v4 password encryption.
  * @param passwd the clear-text password to test against the encrypted password.
  * @return <b>true</b> if the password is correct, <b>false</b> otherwise.
  */

public boolean verifyPassword(String passwd) throws EncryptionNotSupportedException {
   byte[] testPassword=encryptPasswordV4(passwd);

   if (testPassword.length!=password.length) return false;
   for (int i=0;i<password.length;i++) {
      try {
         if (password[i]!=testPassword[i]) return false;
      } /* endtry */
      catch (ArrayIndexOutOfBoundsException e) {
         return false;
      } /* endcatch */
   } /* endfor */

   return true;
} // end-method

// ==========================================================================

} // end-class
