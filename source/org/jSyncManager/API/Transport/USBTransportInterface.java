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
// $Id: USBTransportInterface.java,v 1.3 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Transport;

// ==========================================================================

/**
 * USBTransportInterface.java
 * USB Transport Class.
 * This class provides a bridge between the Java USB API
 * and the SLP Protocol class.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * @author Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
 * @version $Revision: 1.3 $
 */

public abstract class USBTransportInterface extends SLPTransportInterface {

   /** The vendor ID for HandSpring devices.                */
	public static final int HANDSPRING_VENDOR_ID = 0x082d;

   /** The vendor ID for Palm devices.                      */
	public static final int PALM_VENDOR_ID = 0x0830;

   /** The vendor ID for Sony Clie devices.                 */
	public static final int CLIE_VENDOR_ID = 0x054c;

// ==========================================================================

/** Constructor for the USBTransportInterface class.
  * @exception TransportException any exception thrown by the parent classes constructor
  * is rethrown by this constructor.
  */

public USBTransportInterface() throws TransportException { 
   super();
} // end-constructor

// ==========================================================================

} // end-class
