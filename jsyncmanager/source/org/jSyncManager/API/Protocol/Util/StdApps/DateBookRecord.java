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
// $Id: DateBookRecord.java,v 3.5 2004/10/29 15:54:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;

import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.*;

// ==========================================================================

/** Datebook database record abstraction/parser class.
  * This class represents a Palm Datebook database record.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/29 15:54:42 $.
  * @version $Revision: 3.5 $
  */

public class DateBookRecord extends DLPRecord implements Enumeration {
	private String note = null;
	private String description = null;
	private DateBookRecordEntry firstEntry = null;
	private DateBookRecordEntry lastEntry = null;

// ==========================================================================

/** DateBookRecord default constructor.
 */
public DateBookRecord() {
	super();
} // end-constructor

// --------------------------------------------------------------------------

/** DateBookRecord constructor from DLPRecord.
 * @param record org.jSyncManager.API.Protocol.Util.DLPRecord
 */

public DateBookRecord(DLPRecord record) throws ParseException {
	this.recordID=record.getRecordID();
	this.index=record.getIndex();
	this.recordSize=record.getRecordSize();
	this.attributes=record.getAttributes();
	this.category=record.getCategory();
	this.data=record.getData();
	parseFields();
} // end-constructor

// ==========================================================================

/** Generate data block from existing fields.
  */
protected synchronized void generateData() {
   // First, check to see if there is anything to parse.
   if (firstEntry==null) return;

   int i=0, j=0;

   // Figure out how many bytes our output array needs to hold this record
   int size=8;                      // Initialize with the size for the basig time/date/flag info
   if (firstEntry.hasAlarmSet()) size+=2;  // Add in bytes for alarm information
   if (firstEntry.isRepeating()) size+=8;  // Add in bytes for repeating record info
   if (firstEntry.hasExceptionList()) {
      size+=2;                            // Add two bytes for the exception counter
      size+=2*firstEntry.getExceptionEntryCount();  // Add another two bytes for each exception
   } /* endif */

   if (description!=null) size+=description.length()+1;  // Add in the description length (plus terminating null)
   if (note!=null) size+=note.length()+1;                // Add in the note length (plus terminating null)

   // Create our new data array.
   data=new byte[size];   

   // Add in the time and date info
   byte[] starttime=DateBookRecordEntry.getDateBytesFromCalendar(firstEntry.getStartTime());
   byte[] endtime=DateBookRecordEntry.getDateBytesFromCalendar(firstEntry.getEndTime());

   if (starttime[0]==endtime[0] && starttime[1]==endtime[1]) {
      // Start and end times are identical -- use no time values
      data[i++]=DateBookRecordEntry.NO_TIME;
      data[i++]=DateBookRecordEntry.NO_TIME;
      data[i++]=DateBookRecordEntry.NO_TIME;
      data[i++]=DateBookRecordEntry.NO_TIME;
   } else {
      data[i++]=starttime[0]; // Start time
      data[i++]=starttime[1]; 
      data[i++]=endtime[0];   // End time
      data[i++]=endtime[1];
   } // end-if 
   
   data[i++]=starttime[2]; // Record Date
   data[i++]=starttime[3];


   // Add in the flags
   data[i++]=firstEntry.getApptFlags();

   // Add in an alignment byte
   data[i++]=(byte)0;

   // Add in the alarm info, if it's present
   if (firstEntry.hasAlarmSet()) {
      data[i++]=firstEntry.getAlarmAdvance();
      data[i++]=firstEntry.getAlarmUnitType();
   } /* endif */

   // Add in the repeating record info, if it's present
   if (firstEntry.isRepeating()) {
      data[i++]=firstEntry.getRepeatType();
      data[i++]=(byte)0;		// Alignment byte
      byte[] repeatEndDate=DateBookRecordEntry.getDateBytesFromCalendar(firstEntry.getRepeatEndDate());
      data[i++]=repeatEndDate[2];
      data[i++]=repeatEndDate[3];
      data[i++]=firstEntry.getRepeatFrequency();      
      data[i++]=firstEntry.getRepeatOn();
      data[i++]=firstEntry.getRepeatStartOfWeek();
      data[i++]=(byte)0;
   } /* endif */

   // Add in the exception info, if it's present
   if (firstEntry.hasExceptionList()) {
      int count=firstEntry.getExceptionEntryCount();
      i = UnsignedByte.copyCharToByteArray((char)count, data, i);

      Calendar nextEntry;
      for (j=0;j<count;j++) {
         nextEntry=firstEntry.getExceptionEntry(j);
         byte[] exc=DateBookRecordEntry.getDateBytesFromCalendar(nextEntry);
         data[i++]=exc[2];
         data[i++]=exc[3];
      } /* endfor */
   } /* endif */

   // Add in the description, if it's present
   if (description!=null && description.length()>0) {
      byte[] desc=description.getBytes();
      for (j=0;j<desc.length;j++) {
         data[i++]=desc[j];
      } /* endfor */
      data[i++]=(byte)0;
   } /* endif */

   // Add in the note, if it's present
   if (note!=null && note.length()>0) {
      byte[] desc=note.getBytes();
      for (j=0;j<desc.length;j++) {
         data[i++]=desc[j];
      } /* endfor */
      data[i++]=(byte)0;
   } /* endif */

   // Done!
} // end-method

// --------------------------------------------------------------------------

/** Return the description of this record.
 * @return the description of this record.
 */
public String getDescription() {
	return description;
} // end-method

// --------------------------------------------------------------------------

/** Return the first entry in the DateBookRecord.
  * A DateBookRecord may have multiple entries per record.
  * @return the first entry in the DateBookRecord.
  */
public DateBookRecordEntry getFirstEntry() {
	return firstEntry;
} // end-method

// --------------------------------------------------------------------------

/** Return the associated note for this record.
  * @return the associated note for this record.
  */
public String getNote() {
	return note;
} // end-method

// --------------------------------------------------------------------------

/** Boolean value denoting whether this record has more elements (DateBookRecordEntry records).
  * @return <b>true</b> if this record has more entries, <b>false</b> otherwise.
  * @see <A HREF="http://java.sun.com/j2se/1.3/docs/api/java/util/Enumeration.html#hasMoreElements()">java.util.Enumeration#hasMoreElements()</A>
  */
public boolean hasMoreElements() {
   if (lastEntry==null) return false;
	else return lastEntry.calculateNextEntry()!=null;
} // end-method

// --------------------------------------------------------------------------

/** Return the next DateBookRecordEntry element in this enumeration.
  * @return the next DateBookRecordEntry element.
  * @see <A HREF="http://java.sun.com/j2se/1.3/docs/api/java/util/Enumeration.html#nextElement()">java.util.Enumeration#nextElement()</A>
  */
public Object nextElement() {
   if (lastEntry!=null) lastEntry=lastEntry.calculateNextEntry();
	return lastEntry;
} // end-method

// --------------------------------------------------------------------------

/** Parses the data byte array into Datebook Record fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   firstEntry=new DateBookRecordEntry();
   int i=0;

   // Check to ensure there is something to parse first.
   // There should be at least 8 bytes.
   if (data==null || data.length<8
       || checkAttribute(DLPRecord.DELETED)) return;

   // Read the first 7 bytes, starting with the date/time values
   byte startHours=data[i++];
   byte startMinutes=data[i++];
   byte endHours=data[i++];
   byte endMinutes=data[i++];
   char date=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   firstEntry.setStartTime(DateBookRecordEntry.convertDateTime(startHours, startMinutes, date));
   firstEntry.setEndTime(DateBookRecordEntry.convertDateTime(endHours, endMinutes, date));

   // Now set the appointment flags
   firstEntry.setApptFlags(data[i++]);

   // Skip a reserved byte
   i++;

   // Check to see if this record contains alarm, repeat, or exception info

   if (firstEntry.hasAlarmSet()) {
      // Parse out the alarm info
      firstEntry.setAlarmAdvance(data[i++]);
      firstEntry.setAlarmUnitType(data[i++]);
   } /* endif */

   if (firstEntry.isRepeating()) {
      // Parse out the repeating record info
      firstEntry.setRepeatType(data[i++]);

      // Skip one reserved byte.
      i++;

      firstEntry.setRepeatEndDate(DateBookRecordEntry.convertDateTime((byte)0, (byte)0, UnsignedByte.unsignedBytes2Char(data[i++], data[i++])));
      firstEntry.setRepeatFrequency(data[i++]);
      firstEntry.setRepeatOn(data[i++]);
      firstEntry.setRepeatStartOfWeek(data[i++]);

      // Skip one reserved byte.
      i++;
   } /* endif */

   if (firstEntry.hasExceptionList()) {
      int numExceptions=(int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

      // Add the next two bytes to the exception list
      for (int j=0;j<numExceptions;j++) {
         firstEntry.addExceptionEntry(UnsignedByte.unsignedBytes2Char(data[i++], data[i++]));
      } /* endfor */
   } /* endif */

   // Get the description
   int j=i;
   while (data[j++]!='\0');

   description=new String(data, i, j-i).trim();
   i=j;

   if (firstEntry.hasNote()) {
      j=i;
      while (data[j++]!='\0');

      note=new String(data, i, j-i).trim();
   } /* endif */

   // Set the last entry to the first entry for correct enumeration.
   lastEntry=firstEntry;
	// Done!
} // end-method

// --------------------------------------------------------------------------

/** Reset the enumeration for the DateBookRecordEntry list.
 */
public void resetEnumeration() {
	lastEntry=null;
} // end-method

// --------------------------------------------------------------------------

/** Set the description of this record.
  * @param newValue this records description.
  */
public void setDescription(String newValue) {
	this.description = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set the first DateBookRecordEntry for this record.
  * @param newValue the new first entry for this Datebook record.
  */
public void setFirstEntry(DateBookRecordEntry newValue) {
	firstEntry = newValue;
   lastEntry = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set the associated note for this record.
  * @param newValue the associated note for this record.
  */
public void setNote(String newValue) {
	this.note = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Output a represenation of the record as a String value.
  * @return A String representation of this record.
  */
public String toString() {
   // We should only include the data from the first entry, plus the description and
   // Note if present.

   StringBuffer sb=new StringBuffer();

   if (firstEntry!=null) {
      sb.append(firstEntry.toString());
      sb.append('\n');
   } // end-method

   if (description!=null) {
      sb.append(description);
      sb.append('\n');
   } /* endif */

   if (note!=null) {
      sb.append(note);
      sb.append('\n');
   } /* endif */

   return sb.toString();
} // end-method

// ==========================================================================

} // end-method

