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
// $Id: DLPRecordXML.java,v 1.2 2003/01/02 06:53:19 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.Calendar;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

import org.w3c.dom.*;


// ==========================================================================

/**
 * This is a scanner of the AddressDB DOM tree.
 *
 * @see org.w3c.dom.Document
 * @see org.w3c.dom.Element
 * @see org.w3c.dom.NamedNodeMap
 *
 */
public class DLPRecordXML extends org.jSyncManager.API.Protocol.Util.JSXMLDocument {
    /** org.w3c.dom.Document document */
    public static String XMLNAME = "DLPRecord";
    DLPRecord record = null;

// ==========================================================================

/** Create new AddressDBScanner with org.w3c.dom.Document. */
public DLPRecordXML() throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Create new AddressDBScanner with org.w3c.dom.Document. */
public DLPRecordXML(DLPRecord rec) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
   this.record = rec;
} // end-constructor

// --------------------------------------------------------------------------

/** Create new AddressDBScanner with org.w3c.dom.Document. */
public DLPRecordXML(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
   super(inputfile);
   readDocument(inputfile);
} // end-constructor
    
// ==========================================================================

public void insertRecord(DLPRecord rec, Element elem) {
   Element tmpelem = null;
        
   record = rec;

   tmpelem = createElem("jSyncManagerDLPRecord", elem);
        
   createElem("recordID", tmpelem, record.getRecordID());
   createElem("index", tmpelem, record.getIndex());
   createElem("recordSize", tmpelem, record.getRecordSize());
   createElem("attributes", tmpelem, record.getAttributes());
   createElem("category", tmpelem, record.getCategory());
} // end-method

// --------------------------------------------------------------------------

/** Scan through org.w3c.dom.Document document. */
public void readElement(org.w3c.dom.Element elem) throws org.xml.sax.SAXException {
   if ((elem != null) && elem.getTagName().equals("jSyncManagerDLPRecord")) {
      org.w3c.dom.NodeList nodes = elem.getChildNodes();
      for (int i = 0; i < nodes.getLength(); i++) {
         org.w3c.dom.Node node = nodes.item(i);
         if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
            org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
            if (nodeElement != null && nodeElement.getTagName().equals("recordID")) {
               record.setRecordID(readIntElement(nodeElement));
            }
            if (nodeElement != null && nodeElement.getTagName().equals("index")) {
               record.setIndex(readCharElement(nodeElement));
            }
            if (nodeElement != null && nodeElement.getTagName().equals("recordSize")) {
               record.setRecordSize(readCharElement(nodeElement));
            }
            if (nodeElement != null && nodeElement.getTagName().equals("attributes")) {
               record.setAttributes(readByteElement(nodeElement));
            }
            if (nodeElement != null && nodeElement.getTagName().equals("category")) {
               record.setCategory(readByteElement(nodeElement));
            }
         }
      }
   } else {
      throw( new org.xml.sax.SAXException("Expected jSyncManagerDLPRecord Element, got " + elem.getTagName()));
   }
} // end-method

// ==========================================================================

} // end-class
