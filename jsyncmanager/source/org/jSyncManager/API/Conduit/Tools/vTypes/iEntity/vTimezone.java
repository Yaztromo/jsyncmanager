//--------------------------------------------------------------------------
//The jSyncManager Project -- Source File.
//Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
//--------------------------------------------------------------------------
//OSI Certified Open Source Software
//--------------------------------------------------------------------------
//
//This library is free software; you can redistribute it and/or modify it
//under the terms of the GNU Lesser General Public License as published 
//by the Free Software Foundation; either version 2.1 of the License, or 
//(at your option) any later version.
//
//This library is distributed in the hope that it will be useful, but
//WITHOUT ANY WARRANTY; without even the implied warranty of 
//MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU 
//Lesser General Public License for more details.
//
//You should have received a copy of the GNU Lesser General Public 
//License along with this library; if not, write to the Free Software
//Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
//--------------------------------------------------------------------------
//$Id: vCard.java,v 1.1 2004/07/26 21:38:53 dingodave Exp $
//--------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity;

import java.util.HashMap;
import java.io.*;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

/**
 * iCalendar VTIMEZONE specification implementation for the DateBookRecord API class.
 *
 * @see org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/07/26 21:38:53 $.
 * @version $Revision: 1.1 $
 */
public class vTimezone extends vObject {

// ==========================================================================
    
    /** Creates a new instance of vOrg */
   public vTimezone() {
      super();
   } //end-constructor

// --------------------------------------------------------------------------
    
    /** Creates a new instance of vOrg from file input.
     * @param file vFoldedFile input.
     * @param lineno Integer line number of current line in <code>file</code>
     */
   public vTimezone(vFoldedFile file) throws vParseException, IOException {
      this();
      parse(file);
      checkMandatory();
   } //end-constructor
   
// --------------------------------------------------------------------------
    
    /** Creates a new instance of vOrg from a DateBookRecord.
     * @param rec DateBookRecord object.
     */
   public vTimezone(org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord rec) {
      this();
      importRecord(rec);
   } //end-constructor

// ==========================================================================
    
   /** checkMandatory() checks for mandatory elements, mutually exclusive elements,
    *  or mutually mandatory elements. 
    */
   protected void checkMandatory() throws vParseException {
      super.checkMandatory();

      HashMap res = getResources().getAll(getName().toUpperCase() + ".PROPERTY");
      
      if (getProperties().getProperties("DTSTART") == null) {
         throw(new vParseException("DTSTART not found (Mandatory Property)", 0));
      }
      if (getProperties().getProperty("TZOFFSETTO") == null) {
         throw(new vParseException("TZOFFSETTO not found (Mandatory Property)", 0));
      }
      if (getProperties().getProperty("TZOFFSETFROM") == null) {
         throw(new vParseException("TZOFFSETFROM not found (Mandatory Property)", 0));
      }
      if (getProperties().getProperties("LAST-MODIFIED").size() > 1) {
         throw(new vParseException("LAST-MODIFIED is a mandatory singular entry", 0));
      }
      if (getProperties().getProperties("TZURL").size() > 1) {
         throw(new vParseException("TZURL is a mandatory singular entry", 0));
      }
   }

   public void importRecord(org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord rec) {
      // TODO
   }
   
// ==========================================================================
    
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
