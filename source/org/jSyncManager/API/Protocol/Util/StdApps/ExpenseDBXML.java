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
// $Id: ExpenseDBXML.java,v 1.1 2003/01/02 06:51:33 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.DLPRecordXML;
import org.jSyncManager.API.Protocol.Util.JSXMLDate;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

import org.w3c.dom.*;

/**
 * This is a scanner of the ExpenseDB DOM tree.
 *
 * @see org.w3c.dom.Document
 * @see org.w3c.dom.Element
 * @see org.w3c.dom.NamedNodeMap
 *
 */
public class ExpenseDBXML extends DLPRecordXML {
    /** org.w3c.dom.Document document */
    public static String XMLNAME = "jSyncManagerExpenseDB";
    ExpenseRecord record = null;
    private static int phone_title_ctr = 0;
    private static int phone_ctr = 0;
    private static int custom_ctr = 0;
    
    /** Create new ExpenseDBScanner with org.w3c.dom.Document. */
    public ExpenseDBXML() throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        super();
        DOMImplementation domimpl = getBuilder().getDOMImplementation();
        DocumentType doctype = domimpl.createDocumentType(XMLNAME, XMLNAME+".dtd", null);
        setDocument(domimpl.createDocument(null, XMLNAME, doctype));
    }
    
    /** Create new ExpenseDBScanner with org.w3c.dom.Document. */
    public ExpenseDBXML(ExpenseRecord rec) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        this.record = rec;
    }
    
    /** Create new ExpenseDBScanner with org.w3c.dom.Document. */
    public ExpenseDBXML(org.w3c.dom.Document document) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        setDocument(document);
    }
    
    /** Create new ExpenseDBScanner with org.w3c.dom.Document. */
    public ExpenseDBXML(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        super(inputfile);
        readDocument(inputfile);
    }
    
    public ExpenseRecord insertRecord(ExpenseRecord rec) {
        Element elem = getDocument().getDocumentElement();
        Element tmpelem = null;

        this.record = rec;

        tmpelem = createElem("jSyncManagerExpenseRecord", elem);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);

        createElem("currencytype", tmpelem, record.getCurrencyType());
        createElem("expensedate", tmpelem, record.getExpenseDate());
        createElem("expensetype", tmpelem, record.getExpenseType());
        createElem("paymenttype", tmpelem, record.getPaymentType());
        createElem("expenseamount", tmpelem, record.getExpenseAmountAsFloat());
        createElem("attendees", tmpelem, record.getExpenseAttendees());
        createElem("expensecity", tmpelem, record.getExpenseCity());
        createElem("expensenote", tmpelem, record.getExpenseNote());
        createElem("expensevendor", tmpelem, record.getExpenseVendor());

        return record;
    }
    
    /** Scan through org.w3c.dom.Document document. */
    public void readDocument(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        super.readDocument(inputfile);
        org.w3c.dom.Element element = getDocument().getDocumentElement();
        if ((element != null) && element.getTagName().equals("jSyncManagerExpenseDB")) {
            readElement_jSyncManagerExpenseDB(element);
        }
    }
    
    /** Scan through org.w3c.dom.Element named jSyncManagerExpenseDB. */
    void readElement_jSyncManagerExpenseDB(org.w3c.dom.Element element) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException { // <jSyncManagerExpenseDB>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("jSyncManagerDLPRecord")) {
                    super.readElement(nodeElement);
                }
                if (nodeElement.getTagName().equals("jSyncManagerExpenseRecord")) {
                    readElement_jSyncManagerExpenseRecord(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named jSyncManagerExpenseRecord. */
    void readElement_jSyncManagerExpenseRecord(org.w3c.dom.Element element) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException { // <jSyncManagerExpenseRecord>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if  (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (element != null) {
                    if (nodeElement.getTagName().equals("expensedate")) {
                        JSXMLDate datexml = new JSXMLDate();
                        datexml.readElement(nodeElement);
                        record.setExpenseDate(datexml.getDate());
                    }
                    if (nodeElement.getTagName().equals("expensetype")) {
                        record.setExpenseType(readByteElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("currencytype")) {
                        record.setCurrencyType(readByteElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("paymenttype")) {
                        record.setPaymentType(readByteElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("expenseamount")) {
                        record.setExpenseAmount(readFloatElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("attendees")) {
                        record.setExpenseAttendees(readStringElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("expensecity")) {
                        record.setExpenseCity(readStringElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("expensenote")) {
                        record.setExpenseNote(readStringElement(nodeElement));
                    }
                    if (nodeElement.getTagName().equals("expensevendor")) {
                        record.setExpenseVendor(readStringElement(nodeElement));
                    }
                }
            }
        }
    }
}
