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
// $Id: MemoDBXML.java,v 3.3 2004/05/06 02:38:39 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import java.io.*;
import java.util.List;

import org.jSyncManager.API.Protocol.Util.DLPRecordXML;
import org.jSyncManager.API.Protocol.Util.StdApps.*;

import org.jSyncManager.API.Protocol.Util.JSXMLElement;

import org.jdom.*;

// ==========================================================================

/** This is a synchronization JConduit for ax XML document from the MemoDB database.
 * Each element in the record will be a double-quoted String, escaped if necessary.
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDocument
 * @see org.jSyncManager.API.Protocol.Util.JSXMLElement
 * @see org.jSyncManager.API.Protocol.Util.DLPRecordXML
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/05/06 02:38:39 $.
 * @version $Revision: 3.3 $
 */
public class MemoDBXML extends DLPRecordXML {
    /** org.jdom.Document document */
    public static String XMLNAME = "jSyncManagerMemoDB";
    public static String RECORDNAME = "jSyncManagerMemoRecord";
    MemoRecord record = null;
    
    // ==========================================================================
    
    /** Create new JSXMLDocument with default name and MemoDB DTD entity.
     */
    public MemoDBXML() {
        super(XMLNAME);
        super.setDTD(XMLNAME);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given MemoRecord.
     * @param rec MemoRecord
     */
    public MemoDBXML(MemoRecord rec) {
        this();
        this.record = rec;
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSXMLDocument with given JSXMLDocument.
     * @param document The JSXMLDocument to be read and input.
     */
    public MemoDBXML(org.jdom.Document document) {
        this();
        setDocument(document);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new MemoDBScanner with InputStreamReader stream input.
     * @param inputfile InputStreamReader
     * @exception JDOMException JDOMException thrown.
     * @exception IOException IOException thrown.
     */
    public MemoDBXML(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        super(inputfile);
        readDocument(inputfile);
    } // end-constructor
    
    // ==========================================================================
    
    /** Insert MemoRecord into XML Document.
     * @param rec MemoRecord input.
     * @return Return the MemoRecord for further processing.
     */
    public MemoRecord insertRecord(MemoRecord rec) {
        JSXMLElement elem = (JSXMLElement)this.getRootElement();
        
        this.record = rec;
        
        JSXMLElement tmpelem = new JSXMLElement(RECORDNAME);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);
        
        tmpelem.addContent(new JSXMLElement("memotext", record.getMemoText()));
        
        elem.addContent(tmpelem);
        
        return record;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Get the complete DTD for this database type.
     * @return String containing complete DTD, delimited by System.Properties.line.separator
     */
    public String getDTD() {
        String dtd = "<!ELEMENT " + XMLNAME + " (" + RECORDNAME + "*)>\n";
        dtd += "\t<!ELEMENT " + RECORDNAME + " (" + super.RECORDNAME + ", memotext)>\n";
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
        if ((element != null) && element.getName().equals(XMLNAME)) {
            List nodes = element.getChildren();
            for (int i = 0; i < nodes.size(); i++) {
                JSXMLElement node = (JSXMLElement)nodes.get(i);
                if (node.getName().equals(super.RECORDNAME)) {
                    super.readDocument(node);
                }
                if (node.getName().equals(RECORDNAME)) {
                    record.setMemoText(node.getText());
                }
            }
        }
    } // end-method
    
    // ==========================================================================
    
} // end-class

