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
// $Id: vObject.java,v 1.1 2004/06/11 18:53:35 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.vTypes.vCommon;

/** Utility class for vCalendar date/time periods.
 *
 * @author  dingodave
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
 * @version $Revision: 3.0001 $
 */
class vPeriod extends vProperty {
   int years = 0;
   int months = 0;
   int weeks = 0;
   int days = 0;
   int hours = 0;
   int minutes = 0;
   int seconds = 0;
   
   /** Creates a new instance of vPeriod */
   public vPeriod(String str) throws java.text.ParseException {
      super();
      parse(str);
   }
   
   protected void parse(String str) throws java.text.ParseException {
      StringBuffer buffer = new StringBuffer(str);
      int pos = 0;

      if (str == null) {
         throw(new java.text.ParseException("Invalid vPeriod format (null string)", 0));
      }
      
      while (pos < str.length() && str.charAt(pos) != ';') {
         char tmpch = (char)(str.charAt(pos));
         boolean time_val = false;

         if (Character.isDigit(tmpch)) {
            buffer.append(tmpch);
         }
         else {
            try {
               switch (tmpch) {
                  case ';':
                  {
                     continue;
                  }
                  case 'T':
                  {
                     time_val = true;
                     pos++;
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'Y':
                  {
                     setYears(new String(buffer));
                     pos++;
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'M':
                  {
                     if (time_val) {
                        setMinutes(new String(buffer));
                     }
                     else {
                        setYears(new String(buffer));
                     }
                     pos++;
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'W':
                  {
                     setWeeks(new String(buffer));
                     pos++;
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'D':
                  {
                     setYears(new String(buffer));
                     pos++;
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'H':
                  {
                     setYears(new String(buffer));
                     pos++;
                     buffer = new StringBuffer();
                     break;
                  }
                  case 'S':
                  {
                     setYears(new String(buffer));
                     pos++;
                     buffer = new StringBuffer();
                     break;
                  }
                  default:
                  {
                     throw(new java.text.ParseException("Invalid character in parameter string", pos));
                  }
               }
            }
            catch (NumberFormatException exc) {
               java.text.ParseException exc2 = new java.text.ParseException("Invalid vPeriod format", pos);
               exc2.initCause(exc);
               throw(exc2);
            }
         }
         pos++;
      }
   }

   /** Checks length of numeric value for validation.
    * @param buffer Stringbuffer from <code>vPeriod(StringBuffer)</code>.
    */
   private int checkBuffer(String buffer) throws java.lang.NumberFormatException {
      int result = -1;
      
      if (buffer.length() > 0 && Integer.parseInt(buffer) > 0) {
         result = Integer.parseInt(buffer);
      }
      
      return result;
   }
   
   /**
    * Getter for property days.
    * @return Value of property days.
    */
   public int getDays() {
      return days;
   }
   
   /**
    * Setter for property days.
    * @param days New value of property days.
    */
   public void setDays(int days) {
      this.days = days;
   }
   
   /**
    * Setter for property days.
    * @param days New String value of property days.
    */
   public void setDays(String days) {
      this.days = checkBuffer(days);
   }
   
   /**
    * Getter for property hours.
    * @return Value of property hours.
    */
   public int getHours() {
      return hours;
   }
   
   /**
    * Setter for property hours.
    * @param hours New value of property hours.
    */
   public void setHours(int hours) {
      this.hours = hours;
   }
   
   /**
    * Setter for property hours.
    * @param hours New String value of property hours.
    */
   public void setHours(String hours) {
      this.hours = checkBuffer(hours);
   }
   
   /**
    * Getter for property minutes.
    * @return Value of property minutes.
    */
   public int getMinutes() {
      return minutes;
   }
   
   /**
    * Setter for property minutes.
    * @param minutes New value of property minutes.
    */
   public void setMinutes(int minutes) {
      this.minutes = minutes;
   }
   
   /**
    * Setter for property minutes.
    * @param minutes New String value of property minutes.
    */
   public void setMinutes(String minutes) {
      this.minutes = checkBuffer(minutes);
   }
   
   /**
    * Getter for property months.
    * @return Value of property months.
    */
   public int getMonths() {
      return months;
   }
   
   /**
    * Setter for property months.
    * @param months New value of property months.
    */
   public void setMonths(int months) {
      this.months = months;
   }
   
   /**
    * Setter for property months.
    * @param months New String value of property months.
    */
   public void setMonths(String months) {
      this.months = checkBuffer(months);
   }
   
   /**
    * Getter for property seconds.
    * @return Value of property seconds.
    */
   public int getSeconds() {
      return seconds;
   }
   
   /**
    * Setter for property seconds.
    * @param seconds New value of property seconds.
    */
   public void setSeconds(int seconds) {
      this.seconds = seconds;
   }
   
   /**
    * Setter for property seconds.
    * @param seconds New String value of property seconds.
    */
   public void setSeconds(String seconds) {
      this.seconds = checkBuffer(seconds);
   }
   
   /**
    * Getter for property weeks.
    * @return Value of property weeks.
    */
   public int getWeeks() {
      return weeks;
   }
   
   /**
    * Setter for property weeks.
    * @param weeks New value of property weeks.
    */
   public void setWeeks(int weeks) {
      this.weeks = weeks;
   }
   
   /**
    * Setter for property weeks.
    * @param weeks New String value of property weeks.
    */
   public void setWeeks(String weeks) {
      this.weeks = checkBuffer(weeks);
   }
   
   /**
    * Getter for property years.
    * @return Value of property years.
    */
   public int getYears() {
      return years;
   }
   
   /**
    * Setter for property years.
    * @param years New value of property years.
    */
   public void setYears(int years) {
      this.years = years;
   }
   
   /**
    * Setter for property years.
    * @param years New String value of property years.
    */
   public void setYears(String years) {
      this.years = checkBuffer(years);
   }
   
   /** Return a String represenation of this class.
    * @return String represenation of this instantiation.
    */
   public String toString() {
      String tmpstr = "P";
      boolean time_val = false;
      if (years > 0) {
         tmpstr += years + "Y";
      }
      if (months > 0) {
         tmpstr += months + "M";
      }
      if (weeks > 0) {
         tmpstr += weeks + "W";
      }
      if (days > 0) {
         tmpstr += days + "D";
      }
      if (hours > 0) {
         time_val = true;
         tmpstr += (time_val ? "T" : "") + hours + "H";
      }
      if (minutes > 0) {
         tmpstr += (time_val ? "T" : "") + minutes + "M";
      }
      if (seconds > 0) {
         tmpstr += (time_val ? "T" : "") + seconds + "S";
      }
      
      return tmpstr;
   }
}
