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
// $Id: JSXMLDocument.java,v 3.2 2003/12/21 16:46:51 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.net.URL;
import org.jdom.*;

// ==========================================================================

/** A container for holding an XML representation of a database.
 * This class parses and holds an XML document for use. 
 *
 * @see org.jSyncManager.API.Protocol.Util.JSXMLElement
 * @see org.jSyncManager.API.Protocol.Util.DLPRecordXML
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/12/21 16:46:51 $.
 * @version $Revision: 3.2 $
 */

public class JSXMLDocument extends org.jdom.Document {
    
// ==========================================================================
    
/** Create new instance of JSXMLDocument. */
public JSXMLDocument() {
   super();
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Scan through org.jdom.Document document.
 * @param name New String valuename of element
 */
public JSXMLDocument(String name) {
   super(new JSXMLElement(name));
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Scan through org.jdom.Document document.
 * @param inputfile InputStreamReader to parse document from.
 * @exception JDOMException
 * @exception IOException
 */
public JSXMLDocument(InputStreamReader inputfile) throws JDOMException, IOException {
   this();
   readDocument(inputfile);
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Scan through org.jdom.Document document.
 * @param url URL object to parse document from.
 * @exception JDOMException
 * @exception IOException
 */
public JSXMLDocument(URL url) throws JDOMException, IOException {
   this();
   readDocument(url);
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Scan through org.jdom.Document document.
 * @param url URL object to parse document from.
 * @exception JDOMException
 * @exception IOException
 */
public JSXMLDocument(URL url, boolean validate) throws JDOMException, IOException {
   this();
   readDocument(url, validate);
} // end-constructor
    
// ==========================================================================

/** Read document from InputStreadReader and parse.
 * @param inputfile InputStreamReader to parse document from.
 * @exception JDOMException
 * @exception IOException
 */
public void readDocument(InputStreamReader inputfile) throws org.jdom.JDOMException, IOException {
   readDocument(inputfile, true);
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read document from InputStreadReader and parse.
 * @param inputfile InputStreamReader to parse document from.
 * @exception JDOMException
 * @exception IOException
 */
public void readDocument(InputStreamReader inputfile, boolean validate) throws org.jdom.JDOMException, IOException {
   org.jdom.input.SAXBuilder sax = new org.jdom.input.SAXBuilder(validate);
   Document doc = sax.build(inputfile);
   this.setContent(doc.getContent());
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read document from InputStreadReader and parse.
 * @param url InputStreamReader to parse document from.
 * @exception JDOMException
 * @exception IOException
 */
public void readDocument(URL url) throws org.jdom.JDOMException, IOException {
   readDocument(url, true);
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read document from InputStreadReader and parse.
 * @param url InputStreamReader to parse document from.
 * @param validate <b>true</b> to validate, <b>false</b> otherwise.
 * @exception JDOMException
 * @exception IOException
 */
public void readDocument(URL url, boolean validate) throws org.jdom.JDOMException, IOException {
   org.jdom.input.SAXBuilder sax = new org.jdom.input.SAXBuilder(validate);
   Document doc = sax.build(url);
//   this.setContent(doc.getContent());
} // end-method
    
// --------------------------------------------------------------------------
    
/** Write out org.jdom.Document document to the given OutputStreamWriter stream.
 * @param outputfile OutputStreamWriter to stream the output to.
 * @exception IOException
 */
public void writeDocument(OutputStreamWriter outputfile) throws java.io.IOException {
   org.jdom.output.XMLOutputter output = new org.jdom.output.XMLOutputter(org.jdom.output.Format.getPrettyFormat());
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
    
/** Retrieve the DTD for the current element.
 * @return String DTD statement.
 */
public String getDTD() {
   return null;
} // end-method

// --------------------------------------------------------------------------
   
/** Set the DTD name from a string value, and create the DTD for the current element.
 * @param dtdname String value of name of the DTD element.
 */
public void setDTD(String dtdname) {
   DocType doctype = new DocType(dtdname);
   doctype.setInternalSubset(getDTD());
   this.setDocType(doctype);
}
    
// ==========================================================================

} // end-class

