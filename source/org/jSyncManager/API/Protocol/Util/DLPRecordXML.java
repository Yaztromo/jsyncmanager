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
// $Id: DLPRecordXML.java,v 1.9 2003/05/02 17:37:58 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.Calendar;
import java.util.List;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

// ==========================================================================

/**
 * A container for the XML representation of the DLPRecord.
 *
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDocument
 * @see org.jSyncManager.API.Protocol.Util.JSXMLElement
 * @see org.jSyncManager.API.Protocol.Util.DLPRecord
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/05/02 17:37:58 $.
 * @version $Revision: 1.9 $
 */
public class DLPRecordXML extends org.jSyncManager.API.Protocol.Util.JSXMLDocument {
   /** JSXMLElement document */
   public static String XMLNAME = "DLPRecordXML";
   public static String RECORDNAME = "jSyncManagerDLPRecord";
   DLPRecord record = null;
    
// ==========================================================================
    
/** Create new DLPRecordXML with default name. */
public DLPRecordXML() {
   super(XMLNAME);
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Create new DLPRecordXML with given name.
 * @param name String to be used as DLPRecordXML element name.
 */
public DLPRecordXML(String name) {
   super(name);
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Create new DLPRecordXML from given DLPRecord.
 * @param rec DLPRecord to be parsed into element.
 * @exception javax.xml.parsers.ParserConfigurationException
 * @exception org.xml.sax.SAXException
 */
public DLPRecordXML(DLPRecord rec) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
   this.record = rec;
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Create new DLPRecordXML from given InputStreamReader stream input.
 * @param inputfile InputStreamReader stream to be parsed into element.
 * @exception org.jdom.JDOMException
 * @exception java.io.IOException
 */
public DLPRecordXML(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
   super(inputfile);
   readDocument(inputfile);
} // end-constructor
    
// ==========================================================================

/* Insert DLPRecord contents into parent element.
 * @param rec DLPRecord to be inserted.
 * @param elem JSXMLElement parent of inserted element.
 */
public void insertRecord(DLPRecord rec, JSXMLElement elem) {
   record = rec;
        
   JSXMLElement tmpelem = new JSXMLElement(RECORDNAME);
        
   tmpelem.addContent(new JSXMLElement("recordID", record.getRecordID()));
   tmpelem.addContent(new JSXMLElement("index", record.getIndex()));
   tmpelem.addContent(new JSXMLElement("recordSize", record.getRecordSize()));
   tmpelem.addContent(new JSXMLElement("attributes", record.getAttributes()));
   tmpelem.addContent(new JSXMLElement("category", record.getCategory()));
        
   elem.addContent(tmpelem);
} // end-method
    
// --------------------------------------------------------------------------
    
/** Retrieve the DTD for the current element.
 * @return String DTD statement.
 */
public String getDTD() {
   String dtd = "<!ELEMENT " + XMLNAME + " (" + RECORDNAME + "*)>\n";
   dtd += "\t<!ELEMENT " + RECORDNAME + " (recordID, index, recordSize, attributes, category)>\n";
   dtd += "\t\t<!ELEMENT recordID (#PCDATA)>\n";
   dtd += "\t\t<!ELEMENT index (#PCDATA)>\n";
   dtd += "\t\t<!ELEMENT recordSize (#PCDATA)>\n";
   dtd += "\t\t<!ELEMENT attributes (#PCDATA)>\n";
   dtd += "\t\t<!ELEMENT category (#PCDATA)>\n";
        
   return dtd;
}

// --------------------------------------------------------------------------
    
/** Read document from an JSXMLElement  and parse.
 * @param elem JSXMLElement to parse document from.
 * @exception IOException
 */
public void readDocument(JSXMLElement elem) throws IOException{
   if ((elem != null) && elem.getName().equals(RECORDNAME)) {
      List nodes = elem.getChildren();
      for (int i = 0; i < nodes.size(); i++) {
         JSXMLElement node = (JSXMLElement)nodes.get(i);
         if (node != null && node.getName().equals("recordID")) {
            record.setRecordID(node.readIntElement());
         }
         else if (node != null && node.getName().equals("index")) {
            record.setIndex(node.readCharElement());
         }
         else if (node != null && node.getName().equals("recordSize")) {
            record.setRecordSize(node.readCharElement());
         }
         else if (node != null && node.getName().equals("attributes")) {
            record.setAttributes(node.readByteElement());
         }
         else if (node != null && node.getName().equals("category")) {
            record.setCategory(node.readByteElement());
         }
      }
   }
} // end-method

// ==========================================================================

} // end-class
