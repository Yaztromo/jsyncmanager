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
// $Id: PluckerURLDataRecord.java,v 3.2 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.StringManipulator;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.2 $
  */

public class PluckerURLDataRecord extends PluckerAbstractDataRecord {

   /** An array to contain all of the URL records.    */
   protected String[] urls=new String[200];

   /** A field used to denote the number of entries in the array. */
   protected int numEntries = 0;
   
// ==========================================================================

/** PluckerURLDataRecord default constructor.
 */
public PluckerURLDataRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerURLDataRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerURLDataRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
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
   return null;
} // end-method

// --------------------------------------------------------------------------

/** Causes the sub-class to generate its header.
  * @return the header block for the subclass.
  */
protected byte[] generateHeaderBlock() {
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
         byte[] strData = urls[i++].getBytes();
         System.arraycopy(strData, 0, ret, i, strData.length);
         i+=strData.length;
         ret[i++]=(byte)0;
      } // end-if
   } // end-for

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   // Parse the header first
   int decompressedDataSize = parseHeaderFields();

   // Start parsing this object.
   urls = new String[200];
   int i=0, j=0;
   
   while(i<data.length) {
      if (data[i]==(byte)0) urls[j++]=null;
      else {
         int len = StringManipulator.getCharArrayLength(data, i);
         byte[] temp = new byte[len];
         System.arraycopy(data, i, temp, 0, len);
         i+=len;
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

// ==========================================================================

} // end-class
