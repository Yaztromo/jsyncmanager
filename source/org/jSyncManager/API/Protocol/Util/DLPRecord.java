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
// $Id: DLPRecord.java,v 1.18 2003/03/21 17:19:00 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** DLPRecord class.
  * This class holds a single record of data.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/03/21 17:19:00 $.
  * @version $Revision: 1.18 $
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
protected void generateData() {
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

public final byte[] getData() {
   generateData();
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
protected void parseFields() {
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
    data = new byte[inputData.length];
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

// ==========================================================================

} // end-class

