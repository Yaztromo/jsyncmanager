// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: DLPRecord.java,v 1.14 2003/01/17 10:12:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** DLPRecord class.
  * This class holds a single record of data.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/01/17 10:12:08 $.
  * @version $Revision: 1.14 $
  */
  
public class DLPRecord implements Serializable {
   protected byte inputData[];
    
   protected int  recordID = (byte)0;
   protected char index = (byte)0;
   protected char recordSize = (byte)0;
   protected byte attributes = (byte)0;
   protected byte category = (byte)0;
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

// ==========================================================================

/** Empty constructor.  This is useful for creating a new record entry.
  */
public DLPRecord() {
} // end-constructor

// --------------------------------------------------------------------------

/** Create a new DLPRecord object from another DLPRecord type.
  */
public DLPRecord(DLPRecord dlp) {
    setRecordID(dlp.getRecordID());
    setIndex(dlp.getIndex());
    setRecordSize(dlp.getRecordSize());
    setAttributes(dlp.getAttributes());
    setCategory(dlp.getCategory());
    setData(dlp.getData());
} // end-constructor

// --------------------------------------------------------------------------

/** Create a new DLPRecord object from an array of bytes.
  * 
  */
public DLPRecord(byte inputData[]) throws DLPFunctionCallException {
   int i = 0;

   try {
      setRecordID(UnsignedByte.unsignedBytes2Int(inputData[i++], inputData[i++], inputData[i++], inputData[i++]));
      setIndex(UnsignedByte.unsignedBytes2Char(inputData[i++], inputData[i++]));
      setRecordSize(UnsignedByte.unsignedBytes2Char(inputData[i++], inputData[i++]));
      //System.err.println(this.getClass().getName() + ": Record Index/Size: " + getIndex() + " / " + (int)getRecordSize() + "\n");
      setAttributes(inputData[i++]);
      setCategory(inputData[i++]);
      data = new byte[inputData.length - 10];
      System.arraycopy(inputData, i, data, 0, data.length);
   } catch(Throwable throwable) {
      throw new DLPFunctionCallException(throwable.toString(), DLPFunctionCallException.NO_DLP_ERROR);
   } /* endcatch */
} // end-constructor

// ==========================================================================

/**
 * Insert the method's description here.
 * Creation date: (15/06/00 5:35:46 AM)
 * @return boolean
 * @param value byte
 */
public boolean checkAttribute(byte value) {
   return (attributes&value)!=0;
} // end-method

// --------------------------------------------------------------------------

/** Gererates a data array from a set of object fields.
  * Subclasses that parse record data should implement this method so they can
  * reconstruct the data byte array from their object fields so it can be written back
  * to the handheld.  In this class, this method has a null implementation.
  */
private void generateData() {
} // end-method

// --------------------------------------------------------------------------

public byte getAttributes() {
   return attributes;
} // end-method

// --------------------------------------------------------------------------

public byte getCategory() {
   return category;
} // end-method

// --------------------------------------------------------------------------

public byte[] getData() {
   return data;
} // end-method

// --------------------------------------------------------------------------

public char getIndex() {
   return index;
} // end-method

// --------------------------------------------------------------------------

public static int getLength(byte data[], int i) {
   int j;
   for(j = i; data[j] != 0; j++);
   return (j - i) + 1;
} // end-method

// --------------------------------------------------------------------------

public int getRecordID() {
   return recordID;
} // end-method

// --------------------------------------------------------------------------

public char getRecordSize() {
   return recordSize;
} // end-method

// --------------------------------------------------------------------------

/** Parses the record data array into a set of fields.
  * This method should be implemented by subclasses.  For this class, it uses
  * a null implementation, as we don't have anything to parse.
  */
private void parseFields() {
} // end-method

// --------------------------------------------------------------------------

public void setAttributes(byte flags) {
   attributes = flags;
} // end-method

// --------------------------------------------------------------------------

public void setCategory(byte categoryID) {
   category = categoryID;
} // end-method

// --------------------------------------------------------------------------

void setData(byte inputData[]) {
   System.arraycopy(inputData, 0, data, 0, inputData.length);
} // end-method

// --------------------------------------------------------------------------

public void setIndex(char c) {
   index = c;
} // end-method

// --------------------------------------------------------------------------

public void setRecordID(int i) {
   recordID = i;
} // end-method

// --------------------------------------------------------------------------

public void setRecordSize(char c) {
   recordSize = c;
} // end-method

// --------------------------------------------------------------------------

/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String toString() {
   StringBuffer sb=new StringBuffer();

   sb.append("Record ID:      ");sb.append(recordID);sb.append('\n');
   sb.append("Record Index:   ");sb.append((int)index);sb.append('\n');
   sb.append("Record Size:    ");sb.append((int)recordSize);sb.append('\n');
   sb.append("Attributes:     ");

   if (checkAttribute(DELETED)) sb.append("DELETED ");
   if (checkAttribute(DIRTY)) sb.append("DIRTY ");
   if (checkAttribute(BUSY)) sb.append("BUSY ");
   if (checkAttribute(SECRET)) sb.append("SECRET ");
   if (checkAttribute(ARCHIVED)) sb.append("ARCHIVED ");
   sb.append('\n');

   sb.append("Category:       ");sb.append(category);sb.append("\n\n");
   sb.append(UnsignedByte.toString(data));

   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Get DTD String to embed in the XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return DTD code String
 */
public StringBuffer getDTD(int indent, boolean needHeader) {
   StringBuffer xmlstr = new StringBuffer();
   
   //Set up the DTD code embedded in the XML output
   if (needHeader) {
      xmlstr.append("<!DOCTYPE jSyncManagerDLPRecord [\n");
   }
   
   xmlstr.append(getIndent(indent)).append("<!ELEMENT jSyncManagerDLPRecord");
   xmlstr.append(" (recordID, index, recordSize, attributes, category)>\n");
   
   xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT recordID (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT index (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT recordSize (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT attributes (#PCDATA)>\n");
   xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT category (#PCDATA)>\n");
   
   if (needHeader) {
      xmlstr.append("]>\n");
   }
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML Closing statement
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXMLHeader() {
    return new StringBuffer();
} // end-method
    
// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXMLTrailer() {
    return new StringBuffer();
} // end-method
    
// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXML() {
   StringBuffer xmlstr = new StringBuffer();
   
   xmlstr.append(getDTD(0, true));
   xmlstr.append(getXML(0));
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXML(int indent) {
   StringBuffer xmlstr = new StringBuffer();
   
   xmlstr.append(getIndent(indent)).append("<jSyncManagerDLPRecord>\n");
   xmlstr.append(getIndent(indent + 1)).append("<recordID>" + getRecordID()).append("</recordID>\n");
   xmlstr.append(getIndent(indent + 1)).append("<index>" + ((int)getIndex())).append("</index>\n");
   xmlstr.append(getIndent(indent + 1)).append("<recordSize>" + ((int)getRecordSize())).append("</recordSize>\n");
   xmlstr.append(getIndent(indent + 1)).append("<attributes>" + getAttributes()).append("</attributes>\n");
   xmlstr.append(getIndent(indent + 1)).append("<category>" + getCategory()).append("</category>\n");
   xmlstr.append(getIndent(indent)).append("</jSyncManagerDLPRecord>\n");
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXML(boolean headerNeeded) {
	return getXML(1);
} //end-method

// --------------------------------------------------------------------------

protected static StringBuffer getIndent(int newlevel) {
   StringBuffer tmpstr = new StringBuffer();

   for (int ind = 0; ind < newlevel; ind++) {
      tmpstr.append("\t");
   }

   return tmpstr;
} // end-method

// --------------------------------------------------------------------------

/** Escapes any html characters in the input string.
  * @param in
  * @return StringBuffer
  */
public StringBuffer escape(String in) {
    StringBuffer out = new StringBuffer(in);
    return escape(out);
} // end-method

// --------------------------------------------------------------------------

/** Escapes any html characters in the input string.
  * @param in
  * @return StringBuffer
  */
public StringBuffer escape(StringBuffer in) {
    StringBuffer out = new StringBuffer();

    for (int i = 0; i < in.length(); i++) {
        char c = in.charAt(i);

        switch (c) {
            case '(':
                out.append("&#x0028;");
                break;
            case ')':
                out.append("&#x0029;");
                break;
            case '<':
                out.append("&lt;");
                break;
            case '>':
                out.append("&gt;");
                break;
            case '&':
                out.append("&amp;");
                break;
            case '"':
                out.append("&quot;");
                break;
            default:
                out.append(c);
                break;
        }
    }

    return out;
} // end-method

// --------------------------------------------------------------------------

public StringBuffer getDTD() {
    return new StringBuffer();
} // end-method

// ==========================================================================

} // end-class

