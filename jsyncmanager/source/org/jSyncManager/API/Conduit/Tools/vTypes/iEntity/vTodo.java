/*
 * vOrg.java
 *
 * Created on April 9, 2004, 10:46 AM
 */

package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity;

import java.io.*;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

// ==========================================================================
    
/** The vTodo class for iCalendar.
 *
 * @author  dingodave
 */
public class vTodo extends vObject {
   public final static String type = "VTODO";
   
   /** Creates a new instance of vOrg */
   public vTodo() {
      super();
   }

// --------------------------------------------------------------------------
    
   /** Creates a new instance of vOrg */
   public vTodo(vFoldedFile file) throws vParseException {
      parse(file);
   }
   
// --------------------------------------------------------------------------
    
   /** Creates a new instance of vOrg */
   public vTodo(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      importRecord(rec);
   }

// --------------------------------------------------------------------------

   /** Creates a new instance of vOrg */
   public void importRecord(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      // TODO
   }

// --------------------------------------------------------------------------

   public void checkMandatory() throws vParseException {
      // the following are optional, but MUST NOT occur more than once
      checkSingleEntry("CLASS");
      checkSingleEntry("CREATED");
      checkSingleEntry("DESCRIPTION");
      checkSingleEntry("DTSTART");
      checkSingleEntry("GEO");
      checkSingleEntry("LAST-MODIFIED");
      checkSingleEntry("LOCATION");
      checkSingleEntry("ORGANIZER");
      checkSingleEntry("PRIORITY");
      checkSingleEntry("DTSTAMP");
      checkSingleEntry("SEQUENCE");
      checkSingleEntry("STATUS");
      checkSingleEntry("SUMMARY");
      checkSingleEntry("TRANSP");
      checkSingleEntry("UID");
      checkSingleEntry("URL");
      checkSingleEntry("RECURRENCE-ID");

      // either 'Pdtend' or 'Pduration' may appear in a 'eventprop', 
      // but 'Pdtend' and 'Pduration' MUST NOT occur in the same 'eventprop'
      if (getProperties().getProperty("DUE") != null &&
         getProperties().getProperty("DURATION") != null) {
         vParseException exc = new vParseException(1);
         exc.addKey("DUE");
         exc.addKey("DURATION");
         throw(exc);
      }
   }
   
// --------------------------------------------------------------------------

   /** Creates a new instance of vOrg */
   public void exportRecord(File output) {
      // TODO
   }

// ==========================================================================
    
   /** Runs a test case of the vTodo class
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
