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
// $Id: SetFontFunction.java,v 1.4 2004/12/15 08:11:41 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

public class SetFontFunction extends AbstractTextFunction {
   public static final byte FUNCTION_ID = (byte)0x11; 	//Set font 	1 	font specifier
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
   super(FUNCTION_ID);
   this.fontID = fontID;
} // end-constructor

// --------------------------------------------------------------------------

public SetFontFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(FUNCTION_ID);
   int i=offset;

   if (buffer[i]!=FUNCTION_ID) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+FUNCTION_ID);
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

public int writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   buffer[i++] = fontID;
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_SET_FONT;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append("[FONT style = ");
   
   switch (fontID) {
      case REGULAR_TEXT:
         sb.append("Plain Text");
         break;
      case HEADER_1_TEXT:
         sb.append("Header 1");
         break;
      case HEADER_2_TEXT:
         sb.append("Header 2");
         break;
      case HEADER_3_TEXT:
         sb.append("Header 3"); 
         break;
      case HEADER_4_TEXT:
         sb.append("Header 4");
         break;
      case HEADER_5_TEXT:
         sb.append("Header 5");
         break;
      case HEADER_6_TEXT:
         sb.append("Header 6");
         break;
      case BOLD_TEXT:
         sb.append("Bold");
         break;
      case FIXED_WIDTH_TEXT:
         sb.append("Fixed Width");
         break;
      case SMALL_TEXT:
         sb.append("Small");
         break;
      case SUBSCRIPT_TEXT:
         sb.append("Subscript");
         break;
      case SUPERSCRIPT_TEXT:
         sb.append("Superscript");
         break;
      default:
         sb.append("Unknown: "+fontID);
   } // end-switch

   sb.append("/]");
   return sb.toString();
} // end-method

// ==========================================================================

} // end-class
