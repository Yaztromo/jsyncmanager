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
// $Id: PublicationDateSubrecord.java,v 1.5 2005/01/10 20:29:12 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Metadata;

import org.jSyncManager.API.Protocol.Util.DLP_Date;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.Calendar;

// ==========================================================================

/** A class to hold the Plucker metadata sub-record for the publication date.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/01/10 20:29:12 $.
  * @version $Revision: 1.5 $
  */  
public class PublicationDateSubrecord extends AbstractMetadataSubrecord {

   /** A field to store the date information.                     */
   private DLP_Date date;

// ==========================================================================

/** The default constructor.
  */
public PublicationDateSubrecord() {
   typeCode = AbstractMetadataSubrecord.PUBLICATION_DATE_SUBTYPE;
} // end-method

// ==========================================================================

/** A method for parsing the sub-records data.
  * @param data the byte array to parse from.
  * @param index the index of the start of this sub-record data.
  * @return the index of the next byte in the data array.
  */
protected int parseSubrecordData(byte[] data, int index) {
   int i=index;
   long s = UnsignedByte.unsignedBytes2Long4(data[i++], data[i++], data[i++], data[i++]);
   
   try {
      java.util.Calendar c = DLP_Date.seconds2Calendar(s);
      date = new DLP_Date(c);
   } catch (Exception e) {
      // Set the date to the current date and time.
      date = new DLP_Date();
   } // end-catch
   return i;
} // end-method

// --------------------------------------------------------------------------

/** Gets the length of the data in this sub record.
  * @return the length of the data in this sub record, expressed in words.
  */
public char getDataLength() {
   return (char)2;
} // end-method

// --------------------------------------------------------------------------

/** Converts this sub-record to an array of bytes.
  * @return this sub-record as a byte array.
  */
public byte[] generateSubrecordBlock() {
   int size = 8;
   byte[] ret = new byte[size];
   int i=0;

   i = generateHeaderBlock(ret, i);
   
   // Add in the data block
   i = UnsignedByte.copyLongToByteArray4(date.convertToSeconds(), ret, i);
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the DLP_Date object contained in this object.
  * @return the DLP_Date object contained in this object.
  */
public DLP_Date getDate() {
   return date;
} // end-method

// --------------------------------------------------------------------------

/** Sets the date for this object.
  * @param d the DLP_Date object to set this date to.
  */
public void setDate(DLP_Date d) {
   date = d;
} // end-method

// --------------------------------------------------------------------------

/** Sets the date for this object.
  * @param cal the Calendar object containing the date information.
  */
public void setDate(Calendar cal) {
   try {
      date = new DLP_Date(cal);
   } catch (Exception e) {
      // Set the date to the current date.
      date = new DLP_Date();
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Retrieves this date as a Calendar object.
  * @return this date as a Calendar object.
  */
public Calendar getDateAsCalendar() {
   return date.convertToCalendar();
} // end-method

// --------------------------------------------------------------------------

/** Sets the date to the current date and time.
  */
public void setDate() {
   // Set the date to the current date.
   date = new DLP_Date();
} // end-method

// --------------------------------------------------------------------------

/** Expresses this object as a human-readable String.
  * @return this object as a human-readable String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append(super.toString());

   sb.append("Publication Date:     ").append(date.toString()).append('\n');

   return sb.toString();
} // end-method
   
// ==========================================================================

} // end-class
