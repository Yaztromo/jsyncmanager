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
// $Id: DLPDatabase.java,v 1.8 2003/05/12 14:28:00 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.*;
import java.net.URL;
import java.util.Vector;

// ==========================================================================

/** A class representing an entire handheld database.
  * This class holds a single database.  Note that this construct is not directly 
  * readable or writable to or from a handheld device -- instead it's a container class 
  * that can hold all of the other elements that can be read or written to the handheld device.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: dingodave $ on $Date: 2003/05/12 14:28:00 $.
  * @version $Revision: 1.8 $
  */
public class DLPDatabase implements Serializable {
	private boolean isResourceDB;
	private Vector data;
	private DLPDatabaseInfo databaseInfo;
	private DLPBlock applicationBlock;
	private DLPBlock sortBlock;

   /** A flag to denate that this is a RAM-based database.                    */
	public static final byte RAM_BASED_DB_FLAG = (byte)0x80;

   /** A flag to denate that this is a ROM-based database.                    */
	public static final byte ROM_BASED_DB_FLAG = (byte)0x40;

   /** A flag to denote that during a call to read the database list, multiple
     * entries are allowed in the response.
     */
	public static final byte READ_MULTI_FLAG = (byte)0x20;

   /** A flag to denote that this is a resource (application) database.       */
	public static final char RESOURCE_DATABASE = 1;

   /** A flag to denote that this database is flagged as read-only.           */
	public static final char READ_ONLY = 2;

   /** A flag to denote that the app info block is dirty (modified).          */
	public static final char APP_INFO_DIRTY = 4;

   /** A flag to denote that this database should be backed up at sync time.  */
	public static final char BACKUP_FLAG = 8;

   /** A flag to denote that it's okay to write a newer version of this database
     * with a different name if this database is currently open.
     */
	public static final char INSTALL_NEWER = 16;

   /** A flag to denote that the handheld should be reset after the installation of this database.
     */
	public static final char RESET_AFTER_INSTALL = 32;

   /** A flag to denote that this database should employ copy protection.
     * Copy protection is typically used to prevent IR beaming of the database.
     */
	public static final char COPY_PREVENTION = 128;

   /** A flag to denote that the database is open.                            */
	public static final char DB_OPEN = 32768;

   /** A flag to denote that the database should be opened in read mode.      */
	public static final byte READ_MODE = -128;

   /** A flag to denote that the database should be opened in write mode.     */
	public static final byte WRITE_MODE = 64;

   /** A flag to denote that the database should be opened in exclusive mode. */
	public static final byte EXCLUSIVE_MODE = 32;

   /** A flag to denote that secret records should be shown.                  */
	public static final byte SHOW_SECRET = 16;

// ==========================================================================

/** DLPDatabase default constructor
 */
private DLPDatabase() {
	isResourceDB = false;
	data = new Vector();
	databaseInfo = null;
	applicationBlock = null;
	sortBlock = null;
} // end-constructor

// --------------------------------------------------------------------------

/** DLPDatabase constructor, with a flag denoting whether this is a resource DB 
 * or not, and the DLPDatabaseInfo block.
 * @param flag boolean flag denoting whether this is a resource DB or not.
 * @param dlpdatabaseinfo DLPDatabaseInfo block.
 */
public DLPDatabase(boolean flag, DLPDatabaseInfo dlpdatabaseinfo) {
	isResourceDB = false;
	data = new Vector();
	databaseInfo = null;
	applicationBlock = null;
	sortBlock = null;
	setIsResourceDB(flag);
	setDatabaseInfo(dlpdatabaseinfo);
} // end-constructor

// ==========================================================================

/** Add an element in the form of a DLPRecord to the database.
 * @param dlprecord DLPRecord to be inserted.
 */
public void addElement(DLPRecord dlprecord) {
	data.addElement(dlprecord);
} // end-method

// --------------------------------------------------------------------------

/** Add an element in the form of a DLPResource to the database.
 * @param dlpresource DLPResource to be inserted.
 */
public void addElement(DLPResource dlpresource) {
	data.addElement(dlpresource);
} // end-method

// --------------------------------------------------------------------------

/** Convert a byte array block to a file.
 * This returns null.
 */
public byte[] convert2File() {
	return null;
} // end-method

// --------------------------------------------------------------------------

/** Export a database to a java.io.File.
 * @param s String name of file to export to.
 */
public void exportDatabase(String s) {
	java.io.File file=new java.io.File(s);
	if (file.isFile()) file.delete();
	if(!file.exists()) file.mkdirs();
	
	if(isResourceDB()) exportPRC(s);
	else exportPDB(s);
} // end-method

// --------------------------------------------------------------------------

/** Export a database to a PDB-format file.
 * @param s String name of file to export to.
 */
private void exportPDB(String s) {
	int i = 78 + 10 * getElements();
	if(getApplicationBlock() != null) i += getApplicationBlock().getData().length;
	if(getSortBlock() != null) i += getSortBlock().getData().length;
	for(int j = 0; j < getElements(); j++) i += ((DLPRecord)getElement(j)).getData().length;

	byte data1[] = new byte[i];
	int k = 0;
	byte data2[] = getDatabaseInfo().getName().getBytes();

	System.arraycopy(data2, 0, data1, k, data2.length);
	k+=data2.length;

	for(int i1 = data2.length; i1 < 32; i1++) data1[k++] = 0;

	char c = getDatabaseInfo().getDatabaseFlags();
	data1[k++] = (byte)((c & 0xff00) / 256);
	data1[k++] = (byte)((c & 0xff) / 1);
	c = (char)getDatabaseInfo().getVersion();
	data1[k++] = (byte)((c & 0xff00) / 256);
	data1[k++] = (byte)((c & 0xff) / 1);
	DLP_Date dlp_date = getDatabaseInfo().getCreationTime();
	int i3 = dlp_date.convertToSeconds();
	data1[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	data1[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	data1[k++] = (byte)((i3 & 0xff00) / 256);
	data1[k++] = (byte)((i3 & 0xff) / 1);
	dlp_date = getDatabaseInfo().getModificationTime();
	i3 = dlp_date.convertToSeconds();
	data1[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	data1[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	data1[k++] = (byte)((i3 & 0xff00) / 256);
	data1[k++] = (byte)((i3 & 0xff) / 1);
	dlp_date = getDatabaseInfo().getBackupTime();
	i3 = dlp_date.convertToSeconds();
	data1[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	data1[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	data1[k++] = (byte)((i3 & 0xff00) / 256);
	data1[k++] = (byte)((i3 & 0xff) / 1);
	i3 = getDatabaseInfo().getModificationNumber();
	data1[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	data1[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	data1[k++] = (byte)((i3 & 0xff00) / 256);
	data1[k++] = (byte)((i3 & 0xff) / 1);
	int l2 = 78 + getElements() * 10;

	if(getApplicationBlock() != null) {
		i3 = l2;
		data1[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
		data1[k++] = (byte)((i3 & 0xff0000) / 0x10000);
		data1[k++] = (byte)((i3 & 0xff00) / 256);
		data1[k++] = (byte)((i3 & 0xff) / 1);
		l2 += getApplicationBlock().getData().length;
	} else {
    for (int z=0;z<4;z++) data1[k++]=0;
   } /* endif */

	if(getSortBlock() != null) {
		i3 = l2;
		data1[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
		data1[k++] = (byte)((i3 & 0xff0000) / 0x10000);
		data1[k++] = (byte)((i3 & 0xff00) / 256);
		data1[k++] = (byte)((i3 & 0xff) / 1);
		l2 += getSortBlock().getData().length;
	} else {
    for (int z=0;z<4;z++) data1[k++]=0;
   } /* endif */

	i3 = getDatabaseInfo().getType();
	data1[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	data1[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	data1[k++] = (byte)((i3 & 0xff00) / 256);
	data1[k++] = (byte)((i3 & 0xff) / 1);
	i3 = getDatabaseInfo().getCreator();
	data1[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
	data1[k++] = (byte)((i3 & 0xff0000) / 0x10000);
	data1[k++] = (byte)((i3 & 0xff00) / 256);
	data1[k++] = (byte)((i3 & 0xff) / 1);
	for(int j1 = 0; j1 < 8; j1++) data1[k++] = 0;

	c = (char)getElements();
	data1[k++] = (byte)((c & 0xff00) / 256);
	data1[k++] = (byte)((c & 0xff) / 1);

	for(int k1 = 0; k1 < getElements(); k1++) {
		DLPRecord dlprecord = (DLPRecord)getElement(k1);
		int j3 = l2;
		data1[k++] = (byte)((j3 & 0xff000000) / 0x1000000);
		data1[k++] = (byte)((j3 & 0xff0000) / 0x10000);
		data1[k++] = (byte)((j3 & 0xff00) / 256);
		data1[k++] = (byte)((j3 & 0xff) / 1);
		data1[k++] = dlprecord.getAttributes();
		char c1 = (char)dlprecord.getRecordID();
		data1[k++] = 0;
		data1[k++] = (byte)((c1 & 0xff00) / 256);
		data1[k++] = (byte)((c1 & 0xff) / 1);
		l2 += dlprecord.getData().length;
	}

	if(getApplicationBlock() != null) {
		byte data10[] = getApplicationBlock().getData();
		//for(int l1 = 0; l1 < data10.length; l1++) data1[k++] = data10[l1];
		System.arraycopy(data10, 0, data1, k, data10.length);
		k+=data10.length;
	}

	if(getSortBlock() != null) {
		byte data11[] = getSortBlock().getData();
		System.arraycopy(data11, 0, data1, k, data11.length);
		k+=data11.length;
	}

	for(int j2 = 0; j2 < getElements(); j2++) {
		DLPRecord dlprecord1 = (DLPRecord)getElement(j2);
		byte data12[] = dlprecord1.getData();
		System.arraycopy(data12, 0, data1, k, data12.length);
		k+=data12.length;
	}

	String s1 = System.getProperty("file.separator");
	String s2;

	if(s.endsWith(s1)) s2 = s + getDatabaseInfo().getName() + ".PDB";
	else s2 = s + s1 + getDatabaseInfo().getName() + ".PDB";

	try {
		FileOutputStream fileoutputstream = new FileOutputStream(s2);
		fileoutputstream.write(data1);
		fileoutputstream.close();
	} catch(Exception exception) {
		System.out.println("Unable to write database due to exception: " + exception.toString());
	}
} // end-method

// --------------------------------------------------------------------------

/** Export a PRC-format file.
 * @param s String name of file to export to.
 */
private void exportPRC(String s) {
	int i = 78 + 10 * getElements();
	for(int j = 0; j < getElements(); j++) i += ((DLPResource)getElement(j)).getData().length;

	byte data11[] = new byte[i];
	int k = 0;
	byte data12[] = getDatabaseInfo().getName().getBytes();

	//for(int l = 0; l < data12.length; l++) data11[k++] = data12[l];
	System.arraycopy(data12, 0, data11, k, data12.length);
	k+=data12.length;
	
	for(int i1 = data12.length; i1 < 32; i1++) data11[k++] = 0;

	char c = getDatabaseInfo().getDatabaseFlags();
	data11[k++] = (byte)((c & 0xff00) / 256);
	data11[k++] = (byte)((c & 0xff) / 1);
	c = (char)getDatabaseInfo().getVersion();
	data11[k++] = (byte)((c & 0xff00) / 256);
	data11[k++] = (byte)((c & 0xff) / 1);
	DLP_Date dlp_date = getDatabaseInfo().getCreationTime();
	int l2 = dlp_date.convertToSeconds();
	data11[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	data11[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	data11[k++] = (byte)((l2 & 0xff00) / 256);
	data11[k++] = (byte)((l2 & 0xff) / 1);
	dlp_date = getDatabaseInfo().getModificationTime();
	l2 = dlp_date.convertToSeconds();
	data11[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	data11[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	data11[k++] = (byte)((l2 & 0xff00) / 256);
	data11[k++] = (byte)((l2 & 0xff) / 1);
	dlp_date = getDatabaseInfo().getBackupTime();
	l2 = dlp_date.convertToSeconds();
	data11[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	data11[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	data11[k++] = (byte)((l2 & 0xff00) / 256);
	data11[k++] = (byte)((l2 & 0xff) / 1);
	l2 = getDatabaseInfo().getModificationNumber();
	data11[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	data11[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	data11[k++] = (byte)((l2 & 0xff00) / 256);
	data11[k++] = (byte)((l2 & 0xff) / 1);
	for(int j1 = 0; j1 < 8; j1++) data11[k++] = 0;

	l2 = getDatabaseInfo().getType();
	data11[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	data11[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	data11[k++] = (byte)((l2 & 0xff00) / 256);
	data11[k++] = (byte)((l2 & 0xff) / 1);
	l2 = getDatabaseInfo().getCreator();
	data11[k++] = (byte)((l2 & 0xff000000) / 0x1000000);
	data11[k++] = (byte)((l2 & 0xff0000) / 0x10000);
	data11[k++] = (byte)((l2 & 0xff00) / 256);
	data11[k++] = (byte)((l2 & 0xff) / 1);
	for(int k1 = 0; k1 < 8; k1++) data11[k++] = 0;

	c = (char)getElements();
	data11[k++] = (byte)((c & 0xff00) / 256);
	data11[k++] = (byte)((c & 0xff) / 1);
	int k2 = k + getElements() * 10;

	for(int l1 = 0; l1 < getElements(); l1++) {
		DLPResource dlpresource = (DLPResource)getElement(l1);
		int i3 = dlpresource.getResourceType();
		data11[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
		data11[k++] = (byte)((i3 & 0xff0000) / 0x10000);
		data11[k++] = (byte)((i3 & 0xff00) / 256);
		data11[k++] = (byte)((i3 & 0xff) / 1);
		char c1 = dlpresource.getResourceID();
		data11[k++] = (byte)((c1 & 0xff00) / 256);
		data11[k++] = (byte)((c1 & 0xff) / 1);
		i3 = k2;
		data11[k++] = (byte)((i3 & 0xff000000) / 0x1000000);
		data11[k++] = (byte)((i3 & 0xff0000) / 0x10000);
		data11[k++] = (byte)((i3 & 0xff00) / 256);
		data11[k++] = (byte)((i3 & 0xff) / 1);
		k2 += dlpresource.getData().length;
	}

	for(int i2 = 0; i2 < getElements(); i2++) {
		DLPResource dlpresource1 = (DLPResource)getElement(i2);
		byte data10[] = dlpresource1.getData();
		//for(int j2 = 0; j2 < data10.length; j2++) data11[k++] = data10[j2];
		System.arraycopy(data10, 0, data11, k, data10.length);
		k+=data10.length;
	}

	String s1 = System.getProperty("file.separator");
	String s2;

	if(s.endsWith(s1)) s2 = s + getDatabaseInfo().getName() + ".PRC";
	else s2 = s + s1 + getDatabaseInfo().getName() + ".PRC";
	
	try {
		FileOutputStream fileoutputstream = new FileOutputStream(s2);
		fileoutputstream.write(data11);
		fileoutputstream.close();
	} catch(Exception exception) {
		System.out.println("Unable to write database due to exception: " + exception.toString());
	}
} // end-method

// --------------------------------------------------------------------------

/** Get DLPBlock application block.
 * @return DLPBlock.
 */
public DLPBlock getApplicationBlock() {
	return applicationBlock;
} // end-method

// --------------------------------------------------------------------------

/** Get DLPDatabaseInfo object.
 * @return DLPDatabaseInfo.
 */
public DLPDatabaseInfo getDatabaseInfo() {
	return databaseInfo;
} // end-method

// --------------------------------------------------------------------------

/** Get an element from the database by index <code>i</code>.
 * @param i int index to element requested.
 * @return java.lang.Object.
 */
public Object getElement(int i) {
	if(i >= data.size()) return null;
	else return data.elementAt(i);
} // end-method

// --------------------------------------------------------------------------

/** Get number of elements in the database.
 * @return int.
 */
public int getElements() {
	return data.size();
} // end-method

// --------------------------------------------------------------------------

/** Get sort block in the form of a DLPBlock.
 * @return DLPBlock.
 */
public DLPBlock getSortBlock() {
	return sortBlock;
} // end-method

// --------------------------------------------------------------------------

/** Get the unique DB ID for this database from the DLPDatabaseInfo object.
 * @return java.lang.String
 */
String getUniqueDBID() {
	return getDatabaseInfo().getUniqueDBID();
} // end-method

// --------------------------------------------------------------------------

/** Import a database from an InputStream.
 * @param inputStream InputStream to read for import.
 * @throws DatabaseFormatException.
 * @return DLPDatabase.
 */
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
      throwable.printStackTrace(System.err);
		throw new DatabaseFormatException(throwable.toString());
	}
} // end-method

// --------------------------------------------------------------------------

/** Import DLPDatabase from File given the String filename.
 * @param filename String filename to import from.
 * @throws DatabaseFormatException.
 * @return DLPDatabase.
 */
public static DLPDatabase importFromFile(String filename) throws DatabaseFormatException {
   return importFromFile(new File(filename));
} // end-method

// --------------------------------------------------------------------------

/** Import DLPDatabase from File given the java.io.File object.
 * @param filename java.io.File object to import from.
 * @throws DatabaseFormatException.
 * @return DLPDatabase.
 */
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
} // end-method

// --------------------------------------------------------------------------

/** Import a database from an java.io.File object.
 * @param url java.net.URL object to read for import.
 * @throws DatabaseFormatException.
 * @return DLPDatabase.
 */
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
} // end-method

// --------------------------------------------------------------------------

/** Return boolean denoting whether this is a Resource DB or not.
 * @return boolean.
 */
public boolean isResourceDB() {
	return isResourceDB;
} // end-method

// --------------------------------------------------------------------------

/** Read a stream input and return a byte[] buffer for parsing.
 * @param stream java.io.InputStream stream to be read..
 * @throws java.lang.Exception.
 * @return byte[].
 */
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
} // end-method

// --------------------------------------------------------------------------

/** Set the ApplicationBlock from a DLPBlock object.
 * @param dlpblock DLPBlock.
 */
public void setApplicationBlock(DLPBlock dlpblock) {
	applicationBlock = dlpblock;
} // end-method

// --------------------------------------------------------------------------

/** Set the Database Info object from a DLPDatabaseInfo object.
 * @param dlpdatabaseinfo DLPDatabaseInfo.
 */
private void setDatabaseInfo(DLPDatabaseInfo dlpdatabaseinfo) {
	databaseInfo = dlpdatabaseinfo;
} // end-method

// --------------------------------------------------------------------------

/** Set the flag denoting whether this is a Resource DB or not.
 * @param flag boolean.
 */
private void setIsResourceDB(boolean flag) {
	isResourceDB = flag;
} // end-method

// --------------------------------------------------------------------------

/** Set the Sort Block from a DLPBLock object.
 * @param dlpblock DLPBlock.
 */
public void setSortBlock(DLPBlock dlpblock) {
	sortBlock = dlpblock;
} // end-method

// ==========================================================================

} // end-class

