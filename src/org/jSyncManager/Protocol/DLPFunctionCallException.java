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

/** The DLPFunctionCallException class.
  * This exception is thrown by methods in the JHotSync class
  * whenever a DLP error is reported by the Palm.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class DLPFunctionCallException extends Exception {
	/** This error value is returned when no DLP Error code is available.
	  * This can occur when the JHotSync class runs into an internal error in
	  * one of its methods.  See the error text for details.
	  */
	public static final int NO_DLP_ERROR = Integer.MAX_VALUE;

	private int errorCode;
/** Constructs a new DLPFunctionCallException object with the given DLP
  * error code.
  * See the DLP_Packet class for a list of error codes.
  * @param errorCode the DLP error code this exception represents.
  * @see DLP_Packet
  */

public DLPFunctionCallException(int errorCode) {
	super();
	this.errorCode=errorCode;
}
/** Constructs a new DLPFunctionCallException object with the given DLP
  * error code and text message.
  * @param s a String containing a description of the exception caught.
  * See the DLP_Packet class for a list of error codes.
  * @param errorCode the DLP error code this exception represents.
  * @see DLP_Packet
  */

public DLPFunctionCallException(String s, int errorCode) {
	super(s);
	this.errorCode=errorCode;
}
/**
 * Returns the error code associated with this DLPFunctionCallException.
 * @return the error code associated with this DLPFunctionCallException.
 * @see DLP_Packet, NO_DLP_ERROR
 */

public int getErrorCode() {
	return errorCode;
}
/**
 * This method was created in VisualAge.
 * @param newValue int
 */
private void setErrorCode(int newValue) {
	this.errorCode = newValue;
}
}
