package jSyncManager.Protocol.Util;

import jSyncManager.Protocol.DLPFunctionCallException;
import jSyncManager.Tools.UnsignedByte;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;

/** DLPUserInfo class.
  * This class holds the user information.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
  */

public class DLPUserInfo implements Serializable {
	private int userID;
	private int viewerID;
	private int lastSyncHostID;
	private Calendar lastGoodSync;
	private Calendar lastSync;
	private String userName;
	private String password;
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
private DLPUserInfo() {
	uidChanged = false;
	vidChanged = false;
	lastPCIDChanged = false;
	uNameChanged = false;
	lastSyncDateChanged = false;
}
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
}
public DLPUserInfo(byte abyte0[]) throws DLPFunctionCallException {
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
		userID = UnsignedByte.unsignedBytes2Int(abyte0[i++], abyte0[i++], abyte0[i++], abyte0[i++]);
		viewerID = UnsignedByte.unsignedBytes2Int(abyte0[i++], abyte0[i++], abyte0[i++], abyte0[i++]);
		lastSyncHostID = UnsignedByte.unsignedBytes2Int(abyte0[i++], abyte0[i++], abyte0[i++], abyte0[i++]);
		byte abyte1[] = new byte[8];
		int j1 = 12;
		//for(int j = 0; j < 8; j++) abyte1[j] = abyte0[j1++];
		System.arraycopy(abyte0, j1, abyte1, 0, 8);
		j1+=8;

		lastGoodSync = new DLP_Date(abyte1).convertToCalendar();
		abyte1 = new byte[8];
		//for(int k = 0; k < 8; k++) abyte1[k] = abyte0[j1++];
		System.arraycopy(abyte0, j1, abyte1, 0, 8);
		j1+=8;

		lastSync = new DLP_Date(abyte1).convertToCalendar();
		byte byte0 = abyte0[j1++];
		byte byte1 = abyte0[j1++];

		if(byte0 == 0) {
			userName = null;
		} else {
			byte abyte2[] = new byte[byte0 - 1];
			for(int l = 0; l < abyte2.length; l++) abyte2[l] = abyte0[j1++];
			userName = new String(abyte2);
			j1++;
		}

		if(byte1 == 0) {
			password = null;
		} else {
			byte abyte3[] = new byte[byte1];
			for(int i1 = 0; i1 < abyte3.length; i1++) abyte3[i1] = abyte0[j1++];
			password = new String(abyte3);
		}
	} catch(InvalidDLPDateException invaliddlpdateexception) {
		throw new DLPFunctionCallException("Invalid parameter present: " + invaliddlpdateexception.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
}
public String getEncryptedPassword() {
	return password;
}
public int getLastHostID() {
	return lastSyncHostID;
}
public Calendar getLastSuccessfulSyncDate() {
	return lastGoodSync;
}
public Calendar getLastSyncDate() {
	return lastSync;
}
public int getUserID() {
	return userID;
}
public String getUserName() {
	return userName;
}
public int getViewerID() {
	return viewerID;
}
public byte[] object2Bytes() {
	byte abyte0[] = new byte[22 + userName.length() + 1];
	int i = 0;
	abyte0[i++] = (byte)(userID / 0x1000000);
	abyte0[i++] = (byte)((userID & 0xff0000) / 0x10000);
	abyte0[i++] = (byte)((userID & 0xff00) / 256);
	abyte0[i++] = (byte)(userID & 0xff);
	abyte0[i++] = (byte)(viewerID / 0x1000000);
	abyte0[i++] = (byte)((viewerID & 0xff0000) / 0x10000);
	abyte0[i++] = (byte)((viewerID & 0xff00) / 256);
	abyte0[i++] = (byte)(viewerID & 0xff);
	abyte0[i++] = (byte)(lastSyncHostID / 0x1000000);
	abyte0[i++] = (byte)((lastSyncHostID & 0xff0000) / 0x10000);
	abyte0[i++] = (byte)((lastSyncHostID & 0xff00) / 256);
	abyte0[i++] = (byte)(lastSyncHostID & 0xff);
	for(int j = 0; j < 8; j++) abyte0[i++] = 0;

	if(uidChanged) abyte0[i] += -128;
	if(vidChanged) abyte0[i] += 8;
	if(lastPCIDChanged) abyte0[i] += 64;
	if(uNameChanged) abyte0[i] += 16;
	if(lastSyncDateChanged) abyte0[i] += 32;

	i++;
	abyte0[i++] = (byte)(userName.length() + 1);
	byte abyte1[] = userName.getBytes();
	//for(int k = 0; k < abyte1.length; k++) abyte0[i++] = abyte1[k];
	System.arraycopy(abyte1, 0, abyte0, i, abyte1.length);
	i+=abyte1.length;

	abyte0[i++] = 0;
	return abyte0;
}
public void setLastHostID(int i) {
	lastSyncHostID = i;
	lastPCIDChanged = true;
}
public void setLastSyncDate(Calendar calendar) {
	lastSync = calendar;
	lastSyncDateChanged = true;
}
public void setUserID(int i) {
	userID = i;
	uidChanged = true;
}
public void setUserName(String s) throws DLPFunctionCallException {
	if(s.length() > 41) {
		throw new DLPFunctionCallException("User Name is too long (" + s.length() + " > 41)", DLPFunctionCallException.NO_DLP_ERROR);
	} else {
		userName = s;
		uNameChanged = true;
		return;
	}
}
public void setViewerID(int i) {
	viewerID = i;
	vidChanged = true;
}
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
}
}
