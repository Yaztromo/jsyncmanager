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
// $Id: DateBookRecordEntry.java,v 1.8 2002/12/20 06:00:53 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.util.*;

import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/20 06:00:53 $.
  * @version $Revision: 1.8 $
  */

public class DateBookRecordEntry implements java.io.Serializable, DLP_XMLDTD_Interface {
   protected static ResourceBundle rb=ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");

   private Calendar startTime = null;
   private Calendar endTime = null;
   private Calendar alarmTime = null;
   
   /** Alarm unit of Minutes (pre-appointment time decrement) */   
   public static final byte ALARM_ADVANCE_MINUTES  = (byte)0;
   /** Alarm unit of Hours (pre-appointment time decrement) */   
   public static final byte ALARM_ADVANCE_HOURS    = (byte)1;
   /** Alarm unit of Days (pre-appointment time decrement) */   
   public static final byte ALARM_ADVANCE_DAYS     = (byte)2;

   /** Value used if there is no time.    */
   public static final byte NO_TIME             = (byte)0xFF;
   /** Value used if there is no alarm.   */
   public static final byte NO_ALARM            = (byte)0xFF;

   /** No Repeat of appointment */   
   public static final byte REPEAT_TYPE_NONE                      = (byte)0;
   /** Repeat Type is Daily */   
   public static final byte REPEAT_TYPE_DAILY                     = (byte)1;
   /** Repeat Type is Weekly */   
   public static final byte REPEAT_TYPE_WEEKLY                    = (byte)2;
   /** Repeat Type is Monthly by Day of Month */   
   public static final byte REPEAT_TYPE_MONTHLY_BY_DAY_OF_WEEK    = (byte)3;
   /** Repeat Type is Monthly by Date */   
   public static final byte REPEAT_TYPE_MONTHLY_BY_DAY_OF_MONTH   = (byte)4;
   /** Repeat Type is yearly (annual) */   
   public static final byte REPEAT_TYPE_YEARLY                    = (byte)5;
   /** Repeat has no end date.         */
   public static final char REPEAT_TYPE_NO_END_DATE               = (char)0xFFFF;

   public static final byte WHEN_MODIFIED       = (byte)0x80;
   public static final byte HAS_ALARM_INFO      = (byte)0x40;
   public static final byte HAS_REPEAT_INFO     = (byte)0x20;
   public static final byte HAS_NOTE            = (byte)0x10;
   public static final byte HAS_EXCEPTION_INFO  = (byte)0x08;
   public static final byte HAS_DESCRIPTION     = (byte)0x04;

   public static final byte CLEAR_WHEN_MODIFIED       = (byte)0x7F;
   public static final byte CLEAR_HAS_ALARM_INFO      = (byte)0xBF;
   public static final byte CLEAR_HAS_REPEAT_INFO     = (byte)0xDF;
   public static final byte CLEAR_HAS_NOTE            = (byte)0xEF;
   public static final byte CLEAR_HAS_EXCEPTION_INFO  = (byte)0xF7;
   public static final byte CLEAR_HAS_DESCRIPTION     = (byte)0xFB;

   /** Used to store the appointment flags.  */
   private byte apptFlags = (byte)0;

    /** Alarm advance (-1 = no alarm) */
   private byte alarmAdvance = (byte)0;
   /** minutes, hours, days from REPEATTYPE_* */
   private byte alarmUnitType = (byte)0;

   public static final char YEAR_MASK  = (char)0xFE00;
   public static final char MONTH_MASK = (char)0x01E0;
   public static final char DAY_MASK   = (char)0x001F;

   public static final int YEAR_ROTATE    = 9;
   public static final int MONTH_ROTATE   = 5;
   public static final int DAY_ROTATE     = 0;

   // These fields contain information about repeat appointments.  The 
   // repeatOn member is only used by weelky and monthly-by-day repeating
   // appointments.  For weekly the byte is a bit field that contains the 
   // days of the week the appointments occurs on (bit: 0-sun, 1-mon, 
   // 2-tue, etc.).  For monthly-by-day the byte contains the day the 
   // appointments occurs, (ex: the 3rd friday), the byte is of type 
   // DayOfMonthType.
   /** repeatType;  daily, weekly, monthlyByDay, etc. */
   private byte repeatType = (byte)0;
   /** repeatEndDate;  minus one if forever */
   private Calendar repeatEndDate = null;
   /** repeatFrequency; Frequency of repeat, i.e. every 2 days if repeatType daily */
   private byte repeatFrequency = (byte)0;    // -1 if forever
   /** repeatOn; monthlyByDay and repeatWeekly only */
   private byte repeatOn = (byte)0;              // day or weekday number
   /** repeatStartOfWeek; repeatWeekly only */
   private byte repeatStartOfWeek = (byte)0;

   /** Used to hold exception information for this record.  */
   private Vector exceptionArray = null;   

   /** The maximum date value the Palm can store.  
     * This entry is used for repeating entries that never end.
     * We'll set this to January 1st, 2032 (one day past the maximum value).
     */
   public static final GregorianCalendar MAXIMUM_DATE = new GregorianCalendar(2032, 1, 1, 0, 0, 0);

// ==========================================================================

/** DateBookRecordEntry constructor.
  */
public DateBookRecordEntry() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Creates a new DateBookRecord entry that is a copy of the provided DateBookRecordEntry.
  */
protected DateBookRecordEntry(DateBookRecordEntry original) {
   this();

   // If the parameter is null, treat it as if the no-parameter constructor was called.
   if (original==null) return;
   startTime=(Calendar)original.startTime.clone();
   endTime=(Calendar)original.endTime.clone();

   if (original.alarmTime!=null) alarmTime=(Calendar)original.alarmTime.clone();
   else alarmTime=null;

   if (original.repeatEndDate!=null) repeatEndDate=(Calendar)original.repeatEndDate.clone();
   else repeatEndDate=null;

   apptFlags = original.apptFlags;
   alarmAdvance = original.alarmAdvance;
   alarmUnitType = original.alarmUnitType;
   repeatType = original.repeatType;
   repeatFrequency = original.repeatFrequency;
   repeatOn = original.repeatOn;
   repeatStartOfWeek = original.repeatStartOfWeek;
} // end-constructor

// ==========================================================================

/** Getter for property hasNote.
 * @return Value of property hasNote.
 *
 */
public boolean hasNote() {
   return hasFlag(HAS_NOTE);
} // end-method

// --------------------------------------------------------------------------

/** Setter for property hasNote.
 * @param hasNote New value of property hasNote.
 *
 */
public void setHasNote(boolean hasNote) {
   if (hasNote) apptFlags|=HAS_NOTE;
   else apptFlags&=CLEAR_HAS_NOTE;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property hasDescription.
 * @return Value of property hasDescription.
 *
 */
public boolean hasDescription() {
   return hasFlag(HAS_DESCRIPTION);
} // end-method

// --------------------------------------------------------------------------

/** Setter for property hasDescription.
 * @param hasDescription New value of property hasDescription.
 *
 */
public void setHasDescription(boolean hasDescription) {
   if (hasDescription) apptFlags|=HAS_DESCRIPTION;
   else apptFlags&=CLEAR_HAS_DESCRIPTION;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property whenInfoChanged.
 * @return Value of property whenInfoChanged.
 *
 */
public boolean isWhenInfoChanged() {
   return hasFlag(WHEN_MODIFIED);
} // end-method

// --------------------------------------------------------------------------

/** Setter for property whenInfoChanged.
 * @param whenInfoChanged New value of property whenInfoChanged.
 */
public void setWhenInfoChanged(boolean whenInfoChanged) {
   if (whenInfoChanged) apptFlags|=WHEN_MODIFIED;
   else apptFlags&=CLEAR_WHEN_MODIFIED;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property repeating.
 * @return Value of property repeating.
 *
 */
public boolean isRepeating() {
   return hasFlag(HAS_REPEAT_INFO);
} // end-method

// --------------------------------------------------------------------------

/** Setter for property repeating.
 * @param repeating New value of property repeating.
 *
 */
public void setRepeating(boolean repeating) {
   if (repeating) apptFlags|=HAS_REPEAT_INFO;
   else apptFlags&=CLEAR_HAS_REPEAT_INFO;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property alarmSet.
 * @return Value of property alarmSet.
 *
 */
public boolean hasAlarmSet() {
   return hasFlag(HAS_ALARM_INFO);
} // end-method

// --------------------------------------------------------------------------

/** Setter for property alarmSet.
 * @param alarmSet New value of property alarmSet.
 *
 */
public void setAlarmSet(boolean alarmSet) {
   if (alarmSet) apptFlags|=HAS_ALARM_INFO;
   else apptFlags&=CLEAR_HAS_ALARM_INFO;
} // end-method

// --------------------------------------------------------------------------

/** Getter for Exception List Flag.
 * @return Value of property exceptionList.
 *
 */
public boolean hasExceptionList() {
   return hasFlag(HAS_EXCEPTION_INFO);
} // end-method

// --------------------------------------------------------------------------

/** Setter for property alarmSet.
 * @param alarmSet New value of property alarmSet.
 */
public void setExceptionList(boolean flag) {
   if (flag) apptFlags|=HAS_EXCEPTION_INFO;
   else apptFlags&=CLEAR_HAS_EXCEPTION_INFO;
} // end-method

// --------------------------------------------------------------------------

/**
 * Get alarm time of appointment
 * @return java.util.Calendar
 */
public Calendar getAlarmTime() {
   return alarmTime;
} // end-method

// --------------------------------------------------------------------------

/**
 * Get end time of appointment
 * @return java.util.Calendar
 */
public Calendar getEndTime() {
   return endTime;
} // end-method

// --------------------------------------------------------------------------

/**
 * Get start time of appointment
 * @return java.util.Calendar
 */
public Calendar getStartTime() {
   return startTime;
} // end-method

// --------------------------------------------------------------------------

/**
 * Check if alarm is set
 * @return boolean
 */

public boolean hasAlarm() {
   return (alarmTime!=null);
} // end-method

// --------------------------------------------------------------------------

/** Set alarm time for appointment
 * @param newValue java.util.Calendar
 */
public void setAlarmTime(Calendar newValue) {
   this.alarmTime = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set end time for appointment
 * @param newValue java.util.Calendar
 */
public void setEndTime(Calendar newValue) {
   this.endTime = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Set start time for appointment
 * @param newValue java.util.Calendar
 */
public void setStartTime(Calendar newValue) {
   this.startTime = newValue;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property alarmUnitType.
 * @return Value of property alarmUnitType.
 *
 */
public byte getAlarmUnitType() {
   return alarmUnitType;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property alarmUnitType.
 * @param alarmUnitType New value of property alarmUnitType.
 *
 */
public void setAlarmUnitType(byte alarmUnitType) {
   this.alarmUnitType = alarmUnitType;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property apptFlags.
 * @return Value of property apptFlags.
 *
 */
public byte getApptFlags() {
   return apptFlags;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property apptFlags.
 * @param apptFlags New value of property apptFlags.
 *
 */
public void setApptFlags(byte apptFlags) {
   this.apptFlags = apptFlags;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property repeatEndDate.
 * @return Value of property repeatEndDate.
 *
 */
public Calendar getRepeatEndDate() {
   return repeatEndDate;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property repeatEndDate.
 * @param repeatEndDate New value of property repeatEndDate.
 *
 */
public void setRepeatEndDate(Calendar repeatEndDate) {
   this.repeatEndDate = repeatEndDate;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property repeatFrequency.
 * @return Value of property repeatFrequency.
 *
 */
public byte getRepeatFrequency() {
   return repeatFrequency;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property repeatFrequency.
 * @param repeatFrequency New value of property repeatFrequency.
 *
 */
public void setRepeatFrequency(byte repeatFrequency) {
   this.repeatFrequency = repeatFrequency;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property repeatOn.
 * @return Value of property repeatOn.
 *
 */
public byte getRepeatOn() {
   return repeatOn;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property repeatOn.
 * @param repeatOn New value of property repeatOn.
 *
 */
public void setRepeatOn(byte repeatOn) {
   this.repeatOn = repeatOn;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property repeatStartOfWeek.
 * @return Value of property repeatStartOfWeek.
 *
 */
public byte getRepeatStartOfWeek() {
   return repeatStartOfWeek;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property repeatStartOfWeek.
 * @param repeatStartOfWeek New value of property repeatStartOfWeek.
 *
 */
public void setRepeatStartOfWeek(byte repeatStartOfWeek) {
   this.repeatStartOfWeek = repeatStartOfWeek;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property repeatType.
 * @return Value of property repeatType.
 *
 */
public byte getRepeatType() {
   return repeatType;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property repeatType.
 * @param repeatType New value of property repeatType.
 *
 */
public void setRepeatType(byte repeatType) {
   this.repeatType = repeatType;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property alarmAdvance.
 * @return Value of property alarmAdvance.
 *
 */
public byte getAlarmAdvance() {
   return alarmAdvance;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property alarmAdvance.
 * @param alarmAdvance New value of property alarmAdvance.
 *
 */
public void setAlarmAdvance(byte alarmAdvance) {
   this.alarmAdvance = alarmAdvance;
} // end-method

// --------------------------------------------------------------------------

/** Get DTD String to embed in the XML file from fields in class
 * @return DTD code String
 */
public StringBuffer getDTD() {
    return getDTD(0, true);
} //end-method

// --------------------------------------------------------------------------

/** Get DTD String to embed in the XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return DTD code String
 */
public StringBuffer getDTD(int indent, boolean needHeader) {
	StringBuffer xmlstr = new StringBuffer();
	
	//Set up the DTD code embedded in the XML output
	if (needHeader) {
		xmlstr.append("<!DOCTYPE jSyncManagerDateBookRecordEntry [\n");
	}
	
	xmlstr.append(getIndent(indent)).append("<!ELEMENT jSyncManagerDateBookRecordEntry ");
	xmlstr.append(" (start, end, alarm)>\n");

	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT start (Date)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT end (Date)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT alarm (Date)>\n");
    xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT Date (month, dayofmonth, year, hour, minute, second, timezone)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT month (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT dayofmonth (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT year (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT hour (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT minute (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT second (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ATTLIST Date dst (false|true) 'false'>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT timezone (direction, tzhours, tzminutes)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT direction (plus|minus)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT tzhours (#PCDATA)>\n");
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT tzminutes (#PCDATA)>\n");

	if (needHeader) {
		xmlstr.append("]>\n");
	}
	
	return xmlstr;
}

public StringBuffer getXML(int indent)
{
	StringBuffer xmlstr = new StringBuffer();
	
	xmlstr.append("<jSyncManagerDateBookRecordEntry>\n");
	xmlstr.append("<start>").append(getDateXML(indent + 1, getStartTime())).append("</start>\n");
	xmlstr.append("<end>").append(getDateXML(indent + 1, getEndTime())).append("</end>\n");
	xmlstr.append("<alarm>").append(getDateXML(indent + 1, getAlarmTime())).append("</alarm>\n");
	xmlstr.append(getXMLTrailer());
	
	return xmlstr;
}

protected StringBuffer getDateXML(int indent, Calendar newdate)
{
	StringBuffer tmpstr = new StringBuffer();
	
	tmpstr.append(getIndent(indent) + "<Date dst=");
	tmpstr.append((newdate.getTimeZone().useDaylightTime() ? "true" : "false"));
	tmpstr.append(">\n");
	tmpstr.append(getIndent(indent + 1)).append("<month>").append(newdate.get(Calendar.MONTH)).append("</month>\n");
	tmpstr.append(getIndent(indent + 1)).append("<dayofmonth>").append(newdate.get(Calendar.DAY_OF_MONTH)).append("</dayofmonth>\n");
	tmpstr.append(getIndent(indent + 1)).append("<year>").append(newdate.get(Calendar.YEAR)).append("</year>\n");
	tmpstr.append(getIndent(indent + 1)).append("<hour>").append(newdate.get(Calendar.HOUR)).append("</hour>\n");
	tmpstr.append(getIndent(indent + 1)).append("<minute>").append(newdate.get(Calendar.MINUTE)).append("</minute>\n");
	tmpstr.append(getIndent(indent + 1)).append("<second>").append(newdate.get(Calendar.SECOND)).append("</second>\n");
	tmpstr.append(getIndent(indent + 1)).append("<timezone>\n");
	tmpstr.append(getIndent(indent + 2)).append(newdate.getTimeZone().getDisplayName()).append("\n");
	tmpstr.append(getIndent(indent + 1)).append("</timezone>\n");
	tmpstr.append(getIndent(indent)).append("</Date>\n");

   return tmpstr;
} // end-method

// --------------------------------------------------------------------------

public StringBuffer getXMLHeader() {
    StringBuffer xmlstr = getDTD();
    xmlstr.append("<jSyncManagerDateBookRecordEntry>\n");
    return xmlstr;
}

// --------------------------------------------------------------------------

public StringBuffer getXMLTrailer() {
	return new StringBuffer("</jSyncManagerDateBookRecordEntry>\n");
}

protected static StringBuffer getIndent(int newlevel) {
   StringBuffer tmpstr = new StringBuffer();

   for (int ind = 0; ind < newlevel; ind++) {
      tmpstr.append("\t");
   }

   return tmpstr;
} // end-method

// --------------------------------------------------------------------------

public boolean hasFlag(byte flag) {
   return (apptFlags&flag)!=0;
} // end-method

// --------------------------------------------------------------------------

public static Calendar convertDateTime(byte hourByte, byte minuteByte, char date) {
   if (date==REPEAT_TYPE_NO_END_DATE) return MAXIMUM_DATE;

   int year=(date&YEAR_MASK)>>YEAR_ROTATE;
   int month=(date&MONTH_MASK)>>MONTH_ROTATE;
   int day=(date&DAY_MASK)>>DAY_ROTATE;
   int hour=(hourByte==NO_TIME)?0:UnsignedByte.intValue(hourByte);
   int minute=(minuteByte==NO_TIME)?0:UnsignedByte.intValue(minuteByte);

   return new GregorianCalendar(year+1904, month-1, day, hour, minute);
} // end-method

// --------------------------------------------------------------------------

/** This method will figure out the next entry if this is a repeating entry.
  * If this is not a repeating entry, or if there are no further entries,
  * this method will return null.
  * @return a Calendar object containing the next entry.
  */
public DateBookRecordEntry calculateNextEntry() {
   if (!isRepeating() || this.equals(repeatEndDate)) return null;

   // Create a new DateBookRecordEntry that is a duplicate of this one
   DateBookRecordEntry ret=new DateBookRecordEntry(this);

   do {
      // Find out how we need to modify it
      switch (repeatType) {
      case REPEAT_TYPE_NONE:
         // No repeating of this record, so don't :).
         return null;
      case REPEAT_TYPE_DAILY:
         // This record repeats on a daily basis.
         ret.startTime.add(Calendar.DAY_OF_MONTH, repeatFrequency);
         ret.endTime.add(Calendar.DAY_OF_MONTH, repeatFrequency);
         if (ret.alarmTime!=null) ret.alarmTime.add(Calendar.DAY_OF_MONTH, repeatFrequency);
         break;
      case REPEAT_TYPE_WEEKLY:
         // This record repeats on a weekly basis
         ret.startTime.add(Calendar.DAY_OF_MONTH, repeatFrequency*7);
         ret.endTime.add(Calendar.DAY_OF_MONTH, repeatFrequency*7);
         if (ret.alarmTime!=null) ret.alarmTime.add(Calendar.DAY_OF_MONTH, repeatFrequency*7);
         break;
      case REPEAT_TYPE_MONTHLY_BY_DAY_OF_WEEK:
         ret.startTime.add(Calendar.MONTH, repeatFrequency);
         ret.startTime.set(Calendar.WEEK_OF_MONTH, startTime.get(Calendar.WEEK_OF_MONTH));
         ret.startTime.set(Calendar.DAY_OF_WEEK, startTime.get(Calendar.DAY_OF_WEEK));

         ret.endTime.add(Calendar.MONTH, repeatFrequency);
         ret.endTime.set(Calendar.WEEK_OF_MONTH, endTime.get(Calendar.WEEK_OF_MONTH));
         ret.endTime.set(Calendar.DAY_OF_WEEK, endTime.get(Calendar.DAY_OF_WEEK));

         if (ret.alarmTime!=null) ret.alarmTime.add(Calendar.MONTH, repeatFrequency);
         if (ret.alarmTime!=null) ret.alarmTime.set(Calendar.WEEK_OF_MONTH, alarmTime.get(Calendar.WEEK_OF_MONTH));
         if (ret.alarmTime!=null) ret.alarmTime.set(Calendar.DAY_OF_WEEK, alarmTime.get(Calendar.DAY_OF_WEEK));
         break;
      case REPEAT_TYPE_MONTHLY_BY_DAY_OF_MONTH:
         ret.startTime.add(Calendar.MONTH, repeatFrequency);
         ret.endTime.add(Calendar.MONTH, repeatFrequency);
         if (ret.alarmTime!=null) ret.alarmTime.add(Calendar.MONTH, repeatFrequency);
         break;
      case REPEAT_TYPE_YEARLY:
         ret.startTime.add(Calendar.YEAR, repeatFrequency);
         ret.endTime.add(Calendar.YEAR, repeatFrequency);
         if (ret.alarmTime!=null) ret.alarmTime.add(Calendar.YEAR, repeatFrequency);
         break;
      default:
        break;
      } /* endswitch */
   } while (isExceptionEntry(ret.startTime)); /* enddo */

   if (ret.startTime.after(repeatEndDate)) return null;
   else return ret;
} // end-method

// --------------------------------------------------------------------------

/** This method checks to see if the specified Calendar object is an exception.
  * @param date the Calendar object to test.
  * @return <b>true</b> if this entry is in the exception list, <b>false</b> otherwise.
  */
protected boolean isExceptionEntry(Calendar date) {
   if (exceptionArray==null) return false;

   for (int i=0;i<exceptionArray.size();i++) {
      // Exception entries only have YYYY/MM/DD info in them
      if (((Calendar)exceptionArray.elementAt(i)).get(Calendar.YEAR)==date.get(Calendar.YEAR) &&
          ((Calendar)exceptionArray.elementAt(i)).get(Calendar.MONTH)==date.get(Calendar.MONTH) &&
          ((Calendar)exceptionArray.elementAt(i)).get(Calendar.DAY_OF_MONTH)==date.get(Calendar.DAY_OF_MONTH)) return true;
   } /* endfor */

   return false;
} // end-method

// --------------------------------------------------------------------------

public void addExceptionEntry(Calendar date) {
    if (exceptionArray == null) {
        exceptionArray = new Vector(1,1);
    }
   exceptionArray.addElement(date);
} // end-method

// --------------------------------------------------------------------------

public void addExceptionEntry(char date) {
   addExceptionEntry(convertDateTime((byte)0, (byte)0, date));
} // end-method

// --------------------------------------------------------------------------

public Calendar getExceptionEntry(int i) {
   return (Calendar)exceptionArray.elementAt(i);
} // end-method

// --------------------------------------------------------------------------

public int getExceptionEntryCount() {
    int count = 0;
    if (exceptionArray != null) {
        count = exceptionArray.size();
    }
   return count;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   StringBuffer sb=new StringBuffer();
   int i;

   sb.append(rb.getString("StartDate"));
   for(i=0;i<20-rb.getString("StartDate").length();i++) sb.append(' ');   
   sb.append(startTime.getTime().toString());
   sb.append('\n');   

   sb.append(rb.getString("EndDate"));
   for(i=0;i<20-rb.getString("EndDate").length();i++) sb.append(' ');   
   sb.append(endTime.getTime().toString());
   sb.append('\n');   

   if (hasAlarmSet() && alarmTime!=null) {
      sb.append(rb.getString("AlarmTime"));
      for(i=0;i<20-rb.getString("AlarmTime").length();i++) sb.append(' ');   
      sb.append(alarmTime.getTime().toString());
      sb.append('\n');   
   } /* endif */

   if (isRepeating()) sb.append(rb.getString("RepeatingEntry"));
   sb.append('\n');   

   return sb.toString();
}

 // end-method

// --------------------------------------------------------------------------

public static byte[] getDateBytesFromCalendar(Calendar c) {
   byte[] ret = new byte[4];
   int i=0;

   // Add in the time
   ret[i++]=(byte)c.get(Calendar.HOUR);
   ret[i++]=(byte)c.get(Calendar.MINUTE);

   // Calculate and add in the date
   char date='\0';
   date|=(char)(c.get(Calendar.YEAR)<<YEAR_ROTATE);
   date|=(char)(c.get(Calendar.MONTH)<<MONTH_ROTATE);
   date|=(char)(c.get(Calendar.DAY_OF_MONTH)<<DAY_ROTATE);

   ret[i++]=(byte)((date&0xFF00)>>8);
   ret[i++]=(byte)(date&0x00FF);

   return ret;
} // end-method

// ==========================================================================

} // end-class
