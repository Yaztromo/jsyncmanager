// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: vPeriod.java,v 1.2 2004/09/03 05:35:07 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

/** Utility class for iCalendar date/time durations.
 *
 * @author  dingodave
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/09/03 05:35:07 $.
 * @version $Revision: 1.2 $
 */
public class vDuration extends vProperty {
   int years = 0;
   int months = 0;
   int weeks = 0;
   int days = 0;
   int hours = 0;
   int minutes = 0;
   int seconds = 0;
   boolean before = false;
   
   // ==========================================================================
   
   /** Creates a new instance of vDuration
    */
   public vDuration() {
      super();
   } // end-constructor
   
   /** Creates a new instance of vDuration from a String instance
    * @param str a String instance to be parsed.
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vDuration(String str) throws java.text.ParseException {
      this();
      parse(str);
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Creates a new instance of vProperty
    * @param file a vFoldedFile instance.
    * @param lineno the line number to start the property from.
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vDuration(vFoldedFile file, Integer lineno) throws java.text.ParseException {
      this();
      parse(file, lineno.intValue());
   } // end-constructor
   
   // ==========================================================================
   
   /**
    * Parses a String for vDate values and parameters.
    * @param file a vFoldedFile instance.
    * @param tmplineno the line number to start the parse from.
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public void parse(vFoldedFile file, int lineno) throws java.text.ParseException {
      super.parse(file, lineno);
      
      String periodstr = (String)getValue();
      parse(periodstr);
   }
   
   // --------------------------------------------------------------------------
   
   /** Parse a String instance into a vDuration format
    * @param str a String instance to be parsed
    * @throws ParseException in case of String parsing not containing valid content.
    */
   protected vObject parse(String str) throws java.text.ParseException {
      StringBuffer buffer = new StringBuffer();
      int pos = 0;
      boolean isPeriod = false;
      boolean time_val = false;
      
      if (str == null) {
         throw(new java.text.ParseException("Invalid vDuration format (null string)", 0));
      }
      
      while (pos < str.length() && str.charAt(pos) != ';') {
         char tmpch = (char)(str.charAt(pos));
         
         if (Character.isDigit(tmpch) && isPeriod) {
            buffer.append(tmpch);
         }
         else {
            try {
               switch (tmpch) {
                  case '-':
                     before = true;
                     break;
                  case 'P':
                     if (!isPeriod) {
                        isPeriod = true;
                     }
                     else {
                        throw(new java.text.ParseException("Invalid vDuration format", pos));
                     }
                     break;
                  case 'T': {
                     time_val = true;
                     if (buffer.length() > 0 || !isPeriod) {
                        throw(new java.text.ParseException("Invalid vDuration format", pos));
                     }
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'Y': {
                     if (!isPeriod) {
                        throw(new java.text.ParseException("Invalid vDuration format", pos));
                     }
                     setYears(new String(buffer));
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'M': {
                     if (!isPeriod) {
                        throw(new java.text.ParseException("Invalid vDuration format", pos));
                     }
                     if (time_val) {
                        setMinutes(new String(buffer));
                     }
                     else {
                        setMonths(new String(buffer));
                     }
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'W': {
                     if (!isPeriod) {
                        throw(new java.text.ParseException("Invalid vDuration format", pos));
                     }
                     setWeeks(new String(buffer));
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'D': {
                     if (!isPeriod) {
                        throw(new java.text.ParseException("Invalid vDuration format", pos));
                     }
                     setDays(new String(buffer));
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'H': {
                     if (!isPeriod) {
                        throw(new java.text.ParseException("Invalid vDuration format", pos));
                     }
                     setHours(new String(buffer));
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'S': {
                     if (!isPeriod) {
                        throw(new java.text.ParseException("Invalid vDuration format", pos));
                     }
                     setSeconds(new String(buffer));
                     buffer = new StringBuffer();
                     break;
                  }
                  default: {
                     throw(new java.text.ParseException("Invalid character in parameter string", pos));
                  }
               }
            }
            catch (NumberFormatException exc) {
               java.text.ParseException exc2 = new java.text.ParseException("Invalid vDuration format", pos);
               exc2.initCause(exc);
               throw(exc2);
            }
         }
         pos++;
      }
      
      return this;
   }
   
   // --------------------------------------------------------------------------
   
   /** Checks length of numeric value for validation.
    * @param buffer Stringbuffer from <code>vDuration(StringBuffer)</code>.
    */
   private int checkBuffer(String buffer) throws java.lang.NumberFormatException {
      int result = -1;
      
      if (buffer.length() > 0 && Integer.parseInt(buffer) > 0) {
         result = Integer.parseInt(buffer);
      }
      
      return result;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property days.
    * @return Value of property days.
    */
   public int getDays() {
      return days;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property days.
    * @param days New value of property days.
    */
   public void setDays(int days) {
      this.days = days;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property days.
    * @param days New String value of property days.
    */
   public void setDays(String days) {
      this.days = checkBuffer(days);
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property hours.
    * @return Value of property hours.
    */
   public int getHours() {
      return hours;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property hours.
    * @param hours New value of property hours.
    */
   public void setHours(int hours) {
      this.hours = hours;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property hours.
    * @param hours New String value of property hours.
    */
   public void setHours(String hours) {
      this.hours = checkBuffer(hours);
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property minutes.
    * @return Value of property minutes.
    */
   public int getMinutes() {
      return minutes;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property minutes.
    * @param minutes New value of property minutes.
    */
   public void setMinutes(int minutes) {
      this.minutes = minutes;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property minutes.
    * @param minutes New String value of property minutes.
    */
   public void setMinutes(String minutes) {
      this.minutes = checkBuffer(minutes);
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property months.
    * @return Value of property months.
    */
   public int getMonths() {
      return months;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property months.
    * @param months New value of property months.
    */
   public void setMonths(int months) {
      this.months = months;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property months.
    * @param months New String value of property months.
    */
   public void setMonths(String months) {
      this.months = checkBuffer(months);
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property seconds.
    * @return Value of property seconds.
    */
   public int getSeconds() {
      return seconds;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property seconds.
    * @param seconds New value of property seconds.
    */
   public void setSeconds(int seconds) {
      this.seconds = seconds;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property seconds.
    * @param seconds New String value of property seconds.
    */
   public void setSeconds(String seconds) {
      this.seconds = checkBuffer(seconds);
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property weeks.
    * @return Value of property weeks.
    */
   public int getWeeks() {
      return weeks;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property weeks.
    * @param weeks New value of property weeks.
    */
   public void setWeeks(int weeks) {
      this.weeks = weeks;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property weeks.
    * @param weeks New String value of property weeks.
    */
   public void setWeeks(String weeks) {
      this.weeks = checkBuffer(weeks);
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property years.
    * @return Value of property years.
    */
   public int getYears() {
      return years;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property years.
    * @param years New value of property years.
    */
   public void setYears(int years) {
      this.years = years;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property years.
    * @param years New String value of property years.
    */
   public void setYears(String years) {
      this.years = checkBuffer(years);
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Getter for property before.
    * @return Value of property before.
    */
   public boolean isBefore() {
      return before;
   }
   
   // --------------------------------------------------------------------------
   
   /**
    * Setter for property before.
    * @param before New value of property before.
    */
   public void setBefore(boolean before) {
      this.before = before;
   }
   
   // --------------------------------------------------------------------------
   
   /** Create String containing formatted version of vvDate for iCalendar output.
    * @return Value of formatted vDate String
    */
   public String format() {
      String tmpstr = new String();
      
      if (before) {
         tmpstr += "-";
      }
      
      if (getName() != null) {
         tmpstr += super.format();
      }
      
      tmpstr += "P";
      
      boolean time_val = false;
      if (years > 0) {
         tmpstr += getYears() + "Y";
      }
      if (months > 0) {
         tmpstr += getMonths() + "M";
      }
      if (weeks > 0) {
         tmpstr += getWeeks() + "W";
      }
      if (days > 0) {
         tmpstr += getDays() + "D";
      }
      if (hours > 0) {
         tmpstr += (time_val ? "" : "T") + getHours() + "H";
         time_val = true;
      }
      if (minutes > 0) {
         tmpstr += (time_val ? "" : "T") + getMinutes() + "M";
         time_val = true;
      }
      if (seconds > 0) {
         tmpstr += (time_val ? "" : "T") + getSeconds() + "S";
         time_val = true;
      }
      
      return tmpstr.trim();
   }
   
   // --------------------------------------------------------------------------
   
   /** Return a String represenation of this class.
    * @return String represenation of this instantiation.
    */
   public String toString() {
      String tmpstr = new String();
      boolean time_val = false;
      
      if (years > 0) {
         tmpstr += getYears() + " Years ";
      }
      if (months > 0) {
         tmpstr += getMonths() + " Months ";
      }
      if (weeks > 0) {
         tmpstr += getWeeks() + " Weeks ";
      }
      if (days > 0) {
         tmpstr += getDays() + " Days ";
      }
      if (hours > 0) {
         tmpstr += getHours() + " Hours ";
      }
      if (minutes > 0) {
         tmpstr += getMinutes() + " Minutes ";
      }
      if (seconds > 0) {
         tmpstr += getSeconds() + " Seconds";
      }
      if (before && tmpstr.length() > 0) {
         tmpstr = tmpstr.trim() + " Before Start";
      }
      return tmpstr.trim();
   }
   
   // ==========================================================================
   
   public static void main(String args[]) {
      try {
         vDuration vperiod = new vDuration("P4Y08M13DT12H03M30S");
         System.out.println("vDuration: " + vperiod);
         System.out.println("format(): " + vperiod.format());
         System.out.println("toString(): " + vperiod.toString());
         vperiod = new vDuration("-P4Y08M13D");
         System.out.println("vDuration: " + vperiod);
         System.out.println("format(): " + vperiod.format());
         System.out.println("toString(): " + vperiod.toString());
      }
      catch (java.text.ParseException exc) {
         exc.printStackTrace(System.out);
      }
   }
   
   // ==========================================================================
   
}
