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

import java.util.*;

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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
