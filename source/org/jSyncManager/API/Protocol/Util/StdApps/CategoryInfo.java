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
// $Id: CategoryInfo.java,v 1.1.1.1 2002/11/27 17:28:14 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLP_XMLDTD_Interface;

/**
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:14 $.
  * @version $Revision: 1.1.1.1 $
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
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return DTD code String
 */
public String getDTD(int indent, boolean needHeader) {
	String xmlstr = new String();
	
	//Set up the DTD code embedded in the XML output
	if (needHeader) {
		xmlstr = getIndent(indent) + "<!DOCTYPE jSyncManager" + this.getClass().getName() + "[\n" + 
				getIndent(indent + 1) + "<!ELEMENT jSyncManager" + this.getClass().getName();
	}
	xmlstr += " (categoryname, categoryid, modifiedflag)>\n";
	
	xmlstr += getIndent(indent + 1) + "<!ELEMENT categoryname (#PCDATA)>\n" + 
			getIndent(indent + 2) + "<!ATTLIST MAX_CATEGORIES #REQUIRED>\n" + 
			getIndent(indent + 2) + "<!ATTLIST MAX_NAME_LENGTH #REQUIRED>\n" + 
			getIndent(indent + 1) + "<!ELEMENT categoryid (#PCDATA)>\n" + 
			getIndent(indent + 1) + "<!ELEMENT modifiedflag (#PCDATA)>\n";
	
	if (needHeader) {
		xmlstr += getIndent(indent) + "]>\n";
	}
	
	return xmlstr;
}

/** Get XML String to create XML file from fields in class
 * @param needHeader Whether the DOCTYPE header needs to be generated. If a standalone call to
 * getXML(), then no, if called from another class, yes
 * @return XML code String
 */
public String getXML(int indent) {
	String xmlstr = new String();

	xmlstr += getIndent(indent) + "<jSyncManager"+this.getClass().getName();
	xmlstr += " MAX_CATEGORIES=" + MAX_CATEGORIES;
	xmlstr += " MAX_NAME_LENGTH=" + MAX_NAME_LENGTH + ">\n";
	xmlstr += getIndent(indent + 1) + "<categoryname>" + getCategoryName() + "</categoryname>\n";
	xmlstr += getIndent(indent + 1) + "<categoryID>" + getCategoryID() + "</categoryID>\n";
	xmlstr += getIndent(indent + 1) + "<modifiedflag>" + getModifiedFlag() + "</modifiedflag>\n";
	xmlstr += getIndent(indent) + "</jSyncManager"+this.getClass().getName() + ">\n";
	
	return xmlstr;
}

protected static String getIndent(int newlevel) {
	String tmpstr = new String();

	for (int ind = 0; ind < newlevel; ind++) {
		tmpstr += "\t";
	}

	return tmpstr;
}
}
