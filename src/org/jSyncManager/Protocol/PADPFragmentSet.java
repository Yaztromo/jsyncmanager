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

import java.io.Serializable;

/** PADPFragmentSet class.
  * This class provides the functionality to fragment and defragment
  * PADP packets.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class PADPFragmentSet implements Serializable {
	private PADP_Packet packets[];
	private int fragmentPtr;
	private int size;
	private int bytesReceived;
PADPFragmentSet() {
	packets = null;
	fragmentPtr = 0;
	size = 0;
	bytesReceived = 0;
	packets = new PADP_Packet[64];
}
PADPFragmentSet(PADP_Packet apadp_packet[]) {
	packets = null;
	fragmentPtr = 0;
	size = 0;
	bytesReceived = 0;
	packets = apadp_packet;
	size = apadp_packet.length;
}
void addFragment(PADP_Packet padp_packet) {
	packets[size++] = padp_packet;
	bytesReceived += padp_packet.data.length;
}
int bytesReceived() {
	return bytesReceived;
}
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
}
PADP_Packet getCurrentFragment() {
	if(fragmentPtr < packets.length) return packets[fragmentPtr];
	else return null;
}
PADP_Packet getNextFragment() {
	if(fragmentPtr < size) return packets[fragmentPtr++];
	else return null;
}
PADP_Packet getPacket(int i) {
	return packets[i];
}
int getSize() {
	return size;
}
boolean hasMoreFragments() {
	return fragmentPtr < packets.length;
}
GenericPacket rebuildPacket() {
	int k = 0;
	byte abyte0[] = new byte[packets[0].packetSize];

	for(int i = 0; i < size; i++) {
		//for(int j = 0; j < packets[i].data.length; j++) abyte0[k++] = packets[i].data[j];
		System.arraycopy(packets[i].data, 0, abyte0, k, packets[i].data.length);
		k+=packets[i].data.length;
	}

	return new GenericPacket(abyte0, packets[0].sourceSocket, packets[0].destinationSocket);
}
void setSize(int i) {
	size = i;
}
}
