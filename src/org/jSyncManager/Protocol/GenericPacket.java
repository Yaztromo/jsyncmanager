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

/** The GenericPacket class.
  * This class represents a generic packet structure.  It is used for
  * passing packets between protocol layers for encoding and decoding.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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
