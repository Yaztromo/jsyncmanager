// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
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
// $Id: JSXMLDocument.java,v 1.1 2002/12/30 07:36:49 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.Calendar;
import java.util.Vector;
import org.w3c.dom.*;
import org.xml.sax.*;
/**
 * This is a read/write object that will read, parse, and write a DOM Document object
 *
 * Example:
 * <pre>
 *     javax.xml.parsers.DocumentBuilderFactory builderFactory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
 *     javax.xml.parsers.DocumentBuilder builder = builderFactory.newDocumentBuilder();
 *     org.w3c.dom.Document document = builder.parse (new org.xml.sax.InputSource (???));
 *     <font color="blue">JSXMLDocument scanner = new JSXMLDocument (document);</font>
 *     <font color="blue">scanner.readDocument();</font>
 * </pre>
 *
 * @see org.w3c.dom.Document
 * @see org.w3c.dom.Element
 * @see org.w3c.dom.NamedNodeMap
 *
 */

public class JSXMLDocument extends java.lang.Object {
    /** org.w3c.dom.Document document */
    org.w3c.dom.Document document;
    javax.xml.parsers.DocumentBuilder builder = null;

    /** Scan through org.w3c.dom.Document document. */
    public JSXMLDocument() throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException {
        javax.xml.parsers.DocumentBuilderFactory builderFactory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        builder = builderFactory.newDocumentBuilder();
        builder.setEntityResolver(new org.xml.sax.EntityResolver() {
            public InputSource resolveEntity(java.lang.String publicId, java.lang.String systemId) 
                throws SAXException, java.io.IOException {
                if (publicId.equals("--myDTDpublicID--")) {
                    return new InputSource(new ByteArrayInputStream("<?xml version='1.0' encoding='UTF-8'?>".getBytes()));
                }
                else {
                    return null;
                }
            }
        });
    }
    
    /** Create new JSXMLDocument with org.w3c.dom.Document. */
    public JSXMLDocument(org.w3c.dom.Document document) throws org.xml.sax.SAXException {
        this.document = document;
    }
    
    /** Create new JSXMLDocument with org.w3c.dom.Document. */
    public JSXMLDocument(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        readDocument(inputfile);
    }
    
    /** Scan through org.w3c.dom.Document document. */
    public void readDocument(InputStreamReader inputfile) throws javax.xml.parsers.ParserConfigurationException, org.xml.sax.SAXException, java.io.IOException {
        document = builder.parse (new org.xml.sax.InputSource(inputfile));
    }

    /** Write out org.w3c.dom.Document document.  */
    public void writeDocument(OutputStreamWriter outputfile) throws org.xml.sax.SAXException, java.io.IOException {
        int indent = 0;
        org.w3c.dom.Element element = document.getDocumentElement();
        if (element != null)
        {
            ProcessingInstruction startproc = document.createProcessingInstruction("xml", "version=\"1.0\" encoding=\"UTF-8\"");
            writeProcInstruction(outputfile, startproc, indent);
            writeDocument(outputfile, element, indent);
        }
    }
    
    /** Write out org.w3c.dom.Document document.  */
    public void writeDocument(OutputStreamWriter outputfile, String encoding) throws org.xml.sax.SAXException, java.io.IOException {
        int indent = 0;
        org.w3c.dom.Element element = document.getDocumentElement();
        ProcessingInstruction startproc = document.createProcessingInstruction("xml", "version=\"1.0\"");
        startproc.setData(startproc.getData() + " encoding=\"" + encoding + "\"");
        writeProcInstruction(outputfile, startproc, indent);
        writeDocument(outputfile, element, indent);
    }
    
    /** Write out org.w3c.dom.Element element.  */
    public void writeDocument(OutputStreamWriter outputfile, org.w3c.dom.Element element, int indent) throws org.xml.sax.SAXException, java.io.IOException {
        writeElemTag(outputfile, element, indent);
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    if (element != null) {
                        writeCData(outputfile, (org.w3c.dom.CDATASection)node, indent + 1);
                    }
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    if (element != null) {
                        writeElemTag(outputfile, (org.w3c.dom.Element)node, indent + 1);
                        writeElement(outputfile, (org.w3c.dom.Element)node, indent + 2);
                        writeElemUnTag(outputfile, (org.w3c.dom.Element)node, indent + 1);
                    }
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    if (element != null) {
                        writeProcInstruction(outputfile, (org.w3c.dom.ProcessingInstruction)node, indent + 1);
                    }
                    break;
            }
        }
        writeElemUnTag(outputfile, element, indent );
    }
    
    public void writeElement(OutputStreamWriter outputfile, org.w3c.dom.Element element, int indent) throws java.io.IOException{
        org.w3c.dom.NodeList nodes = element.getChildNodes();
        for (int x = 0; x < nodes.getLength(); x++) {
            org.w3c.dom.Node node = nodes.item(x);
            switch (node.getNodeType()) {
                case org.w3c.dom.Node.ATTRIBUTE_NODE:
                    break;
                case org.w3c.dom.Node.CDATA_SECTION_NODE:
                    if (element != null) {
                        writeCData(outputfile, (org.w3c.dom.CDATASection)node, indent);
                    }
                    break;
                case org.w3c.dom.Node.ELEMENT_NODE:
                    if (element != null) {
                        writeElemTag(outputfile, (org.w3c.dom.Element)node, indent);
                        writeElement(outputfile, (org.w3c.dom.Element)node, indent + 1);
                        writeElemUnTag(outputfile, (org.w3c.dom.Element)node, indent);
                    }
                    break;
                case org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE:
                    if (element != null) {
                        writeProcInstruction(outputfile, (org.w3c.dom.ProcessingInstruction)node, indent);
                    }
                    break;
                case org.w3c.dom.Node.TEXT_NODE:
                    String tmpstr = ((org.w3c.dom.Text)node).getData();
                    if (tmpstr != null) {
                        writeIndent(outputfile, indent);
                        outputfile.write(escape(tmpstr) + "\n");
                    }
                    break;
            }
        }
    }
        
    public void writeProcInstruction(OutputStreamWriter outputfile, org.w3c.dom.ProcessingInstruction element, int indent) throws java.io.IOException{
        writeIndent(outputfile, indent);
        outputfile.write("<?" + element.getTarget() + " " + element.getData() + "?>\n");
    }
    
    public void writeCData(OutputStreamWriter outputfile, org.w3c.dom.CDATASection element, int indent) throws java.io.IOException {
        writeIndent(outputfile, indent);
        outputfile.write("<![CDATA[\n");
        writeIndent(outputfile, indent + 1);
        outputfile.write(element.getData() + "\n");
        writeIndent(outputfile, indent);
        outputfile.write("]]>\n");
    }

    public void writeElemTag(OutputStreamWriter outputfile, org.w3c.dom.Element element, int indent) throws java.io.IOException {
        writeIndent(outputfile, indent);
        outputfile.write("<" + element.getTagName());
        NamedNodeMap attrs = element.getAttributes();
        for (int i = 0; i < attrs.getLength(); i++) {
            if (((org.w3c.dom.Attr)attrs.item(i)).getSpecified()) {
                outputfile.write(" " + ((org.w3c.dom.Attr)attrs.item(i)).getNodeName() + "=\"");
                outputfile.write(((org.w3c.dom.Attr)attrs.item(i)).getValue() + "\"");
            }
        }
        
        /** end of node declaration **/
        outputfile.write(">\n");
    }        
    
    public void writeElemUnTag(OutputStreamWriter outputfile, org.w3c.dom.Element element, int indent) throws java.io.IOException {
        writeIndent(outputfile, indent);
        outputfile.write("</" + element.getTagName() + ">\n");
    }
    
    public void writeIndent(OutputStreamWriter outputfile, int indent) throws java.io.IOException {
        for (int i = 0; i < indent; i++) {
            outputfile.write("\t");
        }
    }
    
    /** Getter for property document.
     * @return Value of property document.
     *
     */
    public org.w3c.dom.Document getDocument() {
        return document;
    }
    
    /** Setter for property document.
     * @param document New value of property document.
     *
     */
    public void setDocument(org.w3c.dom.Document document) {
        this.document = document;
    }
    
    /** Getter for property builder.
     * @return Value of property builder.
     *
     */
    public javax.xml.parsers.DocumentBuilder getBuilder() {
        return builder;
    }
    
    /** Setter for property builder.
     * @param builder New value of property builder.
     *
     */
    public void setBuilder(javax.xml.parsers.DocumentBuilder builder) {
        this.builder = builder;
    }
    
    protected Element createElem(String name, Element toElem) {
        Element tmpelem = getDocument().createElement(name);
        toElem.appendChild(tmpelem);
        return tmpelem;
    }
    
    protected Element createCDataElem(String name, Element toElem, String value) {
        Element tmpelem = getDocument().createElement(name);
        CDATASection valueElem = getDocument().createCDATASection(value);
        if (valueElem != null) {
            tmpelem.appendChild(valueElem);
        }
        toElem.appendChild(tmpelem);
        
        return tmpelem;
    }
    
    protected Element createCDataElemArray(String name, Element toElem, String value[]) {
        Element tmpelem = getDocument().createElement(name);
        for (int i = 0; i < value.length; i++) {
            CDATASection valueElem = getDocument().createCDATASection(value[i]);
            if (valueElem != null) {
                tmpelem.appendChild(valueElem);
            }
        }
        toElem.appendChild(tmpelem);
        
        return tmpelem;
    }
    
    public Element createElem(String name, Element elem, Calendar dateentry) {
        Element tmpelem = createElem(name, elem);
        createElem("dst", tmpelem, dateentry.getTimeZone().useDaylightTime());
        createElem("month", tmpelem, dateentry.get(Calendar.MONTH));
        createElem("dayofmonth", tmpelem, dateentry.get(Calendar.DAY_OF_MONTH));
        createElem("year", tmpelem, dateentry.get(Calendar.YEAR));
        createElem("hour", tmpelem, dateentry.get(Calendar.HOUR));
        createElem("minute", tmpelem, dateentry.get(Calendar.MINUTE));
        createElem("second", tmpelem, dateentry.get(Calendar.SECOND));
        createElem("timezone", tmpelem, dateentry.getTimeZone().getDisplayName());
        
        return tmpelem;
    }

    protected Element createElem(String name, Element toElem, String value) {
        Element tmpelem = getDocument().createElement(name);
        Text valueElem = getDocument().createTextNode(escape(value));
        if (valueElem != null) {
            tmpelem.appendChild(valueElem);
        }
        toElem.appendChild(tmpelem);
        
        return tmpelem;
    }
    
    protected Element createElem(String name, Element toElem, boolean value) {
        return createElem(name, toElem, (value ? "true" : "false"));
    }
    
    protected Element createElem(String name, Element toElem, char value) {
        return createCDataElem(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, char value[]) {
        return createCDataElemArray(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, byte value) {
        return createCDataElem(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, byte value[]) {
        return createCDataElemArray(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, int value) {
        return createCDataElem(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, int value[]) {
        return createCDataElemArray(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, long value) {
        return createCDataElem(name, toElem, escape(value));
    }

    protected Element createElem(String name, Element toElem, long value[]) {
        return createCDataElemArray(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, float value) {
        return createCDataElem(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, float value[]) {
        return createCDataElemArray(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, double value) {
        return createCDataElem(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, double value[]) {
        return createCDataElemArray(name, toElem, escape(value));
    }
    
    protected Element createElem(String name, Element toElem, StringBuffer value) {
        return createElem(name, toElem, new String(value));
    }
    
    public String readStringElement(org.w3c.dom.Node node) {
        return ((org.w3c.dom.Text)node).getData();
    }
    
    public String[] readStringArrayElement(org.w3c.dom.Node node) {
        org.w3c.dom.NodeList nodes = node.getChildNodes();
        String tmp[] = new String[nodes.getLength()];
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Text cdata = (org.w3c.dom.Text)nodes.item(i);
            if (cdata != null && cdata.getNodeType() == org.w3c.dom.Node.TEXT_NODE) {
                tmp[i] = unescapeString(cdata.getData());
            }
            else {
                throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "String Array representations must be in a Text Node"));
            }
        }
        
        return tmp;
    }
    
    /** Scan through org.w3c.dom.Element named city. */
    public boolean readBooleanElement(org.w3c.dom.Node node) { // <city>
        boolean tmp = false;
        if (node != null && node.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
            tmp = ((org.w3c.dom.Text)node).getData().equalsIgnoreCase("true");
        }
        return tmp;
    }

    /** Scan through org.w3c.dom.Element named city. */
    public byte readByteElement(org.w3c.dom.Node node) { // <city>
        byte tmp;
        CDATASection cdata = (CDATASection)node.getFirstChild();
        if (node != null && node.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
            tmp = unescapeByte(cdata.getData());
        }
        else {
            throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Byte representations must be in a CDATA Section Node"));
        }
        return tmp;
    }

    /** Scan through org.w3c.dom.Element named city. */
    public byte[] readByteArrayElement(org.w3c.dom.Node node) { // <city>
        org.w3c.dom.NodeList nodes = node.getChildNodes();
        byte tmp[] = new byte[nodes.getLength()];
        
        for (int i = 0; i < nodes.getLength(); i++) {
            CDATASection cdata = (CDATASection)nodes.item(i);
            if (cdata != null && cdata.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
                tmp = unescapeByteArray(cdata.getData());
            }
            else {
                throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Byte Array representations must be in a CDATA Section Node"));
            }
        }
        
        return tmp;
    }

    /** Scan through org.w3c.dom.Element named city. */
    public char readCharElement(org.w3c.dom.Node node) { // <city>
        CDATASection cdata = (CDATASection)node.getFirstChild();
        char tmp = 0x00;
        if (node != null && node.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
            tmp = unescapeChar(cdata.getData());
        }
        else {
            throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Character representations must be in a CDATA Section Node"));
        }
        return tmp;
    }

    /** Scan through org.w3c.dom.Element named city. */
    public char[] readCharArrayElement(org.w3c.dom.Node node) { // <city>
        org.w3c.dom.NodeList nodes = node.getChildNodes();
        char tmp[] = new char[nodes.getLength()];
        for (int i = 0; i < nodes.getLength(); i++) {
            CDATASection cdata = (CDATASection)nodes.item(i);
            if (cdata != null && cdata.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
                tmp = unescapeCharArray(cdata.getData());
            }
            else {
                throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Character Array representations must be in a CDATA Section Node"));
            }
        }
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through org.w3c.dom.Element named city. */
    public int readIntElement(org.w3c.dom.Node node) { // <city>
        int tmp = 0;
        CDATASection cdata = (CDATASection)node.getFirstChild();
        if (node != null && node.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
            tmp = unescapeInt(cdata.getData());
        }
        else {
            throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Integer representations must be in a CDATA Section Node"));
        }
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through org.w3c.dom.Element named city. */
    public int[] readIntArrayElement(org.w3c.dom.Node node) { // <city>
        org.w3c.dom.NodeList nodes = node.getChildNodes();
        int tmp[] = new int[nodes.getLength()];
        for (int i = 0; i < nodes.getLength(); i++) {
            CDATASection cdata = (CDATASection)nodes.item(i);
            if (cdata != null && cdata.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
                tmp = unescapeIntArray(cdata.getData());
            }
            else {
                throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Integer Array representations must be in a CDATA Section Node"));
            }
        }
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through org.w3c.dom.Element named city. */
    public long readLongElement(org.w3c.dom.Node node) { // <city>
        long tmp = 0;
        CDATASection cdata = (CDATASection)node.getFirstChild();
        if (node != null && node.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
            tmp = unescapeLong(cdata.getData());
        }
        else {
            throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Long representations must be in a CDATA Section Node"));
        }
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through org.w3c.dom.Element named city. */
    public long[] readLongArrayElement(org.w3c.dom.Node node) { // <city>
        org.w3c.dom.NodeList nodes = node.getChildNodes();
        long tmp[] = new long[nodes.getLength()];
        for (int i = 0; i < nodes.getLength(); i++) {
            CDATASection cdata = (CDATASection)nodes.item(i);
            if (cdata != null && cdata.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
                tmp = unescapeLongArray(cdata.getData());
            }
            else {
                throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Long Array representations must be in a CDATA Section Node"));
            }
        }
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through org.w3c.dom.Element named city. */
    public float readFloatElement(org.w3c.dom.Node node) { // <city>
        float tmp = (float)0.0;
        CDATASection cdata = (CDATASection)node.getFirstChild();
        if (node != null && node.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
            tmp = unescapeFloat(cdata.getData());
        }
        else {
            throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Float representations must be in a CDATA Section Node"));
        }
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through org.w3c.dom.Element named city. */
    public float[] readFloatArrayElement(org.w3c.dom.Node node) { // <city>
        org.w3c.dom.NodeList nodes = node.getChildNodes();
        float tmp[] = new float[nodes.getLength()];
        for (int i = 0; i < nodes.getLength(); i++) {
            CDATASection cdata = (CDATASection)nodes.item(i);
            if (cdata != null && cdata.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
                tmp = unescapeFloatArray(cdata.getData());
            }
            else {
                throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Float Array representations must be in a CDATA Section Node"));
            }
        }
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through org.w3c.dom.Element named city. */
    public double readDoubleElement(org.w3c.dom.Node node) { // <city>
        double tmp = (double)0.0;
        CDATASection cdata = (CDATASection)node.getFirstChild();
        if (node != null && node.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
            tmp = unescapeDouble(cdata.getData());
        }
        else {
            throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Double representations must be in a CDATA Section Node"));
        }
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through org.w3c.dom.Element named city. */
    public double[] readDoubleArrayElement(org.w3c.dom.Node node) { // <city>
        org.w3c.dom.NodeList nodes = node.getChildNodes();
        double tmp[] = new double[nodes.getLength()];
        for (int i = 0; i < nodes.getLength(); i++) {
            CDATASection cdata = (CDATASection)nodes.item(i);
            if (cdata != null && cdata.getNodeType() == org.w3c.dom.Node.CDATA_SECTION_NODE) {
                tmp = unescapeDoubleArray(cdata.getData());
            }
            else {
                throw(new org.w3c.dom.DOMException(DOMException.HIERARCHY_REQUEST_ERR, "Double Array representations must be in a CDATA Section Node"));
            }
        }
        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input string.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(String in) {
        String out = new String();

        for (int i = 0; i < in.length(); i++) {
            char c = in.charAt(i);

            out += escape(c);
        }

        return out;
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input byte.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(byte in) {
        return "&#0x" + Integer.toString(in, 16) + ";";
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input byte array.
     *
     * @param in
     * @return StringBuffer
     */
    public String[] escape(byte in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = escape(in[i]);
        }

        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input char.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(char in) {
        String out = new String();

        if (in < 32 || in > 126) {
            out += "&#0x" + Integer.toString(in, 16) + ";";
        }
        else {
            switch (in) {
                case '(':
                    out += "&#0x0028;";
                    break;
                case ')':
                    out += "&#0x0029;";
                    break;
                case '<':
                    out += "&lt;";
                    break;
                case '>':
                    out += "&gt;";
                    break;
                case '&':
                    out += "&amp;";
                    break;
                case '"':
                    out += "&quot;";
                    break;
                default:
                    out += in;
                    break;
            }
        }

        return out;
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input char array.
     *
     * @param in
     * @return StringBuffer
     */
    public String[] escape(char in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = escape(in[i]);
        }

        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input integer.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(int in) {
        return "&#0x" + Integer.toString(in, 16) + ";";
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input integer array.
     *
     * @param in
     * @return String[]
     */
    public String[] escape(int in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = "&#0x" + Integer.toString(in[i], 16) + ";";
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input long.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(long in) {
        return "&#0x" + Long.toString(in, 16) + ";";
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input long array.
     *
     * @param in
     * @return String[]
     */
    public String[] escape(long in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = "&#0x" + Long.toString(in[i], 16) + ";";
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input float.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(float in) {
        return "&#0x" + Float.toString(in) + ";";
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input float array.
     *
     * @param in
     * @return String[]
     */
    public String[] escape(float in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = "&#0x" + Float.toString(in[i]) + ";";
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input double.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(double in) {
        return "&#0x" + Double.toString(in) + ";";
    }

    // --------------------------------------------------------------------------

    /**
     * Escapes any html characters in the input double array.
     *
     * @param in
     * @return String[]
     */
    public String[] escape(double in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = "&#0x" + Double.toString(in[i]) + ";";
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    public String unescapeString(String input) {
        return new String(unescapeCharArray(input));
    }    
    
    public String[] unescapeStringArray(String input[]) {
        String tmp[] = new String[input.length];

        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = unescapeString(input[i]);
        }
        
        return tmp;
}

    /**
     * Converts the input String to a byte.
     *
     * @param in
     * @return byte
     */
    public byte unescapeByte(String input) throws NumberFormatException {
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x")) {
            throw (new NumberFormatException("Input to JSXMLDocument.unescapeByte(String) should be in the format \"&#0x<hex>;\""));
        }
        return Byte.valueOf(input.substring(4, input.length() - 1), 16).byteValue();
    }

    /**
     * Converts the input String to a byte.
     *
     * @param in
     * @return StringBuffer
     */
    public byte[] unescapeByteArray(String input) throws NumberFormatException {
        byte tmp[];
        String tmpstr = input.trim();
        Vector vtmpstr = new Vector(1,1);
        int lastctr = 0;
        int ctr = 0;
        
        while (lastctr != input.length()) {
            if (tmpstr.substring(0, 4).equalsIgnoreCase("&#0x")) {
                int index = tmpstr.indexOf(";");
                vtmpstr.addElement(new Byte(unescapeByte(tmpstr.substring(0, index + 1))));
                tmpstr = tmpstr.substring(index + 1);
                lastctr = index + 1;
            }
            else
            {
                throw (new NumberFormatException("Input to JSXMLDocument.unescapeByteArray(String) should be in the format [\"&#0x<hex>;\"]*"));
            }
        }
        
        tmp = new byte[vtmpstr.size()];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = ((Byte)vtmpstr.elementAt(i)).byteValue();
        }
        
        return tmp;
    }

    /**
     * Converts the input String to a char type.
     *
     * @param in
     * @return StringBuffer
     */
    public char unescapeChar(String input) {
        char tmp = (char)0;
        if (input.substring(0, 4).equalsIgnoreCase("&#0x")) {
            tmp = (char)Integer.parseInt(input.substring(4, input.length() - 1), 16);
        }
        else {
            tmp = input.charAt(0);
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a byte.
     *
     * @param in
     * @return char[]
     */
    public char[] unescapeCharArray(String input) throws NumberFormatException {
        char tmp[];
        String tmpstr = input;
        Vector vtmpstr = new Vector(1,1);
        int lastctr = 0;
        int ctr = 0;
        
        while (lastctr != tmpstr.length()) {
            if (tmpstr.substring(0, 4).equalsIgnoreCase("&#0x")) {
                int index = tmpstr.indexOf(";");
                vtmpstr.addElement(new Character(unescapeChar(tmpstr.substring(0, index + 1))));
                tmpstr = tmpstr.substring(index + 1);
                lastctr = index + 1;
            }
            else
            {
                vtmpstr.addElement(new Character(tmpstr.charAt(0)));
                tmpstr = tmpstr.substring(1);
                lastctr += 1;
            }
        }
        
        tmp = new char[vtmpstr.size()];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = (char)((Character)vtmpstr.elementAt(i)).charValue();
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a byte.
     *
     * @param in
     * @return int
     */
    public int unescapeInt(String input) throws NumberFormatException {
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x")) {
            throw (new NumberFormatException("Input to JSXMLDocument.unescapeInt(String) should be in the format \"&#0x<hex>;\""));
        }
        return Integer.valueOf(input.substring(4, input.length() - 1), 16).intValue();
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a int array.
     *
     * @param in
     * @return int[]
     */
    public int[] unescapeIntArray(String input) throws NumberFormatException {
        int tmp[];
        String tmpstr = input.trim();
        Vector vtmpstr = new Vector(1,1);
        int lastctr = 0;
        int ctr = 0;
        
        while (lastctr != tmpstr.length()) {
            if (tmpstr.substring(0, 4).equalsIgnoreCase("&#0x")) {
                int index = tmpstr.indexOf(";");
                vtmpstr.addElement(new Integer(unescapeInt(tmpstr.substring(0, index + 1))));
                tmpstr = tmpstr.substring(index + 1);
                lastctr = index + 1;
            }
            else
            {
                throw (new NumberFormatException("Input to JSXMLDocument.unescapeInt(String) should be in the format [\"&#0x<hex>;\"]*"));
            }
        }
        
        tmp = new int[vtmpstr.size()];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = (int)((Integer)vtmpstr.elementAt(i)).intValue();
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a long.
     *
     * @param in
     * @return long
     */
    public long unescapeLong(String input) throws NumberFormatException {
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x")) {
            throw (new NumberFormatException("Input to JSXMLDocument.unescapeLong(String) should be in the format \"&#0x<hex>;\""));
        }
        return Long.valueOf(input.substring(4, input.length() - 1), 16).longValue();
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a long array.
     *
     * @param in
     * @return long[]
     */
    public long[] unescapeLongArray(String input) throws NumberFormatException {
        long tmp[];
        String tmpstr = input.trim();
        Vector vtmpstr = new Vector(1,1);
        int lastctr = 0;
        int ctr = 0;
        
        while (lastctr != tmpstr.length()) {
            if (tmpstr.substring(0, 4).equalsIgnoreCase("&#0x")) {
                int index = tmpstr.indexOf(";");
                vtmpstr.addElement(new Long(unescapeLong(tmpstr.substring(0, index + 1))));
                tmpstr = tmpstr.substring(index + 1);
                lastctr = index + 1;
            }
            else
            {
                throw (new NumberFormatException("Input to JSXMLDocument.unescapeInt(String) should be in the format [\"&#0x<hex>;\"]*"));
            }
        }
        
        tmp = new long[vtmpstr.size()];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = (long)((Long)vtmpstr.elementAt(i)).longValue();
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a float.
     *
     * @param in
     * @return float
     */
    public float unescapeFloat(String input) throws NumberFormatException {
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x")) {
            throw (new NumberFormatException("Input to JSXMLDocument.unescapeFloat(String) should be in the format \"&#0x<hex>;\""));
        }
        return Float.valueOf(input.substring(4, input.length() - 1)).floatValue();
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a float array.
     *
     * @param in
     * @return float[]
     */
    public float[] unescapeFloatArray(String input) throws NumberFormatException {
        float tmp[];
        String tmpstr = input.trim();
        Vector vtmpstr = new Vector(1,1);
        int lastctr = 0;
        int ctr = 0;
        
        while (lastctr != tmpstr.length()) {
            if (tmpstr.substring(0, 4).equalsIgnoreCase("&#0x")) {
                int index = tmpstr.indexOf(";");
                vtmpstr.addElement(new Float(unescapeFloat(tmpstr.substring(0, index + 1))));
                tmpstr = tmpstr.substring(index + 1);
                lastctr = index + 1;
            }
            else
            {
                throw (new NumberFormatException("Input to JSXMLDocument.unescapeFloat(String) should be in the format [\"&#0x<hex>;\"]*"));
            }
        }
        
        tmp = new float[vtmpstr.size()];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = (float)((Float)vtmpstr.elementAt(i)).floatValue();
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a double.
     *
     * @param in
     * @return double
     */
    public double unescapeDouble(String input) throws NumberFormatException {
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x")) {
            throw (new NumberFormatException("Input to JSXMLDocument.unescapeDouble(String) should be in the format \"&#0x<hex>;\""));
        }
        return Double.valueOf(input.substring(4, input.length() - 1)).doubleValue();
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a double array.
     *
     * @param in
     * @return double[]
     */
    public double[] unescapeDoubleArray(String input) throws NumberFormatException {
        double tmp[];
        String tmpstr = input.trim();
        Vector vtmpstr = new Vector(1,1);
        int lastctr = 0;
        int ctr = 0;
        
        while (lastctr != tmpstr.length()) {
            if (tmpstr.substring(0, 4).equalsIgnoreCase("&#0x")) {
                int index = tmpstr.indexOf(";");
                vtmpstr.addElement(new Double(unescapeDouble(tmpstr.substring(0, index + 1))));
                tmpstr = tmpstr.substring(index + 1);
                lastctr = index + 1;
            }
            else
            {
                throw (new NumberFormatException("Input to JSXMLDocument.unescapeDoubleArray(String) should be in the format [\"&#0x<hex>;\"]*"));
            }
        }
        
        tmp = new double[vtmpstr.size()];
        for (int i = 0; i < tmp.length; i++) {
            tmp[i] = (double)((Double)vtmpstr.elementAt(i)).doubleValue();
        }
        
        return tmp;
    }
}
