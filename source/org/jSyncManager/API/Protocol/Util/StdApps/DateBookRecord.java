// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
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
// $Id: DateBookRecord.java,v 1.3 2002/12/15 18:58:53 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import java.util.*;

/** INCOMPLETE.  NOT READY FOR USE.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/15 18:58:53 $.
  * @version $Revision: 1.3 $
  */

public class DateBookRecord extends DLPRecord implements Enumeration,DLP_XMLDTD_Interface {
	private String note = null;
	private String description = null;
	private DateBookRecordEntry firstEntry = null;
	private DateBookRecordEntry lastEntry = null;
/**
 * This method was created in VisualAge.
 */
public DateBookRecord() {
	super();
}
/**
 * This method was created in VisualAge.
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
}
/**
 * This method was created in VisualAge.
 */
private void generateData() {
}
/**
 * This method was created in VisualAge.
 * @return byte[]
 */

public byte[] getData() {
	generateData();
	return data;
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getDescription() {
	return description;
}
/**
 * This method was created in VisualAge.
 * @return org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord
 * @param eventNum int
 */
public DateBookRecord getEvent(int eventNum) {
	return null;
}
/**
 * This method was created in VisualAge.
 * @return jSyncManager.Protocol.Util.StdApps.DateBookRecordEntry
 */
public DateBookRecordEntry getFirstEntry() {
	return firstEntry;
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getNote() {
	return note;
}
/**
 * This method was created in VisualAge.
 * @return int
 */
public int getNumEvents() {
	return 0;
}
/**
 * This method was created in VisualAge.
 * @return boolean
 */
public boolean hasMoreElements() {
	return false;
}
/**
 * This method was created in VisualAge.
 * @return java.lang.Object
 */
public Object nextElement() {
	return null;
}
/**
 * This method was created in VisualAge.
 */

private void parseFields() {
// The format of a packed appointment record is as follows:
//
//	ApptDateTimeType 		when;
//	ApptDBRecordFlags		flags;			// A flag set for each datum present
//	AlarmInfoType			alarm;			// optional
//	RepeatInfoType			repeat;			// optional
//	ExceptionsListType	exceptions;		// optional
//	char []					note;				// null terminated, optional
//	char []					description;	// null terminated
//
// All optional data may or may not appear.

//typedef struct {
//	TimeType			startTime;			// Time the appointment starts
//	TimeType			endTime;				// Time the appointment ends
//	DateType			date;					// date of appointment
//} ApptDateTimeType;

//typedef struct {
//	unsigned when			:1;			// set if when info changed (ApptChangeRecord)
//	unsigned alarm			:1;			// set if record contains alarm info
//	unsigned repeat		:1;			// set if record contains repeat info
//	unsigned note			:1;			// set if record contains a note
//	unsigned exceptions	:1;			// set if record contains exceptions list
//	unsigned description	:1;			
//} ApptDBRecordFlags;

//typedef struct {
//	SByte					advance;			// Alarm advance (-1 = no alarm)
//	AlarmUnitType		advanceUnit;	// minutes, hours, days
//} AlarmInfoType;

//typedef enum alarmTypes {aauMinutes, aauHours, aauDays} AlarmUnitType;

// This structure contains information about repeat appointments.  The 
// repeatOn member is only used by weelky and monthly-by-day repeating
// appointments.  For weekly the byte is a bit field that contains the 
// days of the week the appointments occurs on (bit: 0-sun, 1-mon, 
// 2-tue, etc.).  For monthly-by-day the byte contains the day the 
// appointments occurs, (ex: the 3rd friday), the byte is of type 
// DayOfMonthType.
//
//typedef struct {
//	RepeatType		repeatType;			// daily, weekly, monthlyByDay, etc.
//	DateType			repeatEndDate;		// minus one if forever
//	unsigned char	repeatFrequency;	// i.e. every 2 days if repeatType daily
//	unsigned char	repeatOn;			// monthlyByDay and repeatWeekly only	
//	unsigned char  repeatStartOfWeek;// repeatWeekly only
//} RepeatInfoType;

//enum repeatTypes {
//	repeatNone, 
//	repeatDaily, 
//	repeatWeekly, 
//	repeatMonthlyByDay, 
//	repeatMonthlyByDate,
//	repeatYearly
//};

// This is the structure for a repeating appointment's exceptions list.  The
// exceptions list is a variable length list of dates that the repeating appointment
// should not appear on.  The list is in chronological order.
//
//typedef struct {
//	UInt    	numExceptions;
//	DateType	exception;
//} ExceptionsListType;

// This is the time format.  Times are treated as words so don't 
// change the order of the members in this structure.
//
//typedef struct {
//	Byte        hours;
//	Byte        minutes;
//} TimeType;

// This is the date format.  Dates are treated as words so don't 
// change the order of the members in this structure.
//
//typedef struct {
//	Word year  :7;                   // years since 1904 (MAC format)
//	Word month :4; 
//	Word day   :5;
//} DateType;

	
}
/**
 * This method was created in VisualAge.
 */
public void resetEnumeration() {
	lastEntry=null;
}
/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setDescription(String newValue) {
	this.description = newValue;
}
/**
 * This method was created in VisualAge.
 * @param newValue jSyncManager.Protocol.Util.StdApps.DateBookRecordEntry
 */
public void setFirstEntry(DateBookRecordEntry newValue) {
	this.firstEntry = newValue;
}
/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
public void setNote(String newValue) {
	this.note = newValue;
}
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
}

/** Get XML String to create XML file from fields in class
 * @return XML code String
 */
public String getXML() {
	String xmlstr = new String();
	
	xmlstr += getXML(true);
	
	return xmlstr;
}

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public String getXML(boolean headerNeeded) {
	String xmlstr = new String();
	
    if (headerNeeded)
    {
        xmlstr += getDTD(0, true);
        xmlstr += "<jSyncManagerDatebookDB>\n";
    }
	xmlstr += getXML(1);
    if (headerNeeded)
    {
        xmlstr += "</jSyncManagerDatebookDB>\n";
    }
	
	return xmlstr;
}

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
}
}