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
// $Id: MailDBXML.java,v 1.1 2003/01/02 06:51:56 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.DLPRecordXML;

import org.w3c.dom.*;

/**
 * This is a scanner of the MailDB DOM tree.
 *
 * @see org.w3c.dom.Document
 * @see org.w3c.dom.Element
 * @see org.w3c.dom.NamedNodeMap
 *
 */
public class MailDBXML extends DLPRecordXML {
    /** org.w3c.dom.Document document */
    public static String XMLNAME = "jSyncManagerMailDB";
    MailRecord record = null;
    
    /** Create new MailDBScanner with org.w3c.dom.Document. */
    public MailDBXML() throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        super();
        DOMImplementation domimpl = getBuilder().getDOMImplementation();
        DocumentType doctype = domimpl.createDocumentType(XMLNAME, XMLNAME+".dtd", null);
        setDocument(domimpl.createDocument(null, XMLNAME, doctype));
    }
    
    /** Create new MailDBScanner with org.w3c.dom.Document. */
    public MailDBXML(MailRecord rec) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        this.record = rec;
    }
    
    /** Create new MailDBScanner with org.w3c.dom.Document. */
    public MailDBXML(org.w3c.dom.Document document) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        setDocument(document);
    }
    
    /** Create new MailDBScanner with org.w3c.dom.Document. */
    public MailDBXML(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        super(inputfile);
        readDocument(inputfile);
    }
    
    public MailRecord insertRecord(MailRecord rec) {
        Element elem = getDocument().getDocumentElement();
        Element tmpelem = null;

        this.record = rec;

        tmpelem = createElem("jSyncManagerMailRecord", elem);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);

        return record;
    }
    
    /** Scan through org.w3c.dom.Document document. */
    public void readDocument(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        super.readDocument(inputfile);
        org.w3c.dom.Element element = getDocument().getDocumentElement();
        if ((element != null) && element.getTagName().equals("jSyncManagerMailDB")) {
            readElement_jSyncManagerMailDB(element);
        }
    }
    
    /** Scan through org.w3c.dom.Element named jSyncManagerMailDB. */
    void readElement_jSyncManagerMailDB(org.w3c.dom.Element element) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException { // <jSyncManagerMailDB>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("jSyncManagerDLPRecord")) {
                    super.readElement(nodeElement);
                }
                if (nodeElement.getTagName().equals("jSyncManagerMailRecord")) {
                    readElement_jSyncManagerMailRecord(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named jSyncManagerMailRecord. */
    void readElement_jSyncManagerMailRecord(org.w3c.dom.Element element) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException { // <jSyncManagerMailRecord>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if  (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (element != null) {
//                    if (nodeElement.getTagName().equals("memotext")) {
//                        record.setMailText(readStringElement(nodeElement));
//                    }
                }
            }
        }
    }
}
