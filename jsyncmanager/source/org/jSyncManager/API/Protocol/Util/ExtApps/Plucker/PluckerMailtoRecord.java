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
// $Id: PluckerMailtoRecord.java,v 1.3 2004/11/28 04:49:13 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.*;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/28 04:49:13 $.
  * @version $Revision: 1.3 $
  */

public class PluckerMailtoRecord extends PluckerAbstractDataRecord {

   /** A field to hold to "To" header value.             */
   private String to;
   
   /** A field to hold the "CC" header value.            */
   private String cc;
   
   /** A field to hold the "Subject" header value.       */
   private String subject;
   
   /** A field to hold the body of the message.          */
   private String body;

// ==========================================================================

/** PluckerMailtoRecord default constructor.
 */
public PluckerMailtoRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PluckerMailtoRecord object with the specified Index Record.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerMailtoRecord(PluckerIndexRecord indexRec) {
   super(indexRec);
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Metadata Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlock object as read from a Plucker database.
  * @param indexRec the Index Record associated with this record.
  */
public PluckerMailtoRecord(DLPRecord record, PluckerIndexRecord indexRec) throws ParseException {
   super(record, indexRec);
} // end-constructor

// ==========================================================================

/** Causes the sub-class to generate its data.
  * This class contains no data, and thus simply returns null.
  * @return the data block for the subclass's data.
  */
protected byte[] generateDataBlock() {
   // Calculate the size of the return array
   int size = 8;
   
   if(to!=null) {
      size+=to.length()+1;
      if (size % 2 == 1) size++;    // to ensure even offsets
   } // end-if

   if(cc!=null) {
      size+=cc.length()+1;
      if (size % 2 == 1) size++;    // to ensure even offsets
   } // end-if

   if(subject!=null) {
      size+=subject.length()+1;
      if (size % 2 == 1) size++;    // to ensure even offsets
   } // end-if
   
   if(body!=null) {
      size+=body.length()+1;
      if (size % 2 == 1) size++;    // to ensure even offsets
   } // end-if

   byte[] ret = new byte[size];

   char nextOffset = 8;
   int nextPtr = 0;
   
   if (to!=null && to.length()!=0) {
      nextPtr = UnsignedByte.copyCharToByteArray(nextOffset, ret, nextPtr);
      byte[] tmp = to.getBytes();
      System.arraycopy(tmp, 0, ret, nextOffset, tmp.length);
      nextOffset+=tmp.length;
      
      // Add in the terminating null
      ret[nextOffset++] = 0;
      
      // If currently on an odd offset, append another null.
      if (nextOffset % 2 == 1) ret[nextOffset++] = 0;
   } else {
      data[nextPtr++] = 0;
      data[nextPtr++] = 0;
   } // end-if

   if (cc!=null && cc.length()!=0) {
      nextPtr = UnsignedByte.copyCharToByteArray(nextOffset, ret, nextPtr);
      byte[] tmp = cc.getBytes();
      System.arraycopy(tmp, 0, ret, nextOffset, tmp.length);
      nextOffset+=tmp.length;
      
      // Add in the terminating null
      ret[nextOffset++] = 0;
      
      // If currently on an odd offset, append another null.
      if (nextOffset % 2 == 1) ret[nextOffset++] = 0;
   } else {
      data[nextPtr++] = 0;
      data[nextPtr++] = 0;
   } // end-if

   if (subject!=null && subject.length()!=0) {
      nextPtr = UnsignedByte.copyCharToByteArray(nextOffset, ret, nextPtr);
      byte[] tmp = subject.getBytes();
      System.arraycopy(tmp, 0, ret, nextOffset, tmp.length);
      nextOffset+=tmp.length;
      
      // Add in the terminating null
      ret[nextOffset++] = 0;
      
      // If currently on an odd offset, append another null.
      if (nextOffset % 2 == 1) ret[nextOffset++] = 0;
   } else {
      data[nextPtr++] = 0;
      data[nextPtr++] = 0;
   } // end-if

   if (body!=null && body.length()!=0) {
      nextPtr = UnsignedByte.copyCharToByteArray(nextOffset, ret, nextPtr);
      byte[] tmp = body.getBytes();
      System.arraycopy(tmp, 0, ret, nextOffset, tmp.length);
      nextOffset+=tmp.length;
      
      // Add in the terminating null
      ret[nextOffset++] = 0;
      
      // If currently on an odd offset, append another null.
      if (nextOffset % 2 == 1) ret[nextOffset++] = 0;
   } else {
      data[nextPtr++] = 0;
      data[nextPtr++] = 0;
   } // end-if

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

   // Start parsing this object.
   int nextPtr = PluckerAbstractDataRecord.PACKET_HEADER_SIZE;
   
   for(int i=0;i<4;i++) {
      // Grab the offset
      int nextOffset = UnsignedByte.unsignedBytes2Char(data[nextPtr++], data[nextPtr++]);
      if (nextOffset == 0) continue;
      nextOffset+=PluckerAbstractDataRecord.PACKET_HEADER_SIZE;
      int len = StringManipulator.getCharArrayLength(data, nextOffset)-1;
      byte[] temp = new byte[len];
      System.arraycopy(data, nextOffset, temp, 0, len);
      
      switch(i) {
         case 0:  to = new String(temp);break;
         case 1:  cc = new String(temp);break;
         case 2:  subject  = new String(temp);break;
         case 3:  body = new String(temp);break;
      } // end-switch
   } // end-for
   
   // Done!
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();

   sb.append("TO:       ").append(to).append('\n');
   sb.append("CC:       ").append(cc).append('\n');
   sb.append("SUBJECT:  ").append(subject).append('\n');
   sb.append("BODY:\n").append(body).append('\n');
   
   return sb.toString();
} // end-method

// --------------------------------------------------------------------------

/** Sets to "To" header value.
  * @param val whom the message should be addressed to.
  */
public void setTo(String val) {
   to = val;
} // end-method

// --------------------------------------------------------------------------

/** Gets the value of the "To" header.
  * @return the value of the "To" header.
  */
public String getTo() {
   return to;
} // end-method

// --------------------------------------------------------------------------


/** Sets the "CC" header value.
  * @param val whom the message should be CC'd to.
  */
public void setCC(String val) {
   cc = val;
} // end-method

// --------------------------------------------------------------------------

/** Gets the value of the "CC" header.
  * @return the value of the "CC" header.
  */
public String getCC() {
   return cc;
} // end-method

// --------------------------------------------------------------------------


/** Sets the "Subject" header value.
  * @param val the subject of the message.
  */
public void setSubject(String val) {
   subject = val;
} // end-method

// --------------------------------------------------------------------------

/** Gets the value of the "Subject" header.
  * @return the value of the "Subject" header.
  */
public String getSubject() {
   return subject;
} // end-method

// --------------------------------------------------------------------------

/** Sets the body of the message.
  * @param val the body of the message.
  */
public void setBody(String val) {
   body = val;
} // end-method

// --------------------------------------------------------------------------

/** Gets the body of the message.
  * @return the body of the message.
  */
public String getBody() {
   return body;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the record type identifier for this record.
  * @param compressed set to <B>true</B> if this record is compressed, <B>false</B> otherwise.
  * @return the record ID for this record.
  */
protected byte getRecordType(boolean compressed) {
   return PluckerAbstractDataRecord.DATATYPE_MAILTO;
} // end-if

// ==========================================================================

} // end-class
