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
// $Id: Launcher.java,v 1.11 2003/09/09 22:42:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager;

import java.util.ResourceBundle;

// ==========================================================================

/** The jSyncManager primary launcher class.
  * This class is used to determine what program or interface to start when the jSyncManager is launched.
  * By default, we'll start the Swing GUI client, however this class will accept the following parameters
  * to launch different jSyncManager executable classes:<BR><DL>
  * <DT>--gui</DT>
  * <DD>Starts the Swing GUI jSyncManager application.</DD>
  * <DT>--legacy-gui</DT>
  * <DD>Starts the legacy GUI, using a combination of AWT and Swing components.</DD>
  * <DT>--server</DT>
  * <DD>Starts the MultiPort Server version of the jSyncManager</DD>
  * <DT>--help</DT>
  * <DD>Lists the possible targets.</DD>
  * <DT>--inst-conduits</DT>
  * <DD>Initializes the specified list of jConduits.</DD>
  * <DT>--test-class</DT>
  * <DD>Tests that the specified class exists.</DD>
  * <DT>--comm-api-test</DT>
  * <DD>Runs the Java Communications API testsuite.</DD>
  * </DL>
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $.
  * @version $Revision: 1.11 $
  */

public final class Launcher {
   private static ResourceBundle rb = (ResourceBundle)ResourceBundle.getBundle("org.jSyncManager.LauncherResources");

// ==========================================================================

/** Private constructor.  this class is not intended for construction.
  */
private Launcher() {
} // end-constructor

// ==========================================================================

/** The Launcher entry point.
  * The first parameter should be one of the possible launch parameters.
  */
public static final void main(String args[]) {

   if (args!=null && args.length!=0) {
      if (args[0].equals("--legacy-gui")) {
         // Launch the legacy GUI
         org.jSyncManager.Client.LegacyMain.main(getParams(args));
         return;
      } /* endif */

      if (args[0].equals("--server")) {
         // Launch the multiport server
         org.jSyncManager.Server.Server.main(getParams(args));
         return;
      } /* endif */

      if (args[0].equals("--help")) {
         // Launch the help list.
         showHelp("jsyncman.launcher.help.");
         System.exit(0);
      } /* endif */

      if (args[0].equals("--warranty")) {
         // Launch the help list.
         showHelp("jsyncman.launcher.warranty.");
         System.exit(0);
      } /* endif */

      if (args[0].equals("--conditions")) {
         // Launch the help list.
         showHelp("jsyncman.launcher.conditions.");
         System.exit(0);
      } /* endif */

      if (args[0].equals("--inst-conduits")) {
         // Launch the jConduit installer.
         org.jSyncManager.Tools.ConduitInstallerTool.main(getParams(args));
         return;
      } /* endif */

      if (args[0].equals("--test-class")) {
         // Launch the jConduit installer.
         org.jSyncManager.Tools.TestIfClassExists.main(getParams(args));
         return;
      } /* endif */

      if (args[0].equals("--comm-api-test")) {
         // Launch the jConduit installer.
         org.jSyncManager.Tools.CommAPITester.main(getParams(args));
         return;
      } /* endif */
   } /* endif */

   // If no parameters are specified, run the Swing GUI client
   if (args==null || args.length==0 || args[0].equals("--gui")) {
      org.jSyncManager.Client.Client.main(getParams(args));
      return;
   } /* endif */

   // Default -- show help.
   showHelp("jsyncman.launcher.help.");
   System.exit(0);

} // end-method

// --------------------------------------------------------------------------

/** This method "eats" any of the launcher parameters, and returns the rest.
  * @return the parameters not understood by the launcher.
  */

private static String[] getParams(String[] args) {
   String[] ret;

   if (args==null || args.length==0) return args;

   if (args[0].equals("--gui") || args[0].equals("--legacy-gui") || 
       args[0].equals("--server") || args[0].equals("--help") || args[0].equals("--inst-conduits") || 
       args[0].equals("--warranty") || args[0].equals("--conditions") || 
       args[0].equals("--test-class") || args[0].equals("--comm-api-test")) {

      ret=new String[args.length-1];
      for (int i=1;i<args.length;ret[i-1]=args[i++]);
   } else {
      ret=args;
   } /* endif */

   return ret;
} // end-static-method

// --------------------------------------------------------------------------

/** Shows the requested help information.
  * This method takes the passed property file prefix, and displays prefix.linecount 
  * lines from the property file to stdout.
  * @param prefix the prefix to use for the displayed help information.
  */

private static void showHelp(String prefix) {
   int i=0;

   try {
      i=Integer.parseInt(rb.getString(prefix+"linecount"));
   } /* endtry */
   catch (NumberFormatException e) {
      // This shouldn't happen -- if it does, the property file is corrupt.
      System.err.println(e);
      System.exit(99);
   } /* endcatch */

   for (int j=0;j<i;j++) System.out.println(rb.getString(prefix+j));
   
   return;
} // end-static-method

// ==========================================================================

} // end-class
