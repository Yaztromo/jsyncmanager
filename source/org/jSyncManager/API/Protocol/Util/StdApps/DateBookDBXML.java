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
// $Id: DateBookDBXML.java,v 1.3 2003/01/26 19:17:10 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import java.util.Calendar;
import org.jSyncManager.API.Protocol.Util.DLPRecordXML;
import org.jSyncManager.API.Protocol.Util.JSXMLDate;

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
    DateBookRecordEntry dbentry = null;
    JSXMLDate dateelem = null;
    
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
        createElem("apptflags", entryElem, rec.getApptFlags());
        if (rec.hasAlarmSet()) {
            createElem("alarmUnitType", entryElem, rec.getAlarmUnitType());
            createElem("alarmAdvance", entryElem, rec.getAlarmAdvance());
        }
        if (rec.isRepeating()) {
            createElem("repeatType", entryElem, rec.getRepeatType());
            createElem("repeatEndDate", entryElem, rec.getRepeatEndDate());
            createElem("repeatFrequency", entryElem, rec.getRepeatFrequency());
            createElem("repeatOn", entryElem, rec.getRepeatOn());
            createElem("repeatStartOfWeek", entryElem, rec.getRepeatStartOfWeek());
            if (rec.hasExceptionList()) {
                Element exclist = createElem("exceptionEntryList", entryElem);
                Calendar entries[] = new Calendar[rec.getExceptionEntryCount()];
                for (int i = 0; i < entries.length; i++) {
                    createElem("exceptionEntry", exclist, rec.getExceptionEntry(i));
                }
            }
        }
        return entryElem;
    }

    /** Scan through org.w3c.dom.Document document. */
    public void readDocument(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        readDocument(inputfile);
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
        dbentry = new DateBookRecordEntry();
        
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("startTime")) {
                    readElement_EntryDate(nodeElement);
                    dbentry.setStartTime(dateelem.getDate());
                }
                if (nodeElement.getTagName().equals("endTime")) {
                    readElement_EntryDate(nodeElement);
                    dbentry.setEndTime(dateelem.getDate());
                }
                if (nodeElement.getTagName().equals("apptflags")) {
                    dbentry.setApptFlags(readByteElement(nodeElement));
                }
                if (dbentry.hasAlarmSet()) {
                    if (nodeElement.getTagName().equals("alarmunittype")) {
                        dbentry.setAlarmUnitType(readByteElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("alarmadvance")) {
                        dbentry.setAlarmAdvance(readByteElement(nodeElement));
                    }
                }
                if (dbentry.isRepeating()) {
                    if (nodeElement.getTagName().equals("repeatType")) {
                        dbentry.setRepeatType(readByteElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("repeatEndDate")) {
                        readElement_EntryDate(nodeElement);
                        dbentry.setRepeatEndDate(dateelem.getDate());
                    }
                    if (nodeElement.getTagName().equals("repeatFrequency")) {
                        dbentry.setRepeatFrequency(readByteElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("repeatOn")) {
                        dbentry.setRepeatOn(readByteElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("repeatStartOfWeek")) {
                        dbentry.setRepeatStartOfWeek(readByteElement(nodeElement));
                    }
                }
                if (dbentry.hasExceptionList()) {
                    if (nodeElement.getTagName().equals("exceptionEntryList")) {
                        dbentry.setExceptionList(readBooleanElement(nodeElement));
                    }
                    readElement_EntryDate(nodeElement);
                    dbentry.addExceptionEntry(dateelem.getDate());
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named start. */
    void readElement_EntryDate(org.w3c.dom.Element element) { // <start>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        try {
            for (int i = 0; i < nodes.getLength(); i++) {
                org.w3c.dom.Node node = nodes.item(i);
                if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                    org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                    if (nodeElement.getTagName().equals("JSXMLDate")) {
                        dateelem = new JSXMLDate();
                        dateelem.readElement(nodeElement);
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
}    
