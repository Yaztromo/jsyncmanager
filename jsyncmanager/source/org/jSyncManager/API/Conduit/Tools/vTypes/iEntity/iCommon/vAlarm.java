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
// $Id: vAlarm.java,v 1.7 2004/10/16 20:04:20 yaztromo Exp $
// --------------------------------------------------------------------------


package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon;

import java.io.IOException;
import java.io.EOFException;
import java.util.*;

import org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecordEntry;
import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

/** Implements the ALARM type for the vCalendar class, according to 
 *
 * @author  dingodave
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/16 20:04:20 $.
 * @version $Revision: 1.7 $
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
    
   public vAlarm(vFoldedFile file) throws vParseException, IOException {
      this();
      parse(file);
   } // end-constructor
   
// --------------------------------------------------------------------------
    
   public vAlarm(vAlarm newname) throws  vParseException {
      this();
   } // end-constructor

// --------------------------------------------------------------------------
    
   public vAlarm(DateBookRecordEntry entry) throws  vParseException {
      this();
      parseRecord(entry);
   } // end-constructor

// ==========================================================================

  /**
    * Parses a String for vDate values and parameters.
    * @param file vFoldedFile instance from which the parser gets each line.
    * @throws vParseException in case of String parsing not containing valid content.
    */   
   public void parse(vFoldedFile file) throws  vParseException {
      super.parse(file);
   } // end-method
   
// --------------------------------------------------------------------------
    
   public void parseRecord(org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecordEntry entry) {
      // Add in the alarm info, if it's present
      if (entry.hasAlarmSet()) {
         byte alarmAdvance = entry.getAlarmAdvance();
         byte alarmUnitType = entry.getAlarmUnitType();
      } /* endif */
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
   protected void checkMandatory() throws vParseException {
      super.checkMandatory();

      HashMap res = getResources().getAll(getName().toUpperCase() + ".PROPERTY");

      checkMandatoryEntry("TRIGGER");
      checkSingleEntry("TRIGGER");
      checkMandatoryEntry("ACTION");
      checkSingleEntry("ACTION");
      
      
      
      if ((getProperties().getProperty("DURATION") != null && getProperties().getProperty("REPEAT") == null) ||
         (getProperties().getProperty("DURATION") == null && getProperties().getProperty("REPEAT") != null)) {
            vParseException exc = new vParseException("DURATION and REPEAT must be included together", 0);
            exc.addKey("DURATION");
            exc.addKey("REPEAT");
            throw exc;
      }
      
      vProperty action = (vProperty)getProperties().getProperty("ACTION");
      if (action.getValue().equals("DISPLAY") && getProperties().getProperty("DESCRIPTION") == null) {
         vParseException exc = new vParseException(2);
         exc.addKey("DISPLAY");
         exc.addKey("DESCRIPTION");
         throw exc;
      }
      if (action.getValue().equals("EMAIL")) {
         if (getProperties().getProperty("DESCRIPTION") == null) {
            vParseException exc = new vParseException(2);
            exc.addKey("EMAIL");
            exc.addKey("DESCRIPTION");
            throw exc;
         }
         if (getProperties().getProperty("SUMMARY") == null) {
            vParseException exc = new vParseException(2);
            exc.addKey("EMAIL");
            exc.addKey("SUMMARY");
            throw exc;
         }
         if (getProperties().getProperty("ATTENDEE") == null) {
            vParseException exc = new vParseException(2);
            exc.addKey("EMAIL");
            exc.addKey("ATTENDEE");
            throw exc;
         }
      }
      if (action.getValue().equals("PROCEDURE")) {
         if (getProperties().getProperty("ATTACH") == null) {
            vParseException exc = new vParseException(2);
            exc.addKey("PROCEDURE");
            exc.addKey("ATTACH");
            throw exc;
         }
         if (getProperties().getProperties("ATTACH").size() > 1) {
            vParseException exc = new vParseException(2);
            exc.addKey("PROCEDURE");
            exc.addKey("ATTACH");
            throw exc;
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
         catch (vParseException exc) {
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
