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
// $Id: JSXMLDate.java,v 1.1 2003/01/02 05:51:22 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.TimeZone;
import java.util.Calendar;

import org.w3c.dom.*;

// ==========================================================================

/**
 *
 * @author  dingodave
 */
public class JSXMLDate extends org.jSyncManager.API.Protocol.Util.JSXMLDocument {
    /** org.w3c.dom.Document document */
    public static String XMLNAME = "JSXMLDate";
    Calendar date = null;
    
// ==========================================================================

/** Create new AddressDBScanner with org.w3c.dom.Document. */
public JSXMLDate() throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Create new AddressDBScanner with org.w3c.dom.Document. */
public JSXMLDate(Calendar rec) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
   this.date = rec;
} // end-constructor

// --------------------------------------------------------------------------

/** Create new AddressDBScanner with org.w3c.dom.Document. */
public JSXMLDate(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
   super(inputfile);
   readDocument(inputfile);
} // end-constructor
    
// ==========================================================================

public void insertRecord(Calendar rec, Element elem) {
   Element tmpelem = null;
        
   this.date = rec;

   tmpelem = createElem("JSXMLDate", elem);
     
   createElem("month", tmpelem, date.get(Calendar.MONTH));
   createElem("dayofmonth", tmpelem, date.get(Calendar.DAY_OF_MONTH));
   createElem("year", tmpelem, date.get(Calendar.YEAR));
   createElem("hour", tmpelem, date.get(Calendar.HOUR_OF_DAY));
   createElem("minute", tmpelem, date.get(Calendar.MINUTE));
   createElem("second", tmpelem, date.get(Calendar.SECOND));
   createElem("timezone", tmpelem, date.getTimeZone().getDisplayName());
   createElem("dst", tmpelem, (date.getTimeZone().useDaylightTime() ? "true" : "false"));
} // end-method

// --------------------------------------------------------------------------

/** Scan through org.w3c.dom.Document document. */
public void readElement(org.w3c.dom.Element elem) throws org.xml.sax.SAXException {
   if ((elem != null) && elem.getTagName().equals("JSXMLDate")) {
      org.w3c.dom.NodeList nodes = elem.getChildNodes();
      for (int i = 0; i < nodes.getLength(); i++) {
         org.w3c.dom.Node node = nodes.item(i);
         if (node.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
            org.w3c.dom.Element nodeElement = (org.w3c.dom.Element)node;
            if (nodeElement != null && nodeElement.getTagName().equals("month")) {
               date.set(Calendar.MONTH, readIntElement(nodeElement));
            }
            if (nodeElement != null && nodeElement.getTagName().equals("dayofmonth")) {
               date.set(Calendar.DAY_OF_MONTH, readIntElement(nodeElement));
            }
            if (nodeElement != null && nodeElement.getTagName().equals("year")) {
                date.set(Calendar.YEAR, readIntElement(nodeElement));
            }
            if (nodeElement != null && nodeElement.getTagName().equals("hour")) {
               date.set(Calendar.HOUR_OF_DAY, readIntElement(nodeElement));
            }
            if (nodeElement != null && nodeElement.getTagName().equals("minute")) {
               date.set(Calendar.MINUTE, readIntElement(nodeElement));
            }
            if (nodeElement != null && nodeElement.getTagName().equals("second")) {
               date.set(Calendar.SECOND, readIntElement(nodeElement));
            }
            if (nodeElement != null && nodeElement.getTagName().equals("timezone")) {
               date.setTimeZone(TimeZone.getTimeZone(readStringElement(nodeElement)));
            }
         }
      }
   } else {
      throw( new org.xml.sax.SAXException("Expected JSXMLDate Element, got " + elem.getTagName()));
   }
} // end-method

// --------------------------------------------------------------------------

/** Getter for property date.
  * @return Value of property date.
  *
  */
public java.util.Calendar getDate() {
   return date;
} // end-method

// --------------------------------------------------------------------------

/** Setter for property date.
  * @param date New value of property date.
  *
  */
public void setDate(java.util.Calendar date) {
   this.date = date;
} // end-method

// ==========================================================================

} // end-class
