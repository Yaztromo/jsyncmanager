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
// $Id: AbstractBitmap.java,v 1.2 2004/11/28 04:00:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Tools.PalmDataTypes;

import org.jSyncManager.API.Tools.UnsignedByte;

import java.awt.Dimension;
import java.awt.image.*;

// ==========================================================================

/** A class to represent a PalmOS Bitmap.
  * Currently this class does no parsing of the bitmap data, and can't generate a PalmOS bitmap.
  * PalmOS bitmaps actually come in four different flavours, and can have one of five different types
  * of compression.  Implementation of all of these different types is planned for a future release.
  * For now, you can load an existing PalmOS-format bitmap and store it in this object for convenience.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/28 04:00:08 $.
  * @version $Revision: 1.2 $
  */

public abstract class AbstractBitmap {
   /** The data for this Palm icon.                */
   private byte[] data;

// ==========================================================================

/** Constructs a Palm bitmap based on the byte array passed.
  * @param data the byte array representing the bitmap data.
  */
public AbstractBitmap(byte[] data) {
   this.data = data;
} // end-constructor

// ==========================================================================

/** Returns this Palm bitmap as a series of bytes.
  * @return this Palm bitmap as a series of bytes.
  */
public byte[] getData() {
   return data;
} // end-method

// --------------------------------------------------------------------------

public static AbstractBitmap parseData(byte[] data) {
   return new AbstractBitmap(data);
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   return "An Abstract PalmOS Bitmap.";
} // end-method

// ==========================================================================

} // end-class
