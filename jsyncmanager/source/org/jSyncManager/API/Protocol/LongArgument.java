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
// $Id: LongArgument.java,v 3.3 2004/08/10 23:27:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** The Long argument type.  
  * This is used for arguments up to a whopping
  * 4294967295 (2**32-1) bytes in size!
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/20 08:11:47 $.
  * @version $Revision: 3.4 $
  */
class LongArgument extends Argument implements Serializable {
   /** This arguments ID value.                                         */
   char argumentID;

   /** The size of this argument (excluding the header).                */
   int argumentSize;

   /** The data contained within this argument.                         */
   byte data[];

// ==========================================================================

   /** Creates a new Long Argument.                                     */
   LongArgument() {
      super();
   } // end-constructor

// --------------------------------------------------------------------------

   /** Constructs a new argument from the specified data.
     * As this class is abstract, direct calls to this constructor will fail.
     */
   LongArgument(byte inData[]) {
      argumentID = UnsignedByte.unsignedBytes2Char(inData[0], inData[1]);
      argumentSize = UnsignedByte.unsignedBytes2Int(inData[2], inData[3], inData[4], inData[5]);
      data = new byte[inData.length - 6];
      System.arraycopy(inData, 6, data, 0, inData.length-6);   
   } // end-constructor

// ==========================================================================

   /** Converts this argument into an array of bytes.
     * @return a byte array representation of this argument.
     */
   byte[] arg2Bytes() {
      byte ret[];
      if(data == null) {
         ret = new byte[6];
         UnsignedByte.copyCharToByteArray(argumentID, ret, 0);
         UnsignedByte.copyIntToByteArray(argumentSize, ret, 2);
      } else {
         boolean oddData = (data.length % 2 == 1);
         ret = new byte[data.length + 6 + (oddData?1:0)];
         UnsignedByte.copyCharToByteArray(argumentID, ret, 0);
         UnsignedByte.copyIntToByteArray(argumentSize, ret, 2);
         System.arraycopy(data, 0, ret, 6, data.length);
         if (oddData) ret[ret.length-1] = (byte)0;
      }
      return ret;
   } // end-method

// --------------------------------------------------------------------------

   /** Retreives the size of this argument.
     * @return the size of this argument.
     */
   int getSize() {
      int size;
      if(data == null) return 6;
      else return data.length + 6 + ((data.length % 2 == 1)?1:0);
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
      sb.append("[LongArgument] --------------------------------------------------------------\n");
      sb.append("Argument Type:             LONG ARGUMENT\n");
      sb.append("Argument ID:              "+argumentID+"\n");
      sb.append("Argument Size:            "+argumentSize+"\n");
      sb.append("Data:\n");
      sb.append(UnsignedByte.toString(data));
      sb.append("\n");
      return sb.toString();
   } // end-method

// ==========================================================================

} // end-class

