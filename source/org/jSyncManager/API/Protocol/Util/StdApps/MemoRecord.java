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
// $Id: MemoRecord.java,v 1.12 2003/02/13 07:24:31 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Tools.StringManipulator;

import java.util.*;

// ==========================================================================

/**
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/02/13 07:24:31 $.
  * @version $Revision: 1.12 $
  */

public class MemoRecord extends DLPRecord {
   protected String memoText;
   protected static ResourceBundle rb=ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");

// ==========================================================================

public MemoRecord() {
   memoText = "";
} // end-constructor

// --------------------------------------------------------------------------

/**
  * 
  * @param record org.jSyncManager.API.Protocol.Util.DLPRecord
  */

public MemoRecord(DLPRecord record) {
   this.recordID=record.getRecordID();
   this.index=record.getIndex();
   this.recordSize=record.getRecordSize();
   this.attributes=record.getAttributes();
   this.category=record.getCategory();
   this.data=record.getData();
   parseFields();
} // end-constructor

// ==========================================================================

protected synchronized void generateData() {
   data = new byte[memoText.length() + 1];
   byte abyte0[] = memoText.getBytes();
   for(int i = 0; i < abyte0.length; i++) data[i] = abyte0[i];
   data[data.length] = 0;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return byte[]
 */
public byte[] getData() {
   generateData();
   return data;
} // end-method

// --------------------------------------------------------------------------

public String getMemoText() {
   return memoText;
} // end-method

// --------------------------------------------------------------------------

protected void parseFields() {
   memoText = StringManipulator.strip(new String(data));
} // end-method

// --------------------------------------------------------------------------

public void setMemoText(String s) {
   memoText = s;
} // end-method

// --------------------------------------------------------------------------

/**
 * 
 * @return java.lang.String
 */
public String toString() {
   if (checkAttribute(DLPRecord.DELETED)) return rb.getString("Deleted")+"\n";
   else return getMemoText()+(getMemoText().endsWith("\n")?"":"\n");
} // end-method

// ==========================================================================

} // end-class
