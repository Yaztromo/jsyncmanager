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

package jSyncManager;

import jSyncManager.Protocol.DLPFunctionCallException;

/** The Conduit Handler Exception class.
 * This exception is thrown by the ConduitHandler whenever any of its
 * methods encounters a problem or failure.  The exeception which
 * causes the ConduitHandlerException is passed with this exception.
 * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
 * @author Lost modified by: $Author$ on $Date$.
 * @version $Revision$
 */

public class ConduitHandlerException extends Exception {
	private DLPFunctionCallException dlpException = null;
/** Creates a new ConduitHandlerException, specifying the
  * DLPFunctionCallException which generated this exception, and
  * a text message detailing the exception.
  * @param s a string message to accompiany this exception.
  * @param ex the DLPFunctionCallException which caused this ConduitHandlerException.
  */
  
public ConduitHandlerException(String s, DLPFunctionCallException ex) {
	super(s);
	dlpException=ex;
}
/** Creates a new ConduitHandlerException, specifying the
  * DLPFunctionCallException which generated this exception.
  * @param ex the DLPFunctionCallException which caused this ConduitHandlerException.
  */

public ConduitHandlerException(DLPFunctionCallException ex) {
	super();
	dlpException=ex;
}
/**
 * Retrieves the DLPFunctionCallException which caused this exception to be thrown.
 * @return the DLPFunctionCallException which caused this exception to be thrown.
 */

public jSyncManager.Protocol.DLPFunctionCallException getDlpException() {
	return dlpException;
}
/**
 * Sets the DLPFunctionCallException that generated this exception object.
 * @param newValue jSyncManager.PalmPilot.Protocol.DLPFunctionCallException
 */

private void setDlpException(jSyncManager.Protocol.DLPFunctionCallException newValue) {
	this.dlpException = newValue;
}
}
