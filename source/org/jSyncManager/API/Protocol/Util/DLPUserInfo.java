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
// $Id: DLPUserInfo.java,v 1.5 2003/05/13 07:13:12 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
import java.security.*;

// ==========================================================================

/** The DLP User Information class.
  * This class holds the user information for the handheld.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/05/13 07:13:12 $.
  * @version $Revision: 1.5 $
  */
public class DLPUserInfo implements Serializable {
   /** The user ID for the handheld user.                                     */
	private int userID = 0;

   /** The viewer ID for the handheld.                                        */
	private int viewerID = 0;

   /** The last HotSync host ID for the handheld.                             */
	private int lastSyncHostID = 0;

   /** The date/time of the last good (completed) synchronization operation.  */
	private Calendar lastGoodSync = null;

   /** The date/time of the last synchronization attempt.                     */
	private Calendar lastSync = null;

   /** The name of the handheld user.                                         */
	private String userName = null;

   /** The encrypted password for the handheld user.                          */
	private byte[] password = null;

   /** A flag denoting wether or not the user ID has been changed.
     * This is set to <b>true</b> if the user ID has been changed, <b>false</b> otherwise.
     */
	private boolean uidChanged = false;

   /** A flag denoting wether or not the viewer ID has been changed.
     * This is set to <b>true</b> if the viewer ID has been changed, <b>false</b> otherwise.
     */
	private boolean vidChanged = false;

   /** A flag denoting wether or not the last PC sync ID has been changed.
     * This is set to <b>true</b> if the last PC sync ID has been changed, <b>false</b> otherwise.
     */
	private boolean lastPCIDChanged = false;

   /** A flag denoting wether or not the user name has been changed.
     * This is set to <b>true</b> if the user name has been changed, <b>false</b> otherwise.
     */
	private boolean uNameChanged = false;

   /** A flag denoting wether or not the last sync date has been changed.
     * This is set to <b>true</b> if the last sync date has been changed, <b>false</b> otherwise.
     */
	private boolean lastSyncDateChanged = false;

   /** A flag denoting that the user ID has changed.                             */
	private static final byte CHANGE_USER_ID = -128;

   /** A flag denoting that the sync PC ID has changed.                          */
	private static final byte CHANGE_PC_ID = 64;

   /** A flag denoting that the sync date/time has changed.                      */
	private static final byte CHANGE_SYNC_DATE = 32;

   /** A flag denoting that the user name has changed.                           */
	private static final byte CHANGE_USERNAME = 16;

   /** A flag denoting that the viewer ID has changed.                           */
	private static final byte CHANGE_VIEWER_ID = 8;

// ==========================================================================

/** Construct a new DLP User Info object using default/null settings.
  */
private DLPUserInfo() {
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new DLP User Info object using the specified information.
  * @param uid the user ID.
  * @param vid the viewer ID.
  * @param hostID the host PC ID.
  * @param userName the user name to create.
  */
public DLPUserInfo(int uid, int vid, int hostID, String userName) {
	setUserID(uid);
	setViewerID(vid);
	setLastHostID(hostID);

	try {
		setUserName(userName);
	} catch(Exception ex) {
		try {
			setUserName(userName.substring(0, 40));
		} catch(Exception ex2) {}
	}
} // end-constructor

// --------------------------------------------------------------------------

/** Create a new DLP User Info object based on the data queried from the handheld.
  * @param userBlock the user info byte array to parse.
  * @exception DLPFunctionCallException thrown if any parsing errors occur.
  */
public DLPUserInfo(byte userBlock[]) throws DLPFunctionCallException {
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
		System.arraycopy(userBlock, j1, temp, 0, 8);
		j1+=8;

		lastGoodSync = new DLP_Date(temp).convertToCalendar();
		temp = new byte[8];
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

/** Retreives the encrypted password for this user.
  * @return the encrypted password for this user, as a byte array.
  */
public byte[] getEncryptedPassword() {
	return password;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the last sync host ID.
  * @return the last sync host ID.
  */
public int getLastHostID() {
	return lastSyncHostID;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the last successful sync date.
  * @return the last successful sync date.
  */
public Calendar getLastSuccessfulSyncDate() {
	return lastGoodSync;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the last sync date.
  * @return the last sync date.
  */
public Calendar getLastSyncDate() {
	return lastSync;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the user ID for this user object.
  * @return the user ID for this user object.
  */
public int getUserID() {
	return userID;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the user name for this user object.
  * @return the user name for this user object.
  */
public String getUserName() {
	return userName;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the viewer ID for this user object.
  * @return the viewer ID for this user object.
  */
public int getViewerID() {
	return viewerID;
} // end-method

// --------------------------------------------------------------------------

/** Convert this object to a byte array suitable for writing to the handheld.
  * @return a byte array representing the data in this object.
  */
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
	System.arraycopy(temp, 0, data, i, temp.length);
	i+=temp.length;

	data[i++] = 0;
	return data;
} // end-method

// --------------------------------------------------------------------------

/** Set the last sync host ID.
  * @param i the last sync host ID.
  */
public void setLastHostID(int i) {
	lastSyncHostID = i;
	lastPCIDChanged = true;
} // end-method

// --------------------------------------------------------------------------

/** Set the last sync date.
  * @param date the last sync date.
  */
public void setLastSyncDate(Calendar date) {
	lastSync = date;
	lastSyncDateChanged = true;
} // end-method

// --------------------------------------------------------------------------

/** Set the user ID.
  * @param i the user ID.
  */
public void setUserID(int i) {
	userID = i;
	uidChanged = true;
} // end-method

// --------------------------------------------------------------------------

/** Set the user name.
  * @param s the user name to set.
  * @exception DLPFunctionCallException thrown if the user name is too long.
  */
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

/** Set the viewer ID.
  * @param i the viewer ID.
  */
public void setViewerID(int i) {
	viewerID = i;
	vidChanged = true;
} // end-method

// --------------------------------------------------------------------------

/** Create a human-readable String representation of this object.
  * @return a human-readable String representation of this object.
  */
public String toString() {
	String s;

	if(lastGoodSync==null || lastGoodSync.get(1) < 1900) s = new String("No Last Successful Sync Date.");
	else s = lastGoodSync.getTime().toString();

	String s1;

	if(lastSync==null || lastSync.get(1) < 1900) s1 = new String("No Last Sync Date.");
	else s1 = lastSync.getTime().toString();

   StringBuffer sb = new StringBuffer();
   sb.append("User ID:              "+userID+"\n");
   sb.append("Viewer ID:            "+viewerID+"\n");
   sb.append("Last Sync Host ID:    "+lastSyncHostID+"\n");
   sb.append("Last Successful Sync: "+s+"\n");
   sb.append("Last Sync:            "+s1+"\n");
   sb.append("Username:             "+userName+"\n");

   return sb.toString();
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

