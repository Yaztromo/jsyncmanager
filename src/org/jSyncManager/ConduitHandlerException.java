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
// $Id: ConduitHandlerException.java,v 1.3 2002/11/15 14:47:44 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager;

import org.jSyncManager.Protocol.DLPFunctionCallException;

/** The Conduit Handler Exception class.
 * This exception is thrown by the ConduitHandler whenever any of its
 * methods encounters a problem or failure.  The exeception which
 * causes the ConduitHandlerException is passed with this exception.
 * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
 * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/15 14:47:44 $.
 * @version $Revision: 1.3 $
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

public org.jSyncManager.Protocol.DLPFunctionCallException getDlpException() {
	return dlpException;
}
/**
 * Sets the DLPFunctionCallException that generated this exception object.
 * @param newValue org.jSyncManager.Protocol.DLPFunctionCallException
 */

private void setDlpException(org.jSyncManager.Protocol.DLPFunctionCallException newValue) {
	this.dlpException = newValue;
}
}
