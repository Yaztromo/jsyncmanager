// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: PADP.java,v 3.11 2004/10/12 20:37:30 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.*;
import java.io.*;

// ==========================================================================

/** The Packet Assembly/Disassembly Protocol Handler class.
  * This class provides the black-box for handling PADP packets.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/12 20:37:30 $.
  * @version $Revision: 3.11 $
  */
public class PADP extends Thread implements PacketTimerInterface, CMPDLPTransferInterface {
   /** The default queue length.                                           */
   public static final int DEFAULT_QUEUE_LENGTH = 4;

   /** The default length for all PADP I/O queues.                         */
   private static int queueLength = DEFAULT_QUEUE_LENGTH;

   /** The underlying SLP handler for all packet I/O.                      */
   private SLP slpHandler;

   /** The current packet acknowledgement timer.                           */
   private volatile PacketTimer ackTimer;

   /** The current inter-packet timer.                                     */
   private volatile PacketTimer interPktTimer;

   /** The current tickle timer.                                           */
   private volatile PacketTimer tickleTimer;

   /** The default packet acknowledgement timeout.
     * If a sent packet isn't acknowledged via an ACK packet within this time,
     * an attampt will be made to resend it.
     */
   public static long ACK_TIMEOUT = 2000L;

   /** The default inter-packet timeout.
     * If no packets are received within this time, the connection is assumed to have been lost.
     * To prevent the other end from timing out, use tickle packets.
     */
   public static long IP_TIMEOUT = 10000L;

   /** The disconnected state value.                                       */
   public static final int STATE_DISCONNECTED   = 0;

   /** The suspended state value.                                          */
   public static final int STATE_SUSPENDED      = 1;

   /** The connected state value.                                          */
   public static final int STATE_CONNECTED      = 2;
   
   /** A field to store the connection state.
     * This is a tri-state flag.  Set to STATE_DISCONNECTED if the protocol stack isn't
     * listening for PADP packets, STATE_SUSPENDED if we're listening but haven't detected a connection yet,
     * and STATE_CONNECTED if we have an active PADP connection.
     * @see PADP#STATE_DISCONNECTED
     * @see PADP#STATE_SUSPENDED
     * @see PADP#STATE_CONNECTED
     */
   private volatile int connectState=STATE_DISCONNECTED;
   
   /** The transaction ID for the next packet.                             */
   private byte transID=SLP_Packet.FIRST_TRANSACTION_ID;

   /** The last PADP fragment that was transmitted.
     * We keep this around in the event that an acknowledgement isn't received,
     * so we can resend it.
     */
   private PADP_Packet lastFragSent=null;

   /** The fragment set that represents the output queue.                  */
   private volatile PADPFragmentSet outputQueue;

   /** The fragment set that represents the input queue.                   */
   private volatile PADPFragmentSet inputQueue = new PADPFragmentSet();

   /** A queue to hold packets that have been received                     */
   //private volatile GenericPacket readyPackets[] = new GenericPacket[queueLength];
   private CircularQueue readyPackets;

   /** The maximum number of attempts that should be made to resend 
     * a packet before giving up and assuming the connection has been lost.
     */
   private final int maxSendRetries = 10;

   /** The current retry counter.                                          */
   private int retries=0;

   /** The packet dump flag, used to determine wether or not to dump packet I/O data.
     * Set to <b>true</b> if you want packet handler debugging data to be dumped, 
     * <b>false</b> otherwise (default: false).
     */
   private boolean debugMode=false;

   /** The print stream to use for the output of packet debug information, if it's enabled.
     */
   private PrintStream out=System.out;

   /** A flag to denote that we're waiting for more data.                  */
   private volatile boolean more=false;

   /** A flag to denote that we're actively attempting to transmit data.   */
   private volatile boolean tx=false;

   /** The interval at which to send tickle packets to the remote end.     */
   private static final long TICKLE_TIME = 3000L;

   /** A flag to denote whether or not we're using long packet support.    */
   private boolean useLongPackets = false;

// ==========================================================================

   static {
      try {
         queueLength = Integer.parseInt(System.getProperty("jsyncman.queuelength"));
      } /* endtry */
      catch (NumberFormatException e) {
         queueLength=DEFAULT_QUEUE_LENGTH;
      } /* endcatch */
   } // end-static

// ==========================================================================

/** Creates a new instance of the PADP handler.
  * @param slp the underlying SLP packet handler.
  */
public PADP(SLP slp) {
   readyPackets = new CircularQueue(queueLength);
   slpHandler = slp;
   setPriority(8);
   setDaemon(false);

   if(System.getProperty("jsyncman.padpdebug")!=null &&
      System.getProperty("jsyncman.padpdebug").toLowerCase().equals("true")) {
      enableDebugMode();
   }
} // end-constructor

// ==========================================================================

/** Connects to the underlying protocol stack to start a communication session,
  * if we're not already connected.
  * Initially, we'll be put into "suspended" mode, until a connection is 
  * initialized from the remote end.
  */
public void connect() {
   // we start in suspended mode - if we're already at this state
   // or better, just return
   if(connectState>=STATE_SUSPENDED) return;
   if(debugMode) out.println("[PADP] - Connecting to SLP layer.");
   inputQueue = new PADPFragmentSet();
   readyPackets.clear();
   //readyQueueStart = 0;
   //readyQueueEnd = 0;
   slpHandler.connect();
   connectState = STATE_SUSPENDED;
   start();
} // end-method

// --------------------------------------------------------------------------

/** Disconnect from the remote end, putting us into suspended mode.
  */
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

/** Enable packet debug mode.                                              */
public void enableDebugMode() {
      String debugOutFilename = System.getProperty("jsyncman.debugoutfile");
   if (debugOutFilename!=null) {
      try {
         FileOutputStream fos = new FileOutputStream(debugOutFilename+"_padp");
         out = new PrintStream(fos);
      } catch (FileNotFoundException e) {
         out = System.out;
         out.println("[PADP] - Unable to open the specified output file.  Using standard out.");
      } // end-catch
   } // end-if

   out.println("[PADP] - PADP Debugging Mode enabled.  Build $Date: 2004/10/12 20:37:30 $");
   debugMode = true;
} // end-method

// --------------------------------------------------------------------------

/** Handle an abort packet received from the remote end.
  * @param pkt the packet that was received.
  */
protected void handleAbort(PADP_Packet pkt) {
   if(debugMode) out.println("[PADP] < Received Abort Packet...");
   selfDisconnect();
} // end-method

// --------------------------------------------------------------------------

/** Handle an ACKnowledgement packet received from the remote end.
  * @param pkt the packet that was received.
  */
protected void handleACK(PADP_Packet pkt) {
   if(debugMode) out.println("[PADP] < Received ACK packet...");
   if(lastFragSent != null && pkt.transactionID == lastFragSent.transactionID) {
      if(debugMode) out.println("[PADP] - Processing ACKnowledgement...");
      if(ackTimer!=null && ackTimer.isAlive()) ackTimer.interrupt();
      retries = 0;
      lastFragSent = null;

      if((pkt.flags & PADP_Packet.OUT_OF_MEMORY) == PADP_Packet.OUT_OF_MEMORY) {
         if(debugMode) out.println("[PADP] - Handheld out of memory error!  Disconnecting...");
         disconnect();
      }
   }

   if(outputQueue == null) return;
   PADP_Packet pkt1 = outputQueue.getNextFragment();

   if(pkt1 != null) {
      if(debugMode) out.println("[PADP] - Sending packet with size or offset " + (int)pkt1.packetSize);
      try {
         sendPacket(pkt1);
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

/** Handle a data packet received from the remote end.
  * @param pkt the packet that was received.
  */
protected void handleData(PADP_Packet pkt) {
   if(debugMode) out.println("[PADP] < Received Data Packet.");
   if(interPktTimer != null && interPktTimer.isAlive()) interPktTimer.interrupt();
   interPktTimer = new PacketTimer(IP_TIMEOUT, this, debugMode);
   interPktTimer.start();
   sendAck(pkt);

   if(pkt.hasFlag(PADP_Packet.FIRST_FRAGMENT)) {
      if(inputQueue.getSize() == 0) {
         if(debugMode) out.println("[PADP] - Adding fragment to start of input queue.");
         inputQueue.addFragment(pkt);
         if(ackTimer != null && ackTimer.isAlive()) ackTimer.interrupt();
         ackTimer = new PacketTimer(2000L, this, debugMode);
         ackTimer.start();
      } else {
         if(debugMode) out.println("[PADP] - Received out-of-order packet.");
         return;
      }
   } else {
      if(inputQueue.bytesReceived() == pkt.packetSize) {
         if(debugMode) out.println("[PADP] - Adding fragment " + (int)pkt.packetSize + " to input queue.");
         inputQueue.addFragment(pkt);
         if(ackTimer != null && ackTimer.isAlive()) ackTimer.interrupt();
         ackTimer = new PacketTimer(2000L, this, debugMode);
         ackTimer.start();
      } else {
         return;
      }
   }

   if (pkt.hasFlag(PADP_Packet.LAST_FRAGMENT)) {
      try {
         if(debugMode) out.println("[PADP] - Rebuilding packet from " + inputQueue.getSize() + " fragments.");
         readyPackets.addElement(inputQueue.rebuildPacket());
         inputQueue = new PADPFragmentSet();
         synchronized(this) {
            if(debugMode) out.println("[PADP] - Notifing waiting read threads that data is available...");
            notifyAll();
         }
      } catch(CircularQueueOverrunException ex) {
         if(debugMode) out.println("[PADP] - Queue Overrun while rebuilding packet: " + ex.toString());
         disconnect();
      }
   }
} // end-method

// --------------------------------------------------------------------------

/** Handle a Negative ACKnowledgement packet received from the remote end.
  * Note that NACK packets are no longer supported by the HotSync protocol.
  * Thus, we don't actually process this packet type.
  * @param pkt the packet that was received.
  */
protected void handleNACK(PADP_Packet pkt) {
   if(debugMode) out.println("[PADP] < Received NACK packet...");
} // end-method

// --------------------------------------------------------------------------

/** Handle a tickle packet received from the remote end.
  * @param pkt the packet that was received.
  */
protected void handleTickle(PADP_Packet pkt) {
   if(debugMode) System.err.println("[PADP] < Received Tickle Packet...");
   if(interPktTimer!=null && interPktTimer.isAlive()) interPktTimer.interrupt();
   interPktTimer = new PacketTimer(IP_TIMEOUT, this, debugMode);
   interPktTimer.start();
} // end-method

// --------------------------------------------------------------------------

/** Increments the transaction ID.
  * Note that the transaction ID wraps.  If we hit 0xFE, we wrap back to 0x01.
  * @return the new transaction ID.
  */
protected byte incTransID() {
   if(more) return transID;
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

/** Checks to see if this protocol is currently connected.
  * @return <b>true</b> if we're in STATE_SUSPENDED or STATE_CONNECTED, <b>false</b> otherwise.
  */
public boolean isConnected() {
   return connectState>STATE_DISCONNECTED;
} // end-method

// --------------------------------------------------------------------------

/** Converts an incoming GenericData packet into a PAD_Packet instance.
  * @param data the incoming GenericPacket.
  * @return the PADP_Packet object representing the data from the GenericPacket object.
  */
protected PADP_Packet parsePADPacket(GenericPacket data) {
   if(debugMode) out.println("[PADP] - Parsing incoming PAD Packet.");
   PADP_Packet pkt = PADP_Packet.bytes2Packet(data.data);
   pkt.sourceSocket = data.source;
   pkt.destinationSocket = data.destination;
   pkt.transactionID = data.transactionID;
   return pkt;
} // end-method

// --------------------------------------------------------------------------

/** Processes an incoming packet.
  * @param pkt the incoming packet to be processed.
  */
protected synchronized void processPacket(PADP_Packet pkt) {
   switch (pkt.packetType) {
   case PADP_Packet.DATA:
      handleData(pkt);
      break;
   case PADP_Packet.ACK:
      handleACK(pkt);
      break;
   case PADP_Packet.NACK:
      handleNACK(pkt);
      break;
   case PADP_Packet.TICKLE:
      handleTickle(pkt);
      break;
   case PADP_Packet.ABORT:
      handleAbort(pkt);
      break;
   default: 
     break;
   } /* endswitch */
} // end-method

// --------------------------------------------------------------------------

/** Reads a packet from the ready queue.
  * Calls to this method will block until a packet is available in the ready queue.
  * @return the GenericPacket containing the data within the next PAD Packet.
  * @exception NotConnectedException thrown if we're not connected, or the connection is lost.
  */
public synchronized GenericPacket readPacket() throws NotConnectedException {
   if(connectState<STATE_SUSPENDED) throw new NotConnectedException("[PADP] - Not connected.");

   if (connectState>STATE_SUSPENDED) {
      interPktTimer = new PacketTimer(IP_TIMEOUT, this, debugMode);
      interPktTimer.start();
   }
   
   if(readyPackets.isQueueEmpty()) {
      try {
         wait();
      } catch(InterruptedException ex) {
         if(debugMode) out.println("[PADP] - Read Packet wait interrupted!");
      }
   }

   if(connectState<STATE_CONNECTED) throw new NotConnectedException("[PADP] - Connection was lost.");
   GenericPacket data;

   try {
      data = (GenericPacket)readyPackets.getNextElement();
   } catch(CircularQueueUnderrunException ex) {
      if(debugMode) out.println("[PADP] - Queue underrun reading from the Ready Packet queue.");
      data = null;
   }
   return data;
} // end-method

// --------------------------------------------------------------------------

/** Runs the input queue thread.
  * @see <A HREF="http://java.sun.com/j2se/1.3/docs/api/java/lang/Thread.html#run()">java.lang.Thread.run()</A>
  */
public void run() {
   if(debugMode) out.println("[PADP] - Incoming packet thread started...");

   while(connectState>STATE_DISCONNECTED)  {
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

      GenericPacket data;
      try {
         if(debugMode) out.println("[PADP] - Waiting to get next fragment from SLP layer...");
         data = slpHandler.readPacket();
      } catch(NotConnectedException ex) {
         if(debugMode) out.println("[PADP] - SLP layer lost connection.  Terminating read thread...");
         return;
      }

      connectState=STATE_CONNECTED;
      
      if(data.transactionID != transID) {
         if(debugMode) out.println("[PADP] < Received packet with transaction ID " + UnsignedByte.intValue(data.transactionID) + " while waiting for packet with transaction ID " + UnsignedByte.intValue(transID) + ".  Discarding packet...");
      } else {
         if(debugMode) out.println("[PADP] < Received packet.");
         PADP_Packet pkt = parsePADPacket(data);
         if (debugMode) out.println(pkt.toString());
         more = !(pkt.hasFlag(PADP_Packet.LAST_FRAGMENT) | (pkt.packetType == PADP_Packet.ACK));
         if(debugMode) out.println("[PADP] - Setting more to " + more + ".");
         processPacket(pkt);
      }
   }

   if(debugMode) out.println("[PADP] - PADP Read Thread ending...");
} // end-method

// --------------------------------------------------------------------------

/** An internal method for handling disconnects that are caused by inter-packet timeouts
  * or by a retry overrun.
  */
protected synchronized void selfDisconnect() {
   if(connectState<STATE_SUSPENDED) return;
   if(ackTimer!=null && ackTimer.isAlive()) ackTimer.interrupt();
   if(interPktTimer!=null && interPktTimer.isAlive()) interPktTimer.interrupt();
   if(debugMode) out.println("[PADP] - Disconnecting from SLP layer...");
   slpHandler.disconnect();
   suspendConnection();
   notifyAll();
} // end-method

// --------------------------------------------------------------------------

/** Send an ACKnowledgement packet for a received packet.
  * @param pkt the packet that we wish to acknowledge.
  */
protected void sendAck(PADP_Packet pkt) {
   if(debugMode) out.println("[PADP] > Sending ACKnowledgement with TID#"+(pkt.transactionID < 0 ? pkt.transactionID + 256 : pkt.transactionID)+"...");
   PADP_Packet pkt1 = new PADP_Packet();
   pkt1.packetType = PADP_Packet.ACK;
   pkt1.flags = pkt.flags;
   pkt1.packetSize = pkt.packetSize;
   pkt1.sourceSocket = pkt.destinationSocket;
   pkt1.destinationSocket = pkt.sourceSocket;
   pkt1.transactionID = pkt.transactionID;
   incTransID();

   try {
      slpHandler.writePacket(pkt1.packet2Bytes(), pkt1.sourceSocket, pkt1.destinationSocket, pkt1.transactionID);
   } catch(NotConnectedException ex) {
      if(debugMode) out.println("[PADP] > ACK not sent due to not connected exception.");
   }
} // end-method

// --------------------------------------------------------------------------

/** Sends a packet to the underlying SLP protocol handler.
  * @param pkt the packet object to send.
  * @exception NotConnectedException thrown if we're not connected, 
  * or if the connection is lost during processing.
  */
protected void sendPacket(PADP_Packet pkt) throws NotConnectedException {
   if(pkt == null) return;
   if(debugMode) out.println("[PADP] > Sending packet...");
   if(debugMode) out.println(pkt.toString());
   
   lastFragSent = pkt;

   try {
      slpHandler.writePacket(pkt.packet2Bytes(), pkt.sourceSocket, pkt.destinationSocket, pkt.transactionID);
   } catch(NotConnectedException ex) {
      if(debugMode) out.println("[PADP] - Connection to SLP layer lost.");
      throw ex;
   }

   pkt.sent = true;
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

/** Sends a tickle packet.
  */
protected void sendTickle() {
   PADP_Packet pkt = new PADP_Packet(PADP_Packet.TICKLE, (byte)(PADP_Packet.FIRST_FRAGMENT | PADP_Packet.LAST_FRAGMENT) , null, (byte)3, (byte)3, incTransID());
   if(debugMode) out.println("[PADP] > Sending Tickle...");
   try {
      slpHandler.writePacket(pkt.packet2Bytes(), pkt.sourceSocket, pkt.destinationSocket, pkt.transactionID);
   } catch(NotConnectedException ex) {
      if(debugMode) out.println("[PADP] - Tickle not sent due to not connected exception.");
   }
} // end-method

// --------------------------------------------------------------------------

/** Sets the print stream that debug packet data should be sent to, if enabled.
  * @param stream the PrintStream object to use for debug data output.
  */
public void setDebugOutputStream(PrintStream stream) {
   out = stream;
} // end-method

// --------------------------------------------------------------------------

/** Start the tickle packet sending process.
  */
public synchronized void startTickles() {
   if(debugMode) out.println("[PADP] - Enabling Tickles...");
   tickleTimer = new PacketTimer(TICKLE_TIME, this, false);
   tickleTimer.start();

   if(interPktTimer != null) {
      interPktTimer.interrupt();
      interPktTimer = null;
   }
} // end-method

// --------------------------------------------------------------------------

/** Stop the tickle packet sending process.
  */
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

/** Suspend the connection.
  * Suspending the connection causes the protocol stack to disconnect from the remote end,
  * but allows it to remain an active listener for new incoming connections.
  */
public synchronized void suspendConnection() {
   connectState=STATE_SUSPENDED;
   transID = -1;
   ackTimer = null;
   interPktTimer = null;
   notifyAll();
} // end-method

// --------------------------------------------------------------------------

/** A timer expirey handler.
  * This method is called by a PacketTimer if it expires.
  * @see PacketTimerInterface#timerExpired
  * @param packettimer the timer object that expired.
  */
public synchronized void timerExpired(PacketTimer packettimer) {
   if(ackTimer != null && packettimer == ackTimer) {
      if(debugMode) out.println("[PADP] - ACK Timer timed-out.  Retries=" + (retries + 1));

      if(retries == maxSendRetries) {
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
      tickleTimer = new PacketTimer(TICKLE_TIME, this, false);
      tickleTimer.start();
   }
} // end-method

// --------------------------------------------------------------------------

/** Transmit a packet to the underlying SLP protocol layer.
  * Calls to this method causes the data to be fragmented (if required) and transmitted via PADP.
  * @param pkt the packet of data to be wrapped in a PADP packet (or packets) and transmitted.
  * @exception NotConnectedException thrown if we're not connected, or the connection is lost.
  * @exception PADP_PacketTooBigException if the packet being sent exceeds the maximum packet size.
  */
public synchronized void transmitPacket(GenericPacket pkt) throws NotConnectedException, PADP_PacketTooBigException {
   transmitPacket(pkt.data, pkt.source, pkt.destination, false);
} // end-method

// --------------------------------------------------------------------------

/** Transmit a packet to the underlying SLP protocol layer.
  * Calls to this method causes the data to be fragmented (if required) and transmitted via PADP.
  * @param data the packet of data to be wrapped in a PADP packet (or packets) and transmitted.
  * @param hostSocket the host socket the data is being sent from.
  * @param serverSocket the server socket to send this data to.
  * @exception NotConnectedException thrown if we're not connected, or the connection is lost.
  * @exception PADP_PacketTooBigException if the packet being sent exceeds the maximum packet size.
  */
public synchronized void transmitPacket(byte data[], byte hostSocket, byte serverSocket) throws NotConnectedException, PADP_PacketTooBigException {
   transmitPacket(data, hostSocket, serverSocket, false);
} // end-method

// --------------------------------------------------------------------------

/** Transmit a packet to the underlying SLP protocol layer.
  * Calls to this method causes the data to be fragmented (if required) and transmitted via PADP.
  * @param data the packet of data to be wrapped in a PADP packet (or packets) and transmitted.
  * @param hostSocket the host socket the data is being sent from.
  * @param serverSocket the server socket to send this data to.
  * @param flag <b>true</b> if this is the first packet, <b>false</b> otherwise.
  * @exception NotConnectedException thrown if we're not connected, or the connection is lost.
  * @exception PADP_PacketTooBigException if the packet being sent exceeds the maximum packet size.
  */
protected synchronized void transmitPacket(byte data[], byte hostSocket, byte serverSocket, boolean flag) throws NotConnectedException, PADP_PacketTooBigException {
   if(connectState<STATE_SUSPENDED) throw new NotConnectedException("[PADP] - Connection was lost.");

   if(tickleTimer != null) {
      tickleTimer.interrupt();
      tickleTimer = null;
   }

   byte transID = flag ? -1 : incTransID();
   if(debugMode) out.println("[PADP] - transmitPacket called to transmit packet of length " + data.length + " with TID#" + (transID < 0 ? transID + 256 : transID) + ".");

   try {
      outputQueue = PADPFragmentSet.fragmentPacket(data, hostSocket, serverSocket, transID, useLongPackets);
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

   if(connectState<STATE_CONNECTED) throw new NotConnectedException("[PADP] - Connection was lost.");
   else return;
} // end-method

// --------------------------------------------------------------------------

/** Sets the use of long packets.
  * @param flag <B>true</B> if we should use long packet support, <B>false</B> otherwise.
  */
public void useLongPackets(boolean flag) {
   useLongPackets = flag;
} // end-method

// ==========================================================================

} // end-class
