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
// $Id: PluckerAbstractDataRecord.java,v 1.1 2004/10/29 23:55:34 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/29 23:55:34 $.
  * @version $Revision: 1.1 $
  */

public abstract class PluckerAbstractDataRecord extends DLPRecord {
 
   public static final byte DATATYPE_PHTML               = 0;
   public static final byte DATATYPE_PHTML_COMPRESSED 	= 1;
   public static final byte DATATYPE_TBMP                = 2;
   public static final byte DATATYPE_TBMP_COMPRESSED     = 3;
   public static final byte DATATYPE_MAILTO              = 4;
   public static final byte DATATYPE_LINK_INDEX          = 5;
   public static final byte DATATYPE_LINKS               = 6;
   public static final byte DATATYPE_LINKS_COMPRESSED    = 7;
   public static final byte DATATYPE_BOOKMARKS           = 8;
   public static final byte DATATYPE_CATEGORY            = 9;
   public static final byte DATATYPE_METADATA            = 10;
   public static final byte DATATYPE_STYLE_SHEET         = 11;
   public static final byte DATATYPE_FONT_PAGE           = 12;
   public static final byte DATATYPE_TABLE               = 13;
   public static final byte DATATYPE_TABLE_COMPRESSED 	= 14;

   public static final byte RECORD_CONTINUED_FLAG = 1;
   
   public static final int PACKET_HEADER_SIZE = 8;

   /** A field to store the unique ID for this record.            */
   private char uniqueID;
   
   /** A field to store the number of paragraphs in this record.  */
   private char numParagraphs;
   
   /** A field to store the decompressed size of the data.        */
   //private char decompressedDataSize;
   
   /** A field to store the type of record represented.           */
   private byte recordType;
   
   /** A field to store the flags for this record.                */
   private byte flags;

// ==========================================================================

/** PluckerAbstractDataRecord default constructor.
 */
public PluckerAbstractDataRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Memo Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlork object as read from the handheld Memo database.
  */
public PluckerAbstractDataRecord(DLPRecord record) throws ParseException {
   this.recordID=record.getRecordID();
   this.index=record.getIndex();
   this.recordSize=record.getRecordSize();
   this.attributes=record.getAttributes();
   this.category=record.getCategory();
   this.data=record.getData();
   parseFields();
} // end-constructor

// ==========================================================================

/** Generate the raw data block from the existing fields.
  * As sub-classes will call this method as a part of their packet-generation,
  * and this method will be generating the target byte array, sub-classes need
  * to pass this method <I>their</I> expected size.  This method will add
  * the size needed for the header data, and will create the necessary data array.
  * It will return the first available byte in this array to the caller.
  * @param size the size, in bytes, to reserve for packet data.
  * @param uncompressedSize the size of the data when it's uncompressed.
  * @return the index of the first data byte in the data array.
  */
protected final int generateData(int size, char uncompressedSize) {
   data = new byte[size+PACKET_HEADER_SIZE];
   int i=0;
   
   i = UnsignedByte.copyCharToByteArray(uniqueID, data, i);
   i = UnsignedByte.copyCharToByteArray(numParagraphs, data, i);
   i = UnsignedByte.copyCharToByteArray(uncompressedSize, data, i);
   data[i++] = recordType;
   data[i++] = flags;
   
   return PACKET_HEADER_SIZE;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @return the reported decompressed size of the data.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected int parseHeaderFields() throws ParseException {
   int i = 0;
   uniqueID = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   numParagraphs = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   int recordSize = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   recordType = data[i++];
   flags = data[i++];
   
   return recordSize;
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   String[] typeNames = {  "DATATYPE_PHTML", "DATATYPE_PHTML_COMPRESSED", "DATATYPE_TBMP",
                           "DATATYPE_TBMP_COMPRESSED", "DATATYPE_MAILTO", "DATATYPE_LINK_INDEX",
                           "DATATYPE_LINKS", "DATATYPE_LINKS_COMPRESSED", "DATATYPE_BOOKMARKS",
                           "DATATYPE_CATEGORY", "DATATYPE_METADATA", "DATATYPE_STYLE_SHEET",
                           "DATATYPE_FONT_PAGE", "DATATYPE_TABLE", "DATATYPE_TABLE_COMPRESSED" };
   
   sb.append("Unique ID:            ").append((int)uniqueID).append('\n');
   sb.append("Number of Paragraphs: ").append((int)numParagraphs).append('\n');
   sb.append("Type:                 ").append(typeNames[(int)recordType]).append('\n');
   
   sb.append("Flags:                ");
   
   if ((flags & RECORD_CONTINUED_FLAG) == RECORD_CONTINUED_FLAG) sb.append("RECORD_CONTINUED_FLAG ");
   
   sb.append('\n');
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the unique ID for this record.
  * @return the unique ID for this record.
  */
public char getUniqueID() {
   return uniqueID;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the number of paragraphs for this record.
  * @return the number of paragraphs for this record.
  */
public char getNumParagraphs() {
   return numParagraphs;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the type of data in this record.
  * @return the type of data in this record.
  */
protected byte getRecordType() {
   return recordType;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see whether or not the specified flag is set.
  * @param flag the flag to be tested.
  * @return <B>true</B> if the flag is set, <b>false</B> otherwise.
  */
public boolean testFlag(byte flag) {
   return (flags & flag) == flag;
} // end-method 

// --------------------------------------------------------------------------

/** Sets the specified flag.
  * @param flag the flag to be set.
  */
public void setFlag(byte flag) {
   flags|=flag;
} // end-method

// --------------------------------------------------------------------------

/** Clear (unset) the specified flag.
  * @param flag the flag to unset.
  */
public void clearFlag(byte flag) {
   if ((flags & flag) == flag) flags^=flag;
} // end-method

// ==========================================================================

} // end-class
