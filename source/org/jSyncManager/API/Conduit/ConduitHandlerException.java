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
// $Id: ConduitHandlerException.java,v 1.4 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;

// ==========================================================================

/** The Conduit Handler Exception class.
 * This exception is thrown by the ConduitHandler whenever any of its
 * methods encounters a problem or failure.  The exeception which
 * causes the ConduitHandlerException is passed with this exception.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
 * @version $Revision: 1.4 $
 */

public class ConduitHandlerException extends Exception {
	private DLPFunctionCallException dlpException = null;

// ==========================================================================

/** Creates a new ConduitHandlerException, specifying the
  * DLPFunctionCallException which generated this exception, and
  * a text message detailing the exception.
  * @param s a string message to accompiany this exception.
  * @param ex the DLPFunctionCallException which caused this ConduitHandlerException.
  */

public ConduitHandlerException(String s, DLPFunctionCallException ex) {
	super(s);
	dlpException=ex;
} // end-constructor

// --------------------------------------------------------------------------

/** Creates a new ConduitHandlerException, specifying the
  * DLPFunctionCallException which generated this exception.
  * @param ex the DLPFunctionCallException which caused this ConduitHandlerException.
  */

public ConduitHandlerException(DLPFunctionCallException ex) {
	super();
	dlpException=ex;
} // end-constructor

// ==========================================================================

/**
 * Retrieves the DLPFunctionCallException which caused this exception to be thrown.
 * @return the DLPFunctionCallException which caused this exception to be thrown.
 */

public DLPFunctionCallException getDlpException() {
	return dlpException;
} // end-method

// --------------------------------------------------------------------------

/**
 * Sets the DLPFunctionCallException that generated this exception object.
 * @param newValue org.jSyncManager.API.Protocol.DLPFunctionCallException
 */

private void setDlpException(DLPFunctionCallException newValue) {
	this.dlpException = newValue;
} // end-method

// ==========================================================================

} // end-class
