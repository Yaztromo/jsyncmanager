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
// $Id: NetCMP_DLP_Server.java,v 1.4 2003/04/13 22:48:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.net.*;
import java.io.*;
import org.jSyncManager.API.Tools.*;

// ==========================================================================

/** NetCMP_DLP_Server class.
  * This class provides the server functionality for
  * the remote handling of CMP and DLP packets.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:08 $.
  * @version $Revision: 1.4 $
  */
  
public class NetCMP_DLP_Server extends CMP_DLP {
	Socket socket=null;
	private ObjectOutputStream oos=null;
	private ObjectInputStream ois=null;

// ==========================================================================

/**
 * NetCMP_DLP_Server constructor comment.
 * @param padp jSyncManager.Protocol.PADP
 */
public NetCMP_DLP_Server(Socket skt) throws IOException {
	socket=skt;

	oos=new ObjectOutputStream(skt.getOutputStream());
	ois=new ObjectInputStream(skt.getInputStream());
} // end-constructor

// ==========================================================================

public void connect() throws NotConnectedException {
	byte speedFlag = 0;
	
	try {
		GenericPacket pkt = (GenericPacket)ois.readObject();
		if(determinePacketType(pkt)) return;
		if(speed!=9600) speedFlag = -128;

		pkt=new GenericPacket(new CMP_Packet((byte)2, speedFlag, (byte)0, (byte)0, speed).packet2Bytes(), (byte)3, (byte)3);
	
		oos.writeObject(pkt);
	} catch(Exception e) {
		throw new NotConnectedException(e.toString());
	} 
	
	connected = true;
} // end-method

// --------------------------------------------------------------------------

public void disconnect(char c) {
	super.disconnect(c);
	try {
		socket.close();
	} catch(IOException ex) {}
} // end-method

// --------------------------------------------------------------------------

public DLP_Packet getDLPPacket(DLP_Packet pkt) throws NotConnectedException, DLPError {
	GenericPacket tmpPkt;
	if(!connected) throw new NotConnectedException("Not connected.");

	try {
		tmpPkt=new GenericPacket(pkt.packet2Bytes(), pkt.hostSocket, pkt.serverSocket);
		oos.writeObject(tmpPkt);
	} catch(IOException ex) {
		throw new NotConnectedException();
	}

	try {
		tmpPkt = (GenericPacket)ois.readObject();
	} catch (Exception e) {
		throw new NotConnectedException(e.toString());
	}

	if(tmpPkt == null) {
		throw new NotConnectedException();
	}

	if(tmpPkt.data == null) {
		throw new NotConnectedException();
	}

	if((tmpPkt.data[0] < 16) & (tmpPkt.data[0] >= 0)) {
		return null;
	}
	
	DLP_Packet dlpPkt = DLP_Packet.bytes2Packet(tmpPkt.data);

	if(dlpPkt.getErrorCode() != 0) {
		throw new DLPError(dlpPkt);
	} else {
		return dlpPkt;
	}
} // end-method

// --------------------------------------------------------------------------

public void suspend() throws NotConnectedException {
	disconnect((char)0);
} // end-method

// ==========================================================================

} // end-class

