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
// $Id: USBTransportResources.java,v 1.3 2002/11/15 14:47:46 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Resources.Transport;

/** The default (English) language resources file for the usbTransport class.
  * @author David Bartmess &lt;dingodave@edingo.net&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/15 14:47:46 $.
  * @version $Revision: 1.3 $
  */

public class USBTransportResources extends java.util.ListResourceBundle {
	static final Object[][] contents = {
		{"Language", "English"}, 
		{"Translator", "David Bartmess"}, 
		{"Translator E-Mail", "dingodave@edingo.net"}, 
      {"transport.usb.usblabel", "No Settings are modifiable for this Transport"},
      {"transport.usb.okbutton", "OK"},
      {"transport.usb.name", "Java USB Transport"},
//      {"transport.usb.insufficientinfo", "USB port not specified.  Please select a USB ID to continue."},
      {"transport.usb.ioexceptiontext", "An IOException was encountered while closing or flushing the USB streams:"},
      {"transport.usb.noapiexceptiontext", "The transport is unable to initialize the classes required to talk to your USB port(s).  This generally means that you do not have the required Java USB API installed correctly on your machine.  Please refer to the exception text, and the documentation that came with your implementation of the Java USB API for details."},
      {"transport.usb.undefinederror", "The Java USB transport has run into a problem that it can't identify.  Please report this fault to the jSyncManager Support Team."},
      {"transport.usb.badoperation", "The transport is unable to correctly setup the port due to settings that are not supported on this platform.  Please see the exception text for details."},
      {"transport.usb.nosuchport", "The port you've selected for synchronization is reported not to exist by the Java USB API.  Please ensure you have selected the correct port, and that the port is properly configured and accessible."},
      {"transport.usb.portinuse", "The port you've selected is in use by another application, and is thus unavailable.  Please shut down any applications currently locking the selected port and try the operation again."},
      {"transport.usb.unknownexception", "The transport has encountered an unknown problem.  Please refer to the exception text for details."},
	  {"transport.usb.usbunavailable", "The USB interface is not available. Check that the drivers are installed correctly"},
	  {"transport.usb.portnotfound", "The port related to the PalmOS device was not found.  Please ensure the PalmOS device is in the cradle and connected properly to the USB port/hub, and that the HotSync button is pressed on the device or cradle before starting action."}
	};

/** Returns the contents of this ListBundleResources class.
  * @see java.util.ListBundleResource
  * @return an Object array containing this classes resources.
  */

public Object[][] getContents() {
	return contents;
}
/** Returns the name of the language this class represents.
  * @return the name of the language this class represents.
  */

public String toString() {
	return "English";
}
}
