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
// $Id: PluckerExternalBookmarkRecord.java,v 1.3 2005/01/10 20:29:27 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.*;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/10 20:29:27 $.
  * @version $Revision: 1.3 $
  */

public class PluckerExternalBookmarkRecord extends PluckerAbstractDataRecord {


   /** An internal class representing a single external bookmark record.
     */
   protected class ExternalBookmark {
      /** A string to hold the external bookmark URL.    */
      String bookmarkURL = null;
      
      /** A field to store this URLs unique record ID.   */
      char uniqueID = 0;
      
      /** A field to store this URL's paragraph offset.  */
      char paragraphOffset = 0;

      /** Default constructor.                           */
      ExternalBookmark(String url, char id, char offset) {
         bookmarkURL = url;
         uniqueID = id;
         paragraphOffset = offset;
      } // end-constructor
      
      public String toString() {
         StringBuffer sb = new StringBuffer();
         sb.append("Bookmark URL:      ").append(bookmarkURL).append('\n');
         sb.append("Unique Record ID:  ").append((int)uniqueID).append('\n');
         sb.append("Paragraph Offset:  ").append((int)paragraphOffset).append('\n');
         return sb.toString();
      } // end-method
   } // end-inner-class

   /** A field to store the external bookmark elements in this record.  */
   protected Vector bookmarks = new Vector();

// ==========================================================================

/** PluckerExternalBookmarkRecord default constructor.
 */
public PluckerExternalBookmarkRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerExternalBookmarkRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerExternalBookmarkRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Metadata Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerExternalBookmarkRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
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
   int size = 4;
   
   for(Enumeration e = bookmarks.elements();e.hasMoreElements();) {
      ExternalBookmark eb = (ExternalBookmark)e.nextElement();
      size+=5+eb.bookmarkURL.length();
   } // end-for
   
   byte[] ret = new byte[size];

   int j=bookmarks.size()*4;  // Figure out how big the data table is
   int i=0, k=size-j;
   
   i = UnsignedByte.copyCharToByteArray((char)bookmarks.size(), ret, i);
   i = UnsignedByte.copyCharToByteArray((char)(k+PluckerAbstractDataRecord.PACKET_HEADER_SIZE), ret, i);

   for(Enumeration e = bookmarks.elements();e.hasMoreElements();) {
      ExternalBookmark eb = (ExternalBookmark)e.nextElement();
   
      // Add the URL to the return block
      byte[] url = eb.bookmarkURL.getBytes();
      System.arraycopy(url, 0, ret, i, url.length);
      i+=url.length;
      ret[i++] = (byte)0;
      
      // Add the matching data to the data table.
      k = UnsignedByte.copyCharToByteArray(eb.uniqueID, ret, k);
      k = UnsignedByte.copyCharToByteArray(eb.paragraphOffset, ret, k);
   } // end-for

   // Done!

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
   int i=PluckerAbstractDataRecord.PACKET_HEADER_SIZE;
   
   // Parse out the number of bookmarks
   char numBookmarks = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   
   // Parse out the data record offset
   char offset = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   
   int j=offset;
   
   for(int k=0;k<numBookmarks;k++) {
      // Parse out the URL
      int strLen = StringManipulator.getCharArrayLength(data, i);
      byte[] tmp = new byte[strLen];
      System.arraycopy(data, i, tmp, 0, tmp.length);
      i+=tmp.length+1;
      String url = new String(tmp);
      
      // Parse out the unique ID
      char uid = UnsignedByte.unsignedBytes2Char(data[j++], data[j++]);
      
      // Parse out the paragraph offset
      char pOffset = UnsignedByte.unsignedBytes2Char(data[j++], data[j++]);
      
      // Create the new ExternalBookmark and add it to the vector
      bookmarks.add(new ExternalBookmark(url, uid, pOffset));
   } // end-for
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();

   for(int i=0;i<bookmarks.size();i++) {
      sb.append("Index #").append(i).append('\n');
      sb.append(bookmarks.elementAt(i).toString());
   } // end-for
   
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the record type identifier for this record.
  * @param compressed set to <B>true</B> if this record is compressed, <B>false</B> otherwise.
  * @return the record ID for this record.
  */
protected byte getRecordType(boolean compressed) {
   return PluckerAbstractDataRecord.DATATYPE_BOOKMARKS;
} // end-if

// --------------------------------------------------------------------------

/** Retrieves the URL for the bookmark at the specified index.
  * @param index the index of the bookmark element to retrieve.
  * @return the bookmark URL for the specified bookmark.
  */
public String getBookmarkURL(int index) {
   return ((ExternalBookmark)bookmarks.elementAt(index)).bookmarkURL;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the unique record ID for the bookmark at the specified index.
  * @param index the index of the bookmark element to retrieve.
  * @return the bookmark unique record ID for the specified bookmark.
  */
public char getBookmarkUniqueID(int index) {
   return ((ExternalBookmark)bookmarks.elementAt(index)).uniqueID;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the paragraph offset for the bookmark at the specified index.
  * @param index the index of the bookmark element to retrieve.
  * @return the bookmark paragraph offset for the specified bookmark.
  */
public char getBookmarkOffset(int index) {
   return ((ExternalBookmark)bookmarks.elementAt(index)).paragraphOffset;
} // end-method

// --------------------------------------------------------------------------

/** Sets the URL for the bookmark at the specified index.
  * @param index the index of the bookmark element to set.
  * @param url the bookmark URL for the specified bookmark.
  */
public void setBookmarkURL(int index, String url) {
   ExternalBookmark eb = (ExternalBookmark)bookmarks.elementAt(index);
   eb.bookmarkURL = url;
} // end-method

// --------------------------------------------------------------------------

/** Sets the unique ID for the bookmark at the specified index.
  * @param index the index of the bookmark element to set.
  * @param uid the bookmark unique ID for the specified bookmark.
  */
public void setBookmarkUniqueID(int index, char uid) {
   ExternalBookmark eb = (ExternalBookmark)bookmarks.elementAt(index);
   eb.uniqueID = uid;
} // end-method

// --------------------------------------------------------------------------

/** Sets the paragraph offset for the bookmark at the specified index.
  * @param index the index of the bookmark element to set.
  * @param offset the bookmark paragraph offset for the specified bookmark.
  */
public void setBookmarkOffset(int index, char offset) {
   ExternalBookmark eb = (ExternalBookmark)bookmarks.elementAt(index);
   eb.paragraphOffset = offset;
} // end-method

// --------------------------------------------------------------------------

/** Creates a new bookmark element at the end of the vector.
  * @param url the URL for this bookmark.
  * @param uid the unique ID for the bookmark.
  * @param offset the paragraph offset for the bookmark.
  * @return the offset that this new element is at.
  */
public int addBookmark(String url, char uid, char offset) {
   bookmarks.addElement(new ExternalBookmark(url, uid, offset));
   return bookmarks.size()-1;
} // end-method

// --------------------------------------------------------------------------

/** Removes the bookmark at the specified index.
  * @param index the index of the bookmark to be removed.
  */
public void removeBookmark(int index) {
   bookmarks.removeElementAt(index);
} // end-method

// ==========================================================================

} // end-class
