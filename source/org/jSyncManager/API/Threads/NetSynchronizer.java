// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: NetSynchronizer.java,v 1.3 2003/02/13 07:23:45 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Threads;

import org.jSyncManager.Conduit.*;
import org.jSyncManager.Transport.*;
import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Transport.*;
import java.util.*;
import java.io.*;
import java.net.*;

/**
  * This class encapsulates the jSyncManagers synchronization engine as
  * a seperate Runnable class, allowing it to be incorporated into multithreaded
  * applications which listen to multiple synchronization sockets at once.
  * It differs from the Synchronizer class in that it communicates with a remote
  * jSyncManager session over a TCP/IP based network.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/02/13 07:23:45 $.
  * @version $Revision: 1.3 $
  */
 
public class NetSynchronizer extends Synchronizer implements Runnable {
	private NetCMP_DLP_Server cmpDlp;
	private Socket socket;
	private JHotSync jhsManager;
	private SynchronizerListener listener;
/**
 * Insert the method's description here.
 * Creation date: (09/04/00 7:50:39 PM)
 * @param skt java.net.Socket
 * @param listener jSyncManager.Threads.SynchronizerListener
 */

public NetSynchronizer(Socket skt, SynchronizerListener listener) throws Exception {
	super();
	this.listener=listener;
	socket=skt;
	cmpDlp=new NetCMP_DLP_Server(skt);
	jhsManager=new JHotSync(cmpDlp);
}
/**
 * isModemListener method comment.
 */
public boolean isModemListener() {
	return false;
}
}
