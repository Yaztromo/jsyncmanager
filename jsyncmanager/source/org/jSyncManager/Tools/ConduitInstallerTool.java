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
// $Id: ConduitInstallerTool.java,v 3.2 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Tools;

import org.jSyncManager.Client.RegistrationData;
import org.jSyncManager.API.Conduit.*;

import java.util.ResourceBundle;

// ==========================================================================

/** The jConduit Installer Utility.
  * This is a command-line driven utility which allows for the installation of jConduits.
  * This is useful for creating an installer that gives the user the option of installing
  * jConduits as a part of the installer, as this can then handle their addition to the jSyncManager
  * jConduit configuration file.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.2 $
  */

public final class ConduitInstallerTool {
   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Tools.Resources.Text.ConduitInstallerToolResources");

// ==========================================================================

   /** This class cannot be instantiated.
     */
   private ConduitInstallerTool() {
   } // end-constructor

// ==========================================================================

   /** Run the Conduit Installer Tool against the specified list of jConduits.
     * This method accepts the "--server" parameter to add jConduits to the MultiPort Server instead of the GUI application.
     * Exit codes:
     * <UL>
     * <LI><B>0</B> - All jConduits installed without error.
     * <LI><B>1</B> - No jConduits specified on command line.
     * <LI><B>2</B> - One or more jConduits could not be installed.  Check stderr for messages.
     * <LI><B>3</B> - An error was encountered saving the settings.  Check stderr for messages.
     * </UL>
     */
   public static final void main(String args[]) {
      // Each argument should be a jConduit name.
      if (args.length==0) System.exit(1);

      int i;
      boolean server = false;;
      
      if (args[0].equalsIgnoreCase("--server")) {
         server = true;
         i=1;
      } else {
         i=0;
      } // end-if

      RegistrationData reg=RegistrationData.loadRegistrationData(server);
      AbstractConduit conduit = null;
      int rc = 0;

      for (;i<args.length;i++) {
         // Try to load the jConduit

         try {
            Class cls = Class.forName("org.jSyncManager.Conduit." +args[i]+"."+args[i]);
            conduit = (AbstractConduit)cls.newInstance();
         } catch(Throwable t) {
            rc = 2;
            System.err.println(rb.getString("conduitinstaller.conduitnotfound")+args[i]+"\n"+t.toString());
            continue;
         } // end-try

         if(!(conduit instanceof AbstractConduit)) {
            // Error!
            rc = 2;
            System.err.println(rb.getString("conduitinstaller.conduitnotfound")+args[i]);
            continue;
         } /* endif */

         // Make sure this jConduit isn't already installed.
         try {
            reg.getConduit(conduit.getConduitName());
            rc = 2;
            System.err.println(rb.getString("conduitinstaller.conduitnotfound")+args[i]);
            continue;
         } /* endtry */
         catch (Throwable t) {
            // If we get here, it's because the jConduit was /not/ found.
         } /* endcatch */

         // Install the jConduit
         reg.registerConduit(conduit);

         // Done!
      } /* endfor */

      // Save the RegistrationData object before exiting.
      try {
         reg.saveSettings();
      } /* endtry */
      catch (Exception e) {
         rc = 2;
         System.err.println(rb.getString("conduitinstaller.saveerror"));
      } /* endcatch */
      System.exit(rc);
   } // end-static-method

// ==========================================================================

} // end-class

