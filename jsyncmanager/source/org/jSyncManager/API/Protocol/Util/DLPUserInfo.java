// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: DLPUserInfo.java,v 3.4 2004/08/10 14:18:23 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;
import java.util.Calendar;
import java.security.*;

// ==========================================================================

/** The DLP User Information class.
  * This class holds the user information for the handheld.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/10 14:18:23 $.
  * @version $Revision: 3.4 $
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
   
   /** The encoding block for pre-OS4 passwords of 4 characters or less.         */
   private final static byte[] SHORT_PASSWORD_ENCODING_BLOCK =
      {(byte)0x09, (byte)0x02, (byte)0x13, (byte)0x45, (byte)0x07, (byte)0x04, (byte)0x13, (byte)0x44,
       (byte)0x0C, (byte)0x08, (byte)0x13, (byte)0x5A, (byte)0x32, (byte)0x15, (byte)0x13, (byte)0x5D,
       (byte)0xD2, (byte)0x17, (byte)0xEA, (byte)0xD3, (byte)0xB5, (byte)0xDF, (byte)0x55, (byte)0x63,
       (byte)0x22, (byte)0xE9, (byte)0xA1, (byte)0x4A, (byte)0x99, (byte)0x4B, (byte)0x0F, (byte)0x88};
       
   /** The encoding block for pre-OS4 passswords >4 characters in length.        */
   private final static int[] LONG_PASSWORD_ENCODING_BLOCK =
      {0xB1, 0x56, 0x35, 0x1A, 0x9C, 0x98, 0x80, 0x84,
       0x37, 0xA7, 0x3D, 0x61, 0x7F, 0x2E, 0xE8, 0x76,
       0x2A, 0xF2, 0xA5, 0x84, 0x07, 0xC7, 0xEC, 0x27,
       0x6F, 0x7D, 0x04, 0xCD, 0x52, 0x1E, 0xCD, 0x5B,
       0xB3, 0x29, 0x76, 0x66, 0xD9, 0x5E, 0x4B, 0xCA,
       0x63, 0x72, 0x6F, 0xD2, 0xFD, 0x25, 0xE6, 0x7B,
       0xC5, 0x66, 0xB3, 0xD3, 0x45, 0x9A, 0xAF, 0xDA,
       0x29, 0x86, 0x22, 0x6E, 0xB8, 0x03, 0x62, 0xBC};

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
			byte data[] = new byte[firstUNameByte - 1];
         System.arraycopy(userBlock, j1, data, 0, data.length);
			userName = new String(data);
			j1+=firstUNameByte;
		}

		if(firstPasswdByte == 0) {
			password = null;
		} else {
			password = new byte[firstPasswdByte];
         System.arraycopy(userBlock, j1, password, 0, password.length);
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
   i = UnsignedByte.copyIntToByteArray(userID, data, i);
   i = UnsignedByte.copyIntToByteArray(viewerID, data, i);
   i = UnsignedByte.copyIntToByteArray(lastSyncHostID, data, i);
	for(int j = 0; j < 8; j++) data[i++] = 0;

	if(uidChanged) data[i] |= CHANGE_USER_ID;
	if(vidChanged) data[i] |= CHANGE_VIEWER_ID;
	if(lastPCIDChanged) data[i] |= CHANGE_PC_ID;
	if(uNameChanged) data[i] |= CHANGE_USERNAME;
	if(lastSyncDateChanged) data[i] |= CHANGE_SYNC_DATE;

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
   sb.append("Passsword (encrypted):\n");
   if (password!=null) sb.append(UnsignedByte.toString(password)+"\n");
   else sb.append("     null\n");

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
  * Note that this method uses PalmOS v4 password encryption.
  * @param passwd the clear-text password to test against the encrypted password.
  * @return <b>true</b> if the password is correct, <b>false</b> otherwise.
  * @exception EncryptionNotSupportedException if MD5 encryption isn't supported by your JVM.
  */
public boolean verifyPasswordV4(String passwd) throws EncryptionNotSupportedException {
   byte[] testPassword=DLPUserInfo.encryptPasswordV4(passwd);
   return compareByteArrays(testPassword, password);
} // end-method

// --------------------------------------------------------------------------

/** This method is called to test to see if the supplied password matches the
  * password stored within this DLPUserInfo object.
  * Note that method uses pre-PalmOS v4 password encryption.
  * @param passwd the clear-text password to test against the encrypted password.
  * @return <b>true</b> if the password is correct, <b>false</b> otherwise.
  */
public boolean verifyPasswordV1(String passwd) {
   // Determine what type of password we're dealing with; <= 4 characters, or >4 characters.
   byte[] testPassword = DLPUserInfo.encodePasswordV1(passwd);
   return compareByteArrays(testPassword, password);
} // end-method

// --------------------------------------------------------------------------

/** Compares two sets of byte arrays against each other.
  * @param array1 the first byte array.
  * @param array2 the second byte array.
  * @return <B>true</B> if the two arrays are equivalent, <B>false</B> otherwise.
  */
private boolean compareByteArrays(byte[] array1, byte[] array2) {
   if (array1.length!=array2.length) return false;
   for (int i=0;i<array2.length;i++) {
      try {
         if (array2[i]!=array1[i]) return false;
      } /* endtry */
      catch (ArrayIndexOutOfBoundsException e) {
         return false;
      } /* endcatch */
   } /* endfor */

   return true;
} // end-method

// --------------------------------------------------------------------------

/** Encrypts a password using the PalmOS pre-OS4 encoding mechanism for passwords &lt;5 characters in length.
  * @param passwd the password to be encrypted.
  * @return the encoded password as an array of bytes.
  */
private static byte[] encodeShortPasswordV1(byte[] passwd) {
   int i = (passwd[0] + passwd.length) % 32;
   byte[] ret = new byte[32];
   for(int j=0;j<32;j++) {
      if (j<passwd.length) ret[j]=(byte)(passwd[j] ^ SHORT_PASSWORD_ENCODING_BLOCK[(i+j)%32]);
      else ret[j]=(byte)(0 ^ SHORT_PASSWORD_ENCODING_BLOCK[(i+j)%32]);
   } // end-for
   return ret;
} // end-static-method

// --------------------------------------------------------------------------

/** Encrypts a password using the PalmOS pre-OS4 encoding mechanism for passwords &gt;4 characters in length.
  * @param passwd the password to be encrypted.
  * @return the encoded password as an array of bytes.
  */
private static byte[] encodeLongPasswordV1(byte[] passwd) {
   // Pad password out to 32 bytes.
   byte[] data = new byte[32];
   System.arraycopy(passwd, 0, data, 0, passwd.length);
   int len = passwd.length;
   while (len < 32) {
      for (int i = len; i < len * 2; ++i) {
         if (i == 32) break;
         data[i] = (byte)(data[i - len] + len);
      } // end-for
      len = len * 2;
   } // end-while
   
   byte[] m1 = {2, 16, 24, 8};
   
   for (int j=0;j<4;j++) {
      int m = m1[j];
      int index = (data[m] + data[m+1]) & 0x3F;
      int shift = (data[m+2] + data[m+3]) & 0x07;

      for (int i = 0; i < 32; ++i) {
         if (m == 32) m = 0; // wrap around to beginning
         if (index == 64) index = 0; // wrap around to beginning
         int temp = LONG_PASSWORD_ENCODING_BLOCK[index];
         temp <<= 8;
         temp |= LONG_PASSWORD_ENCODING_BLOCK[index];
         temp >>= shift;
         data[m] = (byte)(data[m] ^ temp);
         m++;
         index++;
      } // end-for
   } // end-for

   return data;
} // end-static-method

// --------------------------------------------------------------------------

/** Encodes a pasword using the pre-OS4 encoding mechanism.
  * @param passswd the password to be encoded.
  * @return an arrray of bytes containing the encoded password.
  */
public static byte[] encodePasswordV1(String passwd) {
   if (passwd.length()<=4) return encodeShortPasswordV1(passwd.getBytes());
   else return encodeLongPasswordV1(passwd.getBytes());
} // end-static-method

// --------------------------------------------------------------------------

/** Validates the specified password.
  * This method currently works by attempting to validate the supplied password against
  * the stored password using both the v1 and v4 encoding mechanisms.
  * If either encoding mechanism matches, we'll return <B>true</B>.
  * In some future release, this behaviour will probably be changed to testing against only
  * the mechanism in use by the handheld.
  * @param passwd the clear-text pasword to be tested.
  * @return <B>true</B> if one of the encoding mechanisms validates, <B>false</B> otherwise.
  * @exception EncryptionNotSupportedException if we attempt V4 verification, and your JVM doesn't support MD5 digests.
  */
public boolean validatePassword(String passwd) throws EncryptionNotSupportedException {
   return (verifyPasswordV1(passwd) || verifyPasswordV4(passwd));
} // end-method;

// --------------------------------------------------------------------------

public static final void main(String args[]) throws EncryptionNotSupportedException {
   // Tests password generation.
   if (args.length == 0) return;
   System.out.println("Got arg: "+args[0]);
   System.out.println("Password encoded using V1 encoding mechanism:");
   byte[] encodedPasswd= encodePasswordV1(args[0]);
   System.out.println(UnsignedByte.toString(encodedPasswd));
   
   System.out.println("Password encoded using V4 encoding mechanism:");
   encodedPasswd = encryptPasswordV4(args[0]);
   System.out.println(UnsignedByte.toString(encodedPasswd));
   
   System.exit(0);
} // end-method

// ==========================================================================

} // end-class
