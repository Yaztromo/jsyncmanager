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

public class UnicodeChar16Function extends AbstractTextFunction {
   protected static final byte UNICODE_CHAR_16 = (byte)0x83; 	//16-bit Unicode character 	3 	alternate text length, 16-bit unicode character
   protected static final int SIZE_UNICODE_CHAR_16 = 5;
   
   protected byte alternateTextLength;
   protected char character;

// ==========================================================================

public UnicodeChar16Function(byte length, char c) {
   super(UNICODE_CHAR_16);
   alternateTextLength = length;
   character = c;
} // end-constructor

// --------------------------------------------------------------------------

UnicodeChar16Function(byte[] buffer, int offset) throws InvalidFunctionException {
   super(UNICODE_CHAR_16);
   int i=offset;

   if (buffer[i]!=UNICODE_CHAR_16) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+UNICODE_CHAR_16);
   i++;

   alternateTextLength = buffer[i++];
   character = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
} // end-constructor

// ==========================================================================

public char getCharacter() {
   return character;
} // end-method

// --------------------------------------------------------------------------

public byte getAlternateTextLength() {
   return alternateTextLength;
} // end-method

// --------------------------------------------------------------------------

public void setCharacter(char c) {
   character = c;
} // end-method

// --------------------------------------------------------------------------

public void setAlternateTextLength(byte len) {
   alternateTextLength = len;
} // end-method

// --------------------------------------------------------------------------

public void writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   buffer[i++] = alternateTextLength;
   i = UnsignedByte.copyCharToByteArray(character, buffer, i);
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_UNICODE_CHAR_16;
} // end-method

// ==========================================================================

} // end-class
