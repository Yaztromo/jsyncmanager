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
// $Id: BeginCustomFontSpanFunction.java,v 1.4 2004/12/15 08:11:41 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

public class BeginCustomFontSpanFunction extends AbstractTextFunction {
   public static final byte FUNCTION_ID = (byte)0x8E; 	//Begin custom font span 	6 	font page record ID, X page position, Y page position
   protected static final int SIZE_BEGIN_CUSTOM_FONT_SPAN = 8;
   
   protected char recordID;
   protected char xPos;
   protected char yPos;

// ==========================================================================

public BeginCustomFontSpanFunction(char recID, char x, char y) {
   super(FUNCTION_ID);
   recordID = recID;
   xPos = x;
   yPos = y;
} // end-constructor

// --------------------------------------------------------------------------

public BeginCustomFontSpanFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(FUNCTION_ID);
   int i=offset;

   if (buffer[i]!=FUNCTION_ID) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+FUNCTION_ID);
   i++;
   
   recordID = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
   xPos = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
   yPos = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
} // end-constructor

// ==========================================================================

public char getXPosition() {
   return xPos;
} // end-method

// --------------------------------------------------------------------------

public char getYPosition() {
   return yPos;
} // end-method

// --------------------------------------------------------------------------

public void setXPosition(char x) {
   xPos = x;
} // end-method

// --------------------------------------------------------------------------

public void setYPosition(char y) {
   yPos = y;
} // end-method

// --------------------------------------------------------------------------

public char getRecordID() {
   return recordID;
} // end-method

// --------------------------------------------------------------------------

public void setRecordID(char recID) {
   recordID = recID;
} // end-method

// --------------------------------------------------------------------------

public int writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   i = UnsignedByte.copyCharToByteArray(recordID, buffer, i);
   i = UnsignedByte.copyCharToByteArray(xPos, buffer, i);
   i = UnsignedByte.copyCharToByteArray(yPos, buffer, i);
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_BEGIN_CUSTOM_FONT_SPAN;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   return "[FONTSPAN id = "+(int)recordID+", x = "+(int)xPos+", y = "+(int)yPos+"]";
} // end-method

// ==========================================================================

} // end-class
