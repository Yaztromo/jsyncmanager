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
// $Id: SetMarginFunction.java,v 1.5 2004/12/16 03:21:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

public class SetMarginFunction extends AbstractTextFunction {
   public static final byte FUNCTION_ID = (byte)0x22; 	//Set margin 	2 	left margin, right margin
   protected static final int SIZE_SET_MARGIN = 4;
   
   protected byte leftMargin;
   protected byte rightMargin;

// ==========================================================================

public SetMarginFunction(byte left, byte right) {
   super(FUNCTION_ID);
   leftMargin = left;
   rightMargin = right;
} // end-constructor

// --------------------------------------------------------------------------

public SetMarginFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(FUNCTION_ID);
   int i=offset;

   if (buffer[i]!=FUNCTION_ID) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+FUNCTION_ID);
   i++;
   
   leftMargin = buffer[i++];
   rightMargin = buffer[i++];
} // end-constructor

// ==========================================================================

public byte getLeftMargin() {
   return leftMargin;
} // end-method

// --------------------------------------------------------------------------

public byte getRightMargin() {
   return rightMargin;
} // end-method

// --------------------------------------------------------------------------

public void setLeftMargin(byte left) {
   leftMargin = left;
} // end-method

// --------------------------------------------------------------------------

public void setRightMargin(byte right) {
   rightMargin = right;
} // end-method

// --------------------------------------------------------------------------

public int writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   buffer[i++] = leftMargin;
   buffer[i++] = rightMargin;
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_SET_MARGIN;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   return "[MARGIN left = "+leftMargin+", right = "+rightMargin+"/]";
} // end-method

// ==========================================================================

} // end-class
