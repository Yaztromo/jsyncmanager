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
// $Id: Log.java,v 1.1 2003/11/18 18:56:20 yaztromo Exp $
// --------------------------------------------------------------------------

package palm.conduit;import org.jSyncManager.API.Conduit.ConduitHandler;import java.io.*;

// ==========================================================================
/** 
  *
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/11/18 18:56:20 $.
  * @version $Revision: 1.1 $
  */
public class Log {   /** Static constant representing no error. */   static final public int NO_ERROR = 0;   /** Static constant representing a bad stream. */   static final public int BAD_STREAM = 1;   /** Static constant representing a file deletion failure. */   static final public int DELETE_FILE_FAILED = 2;   /** Static constant representing a move file failure. */   static final public int MOVE_FILE_FAILED = 3;   /** Static constant representing a text failure. */   static final public int TEXT = -1;   /** Static constant representing a double modify. */   static final public int DOUBLE_MODIFY = 0;   /** Static constant representing a double modify archive. */   static final public int DOUBLE_MODIFY_ARCHIVE = 1;   /** Static constant representing a reverse delete. */   static final public int REVERSE_DELETE = 2;   /** Static constant representing a too many categories failure. */   static final public int TOO_MANY_CATEGORIES = 3;   /** Static constant representing a category deleted. */   static final public int CATEGORY_DELETED = 4;   /** Static constant representing a date change. */   static final public int DATE_CHANGED = 5;   /** Static constant representing a custom label */   static final public int CUSTOM_LABEL = 6;   /** Static constant representing category change failure. */   static final public int CHANGE_CAT_FAILED = 7;   /** Static constant representing a remote read failure. */   static final public int REMOTE_READ_FAILED = 8;   /** Static constant representing a remote add failure. */   static final public int REMOTE_ADD_FAILED = 9;   /** Static constant representing a remote purge failure. */   static final public int REMOTE_PURGE_FAILED = 10;   /** Static constant representing a remote change failure. */   static final public int REMOTE_CHANGE_FAILED = 11;   /** Static constant representing a remote delete failure. */   static final public int REMOTE_DELETE_FAILED = 12;   /** Static constant representing a local add failure. */   static final public int LOCAL_ADD_FAILED = 13;   /** Static constant representing a record count mismatch. */   static final public int REC_COUNT_MISMATCH = 14;   /** Static constant representing an x_map failure. */   static final public int X_MAP_FAILED = 15;   /** Static constant representing an archive failure. */   static final public int ARCHIVE_FAILED = 16;   /** Static constant representing a local save failure. */   static final public int LOCAL_SAVE_FAILED = 17;   /** Static constant representing a reset flag failure on the device. */   static final public int RESET_FLAGS_FAILED = 18;   /** Static constant representing a synchronization start. */   static final public int SYNC_STARTED = 19;   /** Static constant representing a synchronization finished. */   static final public int SYNC_FINISHED = 20;   /** Static constant representing a synchronization aborted. */   static final public int SYNC_ABORTED = 21;   /** Static constant representing a synchronization warning. */   static final public int SYNC_WARNING = 22;
   private static ConduitHandler conduitHandler = null;

// ==========================================================================
   static public void abortSync() {      AddEntry("", SYNC_ABORTED, false);   } // end-method

// --------------------------------------------------------------------------
   /** Adds an entry into the log.     * @param entry The text to be entered     * @param act The action to be entered     * @param bTimeStamp Determines whether to timestamp the entry     */   public static int AddEntry(String entry, int act, boolean bTimeStamp) {      StringBuffer buf=new StringBuffer();      if (bTimeStamp)   buf.append((new java.util.GregorianCalendar()).getTime().toString());      buf.append(entry);      buf.append("\n  --> Result = "+act);      conduitHandler.postToLog(buf.toString());      return 0;   } // end-method

// --------------------------------------------------------------------------
   /** Closes the log.     */   public static void CloseLog() {      // Just return      return;   } // end-method

// --------------------------------------------------------------------------
   /** Enters a sync_finished entry into the log.     */   static public void endSync() {      AddEntry("", SYNC_FINISHED, false);   } // end-method

// --------------------------------------------------------------------------
   /** Writes an error String to the Log.     */   public static void err(String string) {      System.err.println(string);   } // end-method

// --------------------------------------------------------------------------
   /** Returns a String representation of the given byte array.     */   public static String formatBytes(byte bytes[]) {      int count = bytes.length;      int i;      String sBytes = "";      for (i = 0; i < count;) {         int j;         for (j = 16; j-- > 0 && i < count; i++) {            byte b = bytes[i];            if (b < 16) {               sBytes += "0";            }            sBytes += Integer.toHexString(b);            sBytes += " ";         }         sBytes += "\n";      }      return sBytes;   } // end-method

// --------------------------------------------------------------------------
   /**     * @return jSyncManager.ConduitHandler     */   private static ConduitHandler getConduitHandler() {      return conduitHandler;   } // end-method

// --------------------------------------------------------------------------
   /** Returns the work file name.     */   public static String GetWorkFileName() {      return "null";   } // end-method

// --------------------------------------------------------------------------
   /** Initializes the log.     */   public static int Init() {      // Just return      return 0;   } // end-method

// --------------------------------------------------------------------------
   /** Writes a String to the Log.     */   public static void out(String string) {      conduitHandler.postToLog(string);   } // end-method

// --------------------------------------------------------------------------
   /** Saves the log to a filename.     * @param filename The location to save the log     */   public static int SaveLog(String filename) {      // Do nothing      return 0;   } // end-method

// --------------------------------------------------------------------------
   /**      * @param newValue jSyncManager.ConduitHandler     */   public static void setConduitHandler(ConduitHandler newValue) {      conduitHandler = newValue;   } // end-method

// --------------------------------------------------------------------------
   /** Enters a sync_started entry into the log.     */   static public void startSync() {      AddEntry("", SYNC_STARTED, false);   } // end-method

// --------------------------------------------------------------------------
   /** Un-initializes the log.     */   public static int UnInit() {      // Do nothing      return 0;   } // end-method

// ==========================================================================
} // end-class
