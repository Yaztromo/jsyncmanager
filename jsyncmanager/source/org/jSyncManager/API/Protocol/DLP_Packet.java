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
// $Id: DLP_Packet.java,v 3.11 2004/08/10 23:27:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;

// ==========================================================================

/** DLPPacket class.
  * This class provides the class representation of a DLP packet.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/10 23:27:10 $.
  * @version $Revision: 3.11 $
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
      
      /** Converts this header to a String.
        * @return This object as a String.
        */
      public String toString() {
         StringBuffer sb = new StringBuffer();
         sb.append("[DLPHeader] ----------------------------------------------------------------\n");
         sb.append("  Function ID:              "+functionID+"\n");
         sb.append("  Argument Count:           "+argCount+"\n");
         sb.append("  Arguments:\n\n");
         if (args==null) sb.append("No arguments (args array is null).\n");
         else for (int i=0;i<args.length;i++) {
            if (args[i]==null) sb.append("Argument "+i+" is null.\n");
            else sb.append(args[i].toString());
         } // end-for

         return sb.toString();
      } // end-inner-method
      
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
         i = UnsignedByte.copyCharToByteArray(errorCode, ret, i);
         if(args != null) {
            for(int j = 0; j < argCount; j++) {
               byte temp[] = args[j].arg2Bytes();
               System.arraycopy(temp, 0, ret, i, temp.length);
            }
         }
         return ret;
      } // end-inner-method
      
      /** Converts this object to a human-readable String.
        * @return this object to a human-readable String.
        */
      public String toString() {
         StringBuffer sb = new StringBuffer(super.toString());
         sb.append("  Error Code:               "+(int)errorCode+"\n");
         return sb.toString();
      } // end-inner-method
   } // end-inner-class
   // --- DLP Response Header Class ends

// --------------------------------------------------------------------------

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

   /** DLP function code to call a handheld application.
     * This method isn't implemented by the jSyncManager, as it is no longer in use after
     * PalmOS v2.0.  It is presented here for the sake of completeness.
     */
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
   
   /** FLP function code to export a database to a file.                   */
   public static final byte VFS_EXPORT_DB_TO_FILE = 66;

   /** DLP function code to create a file.                                 */
   public static final byte VFS_FILE_CREATE = 67;

   /** DLP function code to open a file.                                   */
   public static final byte VFS_FILE_OPEN = 68;

   /** DLP function code to close a file.                                  */
   public static final byte VFS_FILE_CLOSE = 69;

   /** DLP function code to write a file.                                  */
   public static final byte VFS_FILE_WRITE = 70;

   /** DLP function code to read a file.                                   */
   public static final byte VFS_FILE_READ = 71;

   /** DLP function code to delete a file.                                 */
   public static final byte VFS_FILE_DELETE = 72;

   /** DLP function code to rename a file.                                 */
   public static final byte VFS_FILE_RENAME = 73;

   /** DLP function code to test end-of-file.                              */
   public static final byte VFS_FILE_EOF = 74;

   /** DLP function code to get a files current offset position.           */
   public static final byte VFS_FILE_TELL = 75;

   /** DLP function code to get the file attributes.                       */
   public static final byte VFS_FILE_GET_ATTRS = 76;

   /** DLP function code to set the file attributes.                       */
   public static final byte VFS_FILE_SET_ATTRS = 77;

   /** DLP function code to get the file dates.                            */
   public static final byte VFS_FILE_GET_DATES = 78;

   /** DLP function code to set the file dates.                            */
   public static final byte VFS_FILE_SET_DATES = 79;

   /** DLP function code to create a directory.                            */
   public static final byte VFS_DIR_CREATE = 80;
   
   /** DLP function code the enumerate a directory entry.                  */
   public static final byte VFS_DIR_ENTRY_ENUMERATE = 81;

   /** DLP function code to get a file.                                    */
   public static final byte VFS_GET_FILE = 82;

   /** DLP function code to put a file.                                    */
   public static final byte VFS_PUT_FILE = 83;

   /** DLP function code to format a volume.                               */
   public static final byte VFS_VOLUME_FORMAT = 84;

   /** DLP function code to enumerate volumes.                             */
   public static final byte VFS_VOLUME_ENUMERATE = 85;

   /** DLP function code to get a volumes info.                            */
   public static final byte VFS_VOLUME_INFO = 86;

   /** DLP function code to get a volumes label.                           */
   public static final byte VFS_VOLUME_GET_LABEL= 87;

   /** DLP function code to set a volumes label.                           */
   public static final byte VFS_VOLUME_SET_LABEL = 88;

   /** DLP function code to get a volumes size.                            */
   public static final byte VFS_VOLUME_SIZE = 89;

   /** DLP function code to seek a file.                                   */
   public static final byte VFS_FILE_SEEK = 90;

   /** DLP function code to resize a file.                                 */
   public static final byte VFS_FILE_RESIZE = 91;

   /** DLP function code to get the file size.                             */
   public static final byte VFS_FILE_SIZE = 92;

   /** DLP function code to check the expansion media type.                */
   public static final byte EXPANSION_SLOT_MEDIA_TYPE = 93;

   /** DLP function code to write a resource as a stream.                  */
   public static final byte WRITE_RESOURCE_STREAM = 94;

   /** DLP function code to write a record as a stream.                    */
   public static final byte WRITE_RECORD_STREAM = 95;

   /** DLP function code to read a resource as a stream.                   */
   public static final byte READ_RESOURCE_STREAM = 96;

   /** DLP function code to read a record as a stream.                     */
   public static final byte READ_RECORD_STREAM = 97;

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

// ..........................................................................

   // Error codes for the Expansion Manager Subsystem
   /** The base error class for all Expansion manager errors.                       */
   public static final char EXPANSION_ERROR_CLASS = 0x2900;

   /** An error code to signify that the specified operation is not supported.      */
   public static final char ERR_EXPANSION_UNSUPPORTED_OPERATION = EXPANSION_ERROR_CLASS +1;

   /** An error code to signify that there is not enough power to fulfill the requested operation.
     */
   public static final char ERR_EXPANSION_INSUFFICIENT_POWER = EXPANSION_ERROR_CLASS +2;

   /** An error code to signify that a card is not present.                         */
   public static final char ERR_EXPANSION_CARD_NOT_PRESENT = EXPANSION_ERROR_CLASS +3;
   
   /** An error code to signify that an invalid slot reference number was passed.   */
   public static final char ERR_EXPANSION_INVALID_SLOT_REFERENCE_NUMBER = EXPANSION_ERROR_CLASS +4;
   
   /** An error code to signify that a slot reference number has been deallocated.  */
   public static final char ERR_EXPANSION_SLOT_DEALLOCATED = EXPANSION_ERROR_CLASS +5;
   
   /** An error code to signify that the card doesn't support read/write.           */
   public static final char ERR_EXPANSION_NO_SECTOR_IO = EXPANSION_ERROR_CLASS +6;

   /** An error code to signify that the card is read only.                         */
   public static final char ERR_EXPANSION_CARD_READ_ONLY = EXPANSION_ERROR_CLASS +7;
   
   /** An error code to signify that the card has a bad sector.                     */
   public static final char ERR_EXPANSION_CARD_BAD_SECTOR = EXPANSION_ERROR_CLASS +8;
   
   /** An error code to signify that the specified sector is protected.             */
   public static final char ERR_EXPANSION_PROTECTED_SECTOR = EXPANSION_ERROR_CLASS +9;

   /** An error code to signify that the slot driver library hasn't been opened.    */
   public static final char ERR_EXPANSION_NOT_OPEN = EXPANSION_ERROR_CLASS +10;
   
   /** An error code to signify that the slot driver library is still open.         */
   public static final char ERR_EXPANSION_STILL_OPEN = EXPANSION_ERROR_CLASS +11;
   
   /** An error code to signify that the specified call isn't implemented.          */
   public static final char ERR_EXPANSION_CALL_NOT_IMPLEMENTED = EXPANSION_ERROR_CLASS +12;

   /** An error code to signify that the resulting enumeration is empty.            */
   public static final char ERR_EXPANSION_EMPTY_ENUMERATION = EXPANSION_ERROR_CLASS +13;

   /** An error code to signify that an incompatible API version was encountered.   */
   public static final char ERR_EXPANSION_INCOMPATIBLE_API_VERSION = EXPANSION_ERROR_CLASS +14;

// ..........................................................................

   // Error codes for the VFS Manager subsystem.
   
   /** The base error class for all VFS errors.                                     */
   public static final char VFS_ERROR_CLASS = 0x2A00;
   
   /** An error code to reflect a buffer overflow.
     * The jSyncManager doesn't use this error code, as we don't accept buffers for our function inputs.
     * This error code is here for the sake of completeness.
     */
   public static final char ERR_VFS_BUFFER_OVERFLOW = VFS_ERROR_CLASS +1;
   
   /** An error code to signify a generic VFS file error.                           */
   public static final char ERR_VFS_FILE_GENERIC = VFS_ERROR_CLASS +2;
   
   /** An error code to signify that a bad file reference was passed.               */
   public static final char ERR_VFS_BAD_FILE_REFERENCE = VFS_ERROR_CLASS +3;
   
   /** An error code to signify that a file to be deleted was still open.           */
   public static final char ERR_VFS_FILE_STILL_OPEN = VFS_ERROR_CLASS +4;
   
   /** An error code to signify that a file is read-only.                           */
   public static final char ERR_VFS_PERMISSION_DENIED = VFS_ERROR_CLASS +5;
   
   /** An error code to signify that a file of the specified name already exists.   */
   public static final char ERR_VFS_FILE_ALREADY_EXISTS = VFS_ERROR_CLASS +6;
   
   /** An error code to signify that the file pointer is at end-of-file (EOF).      */
   public static final char ERR_VFS_END_OF_FILE = VFS_ERROR_CLASS +7;

   /** An error code to signify that the specified file was not found.              */
   public static final char ERR_VFS_FILE_NOT_FOUND = VFS_ERROR_CLASS +8;
   
   /** An error code to signify that a bad volume reference was passed.             */
   public static final char ERR_VFS_BAD_VOLUME_REFERENCE = VFS_ERROR_CLASS +9;
   
   /** An error code to signify that the specified volume if still mounted.
     * This exception is thrown by the VFS_FORMAT_VOLUME DLP function.
     */
   public static final char ERR_VFS_VOLUME_STILL_MOUNTED = VFS_ERROR_CLASS +10;

   /** An error code to signify that no filesystem supports the requested operation.*/
   public static final char ERR_VFS_NO_FILE_SYSTEM = VFS_ERROR_CLASS +11;

   /** An error code to signify that bad data was passed into a function.           */
   public static final char ERR_VFS_BAD_DATA = VFS_ERROR_CLASS +12;

   /** An error code to signify that the speciffied directory is not empty.         */
   public static final char ERR_VFS_DIRECTORY_NOT_EMPTY = VFS_ERROR_CLASS +13;

   /** An error code to signify that an invalid name was passed.                    */
   public static final char ERR_VFS_BAD_NAME = VFS_ERROR_CLASS +14;

   /** An error code to signify that the specified volume is full.                  */
   public static final char ERR_VFS_VOLUME_FULL = VFS_ERROR_CLASS +15;

   /** An error code to signify that the specified call is not implemented.         */
   public static final char ERR_VFS_CALL_NOT_IMPLEMENTED = VFS_ERROR_CLASS +16;

   /** An error code to signify that the data specified a non-directory entry in a
     * directory function.
     */
   public static final char ERR_VFS_NOT_A_DIRECTORY = VFS_ERROR_CLASS +17;

   /** An error code to signify that the data secified is a directory in a non-directory function.
     */
   public static final char ERR_VFS_IS_NOT_A_FILE = VFS_ERROR_CLASS +18;

   /** An error code to signify that the specified directory was not found.         */
   public static final char ERR_VFS_DIRECTORY_NOT_FOUND = VFS_ERROR_CLASS +19;

   /** An error code to signify that a name was automatically shortened to fit into the filesystems standard.
     */
   public static final char ERR_VFS_NAME_SHORTENED = VFS_ERROR_CLASS +20;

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
   public static final byte DLP_FIRST_ARG_ID = Argument.FIRST_ARG_ID;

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
   else packet.args = Argument.parseArguments(UnsignedByte.intValue(numArgs), args);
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
   else if(args != null) packet.args = Argument.parseArguments(UnsignedByte.intValue(numArgs), args);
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
      else packet.args[i] = Argument.createArgument(args[i], i + 32);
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
      else packet.args[i] = Argument.createArgument(args[i], i + 32);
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
      else packet.args[j] = Argument.createArgument(args[j], j + argID);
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

/** Parse an RPC argument into an Argument object.
  * There isn't any actual parsing involved -- the naming is simply for the sake of consistency.
  * @param data the data to be parsed.
  * @return the Argument object representing the input data.
  */
private Argument parseRPCArgument(byte data[]) {
   return new RPCArgument(data);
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
   return packet.toString();
} // end-method

// ==========================================================================

} // end-class

