// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package jSyncManager;

import java.rmi.*;

/** This interface defines the RMI Remote exposed methods for the 
 * jSyncManager Server.
 * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
 * @author Lost modified by: $Author$ on $Date$.
 * @version $Revision$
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
