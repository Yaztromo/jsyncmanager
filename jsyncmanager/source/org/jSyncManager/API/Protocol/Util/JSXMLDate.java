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
// $Id: JSXMLDate.java,v 3.3 2004/05/06 02:38:39 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.TimeZone;
import java.util.Calendar;
import java.util.List;

import org.jdom.*;

// ==========================================================================

/** A convenience class for storing and retrieving a Calendar date element.
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 * @author David BARTMESS &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/05/06 02:38:39 $.
 * @version $Revision: 3.3 $
 */

public class JSXMLDate extends org.jSyncManager.API.Protocol.Util.JSXMLElement {
    /** Default XML Name for this element. */    
   public static String XMLNAME = "JSXMLDate";
   Calendar date = null;
    
// ==========================================================================
    
/** Create a default new AddressDBScanner with the default name and current date. */
public JSXMLDate(){
   super(XMLNAME);
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Create new AddressDBScanner with the given name and current date as default.
 * @param name new name for element.
 */
public JSXMLDate(String name){
    this(name, new java.util.GregorianCalendar());
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Create new AddressDBScanner with given name and Calendar date value.
 * @param name new name for element.
 * @param rec Calendar value for element.
 */
public JSXMLDate(String name, Calendar rec) {
   super(name);
   setDate(rec);
} // end-constructor
    
// ==========================================================================
    
/** Retrieve the DTD statement for the Date element.
 * @return String containing the DTD for the current element.
 */
public String getDTD() {
   String dtd = "<!ELEMENT " + XMLNAME + " (month, dayofmonth, year, hour, minute, second, timezone, dst)>\n";
   dtd += "\t<!ELEMENT month (#PCDATA)>\n";
   dtd += "\t<!ELEMENT dayofmonth (#PCDATA)>\n";
   dtd += "\t<!ELEMENT year (#PCDATA)>\n";
   dtd += "\t<!ELEMENT hour (#PCDATA)>\n";
   dtd += "\t<!ELEMENT minute (#PCDATA)>\n";
   dtd += "\t<!ELEMENT second (#PCDATA)>\n";
   dtd += "\t<!ELEMENT timezone (#PCDATA)>\n";
   dtd += "\t<!ELEMENT dst (#PCDATA)>\n";
        
   return dtd;
} // end-method
    
// --------------------------------------------------------------------------
 
/** Insert Calendar value record into Element elem.
 *  @param rec Calendar value to be inserted.
 *  @param elem Element to insert value into.
 */
public void insertRecord(Calendar rec, Element elem) {
   Element tmpelem = null;
        
   this.date = rec;
      
   tmpelem = new JSXMLElement("JSXMLDate");
        
   tmpelem.addContent(new JSXMLElement("month", date.get(Calendar.MONTH)));
   tmpelem.addContent(new JSXMLElement("dayofmonth", date.get(Calendar.DAY_OF_MONTH)));
   tmpelem.addContent(new JSXMLElement("year", date.get(Calendar.YEAR)));
   tmpelem.addContent(new JSXMLElement("hour", date.get(Calendar.HOUR_OF_DAY)));
   tmpelem.addContent(new JSXMLElement("minute", date.get(Calendar.MINUTE)));
   tmpelem.addContent(new JSXMLElement("second", date.get(Calendar.SECOND)));
   tmpelem.addContent(new JSXMLElement("timezone", date.getTimeZone().getDisplayName()));
   tmpelem.addContent(new JSXMLElement("dst", (date.getTimeZone().useDaylightTime() ? "true" : "false")));
   elem.addContent(tmpelem);
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read and parse the element given into a Calendar date
 * @param elem base org.jdom.Element type to parse.
 * @return Calendar value.
 */
public Calendar readElement(org.jdom.Element elem) {
   if ((elem != null) && elem.getName().equals("JSXMLDate")) {
      List nodes = elem.getChildren();
      for (int i = 0; i < nodes.size(); i++) {
         JSXMLElement node = (JSXMLElement)nodes.get(i);
         if (node != null && node.getName().equals("month")) {
            date.set(Calendar.MONTH, node.readIntElement());
         }
         if (node != null && node.getName().equals("dayofmonth")) {
            date.set(Calendar.DAY_OF_MONTH, node.readIntElement());
         }
         if (node != null && node.getName().equals("year")) {
            date.set(Calendar.YEAR, node.readIntElement());
         }
         if (node != null && node.getName().equals("hour")) {
            date.set(Calendar.HOUR_OF_DAY, node.readIntElement());
         }
         if (node != null && node.getName().equals("minute")) {
            date.set(Calendar.MINUTE, node.readIntElement());
         }
         if (node != null && node.getName().equals("second")) {
            date.set(Calendar.SECOND, node.readIntElement());
         }
         if (node != null && node.getName().equals("timezone")) {
            date.setTimeZone(TimeZone.getTimeZone(node.getText()));
         }
      }
   }
        
   return date;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Getter for property date.
  * @return Value of property date.
  */
public java.util.Calendar getDate() {
   return date;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Setter for property date.
  * @param date New value of property date.
  */
public void setDate(java.util.Calendar date) {
   this.date = date;
   JSXMLElement tmpelem = new JSXMLElement(XMLNAME);
   tmpelem.addContent(new JSXMLElement("month", date.get(Calendar.MONTH)));
   tmpelem.addContent(new JSXMLElement("dayofmonth", date.get(Calendar.DAY_OF_MONTH)));
   tmpelem.addContent(new JSXMLElement("year", date.get(Calendar.YEAR)));
   tmpelem.addContent(new JSXMLElement("hour", date.get(Calendar.HOUR_OF_DAY)));
   tmpelem.addContent(new JSXMLElement("minute", date.get(Calendar.MINUTE)));
   tmpelem.addContent(new JSXMLElement("second", date.get(Calendar.SECOND)));
   tmpelem.addContent(new JSXMLElement("timezone", date.getTimeZone().getDisplayName()));
   tmpelem.addContent(new JSXMLElement("dst", (date.getTimeZone().useDaylightTime() ? "true" : "false")));
   addContent(tmpelem);
} // end-method
    
// ==========================================================================
    
} // end-class

