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
// $Id: vName.java,v 1.3 2004/08/07 06:01:32 dingodave Exp $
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
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/08/07 06:01:32 $.
 * @version $Revision: 1.3 $
 */
public class vDate extends vProperty {
   private GregorianCalendar cal = null;
   private boolean timeset = false;
   
// ==========================================================================

   /** Creates a new instance of vProperty
    */
   public vDate() {
      super();
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /** Creates a new instance of vDate */
   public vDate(String datestr) throws java.text.ParseException {
      this();
      parse(datestr);
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vProperty
    * @param file a vFoldedFile instance.
    * @param lineno the line number to start the property from.
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vDate(vFoldedFile file, Integer lineno) throws java.text.ParseException {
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
      int pos = 0;
      int value = 0;
      
      super.parse(file, lineno);

      String datestr = (String)getValue();
      parse(datestr);
   }
   
// --------------------------------------------------------------------------

   /**
    * Parses a String for vDate values and parameters.
    * @param file a vFoldedFile instance.
    * @param tmplineno the line number to start the parse from.
    * @throws ParseException in case of String parsing not containing valid content.
    */   
   public void parse(String datestr) throws java.text.ParseException {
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
      if (datestr.charAt(pos) == 'T') {
         timeset = true;
         pos++;
         getCal().set(getCal().HOUR_OF_DAY, Integer.parseInt(datestr.substring(pos, pos + 2)));
         getCal().set(getCal().MINUTE, Integer.parseInt(datestr.substring(pos, pos + 2)));
         getCal().set(getCal().SECOND, Integer.parseInt(datestr.substring(pos, pos + 2)));
         pos += 6;
         char ch = datestr.charAt(datestr.length()-1);
//         System.out.println("START DEBUG:");
//         System.out.println(getCal().getTimeZone().getDisplayName());
//         System.out.println(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(cal.getTime()));
//         System.out.println("END DEBUG:");
         if (datestr.length() > 0 && ch == 'Z') {
            getCal().setTimeZone(java.util.TimeZone.getTimeZone("GMT"));
            pos++;
         }
         else {
            if (ch != 'Z' && ch != ';') {
               throw(new java.text.ParseException("Invalid Date/Time format", pos));
            }
         }
      }
   }
   
// --------------------------------------------------------------------------

   /** Create String containing formatted version of vvDate for iCalendar output.
    * @return Value of formatted vDate String
    */
   public String format() {
      String tmpstr = new String();

      if (getName() != null) {
         tmpstr = super.format();
      }
      
      tmpstr += getCal().get(getCal().YEAR);
      tmpstr += (getCal().get(getCal().MONTH) + 1);
      tmpstr += getCal().get(getCal().DAY_OF_MONTH);
      if (timeset) {
         tmpstr += "T";
         tmpstr += getCal().get(getCal().HOUR);
         tmpstr += getCal().get(getCal().MINUTE);
         tmpstr += getCal().get(getCal().SECOND);
         if (getCal().getTimeZone().getID().startsWith("GMT")) {
            tmpstr += "Z";
         }
         else {
            getCal().setTimeZone(java.util.TimeZone.getTimeZone("GMT"));
         }
      }
      
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------

   /** Return a String represenation of this class.
    * @return String represenation of this instantiation.
    */
   public String toString() {
      String tmpstr = new String();

      DateFormat fmt = DateFormat.getDateTimeInstance();
      
      tmpstr = fmt.format(getCal().getTime());
      
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------

   /** Return a String represenation of this class.
    * @return String represenation of this instantiation.
    */
   public String toString(int datefmt, int timefmt) {
      String tmpstr = new String();

      DateFormat fmt = DateFormat.getDateTimeInstance(datefmt, timefmt);
      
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
    }
    
// --------------------------------------------------------------------------

    /**
     * Setter for property getCal().
     * @param cal New value of property getCal().
     */
    public void setCal(java.util.GregorianCalendar cal) {
       this.cal = cal;
    }
    
// --------------------------------------------------------------------------

    /**
     * Getter for property timeset.
     * @return Value of property timeset.
     */
    public boolean isTimeset() {
       return timeset;
    }
    
// --------------------------------------------------------------------------

    /**
     * Setter for property timeset.
     * @param timeset New value of property timeset.
     */
    public void setTimeset(boolean timeset) {
       this.timeset = timeset;
    }
    
// ==========================================================================
    
    public static void main(String args[]) {
      GregorianCalendar cal = new GregorianCalendar();
      String tmpstr = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(cal.getTime());
      System.out.println("Current Date/time: " + tmpstr);
      try {
         vDate vdate = new vDate("20040813T120330Z");
         System.out.println("toString(): " + vdate);
         System.out.println("toString(SHORT, SHORT): " + vdate.toString(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT));
         System.out.println("toString(LONG, LONG): " + vdate.toString(java.text.DateFormat.LONG, java.text.DateFormat.LONG));
         System.out.println("format(): " + vdate.format());
      }
      catch (java.text.ParseException exc) {
         exc.printStackTrace(System.out);
      }
    }
    
// ==========================================================================
    
}
