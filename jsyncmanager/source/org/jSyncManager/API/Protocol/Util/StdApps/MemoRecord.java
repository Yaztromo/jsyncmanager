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
// $Id: MemoRecord.java,v 3.2 2004/07/14 04:31:15 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.StringManipulator;

import java.util.*;

// ==========================================================================

/** Record parser/generater for the Memo Database record format.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 04:31:15 $.
  * @version $Revision: 3.2 $
  */

public class MemoRecord extends DLPRecord {
   /** A string to hold the text of the memo.                              */
   protected String memoText;

   /** A handle to the resource bundle to use.                             */
   protected static ResourceBundle rb=ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");

// ==========================================================================

/** MemoRecord default constructor.
 */
public MemoRecord() {
   memoText = "";
} // end-constructor

// --------------------------------------------------------------------------

/** Construct a new Memo Record object from the contents of the specified DLPBlock object.
  * @param record a DLPBlork object as read from the handheld Memo database.
  */
public MemoRecord(DLPRecord record) throws ParseException {
   this.recordID=record.getRecordID();
   this.index=record.getIndex();
   this.recordSize=record.getRecordSize();
   this.attributes=record.getAttributes();
   this.category=record.getCategory();
   this.data=record.getData();
   parseFields();
} // end-constructor

// ==========================================================================

/** Generate the raw data block from the existing fields.
 */
protected synchronized void generateData() {
   byte temp[] = memoText.getBytes();
   data = new byte[temp.length + 1];
   System.arraycopy(temp, 0, data, 0, temp.length);
   data[data.length-1] = 0;
} // end-method

// --------------------------------------------------------------------------

/** Return the memo text contents in a String value.
  * @return the memo text contents in a String value.
  */
public String getMemoText() {
   return memoText;
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   memoText = StringManipulator.strip(new String(data));
} // end-method

// --------------------------------------------------------------------------

/** Set the memo text contents with a String value.
  * @param s the text contents for the memo.
  */
public void setMemoText(String s) {
   memoText = s;
} // end-method

// --------------------------------------------------------------------------

/** Return a human-readable String representation of this memo record object.
  * @return a String representation of this memo record object.
  */
public String toString() {
   if (checkAttribute(DLPRecord.DELETED)) return rb.getString("Deleted")+"\n";
   else return getMemoText()+(getMemoText().endsWith("\n")?"":"\n");
} // end-method

// ==========================================================================

} // end-class

