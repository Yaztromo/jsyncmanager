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
// $Id: BeginParagraphLinkFunction.java,v 1.4 2004/12/15 08:11:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

public class BeginParagraphLinkFunction extends AbstractTextFunction {
   public static final byte FUNCTION_ID = (byte)0x0C; 	//Paragraph link begins 	4 	record ID, paragraph offset
   protected static final byte SIZE_BEGIN_PARAGRAPH_LINK = 6;
   
   protected char recordID;
   protected char offset;

// ==========================================================================

public BeginParagraphLinkFunction(char recID, char offset) {
   super(FUNCTION_ID);
   recordID = recID;
   this.offset = offset;
} // end-constructor

// --------------------------------------------------------------------------

public BeginParagraphLinkFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(FUNCTION_ID);
   int i=offset;

   if (buffer[i]!=FUNCTION_ID) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+FUNCTION_ID);
   i++;
   
   recordID = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
   this.offset = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
} // end-constructor

// ==========================================================================

public char getRecordID() {
   return recordID;
} // end-method

// --------------------------------------------------------------------------

public char getParagraphOffset() {
   return offset;
} // end-method

// --------------------------------------------------------------------------

public void setRecordID(char recID) {
   recordID = recID;
} // end-method

// --------------------------------------------------------------------------

public void setParagraphOffset(char offset) {
   this.offset = offset;
} // end-method

// --------------------------------------------------------------------------

public int writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   i = UnsignedByte.copyCharToByteArray(recordID, buffer, i);
   i = UnsignedByte.copyCharToByteArray(this.offset, buffer, i);
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_BEGIN_PARAGRAPH_LINK;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   return "[LINK type=paragraph, id = "+(int)recordID+", offset = "+(int)offset+"]";
} // end-method

// ==========================================================================

} // end-class
