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
// $Id: DLPDatabaseInfo.java,v 1.1.1.1 2002/11/27 17:28:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

/** DLPDatabaseInfo class.
  * This class holds the information on a single database.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:08 $.
  * @version $Revision: 1.1.1.1 $
  */
  
public class DLPDatabaseInfo implements Serializable {
	public static final byte EXCLUDE_FROM_SYNC = -128;
	public static final byte RAM_BASED = 64;
	public static final char UNKNOWN_DB_INDEX= '\uFFFF';

	private byte miscFlags=0;
	private char databaseFlags=0;
	private int type=0;
	private int creator=0;
	private int version=0;
	private int modificationNumber=0;
	private DLP_Date creationTime=null;
	private DLP_Date backupTime=null;
	private DLP_Date modificationTime=null;
	private String name=null;
	private char databaseIndex=0;
DLPDatabaseInfo() {
}
public DLPDatabaseInfo(byte dbInfoData[]) throws DLPFunctionCallException {
	int i = 0;
	boolean flag = false;

	try {
		int j = UnsignedByte.intValue(dbInfoData[i++]);
		if((dbInfoData.length < j) | (j > dbInfoData.length + 1)) throw new DLPFunctionCallException("DB Info record size mismatch!", DLPFunctionCallException.NO_DLP_ERROR);
		setMiscFlags(dbInfoData[i++]);
		setDatabaseFlags(UnsignedByte.unsignedBytes2Char(dbInfoData[i++], dbInfoData[i++]));
		setType(UnsignedByte.unsignedBytes2Int(dbInfoData[i++], dbInfoData[i++], dbInfoData[i++], dbInfoData[i++]));
		setCreator(UnsignedByte.unsignedBytes2Int(dbInfoData[i++], dbInfoData[i++], dbInfoData[i++], dbInfoData[i++]));
		setVersion(UnsignedByte.unsignedBytes2Char(dbInfoData[i++], dbInfoData[i++]));
		setModificationNumber(UnsignedByte.unsignedBytes2Int(dbInfoData[i++], dbInfoData[i++], dbInfoData[i++], dbInfoData[i++]));
		byte nameArray[] = new byte[8];
		//for(int k = 0; k < 8; k++) nameArray[k] = dbInfoData[i++];
		System.arraycopy(dbInfoData, i, nameArray, 0, 8);
		i+=8;
		
		setCreationTime(new DLP_Date(nameArray));
		//for(int l = 0; l < 8; l++) nameArray[l] = dbInfoData[i++];
		System.arraycopy(dbInfoData, i, nameArray, 0, 8);
		i+=8;
		
		setModificationTime(new DLP_Date(nameArray));
		//for(int i1 = 0; i1 < 8; i1++) nameArray[i1] = dbInfoData[i++];
		System.arraycopy(dbInfoData, i, nameArray, 0, 8);
		i+=8;

		setBackupTime(new DLP_Date(nameArray));
		setDatabaseIndex(UnsignedByte.unsignedBytes2Char(dbInfoData[i++], dbInfoData[i++]));
		nameArray = new byte[dbInfoData.length - i];
 		//for(int j1 = 0; j1 < nameArray.length; j1++) nameArray[j1] = dbInfoData[i++];
		System.arraycopy(dbInfoData, i, nameArray, 0, nameArray.length);
		i+=nameArray.length;

		setName(new String(nameArray));
	} catch(Throwable throwable) {
		throw new DLPFunctionCallException(throwable.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
}

public boolean checkDatabaseFlag(char c) {
	return (databaseFlags & c) != 0;
}
public boolean checkMiscFlag(byte byte0) {
	return (miscFlags & byte0) != 0;
}
public DLP_Date getBackupTime() {
	return backupTime;
}
public DLP_Date getCreationTime() {
	return creationTime;
}
public int getCreator() {
	return creator;
}
public String getCreatorID() {
	byte abyte0[] = new byte[4];
	int i = 0;
	for(int j = 0x1000000; j > 0; j /= 256) abyte0[i++] = (byte)((creator & j * 255) / j);
	return new String(abyte0);
}
public char getDatabaseFlags() {
	return databaseFlags;
}
public char getDatabaseIndex() {
	return databaseIndex;
}
public byte getMiscFlags() {
	return miscFlags;
}
public int getModificationNumber() {
	return modificationNumber;
}
public DLP_Date getModificationTime() {
	return modificationTime;
}
public String getName() {
	return name.trim();
}
public int getType() {
	return type;
}
public String getTypeID() {
	byte abyte0[] = new byte[4];
	int i = 0;
	for(int j = 0x1000000; j > 0; j /= 256) abyte0[i++] = (byte)((type & j * 255) / j);
	return new String(abyte0);
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
String getUniqueDBID() {
	return getName().replace(' ', '_');
}
public int getVersion() {
	return version;
}
void setBackupTime(DLP_Date dlp_date) {
	backupTime = dlp_date;
}
void setCreationTime(DLP_Date dlp_date) {
	creationTime = dlp_date;
}
void setCreator(int i) {
	creator = i;
}
void setDatabaseFlags(char c) {
	databaseFlags = c;
}
void setDatabaseIndex(char c) {
	databaseIndex = c;
}
void setMiscFlags(byte byte0) {
	miscFlags = byte0;
}
void setModificationNumber(int i) {
	modificationNumber = i;
}
void setModificationTime(DLP_Date dlp_date) {
	modificationTime = dlp_date;
}
void setName(String s) {
	name = s;
}
void setType(int i) {
	type = i;
}
void setVersion(int i) {
	version = i;
}
public String toString() {
	StringBuffer stringbuffer = new StringBuffer();
	stringbuffer.append("  Database Flags:      ");
	if((databaseFlags & '\001') == 1) stringbuffer.append("RESOURCE_DATABASE ");
	if((databaseFlags & 0x2) == 2) stringbuffer.append("READ_ONLY ");
	if((databaseFlags & 0x4) == 4) stringbuffer.append("APP_INFO_DIRTY ");
	if((databaseFlags & 0x8) == 8) stringbuffer.append("BACKUP_FLAG ");
	if((databaseFlags & 0x10) == 16) stringbuffer.append("INSTALL_NEWER ");
	if((databaseFlags & 0x20) == 32) stringbuffer.append("RESET_AFTER_INSTALL ");
	if((databaseFlags & 0x80) == 128) stringbuffer.append("COPY_PREVENTION ");
	if((databaseFlags & 0x8000) == 32768) stringbuffer.append("DB_OPEN ");
	if(databaseFlags == 0) stringbuffer.append("NONE");
	stringbuffer.append("\n");
	stringbuffer.append("  Misc. Flags:         ");
	if((miscFlags & 0xffffff80) == -128) stringbuffer.append("EXCLUDE_FROM_SYNC ");
	if((miscFlags & 0x40) == 64) stringbuffer.append("RAM_BASED ");
	if(miscFlags == 0) stringbuffer.append("NONE");
	stringbuffer.append("\n");
	stringbuffer.append("  Database Name:       " + name.trim() + "\n");
	stringbuffer.append("  Database Type #:     " + getType() + "\n");
	stringbuffer.append("  Database Creator #:  " + getCreator() + "\n");
	stringbuffer.append("  Database Type:       " + getTypeID() + "\n");
	stringbuffer.append("  Database Creator:    " + getCreatorID() + "\n");
	stringbuffer.append("  Database Version:    " + version + "\n");
	stringbuffer.append("  Modification Number: " + modificationNumber + "\n");
	stringbuffer.append("  Creation Time:       " + creationTime.toString() + "\n");
	stringbuffer.append("  Backup Time:         " + backupTime.toString() + "\n");
	stringbuffer.append("  Modification Time:   " + modificationTime.toString() + "\n");
	stringbuffer.append("  Database Index:      ");

	if(getDatabaseIndex() == UNKNOWN_DB_INDEX) stringbuffer.append("Unknown\n");
	else stringbuffer.append((int)getDatabaseIndex());

	return stringbuffer.toString();
}
}
