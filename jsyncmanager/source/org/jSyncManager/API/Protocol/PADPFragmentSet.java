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
// $Id: PADPFragmentSet.java,v 3.2 2004/07/14 04:31:14 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;

// ==========================================================================

/** PADPFragmentSet class.
  * This class provides the functionality to fragment and defragment
  * PADP packets.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:14 $.
  * @version $Revision: 3.2 $
  */

public class PADPFragmentSet implements Serializable {
   /** An array to hold a series of PADP_Packets containing fragments that represent a single packet.
     * This array is constructed to hold up to 64 PADP_Packet objects, the maximum possible.
     */
	private PADP_Packet packets[]=new PADP_Packet[64];

   /** A field to store the packet fragment pointer.                       */
	private int fragmentPtr=0;

   /** The total size of the packet.                                       */
	private int size=0;

   /** The total number of bytes received thus far.                        */
	private int bytesReceived=0;

// ==========================================================================

/** Construct a new instance of PADPFragmentSet with default values.
  */
PADPFragmentSet() {
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new PADP Fragment Set with the given array of PADP Packets.
  * @param pkt an array of PADP Packets that constitute a fragment set.
  */
PADPFragmentSet(PADP_Packet pkt[]) {
	packets = pkt;
	size = pkt.length;
} // end-constructor

// ==========================================================================

/** Add a fragment to the end of the set.
  * @param pkt the packet to add to the back of the set.
  */
void addFragment(PADP_Packet pkt) {
	packets[size++] = pkt;
	bytesReceived += pkt.data.length;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the total number of bytes received by this fragment set.
  * @return the total number of bytes received.
  */
int bytesReceived() {
	return bytesReceived;
} // end-method

// --------------------------------------------------------------------------

/** Fragments a packet of data into multiple PADP packets.
  * This method will take an incoming packet of data to be transmitted via the PAD Protocol,
  * and will break it up into multiple PADP Packets, stored inside a PADP Fragment Set.
  * @param data the packet of data to transmit, with a maximum size of 65535 bytes.
  * @param src the source socket for the data to be transmitted.
  * @param dest the destination socket for the data to be transmitted.
  * @param transID the transaction ID for the data to be transmitted.
  * @param enableLong <B>true</B> if long packet support is enabled, <B>false</B> otherwise.
  * @return a PADP Fragment Set containing the PADP Packets for the data to be transmitted.
  */
static PADPFragmentSet fragmentPacket(byte data[], byte src, byte dest, byte transID, boolean enableLong) throws PADP_PacketTooBigException {
	if(!enableLong && data.length > 65535) throw new PADP_PacketTooBigException("[PADP] > Packet for transmission over 64k in length.");
	if(enableLong && data.length > Integer.MAX_VALUE) throw new PADP_PacketTooBigException("[PADP] > Packet for transmission over 4GB in length.");

	PADPFragmentSet fragSet = new PADPFragmentSet();
	int k = data.length;
	int j;

	for(int l = 0; k > 0; l += j) {
		PADP_Packet pkt = new PADP_Packet();

		if(k >= 1024) j = 1024;
		else j = k;
		
		pkt.data = new byte[j];
		System.arraycopy(data, (data.length - k), pkt.data, 0, j);

		k -= j;
      
      if (enableLong) pkt.flags |= PADP_Packet.LONG_PACKET;
		pkt.packetType = 1;
		pkt.packetSize = (char)l;
		pkt.sourceSocket = src;
		pkt.destinationSocket = dest;
		pkt.transactionID = transID;
		fragSet.addFragment(pkt);
	}

	fragSet.getPacket(0).flags |= PADP_Packet.FIRST_FRAGMENT;
	fragSet.getPacket(0).packetSize = data.length;
	fragSet.getPacket(fragSet.getSize() - 1).flags |= PADP_Packet.LAST_FRAGMENT;
	return fragSet;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the current packet from the set.
  * This method will retreive the packet at the current fragment pointer.
  * If this set is empty, this method will return null.
  * @return the packet at the current fragment pointer, or null if this set is empty.
  */
PADP_Packet getCurrentFragment() {
	if(fragmentPtr < packets.length) return packets[fragmentPtr];
	else return null;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the next fragment is this packet set, according to the fragment pointer.
  * This method will retreive the next packet according to the current fragment pointer,
  * and will then update the fragment pointer to point to this packet.
  * If this set is empty, this method will return null.
  * @return the next packet from the current fragment pointer, or null if this set is empty.
  */
PADP_Packet getNextFragment() {
	if(fragmentPtr < size) return packets[fragmentPtr++];
	else return null;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the packet at the specified index.
  * This method will return the packet at the specified index.
  * @param i the packet index to retreive.
  * @return the PADP_packet object at the specified index, or null if it doesn't exist.
  */
PADP_Packet getPacket(int i) {
	return packets[i];
} // end-method

// --------------------------------------------------------------------------

/** Retreives the size of the packet this set represents.
  * @return  the size of the packet this set represents.
  */
int getSize() {
	return size;
} // end-method

// --------------------------------------------------------------------------

/** Tests to see if this set has more fragments that have yet to be added to the set.
  * @return <b>true</b> if there are more fragments to be added to this set, <b>false</b> otherwise.
  */
boolean hasMoreFragments() {
	return fragmentPtr < packets.length;
} // end-method

// --------------------------------------------------------------------------

/** Rebuilds the packet this set represents into a single Generic Packet object.
  * @return the GenericPacket object represented by this fragment set.
  */
GenericPacket rebuildPacket() {
	int k = 0;
	byte data[] = new byte[packets[0].packetSize];

	for(int i = 0; i < size; i++) {
		System.arraycopy(packets[i].data, 0, data, k, packets[i].data.length);
		k+=packets[i].data.length;
	}

	return new GenericPacket(data, packets[0].sourceSocket, packets[0].destinationSocket);
} // end-method

// --------------------------------------------------------------------------

/** Sets the size of this fragment set.
  * @param i the size of this fragment set.
  */
void setSize(int i) {
	size = i;
} // end-method

// ==========================================================================

} // end-class

