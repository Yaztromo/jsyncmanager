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
// $Id: MailDBXML.java,v 1.3 2003/02/21 06:06:17 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.DLPRecordXML;
import org.jSyncManager.API.Protocol.Util.JSXMLDate;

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
/**
 * Format of a PalmOS mail record
 *
 *        Message Date/time 
 *        (2 bytes for date, one for hours, and one for minutes)
 *        Flags (1 byte)
 *        Subject (optional)
 *        From (optional)
 *        To (optional)
 *        CC (optional)
 *        BCC (optional)
 *        ReplyTo (optional)
 *        SentTo (optional)
 *        Message Body
 *
 */
    public MailRecord insertRecord(MailRecord rec) throws javax.xml.parsers.ParserConfigurationException,org.xml.sax.SAXException {
        Element elem = getDocument().getDocumentElement();
        Element tmpelem = null;

        this.record = rec;

        tmpelem = createElem("jSyncManagerMailRecord", elem);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);

        JSXMLDate dateelem = new JSXMLDate();
        dateelem.insertRecord(record.getTime(), tmpelem);

        createElem("flags", tmpelem, record.getFlags());
        
        if (record.getSubject() != null) {
            createElem("subject", tmpelem, record.getSubject());
        }
        
        if (record.getFrom() != null) {
            createElem("from", tmpelem, record.getFrom());
        }
        
        if (record.getTo() != null) {
            createElem("to", tmpelem, record.getTo());
        }
        
        if (record.getCC() != null) {
            createElem("cc", tmpelem, record.getCC());
        }
        
        if (record.getBCC() != null) {
            createElem("bcc", tmpelem, record.getBCC());
        }
        
        if (record.getReplyTo() != null) {
            createElem("replyto", tmpelem, record.getReplyTo());
        }
        
        if (record.getSentTo() != null) {
            createElem("sentto", tmpelem, record.getSentTo());
        }
        
        createElem("body", tmpelem, record.getMessageBody());
        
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
                    if (nodeElement.getTagName().equals("maildate")) {
                        readElement_Time(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("flags")) {
                        readElement_flags(nodeElement);
                    }                    
                    if (nodeElement.getTagName().equals("subject")) {
                        readElement_subject(nodeElement);
                    }                    
                    if (nodeElement.getTagName().equals("from")) {
                        readElement_from(nodeElement);
                    }                    
                    if (nodeElement.getTagName().equals("to")) {
                        readElement_to(nodeElement);
                    }                    
                    if (nodeElement.getTagName().equals("cc")) {
                        readElement_cc(nodeElement);
                    }                    
                    if (nodeElement.getTagName().equals("bcc")) {
                        readElement_bcc(nodeElement);
                    }                    
                    if (nodeElement.getTagName().equals("replyto")) {
                        readElement_replyto(nodeElement);
                    }                    
                    if (nodeElement.getTagName().equals("sentto")) {
                        readElement_sentto(nodeElement);
                    }                    
                    if (nodeElement.getTagName().equals("message")) {
                        readElement_sentto(nodeElement);
                    }                    
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named time. */
    void readElement_Time(org.w3c.dom.Element element) { // <start>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        try {
            for (int i = 0; i < nodes.getLength(); i++) {
                org.w3c.dom.Node node = nodes.item(i);
                if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    if (nodeElement.getTagName().equals("JSXMLDate")) {
                        JSXMLDate dateelem = new JSXMLDate();
                        dateelem.readElement(nodeElement);
                        record.setTime(dateelem.getDate());
                    }
                }
            }
        }
        catch (javax.xml.parsers.ParserConfigurationException exc) {
            exc.printStackTrace(System.err);
        }
        catch (org.xml.sax.SAXException exc) {
            exc.printStackTrace(System.err);
        }
    }
    /** Scan through org.w3c.dom.Element named flags. */
    void readElement_flags(org.w3c.dom.Element element) { // <description>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setFlags(Byte.parseByte(((org.w3c.dom.Text)node).getData()));
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named subject. */
    void readElement_subject(org.w3c.dom.Element element) { // <description>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setSubject(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named from. */
    void readElement_from(org.w3c.dom.Element element) { // <description>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setFrom(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named to. */
    void readElement_to(org.w3c.dom.Element element) { // <description>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setTo(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named cc. */
    void readElement_cc(org.w3c.dom.Element element) { // <description>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setCC(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named bcc. */
    void readElement_bcc(org.w3c.dom.Element element) { // <description>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setBCC(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named replyto. */
    void readElement_replyto(org.w3c.dom.Element element) { // <description>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setReplyTo(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named sentto. */
    void readElement_sentto(org.w3c.dom.Element element) { // <description>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setSentTo(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named message. */
    void readElement_message(org.w3c.dom.Element element) { // <description>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setMessageBody(((org.w3c.dom.Text)node).getData());
            }
        }
    }
}
