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
// $Id: vDuration.java,v 1.2 2004/09/03 23:24:00 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon;

import java.util.GregorianCalendar;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vObject;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vProperty;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.vFoldedFile;

/** Utility class for vCalendar date/time periods.
 *
 * @author  dingodave
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/09/03 23:24:00 $.
 * @version $Revision: 1.2 $
 */
public class vPeriod extends vProperty {
   private boolean explicit = false;
   
   private vDuration duration = null;
   private vDate startDate = null;
   private vDate endDate = null;
   
   /** Creates a new instance of vDuration */
   public vPeriod() {
      super();
   } // end-constructor
   
   /** Creates a new instance of vPeriod from a String instance 
    * @param str a String instance to be parsed.
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vPeriod(String str) throws java.text.ParseException {
      this();
      parse(str);
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vProperty
    * @param file a vFoldedFile instance.
    * @param lineno the line number to start the property from.
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vPeriod(vFoldedFile file, Integer lineno) throws java.text.ParseException {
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
   } //end-method
   
// --------------------------------------------------------------------------
    
   /** Parse a String instance into a vPeriod format.
    *  The format can either be an explicit start/end datetime pair, or an implicit
    *  start datetime/duration pair.
    * @param str a String instance to be parsed
    * @throws ParseException in case of String parsing not containing valid content.
    */
   protected vObject parse(String str) throws java.text.ParseException {
      StringBuffer buffer = new StringBuffer();
      int pos = 0;
      boolean isPeriod = false;
      boolean time_val = false;

      if (str == null) {
         throw(new java.text.ParseException("Invalid vPeriod format (null string)", 0));
      }

      int startindex = -1;
      if (str.indexOf("/") > -1) {
         startindex = str.indexOf("/");
         String startstr = str.substring(0, startindex);
         setStartDate(new vDate(startstr));
      }
      
      char indicator = str.charAt(startindex + 1);
      if (indicator == '-' || indicator == '+') {
         indicator = str.charAt(startindex + 2);
      }
      setExplicit(indicator != 'P' ? true : false);
      String endstr = str.substring(startindex + 1);

      if (isExplicit()) {
         setEndDate(new vDate(endstr));
      }
      else {
         setDuration(new vDuration(endstr));
      }
      
      return this;
   } //end-method

// --------------------------------------------------------------------------

   /** Create String containing formatted version of vvDate for iCalendar output.
    * @return Value of formatted vDate String
    */
   public String format() {
      String tmpstr = new String();

      if (getName() != null) {
         tmpstr = super.format();
      }
      
      tmpstr += getStartDate().format();
      tmpstr += "/";
      tmpstr += (isExplicit() ? getEndDate().format() : getDuration().format());
      return tmpstr;
   }
   
// --------------------------------------------------------------------------
    
   /** Return a String represenation of this class.
    * @return String represenation of this instantiation.
    */
   public String toString() {
      String tmpstr = new String();
      tmpstr += "Start DateTime: " + getStartDate().toString();
      tmpstr += " / ";
      tmpstr += (isExplicit() ? "End DateTime: " + getEndDate().toString() : 
                                "Duration: " + getDuration().toString());
      return tmpstr;
   }
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property duration.
    * @return Value of property duration.
    */
   public org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDuration getDuration() {
      return duration;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property duration.
    * @param duration New value of property duration.
    */
   public void setDuration(org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDuration duration) {
      this.duration = duration;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property explicit.
    * @return Value of property explicit.
    */
   public boolean isExplicit() {
      return explicit;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property explicit.
    * @param explicit New value of property explicit.
    */
   public void setExplicit(boolean explicit) {
      this.explicit = explicit;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property startDate.
    * @return Value of property startDate.
    */
   public org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDate getStartDate() {
      return startDate;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property startDate.
    * @param startDate New value of property startDate.
    */
   public void setStartDate(org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDate startDate) {
      this.startDate = startDate;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Getter for property endDate.
    * @return Value of property endDate.
    */
   public org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDate getEndDate() {
      if (endDate == null) {
         endDate = convertToExplicit().getEndDate();
      }
      return endDate;
   } //end-method
   
// --------------------------------------------------------------------------
    
   /**
    * Setter for property endDate.
    * @param endDate New value of property endDate.
    */
   public void setEndDate(org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDate endDate) {
      this.endDate = endDate;
   } //end-method
   
// --------------------------------------------------------------------------

   /** Convert start date plus duration into explicit end date.
    * @return Value of start date plus the duration in vDuration format.
    */
   public vPeriod convertToExplicit() {
      GregorianCalendar cal = (GregorianCalendar)getStartDate().getCal().clone();
      vPeriod newdur = this;
      int multiplier = (getDuration().isBefore() ? -1 : 1);
      
      if (!this.isExplicit()) {
         cal.add(GregorianCalendar.YEAR, getDuration().getYears() * multiplier);
         cal.add(GregorianCalendar.MONTH, getDuration().getMonths() * multiplier);
         cal.add(GregorianCalendar.DAY_OF_MONTH, getDuration().getDays() * multiplier);
         cal.add(GregorianCalendar.HOUR_OF_DAY, getDuration().getHours() * multiplier);
         cal.add(GregorianCalendar.MINUTE, getDuration().getMinutes() * multiplier);
         cal.add(GregorianCalendar.SECOND, getDuration().getSeconds() * multiplier);

         vDate tmpdate = new vDate();
         tmpdate.setCal(cal);
         newdur = new vPeriod();
         newdur.setStartDate(this.getStartDate());
         newdur.setEndDate(tmpdate);
         newdur.setExplicit(true);
      }
      
      return newdur;
   } //end-method
   
// ==========================================================================

    public static void main(String args[]) {
      try {
         vPeriod vperiod = new vPeriod("20040831T1230Z/P4Y08M13DT12H03M30S");
         System.out.println("****Implicit****");
         System.out.println("vPeriod: " + vperiod);
         System.out.println("format(): " + vperiod.format());
         System.out.println("toString(): " + vperiod.toString());
         vperiod = new vPeriod("20040831T1230/20040930T1230");
         System.out.println("****Explicit****");
         System.out.println("vPeriod: " + vperiod);
         System.out.println("format(): " + vperiod.format());
         System.out.println("toString(): " + vperiod.toString());
         System.out.println("****Convert to Explicit****");
         vperiod = new vPeriod("20040831T1230Z/P4Y08M13DT12H03M30S");
         System.out.println("vPeriod: " + vperiod);
         vPeriod tmp = vperiod.convertToExplicit();
         System.out.println("format(): " + tmp.format());
         System.out.println("toString(): " + tmp.toString());
      }
      catch (java.text.ParseException exc) {
         exc.printStackTrace(System.out);
      }
    }
    
}
