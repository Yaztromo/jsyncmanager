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
// $Id: NetCMP_DLP_Client.java,v 1.5 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.net.*;
import java.io.*;

// ==========================================================================

/**
  * This class provides CMP_DLP functionality to the client side of a
  * network synchronization routine.  
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.5 $
  */

public class NetCMP_DLP_Client extends CMP_DLP {
	private Socket socket;
	public InetAddress remoteAddress;
	public static final int REMOTE_PORT = 27123;
	private ObjectOutputStream oos=null;
	private ObjectInputStream ois=null;

// ..........................................................................

	class SendThread extends Thread {
		public void run() {
			GenericPacket pkt;
			while(true) {
				try {
					pkt=padpHandler.readPacket();
					oos.writeObject(pkt);
				} catch (Exception e1) {
					connected=false;
					return;
				} /* endcatch */
			} /* endwhile */
		} // end-inner-method
	} // end-inner-class

// ..........................................................................

	class ReceiveThread extends Thread {
		public void run() {
			GenericPacket pkt;
			while(true) {
				try {
					pkt=(GenericPacket)ois.readObject();
					padpHandler.transmitPacket(pkt.data, pkt.source, pkt.destination);
				} catch (Exception e) {
					connected=false;
					return;
				} /* endcatch */
			} /* endwhile */
		} // end-inner-method
	} // end-inner-class

	private SendThread sendThread=new SendThread();
	private ReceiveThread receiveThread=new ReceiveThread();

// ==========================================================================

/**
 * NetCMP_DLP_Client constructor comment.
 * @param padp jSyncManager.Protocol.PADP
 */
public NetCMP_DLP_Client(PADP padp, InetAddress serverAddress) {
	super(padp);
	remoteAddress=serverAddress;
	PADP.ACK_TIMEOUT = 10000L;
	PADP.IP_TIMEOUT = 60000L;
} // end-constructor

// ==========================================================================

public void connect() throws NotConnectedException {
	super.connect();

	// Create a connection to the server
	try {
		socket=new Socket(remoteAddress, REMOTE_PORT);
		oos=new ObjectOutputStream(socket.getOutputStream());
		ois=new ObjectInputStream(socket.getInputStream());
		sendThread.start();
		receiveThread.start();
	} catch (Exception e) {
		throw new NotConnectedException(e.toString());
	}
} // end-method

// --------------------------------------------------------------------------

/**
 * Insert the method's description here.
 * Creation date: (09/04/00 3:17:05 PM)
 */
public void disconnect(char reasonCode) {
	super.disconnect(reasonCode);
	try {
		oos.close();
		ois.close();
		socket.close();
	} catch (IOException e) {}
} // end-method

// ==========================================================================

} // end-class

