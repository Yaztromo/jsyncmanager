// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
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
// $Id: MemoRecord.java,v 1.5 2002/12/17 07:11:21 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;
import org.jSyncManager.API.Tools.StringManipulator;

import java.util.*;

// ==========================================================================

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/12/17 07:11:21 $.
  * @version $Revision: 1.5 $
  */

public class MemoRecord extends DLPRecord implements DLP_XMLDTD_Interface {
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

private void generateData() {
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

private void parseFields() {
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

// --------------------------------------------------------------------------

/** Get DTD String to embed in the XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return DTD code String
 */
public StringBuffer getDTD(int indent, boolean needHeader) {
   StringBuffer xmlstr = new StringBuffer();
   
   //Set up the DTD code embedded in the XML output
   if (needHeader) {
      xmlstr.append("<!DOCTYPE jSyncManagerMemoRecord [\n");
   }
   
   xmlstr.append(getIndent(indent)).append("<!ELEMENT jSyncManagerMemoRecord (memotext)>\n");

   xmlstr.append(super.getDTD(indent + 1, false));

   xmlstr.append(getIndent(indent + 1) + "<!ELEMENT memotext (#PCDATA)>\n");
   
   if (needHeader) {
      xmlstr.append("]>\n");
   }
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @return XML code String
 */
public StringBuffer getXML() {
   StringBuffer xmlstr = new StringBuffer();
   
   xmlstr.append(getXML(true));
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXML(boolean headerNeeded) {
   StringBuffer xmlstr = new StringBuffer();
   
   if (headerNeeded) {
      xmlstr.append(getDTD(0, true));
      xmlstr.append("<jSyncManagerMemoDB>\n");
   }
   xmlstr.append(getXML(1));
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

public StringBuffer getXMLTrailer() {
    return new StringBuffer("</jSyncManagerMemoDB>\n");
}

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXML(int indent) {
   StringBuffer xmlstr = new StringBuffer();
   
   xmlstr.append(getIndent(indent) + "<jSyncManagerMemoRecord>\n");
   
   xmlstr.append(super.getXML(indent + 1));

   xmlstr.append(getIndent(indent + 1) + "<memotext>" + getMemoText() + "</memotext>\n");
   xmlstr.append(getIndent(indent) + "</jSyncManagerMemoRecord>\n");
   
   return xmlstr;
} // end-method

// ==========================================================================

} // end-class
