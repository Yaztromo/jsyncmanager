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
// $Id: HorizontalRuleFunction.java,v 1.4 2004/12/15 08:11:42 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

public class HorizontalRuleFunction extends AbstractTextFunction {
   public static final byte FUNCTION_ID = (byte)0x33; 	//Horizontal rule 	3 	8-bit height, 8-bit width (pixels), 8-bit width (%, 1-100)
   protected static final int SIZE_HORIZONTAL_RULE = 5;
   
   protected byte height;
   protected byte widthInPixels;
   protected byte widthInPercent;
   
// ==========================================================================

public HorizontalRuleFunction(byte height, byte widthInPixels, byte widthInPercent) {
   super(FUNCTION_ID);
   this.height = height;
   this.widthInPixels = widthInPixels;
   this.widthInPercent = widthInPercent;
} // end-constructor

// --------------------------------------------------------------------------

public HorizontalRuleFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(FUNCTION_ID);
   int i=offset;

   if (buffer[i]!=FUNCTION_ID) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+FUNCTION_ID);
   i++;
   
   height = buffer[i++];
   widthInPixels = buffer[i++];
   widthInPercent = buffer[i++];
} // end-constructor

// ==========================================================================

public byte getHeight() {
   return height;
} // end-method

// --------------------------------------------------------------------------

public byte getWidthInPixels() {
   return widthInPixels;
} // end-method

// --------------------------------------------------------------------------

public byte getWidthInPercent() {
   return widthInPercent;
} // end-method

// --------------------------------------------------------------------------

public void setHeight(byte h) {
   height = h;
} // end-method

// --------------------------------------------------------------------------

public void setWidthInPixels(byte w) {
   widthInPercent = 0;
   widthInPixels = w;
} // end-method

// --------------------------------------------------------------------------

public void setWidthInPercent(byte w) {
   widthInPixels = 0;
   widthInPercent = w;
} // end-method

// --------------------------------------------------------------------------

public int writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   buffer[i++] = height;
   buffer[i++] = widthInPixels;
   buffer[i++] = widthInPercent;
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_HORIZONTAL_RULE;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   if (height<5) return "\n---------------------------------------------------\n";
   else return "\n===================================================\n";
} // end-method

// ==========================================================================

} // end-class
