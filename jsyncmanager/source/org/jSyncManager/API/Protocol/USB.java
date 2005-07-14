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
// $Id: USB.java,v 3.11 2005/02/18 16:01:44 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import org.jSyncManager.API.Transport.*;
import java.io.*;

// ==========================================================================

/** USB packet handler class.
  * This class handles the sending and receiving of USB packets to and from the connected
  * USB device.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * @author Last modified by: $Author: yaztromo $.
  * @version $Revision: 3.11 $
  */

public class USB implements CMPDLPTransferInterface {
   /** The initial transaction ID for packets.                    */
   public static final byte INITIAL_TRANSACTION_ID = (byte)0xFF;

   /** The transaction ID of this packet.                         */
   protected byte transactionID = (byte)0;

   /** The transport to use for data I/O.                         */
   protected USBTransportInterface transport = null;

   /** The connection state.
     * Set to <b>true</b> if we're connected to the transport, <b>false</b> otherwise.
     */
   protected boolean connected=false;

   /** A field to enable or disable debugging output.
     * Set to <b>true</b> if you want debugging output,
     * otherwise sot to <b>false</b> <i>(default)</i>.
     */
   protected boolean debugMode = false;

   /** The print stream to use for packet dumping.
     * The default is System.out.
     * @see USB#debugMode
     * @see <A HREF="http://java.sun.com/j2se/1.3/docs/api/java/lang/System.html#out">java.lang.System.err</A>
     */
	private PrintStream out = System.out;

// ==========================================================================

/** USB protocol handler constructor.
  */
public USB(USBTransportInterface usbTransport) {
   transport=usbTransport;

   if(System.getProperty("jsyncman.padpdebug")!=null &&
      System.getProperty("jsyncman.padpdebug").toLowerCase().equals("true")) {
      enableDebugMode();
   } /* endif */

} // end-constructor

// ==========================================================================

/** Method to be called to initialize the connection.
  */
public void connect() {
   if (connected) return;
   transactionID = 0;
   try {
      transport.open();
      connected=true;
   } /* endtry */
   catch (TransportException e) {
      out.println("[USB] - "+e.toString());
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Enables debug mode, providing packet output to the set PrintStream.
  */
public synchronized void enableDebugMode() {
   String debugOutFilename = System.getProperty("jsyncman.debugoutfile");
   if (debugOutFilename!=null) {
      try {
         FileOutputStream fos = new FileOutputStream(debugOutFilename+"_usb");
         out = new PrintStream(fos);
      } catch (FileNotFoundException e) {
         out = System.out;
         out.println("[USB]  - Unable to open the specified output file.  Using standard out.");
      } // end-catch
   } // end-if

	out.println("[USB]  - USB Debugging Mode enabled.  Build $Date: 2005/02/18 16:01:44 $");
	debugMode = true;

} // end-method

// --------------------------------------------------------------------------

/** Reads a packet from the underlying communication subsystem.
  * @return A GenericPacket object containing the read data.
  */
public GenericPacket readPacket() throws NotConnectedException {
   if (!connected) throw new NotConnectedException();

   byte header[]=new byte[6];
   byte data[];
   int i;

   // Read 6 bytes to get the packet header
   for (i=0;i<6;i++) {
      try {
         header[i]=transport.readByte();
      } catch (TransportException e) {
         throw new NotConnectedException();
      } // end-catch
   } /* endfor */

   // Create a new USB_Packet instance
   USB_Packet pkt=USB_Packet.bytes2Packet(header, null);

   // Read the data
   data=new byte[pkt.packetSize];

   for (i=0;i<pkt.packetSize;i++) {
      try {
         data[i]=transport.readByte();
      } catch (TransportException e) {
         throw new NotConnectedException();
      } // end-catch
   } /* endfor */
   pkt.data=data;

   // We can ignore the source and destination sockets
   GenericPacket gPkt=new GenericPacket(pkt.data, SLP.DLP_SOCKET, SLP.DLP_SOCKET);

   if (debugMode) out.println(pkt.toString());

   return gPkt;
} // end-method

// --------------------------------------------------------------------------

/** Transmits a packet to the underlying communication subsystem.
  * @param data the data to transmit.
  * @param srcSocket the socket that was the source of this data (may be ignored).
  * @param destSocket the socket that is the intended destination of this data (may be ignored).
  */
public void transmitPacket(byte[] data, byte srcSocket, byte destSocket)  throws NotConnectedException, PADP_PacketTooBigException {
   if (!connected) throw new NotConnectedException();

   USB_Packet pkt=new USB_Packet(USB_Packet.DATA, transactionID++, data);
   byte[] pktData=pkt.packet2Bytes();
   
   byte[] temp1 = new byte[6];
   System.arraycopy(pktData, 0, temp1, 0, temp1.length);
   
   byte[] temp2 = new byte[pktData.length-6];
   System.arraycopy(pktData, 6, temp2, 0, temp2.length);
   
   try {
      transport.writeBytes(pktData);
      //transport.writeBytes(temp1);
      //transport.writeBytes(temp2);
   } catch (TransportException e) {
      throw new NotConnectedException();
   } // end-catch

   if (debugMode) {
      out.println("[USB] > ---------------------------------------------------------------------");
      out.println(UnsignedByte.toString(pktData, pktData.length));
   } /* endif */

} // end-method

// --------------------------------------------------------------------------

/** Disconnects the connection to the underlying communication subsystem.
  */
public void disconnect() {
   try {
      if (connected) transport.close();
      connected=false;
   } /* endtry */
   catch (TransportException e) {
      out.println(e);
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Suspends access to the underlying communication subsystem.
  * This needs to close the existing transport, and then reopen it.
  */

public void suspendConnection() {
   if (!connected) return;
   transactionID = (byte)0;
   disconnect();
   connect();   
} // end-method

// --------------------------------------------------------------------------

/** Tests the state of the protocol connection.
  * @return <B>true</B> if this protocol layer is connected, <B>false</B> otherwise.
  */
public boolean isConnected() {
   return connected;
} // end-method

// --------------------------------------------------------------------------

/** Sets the use of long packets.
  * As this protocol always uses long packets anyhow, calling this method in this class is a no-op.
  * It's implemented here as it's part of the implemented interface.
  * @param flag <B>true</B> if we should use long packet support, <B>false</B> otherwise.
  */
public void useLongPackets(boolean flag) {
   // Do nothing
} // end-method

// ==========================================================================

} // end-class
