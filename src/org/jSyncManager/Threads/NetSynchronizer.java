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
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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
