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
// $Id: MailRecord.java,v 1.3 2002/12/16 01:56:40 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;


import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;

/** INCOMPLETE.  NOT READY FOR USE.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/16 01:56:40 $.
  * @version $Revision: 1.3 $
  */

public class MailRecord extends DLPRecord implements DLP_XMLDTD_Interface {

/**
 * This method was created in VisualAge.
 */
public MailRecord() {

}
/**
 * This method was created in VisualAge.
 * @param record org.jSyncManager.API.Protocol.Util.DLPRecord
 */

public MailRecord(DLPRecord record) {
	this.recordID=record.getRecordID();
	this.index=record.getIndex();
	this.recordSize=record.getRecordSize();
	this.attributes=record.getAttributes();
	this.category=record.getCategory();
	this.data=record.getData();
	parseFields();
}
/**
 * This method was created in VisualAge.
 */
private void generateData() {
}
/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
}
/**
 * This method was created in VisualAge.
 */
private void parseFields() {
}
public StringBuffer getDTD(int indent, boolean needHeader) {
	// Not implemented yet
	return null;
}

/** Get XML String to create XML file from fields in class
 * @return XML code String
 */
public StringBuffer getXML() {
	StringBuffer xmlstr = new StringBuffer();
	
	xmlstr.append(getXML(true));
	
	return xmlstr;
}

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXML(boolean headerNeeded) {
	StringBuffer xmlstr = new StringBuffer();
	
    if (headerNeeded)
    {
        xmlstr.append(getDTD(0, true));
        xmlstr.append("<jSyncManagerMailDB>\n");
    }
	xmlstr.append(getXML(1));
	
	return xmlstr;
}

public StringBuffer getXMLTrailer() {
    return new StringBuffer("</jSyncManagerMailDB>\n");
}

// --------------------------------------------------------------------------

public StringBuffer getXML(int indent) {
	// Not implemented yet
	return null;
}
}
