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
// $Id$
// --------------------------------------------------------------------------

package palm.conduit;import org.jSyncManager.API.Protocol.Util.*;import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** 
  *
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class DbList {   private int cardNum;   private short dbFlags;   private int dbType;   private String name = "";   private int creator;   private short version;   private int modNumber;   private short index;   private int createDate;   private int modDate;   private int backupDate;   private int miscFlags;   private int recCount;   private int reserved;

// ==========================================================================
   /**    * The default DbInfo constructor (here for compatibility).    */   public DbList() {   } // end-constructor

// --------------------------------------------------------------------------
   /**    * Converts the jSyncManager DLPDatabaseInfo object into a CDKJ DbInfo object.    * @param info the DLPDatabaseInfo object to convert to CDKJ DbList format.    */   public DbList(DLPDatabaseInfo info) {      cardNum = 0;      dbFlags=(short)info.getDatabaseFlags();      dbType=info.getType();      name=info.getName();      creator=info.getCreator();      version=(short)info.getVersion();      modNumber=info.getModificationNumber();      index=(short)info.getDatabaseIndex();      try {         createDate=     UnsignedByte.unsignedBytes2Int((byte)0, (byte)0, info.getCreationTime().convertToBytes()[0], info.getCreationTime().convertToBytes()[1]);         modDate=        UnsignedByte.unsignedBytes2Int((byte)0, (byte)0, info.getModificationTime().convertToBytes()[0], info.getModificationTime().convertToBytes()[1]);         backupDate=     UnsignedByte.unsignedBytes2Int((byte)0, (byte)0, info.getBackupTime().convertToBytes()[0], info.getBackupTime().convertToBytes()[1]);      } catch (InvalidDLPDateException e) {         createDate=0;         modDate=0;         backupDate=0;      }      miscFlags=info.getMiscFlags();      recCount=0;   } // end-constructor

// ==========================================================================

   /**     * Stores the record count for the given database.     * @param count int     */   void setRecCount(int count) {      recCount=count;   } // end-method

// --------------------------------------------------------------------------
   /** Returns a String representation of the DbList.     */   public String toString() {      return name + " flag: 0x" + Integer.toHexString(dbFlags) + " type: 0x" + Integer.toHexString(dbType) + " creator: 0x" + Integer.toHexString(creator);   } // end-method

// ==========================================================================

} // end-class