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
// $Id: ToDoListDBXML.java,v 3.3 2004/05/06 02:38:39 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import java.util.List;

import org.jSyncManager.API.Protocol.Util.*;

import org.jdom.*;

// ==========================================================================

/** This is a synchronization JConduit for ax XML document from the ToDoListDB database.
 * Each element in the record will be a double-quoted String, escaped if necessary.
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDocument
 * @see org.jSyncManager.API.Protocol.Util.JSXMLElement
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDate
 * @see org.jSyncManager.API.Protocol.Util.DLPRecordXML
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/05/06 02:38:39 $.
 * @version $Revision: 3.3 $
 */
public class ToDoListDBXML extends DLPRecordXML {
    public static String XMLNAME = "jSyncManagerToDoListDB";
    public static String RECORDNAME = "jSyncManagerToDoListRecord";
    ToDoListRecord record = null;
    
    // ==========================================================================
    
    /** Create new JSXMLDocument with default name and ToDoListDB DTD entity.
     */
    public ToDoListDBXML() {
        super(XMLNAME);
        super.setDTD(XMLNAME);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given ToDoListRecord.
     * @param rec ToDoListRecord
     */
    public ToDoListDBXML(ToDoListRecord rec) {
        this();
        this.record = rec;
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given JSXMLDocument.
     * @param document The JSXMLDocument to be read and input.
     */
    public ToDoListDBXML(JSXMLDocument document) {
        this();
        setDocument(document);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new ToDoListDBScanner with InputStreamReader stream input.
     * @param inputfile InputStreamReader
     * @exception JDOMException JDOMException thrown.
     * @exception IOException IOException thrown.
     */
    public ToDoListDBXML(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        super(inputfile);
        readDocument(inputfile);
    } // end-constructor
    
    // ==========================================================================
    
    /** Insert ToDoListRecord into XML Document.
     * @param rec ToDoListRecord input.
     * @return Return the ToDoListRecord for further processing.
     */
    public ToDoListRecord insertRecord(ToDoListRecord rec) {
        this.record = rec;
        
        JSXMLElement tmpelem = new JSXMLElement(RECORDNAME);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);
        
        if (record.hasDueDate()) {
            tmpelem.addContent(new JSXMLDate("duedate", record.getDueDate()));
        }
        if (record.getDescription()!=null && record.getDescription().length()!=0) {
            tmpelem.addContent(new JSXMLElement("description", record.getDescription()));
        }
        tmpelem.addContent(new JSXMLElement("priority", record.getPriority()));
        if (record.getNote()!=null && record.getNote().length()!=0) {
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
        String dtd = "<!ELEMENT " + XMLNAME + " (" + RECORDNAME + "*)>\n";
        dtd += "\t<!ELEMENT " + RECORDNAME + " (" + super.RECORDNAME + ", duedate*, description*, priority, note*)>\n";
        dtd += super.getDTD();
        dtd += "\t\t<!ELEMENT duedate (JSXMLDate)>\n";
        dtd += "\t\t<!ELEMENT description (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT priority (#PCDATA)>\n";
        dtd += "\t\t<!ELEMENT note (#PCDATA)>\n";
        dtd += new JSXMLDate().getDTD();
        
        return dtd;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Read JSXMLDocument through InputStreamReader and parse into XML Document.
     * @param inputfile InputStreamReader input.
     * @exception IOException IOException thrown.
     */
    public void readDocument(InputStreamReader inputfile) throws IOException {
        readDocument(inputfile);
        JSXMLElement element = (JSXMLElement)this.getRootElement();
        if ((element != null) && element.getName().equals(XMLNAME)) {
            List nodes = element.getChildren();
            for (int i = 0; i < nodes.size(); i++) {
                JSXMLElement node = (JSXMLElement)nodes.get(i);
                if (node.getName().equals(super.RECORDNAME)) {
                    super.readDocument(node);
                }
                if (node.getName().equals(RECORDNAME)) {
                    readJSXMLElement_jSyncManagerToDoListRecord(node);
                }
            }
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Parse JSXMLElement element into Document
     * @param element JSXMLElement to be parsed and inserted.
     */
    void readJSXMLElement_jSyncManagerToDoListRecord(JSXMLElement element) { // <jSyncManagerToDoListRecord>
        List nodes = element.getChildren();
        for (int i = 0; i < nodes.size(); i++) {
            JSXMLElement node = (JSXMLElement)nodes.get(i);
            if (element != null) {
                if (node.getName().equals("duedate")) {
                    record.setDueDate(node.readDateElement());
                }
                if (node.getName().equals("description")) {
                    record.setDescription(node.getText());
                }
                if (node.getName().equals("priority")) {
                    record.setPriority(node.readCharElement());
                }
                if (node.getName().equals("note")) {
                    record.setNote(node.getText());
                }
            }
        }
    } // end-method
    
    // ==========================================================================
    
} // end-class

