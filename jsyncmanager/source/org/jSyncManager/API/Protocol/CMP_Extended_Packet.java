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
// $Id: CMP_Extended_Packet.java,v 3.3 2004/08/05 07:54:50 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import java.io.Serializable;
import org.jSyncManager.API.Tools.UnsignedByte;
import org.jSyncManager.API.Protocol.Util.*;

// ==========================================================================

/** CMP_Extended Packet class.
  * This class provides the class representation of a CMP Extended packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/05 07:54:50 $.
  * @version $Revision: 3.3 $
  */
class CMP_Extended_Packet implements CMPPacketInterface, Serializable {

   /** A constant flag used to denote this is a response packet.  */
   public static final byte RESPONSE_PACKET = (byte)0x80;
   
   /** A value to denote the first argument ID value.             */
   public static final byte FIRST_ARGUMENT_ID = Argument.FIRST_ARG_ID;

// ..........................................................................

   // CMP Extended error codes.
   
   /** A CMP Response Error Code to denote that no error has occurred.           */
   public static final byte NO_ERROR = (byte)0;
   
   /** A CMP Response Error Code to denote a handheld system error has occurred. */
   public static final byte SYSTEM_ERROR = (byte)1;
      
   /** A CMP Response Error Code to denote an unknown command was received.      */
   public static final byte UNKNOWN_COMMAND = (byte)2;
   
   /** A CMP Response Error Code to denote the device has insufficient memory to
     * process the request.   
     */
   public static final byte MEMORY_ERROR = (byte)3;
   
   /** A CMP Response Error Code to denote that an invalid parameter was passsed.*/
   public static final byte INVALID_PARAMETER = (byte)4;

// ..........................................................................

   // CMP Extended command ID's
   
   /** A CMP Extended Command used to exchange communication protocol preferences.  */
   public static final byte EXCHANGE_COMM_PREFS = (byte)0x10;
   
   /** A CMP Extended Command used to denote the completion of the handshake.       */
   public static final byte HANDSHAKE_COMPLETE = (byte)0x11;
   
// ..........................................................................

   /** A field to contain the packet type value.
     * For this class, this value should be set to CMP_Packet.CMP_EXTENDED
     * @see CMPPacketInterface#CMP_EXTENDED
     */
	public byte packetType = CMPPacketInterface.CMP_EXTENDED;

   /** The command being sent via this CMP packet. */
   byte command;
   
   /** The error code attached to this CMP packet (if a response packet).  */
   char errorCode;
   
   /** The attached CMP Extended Arguments, if any.   */
   Argument arguments[] = null;
   
// ==========================================================================

/** Constructs a new CMP_Extended_Packet using the default settings.
  */
CMP_Extended_Packet() {
} // end-constructor

// --------------------------------------------------------------------------

/** Constructs a new CMP_Extended_Packet with the specified values.
  * @param cmd the CMP Extended Command.
  * @param args the arguments attacched to this packet.
  */
CMP_Extended_Packet(byte cmd, Argument[] args) {
   command = cmd;
   errorCode = (byte)0;
   arguments = args;
} // end-constructor

// --------------------------------------------------------------------------

/** Constructs a new CMP_Extended_Packet with the specified arguments.
  * @param cmd the CMP Extended Command.
  * @param args the arguments attacched to this packet.
  */
CMP_Extended_Packet(byte cmd, byte[][] args) {
   command = cmd;
   errorCode = (byte)0;
   
   arguments = new Argument[args.length];
   for (int i=0;i<args.length;i++) arguments[i]=Argument.parseArgument(args[i]);
} // end-constructor

// ==========================================================================

/** Convert an array of bytes containing a valid CMP packet into an instance of CMP_Extended_Packet.
  * @param pkt the byte array containing a CMP packet to convert.
  * @return the CMP_Extended_Packet object containing the data from the byte array.
  */
static CMPPacketInterface bytes2Packet(byte pkt[]) {
   if (pkt[0]!=CMPPacketInterface.CMP_EXTENDED) return CMP_Packet.bytes2Packet(pkt);

   CMP_Extended_Packet ret = new CMP_Extended_Packet();
   ret.packetType = pkt[0];
   ret.command = pkt[1];
   ret.errorCode = UnsignedByte.unsignedBytes2Char(pkt[2], pkt[3]);
   byte argCount = pkt[4];
   
   // Skip 5 bytes.
   // Now parse the arguments.
   byte args[] = new byte[pkt.length - 10];
   System.arraycopy(pkt, 10, args, 0, args.length);
   ret.arguments = Argument.parseArguments(argCount, args);
   
   System.out.println("[CMP Extended] - Received a CMP Extended Packet!");
   System.out.println(ret.toString());
   
   return ret;
} // end-static-method

// --------------------------------------------------------------------------

/** Converts this packet to a byte array, suitable for transmission.
  * @return an array of bytes containing the byte representation of this packet object.
  */

public byte[] packet2Bytes() {
   byte[] ret;
   int pktSize = 10; // The base packet size
   for (int k=0;k<arguments.length;k++) pktSize+=arguments[k].getSize();
   
   ret = new byte[pktSize];
   int i=0;
   
   // Generate the packet headder
   ret[i++] = packetType;
   ret[i++] = command;
   i = UnsignedByte.copyCharToByteArray(errorCode, ret, i);
   for (int k=0;k<5;k++) ret[i++]=0;
   
   // Now add in the arguments
   for(int k=0;k<arguments.length;k++) {
      byte[] temp = arguments[k].arg2Bytes();
      System.arraycopy(temp, 0, ret, i, temp.length);
      i+=temp.length;
   } /* endfor */
   
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the number of arguments attached to this packet.
  * @return the number of arguments attached to this packet.
  */
public int getArgumentCount() {
   return arguments.length;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the specified argument data.
  * @param index the index of the argument to read the data from.
  * @return the data contgained int he specified argument as an array of bytes.
  */
public byte[] getArgumentData(int index) {
   return arguments[index].getArgument();
} // end-method

// --------------------------------------------------------------------------

/** Converts this packet to a human-readable String.
  * @return This packet as a String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append("[CMP Extended] -------------------------------------------Start\n");
   sb.append("Packet Type:        CMP_EXTENDED ");
   if ((command & RESPONSE_PACKET) == RESPONSE_PACKET) sb.append("(Response)\n");
   else sb.append("(Request)\n");
   
   sb.append("Command:            ");
   switch (command) {
      case EXCHANGE_COMM_PREFS:
      case EXCHANGE_COMM_PREFS|RESPONSE_PACKET:
                                 sb.append("EXCHANGE_COMM_PREFS\n");break;
      case HANDSHAKE_COMPLETE:   
      case HANDSHAKE_COMPLETE|RESPONSE_PACKET:
                                 sb.append("HANDSHAKE_COMPLETE\n");break;
      default:                   sb.append("Unknown: "+command+"\n");
   } // end-switch

   if ((command & RESPONSE_PACKET) == RESPONSE_PACKET && errorCode != NO_ERROR) {
      sb.append("Error Code:         ");
      switch(errorCode) {
         case SYSTEM_ERROR:      sb.append("SYSTEM_ERROR\n");break;
         case UNKNOWN_COMMAND:   sb.append("UNKNOWN_COMMAND\n");break;
         case MEMORY_ERROR:      sb.append("MEMORY_ERROR\n");break;
         case INVALID_PARAMETER: sb.append("INVALID_PARAMETER\n");break;
         default:                sb.append("Unknown error code: "+errorCode+"\n");
      } // end-switch
   } // end-if

   if (arguments != null) {
      sb.append("Arguments:\n");
      for(int i=0;i<arguments.length;i++) {
         if ((command & EXCHANGE_COMM_PREFS) == EXCHANGE_COMM_PREFS) {
            sb.append((new CMP_CommunicationPrefs(arguments[i].getArgument())).toString());
         } else {
            sb.append("Unknown argument type:\n");
            sb.append(UnsignedByte.toString(arguments[i].getArgument()));
         } // end-if
      } // end-for
      sb.append("\n");
   } // end-if

   sb.append("[CMP Extended] ---------------------------------------------End\n");
   
   return sb.toString();
} // end-method

// ==========================================================================

} // end-class
