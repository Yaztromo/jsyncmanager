// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@jsyncmanager.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: DLP_Packet.java,v 1.3 2003/02/12 23:12:31 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** DLPPacket class.
  * This class provides the class representation of a DLP packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/02/12 23:12:31 $.
  * @version $Revision: 1.3 $
  */

public class DLP_Packet implements Serializable {

// ==========================================================================

	// --- DLP Header Abstract Class begins
	private abstract class DLPHeader implements Serializable {
		byte functionID;
		byte argCount;
		Argument args[];

		abstract int getSize();

		abstract byte[] packet2Bytes();

		int countArgs() {
			return args.length;
		}

		Argument getArg(int i) {
			if(i > args.length) return null;
			else return args[i - 1];
		}

		DLPHeader() {
			args = null;
		}
	}
	// --- DLP Header Abstract Class ends

// --------------------------------------------------------------------------

	// --- DLP Request Header Class begins
	private class DLPRequestHeader extends DLPHeader implements Serializable {
		DLPRequestHeader() { 
			super();
		}

		int getSize() {
			int i = 2;
			if(args == null || args.length == 0) return i;
			for(int j = 0; j < args.length; j++) i += args[j].getSize();
			return i;
		}

		byte[] packet2Bytes() {
			byte abyte0[] = new byte[getSize()];
			int i = 0;
			abyte0[i++] = functionID;
			abyte0[i++] = argCount;
			if(args != null) {
				for(int j = 0; j < argCount; j++) {
					byte abyte1[] = args[j].arg2Bytes();
					System.arraycopy(abyte1, 0, abyte0, i, abyte1.length);
				}
			}
			return abyte0;
		}
	}
	// --- DLP Request Header Class ends

// --------------------------------------------------------------------------

	// --- DLP Response Header Class begins
	private class DLPResponseHeader extends DLPHeader implements Serializable {
		char errorCode;

		DLPResponseHeader() {
			super();
		}

		int getSize() {
			int i = 4;
			if(args == null || args.length == 0) return i;
			for(int j = 0; j < args.length; j++) i += args[j].getSize();
			return i;
		}

		byte[] packet2Bytes() {
			byte abyte0[] = new byte[getSize()];
			int i = 0;
			abyte0[i++] = functionID;
			abyte0[i++] = argCount;
			abyte0[i++] = (byte)(errorCode / 256);
			abyte0[i++] = (byte)(errorCode % 256);
			if(args != null) {
				for(int j = 0; j < argCount; j++) {
					byte abyte1[] = args[j].arg2Bytes();
					System.arraycopy(abyte1, 0, abyte0, i, abyte1.length);
				}
			}
			return abyte0;
		}
	}
	// --- DLP Response Header Class ends

// --------------------------------------------------------------------------

	// --- DLP Argument Abstract Class begins
	private abstract class Argument implements Serializable {
		Argument() { }
		abstract Argument bytes2Arg(byte abyte0[]);
		abstract byte[] arg2Bytes();
		abstract int getSize();
		abstract byte[] getArgument();
	}
	// --- DLP Argument Abstract Class ends

// --------------------------------------------------------------------------

   // --- DLP RPC Argument Class Begins
   private class RPCArgument extends Argument implements Serializable {
      byte data[];      // RPC "arguments" are just one big array of bytes, with no other info.
      RPCArgument() {
         super();
      }
      Argument bytes2Arg(byte inData[]) {
         RPCArgument ret=new RPCArgument();
         System.arraycopy(inData, 0, ret.data, 0, inData.length);
         return ret;
      }
		byte[] arg2Bytes() {
         return data;
      }
		int getSize() {
         return data.length;
      }
		byte[] getArgument() {
         return data;
      }
   } // end-inner-class

   // --- DLP RPC Argument Class Ends

// --------------------------------------------------------------------------

	// --- DLP Short Argument Class begins
	private abstract class ShortArgument extends Argument implements Serializable {
		byte argumentID;
		byte data[];

		ShortArgument() {
			super();
		}
	}
	// --- DLP Short Argument Class ends

// --------------------------------------------------------------------------

	// --- DLP Tiny Argument Class begins
	private class TinyArgument extends ShortArgument implements Serializable {
		byte argumentSize;

		TinyArgument() {
			super();
		}

		Argument bytes2Arg(byte abyte0[]) {
			if(abyte0.length == 0) return null;
			TinyArgument tinyargument = new TinyArgument();
			tinyargument.argumentID = abyte0[0];
			tinyargument.argumentSize = abyte0[1];
			tinyargument.data = new byte[abyte0.length - 2];
			//for(int i = 2; i < abyte0.length; i++) tinyargument.data[i - 2] = abyte0[i];
			System.arraycopy(abyte0, 2, tinyargument.data, 0, abyte0.length-2);
			return tinyargument;
		}

		byte[] arg2Bytes() {
			byte abyte0[];
			if(data == null) {
				abyte0 = new byte[2];
				abyte0[0] = argumentID;
				abyte0[1] = argumentSize;
			} else {
				abyte0 = new byte[data.length + 2];
				abyte0[0] = argumentID;
				abyte0[1] = argumentSize;
				//for(int i = 2; i < abyte0.length; i++) abyte0[i] = data[i - 2];
				System.arraycopy(data, 0, abyte0, 2, abyte0.length-2);
			}
			return abyte0;
		}

		int getSize() {
			if(data == null) return 2;
			else return data.length + 2;
		}

		byte[] getArgument() {
			if(data == null) return null;
			else return data;
		}
	}
	// --- DLP Tiny Argument Class ends

// --------------------------------------------------------------------------

	// --- DLP Small Argument Class begins
	private class SmallArgument extends ShortArgument implements Serializable {
		byte unused;
		char argumentSize;

		SmallArgument() {
			super();
			unused = 0;
		}

		Argument bytes2Arg(byte abyte0[]) {
			if(abyte0.length == 0) return null;
			SmallArgument smallargument = new SmallArgument();
			smallargument.argumentID = abyte0[0];
			smallargument.argumentSize = UnsignedByte.unsignedBytes2Char(abyte0[2], abyte0[3]);
			smallargument.data = new byte[abyte0.length - 4];
			//for(int i = 4; i < abyte0.length; i++) smallargument.data[i - 4] = abyte0[i];
			System.arraycopy(abyte0, 4, smallargument.data, 0, abyte0.length-4);
			return smallargument;
		}

		byte[] arg2Bytes() {
			byte abyte0[];
			if(data == null) {
				abyte0 = new byte[4];
				abyte0[0] = argumentID;
				abyte0[1] = 0;
				abyte0[2] = (byte)(argumentSize / 256);
				abyte0[3] = (byte)(argumentSize % 256);
			} else {
				abyte0 = new byte[data.length + 4];
				abyte0[0] = argumentID;
				abyte0[1] = 0;
				abyte0[2] = (byte)(argumentSize / 256);
				abyte0[3] = (byte)(argumentSize % 256);
				//for(int i = 4; i < abyte0.length; i++) abyte0[i] = data[i - 4];
				System.arraycopy(data, 0, abyte0, 4, abyte0.length-4);
			}
			return abyte0;
		}

		int getSize() {
			if(data == null) return 4;
			else return data.length + 4;
		}

		byte[] getArgument() {
			if(data == null) return null;
			else return data;
		}
	}
	// --- DLP Small Argument Class ends

// --------------------------------------------------------------------------

	// --- DLP Long Argument Class begins
	private class LongArgument extends Argument implements Serializable {
		char argumentID;
		int argumentSize;
		byte data[];

		LongArgument() {
			super();
		}

		Argument bytes2Arg(byte abyte0[]) {
			if(abyte0.length == 0) return null;
			LongArgument longargument = new LongArgument();
			longargument.argumentID = UnsignedByte.unsignedBytes2Char(abyte0[0], abyte0[1]);
			longargument.argumentSize = UnsignedByte.unsignedBytes2Int(abyte0[2], abyte0[3], abyte0[4], abyte0[5]);
			longargument.data = new byte[abyte0.length - 6];
			System.arraycopy(abyte0, 6, longargument.data, 0, abyte0.length-6);
			return longargument;
		}

		byte[] arg2Bytes() {
			byte abyte0[];
			if(data == null) {
				abyte0 = new byte[6];
				abyte0[0] = (byte)(argumentID / 256);
				abyte0[1] = (byte)(argumentID % 256);
				abyte0[2] = (byte)(argumentSize / 0x1000000);
				abyte0[3] = (byte)((argumentSize & 0xff0000) / 0x10000);
				abyte0[4] = (byte)((argumentSize & 0xff00) / 256);
				abyte0[5] = (byte)(argumentSize & 0xff);
			} else {
				abyte0 = new byte[data.length + 6];
				abyte0[0] = (byte)(argumentID / 256);
				abyte0[1] = (byte)(argumentID % 256);
				abyte0[2] = (byte)(argumentSize / 0x1000000);
				abyte0[3] = (byte)((argumentSize & 0xff0000) / 0x10000);
				abyte0[4] = (byte)((argumentSize & 0xff00) / 256);
				abyte0[5] = (byte)(argumentSize & 0x100);
				System.arraycopy(data, 0, abyte0, 6, abyte0.length-6);
			}
			return abyte0;
		}

		int getSize() {
			if(data == null) return 6;
			else return data.length + 6;
		}

		byte[] getArgument() {
			if(data == null) return null;
			else return data;
		}
	}
	// --- DLP Long Argument Class ends

// ==========================================================================

	// DLP Function codes
	public static final byte READ_USER_INFO = 16;
	public static final byte WRITE_USER_INFO = 17;
	public static final byte READ_SYSTEM_INFO = 18;
	public static final byte GET_TIME = 19;
	public static final byte SET_TIME = 20;
	public static final byte READ_STORAGE_INFO = 21;
	public static final byte READ_DATABASE_LIST = 22;
	public static final byte OPEN_DATABASE = 23;
	public static final byte CREATE_DATABASE = 24;
	public static final byte CLOSE_DATABASE = 25;
	public static final byte DELETE_DATABASE = 26;
	public static final byte READ_APP_BLOCK = 27;
	public static final byte WRITE_APP_BLOCK = 28;
	public static final byte READ_SORT_BLOCK = 29;
	public static final byte WRITE_SORT_BLOCK = 30;
	public static final byte READ_NEXT_MOD_REC = 31;
	public static final byte READ_RECORD = 32;
	public static final byte WRITE_RECORD = 33;
	public static final byte DELETE_RECORD = 34;
	public static final byte READ_RESOURCE = 35;
	public static final byte WRITE_RESOURCE = 36;
	public static final byte DELETE_RESOURCE = 37;
	public static final byte CLEANUP_DATABASE = 38;
	public static final byte RESET_SYNC_FLAGS = 39;
	public static final byte CALL_APPLICATION = 40;
	public static final byte RESET_SYSTEM = 41;
	public static final byte ADD_SYNC_LOG_ENTRY = 42;
	public static final byte READ_OPEN_DB_INFO = 43;
	public static final byte MOVE_CATEGORY = 44;
	public static final byte PROCESS_RPC = 45;
	public static final byte OPEN_CONDUIT = 46;
	public static final byte END_OF_SYNC = 47;
	public static final byte RESET_RECORD_INDEX = 48;
	public static final byte READ_REC_ID_LIST = 49;
	public static final byte READ_NEXT_REC_IN_CAT = 50;
	public static final byte READ_NEXT_MOD_REC_IN_CAT = 51;
	public static final byte READ_APP_PREFERENCE = 52;
	public static final byte WRITE_APP_PREFERENCE = 53;
	public static final byte READ_NET_SYNC_INFO = 54;
	public static final byte WRITE_NET_SYNC_INFO = 55;
	public static final byte READ_FEATURE = 56;
	public static final byte FIND_DB = 57;
	public static final byte SET_DB_INFO = 58;

// --------------------------------------------------------------------------

	// Error codes
	public static final char ERR_NONE = 0;
	public static final char ERR_SYSTEM_ERROR = 1;
	public static final char ERR_ILLEGAL_REQUEST = 2;
	public static final char ERR_MEMORY_ERROR = 3;
	public static final char ERR_INVALID_PARAMETER = 4;
	public static final char ERR_NOT_FOUND = 5;
	public static final char ERR_NONE_OPEN = 6;
	public static final char ERR_DATABASE_OPEN = 7;
	public static final char ERR_TOO_MANY_OPEN_DBS = 8;
	public static final char ERR_ALREADY_EXISTS = 9;
	public static final char ERR_UNABLE_TO_OPEN = 10;
	public static final char ERR_RECORD_DELETED = 11;
	public static final char ERR_RECORD_BUSY = 12;
	public static final char ERR_NOT_SUPPORTED = 13;
	public static final char ERR_ROM_BASED = 14;
	public static final char ERR_READ_ONLY = 15;
	public static final char ERR_INSUFFICIENT_SPACE = 16;
	public static final char ERR_LIMIT_EXCEEDED = 17;
	public static final char ERR_CANCEL_SYNC = 18;
	public static final char ERR_BAD_WRAPPER = 19;
	public static final char ERR_ARG_MISSING = 20;
	public static final char ERR_INVALID_ARG_SIZE = 21;

// --------------------------------------------------------------------------

	// Other
	private static final byte DLP_RESPONSE_FLAG = -128;
	private static final byte DLP_FUNCTION_ID_MASK = 127;
	public static final byte DLP_FIRST_ARG_ID = 32;
	private static final byte SMALL_ARGUMENT_FLAG = -128;
	private static final byte SMALL_ARGUMENT_ID_MASK = 127;
	private static final char LONG_ARGUMENT_FLAG = 49152;
	private static final char LONG_ARGUMENT_ID_MASK = 16383;
	private static final long MAX_TINY_ARG_SIZE = 255L;
	private static final long MAX_SMALL_ARG_SIZE = 65535L;
	private static final long MAX_LONG_ARG_SIZE = -1L;

// --------------------------------------------------------------------------

	// Variables
	private DLPHeader packet;
	public byte hostSocket;
	public byte serverSocket;

// ==========================================================================

private DLP_Packet() {
} // end-constructor

// --------------------------------------------------------------------------

private DLP_Packet(byte funcID, byte numArgs, byte args[]) {
	packet = new DLPRequestHeader();
	packet.functionID = funcID;
	packet.argCount = numArgs;
   if (packet.functionID==PROCESS_RPC) packet.args=parseRPCArguments(args);
	else packet.args = parseArguments(UnsignedByte.intValue(numArgs), args);
} // end-constructor

// --------------------------------------------------------------------------

private DLP_Packet(byte funcID, char error, byte numArgs, byte args[]) {
	packet = new DLPResponseHeader();
	packet.functionID = (byte)(funcID | 0xffffff80);
	((DLPResponseHeader)packet).errorCode = error;
	packet.argCount = numArgs;
   if (packet.functionID==PROCESS_RPC) packet.args=parseRPCArguments(args);
	else if(args != null) packet.args = parseArguments(UnsignedByte.intValue(numArgs), args);
	else packet.args = null;
} // end-constructor

// --------------------------------------------------------------------------

DLP_Packet(byte funcID, char error, byte args[][]) {
	packet = new DLPResponseHeader();
	packet.functionID = (byte)(funcID | 0xffffff80);
	((DLPResponseHeader)packet).errorCode = error;
	if(args == null) {
		packet.argCount = 0;
		packet.args = null;
		return;
	}
	
	packet.argCount = (byte)args.length;
	packet.args = new Argument[args.length];
	for(int i = 0; i < packet.argCount; i++) {
      if (packet.functionID==PROCESS_RPC) packet.args[i] = parseRPCArgument(args[i]);
      else packet.args[i] = createArgument(args[i], i + 32);
   } /* endfor */
} // end-constructor

// --------------------------------------------------------------------------

DLP_Packet(byte funcID, byte args[][]) {
	packet = new DLPRequestHeader();
	packet.functionID = funcID;

	if(args == null) {
		packet.argCount = 0;
		packet.args = null;
		return;
	}

	packet.argCount = (byte)args.length;
	packet.args = new Argument[args.length];
	for(int i = 0; i < packet.argCount; i++) {
      if (packet.functionID==PROCESS_RPC) packet.args[i] = parseRPCArgument(args[i]);
      else packet.args[i] = createArgument(args[i], i + 32);
   } /* endfor */
} // end-constructor

// --------------------------------------------------------------------------

DLP_Packet(byte funcID, byte args[][], int i) {
	packet = new DLPRequestHeader();
	packet.functionID = funcID;

	if(args == null) 	{
		packet.argCount = 0;
		packet.args = null;
		return;
	}

	packet.argCount = (byte)args.length;
	packet.args = new Argument[args.length];

	for(int j = 0; j < packet.argCount; j++) {
      if (packet.functionID==PROCESS_RPC) packet.args[j] = parseRPCArgument(args[j]);
		else packet.args[j] = createArgument(args[j], j + i);
	}
} // end-constructor

// ==========================================================================

static DLP_Packet bytes2Packet(byte pkt[]) {
	DLP_Packet dlp_packet = null;

	if((pkt[0] & 0xffffff80) == -128) {
		byte temp[];
		if(pkt.length == 4) {
			temp = null;
		} else {
			temp = new byte[pkt.length - 4];
			//for(int i = 4; i < pkt.length; i++) temp[i - 4] = pkt[i];
         System.arraycopy(pkt, 4, temp, 0, pkt.length-4);
		}
		dlp_packet = new DLP_Packet((byte)(pkt[0] & 0x7f), (char)(pkt[2] * 256 + pkt[3]), pkt[1], temp);
	} else {
		byte data[] = new byte[pkt.length - 2];
		System.arraycopy(pkt, 2, data, 0, pkt.length-2);
		dlp_packet = new DLP_Packet((byte)(pkt[0] & 0x7f), pkt[1], data);
	}
	return dlp_packet;
} // end-static-method

// --------------------------------------------------------------------------

private Argument createArgument(byte abyte0[], int i) {
	Object obj = null;

	if((long)abyte0.length <= 255L) {
		obj = new TinyArgument();
		((TinyArgument)obj).argumentID = (byte)i;
		((TinyArgument)obj).argumentSize = (byte)abyte0.length;
		((TinyArgument)obj).data = abyte0;
	}

	if((long)abyte0.length <= 65535L) {
		obj = new SmallArgument();
		((SmallArgument)obj).argumentID = (byte)(i | 0xffffff80);
		((SmallArgument)obj).argumentSize = (char)abyte0.length;
		((SmallArgument)obj).data = abyte0;
	}

	if((long)abyte0.length <= -1L) {
		obj = new LongArgument();
		((LongArgument)obj).argumentID = (char)(i | 0xc000);
		((LongArgument)obj).argumentSize = abyte0.length;
		((LongArgument)obj).data = abyte0;
	}
	return ((Argument) (obj));
} // end-method

// --------------------------------------------------------------------------

int getArgCount() {
	return packet.countArgs();
} // end-method

// --------------------------------------------------------------------------

char getErrorCode() {
	if(getPacketType()) return 0;
	else return ((DLPResponseHeader)packet).errorCode;
} // end-method

// --------------------------------------------------------------------------

byte getFunctionID() {
	return (byte)(packet.functionID & 0x7f);
} // end-method

// --------------------------------------------------------------------------

boolean getPacketType() {
	return packet instanceof DLPRequestHeader;
} // end-method

// --------------------------------------------------------------------------

byte[] packet2Bytes() {
	return packet.packet2Bytes();
} // end-method

// --------------------------------------------------------------------------

private Argument parseArgument(byte inData[]) {
	Object obj = null;
	char c = UnsignedByte.unsignedBytes2Char(inData[0], inData[1]);
	if((c & 0xc000) == 49152) {
		obj = new LongArgument();
		obj = ((Argument) (obj)).bytes2Arg(inData);
	} else {

		if((inData[0] & 0xffffff80) == -128) {
			obj = new SmallArgument();
			obj = ((Argument) (obj)).bytes2Arg(inData);
		} else {
			obj = new TinyArgument();
			obj = ((Argument) (obj)).bytes2Arg(inData);
		}
	}
	return ((Argument) (obj));
} // end-method

// --------------------------------------------------------------------------

private Argument[] parseArguments(int i, byte data[]) {
	Argument arg[] = new Argument[i];
	int j = 0;
	boolean flag = false;

	for(int i1 = 0; i1 < i; i1++) {
		int k = j;
		byte byte0 = data[j++];
		byte byte1 = data[j++];
		char c = UnsignedByte.unsignedBytes2Char(byte0, byte1);
		int l;
		if((c & 0xc000) == 49152) {
			l = UnsignedByte.unsignedBytes2Int(data[j++], data[j++], data[j++], data[j++]) + 6;
		} else {
			if((byte0 & 0xffffff80) == -128) {
				l = UnsignedByte.unsignedBytes2Char(data[j++], data[j++]) + 4;
			} else {
				l = UnsignedByte.intValue(byte1) + 2;
			}
		}

		j = k;
		byte argData[] = new byte[l];
		System.arraycopy(data, j, argData, 0, l);
		arg[i1] = parseArgument(argData);
	}
	return arg;
} // end-method

// --------------------------------------------------------------------------

private Argument parseRPCArgument(byte data[]) {
   RPCArgument ret=new RPCArgument();
	return ret.bytes2Arg(data);
} // end-method

// --------------------------------------------------------------------------

private Argument[] parseRPCArguments(byte data[]) {
   Argument[] ret=new Argument[1];
   ret[0]=parseRPCArgument(data);
   return ret;
} // end-method

// --------------------------------------------------------------------------

byte[] readArgument(int i) {
	if((i > getArgCount()) | (i < 1)) return null;
	else return packet.getArg(i).getArgument();
} // end-method

// --------------------------------------------------------------------------

public String toString() {
	StringBuffer stringbuffer = new StringBuffer();
	byte data[] = packet2Bytes();

	for(int i = 0; i < data.length; i++) {
		stringbuffer.append(UnsignedByte.toString(data[i]));
		stringbuffer.append(" ");
	}

	return stringbuffer.toString();
} // end-method

// ==========================================================================

} // end-class
