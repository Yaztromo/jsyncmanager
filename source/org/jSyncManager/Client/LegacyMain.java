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
// $Id: LegacyMain.java,v 1.6 2003/09/09 22:42:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import org.jSyncManager.Client.LegacyClient.JSyncManagerFrame;
import java.io.*;
import java.util.Properties;
import org.jSyncManager.API.Threads.Synchronizer;

// ==========================================================================

/** An executable class for launching the jSyncManager end-user client.
  * This class launches the legacy client.  This is the old AWT-based client, and is completely deprecated.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/09/09 22:42:42 $.
  * @version $Revision: 1.6 $
  */

public final class LegacyMain {

// ==========================================================================

   /** This class cannot be instantiated.
     */
   private LegacyMain() {
      // No-op
   } // end-constructor
   
// ==========================================================================

   /** Starts the jSyncMananger end-user GUI client.
     * Application parameters accepted:  none.
     */
   public static void main(java.lang.String[] args) {
      // If available, load the properties file for later access.
      String s = Synchronizer.getHomeDirectory();
      String s1 = System.getProperty("file.separator");
      if (!s.endsWith(s1)) s=s+s1;
   
      File propFile=new File(s+"jsyncman_core.properties");

      if (propFile.exists()) {
         try {
            Properties props=System.getProperties();
            FileInputStream fis=new FileInputStream(propFile);
            props.load(fis);
         } /* endtry */
         catch (IOException e) {
            // Do nothing
         } /* endcatch */
      } /* endif */

      JSyncManagerFrame jsFrame=new JSyncManagerFrame();
   } // end-static-method

// ==========================================================================

} // end-class

