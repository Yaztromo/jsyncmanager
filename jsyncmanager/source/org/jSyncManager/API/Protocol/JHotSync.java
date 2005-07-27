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
// $Id: JHotSync.java,v 3.24 2005/07/14 01:50:51 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.VFS.*;
import org.jSyncManager.API.Transport.*;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.util.Calendar;
import java.io.*;

// ==========================================================================

/** JHotSync class.
  * This class provides high-level access to HotSync function calls.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/07/14 01:50:51 $.
  * @version $Revision: 3.24 $
  */
public class JHotSync {
   /** The transport class to use for all protocol I/O.                    */
   private SLPTransportInterface transport = null;

   /** The SLP handler class to be used by the protocol stack.             */
   private SLP slpHandler = null;

   /** The PADP handler class to be used by the protocol stack.            */
   private PADP padpHandler = null;

   /** The CMP_DLP handler class to be used by the protocol stack.         */
   private CMP_DLP cmpDlpHandler = null;

   /** The USB handler class to be used by the protocol stack.             */
   private USB usbHandler=null;

   /** The DLP version to claim at sync time.                              */
   final static DLPVersion DLP_VERSION = new DLPVersion(1,3);

// ==========================================================================

/** Construct a new JHotSync object with the specified CMP_DLP object.
  * @param cmp_dlp the CMP_DLP handler to use for I/O.
  */
public JHotSync(CMP_DLP cmp_dlp) {
   cmpDlpHandler = cmp_dlp;
}  // end-constructor

// ==========================================================================

/** Construct a new JHotSync object using the provided transport object.
  * This construct will create all of the necessary protocol objects, and connect them
  * so they're ready for a synchronization session.
  * @param transport the transport class to use for synchronization.
  */
public JHotSync(SLPTransportInterface transport) {
   this.transport = transport;

   if (transport instanceof SerialTransportInterface) {
     slpHandler = new SLP(transport);
     slpHandler.setDebugOutputStream(System.err);
   
     padpHandler = new PADP(slpHandler);
     cmpDlpHandler = new CMP_DLP(padpHandler);
   } /* endif */

   if (transport instanceof USBTransportInterface) {
      usbHandler=new USB((USBTransportInterface)transport);
      cmpDlpHandler = new CMP_DLP(usbHandler);
   } /* endif */
} // end-constructor

// ==========================================================================

/** Add an entry to the handhelds sync log.
  * @param s the data to append to the handheld's synchronization log.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void addSyncLogEntry(String s) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[] = s.getBytes();
   byte pktData[][] = new byte[1][pktData0.length + 1];
   int i = 0;
   System.arraycopy(pktData0, 0, pktData[0], 0, pktData0.length);

   pktData[0][pktData0.length] = 0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.ADD_SYNC_LOG_ENTRY, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.cleanupDatabase()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Cleans up the specified database.
  * Calling this method calls the specified database to remove all records flagged 
  * as deleted, and to reset all modification flags.
  * @param dbID the database identification handle.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void cleanupDatabase(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][1];
   pktData0[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.CLEANUP_DATABASE, pktData0);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.cleanupDatabase()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Close all open databases.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void closeAllDatabases() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.CLOSE_DATABASE, null, DLP_Packet.DLP_FIRST_ARG_ID+1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.closeAllDatabases()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Close the specified daatabase.
  * @param dbID the database identification handle.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void closeDatabase(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][1];
   pktData0[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.CLOSE_DATABASE, pktData0);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.closeDatabase()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Connect the protocol stack, and start listening for a synchronization request.
  * Calls to this method block until a connection is established.
  * @exception NotConnectedException if the connection is lost during processing.
  */
public void connect() throws NotConnectedException {
   try {
      transport.flush();
   } catch(TransportException ex) {
      throw new NotConnectedException("Unable to flush serial buffer.");
   } catch(NullPointerException ex) {}

   if (transport instanceof SerialTransportInterface) {
      cmpDlpHandler.setSpeed(((SerialTransportInterface)transport).getPreferredSyncSpeed());
   } /* endif */
   cmpDlpHandler.connect();

   try {
      if (transport instanceof SerialTransportInterface) {
         ((SerialTransportInterface)transport).switchSpeed(true);
      } /* endif */
   } catch(TransportException exception) {
      throw new NotConnectedException("Unable to change speed to " + getSpeed() + " because:\n" + exception.toString());
   }
} //end-method

// --------------------------------------------------------------------------

/** Creates a database with the specified parameters.
  * @param card the card number to create the database on.
  * @param creator the creator ID for this database.
  * @param type the database type.
  * @param dbName the name of the database.
  * @param flags the flags to use in database creation.
  * @param version the databases version.
  * @return the database ID of the created database.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public byte createDatabase(byte card, int creator, int type, String dbName, char flags, char version) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][15 + dbName.length()];
   int k = 0;
   k = UnsignedByte.copyIntToByteArray(creator, pktData1[0], k);
   k = UnsignedByte.copyIntToByteArray(type, pktData1[0], k);
   pktData1[0][k++] = card;
   pktData1[0][k++] = 0;
   k = UnsignedByte.copyCharToByteArray(flags, pktData1[0], k);
   k = UnsignedByte.copyCharToByteArray(version, pktData1[0], k);
   byte pktData0[] = dbName.getBytes();

   System.arraycopy(pktData0, 0, pktData1[0], k, pktData0.length);

   pktData1[0][pktData1[0].length-1] = 0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.CREATE_DATABASE, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.createDatabase()", dlperror.getErrorCode());
   }

   pktData0 = dlp_packet1.readArgument(1);
   return pktData0[0];
} //end-method

// --------------------------------------------------------------------------

/** Creates a database with the specified parameters.
  * @param card the card number to create the database on.
  * @param creator the database creator.
  * @param type the databases type.
  * @param dbName the name of the database.
  * @param flags the flags to use during database creation.
  * @param version the database version.
  * @return the database ID of the newly created database.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public byte createDatabase(byte card, String creator, String type, String dbName, char flags, char version) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][15 + dbName.length()];
   int i = 0;
   byte pktData0[] = creator.getBytes();
   for(int j = 0; j < 4; j++) pktData1[0][i++] = pktData0[j];

   pktData0 = type.getBytes();
   for(int k = 0; k < 4; k++) pktData1[0][i++] = pktData0[k];

   pktData1[0][i++] = card;
   pktData1[0][i++] = 0;
   i = UnsignedByte.copyCharToByteArray(flags, pktData1[0], i);
   i = UnsignedByte.copyCharToByteArray(version, pktData1[0], i);
   pktData0 = dbName.getBytes();

   System.arraycopy(pktData0, 0, pktData1[0], i, pktData0.length);

   pktData1[0][pktData1[0].length-1] = 0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.CREATE_DATABASE, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.createDatabase()", dlperror.getErrorCode());
   }

   pktData0 = dlp_packet1.readArgument(1);
   return pktData0[0];
} //end-method

// --------------------------------------------------------------------------

/** Deletes the database with the specified properties.
  * @param card the card number to delete the database from.
  * @param dbName the name of the database.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void deleteDatabase(byte card, String dbName) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[] = dbName.getBytes();
   byte pktData1[][] = new byte[1][2 + dbName.length() + 1];
   int i = 0;
   pktData1[0][i++] = card;
   pktData1[0][i++] = 0;
   for(int j = 0; j < pktData0.length; j++) pktData1[0][i++] = pktData0[j];

   pktData1[0][i++] = 0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.DELETE_DATABASE, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.deleteDatabase()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Delete a record from the handheld.
  * @param dbID the database identification handle.
  * @param flags the record deletion flags.
  * @param recordID the ID number for the record to delete.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void deleteRecord(byte dbID, byte flags, int recordID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][6];
   int j = 0;
   pktData0[0][j++] = dbID;
   pktData0[0][j++] = flags;
   j = UnsignedByte.copyIntToByteArray(recordID, pktData0[0], j);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.DELETE_RECORD, pktData0);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.deleteRecord()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Delete the specified resource from the handheld.
  * @param dbID the database identification handle.
  * @param flags the resource deletion flags.
  * @param type the type information for the resource to delete.
  * @param resourceID the resource ID to delete.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void deleteResource(byte dbID, byte flags, int type, char resourceID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData[][] = new byte[1][8];
   pktData[0][0] = dbID;
   pktData[0][1] = flags;
   UnsignedByte.copyIntToByteArray(type, pktData[0], 2);
   UnsignedByte.copyCharToByteArray(resourceID, pktData[0], 6);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.DELETE_RESOURCE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.deleteResource()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Disconnects the protocol stack from the remote end.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void disconnect() throws NotConnectedException {
   cmpDlpHandler.disconnect();
} //end-method

// --------------------------------------------------------------------------

/** Disconnects the protocol stack for the supplied reason code.
  * @param reasonCode the reason for the disconnect.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void disconnect(char reasonCode) throws NotConnectedException {
   cmpDlpHandler.disconnect(reasonCode);
} //end-method

// --------------------------------------------------------------------------

/** Retrieve the specified application block.
  * @param dbID the database identification handle.
  * @param offset the offset into the data to start reading from.
  * @param length the number of bytes to read, or 0xFFFF to read to the end.
  * @return the block object for the requested application block.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPBlock getApplicationBlock(byte dbID, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   byte pktData1[][] = new byte[1][6];
   int k = 0;
   pktData1[0][k++] = dbID;
   pktData1[0][k++] = 0;
   k = UnsignedByte.copyCharToByteArray(offset, pktData1[0], k);
   k = UnsignedByte.copyCharToByteArray(length, pktData1[0], k);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_APP_BLOCK, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
      byte pktData0[] = dlp_packet1.readArgument(1);
      return new DLPBlock(pktData0);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getApplicationBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Retreives the CMP_DLP handler in use by the protocol stack.
  * @return the CMP_DLP handler in use by the protocol stack.
  */
public CMP_DLP getCmpDlpHandler() {
   return cmpDlpHandler;
} //end-method

// --------------------------------------------------------------------------

/** Gets the list of information on the databases stored on the remote Palm Computing Platform device. 
  * @param searchFlags the search flags to use for reading the database info (ie: DLPDatabase.RAM_BASED and DLPDatabase.ROM_BASED) 
  * @param cardNumber  the card number to read database information objects from. 
  * @param startIndex  the start index for reading database information objects. 
  * @return the DLPDatabaseListGroup object containing the read database information objects. 
  * @exception  DLPFunctionCallException thrown if there is an error in processing the request.
  * @exception  NotConnectedException thrown if the connection is lost while processing this command.
  * @see org.jSyncManager.API.Protocol.Util.DLPDatabaseListGroup
  * @see org.jSyncManager.API.Protocol.Util.DLPDatabase 
  */
public DLPDatabaseListGroup getDatabaseList(byte searchFlags, byte cardNumber, char startIndex) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte temp[][] = new byte[1][4];
   temp[0][0] = searchFlags;
   temp[0][1] = cardNumber;
   UnsignedByte.copyCharToByteArray(startIndex, temp[0], 2);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_DATABASE_LIST, temp);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getDatabaseList()", dlperror.getErrorCode());
   }
   return new DLPDatabaseListGroup(dlp_packet1.readArgument(1));
} //end-method

// --------------------------------------------------------------------------

/** Gets the number of records/resources in an open database.
  * @param dbID the database identification handle.
  * @return the number of records or resources in the specified database.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int getOpenDatabaseInfo(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][1];
   pktData1[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_OPEN_DB_INFO, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getOpenDatabaseInfo()", dlperror.getErrorCode());
   }
   byte ret[] = dlp_packet1.readArgument(1);
   return UnsignedByte.unsignedBytes2Char(ret[0], ret[1]);
} //end-method

// --------------------------------------------------------------------------

/** Gets the PADP protocol in use by the active protocol stack.
  * @return the PADP protocol in use by the active protocol stack.
  */
public PADP getPADPHandler() {
   return padpHandler;
} //end-method

// --------------------------------------------------------------------------

/** Gets the SLP protocol in use by the active protocol stack.
  * @return the SLP protocol in use by the active protocol stack.
  */
public SLP getSLPHandler() {
   return slpHandler;
} //end-method

// --------------------------------------------------------------------------

/** Gets the sort block for the specified database.
  * @param dbID the database identification handle.
  * @param offset the offset into the data to start reading from.
  * @param length the number of bytes to read, or 0xFFFF to read to the end.
  * @return the requested sort block.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPBlock getSortBlock(byte dbID, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   byte pktData1[][] = new byte[1][6];
   int k = 0;
   pktData1[0][k++] = dbID;
   pktData1[0][k++] = 0;
   k = UnsignedByte.copyCharToByteArray(offset, pktData1[0], k);
   k = UnsignedByte.copyCharToByteArray(length, pktData1[0], k);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_SORT_BLOCK, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
      byte pktData0[] = dlp_packet1.readArgument(1);
      return new DLPBlock(pktData0);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getApplicationBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Retreives the speed of the synchronization.
  * Note that this value will only be valid for serial based synchronizations.
  * @return the speed of the serial connection.
  */

public int getSpeed() {
   return cmpDlpHandler.getSpeed();
} //end-method

// --------------------------------------------------------------------------

/** Retreives the storage information for the specified card.
  * @param card the card number to read the storage info from.
  * @return the storage information for the specified card.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPStorageInfo getStorageInfo(byte card) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet respPkt = null;
   byte pktData[][] = new byte[1][2];
   pktData[0][0] = card;
   pktData[0][1] = 0;
   DLP_Packet reqPkt = new DLP_Packet(DLP_Packet.READ_STORAGE_INFO, pktData);
   reqPkt.hostSocket = SLP.DLP_SOCKET;
   reqPkt.serverSocket = SLP.DLP_SOCKET;

   try {
      respPkt = cmpDlpHandler.getDLPPacket(reqPkt);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getStorageInfo()", dlperror.getErrorCode());
   }
   
   DLPStorageInfo dlpstorageinfo = new DLPStorageInfo(respPkt.readArgument(1), respPkt.readArgument(2));
   return dlpstorageinfo;
} //end-method

// --------------------------------------------------------------------------

/** Retreives the handhelds system information.
  * @return the handhelds system information.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPSystemInfo getSystemInfo() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet respPkt = null;
   byte pktData[][] = new byte[1][4];
   pktData[0]=DLP_VERSION.versionAsBytes();

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_SYSTEM_INFO, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      respPkt = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getSystemInfo()", dlperror.getErrorCode());
   } // end-catch

   return new DLPSystemInfo(respPkt.readArgument(1), respPkt.readArgument(2));
} //end-method

// --------------------------------------------------------------------------

/** Retreives the date and time reported by the handheld.
  * @return the date and time reported by the handheld.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public Calendar getTime() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.GET_TIME, null);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError ex) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + ex.getErrorCode() + " in JHotSync.getTime()", ex.getErrorCode());
   }

   try {
      DLP_Date dlp_date = new DLP_Date(dlp_packet1.readArgument(1));
      return dlp_date.convertToCalendar();
   } catch(InvalidDLPDateException invaliddlpdateexception) {
      throw new DLPFunctionCallException(invaliddlpdateexception.toString(), DLPFunctionCallException.NO_DLP_ERROR);
   }
} //end-method

// --------------------------------------------------------------------------

/** Retreives the user information for the handheld.
  * @return the user information for the handheld.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPUserInfo getUserInfo() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_USER_INFO, null);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Unable to read user info: " + dlperror.toString(), dlperror.getErrorCode());
   }
   return new DLPUserInfo(dlp_packet1.readArgument(1));
} //end-method

// --------------------------------------------------------------------------

/** Checks to see if the protocol stack is currently connected and active.
  * @return <b>true</b> if the protocol stack is connected, <b>false</b> otherwise.
  */
public boolean isConnected() {
   return cmpDlpHandler.isConnected();
} //end-method

// --------------------------------------------------------------------------

/** Moves the specified category from one ID to another.
  * @param dbID the database identification handle.
  * @param from the category ID to move from.
  * @param to the category ID to move to.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void moveCategory(byte dbID, byte from, byte to) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][4];
   pktData0[0][0] = dbID;
   pktData0[0][1] = to;
   pktData0[0][2] = from;
   pktData0[0][3] = 0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.MOVE_CATEGORY, pktData0);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.moveCategory()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Informs the handheld that a conduit is about to be opened.
  * Calling this function allows the handheld to update it display, and do a bit of cleanup.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void openConduit() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.OPEN_CONDUIT, null);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.openConduit()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Open the specified database using the specified I/O mode.
  * @param card the card number holding the database to be opened.
  * @param mode the I/O mode for the database.
  * @param dbName the name of the database.
  * @return the database ID handle for further database I/O.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public byte openDatabase(byte card, byte mode, String dbName) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][3 + dbName.length()];
   int i = 0;
   pktData1[0][i++] = card;
   pktData1[0][i++] = mode;
   byte pktData0[] = dbName.getBytes();
   for(int j = 0; j < pktData0.length; j++) pktData1[0][i++] = pktData0[j];
   pktData1[0][i++] = 0;

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.OPEN_DATABASE, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.openDatabase()", dlperror.getErrorCode());
   }

   pktData0 = dlp_packet1.readArgument(1);
   return pktData0[0];
} //end-method

// --------------------------------------------------------------------------

/** Reads an application preference from the handheld.
  * @param creatorID the preference creator.
  * @param prefID the preference ID.
  * @param size the number of bytes to be read.
  * @param flags the preference read flags.
  * @return the requested preference data.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPAppPreference readAppPreference(int creatorID, char prefID, char size, byte flags) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][10];
   int j = 0;
   j = UnsignedByte.copyIntToByteArray(creatorID, pktData1[0], j);
   j = UnsignedByte.copyCharToByteArray(prefID, pktData1[0], j);
   j = UnsignedByte.copyCharToByteArray(size, pktData1[0], j);
   pktData1[0][j++] = flags;
   pktData1[0][j++] = (byte)0;
   
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_APP_PREFERENCE, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror)    {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readAppPreference()", dlperror.getErrorCode());
   }
   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPAppPreference(pktData0);
} //end-method

// --------------------------------------------------------------------------

/** Read the next modified record from the specified database.
  * @param dbID the database identification handle.
  * @return the next modified record in the database.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPRecord readNextModifiedRecord(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet pkt = null;
   byte data[][] = new byte[1][1];
   data[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_NEXT_MOD_REC, data);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      pkt = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readNextModifiedRecord()", dlperror.getErrorCode());
   }
   byte data2[] = pkt.readArgument(1);
   return new DLPRecord(data2);
} //end-method

// --------------------------------------------------------------------------

/** Reads the next modified record in the specified category.
  * @param dbID the database identification handle.
  * @param category the category to read from.
  * @return the next modified record in the specified category.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPRecord readNextModifiedRecordInCategory(byte dbID, byte category) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][2];
   int i = 0;
   pktData1[0][i++] = dbID;
   pktData1[0][i++] = category;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_NEXT_MOD_REC_IN_CAT, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
   
   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readNextRecordInCategory()", dlperror.getErrorCode());
   }
   
   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPRecord(pktData0);
} //end-method

// --------------------------------------------------------------------------

/** Reads the next record in the specified category.
  * @param dbID the database identification handle.
  * @param category the category to read from.
  * @return the next record in the specified category.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPRecord readNextRecordInCategory(byte dbID, byte category) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][2];
   int i = 0;
   pktData1[0][i++] = dbID;
   pktData1[0][i++] = category;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_NEXT_REC_IN_CAT, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
   
   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readNextRecordInCategory()", dlperror.getErrorCode());
   }
   
   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPRecord(pktData0);
} //end-method

// --------------------------------------------------------------------------

/** Read a record from the specified database.
  * @param dbID the database identification handle.
  * @param index the record index to be read.
  * @param offset the offset into the data to start reading from.
  * @param length the number of bytes to read, or 0xFFFF to read to the end.
  * @return the request record object.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPRecord readRecord(byte dbID, char index, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][8];
   int i = 0;
   pktData1[0][i++] = dbID;
   pktData1[0][i++] = 0;
   i = UnsignedByte.copyCharToByteArray(index, pktData1[0], i);
   i = UnsignedByte.copyCharToByteArray(offset, pktData1[0], i);
   i = UnsignedByte.copyCharToByteArray(length, pktData1[0], i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_RECORD, pktData1, DLP_Packet.DLP_FIRST_ARG_ID+1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readRecord()", dlperror.getErrorCode());
   }

   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPRecord(pktData0);
} //end-method

// --------------------------------------------------------------------------

/** Read a record from the specified database.
  * @param dbID the database identification handle.
  * @param id the ID number for the record to be read.
  * @param offset the offset into the data to start reading from.
  * @param length the number of bytes to read, or 0xFFFF to read to the end.
  * @return the requested record object.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPRecord readRecord(byte dbID, int id, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][10];
   int j = 0;
   pktData1[0][j++] = dbID;
   pktData1[0][j++] = 0;
   j = UnsignedByte.copyIntToByteArray(id, pktData1[0], j);
   j = UnsignedByte.copyCharToByteArray(offset, pktData1[0], j);
   j = UnsignedByte.copyCharToByteArray(length, pktData1[0], j);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_RECORD, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror)    {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readRecord()", dlperror.getErrorCode());
   }

   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPRecord(pktData0);
} //end-method

// --------------------------------------------------------------------------

/** Reads the list of record IDs from the specified database.
  * @param dbID the database identification handle.
  * @param flags the read flags to be used.
  * @param start the first entry to start reading from.
  * @param maxEntries the maximum number of entries to return.
  * @return an int array containing all of the requested record ID numbers.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int[] readRecordIDList(byte dbID, byte flags, char start, char maxEntries) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][6];
   int i = 0;
   pktData1[0][i++] = dbID;
   pktData1[0][i++] = flags;
   i = UnsignedByte.copyCharToByteArray(start, pktData1[0], i);
   i = UnsignedByte.copyCharToByteArray(maxEntries, pktData1[0], i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_REC_ID_LIST, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readRecordIDList()", dlperror.getErrorCode());
   }

   try {
      int j = 0;
      byte pktData0[] = dlp_packet1.readArgument(1);
      int ai[] = new int[UnsignedByte.unsignedBytes2Char(pktData0[j++], pktData0[j++])];
      for(int k = 0; k < ai.length; k++) ai[k] = UnsignedByte.unsignedBytes2Int(pktData0[j++], pktData0[j++], pktData0[j++], pktData0[j++]);
      return ai;
   } catch(Throwable throwable) {
      throw new DLPFunctionCallException("*** Caught exception " + throwable.toString() + " in JHotSync.readRecordIDList()", DLPFunctionCallException.NO_DLP_ERROR);
   }
} //end-method

// --------------------------------------------------------------------------

/** Read a resource from the specified database by index.
  * @param dbID the database identification handle.
  * @param index the record index to be read.
  * @param offset the offset into the data to start reading from.
  * @param length the number of bytes to read, or 0xFFFF to read to the end.
  * @return the requested resource. 
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPResource readResource(byte dbID, char index, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][8];
   int i = 0;
   pktData1[0][i++] = dbID;
   pktData1[0][i++] = 0;
   i = UnsignedByte.copyCharToByteArray(index, pktData1[0], i);
   i = UnsignedByte.copyCharToByteArray(offset, pktData1[0], i);
   i = UnsignedByte.copyCharToByteArray(length, pktData1[0], i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_RESOURCE, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readResource()", dlperror.getErrorCode());
   }

   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPResource(pktData0);
} //end-method

// --------------------------------------------------------------------------

/** Read a resource from the specified database by resource ID.
  * @param dbID the database identification handle.
  * @param type the resource type information.
  * @param id the ID number for the record to be read.
  * @param offset the offset into the data to start reading from.
  * @param length the number of bytes to read, or 0xFFFF to read to the end.
  * @return the requested resource.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPResource readResource(byte dbID, int type, char id, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][12];
   int j = 0;
   pktData1[0][j++] = dbID;
   pktData1[0][j++] = 0;
   j = UnsignedByte.copyIntToByteArray(type, pktData1[0], j);
   j = UnsignedByte.copyCharToByteArray(id, pktData1[0], j);
   j = UnsignedByte.copyCharToByteArray(offset, pktData1[0], j);
   j = UnsignedByte.copyCharToByteArray(length, pktData1[0], j);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_RESOURCE, pktData1, DLP_Packet.DLP_FIRST_ARG_ID+1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readRecord()", dlperror.getErrorCode());
   }

   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPResource(pktData0);
} //end-method

// --------------------------------------------------------------------------

/** Reset the record index.
  * This is used when calling one of the "readNext..." methods to reset the 
  * record index back to the beginning.
  * @param dbID the database identification handle.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void resetRecordIndex(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][1];
   pktData0[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.RESET_RECORD_INDEX, pktData0);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readRecord()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Reset the synchronization flags for the given database.
  * @param dbID the database identification handle.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void resetSyncFlags(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][1];
   pktData0[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.RESET_SYNC_FLAGS, pktData0);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.cleanupDatabase()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Request that the handheld reset itself at the end of synchronization.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void resetSystem() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.RESET_SYSTEM, null);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.resetSystem()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Sets the date and time on the handheld.
  * @param time the date/time to set the handheld to.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void setTime(Calendar time) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = null;

   try {
      DLP_Date dlp_date = new DLP_Date(time);
      pktData0 = new byte[1][dlp_date.convertToBytes().length];
      pktData0[0] = dlp_date.convertToBytes();
   } catch(InvalidDLPDateException invaliddlpdateexception) {
      throw new DLPFunctionCallException(invaliddlpdateexception.toString(), DLPFunctionCallException.NO_DLP_ERROR);
   }

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.SET_TIME, pktData0);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.setTime()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Set the transport for the protocol stack to use.
  * @param t the transport for the protocol stack to use.
  */
public void setTransport(SLPTransportInterface t) {
   transport = t;

   if (t instanceof SerialTransportInterface) {
     slpHandler = new SLP(t);
     slpHandler.setDebugOutputStream(System.err);
   
     padpHandler = new PADP(slpHandler);
     cmpDlpHandler = new CMP_DLP(padpHandler);
   } /* endif */

   if (t instanceof USBTransportInterface) {
      usbHandler=new USB((USBTransportInterface)t);
      cmpDlpHandler = new CMP_DLP(usbHandler);
   } /* endif */
} //end-method

// --------------------------------------------------------------------------

/** Set the user information for the handheld.
  * @param userInfo the user information object to write to the handheld.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void setUserInfo(DLPUserInfo userInfo) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[] = userInfo.object2Bytes();
   byte pktData1[][] = new byte[1][pktData0.length];
   pktData1[0] = pktData0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_USER_INFO, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("Error in setUserInfo: " + dlperror.getErrorCode(), dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Start sending tickle packets.
  */
public void startTickles() {
   if (padpHandler!=null) padpHandler.startTickles();
} //end-method

// --------------------------------------------------------------------------

/** Stop sending tickle packets.
  */
public void stopTickles() {
   if (padpHandler!=null) padpHandler.stopTickles();
} //end-method

// --------------------------------------------------------------------------

/** Put the protocol stack into suspended mode.
  * Suspending the protocol stack causes its state to be reset to the beginning, and
  * for it to start listening for the next synchronization request.  This is more efficient
  * then disconnecting the protocol stack and reconnecting it.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void suspend() throws NotConnectedException {
   cmpDlpHandler.suspend();

   try {
      synchronized(this) { wait(100L); }
   } catch (InterruptedException e) {}
   
   try {
      if (transport instanceof SerialTransportInterface) {
         ((SerialTransportInterface)transport).switchSpeed(false);
      } /* endif */
   } catch(TransportException ex) {
      System.err.println("[JHS]  > Unable to reset speed for suspend!");
   }
} //end-method

// --------------------------------------------------------------------------

/** Write an application block to the specified database.
  * @param dbID the database identification handle.
  * @param appBlock the application block to be written.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void writeApplicationBlock(byte dbID, DLPBlock appBlock) throws DLPFunctionCallException, NotConnectedException {
   byte temp[] = appBlock.getData();
   int i = temp.length;
   byte pktData[][] = new byte[1][i + 4];
   int j = 0;
   pktData[0][j++] = dbID;
   pktData[0][j++] = 0;
   j = UnsignedByte.copyCharToByteArray((char)i, pktData[0], j);
   System.arraycopy(temp, 0, pktData[0], j, i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_APP_BLOCK, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeApplicationBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Write the specified application block to the specified database.
  * @param data the application block to be written.
  * @param dbID the database identification handle.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void writeApplicationBlock(byte dbID, byte data[]) throws DLPFunctionCallException, NotConnectedException {
   int i = data.length;
   byte pktData1[][] = new byte[1][i + 4];
   int j = 0;
   pktData1[0][j++] = dbID;
   pktData1[0][j++] = 0;
   j = UnsignedByte.copyCharToByteArray((char)i, pktData1[0], j);
   System.arraycopy(data, 0, pktData1[0], j, i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_APP_BLOCK, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeApplicationBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Write an application preference.
  * @param creatorID the preference creator.
  * @param prefID the preference ID.
  * @param flags the preference flags.
  * @param preference the application preference to be written.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void writeAppPreference(int creatorID, char prefID, byte flags, DLPAppPreference preference) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][12+preference.getPreference().length];
   int j=0, i=0;
   j = UnsignedByte.copyIntToByteArray(creatorID, pktData1[0], j);
   j = UnsignedByte.copyCharToByteArray(prefID, pktData1[0], j);
   j = UnsignedByte.copyCharToByteArray(preference.getVersion(), pktData1[0], j);
   j = UnsignedByte.copyCharToByteArray((char)preference.getPreference().length, pktData1[0], j);
   pktData1[0][j++] = flags;
   pktData1[0][j++] = (byte)0;

   System.arraycopy(preference.getPreference(), i, pktData1[0], j, preference.getPreference().length-j);
   
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_APP_PREFERENCE, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror)    {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeAppPreference()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Write a record to the specified database.
  * @param dbID the database identification handle.
  * @param flags the record write flags.
  * @param id the ID number for the record to be written.
  * @param attributes the record attributes.
  * @param category the category to read from.
  * @param data the record data to be written.
  * @return the records ID number.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int writeRecord(byte dbID, byte flags, int id, byte attributes, byte category, byte data[]) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData2[][] = new byte[1][data.length + 8];
   int j = 0;
   pktData2[0][j++] = dbID;
   pktData2[0][j++] = flags;
   j = UnsignedByte.copyIntToByteArray(id, pktData2[0], j);
   pktData2[0][j++] = attributes;
   pktData2[0][j++] = category;
   System.arraycopy(data, 0, pktData2[0], j, data.length);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_RECORD, pktData2);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeRecord()", dlperror.getErrorCode());
   }

   j = 0;
   byte pktData1[] = dlp_packet1.readArgument(1);
   return UnsignedByte.unsignedBytes2Int(pktData1[j++], pktData1[j++], pktData1[j++], pktData1[j++]);
} //end-method

// --------------------------------------------------------------------------

/** Write a record to the specified database.
  * @param dbID the database identification handle.
  * @param flags 
  * @param record the recond object to be written.
  * @return the records ID number.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int writeRecord(byte dbID, byte flags, DLPRecord record) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet tempPacket = null;
   byte recData[] = record.getData();
   byte pktData[][] = new byte[1][recData.length + 8];
   int i = 0;
   int k = record.getRecordID();
   pktData[0][i++] = dbID;
   pktData[0][i++] = flags;
   i = UnsignedByte.copyIntToByteArray(k, pktData[0], i);

   pktData[0][i++] = record.getAttributes();
   pktData[0][i++] = record.getCategory();
   System.arraycopy(recData, 0, pktData[0], i, recData.length);
   
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_RECORD, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      tempPacket = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeRecord()", dlperror.getErrorCode());
   }

   i = 0;
   byte ret[] = tempPacket.readArgument(1);
   int retVal = UnsignedByte.unsignedBytes2Int(ret[i++], ret[i++], ret[i++], ret[i++]);
   record.setRecordID(retVal);
   return retVal;
} //end-method

// --------------------------------------------------------------------------

/** Write a resource to the specified database
  * @param dbID the database identification handle.
  * @param type the resource type.
  * @param id the ID number for the resource to be written.
  * @param data the resource data to be written.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void writeResource(byte dbID, int type, char id, byte data[]) throws DLPFunctionCallException, NotConnectedException {
   int j = data.length;
   byte pktData1[][] = new byte[1][j + 10];
   int k = 0;
   pktData1[0][k++] = dbID;
   pktData1[0][k++] = 0;
   k = UnsignedByte.copyIntToByteArray(type, pktData1[0], k);
   k = UnsignedByte.copyCharToByteArray(id, pktData1[0], k);
   k = UnsignedByte.copyCharToByteArray((char)j, pktData1[0], k);
   System.arraycopy(data, 0, pktData1[0], k, j);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_RESOURCE, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeResource()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Write a resource to the specified database
  * @param dbID the database identification handle.
  * @param res the resource data to be written.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void writeResource(byte dbID, DLPResource res) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[] = res.getData();
   int i = res.getResourceType();
   char c = res.getResourceID();
   int j = pktData0.length;
   byte pktData1[][] = new byte[1][j + 10];
   int k = 0;
   pktData1[0][k++] = dbID;
   pktData1[0][k++] = 0;
   k = UnsignedByte.copyIntToByteArray(i, pktData1[0], k);
   k = UnsignedByte.copyCharToByteArray(c, pktData1[0], k);
   k = UnsignedByte.copyCharToByteArray((char)j, pktData1[0], k);
   System.arraycopy(pktData0, 0, pktData1[0], k, j);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_RESOURCE, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeResource()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Writes a sort block to the specified database.
  * @param dbID the database identification handle.
  * @param sortBlock the block object to be written.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void writeSortBlock(byte dbID, DLPBlock sortBlock) throws DLPFunctionCallException, NotConnectedException {
   byte blockData[] = sortBlock.getData();
   int i = blockData.length;
   byte pktData[][] = new byte[1][i + 4];
   int j = 0;
   pktData[0][j++] = dbID;
   pktData[0][j++] = 0;
   j = UnsignedByte.copyCharToByteArray((char)i, pktData[0], j);
   System.arraycopy(blockData, 0, pktData[0], j, i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_SORT_BLOCK, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeSortBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Writes a sort block to the specified database.
  * @param dbID the database identification handle.
  * @param data the sort block to be written.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void writeSortBlock(byte dbID, byte data[]) throws DLPFunctionCallException, NotConnectedException {
   int i = data.length;
   byte pktData1[][] = new byte[1][i + 4];
   int j = 0;
   pktData1[0][j++] = dbID;
   pktData1[0][j++] = 0;
   j = UnsignedByte.copyCharToByteArray((char)i, pktData1[0], j);
   System.arraycopy(data, 0, pktData1[0], j, i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_SORT_BLOCK, pktData1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeSortBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Process a Remote Procedure Call request.
  * @param data the RPC request to transmit.
  * @return the result of the RPC request.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public byte[] processRPC(byte[] data) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte[][] args=new byte[1][data.length];
   System.arraycopy(data, 0, args[0], 0, data.length);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.PROCESS_RPC, args);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Unable to process RPC: " + dlperror.toString(), dlperror.getErrorCode());
   }

   return dlp_packet1.readArgument(1);
} // end-method

// --------------------------------------------------------------------------

/** Process a Remote Procedure Call request.
  * @param pkt the RPC Packet object to transmit.
  * @return the result of the RPC request.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public RPCPacket processRPC(RPCPacket pkt) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte[] data = pkt.packet2bytes();
   byte[][] args=new byte[1][data.length];
   System.arraycopy(data, 0, args[0], 0, data.length);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.PROCESS_RPC, args);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Unable to process RPC: " + dlperror.toString(), dlperror.getErrorCode());
   } // end-catch

   return new RPCPacket(dlp_packet1.readArgument(1));
} // end-method

// --------------------------------------------------------------------------

/** Reads the network synchronization information from the handheld.
  * @return the DLPNetSyncInfo object for the synchronizing device.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPNetSyncInfo readNetSyncInfo() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_NET_SYNC_INFO, null, DLP_Packet.DLP_FIRST_ARG_ID+1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet data=cmpDlpHandler.getDLPPacket(dlp_packet);
      DLPNetSyncInfo ret=new DLPNetSyncInfo(data.readArgument(1));
      return ret;
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readNetSyncInfo()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Writes the network synchronization information to the handheld.
  * @param netSyncInfo the DLPNetSyncInfo object to write.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void writeNetSyncInfo(DLPNetSyncInfo netSyncInfo) throws DLPFunctionCallException, NotConnectedException {
   byte blockData[] = netSyncInfo.object2Bytes();
   int i = blockData.length;
   byte pktData[][] = new byte[1][i];
   System.arraycopy(blockData, 0, pktData[0], 0, i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_NET_SYNC_INFO, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeSortBlock()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Reads a Feature from the handheld.
  * @param creator an integer containing the creator ID of the feature to be read.
  * @param featureNum the feature number to read.
  * @return the feature information requested.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int readFeature(int creator, char featureNum) throws DLPFunctionCallException, NotConnectedException {
   byte pktData[][] = new byte[1][6];
   int i=0;
   i = UnsignedByte.copyIntToByteArray(creator, pktData[0], i);
   i = UnsignedByte.copyCharToByteArray(featureNum, pktData[0], i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_FEATURE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet tempPacket=cmpDlpHandler.getDLPPacket(dlp_packet);

      i = 0;
      byte ret[] = tempPacket.readArgument(1);
      return UnsignedByte.unsignedBytes2Int(ret[i++], ret[i++], ret[i++], ret[i++]);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readFeature()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Opens a VFS file.
  * See the FileReference class for a set of static members that can be passed in for the openMode parameter.
  * @param volRef the volume reference to open the file from.
  * @param openMode the open mode flags for the file.
  * @param pathString the path and filename of the file to open.
  * @return the file reference to the opened file.
  * @see org.jSyncManager.API.Protocol.Util.VFS.FileReference
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public FileReference openVFSFile(VolumeReference volRef, char openMode, String pathString) throws DLPFunctionCallException, NotConnectedException {
   byte[][] argument = new byte[1][4+pathString.length()+1];
   int i=0;
   volRef.putToByteArray(argument[0]);
   i+=2;
   i = UnsignedByte.copyCharToByteArray(openMode, argument[0], i);

   byte[] temp=pathString.getBytes();
   System.arraycopy(temp, 0, argument[0], i, temp.length);
   i+=temp.length;
   argument[0][i++]=0;

   try {
      DLP_Packet reqPkt=new DLP_Packet(DLP_Packet.VFS_FILE_OPEN, argument);
      reqPkt.hostSocket = SLP.DLP_SOCKET;
      reqPkt.serverSocket = SLP.DLP_SOCKET;

      DLP_Packet respPkt=cmpDlpHandler.getDLPPacket(reqPkt);

      i = 0;
      byte ret[] = respPkt.readArgument(1);
      return new FileReference(UnsignedByte.unsignedBytes2Int(ret[i++], ret[i++], ret[i++], ret[i++]));
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.openVFSFile()", dlperror.getErrorCode());
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Sets the specified information for a database.
  * @param dbID the database ID handle of the database to modify.
  * @param clearFlags a set of flags to denote which fields should be cleared.
  * @param setFlags a set of flags to denote which flags should be set.
  * @param dbVersion the new database version.
  * @param creationDate the new creation date for the database.
  * @param modifiedDate the new modification date for the database.
  * @param backupDate the new backup date for the database.
  * @param dbTypeID the databases new type ID.
  * @param dbCreator the new creator for the database.
  * @param dbName the new name for the database.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void setDatabaseInfo(byte dbID, char clearFlags, char setFlags, char dbVersion, DLP_Date creationDate, DLP_Date modifiedDate, DLP_Date backupDate, int dbTypeID, int dbCreator, String dbName) throws DLPFunctionCallException, NotConnectedException {
   int argSize = 40;
   if (dbName!=null) {
      argSize+=dbName.length();
      if (!dbName.endsWith("\0")) argSize++;
   } else {
      argSize++;  // Just add a null.
   } /* endif */

   byte[][] argument=new byte[1][argSize];

   int i=0;
   argument[0][i++]=dbID;
   argument[0][i++]=0;
   i = UnsignedByte.copyCharToByteArray(clearFlags, argument[0], i);
   i = UnsignedByte.copyCharToByteArray(setFlags, argument[0], i);
   i = UnsignedByte.copyCharToByteArray(dbVersion, argument[0], i);

   byte[] dateTemp;

   if (creationDate!=null) {
      dateTemp=creationDate.convertToBytes();
      System.arraycopy(dateTemp, 0, argument[0], i, dateTemp.length);
      i+=8;
   } else {
      for (int j=0;j<8;j++) argument[0][i++]=0;
   } /* endif */

   if (modifiedDate!=null) {
      dateTemp=modifiedDate.convertToBytes();
      System.arraycopy(dateTemp, 0, argument[0], i, dateTemp.length);
      i+=8;
   } else {
      for (int j=0;j<8;j++) argument[0][i++]=0;
   } /* endif */

   if (backupDate!=null) {
      dateTemp=backupDate.convertToBytes();
      System.arraycopy(dateTemp, 0, argument[0], i, dateTemp.length);
      i+=8;
   } else {
      for (int j=0;j<8;j++) argument[0][i++]=0;
   } /* endif */


   i = UnsignedByte.copyIntToByteArray(dbTypeID, argument[0], i);
   i = UnsignedByte.copyIntToByteArray(dbCreator, argument[0], i);

   if (dbName!=null && dbName.length()!=0) {
      dateTemp = dbName.getBytes();
      System.arraycopy(dateTemp, 0, argument[0], i, dateTemp.length);
      
      if (dateTemp[dateTemp.length-1]!='\0') argument[0][i++]=(byte)0;      
   } else {
      // Just add a null to the end
      argument[0][i++]=(byte)0;
   } // end-if
   
   try {
      DLP_Packet reqPkt=new DLP_Packet(DLP_Packet.SET_DB_INFO, argument);
      reqPkt.hostSocket = SLP.DLP_SOCKET;
      reqPkt.serverSocket = SLP.DLP_SOCKET;

      cmpDlpHandler.getDLPPacket(reqPkt);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.setDatabaseInfo()", dlperror.getErrorCode());
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Finds the specified database by name.
  * @param flags the search flags to use.
  * @param cardNumber the card number to search on.
  * @param dbName the name of the database to find.
  * @return the handhelds search results object.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPFindDBResponse findDatabaseByName(byte flags, byte cardNumber, String dbName) throws DLPFunctionCallException, NotConnectedException {
   int i=0;
   byte[][] argument = new byte[1][3+dbName.length()];
   argument[0][i++] = flags;
   argument[0][i++] = cardNumber;
   byte[] temp=dbName.getBytes();
   System.arraycopy(temp, 0, argument[0], i, temp.length);
   i+=temp.length;
   argument[0][i++] = (byte)0;

   try {
      DLP_Packet reqPkt=new DLP_Packet(DLP_Packet.FIND_DB, argument);
      reqPkt.hostSocket = SLP.DLP_SOCKET;
      reqPkt.serverSocket = SLP.DLP_SOCKET;

      DLP_Packet respPkt=cmpDlpHandler.getDLPPacket(reqPkt);
      if (respPkt.getArgCount()==0) return null;
      else return new DLPFindDBResponse(respPkt.readArgument(1), respPkt.readArgument(2));
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.findDatabaseByName()", dlperror.getErrorCode());
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Finds information on a database using its open database handle.
  * @param flags the search flags to use.
  * @param dbID the open database handle to query.
  * @return the handhelds search results object.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPFindDBResponse findDatabaseByOpenHandle(byte flags, byte dbID) throws DLPFunctionCallException, NotConnectedException {
   int i=0;
   byte[][] argument = new byte[1][2];
   argument[0][i++] = flags;
   argument[0][i++] = dbID;

   try {
      DLP_Packet reqPkt=new DLP_Packet(DLP_Packet.FIND_DB, argument, DLP_Packet.DLP_FIRST_ARG_ID+1);
      reqPkt.hostSocket = SLP.DLP_SOCKET;
      reqPkt.serverSocket = SLP.DLP_SOCKET;

      DLP_Packet respPkt=cmpDlpHandler.getDLPPacket(reqPkt);
      if (respPkt.getArgCount()==0) return null;
      else return new DLPFindDBResponse(respPkt.readArgument(1), respPkt.readArgument(2));
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.findDatabaseByOpenHandle()", dlperror.getErrorCode());
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Finds a database based on its creator information.
  * @param flags the search flags to use.
  * @param searchFlags the search flags to use.
  * @param type the type information for the database to find.
  * @param creator the creator ID of the database to find.
  * @return the handhelds search results object.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPFindDBResponse findDatabaseByCreator(byte flags, byte searchFlags, int type, int creator) throws DLPFunctionCallException, NotConnectedException {
   int i=0;
   byte[][] argument = new byte[1][10];
   argument[0][i++] = flags;
   argument[0][i++] = searchFlags;
   i = UnsignedByte.copyIntToByteArray(type, argument[0], i);
   i = UnsignedByte.copyIntToByteArray(creator, argument[0], i);

   try {
      DLP_Packet reqPkt=new DLP_Packet(DLP_Packet.FIND_DB, argument, DLP_Packet.DLP_FIRST_ARG_ID+2);
      reqPkt.hostSocket = SLP.DLP_SOCKET;
      reqPkt.serverSocket = SLP.DLP_SOCKET;

      DLP_Packet respPkt=cmpDlpHandler.getDLPPacket(reqPkt);
      if (respPkt.getArgCount()==0) return null;
      else return new DLPFindDBResponse(respPkt.readArgument(1), respPkt.readArgument(2));
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.findDatabaseByCreator()", dlperror.getErrorCode());
   } /* endcatch */
} // end-method

// --------------------------------------------------------------------------

/** Retrieves a list of the slot reference numbers available on the device.
  * To discover how many slots are available on the device,
  * query the length of the array calls to this method return.
  * @return a list of the slot reference numbers available on the device.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  

public SlotReference[] getSlotEnumeration() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.EXPANSION_SLOT_ENUMERATE, null, DLP_Packet.DLP_FIRST_ARG_ID+1);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet respPkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      // First two bytes in argument gives us the number of slots
      byte[] arg = respPkt.readArgument(1);
      int i=0;
      int numCards = UnsignedByte.unsignedBytes2Int((byte)0, (byte)0, arg[i++], arg[i++]);
      SlotReference[] cardEnum = new SlotReference[numCards];
      for(int j=0;j<numCards;j++) cardEnum[j] = new SlotReference(UnsignedByte.unsignedBytes2Char(arg[i++], arg[i++]));
      return cardEnum;
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getSlotEnumeration()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Tests to see whether a card is present in the specified expansion slot.
  * @param slotRef the expansion slot reference to test.
  * @return <B>true</B> if a card is present, <B>false</B> otherwise.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public boolean isExpansionCardPresent(SlotReference slotRef) throws DLPFunctionCallException, NotConnectedException {
   byte pktData[][] = new byte[1][2];
   slotRef.putToByteArray(pktData[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.EXPANSION_CARD_PRESENT, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
      return true;
   } catch(DLPError dlperror) {
      // FIXME -- Check online to determine which error codes are thrown for this function.
      if (dlperror.getErrorCode() == DLP_Packet.ERR_NOT_FOUND) return false;
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.isExpansionCardPresent()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Reads the expansion card information for the given slot ID.
  * @param slotRef the expansion slot reference to test.
  * @return the expansion card information for the given slot ID.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DLPExpansionCardInfo getExpansionCardInfo(SlotReference slotRef) throws DLPFunctionCallException, NotConnectedException {
   byte pktData[][] = new byte[1][2];
   slotRef.putToByteArray(pktData[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.EXPANSION_CARD_INFO, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt = cmpDlpHandler.getDLPPacket(dlp_packet);
      return new DLPExpansionCardInfo(pkt.readArgument(1));
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getExpansionCardInfo()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** VFS File custom control method.
  * Calls to this method will make the corresponding custom control calls to the handhelds
  * VFS Manager filesystem API.
  * @param fsCreator the fsCreator value.
  * @param apiCreator the apiCreator value.
  * @param apiSelector the API Selector
  * @param buffer the data to transmit with this request.
  * @return an array of char containing the returned data.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public char[] makeVFSCustomControlRequest(int fsCreator, int apiCreator, char apiSelector, char[] buffer) throws DLPFunctionCallException, NotConnectedException {
   byte pktData[][] = new byte[1][10+buffer.length];
   int i=0;
   i = UnsignedByte.copyIntToByteArray(fsCreator, pktData[0], i);
   i = UnsignedByte.copyIntToByteArray(apiCreator, pktData[0], i);
   i = UnsignedByte.copyCharToByteArray(apiSelector, pktData[0], i);

   System.arraycopy(buffer, 0, pktData[0], 10, buffer.length);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_CUSTOM_CONTROL, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt = cmpDlpHandler.getDLPPacket(dlp_packet);
      byte[] arg = pkt.readArgument(1);
      int bufLen = UnsignedByte.unsignedBytes2Int((byte)0, (byte)0, arg[0], arg[1]);
      byte buf[] = new byte[bufLen];
      System.arraycopy(arg, 2, buf, 0, bufLen);
      return UnsignedByte.unsignedByteArrayToCharArray(buf);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.makeVFSCustomControlRequest()", dlperror.getErrorCode());
   }   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the VFS Default Directory.
  * @param volRef the volume reference number of the volume to query.
  * @param fileType a String containing the file type information.
  * @return the default directory for the specified volume and filetype.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public String getVFSDefaultDirectory(VolumeReference volRef, String fileType) throws DLPFunctionCallException, NotConnectedException {
   byte[] ft = fileType.getBytes();
   byte[][] argument = new byte[1][3+ft.length];
   volRef.putToByteArray(argument[0]);

   System.arraycopy(ft, 0, argument[0], 2, ft.length);
   argument[0][argument[0].length-1] = (byte)0;

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_GET_DEFAULT_DIR, argument);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt = cmpDlpHandler.getDLPPacket(dlp_packet);
      byte[] arg = pkt.readArgument(1);
      int bufLen = UnsignedByte.unsignedBytes2Int((byte)0, (byte)0, arg[0], arg[1]);
      byte buf[] = new byte[bufLen];
      System.arraycopy(arg, 2, buf, 0, bufLen);
      return new String(buf);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getVFSDefaultDirectory()", dlperror.getErrorCode());
   }   
} // end-method

// --------------------------------------------------------------------------

/** Creates a file on the specified VFS volume.
  * @param volRef the volume reference number of the volume to query.
  * @param filename a String containing the files path and filename.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void createVFSFile(VolumeReference volRef, String filename) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][3+filename.length()];
   volRef.putToByteArray(pktData[0]);

   byte[] fname = filename.getBytes();
   System.arraycopy(fname, 0, pktData[0], 2, fname.length);
   pktData[0][pktData[0].length-1] = (byte)0;
  
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_CREATE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
       
   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
      return;
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.createVFSFile()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Closes the specified file reference on a VFS volume.
  * @param file the file reference of the file to close.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void closeVFSFile(FileReference file) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][4];
   file.putToByteArray(pktData[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_CLOSE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
          
   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
      return;
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.closeVFSFile()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Imports a handheld database from a file on a VFS filesystem.
  * Calling this method will take a PRC or PDB file on a VFS volume, and will install it as a
  * handheld database.
  * @param volRef the volume reference number of the volume to query.
  * @param filename a String containing the files path and filename.
  * @return the ImportDBFromVFSFileResponse object containing the operations results.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public ImportDBFromVFSFileResponse importDatabaseFromVFSFile(VolumeReference volRef, String filename) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][3+filename.length()];
   volRef.putToByteArray(pktData[0]);

   byte[] fname = filename.getBytes();
   System.arraycopy(fname, 0, pktData[0], 2, fname.length);
   pktData[0][3+filename.length()-1] = (byte)0;
  
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_IMPORT_DB_FROM_FILE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
       
   try {
      DLP_Packet pkt = cmpDlpHandler.getDLPPacket(dlp_packet);
      return new ImportDBFromVFSFileResponse(pkt.readArgument(1));
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.importDatabaseFromVFSFile()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Exports a handheld database to a file on a VFS filesystem.
  * Calling this method will take a handheld database, and will then save it to a VFS filesystem
  * as a PRC or PDB file.
  * @param volRef the volume reference number of the volume to query.
  * @param cardNum the card number the database resides on.
  * @param dbID the databases ID number.
  * @param filename a String containing the files path and filename.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void exportDatabaseToVFSFile(VolumeReference volRef, char cardNum, int dbID, String filename) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][9+filename.length()];
   volRef.putToByteArray(pktData[0]);
   UnsignedByte.copyCharToByteArray(cardNum, pktData[0], 2);
   UnsignedByte.copyIntToByteArray(dbID, pktData[0], 4);

   byte[] fname = filename.getBytes();
   System.arraycopy(fname, 0, pktData[0], 8, fname.length);
   pktData[0][9+filename.length()-1] = (byte)0;
  
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_EXPORT_DB_TO_FILE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
       
   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.importDatabaseFromVFSFile()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Runs a loopback test with the device.
  * @param data the data to transmit.
  * @return the data that was received back form the handheld.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public byte[] doLoopbackTest(byte[] data) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][4+data.length];
   UnsignedByte.copyIntToByteArray(data.length, pktData[0], 0);
   System.arraycopy(data, 0, pktData[0], 4, data.length);
  
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.DO_LOOPBACK_TEST, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
       
   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      byte[] arg = pkt.readArgument(1);
      int dataSize = UnsignedByte.unsignedBytes2Int(arg[0], arg[1], arg[2], arg[3]);
      byte[] ret = new byte[dataSize];
      System.arraycopy(arg, 4, ret, 0, dataSize);
      return ret;
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.doLoopbackTest()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Deletes the specified file from a VFS filesystem.
  * @param volRef the volume reference number of the volume to delete from.
  * @param filename a String containing the files path and filename.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void deleteVFSFile(VolumeReference volRef, String filename) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][3+filename.length()];
   volRef.putToByteArray(pktData[0]);

   byte[] fname = filename.getBytes();
   System.arraycopy(fname, 0, pktData[0], 2, fname.length);
   pktData[0][3+filename.length()-1] = (byte)0;
  
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_DELETE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
       
   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.deleteVFSFile()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Renames the specified VFS file to the newly specified name.
  * @param volRef the volume reference number of the volume to delete from.
  * @param oldFilename a String containing the name of the file to be renamed.
  * @param newFilename a String containing the new name for the file.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void renameVFSFile(VolumeReference volRef, String oldFilename, String newFilename) throws DLPFunctionCallException, NotConnectedException {
   int pktSize = 6+oldFilename.length()+newFilename.length();
   byte[][] pktData = new byte[1][pktSize];
   volRef.putToByteArray(pktData[0]);

   pktData[0][2]=(byte)0;
   pktData[0][3]=(byte)2;     // The number of packed strings included.

   byte[] fname = oldFilename.getBytes();
   System.arraycopy(fname, 0, pktData[0], 4, fname.length);
   pktData[0][oldFilename.length()+4] = (byte)0;
   fname = newFilename.getBytes();
   System.arraycopy(fname, 0, pktData[0], oldFilename.length()+5, fname.length);
   pktData[0][pktSize] = (byte)0;
  
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_RENAME, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
       
   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.renameVFSFile()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the location of the file pointer in the specified VFS file.
  * @param file the file reference of the file to query.
  * @return an integer containing the value for the specified files current I/O position pointer.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int queryVFSFilePosition(FileReference file) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][4];
   file.putToByteArray(pktData[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_TELL, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet tempPacket=cmpDlpHandler.getDLPPacket(dlp_packet);
      byte ret[] = tempPacket.readArgument(1);
      return UnsignedByte.unsignedBytes2Int(ret[0], ret[1], ret[2], ret[3]);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.queryVFSFilePosition()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Resizes the specified file to the specified new size in bytes.
  * @param file the file reference of the file to resize.
  * @param newSize the new size of the file.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void resizeVFSFile(FileReference file, int newSize) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][8];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyIntToByteArray(newSize, pktData[0], 4);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_RESIZE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.resizeVFSFile()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the file attributes for the specified file.
  * @param file the file reference of the file to query.
  * @return an integer containing the files attributes bitmap.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int queryVFSFileAttributes(FileReference file) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][4];
   file.putToByteArray(pktData[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_GET_ATTRS, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet tempPacket=cmpDlpHandler.getDLPPacket(dlp_packet);
      byte ret[] = tempPacket.readArgument(1);
      return UnsignedByte.unsignedBytes2Int(ret[0], ret[1], ret[2], ret[3]);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.queryVFSFileAttributes()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Sets the atttributes for the specified file
  * @param file the file reference of the file to set the attributes for.
  * @param attributes the new file attributes bitmap.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void setVFSFileAttributes(FileReference file, int attributes) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][8];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyIntToByteArray(attributes, pktData[0], 4);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_SET_ATTRS, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.setVFSFileAttributes()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Retrieves a file date for the specified file.
  * This method can return three possible file dates:  the creation date, modified date, and last accessed date.
  * To specify which to return, use one of the date constants in the FileReference class.
  * @see org.jSyncManager.API.Protocol.Util.VFS.FileReference
  * @param file the file reference of the file to query.
  * @param dateType the date type to return.
  * @return a long containing the requested date.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public long getVFSFileDate(FileReference file, char dateType) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][6];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyCharToByteArray(dateType, pktData[0], 4);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_GET_DATES, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet tempPacket=cmpDlpHandler.getDLPPacket(dlp_packet);
      byte ret[] = tempPacket.readArgument(1);
      return UnsignedByte.unsignedBytes2Long4(ret[0], ret[1], ret[2], ret[3]);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getVFSFileDate()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Sets the specified date for the specified file.
  * This method can set three possible file dates:  the creation date, modified date, and last accessed date.
  * To specify which to set, use one of the date constants in the FileReference class.
  * @see org.jSyncManager.API.Protocol.Util.VFS.FileReference
  * @param file the file reference of the file to query.
  * @param dateType the date type to be set.
  * @param newValue the new value for the specified date.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void setVFSFileDate(FileReference file, char dateType, long newValue) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][8];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyCharToByteArray(dateType, pktData[0], 4);
   UnsignedByte.copyLongToByteArray4(newValue, pktData[0], 6);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_SET_DATES, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.setVFSFileDateElement()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the size of the specified file.
  * @param file the file reference of the file to query.
  * @return an integer containing the requested file size.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int getVFSFileSize(FileReference file) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][4];
   file.putToByteArray(pktData[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_SIZE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet tempPacket=cmpDlpHandler.getDLPPacket(dlp_packet);
      byte ret[] = tempPacket.readArgument(1);
      return UnsignedByte.unsignedBytes2Int(ret[0], ret[1], ret[2], ret[3]);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getVFSFileSize()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Creates the specified directory on the specified VFS volume.
  * @param volRef the volume reference number of the volume to create the directory onto.
  * @param pathname a String containing the directory's path.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void createVFSDirectory(VolumeReference volRef, String pathname) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][3+pathname.length()];
   volRef.putToByteArray(pktData[0]);

   byte[] fname = pathname.getBytes();
   System.arraycopy(fname, 0, pktData[0], 2, fname.length);
   pktData[0][3+pathname.length()-1] = (byte)0;
  
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_DIR_CREATE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
       
   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.createVFSDirectory()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Formats the specified VFS volume.
  * @param filesystemRefNum the filesystem reference number to use to do the formatting.
  * @param flags the filesystem-specifiec format flags.
  * @param mountParams the filesystem-specific mounting parameters.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void formatVFSVolume(char filesystemRefNum, byte flags, MountParameters mountParams) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][6+mountParams.getSize()];
   UnsignedByte.copyCharToByteArray(filesystemRefNum, pktData[0], 0);
   UnsignedByte.copyCharToByteArray((char)mountParams.getSize(), pktData[0], 2);
   pktData[0][4] = flags;
   pktData[0][5] = (byte)0;

   mountParams.putToByteArray(pktData[0], 6);
  
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_VOLUME_FORMAT, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
       
   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.formatVFSVolume()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Enumerates all the VFS volumes available on the system.
  * @return an array containing all of the available VFS volumes on the handheld device.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public VolumeReference[] enumerateVFSVolumes() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_VOLUME_ENUMERATE, null);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt = cmpDlpHandler.getDLPPacket(dlp_packet);

      int j = 0;
      byte data[] = pkt.readArgument(1);
      VolumeReference ret[] = new VolumeReference[UnsignedByte.unsignedBytes2Char(data[j++], data[j++])];
      for(int k = 0; k < ret.length; k++) ret[k] = new VolumeReference(UnsignedByte.unsignedBytes2Char(data[j++], data[j++]));
      return ret;
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.enumerateVFSVolumes()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/** Retrieves the VFS Volume label.
  * @param volRef the volume reference number of the volume to query.
  * @return the volume label for the specified VFS volume.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public String getVFSVolumeLabel(VolumeReference volRef) throws DLPFunctionCallException, NotConnectedException {
   byte[][] argument = new byte[1][2];
   volRef.putToByteArray(argument[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_VOLUME_GET_LABEL, argument);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt = cmpDlpHandler.getDLPPacket(dlp_packet);
      byte[] arg = pkt.readArgument(1);
      return new String(arg).trim();
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getVFSVolumeLabel()", dlperror.getErrorCode());
   }   
} // end-method

// --------------------------------------------------------------------------

/** Sets the volume label for the specified VFS Volume.
  * @param volRef the volume reference number of the volume to query.
  * @param newLabel the new label to use on the specified volume.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */  
public void setVFSVolumeLabel(VolumeReference volRef, String newLabel) throws DLPFunctionCallException, NotConnectedException {
   byte[] label = newLabel.getBytes();
   byte[][] pktData = new byte[1][3+label.length];
   volRef.putToByteArray(pktData[0]);

   System.arraycopy(label, 0, pktData[0], 2, label.length);
   pktData[0][pktData[0].length-1] = (byte)0;
  
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_VOLUME_SET_LABEL, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;
       
   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.setVFSVolumeLabel()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Determines wether or not the given file reference's pointer is at the End Of File (EOF).
  * @param file the file reference of the file to query.
  * @return <B>true</B> if we're at the end-of-file, <B>false</B> otherwise.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public boolean isVFSFileAtEOF(FileReference file) throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][4];
   file.putToByteArray(pktData[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_EOF, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
      // If an exception isn't thrown, we're not at EOF.
      return false;
   } catch(DLPError dlperror) {
      // If an ERR_VFS_END_OF_FILE exception is thrown, we are at EOF.
      if (dlperror.getErrorCode() == DLP_Packet.ERR_VFS_END_OF_FILE) return true;
      // Otherwise, we've encountered some other error that needs to be rethrown.
      else throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.isVFSFileAtEOF()", dlperror.getErrorCode());
   }
} // end-method

// --------------------------------------------------------------------------

/** Reads the specified number of bytes from a VFS file.
  * @param file the file reference to read from.
  * @param numBytes the number of bytes to be read.
  * @return an array of bytes containing the read data.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public byte[] readVFSFile(FileReference file, int numBytes)  throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][8];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyIntToByteArray(numBytes, pktData[0], 4);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_READ, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      byte[] arg = pkt.readArgument(1);
      int size = UnsignedByte.unsignedBytes2Int(arg[0], arg[1], arg[2], arg[3]);

      byte[] ret = new byte[size];
      int next = 0;
      
      while (next<size) {
         // Try to read the next packet
         byte[] temp = cmpDlpHandler.readRawPacket();
         System.arraycopy(temp, 0, ret, next, temp.length);
         next+=temp.length;
      } // end-while
      
      return ret;
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readVFSFile()", dlperror.getErrorCode());
   }   
} // end-method

// --------------------------------------------------------------------------

/** Reads the specified number of bytes from a VFS file, and outputs it to a stream.
  * This method is less memory intensive than readVFSFile for large files.
  * @param file the file reference to read from.
  * @param numBytes the number of bytes to be read.
  * @param out the OutputStream object to write the data to.
  * @return the number of bytes written to the stream.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int readVFSFileToStream(FileReference file, int numBytes, OutputStream out)  throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][8];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyIntToByteArray(numBytes, pktData[0], 4);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_READ, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      byte[] arg = pkt.readArgument(1);
      int size = UnsignedByte.unsignedBytes2Int(arg[0], arg[1], arg[2], arg[3]);

      int next = 0;
      
      while (next<size) {
         // Try to read the next packet
         byte[] temp = cmpDlpHandler.readRawPacket();
         out.write(temp);
         next+=temp.length;
      } // end-while
      return next;
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readVFSFileToStream()", dlperror.getErrorCode());
   } catch (IOException e) {
      throw new DLPFunctionCallException("*** Caught IO Exception "+e.toString(), 0);
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Write the specified data to a VFS file.
  * @param file the file reference to write to.
  * @param data the data to be written.
  * @return the response from the handheld write proccess.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int writeVFSFile(FileReference file, byte[] data)  throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][8];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyIntToByteArray(data.length, pktData[0], 4);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_WRITE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      cmpDlpHandler.writeRawPacket(data, SLP.DLP_SOCKET, SLP.DLP_SOCKET);
      
      pkt = cmpDlpHandler.getDLPPacket();
      byte[] arg = pkt.readArgument(1);
      return UnsignedByte.unsignedBytes2Int(arg[0], arg[1], arg[2], arg[3]);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeVFSFile()", dlperror.getErrorCode());
   }   
} // end-method

// --------------------------------------------------------------------------

/** Seeks to the specified position in the specified VFS file.
  * @param file the file reference to seek in.
  * @param origin the location to seek from.
  * @see org.jSyncManager.API.Protocol.Util.VFS.FileReference#SEEK_ORIGIN_BEGINNING
  * @see org.jSyncManager.API.Protocol.Util.VFS.FileReference#SEEK_ORIGIN_CURRENT_POSITION
  * @see org.jSyncManager.API.Protocol.Util.VFS.FileReference#SEEK_ORIGIN_END
  * @param offset the offset to seek to (may be negative).
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public void seekVFSFile(FileReference file, char origin, int offset)  throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][10];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyCharToByteArray(origin, pktData[0], 4);
   UnsignedByte.copyIntToByteArray(offset, pktData[0], 6);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_SEEK, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.seekVFSFile()", dlperror.getErrorCode());
   }   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the media type for the given slot identifier.
  * @param slotRef the slot reference to query.
  * @return the slot reference ID.
  * @see org.jSyncManager.API.Protocol.Util.VFS.SlotReference
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int getSlotMediaType(SlotReference slotRef)  throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][4];
   slotRef.putToByteArray(pktData[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.EXPANSION_SLOT_MEDIA_TYPE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      byte[] arg = pkt.readArgument(1);
      return UnsignedByte.unsignedBytes2Int(arg[0], arg[1], arg[2], arg[3]);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getSlotMediaType()", dlperror.getErrorCode());
   } // end-catch
} // end-method

// --------------------------------------------------------------------------

/** Write the specified data stream to a VFS file.
  * @param file the file reference to write to.
  * @param stream the data stream to be written from.
  * @param length the number of bytes to be written.
  * @return the response from the handheld write proccess.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int writeVFSFileFromStream(FileReference file, InputStream stream, int length)  throws DLPFunctionCallException, NotConnectedException {
   byte[] temp = new byte[length];
   int len = 0;
   try {
      len = stream.read(temp);
   } catch (IOException e) {
      throw new DLPFunctionCallException("*** Caught IO Exception " + e.toString() + " in JHotSync.writeVFSFileFromStream()", 0);
   } // end-method
   byte[] data = new byte[len];
   System.arraycopy(temp, 0, data, 0, len);

   byte[][] pktData = new byte[1][8];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyIntToByteArray(len, pktData[0], 4);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_WRITE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      
      cmpDlpHandler.writeRawPacket(data, SLP.DLP_SOCKET, SLP.DLP_SOCKET);
      
      pkt = cmpDlpHandler.getDLPPacket();
      byte[] arg = pkt.readArgument(1);
      return UnsignedByte.unsignedBytes2Int(arg[0], arg[1], arg[2], arg[3]);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeVFSFileFromStream()", dlperror.getErrorCode());
   }   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves an enumeration of the entries in the specified directory.
  * @param file the file reference of the directory to enumerate.
  * @param iterator the directory entry iterator (pass 0 to start the enumeration).
  * @return the enumeration of the directory entries.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public DirectoryEntryEnumeration enumerateDirectory(FileReference file, int iterator)  throws DLPFunctionCallException, NotConnectedException {
   final int bufferSize = 4096;
   byte[] temp = new byte[bufferSize];    // A 4KB input buffer.

   byte[][] pktData = new byte[1][12];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyIntToByteArray(iterator, pktData[0], 4);
   UnsignedByte.copyIntToByteArray(bufferSize, pktData[0], 8);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_DIR_ENTRY_ENUMERATE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      return new DirectoryEntryEnumeration(pkt.readArgument(1));
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.enumerateDirectory()", dlperror.getErrorCode());
   }   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the volume information for the specified volume.
  * @param volRef the volume reference to query.
  * @return the VolumeInfo object for this volume.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public VolumeInfo getVFSVolumeInfo(VolumeReference volRef)  throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][4];
   volRef.putToByteArray(pktData[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_VOLUME_INFO, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      return new VolumeInfo(pkt.readArgument(1));
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getVFSVolumeInfo()", dlperror.getErrorCode());
   }   
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the volume size information for the specified volume.
  * @param volRef the volume reference to query.
  * @return the VolumeSize object for this volume.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public VolumeSize getVFSVolumeSize(VolumeReference volRef)  throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][4];
   volRef.putToByteArray(pktData[0]);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_VOLUME_SIZE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      return new VolumeSize(pkt.readArgument(1));
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getVFSVolumeSize()", dlperror.getErrorCode());
   }   
} // end-method

// --------------------------------------------------------------------------

/** Write the specified data of specified length to a VFS file.
  * @param file the file reference to write to.
  * @param data the data to be written.
  * @param dataLen the number of bytes in the buffer to be written.
  * @return the response from the handheld write proccess.
  * @exception DLPFunctionCallException thrown if a DLP error results from this request.
  * @exception NotConnectedException if we're not connected, or the connection is lost during processing.
  */
public int writeVFSFile(FileReference file, byte[] data, int dataLen)  throws DLPFunctionCallException, NotConnectedException {
   byte[][] pktData = new byte[1][8];
   byte[] txData = new byte[dataLen];
   file.putToByteArray(pktData[0]);
   UnsignedByte.copyIntToByteArray(dataLen, pktData[0], 4);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.VFS_FILE_WRITE, pktData);
   dlp_packet.hostSocket = SLP.DLP_SOCKET;
   dlp_packet.serverSocket = SLP.DLP_SOCKET;

   try {
      DLP_Packet pkt=cmpDlpHandler.getDLPPacket(dlp_packet);
      System.arraycopy(data, 0, txData, 0, dataLen);
      cmpDlpHandler.writeRawPacket(txData, SLP.DLP_SOCKET, SLP.DLP_SOCKET);
      
      pkt = cmpDlpHandler.getDLPPacket();
      byte[] arg = pkt.readArgument(1);
      return UnsignedByte.unsignedBytes2Int(arg[0], arg[1], arg[2], arg[3]);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeVFSFile()", dlperror.getErrorCode());
   }   
} // end-method

// ==========================================================================

} // end-class
