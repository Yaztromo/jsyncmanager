// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: UserValidationInterface.java,v 1.1 2004/10/30 23:22:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Security;

import org.jSyncManager.API.Protocol.Util.DLPUserInfo;

// ==========================================================================

/** An interface for processing user validation.
  * This interface exists to permit plug-in classes which can process handheld
  * user information, and decide wether or not to permit them to synchronize.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/30 23:22:09 $.
  * @version $Revision: 1.1 $
  */

public interface UserValidationInterface {

// ==========================================================================

   /** Determines wether or not the specified user is permitted to synchronize.
     * Implementing classes should take the input DLPUserInfo and verify the user name, 
     * password, and user ID against a trusted database to determine wether or not the
     * specified user is permitted to synchronize.
     * @param user the user who is synchronizing.
     * @param serialNumber a String containing the devices serial number.
     * @return <B>true</B> if the specified user is permitted to synchronize, <B>false</B> otherwise.
     */
   public boolean isSyncUserPermitted(DLPUserInfo user, String serialNumber);

// ==========================================================================

} // end-interface
