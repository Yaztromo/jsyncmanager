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
// $Id: vObject.java,v 1.1 2004/06/11 18:53:35 dingodave Exp $
// --------------------------------------------------------------------------


package org.jSyncManager.API.Conduit.Tools.vTypes.iEntity.iCommon;

import java.io.IOException;
import java.text.ParseException;

import org.jSyncManager.API.Conduit.Tools.vTypes.vCommon.*;

/** Implements the ALARM type for the vCalendar class, according to 
 *
 * @author  dingodave
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
 * @version $Revision: 3.0001 $
 */
public class vAlarm extends vProperty {
   private static java.util.ResourceBundle vEventResources = java.util.ResourceBundle.getBundle("org.jSyncManager.API.Protocol.Util.vTypes.Resources.Text.iCalendarResources");
   
// ==========================================================================
    
   /** Creates a new instance of vAlarm */
   public vAlarm() {
   }
   
// --------------------------------------------------------------------------
    
   public vAlarm(vFoldedFile file, int lineno) throws ParseException, IOException {
      this();
      parse(file, lineno);
   }
   
// --------------------------------------------------------------------------
    
   public vAlarm(vAlarm newname) throws java.text.ParseException {
      this();
   }

// ==========================================================================
    
   public void importRecord(org.jSyncManager.API.Protocol.Util.StdApps.DateBookRecord rec) {
      
   }
   
// ==========================================================================

   public static void main(String args[]) {
      vAlarm alarm = new vAlarm();
   }
   
// ==========================================================================
    
}
