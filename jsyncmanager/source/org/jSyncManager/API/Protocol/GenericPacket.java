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
// $Id: GenericPacket.java,v 3.0001 2003/10/29 19:39:16 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

// ==========================================================================

/** The GenericPacket class.
  * This class represents a generic packet structure.  It is used for
  * passing packets between protocol layers for encoding and decoding.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
  * @version $Revision: 3.0001 $
  */

public class GenericPacket implements java.io.Serializable {
	/** A byte array containing the packet data */
	public byte data[];

	/** The source socket for this packet. */
	public byte source;

	/** The destination socket for this packet. */
	public byte destination;

	/** The transaction ID for this packet. */
	public byte transactionID=(byte)0;

// ==========================================================================

/** Constructs a new GenericPacket
  * @param data a byte array containing the packet data.
  * @param sourceSocket the source socket for this packet.
  * @param destSocket the destination socket for this packet.
  */

GenericPacket(byte data[], byte sourceSocket, byte destSocket) {
	this.data = data;
	source = sourceSocket;
	destination = destSocket;
} // end-constructor

// --------------------------------------------------------------------------

/** Constructs a new GenericPacket
  * @param data a byte array containing the packet data.
  * @param sourceSocket the source socket for this packet.
  * @param destSocket the destination socket for this packet.
  * @param transID the transaction ID for this packet.
  */

GenericPacket(byte data[], byte sourceSocket, byte destSocket, byte transID) {
	this.data = data;
	this.source = sourceSocket;
	this.destination = destSocket;
	this.transactionID = transID;
} // end-constructor

// ==========================================================================

} // end-class

