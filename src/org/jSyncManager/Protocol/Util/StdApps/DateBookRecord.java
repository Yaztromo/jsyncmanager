// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.Protocol.Util.StdApps;

import jSyncManager.Protocol.DLPFunctionCallException;
import jSyncManager.Protocol.Util.DLPRecord;
import java.util.*;

/** INCOMPLETE.  NOT READY FOR USE.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class DateBookRecord extends DLPRecord implements Enumeration {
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
 * @param record com.ibm.jSyncManager.Protocol.Util.DLPRecord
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
 * @return com.ibm.jSyncManager.Protocol.Util.StdApps.DateBookRecord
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
}
