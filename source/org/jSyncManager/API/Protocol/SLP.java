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
// $Id: SLP.java,v 1.4 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Transport.SLPTransportInterface;
import org.jSyncManager.API.Transport.TransportException;
import org.jSyncManager.Transport.DebugTransport;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.PrintStream;

// ==========================================================================

/** SLP class.
  * This class provides the black-box for handling SLP packets.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.4 $
  */

public class SLP {

// ..........................................................................

	// --- Output Handler Class begins
	class OutputHandler extends Thread {
		public void run() {
			while(connected) {
				try {
					SLP_Packet nextPktObj = outputQueue[incOutputQueueStart()];
					byte nextPkt[] = nextPktObj.packet2Bytes(true);
					if(debugMode) {
						StringBuffer stringbuffer = new StringBuffer("");
						stringbuffer.append("[SLP]  > Writing packet: \n");
						stringbuffer.append(nextPktObj.toString());
						System.out.println(stringbuffer.toString());
					}
               if (this.interrupted()) {
                  // This thread has been interrupted -- abort output.
                  continue;
               } /* endif */
					transport.writeBytes(nextPkt);
					if(debugMode) out.println("[SLP]  > Output Handler wrote packet containing " + nextPkt.length + " bytes.");
				} catch(SLP_QueueOverrunException ex) {
					if(debugMode) out.println("[SLP]  > Output handler suspending...");
					synchronized(this) {
						try {
							wait();
						} catch (InterruptedException e) {
							// Do nothing
						} finally {
							if(debugMode) out.println("[SLP]  > Output Handler resuming...");
						}
					}
				}
			}
		}
	} // end-inner-class
	// --- Output Handler Class ends

// ..........................................................................

	// --- Input Handler Class begins	
	class InputHandler extends Thread {
		public void run() {
			boolean flag = false;
			boolean flag1 = false;
			boolean flag2 = false;
			boolean flag3 = false;
			boolean flag5 = false;
			boolean flag7 = false;
			boolean flag9 = false;
			while(connected) {
				boolean flag4 = false;
				boolean flag6 = false;
				boolean flag8 = false;
				SLP_Packet slp_packet = new SLP_Packet();
				while(!((flag4 & flag6) & flag8)) {
					boolean flag10 = false;
					byte byte0 = transport.readByte();
					if(byte0 == SLP_Packet.PREAMBLE[0]) {
						flag4 = true;
						flag10 = true;
					}
					if(byte0 == SLP_Packet.PREAMBLE[1]) {
						flag10 = true;
						if(flag4 & (!flag6)) {
							flag6 = true;
						} else {
							flag4 = false;
							flag6 = false;
						}
					}
					if(byte0 == SLP_Packet.PREAMBLE[2]) {
						flag10 = true;
						if(flag6 & (!flag8)) {
							flag8 = true;
						} else {
							flag4 = false;
							flag6 = false;
							flag8 = false;
						}
					}
					if(!flag10) {
						flag4 = false;
						flag6 = false;
						flag8 = false;
					}
				}

				if(debugMode) out.println("[SLP]  < Found valid preamble (Receiving Packet).");
				slp_packet.destinationSocket = transport.readByte();
				slp_packet.sourceSocket = transport.readByte();
				slp_packet.packetType = transport.readByte();
				byte byte1 = transport.readByte();
				byte byte3 = transport.readByte();
				slp_packet.bodySize = (char)(UnsignedByte.intValue(byte1) * 256 + UnsignedByte.intValue(byte3));
				if(debugMode) out.println("[SLP]  - Header says this packet contains " + (int)slp_packet.bodySize + " bytes of data. (Size bytes: " + byte1 + ", " + byte3 + ")");
				slp_packet.transactionID = transport.readByte();
				slp_packet.checksum = transport.readByte();
				if(!slp_packet.checkHeaderChecksum()) {
					if(debugMode) out.println("[SLP]  - Received packet with checksum mismatch error. (Expecting " + slp_packet.calcHeaderChecksum() + ", but got " + slp_packet.checksum + ").");
					if(debugMode) out.println("[SLP]  - Header data follows: ");
					if(debugMode) out.println("[SLP]  - \tPreamble: \t\tBE EF ED");
					if(debugMode) out.println("[SLP]  -\tDestination:\t" + slp_packet.destinationSocket);
					if(debugMode) out.println("[SLP]  -\tSource:\t\t\t" + slp_packet.sourceSocket);
					if(debugMode) out.println("[SLP]  -\tType:\t\t\t" + slp_packet.packetType);
					if(debugMode) out.println("[SLP]  -\tBody Size:\t\t" + (int)slp_packet.bodySize);
					if(debugMode) out.println("[SLP]  -\tTransaction ID:\t" + slp_packet.transactionID);
					if(debugMode) out.println("[SLP]  -\tChecksum:\t\t" + slp_packet.checksum);
				} else {
					slp_packet.data = new byte[slp_packet.bodySize];
					for(char c = 0; c < slp_packet.bodySize; c++) slp_packet.data[c] = transport.readByte();
					byte byte2 = transport.readByte();
					byte byte4 = transport.readByte();
					slp_packet.CRC = (char)(UnsignedByte.intValue(byte2) * 256 + UnsignedByte.intValue(byte4));
					if(!slp_packet.checkCRC()) {
						if(debugMode) {
							out.println("[SLP]  < Received packet with CRC mismatch error. (Expecting " + (int)slp_packet.calcCRC() + ", but got " + (int)slp_packet.CRC + ".  Individual bytes: " + UnsignedByte.toString(byte2) + " " + UnsignedByte.toString(byte4) + ").");
							StringBuffer stringbuffer = new StringBuffer("[SLP] > Packet data containing incorrect CRC as follows: \n");
							stringbuffer.append(slp_packet.toString());
							out.println(stringbuffer.toString());
						}
					} else {
						if (debugMode) {
							StringBuffer stringbuffer = new StringBuffer("[SLP]  < Received packet: \n");
							stringbuffer.append(slp_packet.toString());
							out.println(stringbuffer.toString());
						}
						switch(slp_packet.packetType) {
							case 0: /* '\0' */
								handleSystemPacket(slp_packet);
								break;

							case 1: /* '\001' */
								handleCMPPacket(slp_packet);
								break;

							case 2: /* '\002' */
								handlePADPacket(slp_packet);
								break;

							case 3: /* '\003' */
								handleTestPacket(slp_packet);
								break;
						}
					}
				}
			}

		}
	} // end-inner-class
	// --- Input Handler Class ends	

// ..........................................................................

	// Class variables
	public static final byte DEBUG_SOCKET = 0;
	public static final byte CONSOLE_SOCKET = 1;
	public static final byte REMOTE_UI_SOCKET = 2;
	public static final byte DLP_SOCKET = 3;
	public static final byte FIRST_SOCKET = 4;
	public static byte NEXT_SOCKET = 4;
	public static boolean ENABLE_PKT_DUMP = false;

	// Object Variables
	private final int queueLength = 4;
	private SLPTransportInterface transport;
	private volatile boolean connected;
	private boolean debugMode;
	private SLP_Packet outputQueue[];
	private SLP_Packet inputQueue[];
	private int outputQueueStart = 0;
	private int outputQueueEnd = 0;
	private int inputQueueStart = 0;
	private int inputQueueEnd = 0;
	private OutputHandler outputThread;
	private InputHandler inputThread;
	private PrintStream out = System.out;

// ==========================================================================

public SLP(SLPTransportInterface slptransportinterface) {
	connected = false;
	debugMode = false;
	outputQueue = new SLP_Packet[queueLength];
	inputQueue = new SLP_Packet[queueLength];
	outputThread = new OutputHandler();
	inputThread = new InputHandler();

   if (System.getProperty("jsyncman.slptransportdebug")!=null 
      && System.getProperty("jsyncman.slptransportdebug").toLowerCase().equals("true")) {
         try {
            transport=new DebugTransport(slptransportinterface);
         } /* endtry */
         catch (Throwable e) {
            System.err.println("[SLP] - Unable to initialize the DebugTransport.  Bypassing...");
            transport = slptransportinterface;
         } /* endcatch */
   } else {
	  transport = slptransportinterface;
   } /* endif */

	inputThread.setDaemon(true);
	outputThread.setDaemon(true);
	inputThread.setPriority(7);
	outputThread.setPriority(7);

	if(System.getProperty("jsyncman.slpdebug")!=null) {
		ENABLE_PKT_DUMP=System.getProperty("jsyncman.slpdebug").toLowerCase().equals("true");
	}

	if (ENABLE_PKT_DUMP) enableDebugMode();
} // end-constructor

// ==========================================================================

public synchronized void connect() {
	try {
		outputQueueStart = 0;
		outputQueueEnd = 0;
		inputQueueStart = 0;
		inputQueueEnd = 0;
		transport.open();
		connected = true;
	} catch(TransportException ex) {
		out.println("[SLP]  - Unable to open connection to the transport interface!\n"+ex.toString());
		out.println("[SLP]  - Aborting SLP read thread...");
		return;
	}

	outputThread.start();
	inputThread.start();
} // end-method

// --------------------------------------------------------------------------

public synchronized void disconnect() {
	if(!connected) return;
	if(debugMode) out.println("[SLP]  - SLP received disconnect command...");
	connected = false;

   for (int i=0;i<queueLength;i++) {
      outputQueue[i]=null;
      inputQueue[i]=null;
   } /* endfor */

	try {
		synchronized(outputThread) {
			if(debugMode) out.println("[SLP]  - Stopping output thread...");
			outputThread.interrupt();
		}

		synchronized(inputThread) {
			if(debugMode) out.println("[SLP]  - Stopping input thread...");
			inputThread.interrupt();
		}

		if(debugMode) out.println("[SLP]  - All threads stopped...closing transport...");
		transport.close();
		if(debugMode) out.println("[SLP]  - Stop complete.");
	} catch(Exception exception) {
		out.println("*** Unable to close the connection to the transport: " + exception.toString());
	}
} // end-method

// --------------------------------------------------------------------------

public synchronized void enableDebugMode() {
	out.println("[SLP]  > SLP Debugging Mode enabled.  Build 2002-10-31-0536");
	debugMode = true;
} // end-method

// --------------------------------------------------------------------------

protected void handleCMPPacket(SLP_Packet slp_packet) {
	if(debugMode) {
		out.println("[SLP]  > Received CMP packet...");
		out.println("*** CMP_PACKET type received by SLP Protocol Manager Class.");
		out.println("*** This packet type is no longer valid.  Please upgrade your");
		out.println("*** PalmPilot to the latest ROM revision to avoid this error.");
	}
} // end-method

// --------------------------------------------------------------------------

protected synchronized void handlePADPacket(SLP_Packet slp_packet) {
	if(debugMode) out.println("[SLP]  > Received PAD Packet...");
	if(slp_packet.packetType != 2) return;

	try {
		if(debugMode) out.println("[SLP]  > Putting packet in queue pos: " + inputQueueEnd);
		inputQueue[incInputQueueEnd()] = slp_packet;
		if(debugMode) out.println("[SLP]  > Notifing threads waiting on input...");
		notifyAll();
	} catch(SLP_QueueOverrunException ex) {
		if(debugMode) out.println("[SLP]  > SLP Input Queue Overrun!");
		disconnect();
	}
} // end-method

// --------------------------------------------------------------------------

protected void handleSystemPacket(SLP_Packet slp_packet) {
	if(debugMode) out.println("[SLP]  > Received System Packet...");

	if(slp_packet.packetType != 0) return;
	else return;
} // end-method

// --------------------------------------------------------------------------

protected void handleTestPacket(SLP_Packet slp_packet) {
	if(slp_packet.packetType != 3) return;
	else return;
} // end-method

// --------------------------------------------------------------------------

protected int incInputQueueEnd() throws SLP_QueueOverrunException {
	int i = inputQueueEnd;
	if((inputQueueEnd + 1) % 4 == inputQueueStart) throw new SLP_QueueOverrunException("[SLP]  - Attempt to move Input Queue end pointer over start pointer!");
	inputQueueEnd = (inputQueueEnd + 1) % 4;
	if(debugMode) out.println("[SLP]  - Incrementing Input Queue End Ptr from " + i + " to " + inputQueueEnd);
	return i;
} // end-method

// --------------------------------------------------------------------------

protected int incInputQueueStart() throws SLP_QueueOverrunException {
	int i = inputQueueStart;
	if(inputQueueStart == inputQueueEnd) throw new SLP_QueueOverrunException("Attempt to move start pointer beyond end pointer!");
	inputQueueStart = (inputQueueStart + 1) % 4;
	if(debugMode) out.println("[SLP]  - Incrementing Receive Start Ptr from " + i + " to " + inputQueueStart);
	return i;
} // end-method

// --------------------------------------------------------------------------

protected int incOutputQueueEnd() throws SLP_QueueOverrunException {
	int i = outputQueueEnd;
	if((outputQueueEnd + 1) % 4 == outputQueueStart) throw new SLP_QueueOverrunException("[SLP]  - Attempt to move Output Queue end pointer over start pointer!");
	outputQueueEnd = (outputQueueEnd + 1) % 4; 
	if(debugMode) out.println("[SLP]  - Incrementing Output Queue End Ptr from " + i + " to " + outputQueueEnd);
	return i;
} // end-method

// --------------------------------------------------------------------------

protected int incOutputQueueStart() throws SLP_QueueOverrunException {
	int i = outputQueueStart;
	if(outputQueueStart == outputQueueEnd) throw new SLP_QueueOverrunException("[SLP]  - Attempt to move Output Queue start pointer beyond end pointer!");
	outputQueueStart = (outputQueueStart + 1) % 4;
	if(debugMode) out.println("[SLP]  - Incrementing Output Queue Start Ptr from " + i + " to " + outputQueueStart);
	return i;
} // end-method

// --------------------------------------------------------------------------

public synchronized GenericPacket readPacket() throws NotConnectedException {
	if(!connected) throw new NotConnectedException("[SLP]  - No connection.");

	do {
		try {
			return inputQueue[incInputQueueStart()].getGenericPacket();
		} catch(SLP_QueueOverrunException ex) {} 
		
		try {
			wait();
		} catch(InterruptedException ex) {
			throw new NotConnectedException("[SLP]  - No connection.");
		}
	} while(true);
} // end-method

// --------------------------------------------------------------------------

public void setDebugOutputStream(PrintStream printstream) {
	out = printstream;
} // end-method

// --------------------------------------------------------------------------

public synchronized void writePacket(byte abyte0[], byte byte0, byte byte1, byte byte2) throws NotConnectedException {
	if(!connected) throw new NotConnectedException("[SLP]  - Not connected.");
	if(debugMode) out.println("[SLP]  > Processing packet for transmission...");
	SLP_Packet slp_packet = new SLP_Packet();
	slp_packet.destinationSocket = byte1;
	slp_packet.sourceSocket = byte0;
	slp_packet.packetType = 2;
	slp_packet.bodySize = (char)(abyte0.length & 0xffff);
	slp_packet.transactionID = byte2;
	slp_packet.checksum = slp_packet.calcHeaderChecksum();
	slp_packet.data = abyte0;
	slp_packet.CRC = slp_packet.calcCRC();

	try {
		outputQueue[incOutputQueueEnd()] = slp_packet;
		//outputThread.resume();
		synchronized(outputThread) {
			outputThread.notify();
		}
	} catch(SLP_QueueOverrunException ex) {
		if(debugMode) out.println("[SLP]  > Unable to send packet - output queue full!");
		disconnect();
	}
} // end-method

// ==========================================================================

} // end-class

