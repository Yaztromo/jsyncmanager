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
// $Id: MailRecord.java,v 1.4 2002/12/18 14:25:42 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;


import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;

/** INCOMPLETE.  NOT READY FOR USE.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/18 14:25:42 $.
  * @version $Revision: 1.4 $
  */

public class MailRecord extends DLPRecord implements DLP_XMLDTD_Interface {

/**
 * This method was created in VisualAge.
 */
public MailRecord() {

} //end-method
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
} //end-method
/**
 * This method was created in VisualAge.
 */
private void generateData() {
} //end-method
/**
 * This method was created in VisualAge.
 * @return byte[]
 */
public byte[] getData() {
	generateData();
	return data;
} //end-method
/**
 * This method was created in VisualAge.
 */
private void parseFields() {
} //end-method

public StringBuffer getDTD() {
    return getDTD(0, true);
}
public StringBuffer getDTD(int indent, boolean needHeader) {
	// Not implemented yet
	return null;
} //end-method

/** Get XML String to create XML file from fields in class
 * @return XML code String
 */
public StringBuffer getXML() {
	StringBuffer xmlstr = new StringBuffer();
	
	xmlstr.append(getXML(1));
	
	return xmlstr;
} //end-method

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXMLHeader() {
	StringBuffer xmlstr = new StringBuffer();
	
    xmlstr.append(getDTD());
    xmlstr.append("<jSyncManagerMailDB>\n");
	
	return xmlstr;
} //end-method

public StringBuffer getXMLTrailer() {
    return new StringBuffer("</jSyncManagerMailDB>\n");
} //end-method

// --------------------------------------------------------------------------

public StringBuffer getXML(int indent) {
	// Not implemented yet
	return null;
} //end-method
}
