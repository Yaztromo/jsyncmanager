// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: AddressDBXML.java,v 3.4 2004/07/14 03:49:49 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import java.util.List;
import org.jSyncManager.API.Protocol.Util.DLPRecordXML;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

import org.jSyncManager.API.Protocol.Util.JSXMLElement;
import org.jSyncManager.API.Protocol.Util.JSXMLDocument;
import org.jdom.*;

// ==========================================================================

/** This is a synchronization JConduit for ax XML document from the AddressDB database.
 * Each element in the record will be a double-quoted String, escaped if necessary.
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDocument
 * @see org.jSyncManager.API.Protocol.Util.JSXMLElement
 * @see org.jSyncManager.API.Protocol.Util.DLPRecordXML
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 03:49:49 $.
 * @version $Revision: 3.4 $
 */
public class AddressDBXML extends DLPRecordXML {
    /** XML Database name. */
    public static String XMLNAME = "jSyncManagerAddressDB";
    /** AddressRecord type name. */
    public static String RECORDNAME = "jSyncManagerAddressRecord";
    AddressRecord record = null;
    
    // ==========================================================================
    
    /** Create new JSXMLDocument with default name and AddressDB DTD entity.
     */
    public AddressDBXML() {
        super(XMLNAME);
        setDTD(XMLNAME);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given AddressRecord.
     * @param rec AddressRecord
     */
    public AddressDBXML(AddressRecord rec) {
        this();
        this.record = rec;
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given JSXMLDocument.
     * @param document The JSXMLDocument to be read and input.
     */
    public AddressDBXML(JSXMLDocument document) {
        setDocument(document);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new AddressDBScanner with InputStreamReader stream input.
     * @param inputfile InputStreamReader
     * @exception JDOMException JDOMException thrown.
     * @exception IOException IOException thrown.
     */
    public AddressDBXML(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        super(inputfile);
        readDocument(inputfile);
    } // end-constructor
    
    // ==========================================================================
    
    /** Insert AddressRecord into XML Document.
     * @param rec AddressRecord input.
     * @return Return the AddressRecord for further processing.
     */
    public AddressRecord insertRecord(AddressRecord rec) {
        this.record = rec;
        
        JSXMLElement tmpelem = new JSXMLElement(RECORDNAME);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);
        
        if (record.checkFlags(AddressRecord.SURNAME_FLAG)) {
            tmpelem.addContent(new JSXMLElement("surname", record.getSurname()));
        }
        if (record.checkFlags(AddressRecord.GIVENNAME_FLAG)) {
            tmpelem.addContent(new JSXMLElement("givenname", record.getGivenName()));
        }
        if (record.checkFlags(AddressRecord.TITLE_FLAG)) {
            tmpelem.addContent(new JSXMLElement("title", record.getTitle()));
        }
        if (record.checkFlags(AddressRecord.COMPANY_FLAG)) {
            tmpelem.addContent(new JSXMLElement("company", record.getCompany()));
        }
        if (record.checkFlags(AddressRecord.ADDRESS_FLAG)) {
            tmpelem.addContent(new JSXMLElement("address", record.getAddress()));
        }
        if (record.checkFlags(AddressRecord.CITY_FLAG)) {
            tmpelem.addContent(new JSXMLElement("city", record.getCity()));
        }
        if (record.checkFlags(AddressRecord.PROVINCE_FLAG)) {
            tmpelem.addContent(new JSXMLElement("province", record.getProvince()));
        }
        if (record.checkFlags(AddressRecord.POSTALCODE_FLAG)) {
            tmpelem.addContent(new JSXMLElement("postalCode", record.getPostalCode()));
        }
        if (record.checkFlags(AddressRecord.COUNTRY_FLAG)) {
            tmpelem.addContent(new JSXMLElement("country", record.getCountry()));
        }
        if (record.checkFlags(AddressRecord.PHONE1_FLAG)) {
            tmpelem.addContent(new JSXMLElement("phone", record.getPhones(0)));
        }
        if (record.checkFlags(AddressRecord.PHONE2_FLAG)) {
            tmpelem.addContent(new JSXMLElement("phone", record.getPhones(1)));
        }
        if (record.checkFlags(AddressRecord.PHONE3_FLAG)) {
            tmpelem.addContent(new JSXMLElement("phone", record.getPhones(2)));
        }
        if (record.checkFlags(AddressRecord.PHONE4_FLAG)) {
            tmpelem.addContent(new JSXMLElement("phone", record.getPhones(3)));
        }
        if (record.checkFlags(AddressRecord.PHONE5_FLAG)) {
            tmpelem.addContent(new JSXMLElement("phone", record.getPhones(4)));
        }
        for (int i = 0; i < AddressRecord.MAX_PHONES; i++) {
            tmpelem.addContent(new JSXMLElement("phoneField", record.getPhoneField(i)));
        }
        if (record.checkFlags(AddressRecord.CUSTOM1_FLAG)) {
            tmpelem.addContent(new JSXMLElement("customfield", record.getCustomField(0)));
        }
        if (record.checkFlags(AddressRecord.CUSTOM2_FLAG)) {
            tmpelem.addContent(new JSXMLElement("customfield", record.getCustomField(1)));
        }
        if (record.checkFlags(AddressRecord.CUSTOM3_FLAG)) {
            tmpelem.addContent(new JSXMLElement("customfield", record.getCustomField(2)));
        }
        if (record.checkFlags(AddressRecord.CUSTOM4_FLAG)) {
            tmpelem.addContent(new JSXMLElement("customfield", record.getCustomField(3)));
        }
        tmpelem.addContent(new JSXMLElement("displayforlist", record.getDisplayForList()));
        if (record.checkFlags(AddressRecord.NOTE_FLAG)) {
            tmpelem.addContent(new JSXMLElement("note", record.getNote()));
        }
        
        this.getRootElement().addContent(tmpelem);
        
        return record;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Get the complete DTD for this database type.
     * @return String containing complete DTD, delimited by System.Properties.line.separator
     */
    public String getDTD() {
        String dtd = "<!ELEMENT " + XMLNAME + " (" + RECORDNAME + "*)>" + System.getProperty("line.separator");
        dtd += "\t<!ELEMENT " + RECORDNAME + " (" + super.RECORDNAME + ", ";
        dtd += "surname*, givenname*, title*, company*, address*, city*, ";
        dtd += "province*, postalCode*, country*, phone*, phoneField*,";
        dtd += "customfield*, displayforlist, note*)>" + System.getProperty("line.separator");
        dtd += super.getDTD();
        dtd += "\t\t<!ELEMENT surname (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT givenname (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT title (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT company (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT address (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT city (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT province (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT postalCode (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT country (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT phone (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT phoneField (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT customfield (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT displayforlist (#PCDATA)>" + System.getProperty("line.separator");
        dtd += "\t\t<!ELEMENT note (#PCDATA)>" + System.getProperty("line.separator");
        
        return dtd;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Read JSXMLDocument through InputStreamReader and parse into XML Document.
     * @param inputfile InputStreamReader input.
     * @exception JDOMException JDOMException thrown.
     * @exception IOException IOException thrown.
     */
    public void readDocument(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        super.readDocument(inputfile);
        JSXMLElement element = (JSXMLElement)this.getRootElement();
        if ((element != null) && element.getName().equals(XMLNAME)) {
            List nodes = element.getChildren();
            for (int i = 0; i < nodes.size(); i++) {
                JSXMLElement node = (JSXMLElement)nodes.get(i);
                if (node.getName().equals(super.RECORDNAME)) {
                    super.readDocument(node);
                }
                if (node.getName().equals(RECORDNAME)) {
                    readJSXMLElement_jSyncManagerAddressRecord(node);
                }
            }
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Parse JSXMLElement element into Document
     * @param element JSXMLElement to be parsed and inserted.
     */
    void readJSXMLElement_jSyncManagerAddressRecord(JSXMLElement element) {
        // element.getValue();
        List nodes = element.getChildren();
        for (int i = 0; i < nodes.size(); i++) {
            JSXMLElement node = (JSXMLElement)nodes.get(i);
            if (element != null) {
                if (node.getName().equals("surname")) {
                    record.setSurname(node.getText());
                }
                if (node.getName().equals("givenname")) {
                    record.setGivenName(node.getText());
                }
                if (node.getName().equals("company")) {
                    record.setCompany(node.getText());
                }
                if (node.getName().equals("address")) {
                    record.setAddress(node.getText());
                }
                if (node.getName().equals("city")) {
                    record.setCity(node.getText());
                }
                if (node.getName().equals("province")) {
                    record.setProvince(node.getText());
                }
                if (node.getName().equals("postalCode")) {
                    record.setPostalCode(node.getText());
                }
                if (node.getName().equals("country")) {
                    record.setCountry(node.getText());
                }
                if (node.getName().equals("phonefieldtitle")) {
                    record.setPhoneFields(node.readIntArrayElement());
                }
                if (node.getName().equals("phoneField")) {
                    record.setPhones(node.readStringArrayElement());
                }
                if (node.getName().equals("customfield")) {
                    record.setCustomFields(node.readStringArrayElement());
                }
                if (node.getName().equals("displayforlist")) {
                    record.setDisplayForList(node.readIntElement());
                }
                if (node.getName().equals("note")) {
                    record.setNote(node.getText());
                }
                if (node.getName().equals("title")) {
                    record.setTitle(node.getText());
                }
            }
        }
    } // end-method
    
    // ==========================================================================
    
} // end-class

