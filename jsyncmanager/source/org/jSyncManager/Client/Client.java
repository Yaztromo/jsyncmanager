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
// $Id: Client.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

// ==========================================================================

/** The jSyncManager Swing GUI entry point.
  * This class launched the Swing GUI client.
  * @author Ian DALLAS 
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */

public final class Client {

// ==========================================================================

   /** This class cannot be constructed.
     */    
   private Client() {
   } // end-constructor

// ==========================================================================

   /** Launches the jSyncManager Swing GUI application.
     * @param args this executable class requires no arguments.
     */
   public static void main(String[] args) {
      try {
         RegistrationData preferences=RegistrationData.loadRegistrationData();
         new ApplicationJFrame(preferences);
      } /* endtry */
      catch (Exception e) {
         e.printStackTrace(System.err);
         System.exit(1);
      } /* endcatch */
   } // end-static-method

// ==========================================================================
    
} // end-class

