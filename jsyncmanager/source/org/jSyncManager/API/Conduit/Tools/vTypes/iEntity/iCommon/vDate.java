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
// $Id: vDate.java,v 1.11 2004/11/09 06:44:32 dingodave Exp $
// --------------------------------------------------------------------------
package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon;

import java.text.DateFormat;
import java.util.GregorianCalendar;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

// ==========================================================================
    
/**
 * vDate specification implementation for the DateBookRecord API class.
 *
 * @see org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/11/09 06:44:32 $.
 * @version $Revision: 1.11 $
 */
public class vDate extends vProperty {
   private GregorianCalendar cal = null;
   private boolean timeset = false;
   private boolean gmt = false;
   
// ==========================================================================

   /** Creates a new instance of vProperty
    */
   public vDate() {
      super();
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /** Creates a new instance of vDate */
   public vDate(String datestr) throws vParseException {
      this();
      parse(datestr);
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vProperty
    * @param file a vFoldedFile instance.
    * @throws vParseException in case of String parsing not containing valid content.
    */
   public vDate(vFoldedFile file) throws vParseException {
      this();
      parse(file);
   } // end-constructor

// ==========================================================================

   /**
    * Parses a String for vDate values and parameters.
    * @param file a vFoldedFile instance.
    * @throws vParseException in case of String parsing not containing valid content.
    */   
   public void parse(vFoldedFile file) throws vParseException {
      int pos = 0;
      int value = 0;
      
      super.parse(file);

      String datestr = (String)getValue();
      parse(datestr);
   }
   
// --------------------------------------------------------------------------

   /**
    * Parses a String for vDate values and parameters.
    * @param datestr Date String instance to parse.
    * @throws vParseException in case of String parsing not containing valid content.
    */   
   public void parse(String datestr) throws vParseException {
      int pos = 0;
      int value = 0;

      getCal().set(getCal().YEAR, Integer.parseInt(datestr.substring(pos, 4)));
      pos += 4;
      value = Integer.parseInt(datestr.substring(pos, pos + 2));
      getCal().set(getCal().MONTH, value-1);
      pos += 2;
      value = Integer.parseInt(datestr.substring(pos, pos + 2));
      getCal().set(getCal().DAY_OF_MONTH, value);
      pos += 2;
      if (datestr.length() > pos && datestr.charAt(pos) == 'T') {
         if (this.getParam("VALUE") != null && this.getParam("VALUE").equals("DATE")) {
            throw(new vParseException(this.getName(), 3));
         }
         timeset = true;
         pos++;
         getCal().set(getCal().HOUR_OF_DAY, Integer.parseInt(datestr.substring(pos, pos + 2)));
         pos += 2;
         getCal().set(getCal().MINUTE, Integer.parseInt(datestr.substring(pos, pos + 2)));
         pos += 2;
         if (datestr.length() > pos+1) {
            getCal().set(getCal().SECOND, Integer.parseInt(datestr.substring(pos, pos + 2)));
            pos += 2;
            char ch = datestr.charAt(datestr.length()-1);
            if (datestr.length() > pos && ch == 'Z') {
               getCal().setTimeZone(java.util.TimeZone.getTimeZone("GMT"));
               setGmt(true);
               pos++;
            }
         }
         else {
            if (datestr.length() > pos && datestr.substring(pos).charAt(0) == 'Z') {
               getCal().set(getCal().SECOND, 0);
               pos += 1;
               setGmt(true);
            }
         }
      } else {
         if (datestr.length()==pos) {
            // If we get here, we have a date only, and no time.  Set the time to 00:00.00
            getCal().set(getCal().HOUR_OF_DAY, 0);
            getCal().set(getCal().MINUTE, 0);
            getCal().set(getCal().SECOND, 0);
         } else {
            if (this.getParam("VALUE") != null && this.getParam("VALUE").equals("DATE-TIME")) {
               throw(new vParseException(this.getName(), 3));
            } // end-if
         } // end-if
      } // end-if
   } // end-method
   
// --------------------------------------------------------------------------

   /** Create String containing formatted version of vDate for iCalendar output.
    * @return Value of formatted vDate String
    */
   public String format() {
      String tmpstr = new String();

      if (getName() != null) {
         tmpstr = getName() + ":";
      }
      
      tmpstr += getCal().get(getCal().YEAR);
      tmpstr += ((getCal().get(getCal().MONTH) + 1) < 10 ? "0" : "") + (getCal().get(getCal().MONTH) + 1);
      tmpstr += (getCal().get(getCal().DAY_OF_MONTH) < 10 ? "0" : "") + getCal().get(getCal().DAY_OF_MONTH);
      if (timeset) {
         tmpstr += "T";
         tmpstr += (getCal().get(GregorianCalendar.HOUR_OF_DAY) < 10 ? "0" : "") + getCal().get(GregorianCalendar.HOUR_OF_DAY);
         tmpstr += (getCal().get(GregorianCalendar.MINUTE) < 10 ? "0" : "") + getCal().get(GregorianCalendar.MINUTE);
         tmpstr += (getCal().get(GregorianCalendar.SECOND) < 10 ? "0" : "") + getCal().get(GregorianCalendar.SECOND);
         if (isGmt()) {
            getCal().setTimeZone(java.util.TimeZone.getTimeZone("GMT"));
            tmpstr += "Z";
         }
      }
      
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------

   /** Return a String represenation of this class.
    * @return String represenation of this instantiation.
    */
   public String toString() {
      String tmpstr = this.getName() + ": ";

      DateFormat fmt = DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.LONG);
      
      if (this.isGmt()) {
         fmt.setTimeZone(java.util.TimeZone.getTimeZone("GMT"));
      }

      tmpstr += fmt.format(getCal().getTime());
      
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------

   /** Return a String represenation of this class.
    *
    * @param datefmt Date format from java.text.DateFormat.
    * @param timefmt Time format from java.text.DateFormat.
    * @see java.text.DateFormat#getDateTimeInstance
    * @return String represenation of this instantiation.
    */
   public String toString(int datefmt, int timefmt) {
      String tmpstr = new String();

      tmpstr += this.getName() + ":";
      
      DateFormat fmt = DateFormat.getDateTimeInstance(datefmt, timefmt);
      
      if (this.isGmt()) {
         fmt.setTimeZone(java.util.TimeZone.getTimeZone("GMT"));
      }

      tmpstr = fmt.format(getCal().getTime());
      
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------

    /**
     * Getter for property getCal().
     * @return Value of property getCal().
     */
    public java.util.GregorianCalendar getCal() {
       if (cal == null) {
          cal = new GregorianCalendar();
       }
       return cal;
    } //end-method
    
// --------------------------------------------------------------------------

    /**
     * Setter for property getCal().
     * @param cal New value of property getCal().
     */
    public void setCal(java.util.GregorianCalendar cal) {
       this.cal = cal;
       if (cal.get(GregorianCalendar.HOUR) > 0 ||
           cal.get(GregorianCalendar.MINUTE) > 0 ||
           cal.get(GregorianCalendar.SECOND) > 0) {
              this.setTimeset(true);
       }
       if (cal.getTimeZone().getID().toUpperCase().equals("GMT")) {
          this.setGmt(true);
       }
    } //end-method
    
// --------------------------------------------------------------------------

    /**
     * Getter for property timeset.
     * @return Value of property timeset.
     */
    public boolean isTimeset() {
       return timeset;
    } //end-method
    
// --------------------------------------------------------------------------

    /**
     * Setter for property timeset.
     * @param timeset New value of property timeset.
     */
    public void setTimeset(boolean timeset) {
       this.timeset = timeset;
    } //end-method
    
// --------------------------------------------------------------------------

    /**
     * Getter for property gmt.
     * @return Value of property gmt.
     */
    public boolean isGmt() {
       return gmt;
    } //end-method
    
// --------------------------------------------------------------------------

    /**
     * Setter for property gmt.
     * @param gmt New value of property gmt.
     */
    public void setGmt(boolean gmt) {
       this.gmt = gmt;
    } //end-method
    
// ==========================================================================
    
    public static void main(String args[]) {
      GregorianCalendar cal = new GregorianCalendar();
      String tmpstr = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(cal.getTime());
      System.out.println("Current Date/time: " + tmpstr);
      try {
         vDate vdate = new vDate("20040813T120330");
         System.out.println("toString(): " + vdate);
         System.out.println("toString(SHORT, SHORT): " + vdate.toString(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT));
         System.out.println("toString(LONG, LONG): " + vdate.toString(java.text.DateFormat.LONG, java.text.DateFormat.LONG));
         System.out.println("format(): " + vdate.format());
         System.out.println("****GMT****");
         vdate = new vDate("20040813T090330Z");
         System.out.println("toString(): " + vdate);
         System.out.println("toString(SHORT, SHORT): " + vdate.toString(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT));
         System.out.println("toString(LONG, LONG): " + vdate.toString(java.text.DateFormat.LONG, java.text.DateFormat.LONG));
         System.out.println("format(): " + vdate.format());
      }
      catch (vParseException exc) {
         exc.printStackTrace(System.out);
      }
    }
    
// ==========================================================================
    
}
