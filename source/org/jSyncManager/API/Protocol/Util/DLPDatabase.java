// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: DLPDatabase.java,v 1.1.1.1 2002/11/27 17:28:07 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.*;
import java.net.URL;
import java.util.Vector;

/** DLPDatabase class.
  * This class holds a single database.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:07 $.
  * @version $Revision: 1.1.1.1 $
  */
  
public class DLPDatabase implements Serializable {
	private boolean isResourceDB;
	private Vector data;
	private DLPDatabaseInfo databaseInfo;
	private DLPBlock applicationBlock;
	private DLPBlock sortBlock;

	public static final byte RAM_BASED_DB_FLAG = -128;
	public static final byte ROM_BASED_DB_FLAG = 64;
	public static final byte READ_MULTI_FLAG = 32;
	public static final char RESOURCE_DATABASE = 1;
	public static final char READ_ONLY = 2;
	public static final char APP_INFO_DIRTY = 4;
	public static final char BACKUP_FLAG = 8;
	public static final char INSTALL_NEWER = 16;
	public static final char RESET_AFTER_INSTALL = 32;
	public static final char COPY_PREVENTION = 128;
	public static final char DB_OPEN = 32768;
	public static final byte READ_MODE = -128;
	public static final byte WRITE_MODE = 64;
	public static final byte EXCLUSIVE_MODE = 32;
	public static final byte SHOW_SECRET = 16;
private DLPDatabase() {
	isResourceDB = false;
	data = new Vector();
	databaseInfo = null;
	applicationBlock = null;
	sortBlock = null;
}
public DLPDatabase(boolean flag, DLPDatabaseInfo dlpdatabaseinfo) {
	isResourceDB = false;
	data = new Vector();
	databaseInfo = null;
	applicationBlock = null;
	sortBlock = null;
	setIsResourceDB(flag);
	setDatabaseInfo(dlpdatabaseinfo);
}
public void addElement(DLPRecord dlprecord) {
	data.addElement(dlprecord);
}
public void addElement(DLPResource dlpresource) {
	data.addElement(dlpresource);
}
public byte[] convert2File() {
	return null;
}
public void exportDatabase(String s) {
	java.io.File file=new java.io.File(s);
	if (file.isFile()) file.delete();
	if(!file.exists()) file.mkdirs();
	
	if(isResourceDB()) exportPRC(s);
	else exportPDB(s);
}
private void exportPDB(String s) {
	int i = 78 + 10 * getElements();
	if(getApplicationBlock() != null) i += getApplicationBlock().getData().length;
	if(getSortBlock() != null) i += getSortBlock().getData().length;
	for(int j = 0; j < getElements(); j++) i += ((DLPRecord)getElement(j)).getData().length;

	byte abyte3[] = new byte[i];
	int k = 0;
	byte abyte4[] = getDatabaseInfo().getName().getBytes();

	//for(int l = 0; l < abyte4.length; l++) abyte3[k++] = abyte4[l];
	System.arraycopy(abyte4, 0, abyte3, k, abyte4.length);
	k+=abyte4.length;

	for(int i1 = abyte4.length; i1 < 32; i1++) abyte3[k++] = 0;

	char c = getDatabaseInfo().getDatabaseFlags();
	abyte3[k++] = (byte)((c & 0xff00) / 256);
	abyte3[k++] = (byte)((c & 0xff) / 1);
	c = (char)getDatabaseInfo().getVersion();
	abyte3[k++] = (byte)((c & 0xff00) / 256);
	abyte3[k++] = (byte)((c & 0xff) / 1);
	DLP_Date dlp_date = getDatabaseInfo().getCreationTime();
	int i3 = dlp_date.convertToSeconds();
	abyte3[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	abyte3[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	abyte3[k++] = (byte)((i3 & 0xff00) / 256);
	abyte3[k++] = (byte)((i3 & 0xff) / 1);
	dlp_date = getDatabaseInfo().getModificationTime();
	i3 = dlp_date.convertToSeconds();
	abyte3[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	abyte3[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	abyte3[k++] = (byte)((i3 & 0xff00) / 256);
	abyte3[k++] = (byte)((i3 & 0xff) / 1);
	dlp_date = getDatabaseInfo().getBackupTime();
	i3 = dlp_date.convertToSeconds();
	abyte3[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	abyte3[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	abyte3[k++] = (byte)((i3 & 0xff00) / 256);
	abyte3[k++] = (byte)((i3 & 0xff) / 1);
	i3 = getDatabaseInfo().getModificationNumber();
	abyte3[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	abyte3[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	abyte3[k++] = (byte)((i3 & 0xff00) / 256);
	abyte3[k++] = (byte)((i3 & 0xff) / 1);
	int l2 = 78 + getElements() * 10;

	if(getApplicationBlock() != null) {
		i3 = l2;
		abyte3[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
		abyte3[k++] = (byte)((i3 & 0xff0000) / 0x10000);
		abyte3[k++] = (byte)((i3 & 0xff00) / 256);
		abyte3[k++] = (byte)((i3 & 0xff) / 1);
		l2 += getApplicationBlock().getData().length;
	}

	if(getSortBlock() != null) {
		i3 = l2;
		abyte3[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
		abyte3[k++] = (byte)((i3 & 0xff0000) / 0x10000);
		abyte3[k++] = (byte)((i3 & 0xff00) / 256);
		abyte3[k++] = (byte)((i3 & 0xff) / 1);
		l2 += getSortBlock().getData().length;
	}

	i3 = getDatabaseInfo().getType();
	abyte3[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	abyte3[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	abyte3[k++] = (byte)((i3 & 0xff00) / 256);
	abyte3[k++] = (byte)((i3 & 0xff) / 1);
	i3 = getDatabaseInfo().getCreator();
	abyte3[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	abyte3[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	abyte3[k++] = (byte)((i3 & 0xff00) / 256);
	abyte3[k++] = (byte)((i3 & 0xff) / 1);
	for(int j1 = 0; j1 < 8; j1++) abyte3[k++] = 0;

	c = (char)getElements();
	abyte3[k++] = (byte)((c & 0xff00) / 256);
	abyte3[k++] = (byte)((c & 0xff) / 1);

	for(int k1 = 0; k1 < getElements(); k1++) {
		DLPRecord dlprecord = (DLPRecord)getElement(k1);
		int j3 = l2;
		abyte3[k++] = (byte)((j3 & 0xff000000) / 0x1000000);
		abyte3[k++] = (byte)((j3 & 0xff0000) / 0x10000);
		abyte3[k++] = (byte)((j3 & 0xff00) / 256);
		abyte3[k++] = (byte)((j3 & 0xff) / 1);
		abyte3[k++] = dlprecord.getAttributes();
		char c1 = (char)dlprecord.getRecordID();
		abyte3[k++] = 0;
		abyte3[k++] = (byte)((c1 & 0xff00) / 256);
		abyte3[k++] = (byte)((c1 & 0xff) / 1);
		l2 += dlprecord.getData().length;
	}

	if(getApplicationBlock() != null) {
		byte abyte0[] = getApplicationBlock().getData();
		//for(int l1 = 0; l1 < abyte0.length; l1++) abyte3[k++] = abyte0[l1];
		System.arraycopy(abyte0, 0, abyte3, k, abyte0.length);
		k+=abyte0.length;
	}

	if(getSortBlock() != null) {
		byte abyte1[] = getSortBlock().getData();
		//for(int i2 = 0; i2 < abyte1.length; i2++) abyte3[k++] = abyte1[i2];
		System.arraycopy(abyte1, 0, abyte3, k, abyte1.length);
		k+=abyte1.length;
	}

	for(int j2 = 0; j2 < getElements(); j2++) {
		DLPRecord dlprecord1 = (DLPRecord)getElement(j2);
		byte abyte2[] = dlprecord1.getData();
		//for(int k2 = 0; k2 < abyte2.length; k2++) abyte3[k++] = abyte2[k2];
		System.arraycopy(abyte2, 0, abyte3, k, abyte2.length);
		k+=abyte2.length;
	}

	String s1 = System.getProperty("file.separator");
	String s2;

	if(s.endsWith(s1)) s2 = s + getDatabaseInfo().getName() + ".PDB";
	else s2 = s + s1 + getDatabaseInfo().getName() + ".PDB";

	try {
		FileOutputStream fileoutputstream = new FileOutputStream(s2);
		fileoutputstream.write(abyte3);
		fileoutputstream.close();
	} catch(Exception exception) {
		System.out.println("Unable to write database due to exception: " + exception.toString());
	}
}
private void exportPRC(String s) {
	int i = 78 + 10 * getElements();
	for(int j = 0; j < getElements(); j++) i += ((DLPResource)getElement(j)).getData().length;

	byte abyte1[] = new byte[i];
	int k = 0;
	byte abyte2[] = getDatabaseInfo().getName().getBytes();

	//for(int l = 0; l < abyte2.length; l++) abyte1[k++] = abyte2[l];
	System.arraycopy(abyte2, 0, abyte1, k, abyte2.length);
	k+=abyte2.length;
	
	for(int i1 = abyte2.length; i1 < 32; i1++) abyte1[k++] = 0;

	char c = getDatabaseInfo().getDatabaseFlags();
	abyte1[k++] = (byte)((c & 0xff00) / 256);
	abyte1[k++] = (byte)((c & 0xff) / 1);
	c = (char)getDatabaseInfo().getVersion();
	abyte1[k++] = (byte)((c & 0xff00) / 256);
	abyte1[k++] = (byte)((c & 0xff) / 1);
	DLP_Date dlp_date = getDatabaseInfo().getCreationTime();
	int l2 = dlp_date.convertToSeconds();
	abyte1[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	abyte1[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	abyte1[k++] = (byte)((l2 & 0xff00) / 256);
	abyte1[k++] = (byte)((l2 & 0xff) / 1);
	dlp_date = getDatabaseInfo().getModificationTime();
	l2 = dlp_date.convertToSeconds();
	abyte1[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	abyte1[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	abyte1[k++] = (byte)((l2 & 0xff00) / 256);
	abyte1[k++] = (byte)((l2 & 0xff) / 1);
	dlp_date = getDatabaseInfo().getBackupTime();
	l2 = dlp_date.convertToSeconds();
	abyte1[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	abyte1[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	abyte1[k++] = (byte)((l2 & 0xff00) / 256);
	abyte1[k++] = (byte)((l2 & 0xff) / 1);
	l2 = getDatabaseInfo().getModificationNumber();
	abyte1[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	abyte1[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	abyte1[k++] = (byte)((l2 & 0xff00) / 256);
	abyte1[k++] = (byte)((l2 & 0xff) / 1);
	for(int j1 = 0; j1 < 8; j1++) abyte1[k++] = 0;

	l2 = getDatabaseInfo().getType();
	abyte1[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	abyte1[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	abyte1[k++] = (byte)((l2 & 0xff00) / 256);
	abyte1[k++] = (byte)((l2 & 0xff) / 1);
	l2 = getDatabaseInfo().getCreator();
	abyte1[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	abyte1[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	abyte1[k++] = (byte)((l2 & 0xff00) / 256);
	abyte1[k++] = (byte)((l2 & 0xff) / 1);
	for(int k1 = 0; k1 < 8; k1++) abyte1[k++] = 0;

	c = (char)getElements();
	abyte1[k++] = (byte)((c & 0xff00) / 256);
	abyte1[k++] = (byte)((c & 0xff) / 1);
	int k2 = k + getElements() * 10;

	for(int l1 = 0; l1 < getElements(); l1++) {
		DLPResource dlpresource = (DLPResource)getElement(l1);
		int i3 = dlpresource.getResourceType();
		abyte1[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
		abyte1[k++] = (byte)((i3 & 0xff0000) / 0x10000);
		abyte1[k++] = (byte)((i3 & 0xff00) / 256);
		abyte1[k++] = (byte)((i3 & 0xff) / 1);
		char c1 = dlpresource.getResourceID();
		abyte1[k++] = (byte)((c1 & 0xff00) / 256);
		abyte1[k++] = (byte)((c1 & 0xff) / 1);
		i3 = k2;
		abyte1[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
		abyte1[k++] = (byte)((i3 & 0xff0000) / 0x10000);
		abyte1[k++] = (byte)((i3 & 0xff00) / 256);
		abyte1[k++] = (byte)((i3 & 0xff) / 1);
		k2 += dlpresource.getData().length;
	}

	for(int i2 = 0; i2 < getElements(); i2++) {
		DLPResource dlpresource1 = (DLPResource)getElement(i2);
		byte abyte0[] = dlpresource1.getData();
		//for(int j2 = 0; j2 < abyte0.length; j2++) abyte1[k++] = abyte0[j2];
		System.arraycopy(abyte0, 0, abyte1, k, abyte0.length);
		k+=abyte0.length;
	}

	String s1 = System.getProperty("file.separator");
	String s2;

	if(s.endsWith(s1)) s2 = s + getDatabaseInfo().getName() + ".PRC";
	else s2 = s + s1 + getDatabaseInfo().getName() + ".PRC";
	
	try {
		FileOutputStream fileoutputstream = new FileOutputStream(s2);
		fileoutputstream.write(abyte1);
		fileoutputstream.close();
	} catch(Exception exception) {
		System.out.println("Unable to write database due to exception: " + exception.toString());
	}
}
public DLPBlock getApplicationBlock() {
	return applicationBlock;
}
public DLPDatabaseInfo getDatabaseInfo() {
	return databaseInfo;
}
public Object getElement(int i) {
	if(i >= data.size()) return null;
	else return data.elementAt(i);
}
public int getElements() {
	return data.size();
}
public DLPBlock getSortBlock() {
	return sortBlock;
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
String getUniqueDBID() {
	return getDatabaseInfo().getUniqueDBID();
}
private static DLPDatabase importDB(InputStream inputStream) throws DatabaseFormatException {
	DLPDatabase db = new DLPDatabase();
	DLPDatabaseInfo dbinfo = new DLPDatabaseInfo();
	int i = 0;

	// Read the stream into a buffer
	try {
		byte buf[] = readStream(inputStream);

		// Read the database name
		byte temp[] = new byte[32];
		while (buf[i] != 0)
			temp[i] = buf[i++];
		dbinfo.setName(new String(temp));

		// Read the database header
		i = 32;
		dbinfo.setDatabaseFlags(UnsignedByte.unsignedBytes2Char(buf[i++], buf[i++]));
		dbinfo.setVersion(UnsignedByte.unsignedBytes2Char(buf[i++], buf[i++])); //34

		dbinfo.setCreationTime(new DLP_Date(DLP_Date.seconds2Calendar(UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++])))); //36
		dbinfo.setModificationTime(new DLP_Date(DLP_Date.seconds2Calendar(UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++])))); //40
		dbinfo.setBackupTime(new DLP_Date(DLP_Date.seconds2Calendar(UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++])))); //44
		dbinfo.setModificationNumber(UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++])); //48

		int appInfoOffset = UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++]); //52
		int sortBlockOffset = UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++]); //56

		dbinfo.setType(UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++])); //60
		dbinfo.setCreator(UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++])); //64

		int uniqueIDSeed = UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++]); //68
		int nextRecordList = UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++]); //72
		char numEntries = UnsignedByte.unsignedBytes2Char(buf[i++], buf[i++]); //76

		db.setDatabaseInfo(dbinfo);
		db.setIsResourceDB(db.getDatabaseInfo().checkDatabaseFlag(DLPDatabase.RESOURCE_DATABASE));

		// Read the Application Block
		//
		if (appInfoOffset != 0) {
			int nextOffset = (sortBlockOffset == 0 ? (numEntries == 0 ? buf.length : UnsignedByte.unsignedBytes2Int(buf[78], buf[79], buf[80], buf[81])) : sortBlockOffset);
			byte tempAppInfo[] = new byte[nextOffset - appInfoOffset];
			System.arraycopy(buf, appInfoOffset, tempAppInfo, 0, nextOffset - appInfoOffset);
			db.setApplicationBlock(new DLPBlock(tempAppInfo));
		}
		// Read the Sort Block
		if (sortBlockOffset != 0) {
			int nextOffset = (numEntries == 0 ? buf.length : UnsignedByte.unsignedBytes2Int(buf[78], buf[79], buf[80], buf[81]));
			byte tempSortBlock[] = new byte[nextOffset - sortBlockOffset];
			System.arraycopy(buf, sortBlockOffset, tempSortBlock, 0, nextOffset - sortBlockOffset);
			db.setSortBlock(new DLPBlock(tempSortBlock));
		}

		// Read the records
		// First the record header, then the record itself
		i = 78;
		for (int j = 0; j < numEntries; j++) {
			if (db.getDatabaseInfo().checkDatabaseFlag(DLPDatabase.RESOURCE_DATABASE)) {
				DLPResource resource = new DLPResource();
				resource.setResourceType(UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++]));
				resource.setResourceID(UnsignedByte.unsignedBytes2Char(buf[i++], buf[i++]));
				int recordOffset = UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++]);
				int nextRecOffset;
				if (j != numEntries - 1)
					nextRecOffset = UnsignedByte.unsignedBytes2Int(buf[i + 6], buf[i + 7], buf[i + 8], buf[i + 9]);
				else
					nextRecOffset = buf.length;
				byte tempResource[] = new byte[nextRecOffset - recordOffset];
				resource.setResourceSize((char) tempResource.length);
				System.arraycopy(buf, recordOffset, tempResource, 0, nextRecOffset - recordOffset);
				resource.setData(tempResource);
				db.addElement(resource);
			} else {
				DLPRecord record = new DLPRecord();
				int recordOffset = UnsignedByte.unsignedBytes2Int(buf[i++], buf[i++], buf[i++], buf[i++]);
				// Set the attributes and category, they're packed into one byte
				byte attr = buf[i++];
				record.setAttributes((byte) (attr & 0xf0));
				record.setCategory((byte) (attr & 0x0f));
				record.setRecordID(UnsignedByte.unsignedBytes2Int((byte) 0, buf[i++], buf[i++], buf[i++]));
				int nextRecOffset;

				// Query the next offset
				if (j != numEntries - 1) {
					nextRecOffset = UnsignedByte.unsignedBytes2Int(buf[i], buf[i + 1], buf[i + 2], buf[i + 3]);
				} else {
					nextRecOffset = buf.length;
				}
				byte tempRecord[] = new byte[nextRecOffset - recordOffset];
				record.setRecordSize((char) tempRecord.length);
				System.arraycopy(buf, recordOffset, tempRecord, 0, nextRecOffset - recordOffset);
				record.setData(tempRecord);
				db.addElement(record);
			}
		}
		return db;
	} catch (Throwable throwable) {
		throw new DatabaseFormatException(throwable.toString());
	}
}

public static DLPDatabase importFromFile(String filename) throws DatabaseFormatException {
   return importFromFile(new File(filename));
} // end-method

public static DLPDatabase importFromFile(File filename) throws DatabaseFormatException {
	FileInputStream inputStream;
	DLPDatabase db;

	// Open the file
	try {
		inputStream = new FileInputStream(filename);
	} catch (IOException ioexception) {
		throw new DatabaseFormatException(ioexception.toString());
	}

	// Import the database
	try {
		db = importDB(inputStream);
		inputStream.close();
		return db;
	} catch (Throwable throwable) {
		try {
			inputStream.close();
		} catch (Exception ex) {
		}
		throw new DatabaseFormatException(throwable.toString());
	}
}

public static DLPDatabase importFromURL(URL url) throws DatabaseFormatException {
	DLPDatabase db;
	DataInputStream inputStream;

	// Open the stream
	try {
		inputStream = new DataInputStream(url.openStream());
	} catch (IOException ioe) {
		throw new DatabaseFormatException(ioe.toString());
	}
	// Import the database
	try {
		db = importDB(inputStream);
		inputStream.close();
		return db;
	} catch (Throwable throwable) {
		try {
			inputStream.close();
		} catch (Exception ex) {
		}
		throw new DatabaseFormatException(throwable.toString());
	}
}
public boolean isResourceDB() {
	return isResourceDB;
}
private static byte[] readStream(InputStream stream) throws Exception {
	byte buffer[] = null;

	// if the stream is a file
	if (stream instanceof FileInputStream) {
		try {
			buffer = new byte[ ((FileInputStream) stream).available()];
			((FileInputStream) stream).read(buffer);
		} catch (IOException ioe) {
			throw ioe;
		}
	} else {
		int len = 0x10000; // 64K
		buffer = new byte[len]; // 64K
		int n = 0;
		int count = 0;
		do {
			while (n < len) {
				count = stream.read(buffer, n, len - n);
				if (count < 0)
					break;
				n += count;
			}
			if (count < 0)
				break;
			// increase the buffer
			len = len + 0x10000;
			byte temp[] = new byte[len];
			System.arraycopy(buffer, 0, temp, 0, buffer.length);
			buffer = temp;
		} while (count > 0);

		// copy into the valid size
		byte temp[] = new byte[n];
		System.arraycopy(buffer, 0, temp, 0, n);
		buffer = temp;
	}
	return buffer;
}
public void setApplicationBlock(DLPBlock dlpblock) {
	applicationBlock = dlpblock;
}
private void setDatabaseInfo(DLPDatabaseInfo dlpdatabaseinfo) {
	databaseInfo = dlpdatabaseinfo;
}
private void setIsResourceDB(boolean flag) {
	isResourceDB = flag;
}
public void setSortBlock(DLPBlock dlpblock) {
	sortBlock = dlpblock;
}
}
