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
// $Id: MemoDBXML.java,v 1.6 2003/03/20 20:30:34 dingodave Exp $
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

/**
 * This is a scanner of the MemoDB JDOM tree.
 *
 * @see org.jSyncManager.API.Protocol.Util.JSXMLDocument
 * @see org.jSyncManager.API.Protocol.Util.JSXMLElement
 *
 */
public class MemoDBXML extends DLPRecordXML {
    /** org.jdom.Document document */
    public static String XMLNAME = "jSyncManagerMemoDB";
    public static String RECORDNAME = "jSyncManagerMemoRecord";
    MemoRecord record = null;
    
    // ==========================================================================
    
    /** Create new MemoDBScanner with org.jdom.Document. */
    public MemoDBXML() {
        super(XMLNAME);
        super.setDTD(XMLNAME);
    }
    
    // --------------------------------------------------------------------------
    
    /** Create new MemoDBScanner with org.jdom.Document. */
    public MemoDBXML(MemoRecord rec) {
        this();
        this.record = rec;
    }
    
    // --------------------------------------------------------------------------
    
    /** Create new MemoDBScanner with org.jdom.Document. */
    public MemoDBXML(org.jdom.Document document) {
        this();
        setDocument(document);
    }
    
    // --------------------------------------------------------------------------
    
    /** Create new MemoDBScanner with org.jdom.Document. */
    public MemoDBXML(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        super(inputfile);
        readDocument(inputfile);
    }

    // ==========================================================================
    
    public MemoRecord insertRecord(MemoRecord rec) {
        JSXMLElement elem = (JSXMLElement)this.getRootElement();

        this.record = rec;

        JSXMLElement tmpelem = new JSXMLElement(RECORDNAME);
        
        // Insert DLPRecord
        super.insertRecord(this.record, tmpelem);

        tmpelem.addContent(new JSXMLElement("memotext", record.getMemoText()));

        this.getRootElement().addContent(tmpelem);
        
        return record;
    }
    
    // --------------------------------------------------------------------------
    
    public String getDTD() {
        String dtd = "<!ELEMENT " + XMLNAME + " (" + RECORDNAME + "*)>\n";
        dtd += "\t<!ELEMENT " + RECORDNAME + " (" + super.RECORDNAME + ", memotext)>\n";
        dtd += super.getDTD();
        dtd += "\t\t<!ELEMENT memotext (#PCDATA)>\n";
        
        return dtd;
    }

    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Document document. */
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
    }

    // ==========================================================================
}
