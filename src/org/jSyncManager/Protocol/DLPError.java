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

/** DLPError class.
  * This class is used to store DLPError information.
  * DLP errors are generated and returned by the Palm when a requested
  * function is not available, or when it cannot complete due to an error.
  * see the DLP_Packet class for a list of error codes.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class DLPError extends Exception {
	private DLP_Packet pkt;
/** Create a new DLPError object with the given DLP_Packet which
  * generated the error and a String containing an error message.
  * @param s a String containing an error message.
  * @param dlp_packet the DLPPacket object which reported the error.
  */

DLPError(String s, DLP_Packet dlp_packet) {
	super(s);
	pkt = dlp_packet;
}
/** Create a new DLPError object with the given DLP_Packet which
  * generated the error.
  * @param dlp_packet the DLPPacket object which reported the error.
  */

DLPError(DLP_Packet dlp_packet) {
	pkt = dlp_packet;
}
/** Returns the DLP error code.
  * See the DLP_Packet class for a list of error codes.
  * @see DLP_Packet
  * @return the error code provided by the Palm.
  */

int getErrorCode() {
	return pkt.getErrorCode();
}
/** Returns the responce packet containing the error.
  * @return the DLP_Packet containing the error this class represents.
  */

DLP_Packet getResponsePacket() {
	return pkt;
}
/** Returns a string explaining this DLP_Error object.
  * @return a string explaining this DLP_Error object.
  */

public String toString() {
	return new String("Message: \"" + super.toString() + "\", ErrorCode: " + getErrorCode());
}
}
