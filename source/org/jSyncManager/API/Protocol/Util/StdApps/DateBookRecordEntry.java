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
// $Id: DateBookRecordEntry.java,v 1.1.1.1 2002/11/27 17:28:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.util.*;

import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;
/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:15 $.
  * @version $Revision: 1.1.1.1 $
  */

public class DateBookRecordEntry implements java.io.Serializable, DLP_XMLDTD_Interface {
	private Calendar startTime = null;
	private Calendar endTime = null;
	private Calendar alarmTime = null;
/**
 * DateBookRecordEntry constructor comment.
 */
public DateBookRecordEntry() {
	super();
}
/**
 * This method was created in VisualAge.
 * @return java.util.Calendar
 */
public Calendar getAlarmTime() {
	return alarmTime;
}
/**
 * This method was created in VisualAge.
 * @return java.util.Calendar
 */
public Calendar getEndTime() {
	return endTime;
}
/**
 * This method was created in VisualAge.
 * @return java.util.Calendar
 */
public Calendar getStartTime() {
	return startTime;
}
/**
 * This method was created in VisualAge.
 * @return boolean
 */

public boolean hasAlarm() {
	return (alarmTime!=null);
}
/**
 * This method was created in VisualAge.
 * @param newValue java.util.Calendar
 */
public void setAlarmTime(Calendar newValue) {
	this.alarmTime = newValue;
}
/**
 * This method was created in VisualAge.
 * @param newValue java.util.Calendar
 */
public void setEndTime(Calendar newValue) {
	this.endTime = newValue;
}
/**
 * This method was created in VisualAge.
 * @param newValue java.util.Calendar
 */
public void setStartTime(Calendar newValue) {
	this.startTime = newValue;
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

	// parse timezone
	String tmptz = newdate.getTimeZone().getID();

	tmpstr += getIndent(indent + 2) + "<direction>" + tmptz.substring(3,4) + "</direction>\n";
	tmpstr += getIndent(indent + 2) + "<tzhours>" + tmptz.substring(4,6) + "</tzhours>\n";
	tmpstr += getIndent(indent + 2) + "<tzminutes>" + tmptz.substring(7) + "</tzminutes>\n";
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
