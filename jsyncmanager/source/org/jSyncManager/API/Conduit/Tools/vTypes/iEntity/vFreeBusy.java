// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: gpl_java_source_header.txt,v 1.3 2004/07/14 04:31:13 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity;

import java.io.*;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

// ==========================================================================
    
/** vFreeBusy class.
  * Denotes Free and Busy time for iCalendar class.
  * @author <David A. Bartmess> &lt;<dingodave@edingo.net>&gt;
  * <br>Last modified by: $Author: yaztromo $.
  * @version $Revision: 1.3 $
  */
public class vFreeBusy extends vObject {
   private static java.util.ResourceBundle vEventResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Conduit.Tools.vTypes.Resources.Text.iFreeBusyResources");
   
// ==========================================================================
    
   /** Creates a default new instance of vFreeBusy */
   public vFreeBusy() {
      super();
   }

// --------------------------------------------------------------------------

   /** Creates a new instance of vFreeBusy from a vFoldedFile instance.
    * @param file VFoldedFile instance to parse for vFreeBusy instance.
    * @throws vParseException.
    * @throws java.io.IOException.
    */
   public vFreeBusy(vFoldedFile file) throws vParseException, IOException {
      parse(file);
   }
   
// --------------------------------------------------------------------------

   /** Creates a new instance of vFreeBusy from an AddressRecord instance.
    * @param rec AddressRecord instance to parse for vFreeBusy instance.
    */
   public vFreeBusy(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      importRecord(rec);
   }

// --------------------------------------------------------------------------

   /* ImportRecord imports an AddressRecord instance and its data.
    * @param rec AddressRecord instance to import.
    */
   public void importRecord(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      // TODO
   }
    
// --------------------------------------------------------------------------

   /** checkMandatory() checks for mandatory elements, mutually exclusive elements,
    *  or mutually mandatory elements. 
    */
   protected void checkMandatory() throws vParseException {
      super.checkMandatory();

      java.util.HashMap res = getResources().getAll(getName().toUpperCase() + ".PROPERTY");
      
      checkSingleEntry("CONTACT");
      checkSingleEntry("DTSTART");
      checkSingleEntry("DTEND");
      checkSingleEntry("DURATION");
      checkSingleEntry("DTSTAMP");
      checkSingleEntry("ORGANIZER");
      checkSingleEntry("UID");
      checkSingleEntry("URL");
   }
   
// ==========================================================================
    
   /** Runs a test case of the vFreeBusy class
    * @param args String array of arguments (currently takes one argument, 
    * the path to the test file to run against.
    */
   public static void main(String args[]) {
      if (args.length < 1) {
         System.out.println("Syntax error");
      }
      else {
         try {
            vObjectSet set = new vObjectSet(args[0]);
            java.util.Iterator iter = set.iterator();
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
