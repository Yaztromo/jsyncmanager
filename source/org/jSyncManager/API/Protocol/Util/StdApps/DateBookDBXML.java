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
// $Id: DateBookRecord.java,v 1.10 2002/12/21 19:07:20 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import java.util.Calendar;
import org.jSyncManager.API.Protocol.Util.DLPRecordXML;

import org.w3c.dom.*;

/**
 * This is a scanner of the DateBookDB DOM tree.
 *
 * @see org.w3c.dom.Document
 * @see org.w3c.dom.Element
 * @see org.w3c.dom.NamedNodeMap
 *
 */
public class DateBookDBXML extends DLPRecordXML {
    /** org.w3c.dom.Document document */
    public static String XMLNAME = "jSyncManagerDateBookDB";
    DateBookRecord record = null;
    
    /** Create new DateBookDBScanner with org.w3c.dom.Document. */
    public DateBookDBXML() throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        super();
        DOMImplementation domimpl = getBuilder().getDOMImplementation();
        DocumentType doctype = domimpl.createDocumentType(XMLNAME, XMLNAME+".dtd", null);
        setDocument(domimpl.createDocument(null, XMLNAME, doctype));
    }
    
    /** Create new DateBookDBScanner with org.w3c.dom.Document. */
    public DateBookDBXML(DateBookRecord rec) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        this.record = rec;
    }
    
    /** Create new DateBookDBScanner with org.w3c.dom.Document. */
    public DateBookDBXML(org.w3c.dom.Document document) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        setDocument(document);
    }
    
    /** Create new DateBookDBScanner with org.w3c.dom.Document. */
    public DateBookDBXML(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        super(inputfile);
        readDocument(inputfile);
    }
    
    public DateBookRecord insertRecord(DateBookRecord rec) {
        Element elem = getDocument().getDocumentElement();
        Element tmpelem = null;

        this.record = rec;

        tmpelem = createElem("jSyncManagerDateBookRecord", elem);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);

        if (record.getNote() != null && record.getNote().length() != 0) {
            createElem("note", tmpelem, record.getNote());
        }
        if (record.getDescription() != null && record.getDescription().length() != 0) {
            createElem("description", tmpelem, record.getDescription());
        }

        DateBookRecordEntry tmp = record.getFirstEntry();
        if (record.getFirstEntry() != null) {
            createElem(tmpelem,  record.getFirstEntry());
        }

        return record;
    }

    public Element createElem(Element tmpelem, DateBookRecordEntry rec) {
        // Create datebookrecordentry XML element
        Element entryElem = createElem("jSyncManagerDateBookRecordEntry", tmpelem);
        createElem("startTime", entryElem, record.getFirstEntry().getStartTime());
        createElem("endTime", entryElem, record.getFirstEntry().getEndTime());
        if (rec.hasAlarmSet()) {
            createElem("alarmUnitType", entryElem, rec.getAlarmUnitType());
            createElem("alarmAdvance", entryElem, rec.getAlarmAdvance());
        }
        createElem("apptflags", entryElem, rec.getApptFlags());
        if (rec.hasExceptionList()) {
            for (int i = 0; i < rec.getExceptionEntryCount(); i++) {
                createElem("exceptionEntry", entryElem, rec.getExceptionEntry(i));
            }
        }
        if (rec.isRepeating()) {
            createElem("repeatType", entryElem, rec.getRepeatType());
            createElem("repeatEndDate", entryElem, rec.getRepeatEndDate());
            createElem("repeatFrequency", entryElem, rec.getRepeatFrequency());
            createElem("repeatOn", entryElem, rec.getRepeatOn());
            createElem("repeatStartOfWeek", entryElem, rec.getRepeatStartOfWeek());
        }
        return entryElem;
    }

    /** Scan through org.w3c.dom.Document document. */
    public void readDocument(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        super.readDocument(inputfile);
        org.w3c.dom.Element element = getDocument().getDocumentElement();
        if ((element != null) && element.getTagName().equals("jSyncManagerDateBookDB")) {
            readElement_jSyncManagerDateBookDB(element);
        }
    }
    
    /** Scan through org.w3c.dom.Element named jSyncManagerDateBookDB. */
    void readElement_jSyncManagerDateBookDB(org.w3c.dom.Element element) throws org.xml.sax.SAXException { // <jSyncManagerDateBookDB>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (element.getTagName().equals("jSyncManagerDLPRecord")) {
                    super.readElement(element);
                }
                if (nodeElement.getTagName().equals("jSyncManagerDatebookRecord")) {
                    readElement_jSyncManagerDatebookRecord(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named jSyncManagerDatebookRecord. */
    void readElement_jSyncManagerDatebookRecord(org.w3c.dom.Element element) { // <jSyncManagerDatebookRecord>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("jSyncManagerDateBookRecordEntry")) {
                    readElement_jSyncManagerDateBookRecordEntry(nodeElement);
                }
                if (nodeElement.getTagName().equals("note")) {
                    readElement_note(nodeElement);
                }
                if (nodeElement.getTagName().equals("description")) {
                    readElement_description(nodeElement);
                }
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
    
    /** Scan through org.w3c.dom.Element named jSyncManagerDateBookRecordEntry. */
    void readElement_jSyncManagerDateBookRecordEntry(org.w3c.dom.Element element) { // <jSyncManagerDateBookRecordEntry>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("startTime")) {
                    readElement_start(nodeElement);
                }
                if (nodeElement.getTagName().equals("endTime")) {
                    readElement_end(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named start. */
    void readElement_start(org.w3c.dom.Element element) { // <start>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("Date")) {
                    readElement_Date(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named end. */
    void readElement_end(org.w3c.dom.Element element) { // <end>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("Date")) {
                    readElement_Date(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named alarm. */
    void readElement_alarm(org.w3c.dom.Element element) { // <alarm>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("Date")) {
                    readElement_Date(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named Date. */
    void readElement_Date(org.w3c.dom.Element element) { // <Date>
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    // ((org.w3c.dom.CDATASection)node).getData();
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    if (nodeElement.getTagName().equals("month")) {
                        readElement_month(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("dayofmonth")) {
                        readElement_dayofmonth(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("year")) {
                        readElement_year(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("hour")) {
                        readElement_hour(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("minute")) {
                        readElement_minute(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("second")) {
                        readElement_second(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("timezone")) {
                        readElement_timezone(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("dst")) {
                        readElement_dst(nodeElement);
                    }
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    // ((org.w3c.dom.ProcessingInstruction)node).getTarget();
                    // ((org.w3c.dom.ProcessingInstruction)node).getData();
                    break;
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named month. */
    void readElement_month(org.w3c.dom.Element element) { // <month>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    // ((org.w3c.dom.CDATASection)node).getData();
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    // ((org.w3c.dom.ProcessingInstruction)node).getTarget();
                    // ((org.w3c.dom.ProcessingInstruction)node).getData();
                    break;
                case org.w3c.dom.Node.TEXT_NODE:
                    // ((org.w3c.dom.Text)node).getData();
                    break;
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named dayofmonth. */
    void readElement_dayofmonth(org.w3c.dom.Element element) { // <dayofmonth>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    // ((org.w3c.dom.CDATASection)node).getData();
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    // ((org.w3c.dom.ProcessingInstruction)node).getTarget();
                    // ((org.w3c.dom.ProcessingInstruction)node).getData();
                    break;
                case org.w3c.dom.Node.TEXT_NODE:
                    // ((org.w3c.dom.Text)node).getData();
                    break;
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named year. */
    void readElement_year(org.w3c.dom.Element element) { // <year>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    // ((org.w3c.dom.CDATASection)node).getData();
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    // ((org.w3c.dom.ProcessingInstruction)node).getTarget();
                    // ((org.w3c.dom.ProcessingInstruction)node).getData();
                    break;
                case org.w3c.dom.Node.TEXT_NODE:
                    // ((org.w3c.dom.Text)node).getData();
                    break;
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named hour. */
    void readElement_hour(org.w3c.dom.Element element) { // <hour>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    // ((org.w3c.dom.CDATASection)node).getData();
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    // ((org.w3c.dom.ProcessingInstruction)node).getTarget();
                    // ((org.w3c.dom.ProcessingInstruction)node).getData();
                    break;
                case org.w3c.dom.Node.TEXT_NODE:
                    // ((org.w3c.dom.Text)node).getData();
                    break;
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named minute. */
    void readElement_minute(org.w3c.dom.Element element) { // <minute>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    // ((org.w3c.dom.CDATASection)node).getData();
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    // ((org.w3c.dom.ProcessingInstruction)node).getTarget();
                    // ((org.w3c.dom.ProcessingInstruction)node).getData();
                    break;
                case org.w3c.dom.Node.TEXT_NODE:
                    // ((org.w3c.dom.Text)node).getData();
                    break;
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named second. */
    void readElement_second(org.w3c.dom.Element element) { // <second>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    // ((org.w3c.dom.CDATASection)node).getData();
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    // ((org.w3c.dom.ProcessingInstruction)node).getTarget();
                    // ((org.w3c.dom.ProcessingInstruction)node).getData();
                    break;
                case org.w3c.dom.Node.TEXT_NODE:
                    // ((org.w3c.dom.Text)node).getData();
                    break;
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named timezone. */
    void readElement_timezone(org.w3c.dom.Element element) { // <timezone>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    // ((org.w3c.dom.CDATASection)node).getData();
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    // ((org.w3c.dom.ProcessingInstruction)node).getTarget();
                    // ((org.w3c.dom.ProcessingInstruction)node).getData();
                    break;
                case org.w3c.dom.Node.TEXT_NODE:
                    // ((org.w3c.dom.Text)node).getData();
                    break;
            }
        }
    }

    /** Scan through org.w3c.dom.Element named dst. */
    void readElement_dst(org.w3c.dom.Element element) { // <month>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    // ((org.w3c.dom.CDATASection)node).getData();
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    // ((org.w3c.dom.ProcessingInstruction)node).getTarget();
                    // ((org.w3c.dom.ProcessingInstruction)node).getData();
                    break;
                case org.w3c.dom.Node.TEXT_NODE:
                    // ((org.w3c.dom.Text)node).getData();
                    org.w3c.dom.Text textnode = (org.w3c.dom.Text)node;
                    break;
            }
        }
    }
}
