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
// $Id: DLPRecordWriter.java,v 1.4 2003/05/02 17:37:58 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.DLPRecord;

// ==========================================================================

/**
 * A convenience class for writing a DLPRecord to an OutputStreamWriter stream or Writer stream.
 *
 * @see org.jSyncManager.API.Protocol.Util.DLPRecord
 * @see java.io.Writer
 * @see java.io.OutputStreamWriter
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/05/02 17:37:58 $.
 * @version $Revision: 1.4 $
 */
public class DLPRecordWriter extends Writer {
    
    private transient java.io.OutputStreamWriter os = null;
    private transient DLPRecord dlprecord = null;

// ==========================================================================

/** Creates a new instance of DLPRecordWriter.
 */
public DLPRecordWriter() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Creates a new instance of DLPRecordWriter from an OutputStreamWriter instance.
 * @param out OutputStreamWriter to be written to.
 */
public DLPRecordWriter(OutputStreamWriter out) {
   os = out;
} // end-constructor

// --------------------------------------------------------------------------

/** Creates a new instance of DLPRecordWriter using the given DLPRecord and 
 * OutputStreamWriter instance.
 * @param dlprec DLPRecord to be written.
 * @param out OutputStreamWriter to be written to.
 */
public DLPRecordWriter(DLPRecord dlprec, OutputStreamWriter out) {
   this(out);
   dlprecord = dlprec;
} // end-constructor

// ==========================================================================

/** Close the Writer stream.
 * @exception java.io.IOException
 */
public void close() throws java.io.IOException {
   if (os != null) {
      flush();
      os.close();
   }
} // end-method

// --------------------------------------------------------------------------

/** Flush the Writer stream.
 * @exception java.io.IOException
 */
public void flush() throws java.io.IOException {
   if (os != null) {
      os.flush();
   }
} // end-method

// --------------------------------------------------------------------------

/** Create a String representation of the class
 * @return String String representation
 */
public String toString() {
   return super.toString() + ":DLPRecordWriter: " + (dlprecord != null ? dlprecord.toString() : "");
} // end-method

// --------------------------------------------------------------------------

/* Write a char array to the output stream
 * @param values char array of values
 * @exception java.io.IOException
 */
public void write(char[] values) throws java.io.IOException {
   if (os != null) {
      os.write(values, 0, values.length);
   }
} // end-method

// --------------------------------------------------------------------------

/* Write an int to the output stream
 * @param param int value to be written
 * @exception java.io.IOException
 */
public void write(int param) throws java.io.IOException {
   if (os != null) {
      os.write(param);
   }
} // end-method

// --------------------------------------------------------------------------

/** Write a portion of an array of characters.
  * @param  cbuf  Array of characters
  * @param  off   Offset from which to start writing characters
  * @param  len   Number of characters to write
  * @exception  IOException  If an I/O error occurs
  */
public void write(char[] values, int offset, int length) throws java.io.IOException {
   if (length < 0 || values.length < (length + offset)) {
      throw(new IndexOutOfBoundsException("DLPRecordWriter.write(byte[], int, int)"));
   }
   if (os != null) {
      os.write(values, offset, length);
   }
} // end-method

// --------------------------------------------------------------------------

/** Write a StringBuffer to the output stream.
  * @param  buff  StringBuffer to be written.
  * @exception java.io.IOException  If an I/O error occurs
  */
public void write(StringBuffer buff) throws java.io.IOException {
   for (int i = 0; i < buff.length(); i++) {
      getOs().write(buff.charAt(i));
   }
} // end-method

// --------------------------------------------------------------------------

/** Write a String to the output stream.
  * @param  buff  String to be written.
  * @exception java.io.IOException  If an I/O error occurs
  */
public void write(String buff) throws java.io.IOException {
   getOs().write(buff);
} // end-method

// --------------------------------------------------------------------------

/** Getter for property dlprecord.
  * @return Value of property dlprecord.
  *
  */
public org.jSyncManager.API.Protocol.Util.DLPRecord getRecord() {
   return dlprecord;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property dlprecord.
  * @param dlprecord New value of property dlprecord.
  *
  */
public void setRecord(org.jSyncManager.API.Protocol.Util.DLPRecord dlprecord) throws java.io.IOException  {
   this.dlprecord = dlprecord;
} // end-method

// --------------------------------------------------------------------------

/** Getter for property OutputStreamWriter os.
  * @return OutputStreamWriter Value of property os.
  *
  */
public java.io.OutputStreamWriter getOs() {
   return os;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property OutputStreamWriter os.
  * @param os New OutputStreamWriter value of property os.
  *
  */
public void setOs(java.io.OutputStreamWriter os) {
   this.os = os;
} // end-method

// ==========================================================================

} // end-class
