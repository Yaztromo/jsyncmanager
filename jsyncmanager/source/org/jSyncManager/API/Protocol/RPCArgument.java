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
// $Id: RPCArgument.java,v 3.1 2004/07/20 01:22:48 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;

// ==========================================================================

/** An Argument subclass for RPC responses.
  * Remote Procedure Call (RPC) responses from the handheld are as one big
  * byte array, all of which is data.  There are no headers.  As our DLP implementation
  * will only hold "arguments", this class is provided as a sort of headerless argument type.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/20 08:11:47 $.
  * @version $Revision: 3.4 $
  */
class RPCArgument extends Argument implements Serializable {

   /** The bytes of the argument.
     * RPC "arguments" are just one big array of bytes, with no other info.
     */
   byte data[];

// ==========================================================================

   /** Create a new RPC argument.                                       */
   RPCArgument() {
      super();
   } // end-constructor

// --------------------------------------------------------------------------

   /** Constructs a new argument from the specified data.
     * As this class is abstract, direct calls to this constructor will fail.
     */
   RPCArgument(byte inData[]) { 
      data=new byte[inData.length];
      System.arraycopy(inData, 0, data, 0, inData.length);   
   } // end-constructor

// ==========================================================================

   /** Converts this argument into an array of bytes.
     * @return a byte array representation of this argument.
     */
   byte[] arg2Bytes() {
      return data;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the size of this argument.
     * @return the size of this argument.
     */
   int getSize() {
      return data.length;
   } // end-method

// --------------------------------------------------------------------------

   /** Gets this arguments data as an array of bytes.
     * in the RPC Argument, this returns the same information as arg2Bytes.
     * @return an array of bytes containing this argument objects data.
     */
   byte[] getArgument() {
      return data;
   } // end-method

// ==========================================================================

} // end-class
