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
// $Id: DateBookRecordEntry.java,v 1.4 2002/11/19 00:25:30 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.util.*;

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/19 00:25:30 $.
  * @version $Revision: 1.4 $
  */

public class DateBookRecordEntry implements java.io.Serializable {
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
}
