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
// $Id: MultiEmbedImageFunction.java,v 1.4 2004/12/15 08:11:41 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

public class MultiEmbedImageFunction extends AbstractTextFunction {
   public static final byte FUNCTION_ID = (byte)0x5C; 	//Multiple embedded image 	4 	alternate image record ID, image record ID
   protected static final int SIZE_MULTI_EMBED_IMAGE = 6;
   
   protected char altImageRecordID;
   protected char imageRecordID;

// ==========================================================================

public MultiEmbedImageFunction(char altID, char imgID) {
   super(FUNCTION_ID);
   altImageRecordID = altID;
   imageRecordID = imgID;
} // end-constructor

// --------------------------------------------------------------------------

public MultiEmbedImageFunction(byte[] buffer, int offset) throws InvalidFunctionException {
   super(FUNCTION_ID);
   int i=offset;

   if (buffer[i]!=FUNCTION_ID) throw new InvalidFunctionException("FID: "+buffer[i]+" != "+FUNCTION_ID);
   i++;
   
   altImageRecordID = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
   imageRecordID = UnsignedByte.unsignedBytes2Char(buffer[i++], buffer[i++]);
} // end-constructor

// ==========================================================================

public char getAltImageRecordID() {
   return altImageRecordID;
} // end-method

// --------------------------------------------------------------------------

public char getImageRecordID() {
   return imageRecordID;
} // end-method

// --------------------------------------------------------------------------

public void setAltImageRecordID(char recID) {
   altImageRecordID = recID;
} // end-method

// --------------------------------------------------------------------------

public void setImageRecordID(char recID) {
   imageRecordID = recID;
} // end-method

// --------------------------------------------------------------------------

public int writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   buffer[i++] = 0;
   buffer[i++] = functionCode;
   i = UnsignedByte.copyCharToByteArray(altImageRecordID, buffer, i);
   i = UnsignedByte.copyCharToByteArray(imageRecordID, buffer, i);
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return SIZE_MULTI_EMBED_IMAGE;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   return "[IMAGE type=multi, altID = "+(int)altImageRecordID+", imgID = "+(int)imageRecordID+"/]";
} // end-method

// ==========================================================================

} // end-class
