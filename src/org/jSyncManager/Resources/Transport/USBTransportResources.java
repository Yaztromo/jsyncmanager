// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id: USBTransportResources.java,v 1.1 2002/11/12 21:31:10 dingodave Exp $
// --------------------------------------------------------------------------

package jSyncManager.Resources.Transport;

/** The default (English) language resources file for the usbTransport class.
  * @author David Bartmess &lt;dingodave@edingo.net&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/11/12 21:31:10 $.
  * @version $Revision: 1.1 $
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
