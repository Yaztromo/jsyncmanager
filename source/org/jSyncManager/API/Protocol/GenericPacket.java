// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: GenericPacket.java,v 1.1.1.1 2002/11/27 17:27:57 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

/** The GenericPacket class.
  * This class represents a generic packet structure.  It is used for
  * passing packets between protocol layers for encoding and decoding.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:27:57 $.
  * @version $Revision: 1.1.1.1 $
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
/** Constructs a new GenericPacket
  * @param data a byte array containing the packet data.
  * @param sourceSocket the source socket for this packet.
  * @param destSocket the destination socket for this packet.
  */

GenericPacket(byte data[], byte sourceSocket, byte destSocket) {
	this.data = data;
	source = sourceSocket;
	destination = destSocket;
}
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
}
}
