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
// $Id: FileReference.java,v 1.4 2004/07/28 08:40:50 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.VFS;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A class to hold the return data from the JHotSync.importDatabaseFromVFSFile() method.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/28 08:40:50 $.
  * @version $Revision: 1.4 $
  */

public class ImportDBFromVFSFileResponse {
   private char cardNumber;
   private int dbID;
   
// ==========================================================================

/** Constructs a new instance of this class from the given argument data.
  */
public ImportDBFromVFSFileResponse(byte[] data) {
   cardNumber = UnsignedByte.unsignedBytes2Char(data[0], data[1]);
   dbID = UnsignedByte.unsignedBytes2Int(data[2], data[3], data[4], data[5]);
} // end-method

// ==========================================================================

/** Retrieves the card number for this response.
  * @return the card number for this response.
  */
public char getCardNumber() {
   return cardNumber;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the database ID for this response.
  * @return the database ID for this response.
  */
public int getDatabaseID() {
   return dbID;
} // end-method

// ==========================================================================

} // end-method
