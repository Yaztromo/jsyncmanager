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
// $Id: CategoryInfo.java,v 1.4 2002/12/18 14:25:42 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: dingodave $ on $Date: 2002/12/18 14:25:42 $.
  * @version $Revision: 1.4 $
  */

public class CategoryInfo implements DLP_XMLDTD_Interface {
	private String categoryName;
	private byte categoryID;
	private boolean modifiedFlag;
	public static final byte MAX_CATEGORIES = 16;
	public static final byte MAX_NAME_LENGTH = 16;
public CategoryInfo() {
	modifiedFlag = false;
	categoryName = "";
	categoryID = 0;
}
public byte getCategoryID() {
	return categoryID;
}
public String getCategoryName() {
	return categoryName;
}
public boolean getModifiedFlag() {
	return modifiedFlag;
}
public void setCategoryID(byte byte0) {
	categoryID = byte0;
}
public void setCategoryName(String s) {
	categoryName = s;
}
void setModifiedFlag(boolean flag) {
	modifiedFlag = flag;
}

/** Get DTD String to embed in the XML file from fields in class
 * @return DTD code String
 */
public StringBuffer getDTD() {
    return getDTD(0, true);
}

/** Get DTD String to embed in the XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return DTD code String
 */
public StringBuffer getDTD(int indent, boolean needHeader) {
	StringBuffer xmlstr = new StringBuffer();
	
	//Set up the DTD code embedded in the XML output
	if (needHeader) {
		xmlstr.append(getIndent(indent)).append("<!DOCTYPE jSyncManagerCategoryInfo [\n");
        xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT jSyncManagerCategoryInfo");
	}
	xmlstr.append(" (categoryname, categoryid, modifiedflag)>\n");
	
	xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT categoryname (#PCDATA)>\n");
    xmlstr.append(getIndent(indent + 2)).append("<!ATTLIST MAX_CATEGORIES #REQUIRED>\n");
    xmlstr.append(getIndent(indent + 2)).append("<!ATTLIST MAX_NAME_LENGTH #REQUIRED>\n");
    xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT categoryid (#PCDATA)>\n");
    xmlstr.append(getIndent(indent + 1)).append("<!ELEMENT modifiedflag (#PCDATA)>\n");
	
	if (needHeader) {
		xmlstr.append(getIndent(indent)).append("]>\n");
	}
	
	return xmlstr;
}

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public StringBuffer getXML(int indent) {
	StringBuffer xmlstr = new StringBuffer();

	xmlstr.append(getIndent(indent)).append("<jSyncManagerCategoryInfo");
	xmlstr.append(" MAX_CATEGORIES=").append(MAX_CATEGORIES);
	xmlstr.append(" MAX_NAME_LENGTH=").append(MAX_NAME_LENGTH).append(">\n");
	xmlstr.append(getIndent(indent + 1)).append("<categoryname>").append(getCategoryName()).append("</categoryname>\n");
	xmlstr.append(getIndent(indent + 1)).append("<categoryID>").append(getCategoryID()).append("</categoryID>\n");
	xmlstr.append(getIndent(indent + 1)).append("<modifiedflag>").append(getModifiedFlag()).append("</modifiedflag>\n");
	
	return xmlstr;
}

public StringBuffer getXMLHeader() {
    StringBuffer xmlstr = getDTD();
    xmlstr.append("<jSyncManagerCategoryInfo>\n");
    return xmlstr;
}

public StringBuffer getXMLTrailer() {
	return new StringBuffer("</jSyncManagerCategoryInfo>\n");
}

protected static StringBuffer getIndent(int newlevel) {
	StringBuffer tmpstr = new StringBuffer();

	for (int ind = 0; ind < newlevel; ind++) {
		tmpstr.append("\t");
	}

	return tmpstr;
}
}
