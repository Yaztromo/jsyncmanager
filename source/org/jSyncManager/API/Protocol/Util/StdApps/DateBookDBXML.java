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
// $Id: DateBookDBXML.java,v 1.7 2003/03/20 20:30:32 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import java.util.Calendar;
import java.util.List;
import org.jSyncManager.API.Protocol.Util.DLPRecordXML;

import org.jSyncManager.API.Protocol.Util.JSXMLDocument;
import org.jSyncManager.API.Protocol.Util.JSXMLElement;
import org.jSyncManager.API.Protocol.Util.JSXMLDate;

// ==========================================================================
    
/**
 * This is a scanner of the DateBookDB JDOM tree.
 *
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDocument
 * @see org.jSyncManager.API.Protocol.Util.JSXMLElement
 *
 */
public class DateBookDBXML extends DLPRecordXML {
    public static String XMLNAME = "jSyncManagerDateBookDB";
    public static String RECORDNAME = "jSyncManagerDateBookRecord";
    DateBookRecord record = null;
    DateBookRecordEntry dbentry = null;
    
    // ==========================================================================
    
    /** Create new DateBookDBScanner with JSXMLDocument. */
    public DateBookDBXML() {
        super(XMLNAME);
        setDTD(XMLNAME);
    }
    
    // --------------------------------------------------------------------------
    
    /** Create new DateBookDBScanner with JSXMLDocument. */
    public DateBookDBXML(DateBookRecord rec) {
        this();
        this.record = rec;
    }
    
    // --------------------------------------------------------------------------
    
    /** Create new DateBookDBScanner with JSXMLDocument. */
    public DateBookDBXML(org.jdom.Document document) {
        this();
        setDocument(document);
    }
    
    // --------------------------------------------------------------------------
    
    /** Create new DateBookDBScanner with JSXMLDocument. */
    public DateBookDBXML(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        super(inputfile);
        readDocument(inputfile);
    }
    
    // ==========================================================================
    
    public DateBookRecord insertRecord(DateBookRecord rec) {
        this.record = rec;

        JSXMLElement tmpelem = new JSXMLElement(RECORDNAME);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);

        DateBookRecordEntry tmp = record.getFirstEntry();
        if (record.getFirstEntry() != null) {
            tmpelem.addContent(DBRecordEntry(record.getFirstEntry()));
        }

        if (record.getNote() != null && record.getNote().length() != 0) {
            tmpelem.addContent(new JSXMLElement("note", record.getNote()));
        }
        if (record.getDescription() != null && record.getDescription().length() != 0) {
            tmpelem.addContent(new JSXMLElement("description", record.getDescription()));
        }

        this.getRootElement().addContent(tmpelem);
        
        return record;
    }

    // --------------------------------------------------------------------------
    
    public String getDTD() {
        String dtd = "<!ELEMENT " + XMLNAME + " (" + RECORDNAME + "*)>\n";
        dtd += "\t<!ELEMENT " + RECORDNAME + " (" + super.RECORDNAME + ", ";
        dtd += "jSyncManagerDateBookRecordEntry*, note*, description*)>\n";
        dtd += super.getDTD();
        dtd += "\t\t<!ELEMENT jSyncManagerDateBookRecordEntry ";
        dtd += "(startTime, endTime, apptflags, alarmUnitType*, alarmAdvance*, ";
        dtd += "repeatType*, repeatEndDate*, repeatFrequency*, repeatOn*, ";
        dtd += "repeatStartOfWeek*, exceptionEntryList*)>\n";
        dtd += "\t\t\t<!ELEMENT startTime (JSXMLDate)>\n";
        dtd += "\t\t\t<!ELEMENT endTime (JSXMLDate)>\n";
        dtd += "\t\t\t<!ELEMENT apptflags (#PCDATA)>\n";
        dtd += "\t\t\t<!ELEMENT alarmUnitType (#PCDATA)>\n";
        dtd += "\t\t\t<!ELEMENT alarmAdvance (#PCDATA)>\n";
        dtd += "\t\t\t<!ELEMENT repeatType (#PCDATA)>\n";
        dtd += "\t\t\t<!ELEMENT repeatEndDate (JSXMLDate)>\n";
        dtd += "\t\t\t<!ELEMENT repeatFrequency (#PCDATA)>\n";
        dtd += "\t\t\t<!ELEMENT repeatOn (#PCDATA)>\n";
        dtd += "\t\t\t<!ELEMENT repeatStartOfWeek (#PCDATA)>\n";
        dtd += "\t\t\t<!ELEMENT exceptionEntryList (exceptionEntry+)>\n";
        dtd += "\t\t\t\t<!ELEMENT exceptionEntry (JSXMLDate)>\n";
        dtd += "\t\t<!ELEMENT note (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT description (#PCDATA)>\n";
        dtd += new JSXMLDate().getDTD();
        
        return dtd;
    }

    // --------------------------------------------------------------------------
    
    public JSXMLElement DBRecordEntry(DateBookRecordEntry rec) {
        // Create datebookrecordentry XML element
        JSXMLElement entryElem = new JSXMLElement("jSyncManagerDateBookRecordEntry");
        entryElem.addContent(new JSXMLDate("startTime", record.getFirstEntry().getStartTime()));
        entryElem.addContent(new JSXMLDate("endTime", record.getFirstEntry().getEndTime()));
        entryElem.addContent(new JSXMLElement("apptflags", rec.getApptFlags()));
        if (rec.hasAlarmSet()) {
            entryElem.addContent(new JSXMLElement("alarmUnitType", rec.getAlarmUnitType()));
            entryElem.addContent(new JSXMLElement("alarmAdvance", rec.getAlarmAdvance()));
        }
        if (rec.isRepeating()) {
            entryElem.addContent(new JSXMLElement("repeatType", rec.getRepeatType()));
            entryElem.addContent(new JSXMLDate("repeatEndDate", rec.getRepeatEndDate()));
            entryElem.addContent(new JSXMLElement("repeatFrequency", rec.getRepeatFrequency()));
            entryElem.addContent(new JSXMLElement("repeatOn", rec.getRepeatOn()));
            entryElem.addContent(new JSXMLElement("repeatStartOfWeek", rec.getRepeatStartOfWeek()));
            if (rec.hasExceptionList()) {
                JSXMLElement exclist = new JSXMLElement("exceptionEntryList");
                Calendar entries[] = new Calendar[rec.getExceptionEntryCount()];
                for (int i = 0; i < entries.length; i++) {
                    exclist.addContent(new JSXMLDate("exceptionEntry", rec.getExceptionEntry(i)));
                }
                entryElem.addContent(exclist);
            }
        }
        return entryElem;
    }

    // --------------------------------------------------------------------------
    
    /** Scan through JSXMLDocument document. */
    public void readDocument(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        super.readDocument(inputfile);
        JSXMLElement element = (JSXMLElement)this.getRootElement();
        if ((element != null) && element.getName().equals(XMLNAME)) {
            List nodes = element.getChildren();
            for (int i = 0; i < nodes.size(); i++) {
                JSXMLElement node = (JSXMLElement)nodes.get(i);
                if (node != null) {
                    JSXMLElement nodeElement = (JSXMLElement)node;
                    if (element.getName().equals(super.RECORDNAME)) {
                        super.readDocument(element);
                    }
                    if (nodeElement.getName().equals(RECORDNAME)) {
                        readElement_jSyncManagerDatebookRecord(nodeElement);
                    }
                }
            }
        }
    }
    
    // --------------------------------------------------------------------------
    
    /** Scan through JSXMLElement named jSyncManagerDatebookRecord. */
    void readElement_jSyncManagerDatebookRecord(JSXMLElement element) { // <jSyncManagerDatebookRecord>
        // element.getValue();
        List nodes = element.getChildren();
        for (int i = 0; i < nodes.size(); i++) {
            JSXMLElement node = (JSXMLElement)nodes.get(i);
            if (node != null) {
                JSXMLElement nodeElement = (JSXMLElement)node;
                if (nodeElement.getName().equals("jSyncManagerDateBookRecordEntry")) {
                    readElement_jSyncManagerDateBookRecordEntry(nodeElement);
                }
                if (nodeElement.getName().equals("note")) {
                    record.setNote(node.getText());
                }
                if (nodeElement.getName().equals("description")) {
                    record.setDescription(node.getText());
                }
            }
        }
    }

    // --------------------------------------------------------------------------
    
    /** Scan through JSXMLElement named jSyncManagerDateBookRecordEntry. */
    void readElement_jSyncManagerDateBookRecordEntry(JSXMLElement element) { // <jSyncManagerDateBookRecordEntry>
        // element.getValue();
        dbentry = new DateBookRecordEntry();
        
        List nodes = element.getChildren();
        for (int i = 0; i < nodes.size(); i++) {
            JSXMLElement node = (JSXMLElement)nodes.get(i);
            if (node != null) {
                JSXMLElement nodeElement = (JSXMLElement)node;
                if (nodeElement.getName().equals("startTime")) {
                    dbentry.setStartTime(new JSXMLDate().readElement(nodeElement.getChild("JSXMLDate")));
                }
                if (nodeElement.getName().equals("endTime")) {
                    dbentry.setEndTime(new JSXMLDate().readElement(nodeElement.getChild("JSXMLDate")));
                }
                if (nodeElement.getName().equals("apptflags")) {
                    dbentry.setApptFlags(nodeElement.readByteElement());
                }
                if (dbentry.hasAlarmSet()) {
                    if (nodeElement.getName().equals("alarmunittype")) {
                        dbentry.setAlarmUnitType(nodeElement.readByteElement());
                    }
                    if (nodeElement.getName().equals("alarmadvance")) {
                        dbentry.setAlarmAdvance(nodeElement.readByteElement());
                    }
                }
                if (dbentry.isRepeating()) {
                    if (nodeElement.getName().equals("repeatType")) {
                        dbentry.setRepeatType(nodeElement.readByteElement());
                    }
                    if (nodeElement.getName().equals("repeatEndDate")) {
                        dbentry.setRepeatEndDate(new JSXMLDate().readElement(nodeElement.getChild("JSXMLDate")));
                    }
                    if (nodeElement.getName().equals("repeatFrequency")) {
                        dbentry.setRepeatFrequency(nodeElement.readByteElement());
                    }
                    if (nodeElement.getName().equals("repeatOn")) {
                        dbentry.setRepeatOn(nodeElement.readByteElement());
                    }
                    if (nodeElement.getName().equals("repeatStartOfWeek")) {
                        dbentry.setRepeatStartOfWeek(nodeElement.readByteElement());
                    }
                }
                if (dbentry.hasExceptionList()) {
                    if (nodeElement.getName().equals("exceptionEntryList")) {
                        dbentry.setExceptionList(nodeElement.readBooleanElement());
                    }
                    if (nodeElement.getChildren().size() > 0) {
                        List exclist = nodeElement.getChildren();
                        for (int x = 0; x < exclist.size(); x++) {
                            JSXMLDate tmpdate = (JSXMLDate)exclist.get(x);
                            dbentry.addExceptionEntry(tmpdate.getDate());
                        }
                    }
                }
            }
        }
    }

    // ==========================================================================
}    
