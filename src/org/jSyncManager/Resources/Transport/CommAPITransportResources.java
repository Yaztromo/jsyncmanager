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

package jSyncManager.Resources.Transport;

/** The default (English) language resources file for the CommAPITransport class.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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
