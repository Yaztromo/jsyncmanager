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

// ==========================================================================

public class BeginItalicsFunction extends AbstractTextFunction {
   protected static final byte BEGIN_ITALICS = (byte)0x40; 	//Italic text begins 	0 	no data
   protected static final int SIZE_BEGIN_ITALICS = 2;

// ==========================================================================

public BeginItalicsFunction() {
   super(BEGIN_ITALICS);
} // end-constructor

// --------------------------------------------------------------------------

BeginItalicsFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(BEGIN_ITALICS);
   int i=offset;

   if (buffer[i]!=BEGIN_ITALICS) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+BEGIN_ITALICS);
} // end-constructor

// ==========================================================================

public void writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_BEGIN_ITALICS;
} // end-method

// ==========================================================================

} // end-class
