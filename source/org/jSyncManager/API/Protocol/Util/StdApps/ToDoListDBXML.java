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
// $Id: ToDoListDBXML.java,v 1.2 2003/01/02 06:53:19 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.DLPRecordXML;

import org.w3c.dom.*;

/**
 * This is a scanner of the ToDoListDB DOM tree.
 *
 * @see org.w3c.dom.Document
 * @see org.w3c.dom.Element
 * @see org.w3c.dom.NamedNodeMap
 *
 */
public class ToDoListDBXML extends DLPRecordXML {
    /** org.w3c.dom.Document document */
    public static String XMLNAME = "jSyncManagerToDoListDB";
    ToDoListRecord record = null;
    
    /** Create new ToDoListDBScanner with org.w3c.dom.Document. */
    public ToDoListDBXML() throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        super();
        DOMImplementation domimpl = getBuilder().getDOMImplementation();
        DocumentType doctype = domimpl.createDocumentType(XMLNAME, XMLNAME+".dtd", null);
        setDocument(domimpl.createDocument(null, XMLNAME, doctype));
    }
    
    /** Create new ToDoListDBScanner with org.w3c.dom.Document. */
    public ToDoListDBXML(ToDoListRecord rec) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        this.record = rec;
    }
    
    /** Create new ToDoListDBScanner with org.w3c.dom.Document. */
    public ToDoListDBXML(org.w3c.dom.Document document) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        setDocument(document);
    }
    
    /** Create new ToDoListDBScanner with org.w3c.dom.Document. */
    public ToDoListDBXML(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        super(inputfile);
        readDocument(inputfile);
    }
    
    public ToDoListRecord insertRecord(ToDoListRecord rec) {
        Element elem = getDocument().getDocumentElement();
        Element tmpelem = null;

        this.record = rec;

        tmpelem = createElem("jSyncManagerToDoListRecord", elem);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);

        if (record.hasDueDate()) {
            createElem("duedate", tmpelem, record.getDueDate());
        }
        if (record.getNote()!=null && record.getNote().length()!=0) {
            createElem("description", tmpelem, record.getDescription());
        }
        createElem("priority", tmpelem, record.getPriority());
        if (record.getNote()!=null && record.getNote().length()!=0) {
            createElem("note", tmpelem, record.getNote());
        }
        return record;
    }
    
    /** Scan through org.w3c.dom.Document document. */
    public void readDocument(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        super.readDocument(inputfile);
        org.w3c.dom.Element element = getDocument().getDocumentElement();
        if ((element != null) && element.getTagName().equals("jSyncManagerToDoListDB")) {
            readElement_jSyncManagerToDoListDB(element);
        }
    }
    
    /** Scan through org.w3c.dom.Element named jSyncManagerToDoListDB. */
    void readElement_jSyncManagerToDoListDB(org.w3c.dom.Element element) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException { // <jSyncManagerToDoListDB>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("jSyncManagerDLPRecord")) {
                    super.readElement(nodeElement);
                }
                if (nodeElement.getTagName().equals("jSyncManagerToDoListRecord")) {
                    readElement_jSyncManagerToDoListRecord(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named jSyncManagerToDoListRecord. */
    void readElement_jSyncManagerToDoListRecord(org.w3c.dom.Element element) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException { // <jSyncManagerToDoListRecord>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if  (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (element != null) {
                    if (nodeElement.getTagName().equals("descriptione")) {
                        readElement_description(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("priority")) {
                        readElement_priority(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("note")) {
                        readElement_note(nodeElement);
                    }
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named description. */
    void readElement_description(org.w3c.dom.Element element) { // <description>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setDescription(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named priority. */
    void readElement_priority(org.w3c.dom.Element element) { // <priority>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                byte text[] = ((org.w3c.dom.Text)node).getData().getBytes();
                record.setPriority((char)text[0]);
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named note. */
    void readElement_note(org.w3c.dom.Element element) { // <note>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setNote(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
}
