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
// $Id: DLPError.java,v 3.0001 2003/10/29 19:39:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

// ==========================================================================

/** DLPError class.
  * This class is used to store DLPError information.
  * DLP errors are generated and returned by the Palm when a requested
  * function is not available, or when it cannot complete due to an error.
  * see the DLP_Packet class for a list of error codes.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:15 $.
  * @version $Revision: 3.0001 $
  */

public class DLPError extends Exception {
   /** The DLP_Packet that generated this exception.     */
	private DLP_Packet pkt;

// ==========================================================================

/** Create a new DLPError object with the given DLP_Packet which
  * generated the error and a String containing an error message.
  * @param s a String containing an error message.
  * @param dlp_packet the DLPPacket object which reported the error.
  */

DLPError(String s, DLP_Packet dlp_packet) {
	super(s);
	pkt = dlp_packet;
} // end-constructor

// --------------------------------------------------------------------------

/** Create a new DLPError object with the given DLP_Packet which
  * generated the error.
  * @param dlp_packet the DLPPacket object which reported the error.
  */

DLPError(DLP_Packet dlp_packet) {
	pkt = dlp_packet;
} // end-constructor

// ==========================================================================

/** Returns the DLP error code.
  * See the DLP_Packet class for a list of error codes.
  * @see DLP_Packet
  * @return the error code provided by the Palm.
  */

int getErrorCode() {
   if (pkt==null) return -1;
	return pkt.getErrorCode();
} // end-method

// --------------------------------------------------------------------------

/** Returns the responce packet containing the error.
  * @return the DLP_Packet containing the error this class represents.
  */

DLP_Packet getResponsePacket() {
	return pkt;
} // end-method

// --------------------------------------------------------------------------

/** Returns a string explaining this DLP_Error object.
  * @return a string explaining this DLP_Error object.
  */

public String toString() {
	return new String("Message: \"" + super.toString() + "\", ErrorCode: " + getErrorCode());
} // end-method

// ==========================================================================

} // end-class

