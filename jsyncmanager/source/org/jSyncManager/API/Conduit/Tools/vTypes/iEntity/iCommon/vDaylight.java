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
// $Id: vDate.java,v 1.1 2004/08/14 16:56:16 dingodave Exp $
// --------------------------------------------------------------------------
package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon;

import java.text.DateFormat;
import java.util.GregorianCalendar;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

// ==========================================================================
    
/**
 * vDaylight specification implementation.
 * Specifies daylight savings time settings.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/08/14 16:56:16 $.
 * @version $Revision: 1.1 $
 */
public class vDaylight extends vProperty {
   private boolean enabled = false;
   private int offset = 0;
   private vDate startVDate = null;
   private vDate stopVDate = null;
   private String stdTime = null;
   private String dstTime = null;
   
   
// ==========================================================================

   /** Creates a new instance of vProperty
    */
   public vDaylight() {
      super();
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /** Creates a new instance of vDate */
   public vDaylight(String value) throws java.text.ParseException {
      this();
      parse(value);
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   /**
    * Creates a new instance of vProperty
    * @param file a vFoldedFile instance.
    * @param lineno the line number to start the property from.
    * @throws ParseException in case of String parsing not containing valid content.
    */
   public vDaylight(vFoldedFile file, Integer lineno) throws java.text.ParseException {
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

      String value = (String)getValue();
      parse(value);
   }
   
// --------------------------------------------------------------------------

   /**
    * Parses a String for vDate values and parameters.
    * @param file a vFoldedFile instance.
    * @param tmplineno the line number to start the parse from.
    * @throws ParseException in case of String parsing not containing valid content.
    */   
   public void parse(String value) throws java.text.ParseException {
      String values[] = value.split(";");

      if (values[0].equalsIgnoreCase("TRUE")) {
         setEnabled(true);
         this.setOffset(Integer.parseInt(values[1]));
         this.setStartVDate(new vDate(values[2]));
         this.setStopVDate(new vDate(values[3]));
         this.setStdTime(values[4]);
         this.setDstTime(values[5]);
      }
   }
   
// --------------------------------------------------------------------------

   /** Create String containing formatted version of vvDate for iCalendar output.
    * @return Value of formatted vDate String
    */
   public String format() {
      StringBuffer tmpstr = new StringBuffer();

      if (getName() != null) {
         tmpstr.append(super.format());
      }
      
      tmpstr.append(Boolean.toString(isEnabled()));
      if (isEnabled()) {
         tmpstr.append(";" + Integer.toString(getOffset()));
         tmpstr.append(";" + this.getStartVDate().format());
         tmpstr.append(";" + this.getStopVDate().format());
         tmpstr.append(";" + this.getStdTime());
         tmpstr.append(";" + this.getDstTime());
      }
      
      return new String(tmpstr);
   } // end-method
   
// --------------------------------------------------------------------------

   /** Return a String represenation of this class.
    * @return String represenation of this instantiation.
    */
   public String toString() {
      StringBuffer tmpstr = new StringBuffer();

      if (getName() != null) {
         tmpstr.append(getName() + ":");
      }
      
      tmpstr.append("Enabled: " + Boolean.toString(isEnabled()));
      if (isEnabled()) {
         tmpstr.append(" Offset: " + Integer.toString(getOffset()));
         tmpstr.append(" Start: " + this.getStartVDate().toString());
         tmpstr.append(" Stop: " + this.getStopVDate().toString());
         tmpstr.append(" STD Zone: " + this.getStdTime());
         tmpstr.append(" DST zone: " + this.getDstTime());
      }
      
      return new String(tmpstr);
   } // end-method
   
// --------------------------------------------------------------------------

    /**
     * Getter for property enabled.
     * @return Value of property enabled.
     */
    public boolean isEnabled() {
       return enabled;
    }
    
// --------------------------------------------------------------------------

    /**
     * Setter for property enabled.
     * @param Enabled New value of property enabled.
     */
    public void setEnabled(boolean Enabled) {
       this.enabled = Enabled;
    }
    
// --------------------------------------------------------------------------

    /**
     * Getter for property dstTime.
     * @return Value of property dstTime.
     */
    public java.lang.String getDstTime() {
       return dstTime;
    }
    
// --------------------------------------------------------------------------

    /**
     * Setter for property dstTime.
     * @param dstTime New value of property dstTime.
     */
    public void setDstTime(java.lang.String dstTime) {
       this.dstTime = dstTime;
    }
    
// --------------------------------------------------------------------------

    /**
     * Getter for property offset.
     * @return Value of property offset.
     */
    public int getOffset() {
       return offset;
    }
    
// --------------------------------------------------------------------------

    /**
     * Setter for property offset.
     * @param offset New value of property offset.
     */
    public void setOffset(int offset) {
       this.offset = offset;
    }
    
// --------------------------------------------------------------------------

    /**
     * Getter for property startVDate.
     * @return Value of property startVDate.
     */
    public org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDate getStartVDate() {
       return startVDate;
    }
    
// --------------------------------------------------------------------------

    /**
     * Setter for property startVDate.
     * @param startVDate New value of property startVDate.
     */
    public void setStartVDate(org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDate startVDate) {
       this.startVDate = startVDate;
    }
    
// --------------------------------------------------------------------------

    /**
     * Getter for property stdTime.
     * @return Value of property stdTime.
     */
    public java.lang.String getStdTime() {
       return stdTime;
    }
    
// --------------------------------------------------------------------------

    /**
     * Setter for property stdTime.
     * @param stdTime New value of property stdTime.
     */
    public void setStdTime(java.lang.String stdTime) {
       this.stdTime = stdTime;
    }
    
// --------------------------------------------------------------------------

    /**
     * Getter for property stopVDate.
     * @return Value of property stopVDate.
     */
    public org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDate getStopVDate() {
       return stopVDate;
    }
    
// --------------------------------------------------------------------------

    /**
     * Setter for property stopVDate.
     * @param stopVDate New value of property stopVDate.
     */
    public void setStopVDate(org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon.vDate stopVDate) {
       this.stopVDate = stopVDate;
    }
    
// ==========================================================================
    
    public static void main(String args[]) {
      try {
         vDaylight vdate = new vDaylight("TRUE;-07;20040813T120330Z;20040313T120330Z;EMT;EDT");
         System.out.println("toString(): " + vdate);
         System.out.println("format(): " + vdate.format());
      }
      catch (java.text.ParseException exc) {
         exc.printStackTrace(System.out);
      }
    }
    
// ==========================================================================
    
}
