// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.Protocol.Util;

import jSyncManager.Protocol.DLPFunctionCallException;
import jSyncManager.Tools.UnsignedByte;
import java.io.Serializable;

/** DLPRecord class.
  * This class holds a single record of data.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */
  
public class DLPRecord implements Serializable {
	protected int recordID;
	protected char index;
	protected char recordSize;
	protected byte attributes;
	protected byte category;
	protected byte data[];
	public static final byte DELETE_ALL_RECORDS = -128;
	public static final byte DELETE_ALL_IN_CATEGORY = 64;
	public static final byte SORT_DATABASE = -128;
	public static final byte DELETED = -128;
	public static final byte DIRTY = 64;
	public static final byte BUSY = 32;
	public static final byte SECRET = 16;
	public static final byte ARCHIVED = 8;
	public static final byte DATA_INCLUDED = (byte)0x80;
public DLPRecord() {
	recordID = 0;
	index = 0;
	recordSize = 0;
	attributes = 0;
	category = 0;
}
public DLPRecord(byte abyte0[]) throws DLPFunctionCallException {
	recordID = 0;
	index = 0;
	recordSize = 0;
	attributes = 0;
	category = 0;
	int i = 0;

	try {
		setRecordID(UnsignedByte.unsignedBytes2Int(abyte0[i++], abyte0[i++], abyte0[i++], abyte0[i++]));
		setIndex(UnsignedByte.unsignedBytes2Char(abyte0[i++], abyte0[i++]));
		setRecordSize(UnsignedByte.unsignedBytes2Char(abyte0[i++], abyte0[i++]));
		setAttributes(abyte0[i++]);
		setCategory(abyte0[i++]);
		data = new byte[abyte0.length - 10];
		//for(int j = 0; j < data.length; j++) data[j] = abyte0[i++];
		System.arraycopy(abyte0, i, data, 0, data.length);

	} catch(Throwable throwable) {
			throw new DLPFunctionCallException(throwable.toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
}
/**
 * Insert the method's description here.
 * Creation date: (15/06/00 5:35:46 AM)
 * @return boolean
 * @param value byte
 */
public boolean checkAttribute(byte value) {
	return (attributes&value)!=0;
}
private void generateData() {
}
public byte getAttributes() {
	return attributes;
}
public byte getCategory() {
	return category;
}
public byte[] getData() {
	return data;
}
public char getIndex() {
	return index;
}
public static int getLength(byte data[], int i) {
	int j;
	for(j = i; data[j] != 0; j++);
	return (j - i) + 1;
}
public int getRecordID() {
	return recordID;
}
public char getRecordSize() {
	return recordSize;
}
private void parseFields() {

}
void setAttributes(byte byte0) {
	attributes = byte0;
}
void setCategory(byte byte0) {
	category = byte0;
}
void setData(byte abyte0[]) {
	data = abyte0;
}
void setIndex(char c) {
	index = c;
}
public void setRecordID(int i) {
	recordID = i;
}
void setRecordSize(char c) {
	recordSize = c;
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String toString() {
	StringBuffer buf=new StringBuffer();

	for(int i=0;i<data.length;i++) {
		buf.append(UnsignedByte.toString(data[i])+" ");
		if ((i+1)%8==0) buf.append("\n");
	}

	buf.append("\n\n");
	return buf.toString();
}
}
