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
// $Id: JSXMLDocument.java,v 1.9 2003/03/20 20:32:57 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.List;
import java.util.Iterator;
import java.util.Calendar;
import java.util.Vector;
import org.jdom.*;

// ==========================================================================

/** JSXMLDocument class.
 * This class holds a single record of data.
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/03/20 20:32:57 $.
 * @version $Revision: 1.9 $
 */

public class JSXMLDocument extends org.jdom.Document {
    
    // ==========================================================================
    
    /** Scan through org.jdom.Document document. */
    public JSXMLDocument() {
        super();
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Document document. */
    public JSXMLDocument(String name) {
        super(new JSXMLElement(name));
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Document document. */
    public JSXMLDocument(InputStreamReader inputfile) throws JDOMException, IOException {
        this();
        readDocument(inputfile);
    } // end-constructor
    
    // ==========================================================================

    /** Scan through org.jdom.Document document. */
    public void readDocument(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
        org.jdom.input.SAXBuilder sax = new org.jdom.input.SAXBuilder(true);
        Document doc = sax.build(inputfile);
        this.setContent(doc.getContent());
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Write out org.jdom.Document document.  */
    public void writeDocument(OutputStreamWriter outputfile) throws java.io.IOException {
        org.jdom.output.XMLOutputter output = new org.jdom.output.XMLOutputter("   ", true);
        output.output(this, outputfile);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property document.
     * @param document New value of property document.
     *
     */
    public void setDocument(org.jdom.Document document) {
        this.setContent(document.getContent());
    } // end-method

    // --------------------------------------------------------------------------
    
    public String getDTD() {
        return null;
    }
    // --------------------------------------------------------------------------
    
    public void setDTD(String dtdname) {
            DocType doctype = new DocType(dtdname);
            doctype.setInternalSubset(getDTD());
            this.setDocType(doctype);
    }
    
    // ==========================================================================

} // end-class
