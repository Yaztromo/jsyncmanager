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

public class SetFontFunction extends AbstractTextFunction {
   protected static final byte SET_FONT = (byte)0x11; 	//Set font 	1 	font specifier
   protected static final int SIZE_SET_FONT =  3;
   
   public static final byte REGULAR_TEXT = 0; 	// Regular text. 	stdFont 	stdFont
   public static final byte HEADER_1_TEXT = 1; 	// Suitable for <H1> HTML tags. 	boldFont 	largeBoldFont
   public static final byte HEADER_2_TEXT = 2; 	//Suitable for <H2> HTML tags. 	boldFont 	largeBoldFont
   public static final byte HEADER_3_TEXT = 3; 	//Suitable for <H3> HTML tags. 	boldFont 	largeFont
   public static final byte HEADER_4_TEXT = 4; 	//Suitable for <H4> HTML tags. 	boldFont 	largeFont
   public static final byte HEADER_5_TEXT = 5; 	//Suitable for <H5> HTML tags. 	stdFont 	boldFont
   public static final byte HEADER_6_TEXT = 6; 	//Suitable for <H6> HTML tags. 	stdFont 	boldFont
   public static final byte BOLD_TEXT = 7; 	//Regular text, but bold. 	stdFont 	boldFont
   public static final byte FIXED_WIDTH_TEXT = 8; 	//Fixed-width text, suitable for <TT> HTML tags. 	stdFont 	fixedWidthFont
   public static final byte SMALL_TEXT = 9; 	//Small normal text, suitable for <SMALL> HTML tags. 	stdFont 	stdFont
   public static final byte SUBSCRIPT_TEXT = 10; 	//Small subscript text, suitable for <SUB> HTML tags. 	stdFont 	stdFont
   public static final byte SUPERSCRIPT_TEXT = 11; 	//Small superscript text, suitable for <SUP> HTML tags.   
   
   protected byte fontID;

// ==========================================================================

public SetFontFunction(byte fontID) {
   super(SET_FONT);
   this.fontID = fontID;
} // end-constructor

// --------------------------------------------------------------------------

SetFontFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(SET_FONT);
   int i=offset;

   if (buffer[i]!=SET_FONT) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+SET_FONT);
   i++;
   
   fontID = buffer[i++];
} // end-constructor

// ==========================================================================

public byte getFontID() {
   return fontID;
} // end-method

// --------------------------------------------------------------------------

public void setFontID(byte fontID) {
   this.fontID = fontID;
} // end-method

// --------------------------------------------------------------------------

public void writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   fontID = buffer[i++];
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_SET_FONT;
} // end-method

// ==========================================================================

} // end-class
