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
// $Id: CMPDLPTransferInterface.java,v 3.3 2004/08/16 03:10:30 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

// ==========================================================================

/**
 * CMP-DLP protocol transfer interface.
 * This interface needs to be implemented by any protocol that sits underneath the CMP-DLP layer.
 * @author Brad BARCLAY &gt;bbarclay@jsyncmanager.org&lt;
 * @author Last modified by: $Author: yaztromo $.
 * @version $Revision: 3.3 $
 */

public interface CMPDLPTransferInterface {

// ==========================================================================

/** Method to be called to initialize the connection.
  */
public void connect();

// --------------------------------------------------------------------------

/** Reads a packet from the underlying communication subsystem.
  * @return A GenericPacket object containing the read data.
  */
public GenericPacket readPacket() throws NotConnectedException;

// --------------------------------------------------------------------------

/** Transmits a packet to the underlying communication subsystem.
  * @param data the data to transmit.
  * @param srcSocket the socket that was the source of this data (may be ignored).
  * @param destSocket the socket that is the intended destination of this data (may be ignored).
  */
public void transmitPacket(byte[] data, byte srcSocket, byte destSocket) throws NotConnectedException, PADP_PacketTooBigException;

// --------------------------------------------------------------------------

/** Disconnects the connection to the underlying communication subsystem.
  */
public void disconnect();

// --------------------------------------------------------------------------

/** Suspends access to the underlying communication subsystem.
  */
public void suspendConnection();

// --------------------------------------------------------------------------

/** Tests the state of the protocol connection.
  * @return <B>true</B> if this protocol layer is connected, <B>false</B> otherwise.
  */
public boolean isConnected();

// --------------------------------------------------------------------------

/** Sets the use of long packets.
  * @param flag <B>true</B> if we should use long packet support, <B>false</B> otherwise.
  */
void useLongPackets(boolean flag);

// ==========================================================================

} // end-interface

