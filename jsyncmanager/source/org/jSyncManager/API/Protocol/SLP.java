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
// $Id: SLP.java,v 3.10 2004/10/20 08:58:44 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Transport.SLPTransportInterface;
import org.jSyncManager.API.Transport.TransportException;
import org.jSyncManager.Transport.DebugTransport;
import org.jSyncManager.API.Tools.*;
import java.io.*;

// ==========================================================================

/** The Serial Link Protocol Handler class.
  * This class provides the black-box for handling SLP packets.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/20 08:58:44 $.
  * @version $Revision: 3.10 $
  */

public class SLP {

// ..........................................................................

   // --- Output Handler Class begins
   /** The SLP Output Handler class.
     * This inner class is an extension of Thread that will handle all SLP output
     * to the underlying transport within its own threadspace.
     */
   class OutputHandler extends Thread {
      /** The body of the thread, handling output of packet data as it becomes available.
        * @see <A HREF="http://java.sun.com/j2se/1.3/docs/api/java/lang/Thread.html#run()">java.lang.Thread.run()</A>
        */
      public void run() {
         while(connected) {
            try {
               SLP_Packet nextPktObj = (SLP_Packet)outputQueue.getNextElement();
               byte nextPkt[] = nextPktObj.packet2Bytes(true);
               if(debugMode) {
                  StringBuffer stringbuffer = new StringBuffer("");
                  stringbuffer.append("[SLP]  > Writing packet: \n");
                  stringbuffer.append(nextPktObj.toString());
                  System.err.println(stringbuffer.toString());
               }
               if (Thread.interrupted()) {
                  // This thread has been interrupted -- abort output.
                  continue;
               } /* endif */

               try {
                  transport.writeBytes(nextPkt);
               } catch (TransportException e) {
               } // end-catch

               if(debugMode) out.println("[SLP]  > Output Handler wrote packet containing " + nextPkt.length + " bytes.");
            } catch(CircularQueueUnderrunException ex) {
               if(debugMode) out.println("[SLP]  > Output handler suspending...");
               synchronized(this) {
                  try {
                     wait();
                  } catch (InterruptedException e) {
                     // Do nothing
                  } finally {
                     if(debugMode) out.println("[SLP]  > Output Handler resuming...");
                  } // end-catch
               } // end-synchronized
            } // end-catch
         } // end-while
      } // end-method
   } // end-inner-class
   // --- Output Handler Class ends

// ..........................................................................

   // --- Input Handler Class begins   
   /** The SLP Input Handler class.
     * This inner class is an extension of Thread that will handle all SLP input
     * from the underlying transport within its own threadspace.
     */
   class InputHandler extends Thread {
      /** The body of the thread, handling input of packet data as it becomes available.
        * @see <A HREF="http://java.sun.com/j2se/1.3/docs/api/java/lang/Thread.html#run()">java.lang.Thread.run()</A>
        */
      public void run() {
         byte byte0 = 0;
         byte byte1 = 0;
         byte byte2 = 0;
         byte byte3 = 0;
         byte byte4 = 0;
         
         while(connected) {
            boolean flag1 = false;
            boolean flag2 = false;
            boolean flag3 = false;
            SLP_Packet slp_packet = new SLP_Packet();
            while(!((flag1 & flag2) & flag3)) {
               boolean flag4 = false;
               
               try {
                  byte0 = transport.readByte();
               } catch (TransportException e) {
               } // end-catch
                  
               if(byte0 == SLP_Packet.PREAMBLE[0]) {
                  flag1 = true;
                  flag4 = true;
               } // end-if
               if(byte0 == SLP_Packet.PREAMBLE[1]) {
                  flag4 = true;
                  if(flag1 & (!flag2)) {
                     flag2 = true;
                  } else {
                     flag1 = false;
                     flag2 = false;
                  } // end-if
               } // end-if
               if(byte0 == SLP_Packet.PREAMBLE[2]) {
                  flag4 = true;
                  if(flag2 & (!flag3)) {
                     flag3 = true;
                  } else {
                     flag1 = false;
                     flag2 = false;
                     flag3 = false;
                  } // end-if
               } // end-if
               if(!flag4) {
                  flag1 = false;
                  flag2 = false;
                  flag3 = false;
               } // end-if
            } // end-while

            if(debugMode) out.println("[SLP]  < Found valid preamble (Receiving Packet).");
            
            try {
               slp_packet.destinationSocket = transport.readByte();
               slp_packet.sourceSocket = transport.readByte();
               slp_packet.packetType = transport.readByte();
               byte1 = transport.readByte();
               byte3 = transport.readByte();
            } catch (TransportException e) {
            } // end-catch

            slp_packet.bodySize = UnsignedByte.unsignedBytes2Char(byte1, byte3);
            if(debugMode) out.println("[SLP]  - Header says this packet contains " + (int)slp_packet.bodySize + " bytes of data. (Size bytes: " + byte1 + ", " + byte3 + ")");
            
            try {
               slp_packet.transactionID = transport.readByte();
               slp_packet.checksum = transport.readByte();
            } catch (TransportException e) {
            } // end-catch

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
               
               try {
                  for(char c = 0; c < slp_packet.bodySize; c++) slp_packet.data[c] = transport.readByte();
                  byte2 = transport.readByte();
                  byte4 = transport.readByte();
               } catch (TransportException e) {
               } // end-catch

               slp_packet.CRC = UnsignedByte.unsignedBytes2Char(byte2, byte4);
               if(!slp_packet.checkCRC()) {
                  if(debugMode) {
                     out.println("[SLP]  < Received packet with CRC mismatch error. (Expecting " + (int)slp_packet.calcCRC() + ", but got " + (int)slp_packet.CRC + ".  Individual bytes: " + UnsignedByte.toString(byte2) + " " + UnsignedByte.toString(byte4) + ").");
                     StringBuffer stringbuffer = new StringBuffer("[SLP] > Packet data containing incorrect CRC as follows: \n");
                     stringbuffer.append(slp_packet.toString());
                     out.println(stringbuffer.toString());
                  } // end-if
               } else {
                  if (debugMode) {
                     StringBuffer stringbuffer = new StringBuffer("[SLP]  < Received packet: \n");
                     stringbuffer.append(slp_packet.toString());
                     out.println(stringbuffer.toString());
                  } // end-if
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
                  } // end-switch
               } // end-if
            } // end-if
         } // end-while
      } // end-method
   } // end-inner-class
   // --- Input Handler Class ends   

// ..........................................................................

   // Class variables
   /** The debug socket.                                                   */
   public static final byte DEBUG_SOCKET = 0;

   /** The console socket.                                                 */
   public static final byte CONSOLE_SOCKET = 1;

   /** The remote UI socket.                                               */
   public static final byte REMOTE_UI_SOCKET = 2;

   /** The Desktop Link Protocol Socket
     * Note:  all standard data synchronization occurs within the DLP socket.
     */
   public static final byte DLP_SOCKET = 3;

   /** The first available user socket.                                    */
   public static final byte FIRST_SOCKET = 4;

   /** The next available socket value.                                    */
   public static byte NEXT_SOCKET = 4;

   /** A field to flag wether or not packet dumping should be enabled for all
     * SLP protocol handler instances.
     * This packet dump field is set to <b>false</b> by default.
     */
   public static boolean ENABLE_PKT_DUMP = false;

   // Object Variables
   /** The default I/O queue length.                                       */
   private static int queueLength = PADP.DEFAULT_QUEUE_LENGTH;

   /** The transport to use for all SLP data I/O.                          */
   private SLPTransportInterface transport;

   /** A flag to denote the connection state.
     * This will be set to <b>true</b> if the protocol is connected to the remote end,
     * <b>false</b> otherwise.
     */
   private volatile boolean connected = false;

   /** The debug mode flag.
     * Set to <b>true</b> if you'd like to dump packet data 
     * to a PrintStream, <b>false</b> otherwise (default: false).
     */
   private boolean debugMode = false;

   /** The SLP Output Packet Queue.                                        */
   private CircularQueue outputQueue;

   /** The SLP Input Packet Queue.                                         */
   private CircularQueue inputQueue;

   /** A handle to an active instance of the OutputThread inner class.     */
   private OutputHandler outputThread = new OutputHandler();;

   /** A handle to an active instance of the InputThread inner class.      */
   private InputHandler inputThread = new InputHandler();;

   /** The print stream to use for packet dumping.
     * The default is System.out.
     * @see SLP#debugMode
     * @see <A HREF="http://java.sun.com/j2se/1.3/docs/api/java/lang/System.html#out">java.lang.System.err</A>
     */
   private PrintStream out = System.out;

// ==========================================================================

   static {
      try {
         queueLength = Integer.parseInt(System.getProperty("jsyncman.queuelength"));
      } /* endtry */
      catch (NumberFormatException e) {
         queueLength=PADP.DEFAULT_QUEUE_LENGTH;
      } /* endcatch */
   } // end-static

// ==========================================================================

/** Construct a new SLP protocol handler using the specified transport.
  * @param trans an initialized transport to use for data I/O.
  */
public SLP(SLPTransportInterface trans) {
   if (System.getProperty("jsyncman.slptransportdebug")!=null 
      && System.getProperty("jsyncman.slptransportdebug").toLowerCase().equals("true")) {
         try {
            transport=new DebugTransport(trans);
         } /* endtry */
         catch (Throwable e) {
            System.err.println("[SLP] - Unable to initialize the DebugTransport.  Bypassing...");
            e.printStackTrace(System.err);
            transport = trans;
         } /* endcatch */
   } else {
     transport = trans;
   } /* endif */

   inputQueue = new CircularQueue(queueLength);
   outputQueue = new CircularQueue(queueLength);

   inputThread.setDaemon(true);
   outputThread.setDaemon(true);
   inputThread.setPriority(7);
   outputThread.setPriority(7);

   if(System.getProperty("jsyncman.slpdebug")!=null) {
      ENABLE_PKT_DUMP=System.getProperty("jsyncman.slpdebug").toLowerCase().equals("true");
   } // end-if

   if (ENABLE_PKT_DUMP) enableDebugMode();
} // end-constructor

// ==========================================================================

/** Initialize the connection to the remote SLP provider.
  * When called, this method will cause the protocol stack to start listening to
  * the transport for a connection, followed by SLP packet data.
  */
public synchronized void connect() {
   try {
      transport.open();
      connected = true;
   } catch(TransportException ex) {
      out.println("[SLP]  - Unable to open connection to the transport interface!\n"+ex.toString());
      out.println("[SLP]  - Aborting SLP read thread...");
      return;
   } // end-catch

   outputThread.start();
   inputThread.start();
} // end-method

// --------------------------------------------------------------------------

/** Disconnects the protocol stack from the underlying transport.
  * Calling this method will disengage the SLP protocol handler from the transport.
  */
public synchronized void disconnect() {
   if(!connected) return;
   if(debugMode) out.println("[SLP]  - SLP received disconnect command...");
   connected = false;

   outputQueue.clear();
   inputQueue.clear();

   try {
      synchronized(outputThread) {
         if(debugMode) out.println("[SLP]  - Stopping output thread...");
         outputThread.interrupt();
      } // end-synchronized

      synchronized(inputThread) {
         if(debugMode) out.println("[SLP]  - Stopping input thread...");
         inputThread.interrupt();
      } // end-synchronized

      if(debugMode) out.println("[SLP]  - All threads stopped...closing transport...");
      transport.close();
      if(debugMode) out.println("[SLP]  - Stop complete.");
   } catch(Exception exception) {
      out.println("*** Unable to close the connection to the transport: " + exception.toString());
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Enables debug mode, providing packet output to the set PrintStream.
  */
public synchronized void enableDebugMode() {
   String debugOutFilename = System.getProperty("jsyncman.debugoutfile");
   if (debugOutFilename!=null) {
      try {
         FileOutputStream fos = new FileOutputStream(debugOutFilename+"_slp");
         out = new PrintStream(fos);
      } catch (FileNotFoundException e) {
         out = System.out;
         out.println("[SLP]  - Unable to open the specified output file.  Using standard out.");
      } // end-catch
   } // end-if

   out.println("[SLP]  - SLP Debugging Mode enabled.  Build $Date: 2004/10/20 08:58:44 $");
   debugMode = true;
} // end-method

// --------------------------------------------------------------------------

/** A handler for CMP packets.
  * CMP Packets encapsulated in SLP have not been valid since HotSync 1.0.  This method is called if
  * a CMP packet has been received, and causes an error to be written if debugmode is enabled.
  * Otherwise, the packet is discarded with no further processing.
  * If you need to do CMP I/O, use the CMP_DLP class to do it via PADP.
  * @param pkt the SLP packet received.
  * @see CMP_DLP
  */
protected void handleCMPPacket(SLP_Packet pkt) {
   if(debugMode) {
      out.println("[SLP]  > Received CMP packet...");
      out.println("*** CMP_PACKET type received by SLP Protocol Manager Class.");
      out.println("*** This packet type is no longer valid.  Please upgrade your");
      out.println("*** PalmPilot to the latest ROM revision to avoid this error.");
   } // end-if
} // end-method

// --------------------------------------------------------------------------

/** A handler for PAD Packets.
  * This method is called when a PADP packet has been received.
  * @param pkt the SLP packet received.
  */
protected synchronized void handlePADPacket(SLP_Packet pkt) {
   if(debugMode) out.println("[SLP]  > Received PAD Packet...");
   if(pkt.packetType != 2) return;

   try {
      inputQueue.addElement(pkt);
      if(debugMode) out.println("[SLP]  > Notifing threads waiting on input...");
      notifyAll();
   } catch(CircularQueueOverrunException ex) {
      if(debugMode) out.println("[SLP]  > SLP Input Queue Overrun!");
      disconnect();
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** A handler for System Packets.
  * This method is called when a System packet has been received.
  * This class currently doesn't do anything with system packets, other than to discard them.
  * @param pkt the SLP packet received.
  */
protected void handleSystemPacket(SLP_Packet pkt) {
   if(debugMode) out.println("[SLP]  > Received System Packet...");
} // end-method

// --------------------------------------------------------------------------

/** A handler for Test Packets.
  * This method is called when a test packet has been received.
  * Test packets are sent by the handheld as a part of the SLP wakeup process at the start
  * of a serial synchronization operation.  They are always ignored.
  * @param pkt the SLP packet received.
  */
protected void handleTestPacket(SLP_Packet pkt) {
   if(debugMode) out.println("[SLP]  > Received Test Packet...");
} // end-method

// --------------------------------------------------------------------------

/** Reads the next packet from the input queue.
  * If the protocol stack is connected, a call to this method will return either the 
  * next element in the input queue, or will block until there is a packet in the queue to return.
  * @return the data contained within the next read packet.
  * @exception NotConnectedException thrown if the SLP protocol isn't corrected when 
  * this method is called, or if the connection is lost while waiting for the next packet.
  */
public synchronized GenericPacket readPacket() throws NotConnectedException {
   if(!connected) throw new NotConnectedException("[SLP]  - No connection.");

   do {
      try {
         return ((SLP_Packet)inputQueue.getNextElement()).getGenericPacket();
      } catch(CircularQueueUnderrunException ex) {} 
      
      try {
         wait();
      } catch(InterruptedException ex) {
         throw new NotConnectedException("[SLP]  - No connection.");
      } // end-catch
   } while(true);
} // end-method

// --------------------------------------------------------------------------

/** Sets the print stream to use for debug output.
  * By default, this class will direct all output to System.err.  However,
  * this can be overridden by calling this method.
  * @param stream the PrintStream object to use for debug output.
  */
public void setDebugOutputStream(PrintStream stream) {
   out = stream;
} // end-method

// --------------------------------------------------------------------------

/** Writen a packet of data via the SLP protocol to the other end of the transfer.
  * @param data the data to be encapsulated in an SLP_Packet object and placed in the output queue.
  * @param src the source socket.
  * @param dest the destination socket.
  * @param transID the transaction ID for the packet.
  * @exception NotConnectedException thrown if the SLP handler isn't connected to a remote SLP system,
  * or if the connection is lost during packet processing.
  */
public synchronized void writePacket(byte data[], byte src, byte dest, byte transID) throws NotConnectedException {
   if(!connected) throw new NotConnectedException("[SLP]  - Not connected.");
   if(debugMode) out.println("[SLP]  > Processing packet for transmission...");
   SLP_Packet pkt = new SLP_Packet();
   pkt.destinationSocket = dest;
   pkt.sourceSocket = src;
   pkt.packetType = 2;
   pkt.bodySize = (char)(data.length & 0xffff);
   pkt.transactionID = transID;
   pkt.checksum = pkt.calcHeaderChecksum();
   pkt.data = data;
   pkt.CRC = pkt.calcCRC();

   try {
      outputQueue.addElement(pkt);
      synchronized(outputThread) {
         outputThread.notify();
      } // end-synchronized
   } catch(CircularQueueOverrunException ex) {
      if(debugMode) out.println("[SLP]  > Unable to send packet - output queue full!");
      disconnect();
   } // end-catch
} // end-method

// ==========================================================================

} // end-class
