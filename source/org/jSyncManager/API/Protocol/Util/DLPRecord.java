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
// $Id: DLPRecord.java,v 1.3 2002/12/15 19:28:22 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

/** DLPRecord class.
  * This class holds a single record of data.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/15 19:28:22 $.
  * @version $Revision: 1.3 $
  */
  
public class DLPRecord implements Serializable, DLP_XMLDTD_Interface  {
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
//		System.err.println(this.getClass().getName() + ": RecordSize #" + getIndex() + ": " + (int)getRecordSize() + "\n");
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
/** Get DTD String to embed in the XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return DTD code String
 */
public String getDTD(int indent, boolean needHeader) {
	String xmlstr = new String();
	
	//Set up the DTD code embedded in the XML output
	if (needHeader) {
		xmlstr = "<!DOCTYPE jSyncManagerDLPRecord [\n";
	}
	
	xmlstr += getIndent(indent) + "<!ELEMENT jSyncManagerDLPRecord";
	xmlstr += " (recordID, index, recordSize, attributes, category)>\n";
	
	xmlstr += getIndent(indent + 1) + "<!ELEMENT recordID (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT index (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT recordSize (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT attributes (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT category (#PCDATA)>\n";
	
	if (needHeader) {
		xmlstr += "]>\n";
	}
	
	return xmlstr;
}

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public String getXML() {
	String xmlstr = new String();
	
	xmlstr += getDTD(0, true);
	xmlstr += getXML(0);
	
	return xmlstr;
}

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public String getXML(int indent) {
	String xmlstr = new String();
	
	xmlstr += getIndent(indent) + "<jSyncManagerDLPRecord>\n";
	xmlstr += getIndent(indent + 1) + "<recordID>" + getRecordID() + "</recordid>\n";
	xmlstr += getIndent(indent + 1) + "<index>" + ((int)getIndex()) + "</index>\n";
	xmlstr += getIndent(indent + 1) + "<recordSize>" + ((int)getRecordSize()) + "</recordSize>\n";
	xmlstr += getIndent(indent + 1) + "<attributes>" + getAttributes() + "</attributes>\n";
	xmlstr += getIndent(indent + 1) + "<category>" + getCategory() + "</category>\n";
	xmlstr += getIndent(indent) + "</jSyncManagerDLPRecord>\n";
	
	return xmlstr;
}

protected static String getIndent(int newlevel) {
	String tmpstr = new String();

	for (int ind = 0; ind < newlevel; ind++) {
		tmpstr += "\t";
	}

	return tmpstr;
}
}
