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
// $Id: DateBookRecord.java,v 1.4 2002/12/16 01:56:40 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.*;

// ==========================================================================

/** INCOMPLETE.  NOT READY FOR USE.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/16 01:56:40 $.
  * @version $Revision: 1.4 $
  */

public class DateBookRecord extends DLPRecord implements Enumeration, DLP_XMLDTD_Interface {
	private String note = null;
	private String description = null;
	private DateBookRecordEntry firstEntry = null;
	private DateBookRecordEntry lastEntry = null;

// ==========================================================================

/**
 * 
 */
public DateBookRecord() {
	super();
} // end-constructor

// --------------------------------------------------------------------------

/**
 * 
 * @param record org.jSyncManager.API.Protocol.Util.DLPRecord
 */

public DateBookRecord(DLPRecord record) {
	this.recordID=record.getRecordID();
	this.index=record.getIndex();
	this.recordSize=record.getRecordSize();
	this.attributes=record.getAttributes();
	this.category=record.getCategory();
	this.data=record.getData();
	parseFields();
} // end-constructor

// ==========================================================================

/**
 * 
 */
private void generateData() {

} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return byte[]
 */

public byte[] getData() {
	generateData();
	return data;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return java.lang.String
 */
public String getDescription() {
	return description;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return jSyncManager.Protocol.Util.StdApps.DateBookRecordEntry
 */
public DateBookRecordEntry getFirstEntry() {
	return firstEntry;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return java.lang.String
 */
public String getNote() {
	return note;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return boolean
 */
public boolean hasMoreElements() {
   if (lastEntry==null) return false;
	else return lastEntry.calculateNextEntry()!=null;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return java.lang.Object
 */
public Object nextElement() {
   if (lastEntry!=null) lastEntry=lastEntry.calculateNextEntry();
	return lastEntry;
} // end-method

// --------------------------------------------------------------------------

/** Parses the data byte array into Datebook Record fields.
  */

private void parseFields() {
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

   description=new String(data, i, j-i);
   i=j;

   if (firstEntry.hasNote()) {
      j=i;
      while (data[j++]!='\0');

      note=new String(data, i, j-i);
   } /* endif */

   // Set the last entry to the first entry for correct enumeration.
   lastEntry=firstEntry;
	// Done!
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 */
public void resetEnumeration() {
	lastEntry=null;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @param newValue java.lang.String
 */
public void setDescription(String newValue) {
	this.description = newValue;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @param newValue jSyncManager.Protocol.Util.StdApps.DateBookRecordEntry
 */
public void setFirstEntry(DateBookRecordEntry newValue) {
	firstEntry = newValue;
   lastEntry = newValue;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @param newValue java.lang.String
 */
public void setNote(String newValue) {
	this.note = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Get DTD String to embed in the XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return DTD code String
 */
public String getDTD(int indent, boolean needHeader) {
	String xmlstr = new String();
	
	//Set up the DTD code embedded in the XML output
	if (needHeader) {
		xmlstr = "<!DOCTYPE jSyncManagerDatebookDB[\n";
	}
	
	xmlstr += getIndent(indent) + "<!ELEMENT jSyncManagerDatebookRecord";
	xmlstr += " (jSyncManagerDLPRecord, note, description, jSyncManagerDateBookRecordEntry*)>\n";

	xmlstr += super.getDTD(indent, false);
	
	xmlstr += getIndent(indent + 1) + "<!ELEMENT note (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT description (#PCDATA)>\n";

	DateBookRecordEntry entry = (DateBookRecordEntry)getFirstEntry();
	if (entry != null)
	{
		xmlstr += entry.getDTD(indent + 1, false);
	}

	if (needHeader) {
		xmlstr += "]>\n";
	}
	
	return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @return XML code String
 */
public String getXML() {
	String xmlstr = new String();
	
	xmlstr += getXML(true);
	
	return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public String getXML(boolean headerNeeded) {
	String xmlstr = new String();
	
    if (headerNeeded) {
        xmlstr += getDTD(0, true);
        xmlstr += "<jSyncManagerDatebookDB>\n";
    }
	xmlstr += getXML(1);
    if (headerNeeded) {
        xmlstr += "</jSyncManagerDatebookDB>\n";
    }
	
	return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public String getXML(int indent) {
	String xmlstr = new String();
	
	xmlstr += getIndent(indent) + "<jSyncManagerDatebookRecord>\n";
	
	xmlstr += super.getXML(indent);

	xmlstr += getIndent(indent + 1) + "<note>" + getNote() + "</note>\n";
	xmlstr += getIndent(indent + 1) + "<description>" + getDescription() + "</description>\n";
	
	while (hasMoreElements())
	{
		DateBookRecordEntry entry = (DateBookRecordEntry)getFirstEntry();
		xmlstr += entry.getXML(indent + 1);
	}
	
	xmlstr += getIndent(indent) + "</jSyncManagerDatebookRecord>\n";

	return xmlstr;
} // end-method

// --------------------------------------------------------------------------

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