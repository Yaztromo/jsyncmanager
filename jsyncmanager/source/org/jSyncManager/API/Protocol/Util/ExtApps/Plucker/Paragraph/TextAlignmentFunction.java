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
// $Id: TextAlignmentFunction.java,v 1.3 2004/12/15 07:11:58 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

public class TextAlignmentFunction extends AbstractTextFunction {
   public static final byte FUNCTION_ID = (byte)0x29; 	//Alignment of text 	1 	alignment
   protected static final int SIZE_TEXT_ALIGNMENT = 3;
   
   public static final byte LEFT_ALIGNMENT = 0;
   public static final byte RIGHT_ALIGNMENT = 1;
   public static final byte CENTER_ALIGNMENT = 2;
   public static final byte JUSTIFY = 3;
   
   protected byte alignment;

// ==========================================================================

public TextAlignmentFunction(byte alignment) {
   super(FUNCTION_ID);
   this.alignment = alignment;
} // end-constructor

// --------------------------------------------------------------------------

public TextAlignmentFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(FUNCTION_ID);
   int i=offset;

   if (buffer[i]!=FUNCTION_ID) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+FUNCTION_ID);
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

public int writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   buffer[i++] = alignment;
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_TEXT_ALIGNMENT;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append("[ALIGNMENT type =");
   
   switch (alignment) {
      case LEFT_ALIGNMENT:    sb.append("left aligned");break;
      case RIGHT_ALIGNMENT:   sb.append("right aligned");break;
      case CENTER_ALIGNMENT:  sb.append("centered");break;
      case JUSTIFY:           sb.append("justified");break;
      default:                sb.append("unknown: ").append(alignment);
   } // end-switch
   
   sb.append("/]");
   return sb.toString();
} // end-method

// ==========================================================================

} // end-class
