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
// $Id: vRecurrence.java,v 1.2 2004/09/03 05:35:07 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon;

import java.util.Vector;
import java.text.ParseException;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

/** Utility class for vCalendar date/time periods.
 *
 * @author  dingodave
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/09/03 05:35:07 $.
 * @version $Revision: 1.2 $
 */
public class vRecurrence extends vProperty {
   private static java.util.ResourceBundle vRecurResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Conduit.Tools.vTypes.Resources.Text.vRecurrenceResources");
   String freq = null;

   int interval = 0;
   Vector byvalues[] = new Vector[9];
   vDate until = null;
   int count = 0;
   String wkst = null;
   
// ==========================================================================

   /** Creates a new instance of vProperty
    */
   public vRecurrence() {
      super();
   } // end-constructor
   
   /** Creates a new instance of vRecurrence from a String instance 
    * @param str a String instance to be parsed.
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vRecurrence(String str) throws java.text.ParseException {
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
   public vRecurrence(vFoldedFile file, Integer lineno) throws java.text.ParseException {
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
   } // end-method
   
// --------------------------------------------------------------------------
    
   /** Parse a String instance into a vRecurrence format
    * @param str a String instance to be parsed
    * @throws ParseException in case of String parsing not containing valid content.
    */
   protected vObject parse(String str) throws java.text.ParseException {
      if (str == null) {
         throw(new java.text.ParseException("Invalid vRecurrence format (null string)", 0));
      }

      if (!str.startsWith("FREQ=")) {
         throw(new java.text.ParseException("Invalid vRecurrence format (Does not start with \"FREQ=\")", 0));
      }
      else {
         freq = str.substring(str.indexOf("=") + 1, str.indexOf(";"));
      }

      String strarray[] = str.split(";");
      
      for (int i = 1; i < strarray.length; i++) {
         String tmpstr = strarray[i];

         parseParamType(tmpstr);
      }
      
      return this;
   } // end-method

// --------------------------------------------------------------------------
    
   /** Parses param type from vRecurrence.
    *  If more than one of a "mandatory single" element is found, they are 
    *  concatenated together to make the output conform to the RFC 2445 spec.
    * @param buffer Stringbuffer from <code>vRecurrence(StringBuffer)</code>.
    */
   protected void parseParamType(String param) throws java.text.ParseException {
      java.util.Set keyset = getResources().getAll("VRECURRENCE.BY").keySet();
      String type = param.substring(0, param.indexOf("=")).trim();
      String paramstr = param.substring(param.indexOf("=") + 1).trim();
      int paramType = -1;
      
      try {
         if (keyset.contains("VRECURRENCE." + type)) {
            paramType = Integer.parseInt((String)getResources().get("VRECURRENCE." + type));
            String params[] = paramstr.split(",");
            for (int i = 0; i < params.length; i++) {
               if (type.equals("BYDAY")) {
                  this.getByvalue(paramType).add(params[i]);
               }
               else {
                  getByvalue(paramType).add(new Integer(params[i]));
               }
            }
         }
         else if (type.equals("UNTIL")) {
            until = new vDate(paramstr);
         }
         else if (type.equals("COUNT")) {
            count = Integer.parseInt(paramstr);
         }
         else if (type.equals("INTERVAL")) {
            interval = Integer.parseInt(paramstr);
         }
         else if (type.equals("WKST")) {
            wkst = paramstr;
         }
      }
      catch (java.lang.NumberFormatException exc) {
         throw(new java.text.ParseException("vRecurrence: Format error", 0));
      }

   } // end-method

// --------------------------------------------------------------------------

   /** checkMandatory() checks for mandatory elements, mutually exclusive elements,
    *  or mutually mandatory elements. 
    *  For this class, checkMandatory does NOT have to check for the BY* values 
    *  existing more than once, because in the parseParamType() method, it puts
    *  all such duplication into one set of values, eliminating the duplication.
    */
   protected void checkMandatory() throws ParseException {
      super.checkMandatory();

      if (getUntil() != null && getCount() != 0) {
         throw(new ParseException("Bad format: UNTIL and COUNT are mutually exclusive", this.getLineno()));
      }
   } // end-method
   
// --------------------------------------------------------------------------

   /** Create String containing formatted version of vvDate for iCalendar output.
    * @return Value of formatted vDate String
    */
   public String format() {
      String tmpstr = new String();
      
      if (getName() != null) {
         tmpstr = super.format() + ":FREQ=" + getFreq();
      }
      else {
         tmpstr = "FREQ=" + getFreq();
      }
      
      if (getUntil() != null) {
         tmpstr += ";UNTIL=" + getUntil().format();
      }

      if (getCount() > 0) {
         tmpstr += ";COUNT=" + getCount();
      }
      
      if (getInterval() > 0) {
         tmpstr += ";INTERVAL=" + getInterval();
      }

      java.util.Iterator entries = getResources().getAll("VRECURRENCE.BY").entrySet().iterator();
      while (entries.hasNext()) {
         java.util.Map.Entry entry = (java.util.Map.Entry)entries.next();
         String key = (String)entry.getKey();
         Vector byvalue = getByvalue(Integer.parseInt((String)entry.getValue()));
         if (byvalue != null && byvalue.size() > 0) {
            tmpstr += ";" + key.substring(key.lastIndexOf(".") + 1) + "=";
            for (int i = 0; i < byvalue.size(); i++) {
               if (i > 0) {
                  tmpstr += ",";
               }
               if (key.substring(key.lastIndexOf(".") + 1).equals("BYDAY")) {
                  tmpstr += (String)byvalue.elementAt(i);
               }
               else {
                  tmpstr += ((Integer)byvalue.elementAt(i)).intValue();
               }
            }
         }
      }

      if (getWkst() != null) {
         tmpstr += ";WKST=" + getWkst();
      }
      
      return tmpstr.trim();
   } // end-method
   
// --------------------------------------------------------------------------
    
   /** Return a String represenation of this class. Same value returned as format().
    * @return String represenation of this instantiation.
    */
   public String toString() {
      return format();
   } // end-method

// ==========================================================================

    /**
     * Getter for property until.
     * @return Value of property until.
     */
    public org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDate getUntil() {
       return until;
    } // end-method
    
    /**
     * Setter for property until.
     * @param until New value of property until.
     */
    public void setUntil(org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDate until) {
       this.until = until;
    } // end-method
    
    /**
     * Getter for property count.
     * @return Value of property count.
     */
    public int getCount() {
       return count;
    } // end-method
    
    /**
     * Setter for property count.
     * @param count New value of property count.
     */
    public void setCount(int count) {
       this.count = count;
    } // end-method
    
    /**
     * Getter for property freq.
     * @return Value of property freq.
     */
    public java.lang.String getFreq() {
       return freq;
    } // end-method
    
    /**
     * Setter for property freq.
     * @param freq New value of property freq.
     */
    public void setFreq(java.lang.String freq) {
       this.freq = freq;
    } // end-method
    
    /**
     * Getter for property interval.
     * @return Value of property interval.
     */
    public int getInterval() {
       return interval;
    } // end-method
    
    /**
     * Setter for property interval.
     * @param interval New value of property interval.
     */
    public void setInterval(int interval) {
       this.interval = interval;
    } // end-method
    
    /**
     * Getter for property byvalues.
     * @return Value of property byvalues.
     */
    public java.util.Vector[] getByvalues() {
       if (this.byvalues == null) {
          this.byvalues = new Vector[9];
       }
       return this.byvalues;
    } // end-method
    
    /**
     * Indexed Getter for property byvalues.
     * @return Value of property byvalues[index].
     */
    public java.util.Vector getByvalue(int index) {
       if (this.byvalues[index] == null) {
          this.byvalues[index] = new Vector();
       }
       return this.byvalues[index];
    } // end-method
    
    /**
     * Setter for property byvalues.
     * @param byvalues New value of property byvalues.
     */
    public void setByvalues(java.util.Vector[] byvalues) {
       this.byvalues = byvalues;
    } // end-method
    
    /**
     * Getter for property wkst.
     * @return Value of property wkst.
     */
    public java.lang.String getWkst() {
       return wkst;
    } // end-method
    
    /**
     * Setter for property wkst.
     * @param wkst New value of property wkst.
     */
    public void setWkst(java.lang.String wkst) {
       this.wkst = wkst;
    } // end-method
    
// ==========================================================================

    public static void main(String args[]) {
      try {
         vRecurrence vperiod = new vRecurrence("FREQ=MONTHLY;BYDAY=MO,TU,WE,TH,FR;BYSETPOS=-1");
         System.out.println("vRecurrence: " + vperiod);
         System.out.println("format(): " + vperiod.format());
         System.out.println("toString(): " + vperiod.toString());
         vperiod = new vRecurrence("FREQ=YEARLY;INTERVAL=2;BYMONTH=1;BYDAY=SU;BYHOUR=8,9; BYMINUTE=30");
         System.out.println("vRecurrence: " + vperiod);
         System.out.println("format(): " + vperiod.format());
         System.out.println("toString(): " + vperiod.toString());
      }
      catch (java.text.ParseException exc) {
         exc.printStackTrace(System.out);
      }
    } // end-method
    
// ==========================================================================
    
}
