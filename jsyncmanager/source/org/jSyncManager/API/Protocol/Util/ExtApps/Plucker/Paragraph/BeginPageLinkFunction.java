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
// $Id: PluckerMultiImageRecord.java,v 1.2 2004/11/28 04:49:13 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

public class BeginPageLinkFunction extends AbstractTextFunction {
   protected static final byte BEGIN_PAGE_LINK = (byte)0x0A; 	//Page link begins 	2 	record ID
   protected static final int  SIZE_BEGIN_PAGE_LINK = 4;
   
   protected char recordID;

// ==========================================================================

public BeginPageLinkFunction(char recID) {
   super(BEGIN_PAGE_LINK);
   recordID = recID;
} // end-constructor

// --------------------------------------------------------------------------

BeginPageLinkFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(BEGIN_PAGE_LINK);
   int i=offset;

   if (buffer[i]!=BEGIN_PAGE_LINK) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+BEGIN_PAGE_LINK);
   i++;
   
   recordID = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
} // end-constructor

// ==========================================================================

public char getRecordID() {
   return recordID;
} // end-method

// --------------------------------------------------------------------------

public void setRecordID(char recID) {
   recordID = recID;
} // end-method

// --------------------------------------------------------------------------

public void writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   i = UnsignedByte.copyCharToByteArray(recordID, buffer, i);
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_BEGIN_PAGE_LINK;
} // end-method

// ==========================================================================

} // end-class
