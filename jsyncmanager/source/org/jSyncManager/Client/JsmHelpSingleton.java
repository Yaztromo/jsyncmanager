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
// $Id: JsmHelpSingleton.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import java.net.URL;
import javax.help.*;

// ==========================================================================

/** A class for a singleton instance of the JavaHelp subsystem for use by the jSyncManager GUI classes.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */

final class JsmHelpSingleton {
   private HelpSet jsmHelpSet = null;
   private HelpBroker jsmHelpBroker = null;
   private static JsmHelpSingleton helpSingleton = null;

// ==========================================================================

   /** Constructs a new jSyncManager Help Singleton.
     */
   private JsmHelpSingleton() {
      super();
      // Create new helpset stuff
      try {
         URL hsURL = HelpSet.findHelpSet(null, "org/jSyncManager/Help/jsyncman.hs");
         jsmHelpSet = new HelpSet(null, hsURL);
         jsmHelpBroker = jsmHelpSet.createHelpBroker();
      } /* endtry */
      catch (Exception e) {
         System.err.println("*** Caught exception trying to create help singleton:\n");
         e.printStackTrace(System.err);
      } /* endcatch */
   } // end-constructor

// ==========================================================================

   /** Gets the singleton instance to the jSyncManager Help system.
     * @return the jSyncManager Help Singleton for use in this instance of the jSyncManager.
     */
   static JsmHelpSingleton getHelpSingleton() {
      if (helpSingleton==null) helpSingleton = new JsmHelpSingleton();
      return helpSingleton;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the Help Set for this singleton.
     * @return the Help Set for this singleton.
     */
   HelpSet getHelpSet() {
      return jsmHelpSet;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the Help Broker for this singleton.
     * @return the Help Broker for this singleton.
     */
   HelpBroker getHelpBroker() {
      return jsmHelpBroker;
   } // end-method

// ==========================================================================

} // end-class

