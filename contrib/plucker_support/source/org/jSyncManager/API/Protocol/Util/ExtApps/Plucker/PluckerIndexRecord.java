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
// $Id: PluckerIndexRecord.java,v 1.7 2005/01/10 20:29:27 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;

import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/10 20:29:27 $.
  * @version $Revision: 1.7 $
  */

public class PluckerIndexRecord extends DLPRecord {

   /** A constant to denote Zlib compression type.          */
   public static final char ZLIB_COMPRESSION = 0x0002;
   
   /** A constant to denote DOC compression.
     * Please note that the jSyncManager does not support DOC compression at this time.
     */
   public static final char DOC_COMPRESSION = 0x0001;
   
   /** A constant to denote no compression.                 */
   public static final char NO_COMPRESSION = 0x0000;


   /** A constant to denote the unique ID for this record.  */
   public static final char UNIQUE_RECORD_ID = 0x001;
   
   /** A constant to denote the "home.html" reserved record type.          */
   public static final char HOME_RESERVED_TYPE = 0;
   
   /** A constant to denote the external bookmarks reserved record type.   */
   public static final char EXTERNAL_BOOKMARKS_RESERVED_TYPE = 1;
   
   /** A constant to denote the URL handling reserved record type.         */
   public static final char URL_HANDLING_RESERVED_TYPE = 2;
   
   /** A constant to denote the default category reserved record type.     */
   public static final char DEFAULT_CATEGORY_RESERVED_TYPE = 3;

   /** A constant to denote the metadata reserved record type.             */
   public static final char METADATA_RESERVED_TYPE = 4;

   /** A field use to store the compression type.           */
   private char compressionType;
   
   /** A field to store the reserved record types and IDs.  */
   private char[] reservedRecordIDs = new char[5];
   
// ==========================================================================

/** PluckerIndexRecord default constructor.
 */
public PluckerIndexRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Memo Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlork object as read from the handheld Memo database.
  */
public PluckerIndexRecord(DLPRecord record) throws ParseException {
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
 */
protected synchronized void generateData() {
   int size = 6;
   for(int j=0;j<reservedRecordIDs.length;j++) if (reservedRecordIDs[j]!=0) size+=4;
   
   data = new byte[size];
   int i=0;
   
   i = UnsignedByte.copyCharToByteArray(UNIQUE_RECORD_ID, data, i);
   i = UnsignedByte.copyCharToByteArray(compressionType, data, i);
   
   // Count up the reserved records
   int reservedRecordCount = 0;
   for(int j=0;j<reservedRecordIDs.length;j++) if (reservedRecordIDs[j]!=0) reservedRecordCount++;
   i = UnsignedByte.copyCharToByteArray((char)reservedRecordCount, data, i);
   
   // Copy in the reserved records
   for(int j=0;j<reservedRecordIDs.length;j++) {
      if (reservedRecordIDs[j]!=0) {
         // Add the type identifier
         i = UnsignedByte.copyCharToByteArray((char)j, data, i);
         // Add in the ID
         i = UnsignedByte.copyCharToByteArray(reservedRecordIDs[j], data, i);
      } // end-if
   } // end-for
   
   // Done!
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   int i = 0;
   if (UnsignedByte.unsignedBytes2Char(data[i++], data[i++])!=UNIQUE_RECORD_ID) {
      throw new ParseException("Invalid unique record ID.", 0);
   } // end-if
   
   compressionType = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   int numReservedRecords = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   
   reservedRecordIDs = new char[5];
   for(int j=0;j<reservedRecordIDs.length;j++) reservedRecordIDs[j]=0;
   
   // Read the type bytes, then the record ID bytes, and store them in the array.
   for (int j=0;j<numReservedRecords;j++) {
      reservedRecordIDs[(int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++])] = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   } // end-for
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();

   String[] typeNames = {  "HOME_RESERVED_TYPE", "EXTERNAL_BOOKMARKS_RESERVED_TYPE", "URL_HANDLING_RESERVED_TYPE", 
                           "DEFAULT_CATEGORY_RESERVED_TYPE", "METADATA_RESERVED_TYPE"};

   sb.append("Compression type:    ");
   
   switch (compressionType) {
      case NO_COMPRESSION:    sb.append("NO_COMPRESSION\n");break;
      case DOC_COMPRESSION:   sb.append("DOC_COMPRESSION\n");break;
      case ZLIB_COMPRESSION:  sb.append("ZLIB_COMPRESSION\n");break;
      default:                sb.append("Unknown type: ").append((int)compressionType).append('\n');
   } // end-switch
   
   sb.append("Reserved records:\n");
   for(int i=0;i<reservedRecordIDs.length;i++) {
      sb.append("  ").append(typeNames[i]).append(" = ");
      if (reservedRecordIDs[i]==0) sb.append("Not specified.\n");
      else sb.append((int)reservedRecordIDs[i]).append('\n');
   } // end-for
   
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Sets the compression type for the records in this records database.
  * @param type the compression type used.
  */
public void setCompressionType(char type) {
   compressionType = type;
} // end-method

// --------------------------------------------------------------------------

/** Gets the compression type used inside this records database.
  * @return the compression type used inside this records database.
  */
public char getCompressionType() {
   return compressionType;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the reserved record ID by its type identifier.
  * This method will return 0 if the specified type isn't present in this records database.
  * @param type the record ID type.
  * @see PluckerIndexRecord#HOME_RESERVED_TYPE
  * @see PluckerIndexRecord#EXTERNAL_BOOKMARKS_RESERVED_TYPE
  * @see PluckerIndexRecord#URL_HANDLING_RESERVED_TYPE
  * @see PluckerIndexRecord#DEFAULT_CATEGORY_RESERVED_TYPE
  * @see PluckerIndexRecord#METADATA_RESERVED_TYPE
  * @return the reserved record ID by its type identifier, or 0 if no such record is specified.
  */
public char getReservedRecordID(char type) {
   return reservedRecordIDs[type];
} // end-method

// --------------------------------------------------------------------------

/** Sets the reserved record ID for the specified type identifier.
  * @param type the record ID type.
  * @see PluckerIndexRecord#HOME_RESERVED_TYPE
  * @see PluckerIndexRecord#EXTERNAL_BOOKMARKS_RESERVED_TYPE
  * @see PluckerIndexRecord#URL_HANDLING_RESERVED_TYPE
  * @see PluckerIndexRecord#DEFAULT_CATEGORY_RESERVED_TYPE
  * @see PluckerIndexRecord#METADATA_RESERVED_TYPE
  * @param id the record ID to associate with the specified type.
  */
public void setReservedRecordID(char type, char id) {
   reservedRecordIDs[type] = id;
} // end-method

// ==========================================================================

} // end-class
