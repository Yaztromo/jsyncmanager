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
// $Id: PADPFragmentSet.java,v 1.4 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;

// ==========================================================================

/** PADPFragmentSet class.
  * This class provides the functionality to fragment and defragment
  * PADP packets.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.4 $
  */

public class PADPFragmentSet implements Serializable {
	private PADP_Packet packets[];
	private int fragmentPtr;
	private int size;
	private int bytesReceived;

// ==========================================================================

PADPFragmentSet() {
	packets = null;
	fragmentPtr = 0;
	size = 0;
	bytesReceived = 0;
	packets = new PADP_Packet[64];
} // end-constructor

// --------------------------------------------------------------------------

PADPFragmentSet(PADP_Packet apadp_packet[]) {
	packets = null;
	fragmentPtr = 0;
	size = 0;
	bytesReceived = 0;
	packets = apadp_packet;
	size = apadp_packet.length;
} // end-constructor

// ==========================================================================

void addFragment(PADP_Packet padp_packet) {
	packets[size++] = padp_packet;
	bytesReceived += padp_packet.data.length;
} // end-method

// --------------------------------------------------------------------------

int bytesReceived() {
	return bytesReceived;
} // end-method

// --------------------------------------------------------------------------

static PADPFragmentSet fragmentPacket(byte abyte0[], byte byte0, byte byte1, byte byte2) throws PADP_PacketTooBigException {
	if(abyte0.length > 65535) throw new PADP_PacketTooBigException("[PADP] > Packet for transmission over 64k in length.");
	PADPFragmentSet padpfragmentset = new PADPFragmentSet();
	boolean flag = false;
	int k = abyte0.length;
	int j;

	for(int l = 0; k > 0; l += j) {
		PADP_Packet padp_packet = new PADP_Packet();

		if(k >= 1024) j = 1024;
		else j = k;
		
		padp_packet.data = new byte[j];
		//for(int i = 0; i < j; i++) padp_packet.data[i] = abyte0[(abyte0.length - k) + i];
		System.arraycopy(abyte0, (abyte0.length - k), padp_packet.data, 0, j);

		k -= j;
		padp_packet.packetType = 1;
		padp_packet.packetSize = (char)l;
		padp_packet.sourceSocket = byte0;
		padp_packet.destinationSocket = byte1;
		padp_packet.transactionID = byte2;
		padpfragmentset.addFragment(padp_packet);
	}

	padpfragmentset.getPacket(0).flags |= 0x80;
	padpfragmentset.getPacket(0).packetSize = (char)abyte0.length;
	padpfragmentset.getPacket(padpfragmentset.getSize() - 1).flags |= 0x40;
	return padpfragmentset;
} // end-method

// --------------------------------------------------------------------------

PADP_Packet getCurrentFragment() {
	if(fragmentPtr < packets.length) return packets[fragmentPtr];
	else return null;
} // end-method

// --------------------------------------------------------------------------

PADP_Packet getNextFragment() {
	if(fragmentPtr < size) return packets[fragmentPtr++];
	else return null;
} // end-method

// --------------------------------------------------------------------------

PADP_Packet getPacket(int i) {
	return packets[i];
} // end-method

// --------------------------------------------------------------------------

int getSize() {
	return size;
} // end-method

// --------------------------------------------------------------------------

boolean hasMoreFragments() {
	return fragmentPtr < packets.length;
} // end-method

// --------------------------------------------------------------------------

GenericPacket rebuildPacket() {
	int k = 0;
	byte abyte0[] = new byte[packets[0].packetSize];

	for(int i = 0; i < size; i++) {
		//for(int j = 0; j < packets[i].data.length; j++) abyte0[k++] = packets[i].data[j];
		System.arraycopy(packets[i].data, 0, abyte0, k, packets[i].data.length);
		k+=packets[i].data.length;
	}

	return new GenericPacket(abyte0, packets[0].sourceSocket, packets[0].destinationSocket);
} // end-method

// --------------------------------------------------------------------------

void setSize(int i) {
	size = i;
} // end-method

// ==========================================================================

} // end-class

