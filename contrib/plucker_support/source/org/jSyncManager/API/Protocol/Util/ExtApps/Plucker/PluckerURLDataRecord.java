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
// $Id: PluckerURLDataRecord.java,v 1.6 2005/01/02 10:08:37 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.StringManipulator;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/02 10:08:37 $.
  * @version $Revision: 1.6 $
  */

public class PluckerURLDataRecord extends PluckerAbstractDataRecord {

   /** An array to contain all of the URL records.    */
   protected String[] urls;

   /** A field used to denote the number of entries in the array. */
   protected int numEntries;
   
// ==========================================================================

/** PluckerURLDataRecord default constructor.
 */
public PluckerURLDataRecord() {
   super();
   urls=new String[200];
   numEntries = 0;
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerURLDataRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerURLDataRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
   urls=new String[200];
   numEntries = 0;
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Metadata Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerURLDataRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
   super(record, indexRec);
} // end-constructor

// ==========================================================================

/** Causes the sub-class to generate its data.
  * @return the data block for the subclass's data.
  */
protected byte[] generateDataBlock() {
   // Calculate the size of the return array
   int size=0;
   
   for(int j=0;j<numEntries;j++) {
      if (urls[j]==null) size++;
      else size+=urls[j].length()+1;
   } // end-for
   
   byte[] ret = new byte[size];
   int i=0;

   for(int j=0;j<numEntries;j++) {
      if (urls[j]==null) ret[i++]=(byte)0;
      else {
         byte[] strData = urls[j].getBytes();
         System.arraycopy(strData, 0, ret, i, strData.length);
         i+=strData.length;
         ret[i++]=(byte)0;
      } // end-if
   } // end-for

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Causes the sub-class to generate its header.
  * @return the header block for the subclass.
  */
protected byte[] generateHeaderBlock() {
   return null;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   // Parse the header first
   int decompressedDataSize = parseHeaderFields();

   byte[] workingData = data;
   // If the data is compressed, decompress it.
   if (getRecordType()==PluckerAbstractDataRecord.DATATYPE_LINKS_COMPRESSED) {
      // The record data is compressed.  Decompress it first.
      byte[] temp = new byte[data.length - PluckerAbstractDataRecord.PACKET_HEADER_SIZE];
      System.arraycopy(data, PluckerAbstractDataRecord.PACKET_HEADER_SIZE, temp, 0, temp.length);
      
      try {
         if (getIndexRecord().getCompressionType() == PluckerIndexRecord.ZLIB_COMPRESSION) {
            workingData = PluckerAbstractDataRecord.zlibDecompress(temp, decompressedDataSize);
         } else if (getIndexRecord().getCompressionType() == PluckerIndexRecord.DOC_COMPRESSION) {
            workingData = PluckerAbstractDataRecord.docDecompress(temp);
         } // end-if
      } catch (java.util.zip.DataFormatException e) {
         throw new ParseException(e.toString());
      } // end-catch
   } // end-if

   // Start parsing this object.
   urls = new String[200];
   int i=0, j=0;
   
   while(i<workingData.length) {
      if (workingData[i]==(byte)0) { 
         urls[j++]=null;
      } else {
         int len = StringManipulator.getCharArrayLength(workingData, i)-1;
         byte[] temp = new byte[len];
         System.arraycopy(workingData, i, temp, 0, len);
         i+=len;
         String t = new String(temp);
         urls[j++]=new String(temp);
      } // end-if
      i++;
   } // end-while

   numEntries = j;
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();

   for(int i=0;i<numEntries;i++) {
      sb.append(i);
      if (urls[i]==null) sb.append(": null\n");
      else sb.append(": ").append(urls[i]).append('\n');
   } // end-for
   
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the number of entries in this object.
  * @return the number of entries in this object.
  */
public int getEntryCount() {
   return numEntries;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the entry at the specified index.
  * @param i the index to retrieve.
  * @return the entry at the specified index.
  */
public String getEntry(int i) {
   if (i<numEntries) return null;
   return urls[i];
} // end-method

// --------------------------------------------------------------------------

/** Replaces the entry at the specified index.
  * @param url the entry to add.
  * @param i the index the replace.
  */
public void replaceEntry(String url, int i) {
   urls[i]=url;
} // end-method

// --------------------------------------------------------------------------

/** Adds an entry to the end of the URL array.
  * @param s the data to add to the array.
  * @return the index the data was added into.
  */
public int addEntry(String s) {
   urls[numEntries++]=s;
   return numEntries-1;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if this record type can be compressed.
  * This implementation always returns <B>true</B>.
  * @return <B>true</B> if this type is permitted to be compressed, <B>false</B> otherwise.
  */

protected boolean supportsCompression() {
   return true;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the record type identifier for this record.
  * @param compressed set to <B>true</B> if this record is compressed, <B>false</B> otherwise.
  * @return the record ID for this record.
  */
protected byte getRecordType(boolean compressed) {
   if (compressed) return PluckerAbstractDataRecord.DATATYPE_LINKS_COMPRESSED;
   else return PluckerAbstractDataRecord.DATATYPE_LINKS;
} // end-if

// ==========================================================================

} // end-class
