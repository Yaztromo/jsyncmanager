// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: RemoteManagementListener.java,v 1.2 2003/01/04 16:16:48 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Server;

import java.rmi.*;

/** This interface defines the RMI Remote exposed methods for the 
 * jSyncManager Server.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/01/04 16:16:48 $.
 * @version $Revision: 1.2 $
 */

public interface RemoteManagementListener extends java.rmi.Remote {
/**
 * Informs the server to shutdown all operations.
 * @param the remote administration password.
 * @return a Boolean object representing the status of the request.
 * <b>true</b> == request accepted, <b>false</b> otherwise.
 * @exception java.rmi.RemoteException Any exception thrown while processing the request.
 */

Boolean stopServer(String password) throws java.rmi.RemoteException;
}
