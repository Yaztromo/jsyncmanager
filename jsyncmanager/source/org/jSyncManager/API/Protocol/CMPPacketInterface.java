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
// $Id: CMP_Packet.java,v 3.6 2004/08/03 02:35:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

// ==========================================================================

/** A common interface for the two CMP packet types.
  * This interface is implemented by the two CMP packet classes, CMP_Packet and CMP_Extended_Packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/03 02:35:10 $.
  * @version $Revision: 3.6 $
  */

interface CMPPacketInterface {

   /** The CMP packet type value for a wakeup packet.                */
	public static final byte CMP_WAKEUP = 1;

   /** The CMP packet type value for a initialization packet.        */
	public static final byte CMP_INIT = 2;

   /** The CMP packet type value for an abort packet.                */
	public static final byte CMP_ABORT = 3;

   /** The CMP packet type value for a extended CMP packet.          */
	public static final byte CMP_EXTENDED = 4;

// ==========================================================================

/** Converts this packet to a byte array, suitable for transmission.
  * @return an array of bytes containing the byte representation of this packet object.
  */

byte[] packet2Bytes();

// ==========================================================================

} // end-class
