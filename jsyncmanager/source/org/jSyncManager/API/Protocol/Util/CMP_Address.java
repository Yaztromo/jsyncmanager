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
// $Id$
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** This class is used to manage the address string reported by 
  * the CMP Communication Preferences Exchange response.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:14 $.
  * @version $Revision: 3.2 $
  */

public class CMP_Address {

   /** The address information from the preferences exchange response argument.  */
   String address;
   
// ==========================================================================

/** Create a new instance of the CMP Communication Preferences class.
  */
public CMP_Address() {
} // end-constructor

// --------------------------------------------------------------------------

/** Create a new instance of the CMP Address class using the specified address.
  * @param addr the address string to use in this packet.
  */
public CMP_Address(String addr) {
   address = addr;
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new CMP Address instance from an array of bytes.
  * @param inData the data array to be parsed.
  */
public CMP_Address(byte[] inData) {
   address = new String(inData);
} // end-constructor

// ==========================================================================

/** Retrieves the address contained within this object.
  * @return the address contained within this object.
  */
public String getAddress() {
   return address;
} // end-method

// --------------------------------------------------------------------------

/** Converts this object to an array of bytes suitable for transmission.
  * @return this object to an array of bytes suitable for transmission.
  */
public byte[] object2Bytes() {
   int size = address.length() + (address.length()/2 == 0 ? 2:1); 
   byte ret[] = new byte[size];
   byte[] data = address.getBytes();
   System.arraycopy(data, 0, ret, 0, data.length);
   for(int i=0;i<size-data.length;i++) ret[data.length+i] = 0;
   
   return ret;
} // end-method

// ==========================================================================

} // end-class
