// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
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
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.Threads;

import jSyncManager.*;
import jSyncManager.GUIParts.*;
import jSyncManager.Conduit.*;
import jSyncManager.Protocol.*;
import jSyncManager.Protocol.Util.*;
import jSyncManager.Transport.*;
import java.util.*;
import java.io.*;
import java.net.*;

/**
  * This class encapsulates the jSyncManagers synchronization engine as
  * a seperate Runnable class, allowing it to be incorporated into multithreaded
  * applications which listen to multiple synchronization sockets at once.
  * It differs from the Synchronizer class in that it communicates with a remote
  * jSyncManager session over a TCP/IP based network.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/02 08:27:01 $.
  * @version $Revision: 1.2 $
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
