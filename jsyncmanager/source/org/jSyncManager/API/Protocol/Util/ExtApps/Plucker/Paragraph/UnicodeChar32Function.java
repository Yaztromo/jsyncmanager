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
// $Id: UnicodeChar32Function.java,v 1.3 2004/12/15 07:11:58 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

public class UnicodeChar32Function extends AbstractTextFunction {
   public static final byte FUNCTION_ID = (byte)0x85; 	//32-bit Unicode character 	5 	alternate text length, 32-bit unicode character
   protected static final int SIZE_UNICODE_CHAR_32 = 7;
   
   protected byte alternateTextLength;
   protected int character;

// ==========================================================================

public UnicodeChar32Function(byte length, int c) {
   super(FUNCTION_ID);
   alternateTextLength = length;
   character = c;
} // end-constructor

// --------------------------------------------------------------------------

public UnicodeChar32Function(byte[] buffer, int offset) throws InvalidFunctionException {
   super(FUNCTION_ID);
   int i=offset;

   if (buffer[i]!=FUNCTION_ID) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+FUNCTION_ID);
   i++;
   
   alternateTextLength = buffer[i++];
   character = UnsignedByte.unsignedBytes2Int(buffer[i++], buffer[i++], buffer[i++], buffer[i++]);
} // end-constructor

// ==========================================================================

public int getCharacter() {
   return character;
} // end-method

// --------------------------------------------------------------------------

public byte getAlternateTextLength() {
   return alternateTextLength;
} // end-method

// --------------------------------------------------------------------------

public void setCharacter(int c) {
   character = c;
} // end-method

// --------------------------------------------------------------------------

public void setAlternateTextLength(byte len) {
   alternateTextLength = len;
} // end-method

// --------------------------------------------------------------------------

public int writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   buffer[i++] = alternateTextLength;
   i = UnsignedByte.copyIntToByteArray(character, buffer, i);
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_UNICODE_CHAR_32;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   return "[UNICODE bits=32, code = "+character+"/]";
} // end-method

// ==========================================================================

} // end-class
