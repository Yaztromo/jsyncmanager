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
// $Id: vEvent.java,v 1.1 2004/10/22 05:35:59 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity;

import java.io.*;
import java.util.*;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

/** Implements the EVENT type for the vCalendar class, according to 
 *
 * @author  dingodave
 * <br>Last modified by: $Author: dingodave $ on $Date: 2004/10/22 05:35:59 $.
 * @version $Revision: 1.1 $
 */
public class vEvent extends vObject {
   private static java.util.ResourceBundle vEventResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Conduit.Tools.vTypes.Resources.Text.iEventResources");

// ==========================================================================
    
   /** Creates a new instance of vOrg */
   public vEvent() {
      super();
   }
   
// --------------------------------------------------------------------------
    
   public vEvent(vFoldedFile file) throws vParseException {
      this();
      parse(file);
   }
   
// --------------------------------------------------------------------------
    
   public vEvent(vEvent newname) throws vParseException {
      this();
   }

// --------------------------------------------------------------------------
    
   public vEvent(org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord rec) {
      this();
      importRecord(rec);
   }

// ==========================================================================

   public void importRecord(org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord rec) {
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
      if (getProperties().getProperty("DTEND") != null &&
         getProperties().getProperty("DURATION") != null) {
         vParseException exc = new vParseException(1);
         exc.addKey("DTEND");
         exc.addKey("DURATION");
         throw(exc);
      }
   }

// --------------------------------------------------------------------------

   /** Creates a new instance of vOrg */
   public void importRecord(org.jSyncManager.API.Protocol.Util.StdApps.AddressRecord rec) {
      // TODO
   }

// --------------------------------------------------------------------------

   /** Creates a new instance of vOrg */
   public void exportRecord(File output) {
      // TODO
   }

// ==========================================================================
    
   public static void main(String args[]) {
      try {
         vObjectSet set = new vObjectSet(args[0]);
         Iterator iter = set.iterator();
         while (iter.hasNext()) {
            vObject tmp = (vObject)iter.next();
            java.lang.System.out.println("FORMATTED:" + CRLF + tmp.format() + CRLF);
            java.lang.System.out.println("toString():" + CRLF + tmp.toString());
         }
      }
      catch (vParseException exc) {
         exc.printStackTrace(System.err);
      }
      catch (EOFException exc) {
         exc.printStackTrace(System.err);
      }
      catch (IOException exc) {
         exc.printStackTrace(System.err);
      }
   }
   
// ==========================================================================
    
}
