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
// $Id: ExpenseDBXML.java,v 1.8 2003/05/02 18:32:47 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import java.util.List;

import org.jSyncManager.API.Protocol.Util.DLPRecordXML;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

import org.jSyncManager.API.Protocol.Util.JSXMLElement;
import org.jSyncManager.API.Protocol.Util.JSXMLDate;
import org.jSyncManager.API.Protocol.Util.JSXMLDocument;

import org.jdom.*;

// ==========================================================================

/** This is a synchronization JConduit for ax XML document from the ExpenseDB database.
 * Each element in the record will be a double-quoted String, escaped if necessary.
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDocument
 * @see org.jSyncManager.API.Protocol.Util.JSXMLElement
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDate
 * @see org.jSyncManager.API.Protocol.Util.DLPRecordXML
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/05/02 18:32:47 $.
 * @version $Revision: 1.8 $
 */
public class ExpenseDBXML extends DLPRecordXML {
    /** org.w3c.dom.Document document */
    public static String XMLNAME = "jSyncManagerExpenseDB";
    ExpenseRecord record = null;
    private static int phone_title_ctr = 0;
    private static int phone_ctr = 0;
    private static int custom_ctr = 0;
    
    // ==========================================================================
    
    /** Create new JSXMLDocument with default name and ExpenseDB DTD entity.
     */
    public ExpenseDBXML() {
        super(XMLNAME);
        super.setDTD(XMLNAME);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given ExpenseRecord.
     * @param rec ExpenseRecord
     */
    public ExpenseDBXML(ExpenseRecord rec) {
        this();
        this.record = rec;
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given JSXMLDocument.
     * @param document The JSXMLDocument to be read and input.
     */
    public ExpenseDBXML(org.jdom.Document document) {
        this();
        setDocument(document);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new ExpenseDBScanner with InputStreamReader stream input.
     * @param inputfile InputStreamReader
     * @exception JDOMException JDOMException thrown.
     * @exception IOException IOException thrown.
     */
    public ExpenseDBXML(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        super(inputfile);
        readDocument(inputfile);
    } // end-constructor
    
    // ==========================================================================
    
    /** Insert ExpenseRecord into XML Document.
     * @param rec ExpenseRecord input.
     * @return Return the ExpenseRecord for further processing.
     */
    public ExpenseRecord insertRecord(ExpenseRecord rec) {
        this.record = rec;
        
        JSXMLElement tmpelem = new JSXMLElement("jSyncManagerExpenseRecord");
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);
        
        tmpelem.addContent(new JSXMLElement("currencytype", record.getCurrencyType()));
        tmpelem.addContent(new JSXMLDate("expensedate", record.getExpenseDate()));
        tmpelem.addContent(new JSXMLElement("expensetype", record.getExpenseType()));
        tmpelem.addContent(new JSXMLElement("paymenttype", record.getPaymentType()));
        tmpelem.addContent(new JSXMLElement("expenseamount", record.getExpenseAmountAsFloat()));
        tmpelem.addContent(new JSXMLElement("attendees", record.getExpenseAttendees()));
        tmpelem.addContent(new JSXMLElement("expensecity", record.getExpenseCity()));
        tmpelem.addContent(new JSXMLElement("expensenote", record.getExpenseNote()));
        tmpelem.addContent(new JSXMLElement("expensevendor", record.getExpenseVendor()));
        
        this.getRootElement().addContent(tmpelem);
        
        return record;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Get the complete DTD for this database type.
     * @return String containing complete DTD, delimited by System.Properties.line.separator
     */
    public String getDTD() {
        String dtd = "<!ELEMENT " + XMLNAME + " (" + RECORDNAME + "*)>\n";
        dtd += "\t<!ELEMENT " + RECORDNAME + " (" + super.RECORDNAME + ", ";
        dtd += "currencytype, expensedate, expensetype, paymenttype, ";
        dtd += "expenseamount, attendees, expensecity, expensenote, expensevendor)>\n";
        dtd += super.getDTD();
        dtd += "\t\t<!ELEMENT memotext (#PCDATA)>\n";
        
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
        if ((element != null) && element.getName().equals("jSyncManagerExpenseDB")) {
            List nodes = element.getChildren();
            for (int i = 0; i < nodes.size(); i++) {
                JSXMLElement node = (JSXMLElement)nodes.get(i);
                if (node.getName().equals("jSyncManagerDLPRecord")) {
                    super.readDocument(node);
                }
                if (node.getName().equals("jSyncManagerExpenseRecord")) {
                    readElement_jSyncManagerExpenseRecord(node);
                }
            }
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Parse JSXMLElement element into Document
     * @param element JSXMLElement to be parsed and inserted.
     */
    void readElement_jSyncManagerExpenseRecord(JSXMLElement element) { // <jSyncManagerExpenseRecord>
        // element.getValue();
        List nodes = element.getChildren();
        for (int i = 0; i < nodes.size(); i++) {
            JSXMLElement node = (JSXMLElement)nodes.get(i);
            if (element != null) {
                if (node.getName().equals("expensedate")) {
                    record.setExpenseDate(new JSXMLDate().readElement(node.getChild("JSXMLDate")));
                }
                if (node.getName().equals("expensetype")) {
                    record.setExpenseType(node.readByteElement());
                }
                if (node.getName().equals("currencytype")) {
                    record.setCurrencyType(node.readByteElement());
                }
                if (node.getName().equals("paymenttype")) {
                    record.setPaymentType(node.readByteElement());
                }
                if (node.getName().equals("expenseamount")) {
                    record.setExpenseAmount(node.readFloatElement());
                }
                if (node.getName().equals("attendees")) {
                    record.setExpenseAttendees(node.getText());
                }
                if (node.getName().equals("expensecity")) {
                    record.setExpenseCity(node.getText());
                }
                if (node.getName().equals("expensenote")) {
                    record.setExpenseNote(node.getText());
                }
                if (node.getName().equals("expensevendor")) {
                    record.setExpenseVendor(node.getText());
                }
            }
        }
    } // end-method
    
    // ==========================================================================
    
} // end-class

