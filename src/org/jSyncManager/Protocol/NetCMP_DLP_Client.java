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

package jSyncManager.Protocol;

import java.net.*;
import java.io.*;

/**
  * This class provides CMP_DLP functionality to the client side of a
  * network synchronization routine.  
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class NetCMP_DLP_Client extends CMP_DLP {
	private Socket socket;
	public InetAddress remoteAddress;
	public static final int REMOTE_PORT = 27123;
	private ObjectOutputStream oos=null;
	private ObjectInputStream ois=null;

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
				}
			}
		}
	}

	class ReceiveThread extends Thread {
		public void run() {
			GenericPacket pkt;
			while(true) {
				try {
					pkt=(GenericPacket)ois.readObject();
					padpHandler.transmitPacket(pkt);
				} catch (Exception e) {
					connected=false;
					return;
				}
			}
		}
	}

	private SendThread sendThread=new SendThread();
	private ReceiveThread receiveThread=new ReceiveThread();
/**
 * NetCMP_DLP_Client constructor comment.
 * @param padp jSyncManager.Protocol.PADP
 */
public NetCMP_DLP_Client(PADP padp, InetAddress serverAddress) {
	super(padp);
	remoteAddress=serverAddress;
	PADP.ACK_TIMEOUT = 10000L;
	PADP.IP_TIMEOUT = 60000L;
}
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
}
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
}
}
