// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: Client.java,v 1.6 2003/06/05 06:31:37 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

// ==========================================================================

/** The Client class.
 * This class launched the Swing GUI client.
 * @author Ian DALLAS &lt;occupant@iandallas.com&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/06/05 06:31:37 $.
 * @version $Revision: 1.6 $
 */

public class Client {

// ==========================================================================
    
   private Client() {
   } // end-constructor

// ==========================================================================
    
   public static void main(String[] args) {
      try {
         RegistrationData preferences=RegistrationData.loadRegistrationData();
         new ApplicationJFrame(preferences).setVisible(true);
      } /* endtry */
      catch (Exception e) {
         e.printStackTrace(System.err);
         System.exit(1);
      } /* endcatch */
   } // end-static-method

// ==========================================================================
    
} // end-class
