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
// $Id: DLPFindDBResponse.java,v 3.2 2004/07/14 04:31:14 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Tools.UnsignedByte;
import org.jSyncManager.API.Protocol.DLPFunctionCallException;

// ==========================================================================

/** The DLPFindDBResponse object class.
  * This class is used to contain the response from any of the DLP FIND_DB method calls in the 
  * JHotSync class.
  * @see org.jSyncManager.API.Protocol.JHotSync#findDatabaseByName
  * @see org.jSyncManager.API.Protocol.JHotSync#findDatabaseByOpenHandle
  * @see org.jSyncManager.API.Protocol.JHotSync#findDatabaseByCreator
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:14 $.
  * @version $Revision: 3.2 $
  */
public class DLPFindDBResponse {
   /** A flag denoting that the searcher requests the retreival of attribute information.    */
   public static final byte GET_ATTRIBUTES_FLAG = (byte)0x80;

   /** A flag denoting that the searcher requests data size and record count information.    */
   public static final byte GET_SIZE_FLAG = (byte)0x40;

   /** A flag denating that the searcher wants the maximum record/resource size.
     * This flag is only usuable when calling JHotSync.findDatabaseByOpenHandle().
     */
   public static final byte GET_MAXIMUM_RECORD_SIZE_FLAG = (byte)0x20;

   /** A flag denoting that the searcher wants to begin a new search.
     * This flag is only for use with JHotSync.findDatabaseByCreator()s 'searchFlags' field.
     */
   public static final byte NEW_SEARCH_FLAG = (byte)0x80;

   /** A flag denoting that the searcher wants to search for the latest version.
     * This flag is only for use with JHotSync.findDatabaseByCreator()s 'searchFlags' field.
     */
   public static final byte LATEST_ONLY_SEARCH_FLAG = (byte)0x40;

   // Basic response info
   private byte cardNumber = (byte)0;
   private int dbLocalID = 0;
   private int dbOpenReference = 0;
   private DLPDatabaseInfo databaseInfo = null;

   // Size response info
   private int numRecords = -1;
   private int totalBytes = -1;
   private int usedBytes = -1;
   private int appBlockSize = -1;
   private int sortBlockSize = -1;
   private int maximumRecordSize = -1;

// ==========================================================================

/** Constructs a new FindDB Response object from the two input arguments.
  * @param basicArgument the basic response argument.  Must <b>not</b> be null!
  * @param sizeArgument the size argument.  This may be null, as it's only returned if it was requested.
  * @throws DLPFunctionCallException if a parsing error occurs.
  */
public DLPFindDBResponse(byte[] basicArgument, byte[] sizeArgument) throws DLPFunctionCallException {
   int i=0;
   cardNumber = basicArgument[i++];
   i++;  // Skip reserved byte
   dbLocalID = UnsignedByte.unsignedBytes2Int(basicArgument[i++], basicArgument[i++], basicArgument[i++], basicArgument[i++]);
   dbOpenReference = UnsignedByte.unsignedBytes2Int(basicArgument[i++], basicArgument[i++], basicArgument[i++], basicArgument[i++]);

   byte[] temp=new byte[basicArgument.length - i];
   System.arraycopy(basicArgument, i, temp, 0, temp.length);

   databaseInfo = new DLPDatabaseInfo(temp);

   i = 0;
   if (sizeArgument!=null && sizeArgument.length!=0) {
      numRecords = UnsignedByte.unsignedBytes2Int(sizeArgument[i++], sizeArgument[i++], sizeArgument[i++], sizeArgument[i++]);
      totalBytes = UnsignedByte.unsignedBytes2Int(sizeArgument[i++], sizeArgument[i++], sizeArgument[i++], sizeArgument[i++]);
      usedBytes = UnsignedByte.unsignedBytes2Int(sizeArgument[i++], sizeArgument[i++], sizeArgument[i++], sizeArgument[i++]);
      appBlockSize = UnsignedByte.unsignedBytes2Int(sizeArgument[i++], sizeArgument[i++], sizeArgument[i++], sizeArgument[i++]);
      sortBlockSize = UnsignedByte.unsignedBytes2Int(sizeArgument[i++], sizeArgument[i++], sizeArgument[i++], sizeArgument[i++]);
      maximumRecordSize = UnsignedByte.unsignedBytes2Int(sizeArgument[i++], sizeArgument[i++], sizeArgument[i++], sizeArgument[i++]);
   } /* endif */
} // end-constructor

// ==========================================================================

/** Retrieves the card number the database was found on.
  * @return the card number the database was found on.
  */
public byte getCardNumber() {
   return cardNumber;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the database local ID for the database requested.
  * @return the database local ID for the database requested.
  */
public int getDatabaseLocalID() {
   return dbLocalID;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the open reference for the database requested.
  * @return the open reference for the database requested.
  */
public int getDatabaseOpenReference() {
   return dbOpenReference;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the database information object for the database requested.
  * @return the database information object for the database requested.
  */
public DLPDatabaseInfo getDatabaseInfo() {
   return databaseInfo;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the number of records for the database requested.
  * @return the number of records for the database requested, or -1 if this information wasn't requested.
  */
public int getNumberRecords() {
   return numRecords;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the total bytes available for the database requested.
  * @return the total bytes available for the database requested, or -1 if this information wasn't requested.
  */
public int getTotalBytesAvailable() {
   return totalBytes;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the total bytes used for the database requested.
  * @return the total bytes used for the database requested, or -1 if this information wasn't requested.
  */
public int getTotalBytesUsed() {
   return usedBytes;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the application block size for the database requested.
  * @return the application block size for the database requested, or -1 if this information wasn't requested.
  */
public int getApplicationBlockSize() {
   return appBlockSize;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the sort block size for the database requested.
  * @return the sort block size for the database requested, or -1 if this information wasn't requested.
  */
public int getSortBlockSize() {
   return sortBlockSize;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the maximum record size for the database requested.
  * @return the maximum record size for the database requested, or -1 if this information wasn't requested.
  */
public int getMaximumRecordSize() {
   return maximumRecordSize;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append("Card number:             ").append(cardNumber).append('\n');
   sb.append("Local ID:                ").append(dbLocalID).append('\n');
   sb.append("DB Open Reference:       ").append(dbOpenReference).append('\n');

   if (numRecords!=-1) sb.append("Number of Records:       ").append(numRecords).append('\n');
   if (totalBytes!=-1) sb.append("Total bytes:             ").append(totalBytes).append('\n');
   if (usedBytes!=-1) sb.append("Used bytes:              ").append(usedBytes).append('\n');
   if (appBlockSize!=-1) sb.append("App Block Size:          ").append(appBlockSize).append('\n');
   if (sortBlockSize!=-1) sb.append("Sort Block Size:         ").append(sortBlockSize).append('\n');
   if (maximumRecordSize!=-1) sb.append("Maximum record size:     ").append(maximumRecordSize).append('\n');
   
   sb.append("DLP Database Info:\n").append(databaseInfo).append("\n\n");
   
   return sb.toString();
} // end-method
   
// ==========================================================================

} // end-class

