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
// $Id: DateBookRecordEntry.java,v 1.2 2002/12/12 12:54:09 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.util.*;

import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;
import org.jSyncManager.API.Tools.UnsignedByte;
/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/12 12:54:09 $.
  * @version $Revision: 1.2 $
  */

public class DateBookRecordEntry implements java.io.Serializable, DLP_XMLDTD_Interface {
	private Calendar startTime = null;
	private Calendar endTime = null;
	private Calendar alarmTime = null;
	
	/** Alarm unit of Minutes (pre-appointment time decrement) */	
	public static final int ALARMUNIT_MINUTES = 0;
	/** Alarm unit of Hours (pre-appointment time decrement) */	
	public static final int ALARMUNIT_HOURS = 1;
	/** Alarm unit of Days (pre-appointment time decrement) */	
	public static final int ALARMUNIT_DAYS = 2;

	/** No Repeat of appointment */	
	public static final int REPEATTYPE_NONE = 0;
	/** Repeat Type is Daily */	
	public static final int REPEATTYPE_DAILY = 1;
	/** Repeat Type is Weekly */	
	public static final int REPEATTYPE_WEEKLY = 2;
	/** Repeat Type is Monthly by Day of Month */	
	public static final int REPEATTYPE_MONTHLYBYDAY = 3;
	/** Repeat Type is Monthly by Date */	
	public static final int REPEATTYPE_MONTHLYBYDATE = 4;
	/** Repeat Type is yearly (annual) */	
	public static final int REPEATTYPE_YEARLY = 5;
	
	/** Appointment Flags
	 * when	        set if when info changed (ApptChangeRecord)
	 * alarm        set if record contains alarm info
	 * repeat       set if record contains repeat info
	 * note         set if record contains a note
	 * exceptions   set if record contains exceptions list
	 * description  set if record contains a description 
	 */	
	private UnsignedByte ApptFlags = null;

	/** whenChanged  set if when info changed (ApptChangeRecord) */
	private boolean whenInfoChanged = false;
	/** alarm        set if record contains alarm info */
	private boolean alarmSet = false;
	/** repeat       set if record contains repeat info */
	private boolean repeating = false;
	/** note         set if record contains a note */
	private boolean hasNote = false;
	/** exceptions   set if record contains exceptions list */
	private boolean hasDescription = false;
	/** description  set if record contains a description */

	 /** Alarm advance (-1 = no alarm) */
	private int alarmAdvance = 0;
	/** minutes, hours, days from REPEATTYPE_* */
	private int alarmUnitType = 0;
	
	// These fields contain information about repeat appointments.  The 
	// repeatOn member is only used by weelky and monthly-by-day repeating
	// appointments.  For weekly the byte is a bit field that contains the 
	// days of the week the appointments occurs on (bit: 0-sun, 1-mon, 
	// 2-tue, etc.).  For monthly-by-day the byte contains the day the 
	// appointments occurs, (ex: the 3rd friday), the byte is of type 
	// DayOfMonthType.
	/** repeatType;  daily, weekly, monthlyByDay, etc. */
	private int repeatType = 0;
	/** repeatEndDate;  minus one if forever */
	private GregorianCalendar repeatEndDate = null;
	/** repeatFrequency; Frequency of repeat, i.e. every 2 days if repeatType daily */
	private int repeatFrequency = -1;	// -1 if forever
	/** repeatOn; monthlyByDay and repeatWeekly only */
	private int repeatOn = -1;	// day or weekday number
	/** repeatStartOfWeek; repeatWeekly only */
	private int repeatStartOfWeek = -1;

	/** DateBookRecordEntry constructor */
public DateBookRecordEntry() {
	super();
}

/** Getter for property hasNote.
 * @return Value of property hasNote.
 *
 */
public boolean isHasNote() {
	return hasNote;
}

/** Setter for property hasNote.
 * @param hasNote New value of property hasNote.
 *
 */
public void setHasNote(boolean hasNote) {
	this.hasNote = hasNote;
}

/** Getter for property hasDescription.
 * @return Value of property hasDescription.
 *
 */
public boolean isHasDescription() {
	return hasDescription;
}

/** Setter for property hasDescription.
 * @param hasDescription New value of property hasDescription.
 *
 */
public void setHasDescription(boolean hasDescription) {
	this.hasDescription = hasDescription;
}

/** Getter for property whenInfoChanged.
 * @return Value of property whenInfoChanged.
 *
 */
public boolean isWhenInfoChanged() {
	return whenInfoChanged;
}

/** Setter for property whenInfoChanged.
 * @param whenInfoChanged New value of property whenInfoChanged.
 *
 */
public void setWhenInfoChanged(boolean whenInfoChanged) {
	this.whenInfoChanged = whenInfoChanged;
}

/** Getter for property repeating.
 * @return Value of property repeating.
 *
 */
public boolean isRepeating() {
	return repeating;
}

/** Setter for property repeating.
 * @param repeating New value of property repeating.
 *
 */
public void setRepeating(boolean repeating) {
	this.repeating = repeating;
}

/** Getter for property alarmSet.
 * @return Value of property alarmSet.
 *
 */
public boolean isAlarmSet() {
	return alarmSet;
}

/** Setter for property alarmSet.
 * @param alarmSet New value of property alarmSet.
 *
 */
public void setAlarmSet(boolean alarmSet) {
	this.alarmSet = alarmSet;
}

/**
 * Get alarm time of appointment
 * @return java.util.Calendar
 */
public Calendar getAlarmTime() {
	return alarmTime;
}
/**
 * Get end time of appointment
 * @return java.util.Calendar
 */
public Calendar getEndTime() {
	return endTime;
}
/**
 * Get start time of appointment
 * @return java.util.Calendar
 */
public Calendar getStartTime() {
	return startTime;
}
/**
 * Check if alarm is set
 * @return boolean
 */

public boolean hasAlarm() {
	return (alarmTime!=null);
}
/** Set alarm time for appointment
 * @param newValue java.util.Calendar
 */
public void setAlarmTime(Calendar newValue) {
	this.alarmTime = newValue;
}
/** Set end time for appointment
 * @param newValue java.util.Calendar
 */
public void setEndTime(Calendar newValue) {
	this.endTime = newValue;
}
/** Set start time for appointment
 * @param newValue java.util.Calendar
 */
public void setStartTime(Calendar newValue) {
	this.startTime = newValue;
}

/** Getter for property alarmUnitType.
 * @return Value of property alarmUnitType.
 *
 */
public int getAlarmUnitType() {
	return alarmUnitType;
}

/** Setter for property alarmUnitType.
 * @param alarmUnitType New value of property alarmUnitType.
 *
 */
public void setAlarmUnitType(int alarmUnitType) {
	this.alarmUnitType = alarmUnitType;
}

/** Getter for property ApptFlags.
 * @return Value of property ApptFlags.
 *
 */
public org.jSyncManager.API.Tools.UnsignedByte getApptFlags() {
	return ApptFlags;
}

/** Setter for property ApptFlags.
 * @param ApptFlags New value of property ApptFlags.
 *
 */
public void setApptFlags(org.jSyncManager.API.Tools.UnsignedByte ApptFlags) {
	this.ApptFlags = ApptFlags;
}

/** Getter for property repeatEndDate.
 * @return Value of property repeatEndDate.
 *
 */
public java.util.GregorianCalendar getRepeatEndDate() {
	return repeatEndDate;
}

/** Setter for property repeatEndDate.
 * @param repeatEndDate New value of property repeatEndDate.
 *
 */
public void setRepeatEndDate(java.util.GregorianCalendar repeatEndDate) {
	this.repeatEndDate = repeatEndDate;
}

/** Getter for property repeatFrequency.
 * @return Value of property repeatFrequency.
 *
 */
public int getRepeatFrequency() {
	return repeatFrequency;
}

/** Setter for property repeatFrequency.
 * @param repeatFrequency New value of property repeatFrequency.
 *
 */
public void setRepeatFrequency(int repeatFrequency) {
	this.repeatFrequency = repeatFrequency;
}

/** Getter for property repeatOn.
 * @return Value of property repeatOn.
 *
 */
public int getRepeatOn() {
	return repeatOn;
}

/** Setter for property repeatOn.
 * @param repeatOn New value of property repeatOn.
 *
 */
public void setRepeatOn(int repeatOn) {
	this.repeatOn = repeatOn;
}

/** Getter for property repeatStartOfWeek.
 * @return Value of property repeatStartOfWeek.
 *
 */
public int getRepeatStartOfWeek() {
	return repeatStartOfWeek;
}

/** Setter for property repeatStartOfWeek.
 * @param repeatStartOfWeek New value of property repeatStartOfWeek.
 *
 */
public void setRepeatStartOfWeek(int repeatStartOfWeek) {
	this.repeatStartOfWeek = repeatStartOfWeek;
}

/** Getter for property repeatType.
 * @return Value of property repeatType.
 *
 */
public int getRepeatType() {
	return repeatType;
}

/** Setter for property repeatType.
 * @param repeatType New value of property repeatType.
 *
 */
public void setRepeatType(int repeatType) {
	this.repeatType = repeatType;
}

/** Getter for property alarmAdvance.
 * @return Value of property alarmAdvance.
 *
 */
public int getAlarmAdvance() {
	return alarmAdvance;
}

/** Setter for property alarmAdvance.
 * @param alarmAdvance New value of property alarmAdvance.
 *
 */
public void setAlarmAdvance(int alarmAdvance) {
	this.alarmAdvance = alarmAdvance;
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
		xmlstr = "<!DOCTYPE jSyncManager" + this.getClass().getName() + "[\n";
	}
	
	xmlstr += getIndent(indent) + "<!ELEMENT jSyncManager" + this.getClass().getName();
	xmlstr += " (start, end, alarm)>\n";

	xmlstr += getIndent(indent + 1) + "<!ELEMENT start (Date)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT end (Date)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT alarm (Date)>\n";
    xmlstr += getIndent(indent + 1) + "<!ELEMENT Date (month, dayofmonth, year, hour, minute, second, timezone)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT month (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT dayofmonth (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT year (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT hour (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT minute (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT second (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ATTLIST Date dst (false|true) 'false'>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT timezone (direction, tzhours, tzminutes)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT direction (plus|minus)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT tzhours (#PCDATA)>\n";
	xmlstr += getIndent(indent + 1) + "<!ELEMENT tzminutes (#PCDATA)>\n";

	if (needHeader) {
		xmlstr += "]>\n";
	}
	
	return xmlstr;
}

public String getXML(int indent)
{
	String xmlstr = new String();
	
	xmlstr += "<jSyncManager" + this.getClass().getName() + ">\n";
	xmlstr += "<start>" + getDateXML(indent + 1, getStartTime()) + "</start>\n";
	xmlstr += "<end>" + getDateXML(indent + 1, getEndTime()) + "</end>\n";
	xmlstr += "<alarm>" + getDateXML(indent + 1, getAlarmTime()) + "</alarm>\n";
	xmlstr += "</jSyncManager" + this.getClass().getName() + ">\n";
	
	return xmlstr;
}

protected String getDateXML(int indent, Calendar newdate)
{
	String tmpstr = new String();
	
	tmpstr += getIndent(indent) + "<Date dst=";
	tmpstr += (newdate.getTimeZone().useDaylightTime() ? "true" : "false");
	tmpstr += ">\n";
	tmpstr += getIndent(indent + 1) + "<month>" + newdate.get(Calendar.MONTH) + "</month>\n";
	tmpstr += getIndent(indent + 1) + "<dayofmonth>" + newdate.get(Calendar.DAY_OF_MONTH) + "</dayofmonth>\n";
	tmpstr += getIndent(indent + 1) + "<year>" + newdate.get(Calendar.YEAR) + "</year>\n";
	tmpstr += getIndent(indent + 1) + "<hour>" + newdate.get(Calendar.HOUR) + "</hour>\n";
	tmpstr += getIndent(indent + 1) + "<minute>" + newdate.get(Calendar.MINUTE) + "</minute>\n";
	tmpstr += getIndent(indent + 1) + "<second>" + newdate.get(Calendar.SECOND) + "</second>\n";
	tmpstr += getIndent(indent + 1) + "<timezone>\n";
	tmpstr += getIndent(indent + 2) + newdate.getTimeZone().getDisplayName() + "\n";
	tmpstr += getIndent(indent + 1) + "</timezone>\n";
	tmpstr += getIndent(indent) + "</Date>\n";

	return tmpstr;
}

protected static String getIndent(int newlevel) {
	String tmpstr = new String();

	for (int ind = 0; ind < newlevel; ind++) {
		tmpstr += "\t";
	}

	return tmpstr;
}
}
