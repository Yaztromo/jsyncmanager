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
// $Id: DLPRecord.java,v 1.10 2002/12/22 05:34:47 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.Calendar;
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
    
    protected Element createElem(String name, Element toElem, String value) {
        Element tmpelem = getDocument().createElement(name);
        Text valueElem = getDocument().createTextNode(value);
        if (valueElem != null) {
            tmpelem.appendChild(valueElem);
        }
        toElem.appendChild(tmpelem);
        
        return tmpelem;
    }
    
    protected Element createElem(String name, Element toElem, boolean value) {
        return createElem(name, toElem, String.valueOf(value));
    }
    
    protected Element createElem(String name, Element toElem, char value) {
        return createElem(name, toElem, String.valueOf(value));
    }
    
    protected Element createElem(String name, Element toElem, char value[]) {
        return createElem(name, toElem, String.valueOf(value));
    }
    
    protected Element createElem(String name, Element toElem, byte value) {
        return createElem(name, toElem, Byte.toString(value));
    }
    
    protected Element createElem(String name, Element toElem, byte value[]) {
        return createElem(name, toElem, new String(value));
    }
    
    protected Element createElem(String name, Element toElem, int value) {
        return createElem(name, toElem, String.valueOf(value));
    }
    
    protected Element createElem(String name, Element toElem, float value) {
        return createElem(name, toElem, String.valueOf(value));
    }
    
    protected Element createElem(String name, Element toElem, double value) {
        return createElem(name, toElem, String.valueOf(value));
    }
    
    protected Element createElem(String name, Element toElem, long value) {
        return createElem(name, toElem, String.valueOf(value));
    }

    protected Element createElem(String name, Element toElem, StringBuffer value) {
        return createElem(name, toElem, new String(value));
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

            switch (c) {
                case '(':
                    out += "&#x0028;";
                    break;
                case ')':
                    out += "&#x0029;";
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
                    out += c;
                    break;
            }
        }

        return out;
    }
}
