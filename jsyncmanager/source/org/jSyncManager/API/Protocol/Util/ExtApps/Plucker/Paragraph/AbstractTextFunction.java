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

/** A class to represent a Plucker text record function.
  * Functions are used to contain changes to the data in a text stream.
  * This is used for modifying how text is displayed, addition of links, and
  * other information.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/11/23 05:57:58 $.
  * @version $Revision: 1.6 $
  */

public abstract class AbstractTextFunction {

   protected byte functionCode;

// ==========================================================================

public AbstractTextFunction(byte funcID) {
   functionCode = funcID;
} // end-constructor

// ==========================================================================

public byte getFunctionID() {
   return functionCode;
} // end-method

// --------------------------------------------------------------------------

public void setFunctionID(byte funcID) {
   functionCode = funcID;
} // end-method

// --------------------------------------------------------------------------

public abstract void writeAsBytes(byte[] buffer, int offset);

// --------------------------------------------------------------------------

public abstract int getLength();

// ==========================================================================

} // end-class
