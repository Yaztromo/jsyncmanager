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

public class TextAlignmentFunction extends AbstractTextFunction {
   protected static final byte TEXT_ALIGNMENT = (byte)0x29; 	//Alignment of text 	1 	alignment
   protected static final int SIZE_TEXT_ALIGNMENT = 3;
   
   public static final byte LEFT_ALIGNMENT = 0;
   public static final byte RIGHT_ALIGNMENT = 1;
   public static final byte CENTER_ALIGNMENT = 2;
   public static final byte JUSTIFY = 3;
   
   protected byte alignment;

// ==========================================================================

public TextAlignmentFunction(byte alignment) {
   super(TEXT_ALIGNMENT);
   this.alignment = alignment;
} // end-constructor

// --------------------------------------------------------------------------

TextAlignmentFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(TEXT_ALIGNMENT);
   int i=offset;

   if (buffer[i]!=TEXT_ALIGNMENT) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+TEXT_ALIGNMENT);
   i++;
   
   alignment = buffer[i++];
} // end-constructor

// ==========================================================================

public byte getAlignment() {
   return alignment;
} // end-method

// --------------------------------------------------------------------------

public void setAlignment(byte alignment) {
   this.alignment = alignment;
} // end-method

// --------------------------------------------------------------------------

public void writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   buffer[i++] = alignment;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_TEXT_ALIGNMENT;
} // end-method

// ==========================================================================

} // end-class
