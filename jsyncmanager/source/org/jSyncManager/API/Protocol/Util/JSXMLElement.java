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
// $Id: JSXMLElement.java,v 3.3 2004/04/12 03:50:44 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jdom.*;
import java.util.*;

// ==========================================================================

/** A single node of the JSXML XML Tree. This node
 * is used for all types of elements in the XML tree,
 * including CDATA.
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 * @author David BARTMESS &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/04/12 03:50:44 $.
 * @version $Revision: 3.3 $
 */

public class JSXMLElement extends org.jdom.Element {

// ==========================================================================
    
/** Creates a new instance of JSXMLElement */
public JSXMLElement() {
   super();
} // end-constructor
    
// --------------------------------------------------------------------------
   
/** Creates a new instance of JSXMLElement with the name given.
 * @param name String name of element
 */
public JSXMLElement(String name) {
   super(name);
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the Calendar date given.
 * @param name String name of element.
 * @param dateentry Calendar object for date content.
 */
public JSXMLElement(String name, Calendar dateentry) {
   this(name);
   this.addContent(new JSXMLElement("dst", dateentry.getTimeZone().useDaylightTime()));
   this.addContent(new JSXMLElement("month", dateentry.get(Calendar.MONTH)));
   this.addContent(new JSXMLElement("dayofmonth", dateentry.get(Calendar.DAY_OF_MONTH)));
   this.addContent(new JSXMLElement("year", dateentry.get(Calendar.YEAR)));
   this.addContent(new JSXMLElement("hour", dateentry.get(Calendar.HOUR)));
   this.addContent(new JSXMLElement("minute", dateentry.get(Calendar.MINUTE)));
   this.addContent(new JSXMLElement("second", dateentry.get(Calendar.SECOND)));
   this.addContent(new JSXMLElement("timezone", dateentry.getTimeZone().getDisplayName()));
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the String given.
 * @param name String name of element.
 * @param value String object for content.
 */
public JSXMLElement(String name, String value) {
   this(name);
   this.setText(value);
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the String array given. Each String content element is created as its own
 * XML Element.
 * @param name String name of element.
 * @param value String array of content.
 */
public JSXMLElement(String name, String value[]) {
   this(name);
   for (int i = 0; i < value.length; i++) {
      this.addContent(new JSXMLElement(name + i, value[i]));
   }
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the boolean given.
 * @param name String name of element.
 * @param value Boolean primitive type for content.
 */
public JSXMLElement(String name, boolean value) {
   this(name, (value ? "true" : "false"));
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the char given.
 * @param name String name of element.
 * @param value char primitive type for content.
 */
public JSXMLElement(String name, char value) {
   this(name, String.valueOf((new Integer(value)).intValue()));
} // end-constructor
    
// --------------------------------------------------------------------------
   
/** Creates a new set of instances of JSXMLElement with the given name and content of
 * the char array values given.
 * @param name String name of element.
 * @param value array of char primitive types for content.
 */
public JSXMLElement(String name, char value[]) {
   this(name);
   for (int i = 0; i < value.length; i++) {
      this.addContent(new JSXMLElement(name + i, String.valueOf(value[i])));
   }
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the byte value given.
 * @param name String name of element.
 * @param value byte primitive type for content.
 */
public JSXMLElement(String name, byte value) {
   this(name, String.valueOf(value));
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the boolean array values given.
 * @param name String name of element.
 * @param value byte array of values for content.
 */
public JSXMLElement(String name, byte value[]) {
   this(name);
   for (int i = 0; i < value.length; i++) {
      this.addContent(new JSXMLElement(name + i, String.valueOf(value[i])));
   }
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the int value given.
 * @param name String name of element.
 * @param value int primitive type for content.
 */
public JSXMLElement(String name, int value) {
   this(name, String.valueOf(value));
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new set of instances of JSXMLElement with the given name and content of
 * the int array values given.
 * @param name String name of element.
 * @param value int primitive type array for content.
 */
public JSXMLElement(String name, int value[]) {
   this(name);
   for (int i = 0; i < value.length; i++) {
      this.addContent(new JSXMLElement(name + i, String.valueOf(value[i])));
   }
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the long given.
 * @param name String name of element.
 * @param value long primitive type for content.
 */
public JSXMLElement(String name, long value) {
   this(name, String.valueOf(value));
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the long value array given.
 * @param name String name of element.
 * @param value array of long primitive types for content.
 */
public JSXMLElement(String name, long value[]) {
   this(name);
   for (int i = 0; i < value.length; i++) {
      this.addContent(new JSXMLElement(String.valueOf(value[i])));
   }
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the float given.
 * @param name String name of element.
 * @param value float primitive type for content.
 */
public JSXMLElement(String name, float value) {
   this(name, String.valueOf(value));
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the array of float values given.
 * @param name String name of element.
 * @param value float array of primitive types for content.
 */
public JSXMLElement(String name, float value[]) {
   this(name);
   for (int i = 0; i < value.length; i++) {
      this.addContent(new JSXMLElement(String.valueOf(value[i])));
   }
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the double value given.
 * @param name String name of element.
 * @param value double primitive type for content.
 */
public JSXMLElement(String name, double value) {
   this(name, String.valueOf(value));
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the array of double values given.
 * @param name String name of element.
 * @param value double array of primitive types for content.
 */
public JSXMLElement(String name, double value[]) {
   this(name);
   for (int i = 0; i < value.length; i++) {
      this.addContent(new JSXMLElement(String.valueOf(value[i])));
   }
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Creates a new instance of JSXMLElement with the given name and content of
 * the StringBuffer value given.
 * @param name String name of element.
 * @param value StringBuffer type for content.
 */
public JSXMLElement(String name, StringBuffer value) {
   this(name, new String(value));
} // end-constructor
    
// ==========================================================================
    
/** Read the Child contents of the JSXMLElement, and create a String array from
 *  them.
 * @return String[] An array of String values from the Children of this Element.
 */
public String[] readStringArrayElement() {
   List nodes = this.getChildren();
   String tmp[] = new String[nodes.size()];
   for (int i = 0; i < nodes.size(); i++) {
      tmp[i] = ((JSXMLElement)nodes.get(i)).getText();
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read boolean element and return the value.
 * @return boolean value content of the element.
 */
public boolean readBooleanElement() { // <city>
   boolean tmp = false;
   tmp = Boolean.valueOf(getText()).booleanValue();
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read byte element and return the value.
 * @return byte value content of the element.
 */
public byte readByteElement() { // <city>
   return Byte.valueOf(getText()).byteValue();
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read byte array element and return the value in a byte array.
 * @return byte array value content of the element's children.
 */
public byte[] readByteArrayElement() { // <city>
   List nodes = getChildren();
   byte tmp[] = new byte[nodes.size()];
   for (int i = 0; i < nodes.size(); i++) {
      tmp[i] = Byte.parseByte(((JSXMLElement)nodes.get(i)).getText());
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read char element and return the value.
 * @return char value content of the element.
 */
public char readCharElement() { // <city>
   return getText().charAt(0);
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read char array element and return the value in a byte array.
 * @return char array value content of the element's children.
 */
public char[] readCharArrayElement() { // <city>
   List nodes = getChildren();
   char tmp[] = new char[nodes.size()];
   for (int i = 0; i < nodes.size(); i++) {
      tmp[i] = (char)(Integer.parseInt(((JSXMLElement)nodes.get(i)).getText()));
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read int element and return the value.
 * @return int value content of the element.
 */
public int readIntElement() { // <city>
   return Integer.parseInt(getText());
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read int array element and return the value in a byte array.
 * @return int array value content of the element's children.
 */
public int[] readIntArrayElement() { // <city>
   List nodes = getChildren();
   int tmp[] = new int[nodes.size()];
   for (int i = 0; i < nodes.size(); i++) {
      tmp[i] = Integer.parseInt(((JSXMLElement)nodes.get(i)).getText());
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read long element and return the value.
 * @return long value content of the element.
 */
public long readLongElement() { // <city>
   return Long.parseLong(getText());
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read long array element and return the value in a byte array.
 * @return long array value content of the element's children.
 */
public long[] readLongArrayElement() { // <city>
   List nodes = getChildren();
   long tmp[] = new long[nodes.size()];
   for (int i = 0; i < nodes.size(); i++) {
      tmp[i] = Long.parseLong(((JSXMLElement)nodes.get(i)).getText());
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read float element and return the value.
 * @return float value content of the element.
 */
public float readFloatElement() { // <city>
   return Float.parseFloat(getText());
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read float array element and return the value in a byte array.
 * @return float array value content of the element's children.
 */
public float[] readFloatArrayElement() { // <city>
   List nodes = getChildren();
   float tmp[] = new float[nodes.size()];
   for (int i = 0; i < nodes.size(); i++) {
      tmp[i] = Float.parseFloat(((JSXMLElement)nodes.get(i)).getText());
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read double element and return the value.
 * @return double value content of the element.
 */
public double readDoubleElement() { // <city>
   return Double.parseDouble(getText());
} // end-method
    
// --------------------------------------------------------------------------
    
/** Read double array element and return the value in a byte array.
 * @return double array value content of the element's children.
 */
public double[] readDoubleArrayElement() { // <city>
   List nodes = getChildren();
   double tmp[] = new double[nodes.size()];
   for (int i = 0; i < nodes.size(); i++) {
      tmp[i] = Double.parseDouble(((JSXMLElement)nodes.get(i)).getText());
   }
        
   return tmp;
} // end-method

// --------------------------------------------------------------------------
    
/** Read date element and return the Calendar value.
 * @return Calendar value content of the element.
 */
public Calendar readDateElement() {
   GregorianCalendar date = new GregorianCalendar();
   List datenodes = getChildren();
   for (int i = 0; i < datenodes.size(); i++) {
      JSXMLElement node = (JSXMLElement)datenodes.get(i);
      if (node.getName().equals("month")) {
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
        
   return date;
} // end-method

// ==========================================================================

} // end-class

