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
// $Id: MemoRecord.java,v 1.4 2002/12/16 01:56:40 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;
import org.jSyncManager.API.Tools.StringManipulator;

import java.util.*;

// ==========================================================================

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/16 01:56:40 $.
  * @version $Revision: 1.4 $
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
public String getDTD(int indent, boolean needHeader) {
   String xmlstr = new String();
   
   //Set up the DTD code embedded in the XML output
   if (needHeader) {
      xmlstr = "<!DOCTYPE jSyncManagerMemoRecord [\n";
   }
   
   xmlstr += getIndent(indent) + "<!ELEMENT jSyncManagerMemoRecord (memotext)>\n";

   xmlstr += super.getDTD(indent + 1, false);

   xmlstr += getIndent(indent + 1) + "<!ELEMENT memotext (#PCDATA)>\n";
   
   if (needHeader) {
      xmlstr += "]>\n";
   }
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @return XML code String
 */
public String getXML() {
   String xmlstr = new String();
   
   xmlstr += getXML(true);
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public String getXML(boolean headerNeeded) {
   String xmlstr = new String();
   
   if (headerNeeded) {
      xmlstr += getDTD(0, true);
      xmlstr += "<jSyncManagerMemoDB>\n";
   }
   xmlstr += getXML(1);
   if (headerNeeded) {
      xmlstr += "</jSyncManagerMemoDB>\n";
   }
   
   return xmlstr;
} // end-method

// --------------------------------------------------------------------------

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public String getXML(int indent) {
   String xmlstr = new String();
   
   xmlstr += getIndent(indent) + "<jSyncManagerMemoRecord>\n";
   
   xmlstr += super.getXML(indent + 1);

   xmlstr += getIndent(indent + 1) + "<memotext>" + getMemoText() + "</memotext>\n";
   xmlstr += getIndent(indent) + "</jSyncManagerMemoRecord>\n";
   
   return xmlstr;
} // end-method

// ==========================================================================

} // end-class
