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
// $Id: JHotSync.java,v 1.9 2003/04/23 00:22:49 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Transport.*;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Calendar;

// ==========================================================================

/** JHotSync class.
  * This class provides high-level access to HotSync function calls.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/23 00:22:49 $.
  * @version $Revision: 1.9 $
  */

public class JHotSync {
   SLP slpHandler = null;
   PADP padpHandler = null;
   CMP_DLP cmpDlpHandler = null;
   SLPTransportInterface transport = null;
   final static DLPVersion DLP_VERSION = new DLPVersion(1,3);
   USB usbHandler=null;

// ==========================================================================

public JHotSync(CMP_DLP cmp_dlp) {
   cmpDlpHandler = cmp_dlp;
}  // end-constructor

// ==========================================================================

public JHotSync(SLPTransportInterface transport) {
   transport = transport;

   if (transport instanceof SerialTransportInterface) {
     slpHandler = new SLP(transport);
     slpHandler.setDebugOutputStream(System.out);
   
     padpHandler = new PADP(slpHandler);
     cmpDlpHandler = new CMP_DLP(padpHandler);
   } /* endif */

   if (transport instanceof USBTransportInterface) {
      usbHandler=new USB((USBTransportInterface)transport);
      cmpDlpHandler = new CMP_DLP(usbHandler);
   } /* endif */
} // end-constructor

// ==========================================================================

public void addSyncLogEntry(String s) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[] = s.getBytes();
   byte pktData1[][] = new byte[1][pktData0.length + 1];
   int i = 0;
   for(i = 0; i < pktData0.length; i++) pktData1[0][i] = pktData0[i];

   pktData1[0][i] = 0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.ADD_SYNC_LOG_ENTRY, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.cleanupDatabase()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void cleanupDatabase(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][1];
   pktData0[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.CLEANUP_DATABASE, pktData0);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.cleanupDatabase()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void closeAllDatabases() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.CLOSE_DATABASE, null, 33);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.closeAllDatabases()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void closeDatabase(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][1];
   pktData0[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.CLOSE_DATABASE, pktData0);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.closeDatabase()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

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

public byte createDatabase(byte card, int creator, int type, String dbName, char flags, char version) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][15 + dbName.length()];
   int k = 0;
   pktData1[0][k++] = (byte)((creator & 0xff000000) / 0x1000000);
   pktData1[0][k++] = (byte)((creator & 0xff0000) / 0x10000);
   pktData1[0][k++] = (byte)((creator & 0xff00) / 256);
   pktData1[0][k++] = (byte)(creator & 0xff);
   pktData1[0][k++] = (byte)((type & 0xff000000) / 0x1000000);
   pktData1[0][k++] = (byte)((type & 0xff0000) / 0x10000);
   pktData1[0][k++] = (byte)((type & 0xff00) / 256);
   pktData1[0][k++] = (byte)(type & 0xff);
   pktData1[0][k++] = card;
   pktData1[0][k++] = 0;
   pktData1[0][k++] = (byte)((flags & 0xff00) / 256);
   pktData1[0][k++] = (byte)(flags & 0xff);
   pktData1[0][k++] = (byte)((version & 0xff00) / 256);
   pktData1[0][k++] = (byte)(version & 0xff);
   byte pktData0[] = dbName.getBytes();

   for(int l = 0; l < pktData0.length; l++) pktData1[0][k++] = pktData0[l];

   pktData1[0][k++] = 0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.CREATE_DATABASE, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.createDatabase()", dlperror.getErrorCode());
   }

   pktData0 = dlp_packet1.readArgument(1);
   return pktData0[0];
} //end-method

// --------------------------------------------------------------------------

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
   pktData1[0][i++] = (byte)((flags & 0xff00) / 256);
   pktData1[0][i++] = (byte)(flags & 0xff);
   pktData1[0][i++] = (byte)((version & 0xff00) / 256);
   pktData1[0][i++] = (byte)(version & 0xff);
   pktData0 = dbName.getBytes();
   for(int l = 0; l < pktData0.length; l++) pktData1[0][i++] = pktData0[l];

   pktData1[0][i++] = 0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.CREATE_DATABASE, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.createDatabase()", dlperror.getErrorCode());
   }

   pktData0 = dlp_packet1.readArgument(1);
   return pktData0[0];
} //end-method

// --------------------------------------------------------------------------

public void deleteDatabase(byte card, String dbName) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[] = dbName.getBytes();
   byte pktData1[][] = new byte[1][2 + dbName.length() + 1];
   int i = 0;
   pktData1[0][i++] = card;
   pktData1[0][i++] = 0;
   for(int j = 0; j < pktData0.length; j++) pktData1[0][i++] = pktData0[j];

   pktData1[0][i++] = 0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.DELETE_DATABASE, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.deleteDatabase()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void deleteRecord(byte dbID, byte flags, int recordID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][6];
   int j = 0;
   pktData0[0][j++] = dbID;
   pktData0[0][j++] = flags;
   pktData0[0][j++] = (byte)((recordID & 0xff000000) / 0x1000000);
   pktData0[0][j++] = (byte)((recordID & 0xff0000) / 0x10000);
   pktData0[0][j++] = (byte)((recordID & 0xff00) / 256);
   pktData0[0][j++] = (byte)((recordID & 0xff) / 1);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.DELETE_RECORD, pktData0);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.deleteRecord()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void deleteResource(byte dbID, byte flags, int type, char resourceID) throws DLPFunctionCallException, NotConnectedException {
   byte adbID[][] = new byte[1][8];
   int j = 0;
   adbID[0][j++] = dbID;
   adbID[0][j++] = flags;
   adbID[0][j++] = (byte)((type & 0xff000000) / 0x1000000);
   adbID[0][j++] = (byte)((type & 0xff0000) / 0x10000);
   adbID[0][j++] = (byte)((type & 0xff00) / 256);
   adbID[0][j++] = (byte)((type & 0xff) / 1);
   adbID[0][j++] = (byte)((resourceID & 0xff00) / 256);
   adbID[0][j++] = (byte)((resourceID & 0xff) / 1);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.DELETE_RESOURCE, adbID);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.deleteResource()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void disconnect() throws NotConnectedException {
   cmpDlpHandler.disconnect();
} //end-method

// --------------------------------------------------------------------------

public void disconnect(char reasonCode) throws NotConnectedException {
   cmpDlpHandler.disconnect(reasonCode);
} //end-method

// --------------------------------------------------------------------------

public DLPBlock getApplicationBlock(byte dbID, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   Object obj = null;
   byte pktData1[][] = new byte[1][6];
   int k = 0;
   pktData1[0][k++] = dbID;
   pktData1[0][k++] = 0;
   pktData1[0][k++] = (byte)((offset & 0xff00) / 256);
   pktData1[0][k++] = (byte)(offset & 0xff);
   pktData1[0][k++] = (byte)((length & 0xff00) / 256);
   pktData1[0][k++] = (byte)(length & 0xff);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_APP_BLOCK, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      DLP_Packet dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
      byte pktData0[] = dlp_packet1.readArgument(1);
      return new DLPBlock(pktData0);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getApplicationBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public CMP_DLP getCmpDlpHandler() {
   return cmpDlpHandler;
} //end-method

// --------------------------------------------------------------------------

/** Gets the list of information on the databases stored on the remote Palm Computing Platform device. 
  * @param searchFlags the search flags to use for reading the database info (ie: DLPDatabase.RAM_BASED and DLPDatabase.ROM_BASED) 
  * @param cardNumber  the card number to read database information objects from. 
  * @param startIndex  the start index for reading database information objects. 
  * @return the DLPDatabaseListGroup object containing the read database information objects. 
  * @exception  DLPFunctionCallException Thrown if there is an error in processing the request.
  * @exception  NotConnectedException thrown if the connection is lost while processing this command.
  * @see org.jSyncManager.API.Protocol.Util.DLPDatabaseListGroup
  * @see org.jSyncManager.API.Protocol.Util.DLPDatabase 
  */

public DLPDatabaseListGroup getDatabaseList(byte searchFlags, byte cardNumber, char startIndex) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte temp[][] = new byte[1][4];
   temp[0][0] = searchFlags;
   temp[0][1] = cardNumber;
   temp[0][2] = (byte)((startIndex & 0xff00) / 256);
   temp[0][3] = (byte)(startIndex & 0xff);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_DATABASE_LIST, temp);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getDatabaseList()", dlperror.getErrorCode());
   }
   return new DLPDatabaseListGroup(dlp_packet1.readArgument(1));
} //end-method

// --------------------------------------------------------------------------

public int getOpenDatabaseInfo(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][1];
   pktData1[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_OPEN_DB_INFO, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getOpenDatabaseInfo()", dlperror.getErrorCode());
   }
   byte adbID[] = dlp_packet1.readArgument(1);
   return UnsignedByte.unsignedBytes2Char(adbID[0], adbID[1]);
} //end-method

// --------------------------------------------------------------------------

public PADP getPADPHandler() {
   return padpHandler;
} //end-method

// --------------------------------------------------------------------------

public SLP getSLPHandler() {
   return slpHandler;
} //end-method

// --------------------------------------------------------------------------

public DLPBlock getSortBlock(byte dbID, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   Object obj = null;
   byte pktData1[][] = new byte[1][6];
   int k = 0;
   pktData1[0][k++] = dbID;
   pktData1[0][k++] = 0;
   pktData1[0][k++] = (byte)((offset & 0xff00) / 256);
   pktData1[0][k++] = (byte)(offset & 0xff);
   pktData1[0][k++] = (byte)((length & 0xff00) / 256);
   pktData1[0][k++] = (byte)(length & 0xff);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_SORT_BLOCK, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      DLP_Packet dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
      byte pktData0[] = dlp_packet1.readArgument(1);
      return new DLPBlock(pktData0);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getApplicationBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/**
 * @return int
 */

public int getSpeed() {
   return cmpDlpHandler.getSpeed();
} //end-method

// --------------------------------------------------------------------------

public DLPStorageInfo getStorageInfo(byte card) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet respPkt = null;
   byte pktData[][] = new byte[1][2];
   pktData[0][0] = card;
   pktData[0][1] = 0;
   DLP_Packet reqPkt = new DLP_Packet(DLP_Packet.READ_STORAGE_INFO, pktData);
   reqPkt.hostSocket = 3;
   reqPkt.serverSocket = 3;

   try {
      respPkt = cmpDlpHandler.getDLPPacket(reqPkt);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getStorageInfo()", dlperror.getErrorCode());
   }
   
   DLPStorageInfo dlpstorageinfo = new DLPStorageInfo(respPkt.readArgument(1), respPkt.readArgument(2));
   return dlpstorageinfo;
} //end-method

// --------------------------------------------------------------------------

public DLPSystemInfo getSystemInfo() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet respPkt = null;
   byte pktData[][] = new byte[1][4];
   pktData[0]=DLP_VERSION.versionAsBytes();

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_SYSTEM_INFO, pktData);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      respPkt = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getSystemInfo()", dlperror.getErrorCode());
   }
   respPkt.readArgument(1);
   return new DLPSystemInfo(respPkt.readArgument(1), respPkt.readArgument(2));
} //end-method

// --------------------------------------------------------------------------

public Calendar getTime() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.GET_TIME, null);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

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

public DLPUserInfo getUserInfo() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_USER_INFO, null);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Unable to read user info: " + dlperror.toString(), dlperror.getErrorCode());
   }
   return new DLPUserInfo(dlp_packet1.readArgument(1));
} //end-method

// --------------------------------------------------------------------------

public boolean isConnected() {
   return cmpDlpHandler.isConnected();
} //end-method

// --------------------------------------------------------------------------

public void moveCategory(byte dbID, byte from, byte to) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][4];
   pktData0[0][0] = dbID;
   pktData0[0][1] = to;
   pktData0[0][2] = from;
   pktData0[0][3] = 0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.MOVE_CATEGORY, pktData0);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.moveCategory()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void openConduit() throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.OPEN_CONDUIT, null);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.openConduit()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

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
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.openDatabase()", dlperror.getErrorCode());
   }

   pktData0 = dlp_packet1.readArgument(1);
   return pktData0[0];
} //end-method

// --------------------------------------------------------------------------

/**
 * @return DLPAppPreference
 * @param creatorID int
 * @param prefID char
 * @param size char
 * @param flags byte
 */

public DLPAppPreference readAppPreference(int creatorID, char prefID, char size, byte flags) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][10];
   int j = 0;
   pktData1[0][j++] = (byte)((creatorID & 0xff000000) / 0x1000000);
   pktData1[0][j++] = (byte)((creatorID & 0xff0000) / 0x10000);
   pktData1[0][j++] = (byte)((creatorID & 0xff00) / 256);
   pktData1[0][j++] = (byte)((creatorID & 0xff) / 1);
   pktData1[0][j++] = (byte)((prefID & 0xff00) / 256);
   pktData1[0][j++] = (byte)((prefID & 0xff) / 1);
   pktData1[0][j++] = (byte)((size & 0xff00) / 256);
   pktData1[0][j++] = (byte)((size & 0xff) / 1);
   pktData1[0][j++] = flags;
   pktData1[0][j++] = (byte)0;
   
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_APP_PREFERENCE, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror)    {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readAppPreference()", dlperror.getErrorCode());
   }
   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPAppPreference(pktData0);
} //end-method

// --------------------------------------------------------------------------

public DLPRecord readNextModifiedRecord(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet pkt = null;
   byte data[][] = new byte[1][1];
   data[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_NEXT_MOD_REC, data);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      pkt = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readNextModifiedRecord()", dlperror.getErrorCode());
   }
   byte data2[] = pkt.readArgument(1);
   return new DLPRecord(data2);
} //end-method

// --------------------------------------------------------------------------

public DLPRecord readNextModifiedRecordInCategory(byte dbID, byte category) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][2];
   int i = 0;
   pktData1[0][i++] = dbID;
   pktData1[0][i++] = category;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_NEXT_MOD_REC_IN_CAT, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;
   
   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readNextRecordInCategory()", dlperror.getErrorCode());
   }
   
   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPRecord(pktData0);
} //end-method

// --------------------------------------------------------------------------

public DLPRecord readNextRecordInCategory(byte dbID, byte category) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][2];
   int i = 0;
   pktData1[0][i++] = dbID;
   pktData1[0][i++] = category;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_NEXT_REC_IN_CAT, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;
   
   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readNextRecordInCategory()", dlperror.getErrorCode());
   }
   
   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPRecord(pktData0);
} //end-method

// --------------------------------------------------------------------------

public DLPRecord readRecord(byte dbID, char index, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][8];
   int i = 0;
   pktData1[0][i++] = dbID;
   pktData1[0][i++] = 0;
   pktData1[0][i++] = (byte)((index & 0xff00) / 256);
   pktData1[0][i++] = (byte)((index & 0xff) / 1);
   pktData1[0][i++] = (byte)((offset & 0xff00) / 256);
   pktData1[0][i++] = (byte)((offset & 0xff) / 1);
   pktData1[0][i++] = (byte)((length & 0xff00) / 256);
   pktData1[0][i++] = (byte)((length & 0xff) / 1);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_RECORD, pktData1, 33);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readRecord()", dlperror.getErrorCode());
   }

   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPRecord(pktData0);
} //end-method

// --------------------------------------------------------------------------

public DLPRecord readRecord(byte dbID, int id, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][10];
   int j = 0;
   pktData1[0][j++] = dbID;
   pktData1[0][j++] = 0;
   pktData1[0][j++] = (byte)((id & 0xff000000) / 0x1000000);
   pktData1[0][j++] = (byte)((id & 0xff0000) / 0x10000);
   pktData1[0][j++] = (byte)((id & 0xff00) / 256);
   pktData1[0][j++] = (byte)((id & 0xff) / 1);
   pktData1[0][j++] = (byte)((offset & 0xff00) / 256);
   pktData1[0][j++] = (byte)((offset & 0xff) / 1);
   pktData1[0][j++] = (byte)((length & 0xff00) / 256);
   pktData1[0][j++] = (byte)((length & 0xff) / 1);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_RECORD, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror)    {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readRecord()", dlperror.getErrorCode());
   }

   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPRecord(pktData0);
} //end-method

// --------------------------------------------------------------------------

public int[] readRecordIDList(byte dbID, byte flags, char start, char maxEntries) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][6];
   int i = 0;
   pktData1[0][i++] = dbID;
   pktData1[0][i++] = flags;
   pktData1[0][i++] = (byte)((start & 0xff00) / 256);
   pktData1[0][i++] = (byte)((start & 0xff) / 1);
   pktData1[0][i++] = (byte)((maxEntries & 0xff00) / 256);
   pktData1[0][i++] = (byte)((maxEntries & 0xff) / 1);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_REC_ID_LIST, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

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

public DLPResource readResource(byte dbID, char index, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][8];
   int i = 0;
   pktData1[0][i++] = dbID;
   pktData1[0][i++] = 0;
   pktData1[0][i++] = (byte)((index & 0xff00) / 256);
   pktData1[0][i++] = (byte)((index & 0xff) / 1);
   pktData1[0][i++] = (byte)((offset & 0xff00) / 256);
   pktData1[0][i++] = (byte)((offset & 0xff) / 1);
   pktData1[0][i++] = (byte)((length & 0xff00) / 256);
   pktData1[0][i++] = (byte)((length & 0xff) / 1);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_RESOURCE, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readResource()", dlperror.getErrorCode());
   }

   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPResource(pktData0);
} //end-method

// --------------------------------------------------------------------------

public DLPResource readResource(byte dbID, int type, char id, char offset, char length) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][12];
   int j = 0;
   pktData1[0][j++] = dbID;
   pktData1[0][j++] = 0;
   pktData1[0][j++] = (byte)((type & 0xff000000) / 0x1000000);
   pktData1[0][j++] = (byte)((type & 0xff0000) / 0x10000);
   pktData1[0][j++] = (byte)((type & 0xff00) / 256);
   pktData1[0][j++] = (byte)((type & 0xff) / 1);
   pktData1[0][j++] = (byte)((id & 0xff00) / 256);
   pktData1[0][j++] = (byte)((id & 0xff) / 1);
   pktData1[0][j++] = (byte)((offset & 0xff00) / 256);
   pktData1[0][j++] = (byte)((offset & 0xff) / 1);
   pktData1[0][j++] = (byte)((length & 0xff00) / 256);
   pktData1[0][j++] = (byte)((length & 0xff) / 1);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.READ_RESOURCE, pktData1, 33);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readRecord()", dlperror.getErrorCode());
   }

   byte pktData0[] = dlp_packet1.readArgument(1);
   return new DLPResource(pktData0);
} //end-method

// --------------------------------------------------------------------------

public void resetRecordIndex(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][1];
   pktData0[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.RESET_RECORD_INDEX, pktData0);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.readRecord()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void resetSyncFlags(byte dbID) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[][] = new byte[1][1];
   pktData0[0][0] = dbID;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.RESET_SYNC_FLAGS, pktData0);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.cleanupDatabase()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void resetSystem() throws DLPFunctionCallException, NotConnectedException {
   System.out.println("*** resetSystem() called.");
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.RESET_SYSTEM, null);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.resetSystem()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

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
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.setTime()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/**
 * @param t org.jSyncManager.API.Transport.SLPTransportInterface
 */
public void setTransport(SLPTransportInterface t) {
   transport = t;

   if (t instanceof SerialTransportInterface) {
     slpHandler = new SLP(t);
     slpHandler.setDebugOutputStream(System.out);
   
     padpHandler = new PADP(slpHandler);
     cmpDlpHandler = new CMP_DLP(padpHandler);
   } /* endif */

   if (t instanceof USBTransportInterface) {
      usbHandler=new USB((USBTransportInterface)t);
      cmpDlpHandler = new CMP_DLP(usbHandler);
   } /* endif */
} //end-method

// --------------------------------------------------------------------------

public void setUserInfo(DLPUserInfo userInfo) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[] = userInfo.object2Bytes();
   byte pktData1[][] = new byte[1][pktData0.length];
   pktData1[0] = pktData0;
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_USER_INFO, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("Error in setUserInfo: " + dlperror.getErrorCode(), dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void startTickles() {
   if (padpHandler!=null) padpHandler.startTickles();
} //end-method

// --------------------------------------------------------------------------

public void stopTickles() {
   if (padpHandler!=null) padpHandler.stopTickles();
} //end-method

// --------------------------------------------------------------------------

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
      System.out.println("[JHS]  > Unable to reset speed for suspend!");
   }
} //end-method

// --------------------------------------------------------------------------

public void writeApplicationBlock(byte dbID, DLPBlock appBlock) throws DLPFunctionCallException, NotConnectedException {
   byte temp[] = appBlock.getData();
   int i = temp.length;
   byte ret[][] = new byte[1][i + 4];
   int j = 0;
   ret[0][j++] = dbID;
   ret[0][j++] = 0;
   ret[0][j++] = (byte)((i & 0xff00) / 256);
   ret[0][j++] = (byte)(i & 0xff);
   System.arraycopy(temp, 0, ret[0], j, i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_APP_BLOCK, ret);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeApplicationBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void writeApplicationBlock(byte dbID, byte data[]) throws DLPFunctionCallException, NotConnectedException {
   int i = data.length;
   byte pktData1[][] = new byte[1][i + 4];
   int j = 0;
   pktData1[0][j++] = dbID;
   pktData1[0][j++] = 0;
   pktData1[0][j++] = (byte)((i & 0xff00) / 256);
   pktData1[0][j++] = (byte)(i & 0xff);
   System.arraycopy(data, 0, pktData1[0], j, i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_APP_BLOCK, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeApplicationBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

/**
 * @param creatorID int
 * @param prefID char
 * @param preference org.jSyncManager.API.Protocol.Util.DLPAppPreference
 * @exception org.jSyncManager.API.Protocol.DLPFunctionCallException The exception description.
 */

public void writeAppPreference(int creatorID, char prefID, byte flags, DLPAppPreference preference) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData1[][] = new byte[1][12+preference.getPreference().length];
   int j=0, i=0;
   pktData1[0][j++] = (byte)((creatorID & 0xff000000) / 0x1000000);
   pktData1[0][j++] = (byte)((creatorID & 0xff0000) / 0x10000);
   pktData1[0][j++] = (byte)((creatorID & 0xff00) / 256);
   pktData1[0][j++] = (byte)((creatorID & 0xff) / 1);
   pktData1[0][j++] = (byte)((prefID & 0xff00) / 256);
   pktData1[0][j++] = (byte)((prefID & 0xff) / 1);
   pktData1[0][j++] = (byte)((preference.getVersion() & 0xff00) / 256);
   pktData1[0][j++] = (byte)((preference.getVersion() & 0xff) / 1);
   pktData1[0][j++] = (byte)((preference.getPreference().length & 0xff00) / 256);
   pktData1[0][j++] = (byte)((preference.getPreference().length & 0xff) / 1);
   pktData1[0][j++] = flags;
   pktData1[0][j++] = (byte)0;

   System.arraycopy(preference.getPreference(), i, pktData1[0], j, preference.getPreference().length-j);
   
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_APP_PREFERENCE, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror)    {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeAppPreference()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public int writeRecord(byte dbID, byte flags, int id, byte attributes, byte category, byte data[]) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte pktData2[][] = new byte[1][data.length + 8];
   int j = 0;
   pktData2[0][j++] = dbID;
   pktData2[0][j++] = flags;
   pktData2[0][j++] = (byte)((id & 0xff000000) / 0x1000000);
   pktData2[0][j++] = (byte)((id & 0xff0000) / 0x10000);
   pktData2[0][j++] = (byte)((id & 0xff00) / 256);
   pktData2[0][j++] = (byte)((id & 0xff) / 1);
   pktData2[0][j++] = attributes;
   pktData2[0][j++] = category;
   System.arraycopy(data, 0, pktData2[0], j, data.length);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_RECORD, pktData2);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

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

public int writeRecord(byte dbID, byte flags, DLPRecord record) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet tempPacket = null;
   byte recData[] = record.getData();
   byte pktData[][] = new byte[1][recData.length + 8];
   int i = 0;
   int k = record.getRecordID();
   pktData[0][i++] = dbID;
   pktData[0][i++] = flags;
   pktData[0][i++] = (byte)((k & 0xff000000) / 0x1000000);
   pktData[0][i++] = (byte)((k & 0xff0000) / 0x10000);
   pktData[0][i++] = (byte)((k & 0xff00) / 256);
   pktData[0][i++] = (byte)((k & 0xff) / 1);
   pktData[0][i++] = record.getAttributes();
   pktData[0][i++] = record.getCategory();
   System.arraycopy(recData, 0, pktData[0], i, recData.length);
   
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_RECORD, pktData);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      tempPacket = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeRecord()", dlperror.getErrorCode());
   }

   i = 0;
   byte adbID[] = tempPacket.readArgument(1);
   return UnsignedByte.unsignedBytes2Int(adbID[i++], adbID[i++], adbID[i++], adbID[i++]);
} //end-method

// --------------------------------------------------------------------------

public void writeResource(byte dbID, int type, char id, byte data[]) throws DLPFunctionCallException, NotConnectedException {
   int j = data.length;
   byte pktData1[][] = new byte[1][j + 10];
   int k = 0;
   pktData1[0][k++] = dbID;
   pktData1[0][k++] = 0;
   pktData1[0][k++] = (byte)((type & 0xff000000) / 0x1000000);
   pktData1[0][k++] = (byte)((type & 0xff0000) / 0x10000);
   pktData1[0][k++] = (byte)((type & 0xff00) / 256);
   pktData1[0][k++] = (byte)((type & 0xff) / 1);
   pktData1[0][k++] = (byte)((id & 0xff00) / 256);
   pktData1[0][k++] = (byte)((id & 0xff) / 1);
   pktData1[0][k++] = (byte)((j & 0xff00) / 256);
   pktData1[0][k++] = (byte)((j & 0xff) / 1);
   System.arraycopy(data, 0, pktData1[0], k, j);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_RESOURCE, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeResource()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void writeResource(byte dbID, DLPResource res) throws DLPFunctionCallException, NotConnectedException {
   byte pktData0[] = res.getData();
   int i = res.getResourceType();
   char c = res.getResourceID();
   int j = pktData0.length;
   byte pktData1[][] = new byte[1][j + 10];
   int k = 0;
   pktData1[0][k++] = dbID;
   pktData1[0][k++] = 0;
   pktData1[0][k++] = (byte)((i & 0xff000000) / 0x1000000);
   pktData1[0][k++] = (byte)((i & 0xff0000) / 0x10000);
   pktData1[0][k++] = (byte)((i & 0xff00) / 256);
   pktData1[0][k++] = (byte)((i & 0xff) / 1);
   pktData1[0][k++] = (byte)((c & 0xff00) / 256);
   pktData1[0][k++] = (byte)((c & 0xff) / 1);
   pktData1[0][k++] = (byte)((j & 0xff00) / 256);
   pktData1[0][k++] = (byte)((j & 0xff) / 1);
   System.arraycopy(pktData0, 0, pktData1[0], k, j);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_RESOURCE, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeResource()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void writeSortBlock(byte dbID, DLPBlock sortBlock) throws DLPFunctionCallException, NotConnectedException {
   byte blockData[] = sortBlock.getData();
   int i = blockData.length;
   byte pktData[][] = new byte[1][i + 4];
   int j = 0;
   pktData[0][j++] = dbID;
   pktData[0][j++] = 0;
   pktData[0][j++] = (byte)((i & 0xff00) / 256);
   pktData[0][j++] = (byte)(i & 0xff);
   System.arraycopy(blockData, 0, pktData[0], j, i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_SORT_BLOCK, pktData);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.writeSortBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public void writeSortBlock(byte dbID, byte data[]) throws DLPFunctionCallException, NotConnectedException {
   int i = data.length;
   byte pktData1[][] = new byte[1][i + 4];
   int j = 0;
   pktData1[0][j++] = dbID;
   pktData1[0][j++] = 0;
   pktData1[0][j++] = (byte)((i & 0xff00) / 256);
   pktData1[0][j++] = (byte)(i & 0xff);
   System.arraycopy(data, 0, pktData1[0], j, i);

   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.WRITE_SORT_BLOCK, pktData1);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Caught DLP Error number " + dlperror.getErrorCode() + " in JHotSync.getApplicationBlock()", dlperror.getErrorCode());
   }
} //end-method

// --------------------------------------------------------------------------

public byte[] processRPC(byte[] data) throws DLPFunctionCallException, NotConnectedException {
   DLP_Packet dlp_packet1 = null;
   byte[][] args=new byte[1][data.length];
   System.arraycopy(data, 0, args[0], 0, data.length);
   DLP_Packet dlp_packet = new DLP_Packet(DLP_Packet.PROCESS_RPC, args);
   dlp_packet.hostSocket = 3;
   dlp_packet.serverSocket = 3;

   try {
      dlp_packet1 = cmpDlpHandler.getDLPPacket(dlp_packet);
   } catch(DLPError dlperror) {
      throw new DLPFunctionCallException("*** Unable to process RPC: " + dlperror.toString(), dlperror.getErrorCode());
   }

   return dlp_packet1.readArgument(1);
} // end-method

// ==========================================================================

} // end-class

