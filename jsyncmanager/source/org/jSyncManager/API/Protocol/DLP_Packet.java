// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: DLP_Packet.java,v 3.5 2003/12/23 05:47:59 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** DLPPacket class.
  * This class provides the class representation of a DLP packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/12/23 05:47:59 $.
  * @version $Revision: 3.5 $
  */

public class DLP_Packet implements Serializable {

// ==========================================================================

   // --- DLP Header Abstract Class begins
   /** The abstract DLP header class.
     * This inner class contains the common elements of all DLP packets.
     */
   private abstract class DLPHeader implements Serializable {
      /** The function ID for this packet.                                 */
      byte functionID;

      /** The number of arguments contained in this packet.                */
      byte argCount;

      /** The Argument objects for this packet.  May be null.              */
      Argument args[];

      /** Returns the total size of this packet, including all arguments.  
        * @return the size of this packet, in bytes.
        */
      abstract int getSize();

      /** Converts this packet to a byte array.                            
        * @return a byte array representing this packet.
        */
      abstract byte[] packet2Bytes();

      /** Returns the number of arguments.
        * @return the number of arguments in this packet.
        */
      int countArgs() {
         if (args==null) return 0;
         else return args.length;
      } // end-inner-method

      /** Retreives the requested argument.
        * @return  the requested argument.
        */
      Argument getArg(int i) {
         if(i > args.length) return null;
         else return args[i - 1];
      } // end-inner-method

      /** Constructs a new DLPHeader instance.
        */
      DLPHeader() {
         args = null;
      } // end-inner-constructor
   } // end-inner-class
   // --- DLP Header Abstract Class ends

// --------------------------------------------------------------------------

   // --- DLP Request Header Class begins
   /** The DLP Request Header object.
     * This is the DLP type always passed from the host to the handheld.
     */
   private class DLPRequestHeader extends DLPHeader implements Serializable {
      /** Constructs a new, empty DLPRequestHeader object.                 */
      DLPRequestHeader() { 
         super();
      } // end-inner-constructor

      /** Returns the size of this packet.                                 */
      int getSize() {
         int i = 2;
         if(args == null || args.length == 0) return i;
         for(int j = 0; j < args.length; j++) i += args[j].getSize();
         return i;
      } // end-inner-method

      /** Converts this packet object to an array of bytes.                */
      byte[] packet2Bytes() {
         byte ret[] = new byte[getSize()];
         int i = 0;
         ret[i++] = functionID;
         ret[i++] = argCount;
         if(args != null) {
            for(int j = 0; j < argCount; j++) {
               byte temp[] = args[j].arg2Bytes();
               System.arraycopy(temp, 0, ret, i, temp.length);
            }
         }
         return ret;
      } // end-inner-method
   } // end-inner-class
   // --- DLP Request Header Class ends

// --------------------------------------------------------------------------

   // --- DLP Response Header Class begins
   /** The DLPResponseHeader packet type.
     * This packet type is always sent by the handheld in response to a
     * DLPRequestHeader.  If the request results in an error, this packet will be sent back
     * containing the resulting error code.  Otherwise, this response will contain the response
     * arguments.
     */
   private class DLPResponseHeader extends DLPHeader implements Serializable {
      /** The error code associated with this packet.                      */
      char errorCode;

      /** Constructs a new DLP response header object.                     */
      DLPResponseHeader() {
         super();
      } // end-inner-constructor

      /** Returns the size of this response packet.
        * @return the size of this response packet.
        */
      int getSize() {
         int i = 4;
         if(args == null || args.length == 0) return i;
         for(int j = 0; j < args.length; j++) i += args[j].getSize();
         return i;
      } // end-inner-method

      /** Converts this packet object to a series of bytes.
        * @return this packet, represented as an array of bytes.
        */
      byte[] packet2Bytes() {
         byte ret[] = new byte[getSize()];
         int i = 0;
         ret[i++] = functionID;
         ret[i++] = argCount;
         ret[i++] = (byte)(errorCode >> 8);
         ret[i++] = (byte)(errorCode & 0x00FF);
         if(args != null) {
            for(int j = 0; j < argCount; j++) {
               byte temp[] = args[j].arg2Bytes();
               System.arraycopy(temp, 0, ret, i, temp.length);
            }
         }
         return ret;
      } // end-inner-method
   } // end-inner-class
   // --- DLP Response Header Class ends

// --------------------------------------------------------------------------

   // --- DLP Argument Abstract Class begins
   /** An abstract class representing an argument.
     * This class provides the interface for accessing the data in all the different
     * argument formats.  Argument types must implement this interface to be accessable by the
     * DLP_Packet class.
     */
   private abstract class Argument implements Serializable {
      /** Constructs a new Argument.  As this class is abstract, 
        * direct calls to this constructor will fail.
        */
      Argument() { }

      /** Converts an array of bytes containing an argument into an Argument object.
        * @param data the byte array containing the argument.
        */
      abstract Argument bytes2Arg(byte data[]);

      /** Converts this argument into an array of bytes.
        * @return a byte array representation of this argument.
        */
      abstract byte[] arg2Bytes();

      /** Retreives the size of this argument.
        * @return the size of this argument.
        */
      abstract int getSize();

      /** Gets this arguments data as an array of bytes.
        * Calls to this method differ from arg2Bytes in that where it returns
        * the full bytes of the argument (including any header information), calls to this
        * method will return only the data that this argument contains.
        * @return an array of bytes containing this argument objects data.
        */
      abstract byte[] getArgument();
   } // end-inner-class
   // --- DLP Argument Abstract Class ends

// --------------------------------------------------------------------------

   // --- DLP RPC Argument Class Begins
   /** An Argument subclass for RPC responses.
     * Remote Procedure Call (RPC) responses from the handheld are as one big
     * byte array, all of which is data.  There are no headers.  As our DLP implementation
     * will only hold "arguments", this class is provided as a sort of headerless argument type.
     */
   private class RPCArgument extends Argument implements Serializable {

      /** The bytes of the argument.
        * RPC "arguments" are just one big array of bytes, with no other info.
        */
      byte data[];

      /** Create a new RPC argument.                                       */
      RPCArgument() {
         super();
      } // end-inner-constructor

      /** Converts an array of bytes to an RPC argument type.
        * @param inData in input byte array.
        * @return an Argument representation of the input data byte array.
        */
      Argument bytes2Arg(byte inData[]) {
         RPCArgument ret=new RPCArgument();
         ret.data=new byte[inData.length];
         System.arraycopy(inData, 0, ret.data, 0, inData.length);
         return ret;
      } // end-inner-method

      /** Converts this argument into an array of bytes.
        * @return a byte array representation of this argument.
        */
      byte[] arg2Bytes() {
         return data;
      } // end-inner-method

      /** Retreives the size of this argument.
        * @return the size of this argument.
        */
      int getSize() {
         return data.length;
      } // end-inner-method

      /** Gets this arguments data as an array of bytes.
        * in the RPC Argument, this returns the same information as arg2Bytes.
        * @return an array of bytes containing this argument objects data.
        */
      byte[] getArgument() {
         return data;
      } // end-inner-method
   } // end-inner-class

   // --- DLP RPC Argument Class Ends

// --------------------------------------------------------------------------

   // --- DLP Short Argument Class begins
   /** The short argument abstract class.
     * This argument type is used as a parent to all "short" arguments.  Short arguments
     * all contain an argument ID, and can have multiple representations.
     */
   private abstract class ShortArgument extends Argument implements Serializable {
      /** A field to hold this arguments ID number.            */
      byte argumentID;

      /** The data contained by this argument.                 */
      byte data[];

      /** Create a new short argument.
        * This class cannot be constructed directly, as it is marked as abstract.
        * Instead, this is provided so subclasses can call super() in their constructors.
        */
      ShortArgument() {
         super();
      } // end-inner-constructor
   } // end-inner-class
   // --- DLP Short Argument Class ends

// --------------------------------------------------------------------------

   // --- DLP Tiny Argument Class begins
   /** The Tiny Argument type.
     * This argument type is used for arguments no more than 256 bytes in length.
     */
   private class TinyArgument extends ShortArgument implements Serializable {
      /** The unsigned size of the argument.                               */
      byte argumentSize;

      /** Creates a new TinyArgument.                                      */
      TinyArgument() {
         super();
      } // end-inner-constructor

      /** Converts an array of bytes to a tiny argument type.
        * @param inData in input byte array.
        * @return an Argument representation of the input data byte array.
        */
      Argument bytes2Arg(byte data[]) {
         if(data.length == 0) return null;
         TinyArgument tinyargument = new TinyArgument();
         tinyargument.argumentID = data[0];
         tinyargument.argumentSize = data[1];
         tinyargument.data = new byte[data.length - 2];
         System.arraycopy(data, 2, tinyargument.data, 0, data.length-2);
         return tinyargument;
      } // end-inner-method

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
            ret = new byte[data.length + 2];
            ret[0] = argumentID;
            ret[1] = argumentSize;
            System.arraycopy(data, 0, ret, 2, ret.length-2);
         }
         return ret;
      } // end-inner-method

      /** Retreives the size of this argument.
        * @return the size of this argument.
        */
      int getSize() {
         if(data == null) return 2;
         else return data.length + 2;
      } // end-inner-method

      /** Gets this arguments data as an array of bytes.
        * Calls to this method differ from arg2Bytes in that where it returns
        * the full bytes of the argument (including any header information), calls to this
        * method will return only the data that this argument contains.
        * @return an array of bytes containing this argument objects data.
        */
      byte[] getArgument() {
         if(data == null) return null;
         else return data;
      } // end-inner-method
   } // end-inner-class
   // --- DLP Tiny Argument Class ends

// --------------------------------------------------------------------------

   // --- DLP Small Argument Class begins
   /** The Small Argument type.
     * This argument type is for arguments that are at most 65 536 bytes in length.
     */
   private class SmallArgument extends ShortArgument implements Serializable {
      /** An unused alignment byte.                                        */
      byte unused=0;

      /** The size of the argument.                                        */
      char argumentSize;

      /** Constructs a new Small Argument object.                          */
      SmallArgument() {
         super();
      } // end-inner-constructor

      /** Converts an array of bytes to a small argument type.
        * @param inData in input byte array.
        * @return an Argument representation of the input data byte array.
        */
      Argument bytes2Arg(byte data[]) {
         if(data.length == 0) return null;
         SmallArgument smallargument = new SmallArgument();
         smallargument.argumentID = data[0];
         smallargument.argumentSize = UnsignedByte.unsignedBytes2Char(data[2], data[3]);
         smallargument.data = new byte[data.length - 4];
         System.arraycopy(data, 4, smallargument.data, 0, data.length-4);
         return smallargument;
      } // end-inner-method

      /** Converts this argument into an array of bytes.
        * @return a byte array representation of this argument.
        */
      byte[] arg2Bytes() {
         byte ret[];
         if(data == null) {
            ret = new byte[4];
            ret[0] = argumentID;
            ret[1] = 0;
            ret[2] = (byte)(argumentSize >> 8);
            ret[3] = (byte)(argumentSize & 0x00FF);
         } else {
            ret = new byte[data.length + 4];
            ret[0] = argumentID;
            ret[1] = 0;
            ret[2] = (byte)(argumentSize >> 8);
            ret[3] = (byte)(argumentSize & 0x00FF);
            System.arraycopy(data, 0, ret, 4, ret.length-4);
         }
         return ret;
      } // end-inner-method

      /** Retreives the size of this argument.
        * @return the size of this argument.
        */
      int getSize() {
         if(data == null) return 4;
         else return data.length + 4;
      } // end-inner-method

      /** Gets this arguments data as an array of bytes.
        * Calls to this method differ from arg2Bytes in that where it returns
        * the full bytes of the argument (including any header information), calls to this
        * method will return only the data that this argument contains.
        * @return an array of bytes containing this argument objects data.
        */
      byte[] getArgument() {
         if(data == null) return null;
         else return data;
      } // end-inner-method
   } // end-inner-class
   // --- DLP Small Argument Class ends

// --------------------------------------------------------------------------

   // --- DLP Long Argument Class begins
   /** The Long argument type.  This is used for arguments up to a whopping
     * 4294967295 (2**32-1) bytes in size!
     */
   private class LongArgument extends Argument implements Serializable {
      /** This arguments ID value.                                         */
      char argumentID;

      /** The size of this argument (excluding the header).                */
      int argumentSize;

      /** The data contained within this argument.                         */
      byte data[];

      /** Creates a new Long Argument.                                     */
      LongArgument() {
         super();
      } // end-inner-constructor

      /** Converts an array of bytes to a long argument type.
        * @param inData in input byte array.
        * @return an Argument representation of the input data byte array.
        */
      Argument bytes2Arg(byte data[]) {
         if(data.length == 0) return null;
         LongArgument longargument = new LongArgument();
         longargument.argumentID = UnsignedByte.unsignedBytes2Char(data[0], data[1]);
         longargument.argumentSize = UnsignedByte.unsignedBytes2Int(data[2], data[3], data[4], data[5]);
         longargument.data = new byte[data.length - 6];
         System.arraycopy(data, 6, longargument.data, 0, data.length-6);
         return longargument;
      } // end-inner-method

      /** Converts this argument into an array of bytes.
        * @return a byte array representation of this argument.
        */
      byte[] arg2Bytes() {
         byte ret[];
         if(data == null) {
            ret = new byte[6];
            ret[0] = (byte)(argumentID >> 8);
            ret[1] = (byte)(argumentID & 0x00FF);
            ret[2] = (byte)(argumentSize >> 24);
            ret[3] = (byte)((argumentSize & 0xff0000) >> 16);
            ret[4] = (byte)((argumentSize & 0xff00) >> 8);
            ret[5] = (byte)(argumentSize & 0xff);
         } else {
            ret = new byte[data.length + 6];
            ret[0] = (byte)(argumentID >> 8);
            ret[1] = (byte)(argumentID & 0x00FF);
            ret[2] = (byte)(argumentSize >> 24);
            ret[3] = (byte)((argumentSize & 0xff0000) >> 16);
            ret[4] = (byte)((argumentSize & 0xff00) >> 8);
            ret[5] = (byte)(argumentSize & 0x100);
            System.arraycopy(data, 0, ret, 6, ret.length-6);
         }
         return ret;
      } // end-inner-method

      /** Retreives the size of this argument.
        * @return the size of this argument.
        */
      int getSize() {
         if(data == null) return 6;
         else return data.length + 6;
      } // end-inner-method

      /** Gets this arguments data as an array of bytes.
        * Calls to this method differ from arg2Bytes in that where it returns
        * the full bytes of the argument (including any header information), calls to this
        * method will return only the data that this argument contains.
        * @return an array of bytes containing this argument objects data.
        */
      byte[] getArgument() {
         if(data == null) return null;
         else return data;
      } // end-inner-method
   } // end-inner-class
   // --- DLP Long Argument Class ends

// ==========================================================================

   // DLP Function codes

   /** DLP function code for reading the user information.                 */
   public static final byte READ_USER_INFO = 16;

   /** DLP function code for writing the user information.                 */
   public static final byte WRITE_USER_INFO = 17;

   /** DLP function code for reading the system information.               */
   public static final byte READ_SYSTEM_INFO = 18;

   /** DLP function code for reading the time on the handheld              */
   public static final byte GET_TIME = 19;

   /** DLP function code for setting the time on the handheld              */
   public static final byte SET_TIME = 20;

   /** DLP function code for reading the storage information.              */
   public static final byte READ_STORAGE_INFO = 21;

   /** DLP function code for reading the database list.                    */
   public static final byte READ_DATABASE_LIST = 22;

   /** DLP function code for opening a database.                           */
   public static final byte OPEN_DATABASE = 23;

   /** DLP function code for creating a database.                          */
   public static final byte CREATE_DATABASE = 24;

   /** DLP function code for closing a database.                           */
   public static final byte CLOSE_DATABASE = 25;

   /** DLP function code for deleting a database.                          */
   public static final byte DELETE_DATABASE = 26;

   /** DLP function code for reading an open databases application block.  */
   public static final byte READ_APP_BLOCK = 27;

   /** DLP function code for writing an open databases application block.  */
   public static final byte WRITE_APP_BLOCK = 28;

   /** DLP function code for reading a sort databases application block.   */
   public static final byte READ_SORT_BLOCK = 29;

   /** DLP function code for writing a sort databases application block.   */
   public static final byte WRITE_SORT_BLOCK = 30;

   /** DLP function code for reading the next modified record from a database.
     */
   public static final byte READ_NEXT_MOD_REC = 31;

   /** DLP function code for reading a record from a database.             */
   public static final byte READ_RECORD = 32;

   /** DLP function code for writing a record to a database.               */
   public static final byte WRITE_RECORD = 33;

   /** DLP function code for deleting a record to a database.              */
   public static final byte DELETE_RECORD = 34;

   /** DLP function code for reading a resource from a database.           */
   public static final byte READ_RESOURCE = 35;

   /** DLP function code for writing a resource from a database.           */
   public static final byte WRITE_RESOURCE = 36;

   /** DLP function code for deleting a resource from a database.          */
   public static final byte DELETE_RESOURCE = 37;


   /** DLP function code for cleaning up a database.
     * "Cleaning up" involves removing all records that were flagged as deleted,
     * and resetting all modified flags in the database.
     */
   public static final byte CLEANUP_DATABASE = 38;

   /** DLP function code to reset all the synchronization flags.           */
   public static final byte RESET_SYNC_FLAGS = 39;

   /** DLP function code to call a handheld application.                   */
   public static final byte CALL_APPLICATION = 40;


   /** DLP function code to force a handheld soft reset after the synchronization.
     */
   public static final byte RESET_SYSTEM = 41;

   /** DLP function code to add an entry to the handheld sync log.         */
   public static final byte ADD_SYNC_LOG_ENTRY = 42;

   /** DLP function code to read the information on an open database.      */
   public static final byte READ_OPEN_DB_INFO = 43;

   /** DLP function code to move a category from one ID to another.        */
   public static final byte MOVE_CATEGORY = 44;

   /** DLP function code to process a Remote Procedure Call request.       */
   public static final byte PROCESS_RPC = 45;

   /** DLP function code to open a conduit.
     * Calling this DLP function allows the Palm to update its display when a Conduit
     * is initialized for synchronization.
     */
   public static final byte OPEN_CONDUIT = 46;

   /** DLP function code to end a synchronization operation.               */
   public static final byte END_OF_SYNC = 47;

   /** DLP function code to reset the record index for all "get next" calls. 
     */
   public static final byte RESET_RECORD_INDEX = 48;

   /** DLP function code to read a databases record ID list.               */
   public static final byte READ_REC_ID_LIST = 49;

   /** DLP function code to read the next category in a record.            */
   public static final byte READ_NEXT_REC_IN_CAT = 50;

   /** DLP function code to read the next modified record in a category.   */
   public static final byte READ_NEXT_MOD_REC_IN_CAT = 51;

   /** DLP function code to read an application preference.                */
   public static final byte READ_APP_PREFERENCE = 52;

   /** DLP function code to write an application preference.               */

   public static final byte WRITE_APP_PREFERENCE = 53;

   /** DLP function code to read the network HotSync information.          */
   public static final byte READ_NET_SYNC_INFO = 54;

   /** DLP function code to write the network HotSync information.         */
   public static final byte WRITE_NET_SYNC_INFO = 55;

   /** DLP function code to read a feature from the handheld.              */
   public static final byte READ_FEATURE = 56;

   /** DLP function code to find a database.                               */
   public static final byte FIND_DB = 57;

   /** DLP function code to set the database information.                  */
   public static final byte SET_DB_INFO = 58;

   /** DLP function code to initiate a loopback connection test.           */
   public static final byte DO_LOOPBACK_TEST = 59;

   /** DLP function code to enumerate the expansion slots.                 */
   public static final byte EXPANSION_SLOT_ENUMERATE = 60;

   /** DLP function code to test if an expansion card is present.          */
   public static final byte EXPANSION_CARD_PRESENT = 61;

   /** DLP function code to get the expansion card info.                   */
   public static final byte EXPANSION_CARD_INFO = 62;

   /** DLP function code to make a custom control call.                    */
   public static final byte VFS_CUSTOM_CONTROL = 63;

   /** DLP function code to get the default directory.                     */
   public static final byte VFS_GET_DEFAULT_DIR = 64;

   /** DLP function code to import a database from a file.                 */
   public static final byte VFS_IMPORT_DB_FROM_FILE = 65;

   /** DLP function code to create a file.                                 */
   public static final byte VFS_FILE_CREATE = 66;

   /** DLP function code to open a file.                                   */
   public static final byte VFS_FILE_OPEN = 67;

   /** DLP function code to close a file.                                  */
   public static final byte VFS_FILE_CLOSE = 68;

   /** DLP function code to write a file.                                  */
   public static final byte VFS_FILE_WRITE = 69;

   /** DLP function code to read a file.                                   */
   public static final byte VFS_FILE_READ = 70;

   /** DLP function code to delete a file.                                 */
   public static final byte VFS_FILE_DELETE = 71;

   /** DLP function code to rename a file.                                 */
   public static final byte VFS_FILE_RENAME = 72;

   /** DLP function code to test end-of-file.                              */
   public static final byte VFS_FILE_EOF = 73;

   /** DLP function code to get a files current offset position.           */
   public static final byte VFS_FILE_TELL = 74;

   /** DLP function code to get the file attributes.                       */
   public static final byte VFS_FILE_GET_ATTRS = 75;

   /** DLP function code to set the file attributes.                       */
   public static final byte VFS_FILE_SET_ATTRS = 76;

   /** DLP function code to get the file dates.                            */
   public static final byte VFS_FILE_GET_DATES = 77;

   /** DLP function code to set the file dates.                            */
   public static final byte VFS_FILE_SET_DATES = 78;

   /** DLP function code to create a directory.                            */
   public static final byte VFS_DIR_CREATE = 79;

   /** DLP function code to get a file.                                    */
   public static final byte VFS_GET_FILE = 80;

   /** DLP function code to put a file.                                    */
   public static final byte VFS_PUT_FILE = 81;

   /** DLP function code to format a volume.                               */
   public static final byte VFS_VOLUME_FORMAT = 82;

   /** DLP function code to enumerate volumes.                             */
   public static final byte VFS_VOLUME_ENUMERATE = 83;

   /** DLP function code to get a volumes info.                            */
   public static final byte VFS_VOLUME_INFO = 84;

   /** DLP function code to get a volumes label.                           */
   public static final byte VFS_VOLUME_GET_LABEL = 85;

   /** DLP function code to set a volumes label.                           */
   public static final byte VFS_VOLUME_SET_LABEL = 86;

   /** DLP function code to get a volumes size.                            */
   public static final byte VFS_VOLUME_SIZE = 87;

   /** DLP function code to seek a file.                                   */
   public static final byte VFS_FILE_SEEK = 88;

   /** DLP function code to resize a file.                                 */
   public static final byte VFS_FILE_RESIZE = 89;

   /** DLP function code to get the file size.                             */
   public static final byte VFS_FILE_SIZE = 90;

   /** DLP function code to check the expansion media type.                */
   public static final byte EXPANSION_SLOT_MEDIA_TYPE = 91;

   /** DLP function code to write a resource as a stream.                  */
   public static final byte WRITE_RESOURCE_STREAM = 92;

   /** DLP function code to write a record as a stream.                    */
   public static final byte WRITE_RECORD_STREAM = 93;

   /** DLP function code to read a resource as a stream.                   */
   public static final byte READ_RESOURCE_STREAM = 94;

   /** DLP function code to read a record as a stream.                     */
   public static final byte READ_RECORD_STREAM = 95;

// --------------------------------------------------------------------------

   // Error codes

   /** An error code signifying that no error has occured (0).                      */
   public static final char ERR_NONE = 0;

   /** An error code signifying that the handheld encountered a system error (1).   */
   public static final char ERR_SYSTEM_ERROR = 1;

   /** An error code signifying that an illegal request was made (2).               */
   public static final char ERR_ILLEGAL_REQUEST = 2;

   /** An error code signifying that a memory error has occurred on the handheld (3).
     */
   public static final char ERR_MEMORY_ERROR = 3;

   /** An error code signifying that an invalid parameter was passed (4).           */
   public static final char ERR_INVALID_PARAMETER = 4;

   /** An error code signifying that the requested item could not be found (5).     */
   public static final char ERR_NOT_FOUND = 5;

   /** An error code signifying that no databases are open (6).                     */
   public static final char ERR_NONE_OPEN = 6;

   /** An error code signifying that a database is already open (7).                */
   public static final char ERR_DATABASE_OPEN = 7;

   /** An error code signifying that too many databases are already open (8).       */
   public static final char ERR_TOO_MANY_OPEN_DBS = 8;

   /** An error code signifying that an element being created already exists (9).   */
   public static final char ERR_ALREADY_EXISTS = 9;

   /** An error code signifying that the handheld was unable to open a database (10). 
     */
   public static final char ERR_UNABLE_TO_OPEN = 10;

   /** An error code signifying that a requested record has been deleted (11).      */
   public static final char ERR_RECORD_DELETED = 11;

   /** An error code signifying that the requested record is busy (12).             */
   public static final char ERR_RECORD_BUSY = 12;

   /** An error code signifying that a request is not supported (13).               */
   public static final char ERR_NOT_SUPPORTED = 13;

   /** An error code signifying that the database to be written to is ROM based,
     * and thus isn't writable (14).
     */
   public static final char ERR_ROM_BASED = 14;

   /** An error code signifying that a write attempt was made to a read-only piece of data (15).
     */
   public static final char ERR_READ_ONLY = 15;

   /** An error code signifying that there is insufficient space to process the request (16).
     */
   public static final char ERR_INSUFFICIENT_SPACE = 16;

   /** An error code signifying that a limit has been exceeded (17).                */
   public static final char ERR_LIMIT_EXCEEDED = 17;

   /** An error code signifying that the synchronization has been cancelled 
     * by the user on the handheld end of the sync (18).
     */
   public static final char ERR_CANCEL_SYNC = 18;

   /** An error code signifying that a bad wrapper was detected (19).               */
   public static final char ERR_BAD_WRAPPER = 19;

   /** An error code signifying that an argument was missing from a request (20).   */
   public static final char ERR_ARG_MISSING = 20;

   /** An error code signifying that an invalid argument size was detected (21).    */
   public static final char ERR_INVALID_ARG_SIZE = 21;

// --------------------------------------------------------------------------

   // Other

   /** A flag to denote that this packet is a DLP Response.
     * This value is logically OR'ed with the DLP Request value to form the
     * DLP Packet type.
     */
   private static final byte DLP_RESPONSE_FLAG = (byte)0x80;

   /** A masking value for easily extracting the DLP Request information from a
     * DLP Response packet.
     */
   private static final byte DLP_FUNCTION_ID_MASK = (byte)0x7F;

   /** The ID number for the first argument in any DLP packet containing arguments.
     */
   public static final byte DLP_FIRST_ARG_ID = (byte)0x20;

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

// --------------------------------------------------------------------------

   // Variables

   /** The actual packet this object represents.
     * There are several different formats for DLP packets, all of which are represented
     * internally through inner objects.  The DLP_Packet class provides a single external
     * access mechanism for handling these different formats, so application developers
     * don't have to care about all the different types.
     */
   private DLPHeader packet;

   /** The socket being used by the host system for data I/O.
     * This is typically set to 3, the Desktop Socket.
     */
   public byte hostSocket;

   /** The socket being used by the server (the handheld) for data I/O.
     * This is typically set to 3, the Desktop Socket.
     */
   public byte serverSocket;

// ==========================================================================

/** Create a new DLP Packet instance using default field settings.
  */
private DLP_Packet() {
} // end-constructor

// --------------------------------------------------------------------------

/** Create a new DLP Request Packet using the specified settings.
  * @param funcID the function ID for this request packet.
  * @param numArgs the number of arguments for this packet.
  * @param args a byte array containing the arguments for this packet.
  */
private DLP_Packet(byte funcID, byte numArgs, byte args[]) {
   packet = new DLPRequestHeader();
   packet.functionID = funcID;
   packet.argCount = numArgs;
   if (funcID==PROCESS_RPC) {
      packet.args=parseRPCArguments(args);
   }
   else packet.args = parseArguments(UnsignedByte.intValue(numArgs), args);
} // end-constructor

// --------------------------------------------------------------------------

/** Create a new DLP Response Packet using the specified settings.
  * @param funcID the function ID for this request packet.
  * @param the error code to be associated with this response packet.
  * @param numArgs the number of arguments for this packet.
  * @param args a byte array containing the arguments for this packet.
  */
private DLP_Packet(byte funcID, char error, byte numArgs, byte args[]) {
   packet = new DLPResponseHeader();
   packet.functionID = (byte)(funcID & DLP_FUNCTION_ID_MASK);
   ((DLPResponseHeader)packet).errorCode = error;
   packet.argCount = numArgs;
   if (funcID==PROCESS_RPC) {
      packet.args=parseRPCArguments(args);
   }
   else if(args != null) packet.args = parseArguments(UnsignedByte.intValue(numArgs), args);
   else packet.args = null;
} // end-constructor

// --------------------------------------------------------------------------

/** Creates a new DLP Response Packet using the specified settings.
  * @param funcID the function ID for this request packet.
  * @param error the error code to be associated with this response packet.
  * @param args a 2-dimensional byte array containing the arguments for this packet.
  */
DLP_Packet(byte funcID, char error, byte args[][]) {
   packet = new DLPResponseHeader();
   packet.functionID = (byte)(funcID & DLP_FUNCTION_ID_MASK);
   ((DLPResponseHeader)packet).errorCode = error;
   if(args == null) {
      packet.argCount = 0;
      packet.args = null;
      return;
   }
   
   packet.argCount = (byte)args.length;
   packet.args = new Argument[args.length];
   for(int i = 0; i < packet.argCount; i++) {
      if (funcID==PROCESS_RPC) packet.args[i] = parseRPCArgument(args[i]);
      else packet.args[i] = createArgument(args[i], i + 32);
   } /* endfor */
} // end-constructor

// --------------------------------------------------------------------------

/** Creates a new DLP Request Packet using the specified values.
  * @param funcID the function ID for this request packet.
  * @param args a 2-dimensional byte array containing the arguments for this packet.
  */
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
      if (funcID==PROCESS_RPC) packet.args[i] = parseRPCArgument(args[i]);
      else packet.args[i] = createArgument(args[i], i + 32);
   } /* endfor */
} // end-constructor

// --------------------------------------------------------------------------

/** Creates a new DLP Request Packet using the specified values.
  * @param funcID the function ID for this request packet.
  * @param args a 2-dimensional byte array containing the arguments for this packet.
  * @param argID the ID value for the first argument in the set.
  */
DLP_Packet(byte funcID, byte args[][], int argID) {
   packet = new DLPRequestHeader();
   packet.functionID = funcID;

   if(args == null)    {
      packet.argCount = 0;
      packet.args = null;
      return;
   }

   packet.argCount = (byte)args.length;
   packet.args = new Argument[args.length];

   for(int j = 0; j < packet.argCount; j++) {
      if (funcID==PROCESS_RPC) packet.args[j] = parseRPCArgument(args[j]);
      else packet.args[j] = createArgument(args[j], j + argID);
   }
} // end-constructor

// ==========================================================================

/** Converts a byte array into a DLP packet object.
  * @param pkt the byte array representing the packet.
  * @return the DLP_Packet object for the input byte array.
  */
static DLP_Packet bytes2Packet(byte pkt[]) {
   DLP_Packet dlp_packet = null;

   if((pkt[0] & DLP_RESPONSE_FLAG) == DLP_RESPONSE_FLAG) {
      byte temp[];
      if(pkt.length == 4) {
         temp = null;
      } else {
         temp = new byte[pkt.length - 4];
         System.arraycopy(pkt, 4, temp, 0, pkt.length-4);
      }
      dlp_packet = new DLP_Packet((byte)(pkt[0] & 0x7f), UnsignedByte.unsignedBytes2Char(pkt[2], pkt[3]), pkt[1], temp);
   } else {
      byte data[] = new byte[pkt.length - 2];
      System.arraycopy(pkt, 2, data, 0, pkt.length-2);
      dlp_packet = new DLP_Packet((byte)(pkt[0] & 0x7f), pkt[1], data);
   }
   return dlp_packet;
} // end-static-method

// --------------------------------------------------------------------------

/** Creates an argument from a byte array.
  * This method will construct the proper Argument subclass according the size
  * of the input data.
  * @param data the data to be included in the argument.
  * @param i the ID of the first argument in this packet.
  * @return the Argument object representing the input data.
  */
private Argument createArgument(byte data[], int i) {
   Object obj = null;

   if((long)data.length <= MAX_TINY_ARG_SIZE) {
      obj = new TinyArgument();
      ((TinyArgument)obj).argumentID = (byte)i;
      ((TinyArgument)obj).argumentSize = (byte)data.length;
      ((TinyArgument)obj).data = data;
   }

   if((long)data.length <= MAX_SMALL_ARG_SIZE) {
      obj = new SmallArgument();
      ((SmallArgument)obj).argumentID = (byte)(i | SMALL_ARGUMENT_FLAG);
      ((SmallArgument)obj).argumentSize = (char)data.length;
      ((SmallArgument)obj).data = data;
   }

   if((long)data.length <= MAX_LONG_ARG_SIZE) {
      obj = new LongArgument();
      ((LongArgument)obj).argumentID = (char)(i | LONG_ARGUMENT_ID_MASK);
      ((LongArgument)obj).argumentSize = data.length;
      ((LongArgument)obj).data = data;
   }
   return ((Argument) (obj));
} // end-method

// --------------------------------------------------------------------------

/** Returns the number of arguments in this DLP Packet.
  * @return the number of arguments in this DLP Packet.
  */
int getArgCount() {
   return packet.countArgs();
} // end-method

// --------------------------------------------------------------------------

/** Retreives the error code associated with this packet.
  * Only response packets have an error code.  If this object represents any other packet type,
  * it will return 0 for NO ERROR.
  * @return  the error code associated with this packet.
  */
char getErrorCode() {
   if(getPacketType()) return 0;
   else return ((DLPResponseHeader)packet).errorCode;
} // end-method

// --------------------------------------------------------------------------

/** Retreives the function ID for this DLP packet.
  * @return  the function ID for this DLP packet.
  */
byte getFunctionID() {
   return (byte)(packet.functionID & 0x7f);
} // end-method

// --------------------------------------------------------------------------

/** Returns a boolean representing the packet type of this DLP packet.
  * @return <b>true</b> if this packet is a Request Packet, <b>false</b> otherwise.
  */
boolean getPacketType() {
   return packet instanceof DLPRequestHeader;
} // end-method

// --------------------------------------------------------------------------

/** Converts this packet to a byte array suitable for transmission.
  * @return a byte array representing this packet.
  */
byte[] packet2Bytes() {
   return packet.packet2Bytes();
} // end-method

// --------------------------------------------------------------------------

/** Parses a byte array representing an argument into its corresponding Argument object.
  * @param inData the input byte array to be parsed.
  * @return the argument object representing by the input data.
  */
private Argument parseArgument(byte inData[]) {
   Object obj = null;
   char c = UnsignedByte.unsignedBytes2Char(inData[0], inData[1]);

   if((c & LONG_ARGUMENT_FLAG) == LONG_ARGUMENT_FLAG) {
      obj = new LongArgument();
      obj = ((Argument) (obj)).bytes2Arg(inData);
   } else {
      if((inData[0] & DLP_RESPONSE_FLAG) == DLP_RESPONSE_FLAG) {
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

/** Parses a series of arguments into an array of argument objects.
  * @param i the number of arguments to parse.
  * @param data the input data array.
  */
private Argument[] parseArguments(int i, byte data[]) {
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
      arg[i1] = parseArgument(argData);
   }
   return arg;
} // end-method

// --------------------------------------------------------------------------

/** Parse an RPC argument into an Argument object.
  * There isn't any actual parsing involved -- the naming is simply for the sake of consistency.
  * @param data the data to be parsed.
  * @return the Argument object representing the input data.
  */
private Argument parseRPCArgument(byte data[]) {
   RPCArgument ret=new RPCArgument();
   return ret.bytes2Arg(data);
} // end-method

// --------------------------------------------------------------------------

/** Parse a series of RPC arguments into an array of Argument object.
  * As RPC is always a single argument, this method exists solely to take that data and
  * add it to a single argument in an array of one.
  * @param data the data array to be parsed.
  * @return the Argument object array representing the input data.
  */
private Argument[] parseRPCArguments(byte data[]) {
   Argument[] ret=new Argument[1];
   ret[0]=parseRPCArgument(data);
   return ret;
} // end-method

// --------------------------------------------------------------------------

/** Returns the data in the specified argument.
  * @param i the index of the argument to read the data from.
  * @return the byte array containing data in the specified argument.
  */
byte[] readArgument(int i) {
   if((i > getArgCount()) | (i < 1)) return null;
   else return packet.getArg(i).getArgument();
} // end-method

// --------------------------------------------------------------------------

/** Converts this packet into a human readable hex dump, 
  * suitable for tracing and debugging protocol issues.
  */
public String toString() {
   return UnsignedByte.toString(packet2Bytes());
} // end-method

// ==========================================================================

} // end-class

