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
// $Id: DLPRecordXML.java,v 1.6 2003/03/20 20:39:10 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.Calendar;
import java.util.List;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

// ==========================================================================

/**
 * This is a scanner of the AddressDB JDOM tree.
 *
 * @see JSXMLDocument
 * @see JSXMLElement
 *
 */
public class DLPRecordXML extends org.jSyncManager.API.Protocol.Util.JSXMLDocument {
    /** JSXMLElement document */
    public static String XMLNAME = "DLPRecordXML";
    public static String RECORDNAME = "jSyncManagerDLPRecord";
    DLPRecord record = null;
    
    // ==========================================================================
    
    /** Create new AddressDBScanner with JSXMLElement. */
    public DLPRecordXML() {
        super(XMLNAME);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new AddressDBScanner with JSXMLElement. */
    public DLPRecordXML(String name) {
        super(name);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new AddressDBScanner with JSXMLElement. */
    public DLPRecordXML(DLPRecord rec) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        this.record = rec;
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new AddressDBScanner with JSXMLElement. */
    public DLPRecordXML(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        super(inputfile);
        readDocument(inputfile);
    } // end-constructor
    
    // ==========================================================================
    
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
    
    /** Scan through JSXMLElement document. */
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
