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
// $Id: JSCSVDocument.java,v 1.4 2003/01/04 16:16:47 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.GregorianCalendar;
import java.text.DateFormat;
import java.util.StringTokenizer;
import java.util.Vector;

// ==========================================================================

/** JSCSVDocument class.
 * This class holds a single record of data for a CSV delimited document.
 * Each "cell" in the record will be a double-quoted String 
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/01/04 16:16:47 $.
 * @version $Revision: 1.4 $
 */
  
public class JSCSVDocument extends java.lang.Object {
    /** java.io.File document */
    private Vector document = null;
    private boolean showtitles = false;
    private int datatypes[];
    private String titles[];
    private String separator = ",";
    private BufferedReader reader = null;

    public final static int DATATYPE_ROW = 0;
    public final static int TITLE_ROW = 1;
    public final static int DLPRECORD_COLS = 5;
    
    /** Scan through java.io.File document. */
    public JSCSVDocument() {
    }
    
    /** Create new JSCSVDocument with java.io.File. */
    public JSCSVDocument(java.io.File document) throws java.io.IOException {
        parse(document);
    }
    
    /** Create new JSCSVDocument with java.io.File. */
    public JSCSVDocument(InputStreamReader inputfile) throws  java.io.IOException {
        readDocument(inputfile);
    }
    
    /** Scan through java.io.File document. */
    public void readDocument(InputStreamReader inputfile) throws  java.io.IOException {
        parse(inputfile);
    }

    protected void setElementAt(JSCSVCell cell, int row, int col) {
        int headerrows = (isShowtitles() ? 2 : 1);
            
        if (row >= getDocument().size() - headerrows) {
            getDocument().setSize(row + headerrows);
        }
        if (col >= ((Vector)getDocument().elementAt(DATATYPE_ROW)).size()) {
            ((Vector)getDocument().elementAt(DATATYPE_ROW)).setSize(col);
        }
        if (elementAt(DATATYPE_ROW, col) == null) {
            ((Vector)getDocument().elementAt(DATATYPE_ROW)).setElementAt(new JSCSVCell(JSCSVCell.INT),  col);
        }
        if (col >= ((Vector)getDocument().elementAt(row + headerrows)).size()) {
            ((Vector)getDocument().elementAt(row + headerrows)).setSize(col);
        }
        if (((Vector)getDocument().elementAt(row + headerrows)) == null) {
            getDocument().setElementAt(new Vector(1,1),  row + headerrows);
        }
        ((Vector)getDocument().elementAt(row + headerrows)).setElementAt(cell, col);
    }
    
    protected void setElementAt(JSCSVCell cell, String title, int row, int col) {
        int headerrows = (isShowtitles() ? 2 : 1);

        if (row >= getDocument().size() - headerrows) {
            getDocument().setSize(row + headerrows);
        }
        if (col >= ((Vector)getDocument().elementAt(DATATYPE_ROW)).size()) {
            ((Vector)getDocument().elementAt(DATATYPE_ROW)).setSize(col);
        }
        if (elementAt(DATATYPE_ROW, col) == null) {
            ((Vector)getDocument().elementAt(DATATYPE_ROW)).setElementAt(new JSCSVCell(JSCSVCell.INT),  col);
        }
        if (isShowtitles())
        {
            if (col >= ((Vector)getDocument().elementAt(TITLE_ROW)).size()) {
                ((Vector)getDocument().elementAt(TITLE_ROW)).setSize(col);
            }
            if (elementAt(TITLE_ROW, col) == null || !readStringCell(elementAt(TITLE_ROW, col)).equalsIgnoreCase(title)) {
                ((Vector)getDocument().elementAt(TITLE_ROW)).setElementAt(new JSCSVCell(title),  col);
            }
        }
        if (col >= ((Vector)getDocument().elementAt(row + headerrows)).size()) {
            ((Vector)getDocument().elementAt(row + headerrows)).setSize(col);
        }
        if (((Vector)getDocument().elementAt(row + headerrows)) == null) {
            getDocument().setElementAt(new Vector(1,1),  row + headerrows);
        }
        ((Vector)getDocument().elementAt(row + headerrows)).setElementAt(cell, col);
    }
    
    protected JSCSVCell elementAt(int row, int col) throws ArrayIndexOutOfBoundsException {
        JSCSVCell tmpcell = null;
        if (((Vector)getDocument().elementAt(row)) != null) {
            tmpcell = (JSCSVCell)((Vector)getDocument().elementAt(row)).elementAt(col);
        }
        return tmpcell;
    }
    
    protected void parse() throws java.io.IOException {
        String line = null;
        int rowno = 0;

        do {
            parseRow(reader.readLine());
        } while (line != null);
    }
    
    public void parse(BufferedReader input) throws java.io.IOException {
        reader = input;
        parse();
    }
    
    public void parse(InputStreamReader input) throws java.io.IOException {
        parse(new BufferedReader(input));
    }
    
    public void parse(File input) throws java.io.FileNotFoundException, java.io.IOException  {
        parse(new BufferedReader(new FileReader(input)));
    }
    
    protected void parseTypeRow(String line) {
        int tokenct = 0;
        if (line != null) {
            StringTokenizer st = new StringTokenizer(line, separator);
            
            datatypes = new int[st.countTokens()];

            while (st.hasMoreTokens()) {
                datatypes[tokenct] = Integer.parseInt(st.nextToken());
                ((Vector)getDocument().elementAt(DATATYPE_ROW)).setElementAt(new JSCSVCell(datatypes[tokenct]), tokenct);
                tokenct++;
            }
        }
    }

    protected void parseTitleRow(String line) {
        int tokenct = 0;
        if (line != null) {
            StringTokenizer st = new StringTokenizer(line, separator);
            titles = new String[st.countTokens()];

            while (st.hasMoreTokens()) {
                titles[tokenct] = JSCSVCell.unescapeString(st.nextToken());
                ((Vector)getDocument().elementAt(DATATYPE_ROW)).setElementAt(new JSCSVCell(titles[tokenct]), tokenct);
                tokenct++;
            }
        }
    }

    protected void parseRow(String line) {
        int tokenct = 0;
        if (getDocument().size() == 0) {
            parseTypeRow(line);
        }
        else {
            if (isShowtitles() && getDocument().size() == TITLE_ROW) {
                parseTitleRow(line);
            }
            else {
                int row = getDocument().size();
                if (line != null) {
                    StringTokenizer st = new StringTokenizer(line, separator);

                    while (st.hasMoreTokens()) {
                        if (isShowtitles()) {
                            setElementAt(new JSCSVCell(st.nextToken(), datatypes[tokenct]), titles[tokenct], row, tokenct);
                        }
                        else {
                            setElementAt(new JSCSVCell(st.nextToken(), datatypes[tokenct]), row, tokenct);
                        }
                        
                        tokenct++;
                    }
                }
            }
        }
    }

    public JSCSVCell getCell(int row, int col) {
        return (JSCSVCell)((Vector)document.elementAt(row)).elementAt(col);
    }
    
    public String getValue(int row, int col) {
        return (String)getCell(row, col).getValue();
    }
    
    /** Write out java.io.File document.  */
    public void writeDataTypes(BufferedWriter outputfile) throws java.io.IOException {
        int indent = 0;
        
        for (int col = 0; col < ((Vector)document.elementAt(DATATYPE_ROW)).size(); col++) {
            JSCSVCell element = getCell(DATATYPE_ROW, col);
            if (element != null)
            {
                if (col != 0) {
                    outputfile.write(separator);
                }
                element.write(outputfile);
            }
        }
    }

    /** Write out java.io.File document.  */
    public void writeTitles(BufferedWriter outputfile) throws java.io.IOException {
        int indent = 0;
        
        for (int col = 0; col < ((Vector)document.elementAt(TITLE_ROW)).size(); col++) {
            JSCSVCell element = getCell(TITLE_ROW, col);
            if (element != null)
            {
                if (col != 0) {
                    outputfile.write(separator);
                }
                element.write(outputfile);
            }
        }
    }

    /** Write out java.io.File document.  */
    public void writeDocument(OutputStreamWriter outputfile) throws java.io.IOException {
        BufferedWriter writer = new BufferedWriter(outputfile);
        writeDocument(writer);
    }
    
    /** Write out java.io.File document.  */
    public void writeDocument(BufferedWriter outputfile) throws java.io.IOException {
        writeDataTypes(outputfile);
        
        if (showtitles) {
            writeTitles(outputfile);
        }
        
        for (int row = 0; row < document.size(); row++) {
            for (int col = 0; col < ((Vector)document.elementAt(row)).size(); col++) {
                JSCSVCell element = getCell(row, col);
                if (element != null)
                {
                    if (col != 0) {
                        outputfile.write(separator);
                    }
                    element.write(outputfile);
                }
            }
        }
    }

    /** Getter for property document.
     * @return Value of property document.
     *
     */
    public Vector getDocument() {
        return document;
    }
    
    /** Setter for property document.
     * @param document New value of property document.
     *
     */
    public void setDocument(Vector document) {
        this.document = document;
    }
    
    public String readStringCell(JSCSVCell  node) {
        return node.getValue();
    }
    
    public String[] readStringArrayCell(JSCSVCell  node) {
        StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
        String tmp[] = new String[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = JSCSVCell.unescapeString(st.nextToken());
        }
        
        return tmp;
    }
    
    public GregorianCalendar readCalendarCell(JSCSVCell  node) throws java.text.ParseException {
        DateFormat df = DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.FULL);
        GregorianCalendar tmpcal = new GregorianCalendar(java.util.TimeZone.getDefault(), java.util.Locale.getDefault());
        tmpcal.setTime(df.parse(node.getValue()));

        return tmpcal;
    }
    
    /** Scan through JSCSVCell  named city. */
    public boolean readBooleanCell(JSCSVCell  node) { // <city>
        return node.getValue().equalsIgnoreCase("true");
    }

    /** Scan through JSCSVCell  named city. */
    public byte readByteCell(JSCSVCell  node) { // <city>
        return node.unescapeByte();
    }

    /** Scan through JSCSVCell  named city. */
    public byte[] readByteArrayCell(JSCSVCell  node) { // <city>
        StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
        byte tmp[] = new byte[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = JSCSVCell.unescapeByte(st.nextToken());
        }
        
        return tmp;
    }

    /** Scan through JSCSVCell  named city. */
    public char readCharCell(JSCSVCell  node) { // <city>
        char tmp = 0x00;
        tmp = node.unescapeChar();
        return tmp;
    }

    /** Scan through JSCSVCell  named city. */
    public char[] readCharArrayCell(JSCSVCell  node) { // <city>
        StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
        char tmp[] = new char[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = JSCSVCell.unescapeChar(st.nextToken());
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through JSCSVCell  named city. */
    public int readIntCell(JSCSVCell  node) { // <city>
        return node.unescapeInt();
    }

    // --------------------------------------------------------------------------

    /** Scan through JSCSVCell  named city. */
    public int[] readIntArrayCell(JSCSVCell  node) { // <city>
        StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
        int tmp[] = new int[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = JSCSVCell.unescapeInt(st.nextToken());
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through JSCSVCell  named city. */
    public long readLongCell(JSCSVCell  node) { // <city>
        return node.unescapeLong();
    }

    // --------------------------------------------------------------------------

    /** Scan through JSCSVCell  named city. */
    public long[] readLongArrayCell(JSCSVCell  node) { // <city>
        StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
        long tmp[] = new long[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = JSCSVCell.unescapeLong(st.nextToken());
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through JSCSVCell  named city. */
    public float readFloatCell(JSCSVCell  node) { // <city>
        return node.unescapeFloat();
    }

    // --------------------------------------------------------------------------

    /** Scan through JSCSVCell  named city. */
    public float[] readFloatArrayCell(JSCSVCell  node) { // <city>
        StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
        float tmp[] = new float[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = JSCSVCell.unescapeFloat(st.nextToken());
        }
        
        return tmp;
    }

    // --------------------------------------------------------------------------

    /** Scan through JSCSVCell  named city. */
    public double readDoubleCell(JSCSVCell  node) { // <city>
        double tmp = (double)0.0;
        return node.unescapeDouble();
    }

    // --------------------------------------------------------------------------

    /** Scan through JSCSVCell  named city. */
    public double[] readDoubleArrayCell(JSCSVCell  node) { // <city>
        StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
        double tmp[] = new double[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = JSCSVCell.unescapeDouble(st.nextToken());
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

    /** Getter for property reader.
     * @return Value of property reader.
     *
     */
    public java.io.BufferedReader getReader() {
        return reader;
    }
    
    /** Setter for property reader.
     * @param reader New value of property reader.
     *
     */
    public void setReader(java.io.BufferedReader reader) {
        this.reader = reader;
    }
    
    /** Setter for property reader.
     * @param reader New value of property reader.
     *
     */
    public void setReader(java.io.InputStreamReader reader) {
        this.reader = new BufferedReader(reader);
    }
    
    /** Setter for property reader.
     * @param reader New value of property reader.
     *
     */
    public void setReader(java.io.File file) throws java.io.FileNotFoundException {
        this.reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
    }
    
    /** Getter for property separator.
     * @return Value of property separator.
     *
     */
    public java.lang.String getSeparator() {
        return separator;
    }
    
    /** Setter for property separator.
     * @param separator New value of property separator.
     *
     */
    public void setSeparator(java.lang.String separator) {
        this.separator = separator;
    }
    
    /** Getter for property showtitles.
     * @return Value of property showtitles.
     *
     */
    public boolean isShowtitles() {
        return showtitles;
    }
    
    /** Setter for property showtitles.
     * @param showtitles New value of property showtitles.
     *
     */
    public void setShowtitles(boolean showtitles) {
        this.showtitles = showtitles;
    }
}
