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
// $Id$
// --------------------------------------------------------------------------

/*
 * JSXMLElement.java
 *
 * Created on March 4, 2003, 9:31 AM
 */

package org.jSyncManager.API.Protocol.Util;

import org.jdom.*;
import java.util.*;
/**
 *
 * @author  dingodave
 */
public class JSXMLElement extends org.jdom.Element {
    
    /** Creates a new instance of JSXMLElement */
    public JSXMLElement() {
        super();
    }
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSXMLElement */
    public JSXMLElement(String name) {
        super(name);
    }
    
    // --------------------------------------------------------------------------
    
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
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, String value) {
        this(name);
        this.setText(value);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, String value[]) {
        this(name);
        for (int i = 0; i < value.length; i++) {
            this.addContent(new JSXMLElement(name + i, value[i]));
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, boolean value) {
        this(name, (value ? "true" : "false"));
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, char value) {
        this(name, String.valueOf((new Integer(value)).intValue()));
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, char value[]) {
        this(name);
        for (int i = 0; i < value.length; i++) {
            this.addContent(new JSXMLElement(name + i, String.valueOf(value[i])));
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, byte value) {
        this(name, String.valueOf(value));
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, byte value[]) {
        this(name);
        for (int i = 0; i < value.length; i++) {
            this.addContent(new JSXMLElement(name + i, String.valueOf(value[i])));
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, int value) {
        this(name, String.valueOf(value));
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, int value[]) {
        this(name);
        for (int i = 0; i < value.length; i++) {
            this.addContent(new JSXMLElement(name + i, String.valueOf(value[i])));
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, long value) {
        this(name, String.valueOf(value));
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, long value[]) {
        this(name);
        for (int i = 0; i < value.length; i++) {
            this.addContent(new JSXMLElement(String.valueOf(value[i])));
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, float value) {
        this(name, String.valueOf(value));
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, float value[]) {
        this(name);
        for (int i = 0; i < value.length; i++) {
            this.addContent(new JSXMLElement(String.valueOf(value[i])));
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, double value) {
        this(name, String.valueOf(value));
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, double value[]) {
        this(name);
        for (int i = 0; i < value.length; i++) {
            this.addContent(new JSXMLElement(String.valueOf(value[i])));
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSXMLElement(String name, StringBuffer value) {
        this(name, new String(value));
    } // end-method
    
    // ==========================================================================
    
    public String[] readStringArrayElement() {
        List nodes = getChildren();
        String tmp[] = new String[nodes.size()];
        for (int i = 0; i < nodes.size(); i++) {
            tmp[i] = ((JSXMLElement)nodes.get(i)).getText();
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public boolean readBooleanElement() { // <city>
        boolean tmp = false;
        tmp = Boolean.valueOf(getText()).booleanValue();
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public byte readByteElement() { // <city>
        return Byte.valueOf(getText()).byteValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public byte[] readByteArrayElement() { // <city>
        List nodes = getChildren();
        byte tmp[] = new byte[nodes.size()];
        for (int i = 0; i < nodes.size(); i++) {
            tmp[i] = Byte.parseByte(((JSXMLElement)nodes.get(i)).getText());
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public char readCharElement() { // <city>
        return getText().charAt(0);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public char[] readCharArrayElement() { // <city>
        List nodes = getChildren();
        char tmp[] = new char[nodes.size()];
        for (int i = 0; i < nodes.size(); i++) {
            tmp[i] = (char)(Integer.parseInt(((JSXMLElement)nodes.get(i)).getText()));
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public int readIntElement() { // <city>
        return Integer.parseInt(getText());
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public int[] readIntArrayElement() { // <city>
        List nodes = getChildren();
        int tmp[] = new int[nodes.size()];
        for (int i = 0; i < nodes.size(); i++) {
            tmp[i] = Integer.parseInt(((JSXMLElement)nodes.get(i)).getText());
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public long readLongElement() { // <city>
        return Long.parseLong(getText());
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public long[] readLongArrayElement() { // <city>
        List nodes = getChildren();
        long tmp[] = new long[nodes.size()];
        for (int i = 0; i < nodes.size(); i++) {
            tmp[i] = Long.parseLong(((JSXMLElement)nodes.get(i)).getText());
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public float readFloatElement() { // <city>
        return Float.parseFloat(getText());
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public float[] readFloatArrayElement() { // <city>
        List nodes = getChildren();
        float tmp[] = new float[nodes.size()];
        for (int i = 0; i < nodes.size(); i++) {
            tmp[i] = Float.parseFloat(((JSXMLElement)nodes.get(i)).getText());
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public double readDoubleElement() { // <city>
        return Double.parseDouble(getText());
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through org.jdom.Element named city. */
    public double[] readDoubleArrayElement() { // <city>
        List nodes = getChildren();
        double tmp[] = new double[nodes.size()];
        for (int i = 0; i < nodes.size(); i++) {
            tmp[i] = Double.parseDouble(((JSXMLElement)nodes.get(i)).getText());
        }
        
        return tmp;
    } // end-method

    // --------------------------------------------------------------------------
    
    /** Scan through org.w3c.dom.Document document. */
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
}
