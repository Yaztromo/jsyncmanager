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
// $Id: PADP.java,v 1.5 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.PrintStream;

// ==========================================================================

/** PADP class.
  * This class provides the black-box for handling PADP packets.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.5 $
  */

public class PADP extends Thread implements PacketTimerInterface, CMPDLPTransferInterface {
	private final int queueLength = 4;
	private SLP slpHandler;
	private volatile PacketTimer ackTimer;
	private volatile PacketTimer interPktTimer;
	private volatile PacketTimer tickleTimer;
	public static long ACK_TIMEOUT = 2000L;
	public static long IP_TIMEOUT = 10000L;

	// The following is a tri-state variable:
	//		0 - disconnected
	//		1 - suspended
	//		2 - connected
	private volatile int connectState=0;
	
	private byte transID;
	private PADP_Packet lastFragSent;
	private volatile PADPFragmentSet outputQueue;
	private volatile PADPFragmentSet inputQueue;
	private volatile GenericPacket readyPackets[];
	private volatile int readyQueueStart;
	private volatile int readyQueueEnd;
	private final int maxSendRetries = 10;
	private int retries;
	private boolean debugMode;
	private PrintStream out;
	private volatile boolean more;
	private volatile boolean tx;
	private static final long TICKLE_TIME = 3000L;

// ==========================================================================

public PADP(SLP slp) {
	transID = -1;
	lastFragSent = null;
	inputQueue = new PADPFragmentSet();
	readyPackets = new GenericPacket[4];
	readyQueueStart = 0;
	readyQueueEnd = 0;
	retries = 0;
	debugMode = false;
	out = System.out;
	more = false;
	tx = false;
	slpHandler = slp;
	setPriority(8);
	setDaemon(false);

	if(System.getProperty("jsyncman.padpdebug")!=null &&
      System.getProperty("jsyncman.padpdebug").toLowerCase().equals("true")) {
      enableDebugMode();
	}
} // end-constructor

// ==========================================================================

public void connect() {
	// we start in suspended mode - if we're already at this state
	// or better, just return
	if(connectState>=1) return;
	if(debugMode) out.println("[PADP] - Connecting to SLP layer.");
	inputQueue = new PADPFragmentSet();
	readyPackets = new GenericPacket[4];
	readyQueueStart = 0;
	readyQueueEnd = 0;
	slpHandler.connect();
	connectState = 1;
	start();
} // end-method

// --------------------------------------------------------------------------

public synchronized void disconnect() {
	ackTimer = null;
	interPktTimer = null;
	if(isAlive()) {
		interrupt();
		try {
			join();
		} catch(InterruptedException ex) {}
	}

	if(debugMode) out.println("[PADP] - Disconnecting from SLP layer...");
	slpHandler.disconnect();
	connectState--;
	notifyAll();
} // end-method

// --------------------------------------------------------------------------

public void enableDebugMode() {
	out.println("[PADP] > PADP Debugging Mode enabled.  Build 2002-10-31-0558");
	debugMode = true;
} // end-method

// --------------------------------------------------------------------------

protected void handleAbort(PADP_Packet padp_packet) {
	if(debugMode) out.println("[PADP] < Received Abort Packet...");
	selfDisconnect();
} // end-method

// --------------------------------------------------------------------------

protected void handleACK(PADP_Packet padp_packet) {
	if(debugMode) out.println("[PADP] < Received ACK packet...");
	if(lastFragSent != null && padp_packet.transactionID == lastFragSent.transactionID) {
		if(debugMode) out.println("[PADP] - Processing ACKnowledgement...");
		if(ackTimer!=null && ackTimer.isAlive()) ackTimer.interrupt();
		retries = 0;
		lastFragSent = null;

		if((padp_packet.flags & 0x20) == 32) {
			if(debugMode) out.println("[PADP] - PalmPilot out of memory error!  Disconnecting...");
			disconnect();
		}
	}

	if(outputQueue == null) return;
	PADP_Packet padp_packet1 = outputQueue.getNextFragment();

	if(padp_packet1 != null) {
		if(debugMode) out.println("[PADP] - Sending packet with size or offset " + (int)padp_packet1.packetSize);
      try {
         sendPacket(padp_packet1);
      } /* endtry */
      catch (NotConnectedException ex) {
         // Do nothing
      } /* endcatch */
	} else {
		outputQueue = null;
		synchronized(this) {
			if(debugMode) out.println("[PADP] - Notifing waiting send threads...");
			notifyAll();
		}
	}
} // end-method

// --------------------------------------------------------------------------

protected void handleData(PADP_Packet padp_packet) {
	if(debugMode) out.println("[PADP] < Received Data Packet...");
	if(interPktTimer != null && interPktTimer.isAlive()) interPktTimer.interrupt();
	interPktTimer = new PacketTimer(IP_TIMEOUT, this, debugMode);
	interPktTimer.start();
	sendAck(padp_packet);

	if((padp_packet.flags & 0xffffff80) == -128) {
		if(inputQueue.getSize() == 0) {
			if(debugMode) out.println("[PADP] - Adding fragment to start of input queue...");
			inputQueue.addFragment(padp_packet);
			if(ackTimer != null && ackTimer.isAlive()) ackTimer.interrupt();
			ackTimer = new PacketTimer(2000L, this, debugMode);
			ackTimer.start();
		} else {
			if(debugMode) out.println("[PADP] - Received out-of-order packet.");
			return;
		}
	} else {
		if(inputQueue.bytesReceived() == padp_packet.packetSize) {
			if(debugMode) out.println("[PADP] - Adding fragment " + (int)padp_packet.packetSize + " to input queue...");
			inputQueue.addFragment(padp_packet);
			if(ackTimer != null && ackTimer.isAlive()) ackTimer.interrupt();
			ackTimer = new PacketTimer(2000L, this, debugMode);
			ackTimer.start();
		} else {
			return;
		}
	}

	if((padp_packet.flags & 0x40) == 64) {
		try {
			if(debugMode) out.println("[PADP] - Rebuilding packet from " + inputQueue.getSize() + " fragments...");
			readyPackets[incReadyQueueEnd()] = inputQueue.rebuildPacket();
			inputQueue = new PADPFragmentSet();
			synchronized(this) {
				if(debugMode) out.println("[PADP] - Notifing waiting read threads that data is available...(Added to queue position " + (readyQueueEnd - 1 == -1 ? 4 : readyQueueEnd - 1) + ")");
				notifyAll();
			}
		} catch(PADP_QueueOverrunException padp_queueoverrunexception) {
			if(debugMode) out.println("[PADP] - Queue Overrun while rebuilding packet: " + padp_queueoverrunexception.toString());
			disconnect();
		}
	}
} // end-method

// --------------------------------------------------------------------------

protected void handleNACK(PADP_Packet padp_packet) {
	if(debugMode) out.println("[PADP] < Received NACK packet...");
} // end-method

// --------------------------------------------------------------------------

protected void handleTickle(PADP_Packet padp_packet) {
	if(debugMode) System.out.println("[PADP] < Received Tickle Packet...");
	if(interPktTimer!=null && interPktTimer.isAlive()) interPktTimer.interrupt();
	interPktTimer = new PacketTimer(IP_TIMEOUT, this, debugMode);
	interPktTimer.start();
} // end-method

// --------------------------------------------------------------------------

protected int incReadyQueueEnd() throws PADP_QueueOverrunException {
	int i = readyQueueEnd;
	if((readyQueueEnd + 1) % 4 == readyQueueStart) {
		throw new PADP_QueueOverrunException("Attempt to move Ready Queue end pointer over start pointer!");
	} else {
		readyQueueEnd = (readyQueueEnd + 1) % 4;
		return i;
	}
} // end-method

// --------------------------------------------------------------------------

protected int incReadyQueueStart() throws PADP_QueueOverrunException {
	int i = readyQueueStart;
	if(readyQueueStart == readyQueueEnd) {
		throw new PADP_QueueOverrunException("Attempt to move Ready Queue start pointer beyond end pointer!");
	} else {
		readyQueueStart = (readyQueueStart + 1) % 4;
		return i;
	}
} // end-method

// --------------------------------------------------------------------------

protected byte incTransID() {
	if(more) return transID;
	byte _tmp = transID;
	if(transID == -2) transID = 1;

	if(transID == 127) {
		transID = -128;
	} else {
		if(transID == -1) {
			transID = 1;
		} else {
			transID++;
		}
	}
	if(debugMode) out.println("[PADP] - Transaction ID is now " + UnsignedByte.intValue(transID));
	return transID;
} // end-method

// --------------------------------------------------------------------------

public boolean isConnected() {
	return connectState>0;
} // end-method

// --------------------------------------------------------------------------

protected PADP_Packet parsePADPacket(GenericPacket genericpacket) {
	if(debugMode) out.println("[PADP] - Parsing incoming PAD Packet...");
	PADP_Packet padp_packet = PADP_Packet.bytes2Packet(genericpacket.data);
	padp_packet.sourceSocket = genericpacket.source;
	padp_packet.destinationSocket = genericpacket.destination;
	padp_packet.transactionID = genericpacket.transactionID;
	return padp_packet;
} // end-method

// --------------------------------------------------------------------------

protected synchronized void processPacket(PADP_Packet padp_packet) {
	if(padp_packet.packetType == 2) {
		handleACK(padp_packet);
		return;
	}

	if(padp_packet.packetType == 4) {
		handleTickle(padp_packet);
		return;
	}
	
	if(padp_packet.packetType == 8) {
		handleAbort(padp_packet);
		return;
	}

	if(padp_packet.packetType == 3) {
		handleNACK(padp_packet);
		return;
	}

	if(padp_packet.packetType == 1) {
		handleData(padp_packet);
		return;
	} else {
		return;
	}
} // end-method

// --------------------------------------------------------------------------

public synchronized GenericPacket readPacket() throws NotConnectedException {
	if(connectState<1) throw new NotConnectedException("[PADP] - Not connected.");

	if (connectState>1) {
		interPktTimer = new PacketTimer(IP_TIMEOUT, this, debugMode);
		interPktTimer.start();
	}
	
	if(readyQueueStart == readyQueueEnd) {
		try {
			wait();
		} catch(InterruptedException ex) {
			if(debugMode) out.println("[PADP] - Read Packet wait interrupted!");
		}
	}

	if(connectState<2) throw new NotConnectedException("[PADP] - Connection was lost.");
	GenericPacket genericpacket;

	try {
		genericpacket = readyPackets[incReadyQueueStart()];
	} catch(PADP_QueueOverrunException ex) {
		if(debugMode) out.println("[PADP] - Queue overrun reading from the Ready Packet queue. (Queue pointer: " + readyQueueStart + ")");
		genericpacket = null;
	}
	return genericpacket;
} // end-method

// --------------------------------------------------------------------------

public void run() {
	if(debugMode) out.println("[PADP] - Incoming packet thread started...");

	while(connectState>0)  {
		if((lastFragSent != null) & (!tx)) {
			if(debugMode) out.println("[PADP] - Starting IPT thread. (State: " + interPktTimer.isAlive() + ")");
			if(interPktTimer == null) interPktTimer = new PacketTimer(IP_TIMEOUT, this, debugMode);

			if(!interPktTimer.isAlive()) {
				interPktTimer.start();
			} else {
				interPktTimer.interrupt();
				interPktTimer = new PacketTimer(IP_TIMEOUT, this, debugMode);
				interPktTimer.start();
			}
		}

		GenericPacket genericpacket;
		try {
			if(debugMode) out.println("[PADP] - Waiting to get next fragment from SLP layer...");
			genericpacket = slpHandler.readPacket();
		} catch(NotConnectedException ex) {
			if(debugMode) out.println("[PADP] - SLP layer lost connection.  Terminating read thread...");
			return;
		}

		if(debugMode) out.println("[PADP] < Incoming Packet received from SLP with Transaction ID " + UnsignedByte.intValue(genericpacket.transactionID) + ":");
		connectState=2;
		
		if(genericpacket.transactionID != transID) {
			if(debugMode) out.println("[PADP] < Received packet with transaction ID " + UnsignedByte.intValue(genericpacket.transactionID) + " while waiting for packet with transaction ID " + UnsignedByte.intValue(transID) + ".  Discarding packet...");
		} else {
			PADP_Packet padp_packet = parsePADPacket(genericpacket);
			if(debugMode) out.println("[PADP] - Received packet contains " + genericpacket.data.length + " bytes of data.");
			if(debugMode) out.println("[PADP] - Received packet size value: " + (int)padp_packet.packetSize + " bytes of data.");
			more = !(((padp_packet.flags & 0x40) == 64) | (padp_packet.packetType == 2));
			if(debugMode) out.println("[PADP] - Setting more to " + more + ".");
			processPacket(padp_packet);
		}
	}

	if(debugMode) out.println("[PADP] - PADP Read Thread ending...");
} // end-method

// --------------------------------------------------------------------------

protected synchronized void selfDisconnect() {
	if(connectState<1) return;
	if(ackTimer!=null && ackTimer.isAlive()) ackTimer.interrupt();
	if(interPktTimer!=null && interPktTimer.isAlive()) interPktTimer.interrupt();
	if(debugMode) out.println("[PADP] - Disconnecting from SLP layer...");
	slpHandler.disconnect();
	suspendConnection();
	notifyAll();
} // end-method

// --------------------------------------------------------------------------

protected void sendAck(PADP_Packet padp_packet) {
	if(debugMode) out.println("[PADP] > Sending ACKnowledgement...");
	PADP_Packet padp_packet1 = new PADP_Packet();
	padp_packet1.packetType = 2;
	padp_packet1.flags = padp_packet.flags;
	padp_packet1.packetSize = padp_packet.packetSize;
	padp_packet1.sourceSocket = padp_packet.destinationSocket;
	padp_packet1.destinationSocket = padp_packet.sourceSocket;
	padp_packet1.transactionID = padp_packet.transactionID;
	incTransID();

	try {
		slpHandler.writePacket(padp_packet1.packet2Bytes(), padp_packet1.sourceSocket, padp_packet1.destinationSocket, padp_packet1.transactionID);
	} catch(NotConnectedException ex) {
		if(debugMode) out.println("[PADP] > ACK not sent due to not connected exception.");
	}
} // end-method

// --------------------------------------------------------------------------

protected void sendPacket(PADP_Packet padp_packet) throws NotConnectedException {
	if(padp_packet == null) return;
	if(debugMode) out.println("[PADP] > Sending packet with transaction ID: " + (padp_packet.transactionID < 0 ? padp_packet.transactionID + 256 : padp_packet.transactionID));
	lastFragSent = padp_packet;

	try {
		slpHandler.writePacket(padp_packet.packet2Bytes(), padp_packet.sourceSocket, padp_packet.destinationSocket, padp_packet.transactionID);
	} catch(NotConnectedException ex) {
		if(debugMode) out.println("[PADP] - Connection to SLP layer lost.");
      throw ex;
	}

	padp_packet.sent = true;
	tx = true;
	interPktTimer.interrupt();

	if(ackTimer.isAlive()) {
		if(debugMode) out.println("[PADP] - Resetting ACK timer...(sendPacket)");
		try {
			if(ackTimer!=null && ackTimer.isAlive()) ackTimer.interrupt();
			ackTimer = new PacketTimer(2000L, this, debugMode);
			ackTimer.start();
		} catch(IllegalThreadStateException ex) {
			if(debugMode) out.println("[PADP] - sendPacket method encountered an exception while starting/resetting ACK timer.");
		}
	} else {
		if(debugMode) out.println("[PADP] - Starting ACK timer...(sendPacket)");
		try {
			ackTimer = new PacketTimer(2000L, this, debugMode);
			ackTimer.start();
		} catch(IllegalThreadStateException ex) {
			if(debugMode) out.println("[PADP] - sendPacket method encountered an exception while starting/resetting ACK timer.");
		}
	}
	tx = false;
} // end-method

// --------------------------------------------------------------------------

protected void sendTickle() {
	PADP_Packet padp_packet = new PADP_Packet((byte)4, (byte)-64, null, (byte)3, (byte)3, incTransID());
	if(debugMode) out.println("[PADP] > Sending Tickle...");
	try {
		slpHandler.writePacket(padp_packet.packet2Bytes(), padp_packet.sourceSocket, padp_packet.destinationSocket, padp_packet.transactionID);
	} catch(NotConnectedException ex) {
		if(debugMode) out.println("[PADP] - Tickle not sent due to not connected exception.");
	}
} // end-method

// --------------------------------------------------------------------------

public void setDebugOutputStream(PrintStream printstream) {
	out = printstream;
} // end-method

// --------------------------------------------------------------------------

public synchronized void startTickles() {
	if(debugMode) out.println("[PADP] - Enabling Tickles...");
	tickleTimer = new PacketTimer(3000L, this, false);
	tickleTimer.start();

	if(interPktTimer != null) {
		interPktTimer.interrupt();
		interPktTimer = null;
	}
} // end-method

// --------------------------------------------------------------------------

public synchronized void stopTickles() {
	if(debugMode) out.println("[PADP] - Disabling Tickles...");

	if (!(tickleTimer==null)) {
		if (tickleTimer.isAlive()) tickleTimer.interrupt();
		tickleTimer = null;
	}

	if(interPktTimer == null) {
		interPktTimer = new PacketTimer(IP_TIMEOUT, this, false);
		interPktTimer.start();
	}
} // end-method

// --------------------------------------------------------------------------

public synchronized void suspendConnection() {
	connectState=1;
	transID = -1;
	ackTimer = null;
	interPktTimer = null;
	notifyAll();
} // end-method

// --------------------------------------------------------------------------

public synchronized void timerExpired(PacketTimer packettimer) {
	if(ackTimer != null && packettimer == ackTimer) {
		if(debugMode) out.println("[PADP] - ACK Timer timed-out.  Retries=" + (retries + 1));

		if(retries == 10) {
			suspendConnection();
		} else {
			retries++;
			if(debugMode) out.println("[PADP] - Resending last packet...");
			if(lastFragSent == null) {
				if(debugMode) out.println("[PADP] - Warning - variable \"lastFragSent\" is null!");
				return;
			}
         try {
			   sendPacket(lastFragSent);
         } /* endtry */
         catch (NotConnectedException ex) {
            return;
         } /* endcatch */
		}
	}

	if(interPktTimer != null && packettimer == interPktTimer) {
		if(debugMode) out.println("[PADP] - Inter-packet timer timed out.  Suspending...");
		suspendConnection();
	}

	if(tickleTimer != null && packettimer == tickleTimer) {
		sendTickle();
		tickleTimer = new PacketTimer(3000L, this, false);
		tickleTimer.start();
	}
} // end-method

// --------------------------------------------------------------------------

/**
  * @param pkt jSyncManager.Protocol.GenericPacket
  */

public synchronized void transmitPacket(GenericPacket pkt) throws NotConnectedException, PADP_PacketTooBigException {
	transmitPacket(pkt.data, pkt.source, pkt.destination, false);
} // end-method

// --------------------------------------------------------------------------

public synchronized void transmitPacket(byte data[], byte hostSocket, byte serverSocket) throws NotConnectedException, PADP_PacketTooBigException {
	transmitPacket(data, hostSocket, serverSocket, false);
} // end-method

// --------------------------------------------------------------------------

protected synchronized void transmitPacket(byte data[], byte hostSocket, byte serverSocket, boolean flag) throws NotConnectedException, PADP_PacketTooBigException {
	if(connectState<1) throw new NotConnectedException("[PADP] - Connection was lost.");

	if(tickleTimer != null) {
		tickleTimer.interrupt();
		tickleTimer = null;
	}

	byte byte2 = flag ? -1 : incTransID();
	if(debugMode) out.println("[PADP] - transmitPacket called to transmit packet of length " + data.length + " with TID#" + (byte2 < 0 ? byte2 + 256 : byte2) + ".");

	try {
		outputQueue = PADPFragmentSet.fragmentPacket(data, hostSocket, serverSocket, byte2);
		if(debugMode) out.println("[PADP] - Fragmented packet into " + outputQueue.getSize() + " fragments.");
	} catch(Exception exception) {
		if(debugMode) out.println("[PADP] - Exception encountered while fragmenting packet: " + exception.toString());
		return;
	}

	try {
		sendPacket(outputQueue.getNextFragment());
		if(debugMode) out.println("[PADP] > Packet sent.");
	} catch(Exception exception1) {
		if(debugMode) out.println("[PADP] > Exception encountered while transmitting fragment: " + exception1.toString());
		return;
	}

	try {
		if(debugMode) out.println("[PADP] > Waiting for packet send to complete...");
		wait();
	} catch(Exception exception2) {
		if(debugMode) out.println("[PADP] - Exception encountered while waiting for transmit to complete: " + exception2.toString());
	}

	if(debugMode) out.println("[PADP] - transmitPacket() awakened.");

	if(connectState<2) throw new NotConnectedException("[PADP] - Connection was lost.");
	else return;
} // end-method

// ==========================================================================

} // end-class

