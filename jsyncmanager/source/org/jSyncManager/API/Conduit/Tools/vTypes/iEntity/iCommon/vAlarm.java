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
// $Id: vAlarm.java,v 1.1 2004/09/03 05:33:41 dingodave Exp $
// --------------------------------------------------------------------------


package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon;

import java.io.IOException;
import java.io.EOFException;
import java.text.ParseException;
import java.util.*;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

/** Implements the ALARM type for the vCalendar class, according to 
 *
 * @author  dingodave
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/09/03 05:33:41 $.
 * @version $Revision: 1.1 $
 */
public class vAlarm extends vObject {
   private static java.util.ResourceBundle vEventResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Conduit.Tools.vTypes.Resources.Text.vAlarmResources");
   
   /**
    * Utility field used by bound properties.
    */
   private java.beans.PropertyChangeSupport propertyChangeSupport =  new java.beans.PropertyChangeSupport(this);
   
// ==========================================================================
    
   /** Creates a new instance of vAlarm */
   public vAlarm() {
      super();
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   public vAlarm(vFoldedFile file, Integer lineno) throws ParseException, IOException {
      this();
      parse(file, lineno.intValue());
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   public vAlarm(vAlarm newname) throws java.text.ParseException {
      this();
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
   } // end-method
   
// --------------------------------------------------------------------------
    
   public void importRecord(org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord rec) {
      super.importRecord(rec);
   } // end-method
   
// --------------------------------------------------------------------------

   /** Create String containing formatted version of vvDate for iCalendar output.
    * @return Value of formatted vDate String
    */
   public String format() {
      String tmpstr = new String();

      if (getName() != null) {
         tmpstr = super.format();
      }
      
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------
    
   /** Return a String representation of this class.
    * @return String representation of this instantiation.
    */
   public String toString() {
      String tmpstr = super.toString();
      
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------

   /** checkMandatory() checks for mandatory elements, mutually exclusive elements,
    *  or mutually mandatory elements. 
    */
   protected void checkMandatory() throws ParseException {
      super.checkMandatory();

      HashMap res = getResources().getAll(getName().toUpperCase() + ".PROPERTY");

      if (getProperties().getProperty("TRIGGER") == null) {
         throw(new ParseException("Bad format: TRIGGER must be included", this.getLineno()));
      }
      if (getProperties().getProperties("TRIGGER").size() > 1) {
         throw(new ParseException("Bad format: TRIGGER can only be included once", this.getLineno()));
      }
      if (getProperties().getProperty("ACTION") == null) {
         throw(new ParseException("Bad format: ACTION must be included", this.getLineno()));
      }
      if (getProperties().getProperties("ACTION").size() > 1) {
         throw(new ParseException("Bad format: ACTION canm only be included once", this.getLineno()));
      }
         
      if ((getProperties().getProperty("DURATION") != null && getProperties().getProperty("REPEAT") == null) ||
         (getProperties().getProperty("DURATION") == null && getProperties().getProperty("REPEAT") != null)) {
            throw(new ParseException("DURATION and REPEAT must be included together", this.getLineno()));
      }
      
      vProperty action = getProperties().getProperty("ACTION");
      if (action.equals("AUDIO")) {
         if (getProperties().getProperties("ATTACH").size() > 1) {
            throw(new ParseException("Only one attachment may be included", this.getLineno()));
         }
      }
      if (action.equals("DISPLAY") && getProperties().getProperty("DESCRIPTION") == null) {
         throw(new ParseException("Bad format: DESCRIPTION must be included", this.getLineno()));
      }
      if (action.equals("EMAIL")) {
         if (getProperties().getProperty("DESCRIPTION") == null) {
            throw(new ParseException("Bad format: DESCRIPTION must be included", this.getLineno()));
         }
         if (getProperties().getProperty("SUMMARY") == null) {
            throw(new ParseException("Bad format: SUMMARY must be included", this.getLineno()));
         }
         if (getProperties().getProperty("ATTENDEE") == null) {
            throw(new ParseException("Bad format: ATTENDEE must be included", this.getLineno()));
         }
      }
      if (action.equals("PROCEDURE")) {
         if (getProperties().getProperty("ATTACH") == null) {
            throw(new ParseException("Bad format: ATTACH must be included", this.getLineno()));
         }
         if (getProperties().getProperties("ATTACH").size() > 1) {
            throw(new ParseException("Only one attachment may be included", this.getLineno()));
         }
      }
   }
// ==========================================================================

   public static void main(String args[]) {
      if (args.length < 1) {
         System.out.println("Syntax error");
      }
      else {
         try {
            vObjectSet set = new vObjectSet(args[0]);
            Iterator iter = set.iterator();
            while (iter.hasNext()) {
               vObject tmp = (vObject)iter.next();
//            vFoldedFile file = new vFoldedFile(args[0]);
//            vAlarm tmp = new vAlarm(file, new Integer(1));
               java.lang.System.out.println("FORMATTED:" + CRLF + tmp.format() + CRLF);
               java.lang.System.out.println("toString():" + CRLF + tmp.toString());
            }
         }
         catch (ParseException exc) {
            System.err.println(exc.getMessage());
            exc.printStackTrace(System.err);
         }
         catch (EOFException exc) {
            System.err.println(exc.getMessage());
            exc.printStackTrace(System.err);
         }
         catch (IOException exc) {
            System.err.println(exc.getMessage());
            exc.printStackTrace(System.err);
         }
      }
   } //end-method
   
// ==========================================================================
    
}
