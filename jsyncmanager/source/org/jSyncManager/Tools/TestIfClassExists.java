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
// $Id: TestIfClassExists.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Tools;

// ==========================================================================

/** An executable class to test if the input class exists.
  * This is a helper application for potential jSyncManager automated install scripts,
  * which can be used to determine if selected 3rd party APIs are accessible on the system,
  * so scripts can attempt to determine which such libraries need to be installed.
  * This executable class should be called with a single parameter -- the fully-qualified classname 
  * of the class to search for.  If the class is present, main will return 0, will return 1 if the class is not found,
  * and will return 2 if no classname is specified.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:17 $.
  * @version $Revision: 3.0001 $
  */

public final class TestIfClassExists {

// ==========================================================================

   /** This class cannot be instantiated.
     */
   private TestIfClassExists() {
      // No Op
   } // end-constructor

// ==========================================================================

   /** Runs the TestIfClassExists utility.
     * This class will exit with an error level of 0 if the specified class exists,
     * if not found it will return 1, and if no class is specified will return 2.
     * @param args the input arguments.  This method expects a single fully-qualified classname as its argument.
     */
   public static void main(String[] args) {
      if (args==null || args.length==0) System.exit(2);

      try {
         Class.forName(args[0]);
         System.exit(0);
      } /* endtry */
      catch (ClassNotFoundException e) {
         System.exit(1);
      } /* endcatch */
   } // end-static-method

// ==========================================================================

} // end-class

