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
// $Id: CMP_Address.java,v 1.1 2004/07/20 01:22:48 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.Vector;

// ==========================================================================

/** This class is used to represent an RPC packet.
  * Be warned that RPC is exceedingly poorly documented.  While the packet format is documented,
  * the values and meanings of the various fields are not at this time.
  * <B><U>USE THIS CLASS AT YOUR OWN RISK!!!</U></B>
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/20 01:22:48 $.
  * @version $Revision: 1.1 $
  */

public class RPCPacket implements java.io.Serializable {
   private byte command;
   // one filler byte
   private char trapWord;
   private int resultD0;
   private int resultA0;
   //private char numParams;
   private Vector params;
   
// .........................................................................
   
   private class ParamData {
      byte byRef;
      //byte size; -- calculated
      byte[] data;
      
      public String toString() {
         StringBuffer sb = new StringBuffer();
         
         sb.append("  byRef:      ").append(byRef).append('\n');
         sb.append("  Size:       ").append(data.length).append('\n');
         sb.append("  Data:\n").append(UnsignedByte.toString(data)).append('\n');
         
         return sb.toString();
      } // end-method
   } // end-inner-class
   
// ==========================================================================

/** Creates a new remote procedure call packet, with no parameters.
  * @param command
  * @param trapWord
  * @param resultD0
  * @param resultA0
  */
public RPCPacket(byte command, char trapWord, int resultD0, int resultA0) {
   this.command = command;
   this.trapWord = trapWord;
   this.resultD0 = resultD0;
   this.resultA0 = resultA0;
   params = new Vector();
} // end-constructor

// --------------------------------------------------------------------------

/** Creates a new RPC Packet object from an actual RPC packet.
  * @param data the bytes representing an RPC packet.
  */
public RPCPacket(byte[] data) {
   // Let the parsing begin...
   int i=0;
   command = data[i++];
   i++;  // Skip the reserved byte
   trapWord = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   resultD0 = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   resultA0 = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   
   int numParams = (int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   
   params = new Vector();
   
   for (int j=0;j<numParams;j++) {
      ParamData temp = new ParamData();
      temp.byRef = data[i++];
      int size = UnsignedByte.intValue(data[i++]);
      temp.data = new byte[size];
      System.arraycopy(data,i, temp.data, 0, size);
      
      params.addElement(temp);
      i+=size;
   } // end-for
} // end-constructor

// ==========================================================================

/** Retrieves the command ID for this RPC packet.
  * @return the command ID for this RPC packet.
  */
public byte getCommand() {
   return command;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the trap word for this RPC packet.
  * @return the trap word for this RPC packet.
  */
public char getTrapWord() {
   return trapWord;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the result in register D0 for this RPC packet.
  * @return the result in register D0 for this RPC packet.
  */
public int getResultD0() {
   return resultD0;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the result in register A0 for this RPC packet.
  * @return the result in register A0 for this RPC packet.
  */
public int getResultA0() {
   return resultA0;
} // end-method

// --------------------------------------------------------------------------

/** Gets the number of parameters in this RPC packet.
  * @return the number of parameters in this RPC packet.
  */
public int getParamCount() {
   return params.size();
} // end-method

// --------------------------------------------------------------------------

/** Gets the specified parameters byRef.
  * @return the specified parameters byRef.
  */
public byte getParamByRef(int index) {
   return ((ParamData)params.elementAt(index)).byRef;
} // end-method
   
// --------------------------------------------------------------------------

/** Gets the specified parameters data block.
  * @return the specified parameters data block.
  */
public byte[] getParamData(int index) {
   return ((ParamData)params.elementAt(index)).data;
} // end-method
   
// --------------------------------------------------------------------------

/** Adds a parameter to the parameter set.
  * @param byRef the byRef for this new parameter.
  * @param data the parameters data.
  */
public void addParameter(byte byRef, byte[] data) {
   ParamData temp = new ParamData();
   temp.byRef = byRef;
   temp.data = data;
   
   params.addElement(temp);
} // end-method

// --------------------------------------------------------------------------

/** Converts this RPC Packet object to an array of bytes.
  * @return this RPC Packet object as an array of bytes.
  */
public byte[] packet2bytes() {
   int size = 14;
   for(int j=0;j<params.size();j++) size+=((ParamData)params.elementAt(j)).data.length+2;
   
   byte[] ret = new byte[size];
   
   int i=0;
   
   ret[i++] = command;
   ret[i++] = 0;  // Null byte
   
   i=UnsignedByte.copyCharToByteArray(trapWord, ret, i);
   i=UnsignedByte.copyIntToByteArray(resultD0, ret, i);
   i=UnsignedByte.copyIntToByteArray(resultA0, ret, i);
   i=UnsignedByte.copyCharToByteArray((char)getParamCount(), ret, i);
   
   // Add in the parameters
   for(int j=0;j<params.size();j++) {
      ParamData temp = (ParamData)params.elementAt(j);
      ret[i++] = temp.byRef;
      ret[i++] = (byte)temp.data.length;
      System.arraycopy(temp.data, 0, ret, i, temp.data.length);
      i+=temp.data.length;
   } // end-for
   
   return ret;
} // end-method 

// --------------------------------------------------------------------------

/** Converts this object to a human-readable String.
  * @return this object to a human-readable String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   
   sb.append("Command:     ").append(UnsignedByte.intValue(command)).append('\n');
   sb.append("Trap Word:   ").append((int)trapWord).append('\n');
   sb.append("Result D0:   ").append(resultD0).append('\n');
   sb.append("Result A0:   ").append(resultA0).append("\n\n");
   int numParams = getParamCount();
   sb.append("Num Params:  ").append(numParams).append('\n');
   
   for(int i=0;i<numParams;i++) {
      sb.append("Parameter ").append(i).append(":\n");
      sb.append(((ParamData)params.elementAt(i)).toString());
      sb.append("\n\n");
   } // end-for
   
   return sb.toString();
} // end-method

// ==========================================================================

} // end-class
