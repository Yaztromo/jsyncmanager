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
// $Id: MailDBXML.java,v 3.4 2004/05/13 05:18:58 yaztromo Exp $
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

/** This is a synchronization JConduit for ax XML document from the MailDB database.
 * Each element in the record will be a double-quoted String, escaped if necessary.
 *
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
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDocument
 * @see org.jSyncManager.API.Protocol.Util.JSXMLElement
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDate
 * @see org.jSyncManager.API.Protocol.Util.DLPRecordXML
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/05/13 05:18:58 $.
 * @version $Revision: 3.4 $
 */
public class MailDBXML extends DLPRecordXML {
    public static String XMLNAME = "jSyncManagerMailDB";
    public static String RECORDNAME = "jSyncManagerMailRecord";
    MailRecord record = null;
    
    // ==========================================================================
    
    /** Create new JSXMLDocument with default name and MailDB DTD entity.
     */
    public MailDBXML() {
        super(XMLNAME);
        super.setDTD(XMLNAME);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given MailRecord.
     * @param rec MailRecord
     */
    public MailDBXML(MailRecord rec) {
        this();
        this.record = rec;
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given JSXMLDocument.
     * @param document The JSXMLDocument to be read and input.
     */
    public MailDBXML(JSXMLDocument document) {
        this();
        setDocument(document);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new MailDBScanner with InputStreamReader stream input.
     * @param inputfile InputStreamReader
     * @exception JDOMException JDOMException thrown.
     * @exception IOException IOException thrown.
     */
    public MailDBXML(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        super(inputfile);
        readDocument(inputfile);
    } // end-constructor
    
    // ==========================================================================
    
    /** Insert MailRecord into XML Document.
     * @param rec MailRecord input.
     * @return Return the MailRecord for further processing.
     */
    public MailRecord insertRecord(MailRecord rec) {
        this.record = rec;
        
        JSXMLElement tmpelem = new JSXMLElement(RECORDNAME);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);
        
        tmpelem.addContent(new JSXMLDate("maildate", record.getTime()));
        tmpelem.addContent(new JSXMLElement("flags", record.getFlags()));
        if (record.getSubject() != null) {
            tmpelem.addContent(new JSXMLElement("subject", record.getSubject()));
        }
        if (record.getFrom() != null) {
            tmpelem.addContent(new JSXMLElement("from", record.getFrom()));
        }
        if (record.getTo() != null) {
            tmpelem.addContent(new JSXMLElement("to", record.getTo()));
        }
        if (record.getCC() != null) {
            tmpelem.addContent(new JSXMLElement("cc", record.getCC()));
        }
        if (record.getBCC() != null) {
            tmpelem.addContent(new JSXMLElement("bcc", record.getBCC()));
        }
        if (record.getReplyTo() != null) {
            tmpelem.addContent(new JSXMLElement("replyto", record.getReplyTo()));
        }
        if (record.getSentTo() != null) {
            tmpelem.addContent(new JSXMLElement("sentto", record.getSentTo()));
        }
        tmpelem.addContent(new JSXMLElement("message", record.getMessageBody()));
        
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
        dtd += "maildate, flags, subject*, from*, to*, cc*, bcc*, replyTo*, sentTo*, message)>\n";
        dtd += super.getDTD();
        dtd += "\t\t<!ELEMENT maildate (JSXMLDate)>\n";
        dtd += "\t\t<!ELEMENT flags (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT subject (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT from (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT to (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT cc (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT bcc (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT replyTo (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT sentTo (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT message (#PCDATA)>\n";
        dtd += new JSXMLDate().getDTD();
        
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
                    readElement_jSyncManagerMailRecord(node);
                }
            }
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Parse JSXMLElement element into Document
     * @param element JSXMLElement to be parsed and inserted.
     */
    void readElement_jSyncManagerMailRecord(JSXMLElement element) { // <jSyncManagerMailRecord>
        // element.getValue();
        List nodes = element.getChildren();
        for (int i = 0; i < nodes.size(); i++) {
            JSXMLElement node = (JSXMLElement)nodes.get(i);
            if (element != null) {
                if (node.getName().equals("maildate")) {
                    record.setTime(new JSXMLDate().readElement(node.getChild("JSXMLDate")));
                }
                if (node.getName().equals("flags")) {
                    record.setFlags(node.readByteElement());
                }
                if (node.getName().equals("subject")) {
                    record.setSubject(node.getText());
                }
                if (node.getName().equals("from")) {
                    record.setFrom(node.getText());
                }
                if (node.getName().equals("to")) {
                    record.setTo(node.getText());
                }
                if (node.getName().equals("cc")) {
                    record.setCC(node.getText());
                }
                if (node.getName().equals("bcc")) {
                    record.setBCC(node.getText());
                }
                if (node.getName().equals("replyto")) {
                    record.setReplyTo(node.getText());
                }
                if (node.getName().equals("sentto")) {
                    record.setSentTo(node.getText());
                }
                if (node.getName().equals("message")) {
                    record.setMessageBody(node.getText());
                }
            }
        }
    } // end-method
    
    // ==========================================================================
    
} // end-class

