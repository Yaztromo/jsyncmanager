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
// $Id: OS2USBListenerInterface.java,v 1.1 2003/10/31 05:26:24 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Transport;

// ==========================================================================

/** An interface used for callbacks from the OS/2 USB access class.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/31 05:26:24 $.
  * @version $Revision: 1.1 $
  */

public interface OS2USBListenerInterface {

// ==========================================================================

void usbDeviceAdded(int vendorID, int product);

// --------------------------------------------------------------------------

void usbDeviceRemoved(int vendorID, int product);

// ==========================================================================

} // end-interface

