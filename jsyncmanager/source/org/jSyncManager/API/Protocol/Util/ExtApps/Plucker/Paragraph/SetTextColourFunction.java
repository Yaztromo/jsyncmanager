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

import java.awt.Color;

// ==========================================================================

public class SetTextColourFunction extends AbstractTextFunction {
   protected static final byte SET_TEXT_COLOUR = (byte)0x53; 	//Set text color 	3 	8-bit red, 8-bit green, 8-bit blue
   protected static final int SIZE_SET_TEXT_COLOUR = 5;
   
   protected byte red;
   protected byte green;
   protected byte blue;
   
// ==========================================================================

public SetTextColourFunction(byte r, byte g, byte b) {
   super(SET_TEXT_COLOUR);
   red = r;
   green = g;
   blue = b;
} // end-constructor

// --------------------------------------------------------------------------

public SetTextColourFunction(Color c) {
   super(SET_TEXT_COLOUR);
   red = (byte)c.getRed();
   green = (byte)c.getGreen();
   blue = (byte)c.getBlue();
} // end-constructor

// --------------------------------------------------------------------------

SetTextColourFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(SET_TEXT_COLOUR);
   int i=offset;

   if (buffer[i]!=SET_TEXT_COLOUR) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+SET_TEXT_COLOUR);
   i++;
   
   red = buffer[i++];
   green = buffer[i++];
   blue = buffer[i++];
} // end-constructor

// ==========================================================================

public byte getRed() {
   return red;
} // end-method

// --------------------------------------------------------------------------

public byte getGreen() {
   return green;
} // end-method

// --------------------------------------------------------------------------

public byte getBlue() {
   return blue;
} // end-method

// --------------------------------------------------------------------------

public void setRed(byte r) {
   red = r;
} // end-method

// --------------------------------------------------------------------------

public void setGreen(byte g) {
   green = g;
} // end-method

// --------------------------------------------------------------------------

public void setBlue(byte b) {
   blue = b;
} // end-method

// --------------------------------------------------------------------------

public void writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   buffer[i++] = red;
   buffer[i++] = green;
   buffer[i++] = blue;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_SET_TEXT_COLOUR;
} // end-method

// --------------------------------------------------------------------------

public Color getColour() {
   return new Color(red, green, blue);
} // end-method

// --------------------------------------------------------------------------

public void setColour(Color c) {
   red = (byte)c.getRed();
   green = (byte)c.getGreen();
   blue = (byte)c.getBlue();
} // end-method

// ==========================================================================

} // end-class
