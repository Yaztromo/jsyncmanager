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
// $Id: TinyArgument.java,v 3.3 2004/08/10 23:27:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** The Tiny Argument type.
  * This argument type is used for arguments no more than 256 bytes in length.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/20 08:11:47 $.
  * @version $Revision: 3.4 $
  */
class TinyArgument extends ShortArgument implements Serializable {
   /** The unsigned size of the argument.                               */
   byte argumentSize;

// ==========================================================================

   /** Creates a new TinyArgument.                                      */
   TinyArgument() {
      super();
   } // end-constructor

// --------------------------------------------------------------------------

   /** Constructs a new argument from the specified data.
     * As this class is abstract, direct calls to this constructor will fail.
     */
   TinyArgument(byte inData[]) { 
      super();
      if(inData.length == 0) return;
      argumentSize = inData[1];
      data = new byte[inData.length - 2];
      System.arraycopy(inData, 2, data, 0, inData.length-2);
   } // end-constructor
   
// ==========================================================================

   /** Converts this argument into an array of bytes.
     * @return a byte array representation of this argument.
     */
   byte[] arg2Bytes() {
      byte ret[];
      if(data == null) {
         ret = new byte[2];
         ret[0] = argumentID;
         ret[1] = argumentSize;
      } else {
         boolean oddData = (data.length % 2 == 1);
         ret = new byte[data.length + 2 + (oddData?1:0)];
         ret[0] = argumentID;
         ret[1] = argumentSize;
         System.arraycopy(data, 0, ret, 2, data.length);
         if (oddData) ret[ret.length-1] = (byte)0;
      }
      return ret;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the size of this argument.
     * @return the size of this argument.
     */
   int getSize() {
      if(data == null) return 2;
      else return data.length + 2 + ((data.length % 2 == 1)?1:0);
   } // end-method

// --------------------------------------------------------------------------

   /** Gets this arguments data as an array of bytes.
     * Calls to this method differ from arg2Bytes in that where it returns
     * the full bytes of the argument (including any header information), calls to this
     * method will return only the data that this argument contains.
     * @return an array of bytes containing this argument objects data.
     */
   byte[] getArgument() {
      if(data == null) return null;
      else return data;
   } // end-method

// --------------------------------------------------------------------------

   /** Convert this object to a human-readable String.
     * @return this object to a human-readable String.
     */
   public String toString() {
      StringBuffer sb = new StringBuffer();
      sb.append("[TinyArgument] --------------------------------------------------------------\n");
      sb.append("Argument Size:            "+argumentSize+"\n");
      sb.append(super.toString());

      return sb.toString();
   } // end-method

// ==========================================================================

} // end-class
