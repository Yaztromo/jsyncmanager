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
// $Id: CommAPITransportResources.java,v 1.2 2002/11/15 14:47:46 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Resources.Transport;

/** The default (English) language resources file for the CommAPITransport class.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/15 14:47:46 $.
  * @version $Revision: 1.2 $
  */

public class CommAPITransportResources extends java.util.ListResourceBundle {
	static final Object[][] contents = {
		{"Language", "English"}, 
		{"Translator", "Brad BARCLAY"}, 
		{"Translator E-Mail", "bbarclay@acm.org"}, 
      {"transport.commapi.portlabel", "Select a communications port:"},
      {"transport.commapi.speedlabel", "Select a communications speed:"},
      {"transport.commapi.setbutton", "Set"},
      {"transport.commapi.server.portname_error", "A portname specified in the server properties file is null or invalid.  \nProperty: "},
      {"transport.commapi.server.portspeed_error", "A port speed specified in the server properties file is null or invalid.  \nProperty: "},
      {"transport.commapi.server.validports", "Valid Ports:"},
      {"transport.commapimodem.initstringlabel", "Initialization String: "},
      {"transport.commapi.name", "Java Communications API Dock Transport"},
      {"transport.modemapi.name", "Java Communications API Modem Transport"},
      {"transport.commapi.insufficientinfo", "Communications port not specified.  Please select a serial port to continue."},
      {"transport.commapi.ioexceptiontext", "An IOException was encountered while closing or flushing the communications streams:"},
      {"transport.commapi.noapiexceptiontext", "The transport is unable to initialize the classes required to talk to your serial port(s).  This generally means that you do not have the required Java Communications API installed correctly on your machine.  Please refer to the exception text, and the documentation that came with your implementation of the Java Communications API for details."},
      {"transport.commapi.undefinederror", "The Java Communication API transport has run into a problem that it can't identify.  Please report this fault to the jSyncManager Support Team."},
      {"transport.commapi.badcommoperation", "The transport is unable to correctly setup the port due to settings that are not supported on this platform.  Typically, this is caused when you select a serial speed that isn't supported on your platform.  Please see the exception text for details."},
      {"transport.commapi.nosuchport", "The port you've selected for synchronization is reported not to exist by the Java Communications API.  Please ensure you have selected the correct port, and that the port is properly configured and accessible."},
      {"transport.commapi.portinuse", "The port you've selected is in use by another application, and is thus unavailable.  Please shut down any applications currently locking the selected port and try the operation again."},
      {"transport.commapi.unknownexception", "The transport has encountered an unknown problem.  Please refer to the exception text for details."},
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
