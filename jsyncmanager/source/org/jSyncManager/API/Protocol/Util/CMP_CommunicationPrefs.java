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
// $Id: CMP_CommunicationPrefs.java,v 1.2 2004/08/03 02:35:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** This class provides acces to a CMP Communication Preferences block.
  * CMP Communications Blocks are used by CMP Extended packets.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/03 02:35:10 $.
  * @version $Revision: 1.2 $
  */

public class CMP_CommunicationPrefs {

   /** A constant flag to denote that the underlying transport supports CRC-16.           */
   public static final int TRANSPORT_SUPPORTS_CRC16 = 0x80000000;

   /** A constant flag to denote that the underlying transport should enable CRC-16.      */
   public static final int ENABLE_CRC16 = 0x00008000;

   /** A constant flag to denote that the transport supports short 16-bit data offsets.   */
   public static final int TRANSPORT_SUPPORTS_SHORT_OFFSETS = 0x40000000;
   
   /** A constant flag to denote that the underlying transport should use short offsets.  */
   public static final int ENABLE_SHORT_OFFSETS = 0x00004000;
   
   /** A constant flag to denote that the transport supports long 32-bit data offsets.    */
   public static final int TRANSPORT_SUPPORTS_LONG_OFFSETS = 0x20000000;
   
   /** A constant flag to denote that the underlying transport should use long offsets.   */
   public static final int ENABLE_LONG_OFFSETS = 0x00002000;

// --------------------------------------------------------------------------

   /** The maximum size of a packet in the underlying transport mechanism. */
   int maximumPacketSize;
   
   /** The maximum data block size in the underlying transport mechanism.  */
   int maximumDataBlockSize;
   
   /** The maximum bit/baud rate for communications in the underlying transport mechanism.   */
   int maximumBaudRate;
   
   /** The speed at which to start using hardware handshaking.             */
   int hardwareHandshakeAboveSpeed;
   
   /** The flags associated with these preferences.                        */
   int flags;
   
   /** The version of this CMP implementation.                             */
   int version;

// ==========================================================================

/** Create a new instance of the CMP Communication Preferences class.
  */
public CMP_CommunicationPrefs() {
} // end-constructor

// --------------------------------------------------------------------------

/** Create a new instance of the CMP Communication Preferences class using the specified parameters.
  * @param maxPktSize the maximum packet size.
  * @param maxBlkSize the maximum data block size.
  * @param maxBaudRate the maximum bit/baud rate for communications.
  * @param hardHandAbove the speed at which hardware handshaking should be used.
  * @param flgs the associated preferences flags.
  * @param ver the version of the CMP implementation.
  */
public CMP_CommunicationPrefs(int maxPktSize, int maxBlkSize, int maxBaudRate, int hardHandAbove, int flgs, int ver) {
   maximumPacketSize = maxPktSize;
   maximumDataBlockSize = maxBlkSize;
   maximumBaudRate = maxBaudRate;
   hardwareHandshakeAboveSpeed = hardHandAbove;
   flags = flgs;
   version = ver;   
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new CMP Communication Preferences instance from an array of bytes.
  * @param inData the data array to be parsed.
  */
public CMP_CommunicationPrefs(byte[] inData) {
   int i=0;
   maximumPacketSize = UnsignedByte.unsignedBytes2Int(inData[i++], inData[i++], inData[i++], inData[i++]);
   maximumDataBlockSize = UnsignedByte.unsignedBytes2Int(inData[i++], inData[i++], inData[i++], inData[i++]);
   maximumBaudRate = UnsignedByte.unsignedBytes2Int(inData[i++], inData[i++], inData[i++], inData[i++]);
   hardwareHandshakeAboveSpeed = UnsignedByte.unsignedBytes2Int(inData[i++], inData[i++], inData[i++], inData[i++]);
   flags = UnsignedByte.unsignedBytes2Int(inData[i++], inData[i++], inData[i++], inData[i++]);
   version = UnsignedByte.unsignedBytes2Int(inData[i++], inData[i++], inData[i++], inData[i++]);
} // end-constructor

// ==========================================================================

/** Tests to see if the specified flag(s) are enabled in this argument.
  * @param testFlag an int containing the bits to test.
  * @return <B>true</B> if all the specified bits are present, <B>false</B> otherwise.
  */
public boolean hasFlags(int testFlag) {
   return (flags & testFlag) == testFlag;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the maximum packet size as reported by this preferences object.
  * @return the maximum packet size as reported by this preferences object.
  */
public int getMaximumPacketSize() {
   return maximumPacketSize;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the maximum data block size as reported by this preferences object.
  * @return the maximum data block size as reported by this preferences object.
  */
public int getMaximumDataBlockSize() {
   return maximumDataBlockSize;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the maximum bit/baud rate as reported by this preferences object.
  * @return the maximum bit/baud as reported by this preferences object.
  */
public int getMaximumBaudRate() {
   return maximumBaudRate;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the speed at which to start using hardware handshaking, as reported by this preferences object.
  * @return the speed at which to start using hardware handshaking, as reported by this preferences object.
  */
public int getHardwareHandshakeAboveSpeed() {
   return hardwareHandshakeAboveSpeed;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the communication flags as reported by this preferences object.
  * @return the communication flags as reported by this preferences object.
  */
public int getFlags() {
   return flags;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the CMP version as reported by this preferences object.
  * @return the CMP version as reported by this preferences object.
  */
public int getVersion() {
   return version;
} // end-method

// --------------------------------------------------------------------------

/** Converts this object to an array of bytes suitable for transmission.
  * @return this object to an array of bytes suitable for transmission.
  */
public byte[] object2Bytes() {
   byte ret[] = new byte[32];
   int i=0;
   i = UnsignedByte.copyIntToByteArray(maximumPacketSize, ret, i);
   i = UnsignedByte.copyIntToByteArray(maximumDataBlockSize, ret, i);
   i = UnsignedByte.copyIntToByteArray(maximumBaudRate, ret, i);
   i = UnsignedByte.copyIntToByteArray(hardwareHandshakeAboveSpeed, ret, i);
   i = UnsignedByte.copyIntToByteArray(flags, ret, i);
   i = UnsignedByte.copyIntToByteArray(version, ret, i);

   // 8 reserved bytes -- set all to null.
   ret[i++] = 0;ret[i++] = 0;ret[i++] = 0;ret[i++] = 0;
   ret[i++] = 0;ret[i++] = 0;ret[i++] = 0;ret[i++] = 0;

   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Converts this object to a human-readable String.
  * @return This object as a String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();
   sb.append("   Maximum Packet Size:        "+maximumPacketSize+"\n");
   sb.append("   Maximum Data Block Size:    "+maximumDataBlockSize+"\n");
   sb.append("   Maximum Baud Rate:          "+maximumBaudRate+"\n");
   sb.append("   Hardware Handshake Speed:   "+hardwareHandshakeAboveSpeed+"\n");
   sb.append("   Flags:                      ");
   
   if ((flags & TRANSPORT_SUPPORTS_CRC16) == TRANSPORT_SUPPORTS_CRC16) sb.append("TRANSPORT_SUPPORTS_CRC16 ");
   if ((flags & ENABLE_CRC16) == ENABLE_CRC16) sb.append("ENABLE_CRC16 ");
   if ((flags & TRANSPORT_SUPPORTS_SHORT_OFFSETS) == TRANSPORT_SUPPORTS_SHORT_OFFSETS) sb.append("TRANSPORT_SUPPORTS_SHORT_OFFSETS ");
   if ((flags & ENABLE_SHORT_OFFSETS) == ENABLE_SHORT_OFFSETS) sb.append("ENABLE_SHORT_OFFSETS ");
   if ((flags & TRANSPORT_SUPPORTS_LONG_OFFSETS) == TRANSPORT_SUPPORTS_LONG_OFFSETS) sb.append("TRANSPORT_SUPPORTS_LONG_OFFSETS ");
   if ((flags & ENABLE_LONG_OFFSETS) == ENABLE_LONG_OFFSETS) sb.append("ENABLE_LONG_OFFSETS ");
   sb.append("\n");

   sb.append("   Version:                    ");
   sb.append(new DLPVersion(version)).toString();
   sb.append("\n");

   return sb.toString();
} // end-method

// ==========================================================================

} // end-class
