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
// $Id: Server.java,v 3.13 2004/10/08 05:51:02 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Server;

import java.rmi.*;
import java.net.SocketAddress;
import java.net.UnknownHostException;

/** An interface to define the remotely accessable methods for manipulating the server.
  * This interface is implemented by the Server class in order to permit the specified
  * methods to be callable by an RMI-based client application.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/08 05:51:02 $.
  * @version $Revision: 3.13 $
  */

// ===========================================================================

public interface ServerRMIInterface extends Remote {

// ===========================================================================

   /** Informs the server to shutdown all operations.
     * @param password the remote administration password.
     * @return a Boolean object representing the status of the request.
     * <b>true</b> == request accepted, <b>false</b> otherwise.
     * @exception java.rmi.RemoteException Any exception thrown while processing the request.
     */
   public Boolean stopServer(String password) throws RemoteException;

// ===========================================================================

} // end-interface
