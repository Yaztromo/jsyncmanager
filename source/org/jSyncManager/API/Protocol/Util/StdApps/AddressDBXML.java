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
// $Id: AddressRecord.java,v 1.10 2002/12/21 19:07:20 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import org.jSyncManager.API.Protocol.Util.DLPRecordXML;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

import org.w3c.dom.*;

/**
 * This is a scanner of the AddressDB DOM tree.
 *
 * @see org.w3c.dom.Document
 * @see org.w3c.dom.Element
 * @see org.w3c.dom.NamedNodeMap
 *
 */
public class AddressDBXML extends DLPRecordXML {
    /** org.w3c.dom.Document document */
    public static String XMLNAME = "jSyncManagerAddressDB";
    AddressRecord record = null;
    private static int phone_title_ctr = 0;
    private static int phone_ctr = 0;
    private static int custom_ctr = 0;
    
    /** Create new AddressDBScanner with org.w3c.dom.Document. */
    public AddressDBXML() throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        super();
        DOMImplementation domimpl = getBuilder().getDOMImplementation();
        DocumentType doctype = domimpl.createDocumentType(XMLNAME, XMLNAME+".dtd", null);
        setDocument(domimpl.createDocument(null, XMLNAME, doctype));
    }
    
    /** Create new AddressDBScanner with org.w3c.dom.Document. */
    public AddressDBXML(AddressRecord rec) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        this.record = rec;
    }
    
    /** Create new AddressDBScanner with org.w3c.dom.Document. */
    public AddressDBXML(org.w3c.dom.Document document) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        setDocument(document);
    }
    
    /** Create new AddressDBScanner with org.w3c.dom.Document. */
    public AddressDBXML(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        super(inputfile);
        readDocument(inputfile);
    }
    
    public AddressRecord insertRecord(AddressRecord rec) {
        Element elem = getDocument().getDocumentElement();
        Element tmpelem = null;

        this.record = rec;

        tmpelem = createElem("jSyncManagerAddressRecord", elem);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);
        
        if (record.checkFlags(AddressRecord.ADDRESS_FLAG)) {
            createElem("address", tmpelem, record.getAddress());
        }
        if (record.checkFlags(AddressRecord.CITY_FLAG)) {
            createElem("city", tmpelem, record.getCity());
        }
        if (record.checkFlags(AddressRecord.COMPANY_FLAG)) {
            createElem("company", tmpelem, record.getCompany());
        }
        if (record.checkFlags(AddressRecord.COUNTRY_FLAG)) {
            createElem("country", tmpelem, record.getCountry());
        }

        if (record.checkFlags(AddressRecord.CUSTOM1_FLAG)) {
            createElem("customfield", tmpelem, record.getCustomField(0));
        }

        if (record.checkFlags(AddressRecord.CUSTOM2_FLAG)) {
            createElem("customfield", tmpelem, record.getCustomField(1));
        }

        if (record.checkFlags(AddressRecord.CUSTOM3_FLAG)) {
            createElem("customfield", tmpelem, record.getCustomField(2));
        }

        if (record.checkFlags(AddressRecord.CUSTOM4_FLAG)) {
            createElem("customfield", tmpelem, record.getCustomField(3));
        }

        createElem("displayforlist", tmpelem, record.getDisplayForList());

        if (record.checkFlags(AddressRecord.GIVENNAME_FLAG)) {
            createElem("givenname", tmpelem, record.getGivenName());
        }

        if (record.checkFlags(AddressRecord.NOTE_FLAG)) {
            createElem("note", tmpelem, record.getNote());
        }

        if (record.checkFlags(AddressRecord.PHONE1_FLAG)) {
            createElem("phone", tmpelem, record.getPhones(0));
        }
        
        if (record.checkFlags(AddressRecord.PHONE2_FLAG)) {
            createElem("phone", tmpelem, record.getPhones(1));
        }
        
        if (record.checkFlags(AddressRecord.PHONE3_FLAG)) {
            createElem("phone", tmpelem, record.getPhones(2));
        }
        
        if (record.checkFlags(AddressRecord.PHONE4_FLAG)) {
            createElem("phone", tmpelem, record.getPhones(3));
        }
        
        if (record.checkFlags(AddressRecord.PHONE5_FLAG)) {
            createElem("phone", tmpelem, record.getPhones(4));
        }
        
        for (int i = 0; i < AddressRecord.MAX_PHONES; i++) {
            createElem("phoneField", tmpelem, record.getPhoneField(i));
        }

        if (record.checkFlags(AddressRecord.POSTALCODE_FLAG)) {
            createElem("postal", tmpelem, record.getPostalCode());
        }
        if (record.checkFlags(AddressRecord.PROVINCE_FLAG)) {
            createElem("province", tmpelem, record.getProvince());
        }
        if (record.checkFlags(AddressRecord.SURNAME_FLAG)) {
            createElem("surname", tmpelem, record.getSurname());
        }
        if (record.checkFlags(AddressRecord.TITLE_FLAG)) {
            createElem("title", tmpelem, record.getTitle());
        }
        return record;
    }
    
    /** Scan through org.w3c.dom.Document document. */
    public void readDocument(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        super.readDocument(inputfile);
        org.w3c.dom.Element element = getDocument().getDocumentElement();
        if ((element != null) && element.getTagName().equals("jSyncManagerAddressDB")) {
            readElement_jSyncManagerAddressDB(element);
        }
    }
    
    /** Scan through org.w3c.dom.Element named jSyncManagerAddressDB. */
    void readElement_jSyncManagerAddressDB(org.w3c.dom.Element element) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException { // <jSyncManagerAddressDB>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("jSyncManagerDLPRecord")) {
                    super.readElement(nodeElement);
                }
                if (nodeElement.getTagName().equals("jSyncManagerAddressRecord")) {
                    readElement_jSyncManagerAddressRecord(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named jSyncManagerAddressRecord. */
    void readElement_jSyncManagerAddressRecord(org.w3c.dom.Element element) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException { // <jSyncManagerAddressRecord>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if  (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (element != null) {
                    if (nodeElement.getTagName().equals("addrrecname")) {
                        readElement_addrrecname(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("title")) {
                        readElement_title(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("company")) {
                        readElement_company(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("address")) {
                        readElement_address(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("phone")) {
                        readElement_phone(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("customfield")) {
                        readElement_customfield(nodeElement);
                    }
                    if (nodeElement.getTagName().equals("displayforlist")) {
                        readElement_displayforlist(nodeElement);
                    }
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named addrrecname. */
    void readElement_addrrecname(org.w3c.dom.Element element) { // <addrrecname>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("surname")) {
                    readElement_surname(nodeElement);
                }
                if (nodeElement.getTagName().equals("givenname")) {
                    readElement_givenname(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named surname. */
    void readElement_surname(org.w3c.dom.Element element) { // <surname>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setSurname(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named givenname. */
    void readElement_givenname(org.w3c.dom.Element element) { // <givenname>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setGivenName(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named title. */
    void readElement_title(org.w3c.dom.Element element) { // <title>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setTitle(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named company. */
    void readElement_company(org.w3c.dom.Element element) { // <company>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setCompany(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named address. */
    void readElement_address(org.w3c.dom.Element element) { // <address>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("street")) {
                    readElement_street(nodeElement);
                }
                if (nodeElement.getTagName().equals("city")) {
                    readElement_city(nodeElement);
                }
                if (nodeElement.getTagName().equals("province")) {
                    readElement_province(nodeElement);
                }
                if (nodeElement.getTagName().equals("postalCode")) {
                    readElement_postalCode(nodeElement);
                }
                if (nodeElement.getTagName().equals("country")) {
                    readElement_country(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named street. */
    void readElement_street(org.w3c.dom.Element element) { // <street>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setAddress(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named city. */
    void readElement_city(org.w3c.dom.Element element) { // <city>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setCity(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named province. */
    void readElement_province(org.w3c.dom.Element element) { // <province>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setProvince(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named postalCode. */
    void readElement_postalCode(org.w3c.dom.Element element) { // <postalCode>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setPostalCode(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named country. */
    void readElement_country(org.w3c.dom.Element element) { // <country>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setCountry(((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named phone. */
    void readElement_phone(org.w3c.dom.Element element) { // <phone>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
                if (nodeElement.getTagName().equals("phonefieldtitle")) {
                    readElement_phonefieldtitle(nodeElement);
                }
                if (nodeElement.getTagName().equals("phonefield")) {
                    readElement_phonefield(nodeElement);
                }
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named phonefieldtitle. */
    void readElement_phonefieldtitle(org.w3c.dom.Element element) { // <phonefieldtitle>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                int field = Integer.parseInt((String)(((org.w3c.dom.Text)node).getData()));
                record.setPhoneField(phone_title_ctr++, field);
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named phonefield. */
    void readElement_phonefield(org.w3c.dom.Element element) { // <phonefield>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setPhone((String)(((org.w3c.dom.Text)node).getData()), phone_ctr++);
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named customfield. */
    void readElement_customfield(org.w3c.dom.Element element) { // <customfield>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setCustomField((String)((org.w3c.dom.Text)node).getData(), custom_ctr++);
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named addressnote. */
    void readElement_addressnote(org.w3c.dom.Element element) { // <addressnote>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                record.setNote((String)((org.w3c.dom.Text)node).getData());
            }
        }
    }
    
    /** Scan through org.w3c.dom.Element named displayforlist. */
    void readElement_displayforlist(org.w3c.dom.Element element) { // <displayforlist>
        // element.getValue();
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            if (node != null && node.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                int display = Integer.parseInt((String)((org.w3c.dom.Text)node).getData());
                record.setDisplayForList(display);
            }
        }
    }
}
