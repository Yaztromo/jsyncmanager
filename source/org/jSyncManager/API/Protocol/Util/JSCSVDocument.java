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
// $Id: JSCSVDocument.java,v 1.4 2003/01/26 04:36:04 dingodave Exp $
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
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/01/26 04:36:04 $.
 * @version $Revision: 1.4 $
 */

public class JSCSVDocument extends java.lang.Object {
    /** java.io.File document */
    private Vector document = null;
    private boolean showtitles = false;
    int headerrows = (isShowtitles() ? 2 : 1);
    private int datatypes[];
    private String titles[];
    private String separator = ",";
    private BufferedReader reader = null;
    
    public final static int DATATYPE_ROW = 0;
    public final static int TITLE_ROW = 1;
    public final static int DLPRECORD_COLS = 5;
    
    // ==========================================================================
    
    /** Scan through java.io.File document. */
    public JSCSVDocument() {
        super();
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSCSVDocument with java.io.File. */
    public JSCSVDocument(java.io.File document) throws java.io.IOException {
        parse(document);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Create new JSCSVDocument with java.io.File. */
    public JSCSVDocument(InputStreamReader inputfile) throws  java.io.IOException {
        readDocument(inputfile);
    } // end-constructor
    
    // ==========================================================================
    
    /** Scan through java.io.File document. */
    public void readDocument(InputStreamReader inputfile) throws  java.io.IOException {
        parse(inputfile);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    protected void setElementAt(JSCSVCell cell, int row, int col) {
        if (row >= getDocument().size()) {
            getDocument().setSize(row + 1);
        }
        if (((Vector)getDocument().elementAt(row)) == null) {
            getDocument().setElementAt(new Vector(1,1), row);
        }
        if (col >= ((Vector)getDocument().elementAt(row)).size()) {
            ((Vector)getDocument().elementAt(row)).setSize(col + 1);
        }
        if (((Vector)getDocument().elementAt(DATATYPE_ROW)) == null) {
            getDocument().setElementAt(new Vector(1,1), DATATYPE_ROW);
        }
        if (col >= ((Vector)getDocument().elementAt(DATATYPE_ROW)).size()) {
            ((Vector)getDocument().elementAt(DATATYPE_ROW)).setSize(col + 1);
        }
        if (elementAt(DATATYPE_ROW, col) == null) {
            ((Vector)getDocument().elementAt(DATATYPE_ROW)).setElementAt(new JSCSVCell(JSCSVCell.INT),  col);
        }
        ((Vector)getDocument().elementAt(row)).setElementAt(cell, col);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    protected void setElementAt(JSCSVCell cell, String title, int row, int col) {
        setElementAt(cell, row,  col);
        if (isShowtitles()) {
            if (((Vector)getDocument()).size() < TITLE_ROW) {
                getDocument().setSize(row + 1);
            }
            if (((Vector)getDocument().elementAt(TITLE_ROW)) == null) {
                getDocument().setElementAt(new Vector(1,1), TITLE_ROW);
            }
            if (col >= ((Vector)getDocument().elementAt(TITLE_ROW)).size()) {
                ((Vector)getDocument().elementAt(TITLE_ROW)).setSize(col + 1);
            }
            if (elementAt(TITLE_ROW, col) == null || !readStringCell(elementAt(TITLE_ROW, col)).equalsIgnoreCase(title)) {
                ((Vector)getDocument().elementAt(TITLE_ROW)).setElementAt(new JSCSVCell(title),  col);
            }
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    protected JSCSVCell elementAt(int row, int col) throws ArrayIndexOutOfBoundsException {
        JSCSVCell tmpcell = null;
        if (getDocument().size() > row &&
        ((Vector)getDocument().elementAt(row)).size() > col &&
        ((Vector)getDocument().elementAt(row)) != null) {
            tmpcell = (JSCSVCell)((Vector)getDocument().elementAt(row)).elementAt(col);
        }
        return tmpcell;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    protected void parse() throws java.io.IOException {
        String line = null;
        
        do {
            parseRow(reader.readLine());
        } while (line != null);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public void parse(BufferedReader input) throws java.io.IOException {
        reader = input;
        parse();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public void parse(InputStreamReader input) throws java.io.IOException {
        parse(new BufferedReader(input));
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public void parse(File input) throws java.io.FileNotFoundException, java.io.IOException  {
        parse(new BufferedReader(new FileReader(input)));
    } // end-method
    
    // --------------------------------------------------------------------------
    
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
    } // end-method
    
    // --------------------------------------------------------------------------
    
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
    } // end-method
    
    // --------------------------------------------------------------------------
    
    protected void parseRow(String line) {
        int tokenct = 0;
        if (getDocument().size() == 0) {
            parseTypeRow(line);
        } else {
            if (isShowtitles() && getDocument().size() == TITLE_ROW) {
                parseTitleRow(line);
            } else {
                int row = getDocument().size();
                if (line != null) {
                    StringTokenizer st = new StringTokenizer(line, separator);
                    
                    while (st.hasMoreTokens()) {
                        if (isShowtitles()) {
                            setElementAt(new JSCSVCell(st.nextToken(), datatypes[tokenct]), titles[tokenct], row - getHeaderrows(), tokenct);
                        } else {
                            setElementAt(new JSCSVCell(st.nextToken(), datatypes[tokenct]), row - getHeaderrows(), tokenct);
                        }
                        tokenct++;
                    }
                }
            }
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public JSCSVCell getCell(int row, int col) {
        JSCSVCell newcell = null;
        
        try
        {
            newcell = (JSCSVCell)((Vector)document.elementAt(row)).elementAt(col);
        }
        catch (NullPointerException exc) {
            System.out.println(exc.getMessage());
            System.out.println("newcell=" + (newcell == null ? "null" : newcell.toString()));
            System.out.println("Row=" + row + "  Col=" + col);
            System.out.println("Rows avail: " + document.size());
            if ( ((Vector)document.elementAt(row)) != null) {
                System.out.println("Cols avail: " + ((Vector)document.elementAt(row)).size());
            }
            else{
                System.out.println("Row is NULL");
            }
            throw(exc);
        }
        return newcell;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public String getValue(int row, int col) {
        return (String)getCell(row, col).getValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Write out java.io.File document.  */
    public void writeDocument(OutputStreamWriter outputfile) throws java.io.IOException {
        BufferedWriter writer = new BufferedWriter(outputfile);
        writeDocument(writer);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Write out java.io.File document.  */
    public void writeDocument(BufferedWriter outputfile) throws java.io.IOException {
        for (int row = 0; row < document.size(); row++) {
            writeDataRow(outputfile, row);
            outputfile.write(System.getProperty("line.separator"));
            outputfile.flush();
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Write out java.io.File document.  */
    public void writeDataRow(BufferedWriter outputfile, int row) throws java.io.IOException {
        int indent = 0;
        
        for (int col = 0; col < ((Vector)document.elementAt(row)).size(); col++) {
            JSCSVCell element = getCell(row, col);
            if (element != null) {
                if (col != 0) {
                    outputfile.write(separator);
                }
                element.write(outputfile);
            }
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Getter for property document.
     * @return Value of property document.
     *
     */
    public Vector getDocument() {
        if (document == null) document = new Vector(1,1);
        return document;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property document.
     * @param document New value of property document.
     *
     */
    public void setDocument(Vector document) {
        this.document = document;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public String readStringCell(JSCSVCell  node) {
        return node.getValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public String[] readStringArrayCell(JSCSVCell  node) {
        StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
        String tmp[] = new String[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = JSCSVCell.unescapeString(st.nextToken());
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public GregorianCalendar readCalendarCell(JSCSVCell  node) throws java.text.ParseException {
        DateFormat df = DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.FULL);
        GregorianCalendar tmpcal = new GregorianCalendar(java.util.TimeZone.getDefault(), java.util.Locale.getDefault());
        tmpcal.setTime(df.parse(node.getValue()));
        
        return tmpcal;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through JSCSVCell  named city. */
    public boolean readBooleanCell(JSCSVCell  node) { // <city>
        return node.getValue().equalsIgnoreCase("true");
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through JSCSVCell  named city. */
    public byte readByteCell(JSCSVCell  node) { // <city>
        return node.unescapeByte();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through JSCSVCell  named city. */
    public byte[] readByteArrayCell(JSCSVCell  node) { // <city>
        StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
        byte tmp[] = new byte[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = JSCSVCell.unescapeByte(st.nextToken());
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through JSCSVCell  named city. */
    public char readCharCell(JSCSVCell  node) { // <city>
        char tmp = 0x00;
        tmp = node.unescapeChar();
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through JSCSVCell  named city. */
    public char[] readCharArrayCell(JSCSVCell  node) { // <city>
        StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
        char tmp[] = new char[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = JSCSVCell.unescapeChar(st.nextToken());
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through JSCSVCell  named city. */
    public int readIntCell(JSCSVCell  node) { // <city>
        return node.unescapeInt();
    } // end-method
    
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
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through JSCSVCell  named city. */
    public long readLongCell(JSCSVCell  node) { // <city>
        return node.unescapeLong();
    } // end-method
    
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
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through JSCSVCell  named city. */
    public float readFloatCell(JSCSVCell  node) { // <city>
        return node.unescapeFloat();
    } // end-method
    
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
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Scan through JSCSVCell  named city. */
    public double readDoubleCell(JSCSVCell  node) { // <city>
        double tmp = (double)0.0;
        return node.unescapeDouble();
    } // end-method
    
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
    } // end-method
    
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
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Escapes any html characters in the input byte.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(byte in) {
        return "&#0x" + Integer.toString(in, 16) + ";";
    } // end-method
    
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
    } // end-method
    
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
        } else {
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
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Escapes any html characters in the input char array.
     *
     * @param in
     * @return StringBuffer
     */
    public String[] escape(char in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++) tmp[i] = escape(in[i]);
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Escapes any html characters in the input integer.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(int in) {
        return "&#0x" + Integer.toString(in, 16) + ";";
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Escapes any html characters in the input integer array.
     *
     * @param in
     * @return String[]
     */
    public String[] escape(int in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++) tmp[i] = "&#0x" + Integer.toString(in[i], 16) + ";";
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Escapes any html characters in the input long.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(long in) {
        return "&#0x" + Long.toString(in, 16) + ";";
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Escapes any html characters in the input long array.
     *
     * @param in
     * @return String[]
     */
    public String[] escape(long in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++)  tmp[i] = "&#0x" + Long.toString(in[i], 16) + ";";
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Escapes any html characters in the input float.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(float in) {
        return "&#0x" + Float.toString(in) + ";";
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Escapes any html characters in the input float array.
     *
     * @param in
     * @return String[]
     */
    public String[] escape(float in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++) tmp[i] = "&#0x" + Float.toString(in[i]) + ";";
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Escapes any html characters in the input double.
     *
     * @param in
     * @return StringBuffer
     */
    public String escape(double in) {
        return "&#0x" + Double.toString(in) + ";";
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Escapes any html characters in the input double array.
     *
     * @param in
     * @return String[]
     */
    public String[] escape(double in[]) {
        String tmp[] = new String[in.length];
        for (int i = 0; i < tmp.length; i++) tmp[i] = "&#0x" + Double.toString(in[i]) + ";";
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Getter for property reader.
     * @return Value of property reader.
     *
     */
    public java.io.BufferedReader getReader() {
        return reader;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property reader.
     * @param reader New value of property reader.
     *
     */
    public void setReader(java.io.BufferedReader reader) {
        this.reader = reader;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property reader.
     * @param reader New value of property reader.
     *
     */
    public void setReader(java.io.InputStreamReader reader) {
        this.reader = new BufferedReader(reader);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property reader.
     * @param reader New value of property reader.
     *
     */
    public void setReader(java.io.File file) throws java.io.FileNotFoundException {
        this.reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Getter for property separator.
     * @return Value of property separator.
     *
     */
    public java.lang.String getSeparator() {
        return separator;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property separator.
     * @param separator New value of property separator.
     *
     */
    public void setSeparator(java.lang.String separator) {
        this.separator = separator;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Getter for property showtitles.
     * @return Value of property showtitles.
     *
     */
    public boolean isShowtitles() {
        return showtitles;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property showtitles.
     * @param showtitles New value of property showtitles.
     *
     */
    public void setShowtitles(boolean showtitles) {
        this.showtitles = showtitles;
        setHeaderrows();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Getter for property headerrows.
     * @return Value of property headerrows.
     *
     */
    public int getHeaderrows() {
        return headerrows;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property headerrows.
     * @param headerrows New value of property headerrows.
     *
     */
    public void setHeaderrows() {
        this.headerrows = (isShowtitles() ? 2 : 1);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public int getRowNo(int recordno) {
        return recordno + getHeaderrows();
    } // end-method
    
    // ==========================================================================
    
} // end-class
