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
// $Id: Argument.java,v 3.3 2004/10/21 11:56:40 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** An abstract class representing an argument.
  * This class provides the interface for accessing the data in all the different
  * argument formats.  Argument types must implement this interface to be accessable by the
  * DLP_Packet class.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/10/21 11:56:40 $.
  * @version $Revision: 3.3 $
  */
abstract class Argument implements Serializable {

   /** The ID number for the first argument in any packet containing arguments.
     */
   public static final byte FIRST_ARG_ID = (byte)0x20;

   /** A flag that denotes that this argument is a Small Argument.            */
   private static final byte SMALL_ARGUMENT_FLAG = (byte)0x80;

   /** A masking value to extract the small argument ID from its argument type.
     */
   private static final byte SMALL_ARGUMENT_ID_MASK = (byte)0x7F;

   /** A flag that denotes that this argument is a Long Argument.             */
   private static final char LONG_ARGUMENT_FLAG = 0xC000;

   /** A masking value to extract the long argument ID from its argument type.
     */
   private static final char LONG_ARGUMENT_ID_MASK = 0x3FFF;

   /** The maximum size of a Tiny argument.                                   */
   private static final long MAX_TINY_ARG_SIZE = 255L;

   /** The maximum size of a small argument.                                  */
   private static final long MAX_SMALL_ARG_SIZE = 65535L;

   /** The maximum size of a long argument.                                   */
   private static final long MAX_LONG_ARG_SIZE = -1L;

// ==========================================================================

   /** Constructs a new Argument.  As this class is abstract, 
     * direct calls to this constructor will fail.
     */
   Argument() { }

// --------------------------------------------------------------------------

   /** Constructs a new argument from the specified data.
     * As this class is abstract, direct calls to this constructor will fail.
     */
   Argument(byte data[]) { }

// ==========================================================================

   /** Converts this argument into an array of bytes.
     * @return a byte array representation of this argument.
     */
   abstract byte[] arg2Bytes();

// --------------------------------------------------------------------------

   /** Retreives the size of this argument.
     * @return the size of this argument.
     */
   abstract int getSize();

// --------------------------------------------------------------------------

   /** Gets this arguments data as an array of bytes.
     * Calls to this method differ from arg2Bytes in that where it returns
     * the full bytes of the argument (including any header information), calls to this
     * method will return only the data that this argument contains.
     * @return an array of bytes containing this argument objects data.
     */
   abstract byte[] getArgument();

// --------------------------------------------------------------------------

/** Creates an argument from a byte array.
  * This method will construct the proper Argument subclass according to the size
  * of the input data.
  * @param data the data to be included in the argument.
  * @param i the ID of the first argument in this packet.
  * @return the Argument object representing the input data.
  */
public static Argument createArgument(byte data[], int i) {
   Argument ret = null;

   if((long)data.length <= MAX_TINY_ARG_SIZE) {
      ret = new TinyArgument();
      ((TinyArgument)ret).argumentID = (byte)i;
      ((TinyArgument)ret).argumentSize = (byte)data.length;
      ((TinyArgument)ret).data = data;
   }

   if((long)data.length <= MAX_SMALL_ARG_SIZE) {
      ret = new SmallArgument();
      ((SmallArgument)ret).argumentID = (byte)(i | SMALL_ARGUMENT_ID_MASK);
      ((SmallArgument)ret).argumentSize = (char)data.length;
      ((SmallArgument)ret).data = data;
   }

   if((long)data.length <= MAX_LONG_ARG_SIZE) {
      ret = new LongArgument();
      ((LongArgument)ret).argumentID = (char)(i | LONG_ARGUMENT_ID_MASK);
      ((LongArgument)ret).argumentSize = data.length;
      ((LongArgument)ret).data = data;
   }
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Parses a byte array representing an argument into its corresponding Argument object.
  * @param inData the input byte array to be parsed.
  * @return the argument object representing by the input data.
  */
public static Argument parseArgument(byte inData[]) {
   Argument ret = null;
   char c = UnsignedByte.unsignedBytes2Char(inData[0], inData[1]);

   if((c & LONG_ARGUMENT_FLAG) == LONG_ARGUMENT_FLAG) {
      ret = new LongArgument(inData);
   } else {
      if((inData[0] & SMALL_ARGUMENT_FLAG) == SMALL_ARGUMENT_FLAG) {
         ret = new SmallArgument(inData);
      } else {
         ret = new TinyArgument(inData);
      }
   }
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Parses a series of arguments into an array of argument objects.
  * @param i the number of arguments to parse.
  * @param data the input data array.
  */
public static Argument[] parseArguments(int i, byte data[]) {
   Argument arg[] = new Argument[i];
   int j = 0;

   for(int i1 = 0; i1 < i; i1++) {
      int k = j;
      byte byte0 = data[j++];
      byte byte1 = data[j++];
      char c = UnsignedByte.unsignedBytes2Char(byte0, byte1);
      int l, m;

      if((c & LONG_ARGUMENT_FLAG) == LONG_ARGUMENT_FLAG) {
         m = UnsignedByte.unsignedBytes2Int(data[j++], data[j++], data[j++], data[j++]);
         l = m + 6;
      } else {
         if((byte0 & SMALL_ARGUMENT_FLAG) == SMALL_ARGUMENT_FLAG) {
            m = UnsignedByte.unsignedBytes2Char(data[j++], data[j++]);
            l = m + 4;
         } else {
            m = UnsignedByte.intValue(byte1);
            l = m + 2;
         }
      }

      byte argData[] = new byte[l];
      System.arraycopy(data, k, argData, 0, l);
      j+=m;
      arg[i1] = Argument.parseArgument(argData);
   }
   return arg;
} // end-method

// ==========================================================================

} // end-class
