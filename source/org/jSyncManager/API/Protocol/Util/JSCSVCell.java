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

import java.lang.*;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.StringTokenizer;
import java.util.Vector;

// ==========================================================================

/** JSCSVDocument class.
 * This class holds a single cell of data for a CSV delimited document.
 * In the event that a cell contains more than one data item (byte[], int[], etc)
 * &nbsp;&nbsp;the value will be the concatenation of the encoded string values 
 * for all the data items.
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/01/04 16:16:47 $.
 * @version $Revision: 1.4 $
 */
  
public class JSCSVCell extends java.lang.Object implements java.io.Serializable {
    /** 
     * Data type description array
     * <br>Gives the data type of the JSCSVCell
     */
    public final static int STRING = 0;
    public final static int CHAR = 1;
    public final static int BYTE = 2;
    public final static int INT = 3;
    public final static int FLOAT = 4;
    public final static int LONG = 5;
    public final static int DOUBLE = 6;
    public final static int STRINGARRAY = 7;
    public final static int CHARARRAY = 8;
    public final static int BYTEARRAY = 9;
    public final static int INTARRAY = 10;
    public final static int LONGARRAY = 11;
    public final static int FLOATARRAY = 12;
    public final static int DOUBLEARRAY = 13;
    public final static int DATE = 14;
    /** 
     * Data type description array
     * <br>Gives the data type of the JSCSVCell
     */
    private final static String data_descr[] = {
        "String", "char", "byte", "int", "long", "double",
        "String[]", "char[]", "byte[]", "int[]", "long[]", "double[]", "Date"
    };
    
    // name is effectively the title when the JSCSVDocument requires a title row at the 
    // beginning of the document
    // All binary values will be encoded using the "&#0x<hex>;" XML-compatible encoding
    private String value = null;
    private static String valueseparator = "\n";
    private int type = 0;
    
    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell */
    public JSCSVCell() {
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell(String value) {
        setValue(escape(value));
        setType(STRING);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell from an unparsed String
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     * @param newtype - Type of data contained in the cell
     */
    public JSCSVCell(String value, int newtype) {
        setValue(escape(value));
        setType(newtype);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell(char value) {
        setValue(escape(value));
        setType(CHAR);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell(char value[]) {
        String tmpstr = new String();
        
        for (int i = 0; i < value.length; i++) {
            tmpstr += escape(value);
        }
        setValue(tmpstr);
        setType(CHARARRAY);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell(byte value) {
        setValue(escape(value));
        setType(BYTE);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell(byte value[]) {
        String tmpstr = new String();
        
        for (int i = 0; i < value.length; i++) {
            tmpstr += escape(value);
        }
        setValue(tmpstr);
        setType(BYTEARRAY);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell( int value) {
        setValue(escape(value));
        setType(INT);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell( int value[]) {
        String tmpstr = new String();
        
        for (int i = 0; i < value.length; i++) {
            tmpstr += escape(value);
        }
        setValue(tmpstr);
        setType(INTARRAY);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell( long value) {
        setValue(escape(value));
        setType(LONG);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell( long value[]) {
        String tmpstr = new String();
        
        for (int i = 0; i < value.length; i++) {
            tmpstr += escape(value);
        }
        setValue(tmpstr);
        setType(LONGARRAY);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell( float value) {
        setValue(escape(value));
        setType(FLOAT);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell( float value[]) {
        String tmpstr = new String();
        
        for (int i = 0; i < value.length; i++) {
            tmpstr += escape(value);
        }
        setValue(tmpstr);
        setType(FLOATARRAY);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell( double value) {
        setValue(escape(value));
        setType(DOUBLE);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell 
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell( double value[]) {
        String tmpstr = new String();
        
        for (int i = 0; i < value.length; i++) {
            tmpstr += escape(value);
        }
        setValue(tmpstr);
        setType(DOUBLEARRAY);
    }

    // --------------------------------------------------------------------------

    /** Creates a new instance of JSCSVCell from a Calendar type
     *
     * @param value - Value of JSCSVCell instance (encoded if binary)
     */
    public JSCSVCell(GregorianCalendar dateentry) {
        DateFormat df = DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.FULL);
        String tmpstr = df.format(dateentry.getTime());
        setValue(tmpstr);
        setType(DATE);
    }

    // --------------------------------------------------------------------------

    /**
     * Writes the cell to the output stream
     *
     * @param output - BufferedOutput stream to be written to
     */
    // --------------------------------------------------------------------------
    public void write(java.io.BufferedWriter output) {
        String tmpstr = new String("\"");
        tmpstr += getValue();
        tmpstr += "\"";
    }
    
    /**
     * Escapes any html characters in the input string.
     *
     * @param in String to be escaped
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

    public String unescapeString() {
        return new String(unescapeCharArray());
    }    
    
    public static String unescapeString(String input) {
        return new String(unescapeCharArray(input));
    }    
    
    public String[] unescapeStringArray() {
        StringTokenizer st = new StringTokenizer(getValue(), JSCSVCell.getValueseparator());
        String tmp[] = new String[st.countTokens()];
        
        for (int i = 0; i < tmp.length; i++) {
            int tokenct = 0;

            while (st.hasMoreTokens()) {
                tmp[tokenct++] = unescapeString(st.nextToken());
            }
        }
        
        return tmp;
    }

    /**
     * Converts the input String to a byte.
     *
     * @param in
     * @return byte
     */
    public byte unescapeByte() throws NumberFormatException {
        if (!getValue().substring(0, 4).equalsIgnoreCase("&#0x") || getValue().indexOf(";", 4) == -1) {
            throw (new NumberFormatException("Input to JSCSVDocument.unescapeByte(String) should be in the format \"&#0x<hex>;\""));
        }
        return Byte.valueOf(getValue().substring(4, getValue().length() - 1), 16).byteValue();
    }

    /**
     * Converts the input String to a byte.
     *
     * @param in
     * @return byte
     */
    public static byte unescapeByte(String input) throws NumberFormatException {
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x") || input.indexOf(";", 4) == -1) {
            throw (new NumberFormatException("Input to JSCSVDocument.unescapeByte(String) should be in the format \"&#0x<hex>;\""));
        }
        return Byte.valueOf(input.substring(4, input.length() - 1), 16).byteValue();
    }

    /**
     * Converts the input String to a byte.
     *
     * @param in
     * @return StringBuffer
     */
    public byte[] unescapeByteArray() throws NumberFormatException {
        StringTokenizer st = new StringTokenizer(getValue(), JSCSVCell.getValueseparator());
        byte tmp[] = new byte[st.countTokens()];
        int tokenct = 0;
        
        while (st.hasMoreTokens()) {
            tmp[tokenct++] = unescapeByte(st.nextToken());
        }
        
        return tmp;
    }

    /**
     * Converts the input String to a char type.
     *
     * @param in
     * @return StringBuffer
     */
    public char unescapeChar() {
        char tmp = (char)0;
        if (!getValue().substring(0, 4).equalsIgnoreCase("&#0x") || getValue().indexOf(";", 4) == -1) {
            tmp = (char)Integer.parseInt(getValue().substring(4, getValue().length() - 1), 16);
        }
        else {
            tmp = getValue().charAt(0);
        }
        
        return tmp;
    }

    /**
     * Converts the input String to a char type.
     *
     * @param in
     * @return StringBuffer
     */
    public static char unescapeChar(String input) {
        char tmp = (char)0;
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x") || input.indexOf(";", 4) == -1) {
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
    public char[] unescapeCharArray() throws NumberFormatException {
        StringTokenizer st = new StringTokenizer(getValue(), JSCSVCell.getValueseparator());
        char tmp[] = new char[st.countTokens()];
        int tokenct = 0;

        while (st.hasMoreTokens()) {
            tmp[tokenct++] = unescapeChar(st.nextToken());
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
    public static char[] unescapeCharArray(String input) throws NumberFormatException {
        StringTokenizer st = new StringTokenizer(input, JSCSVCell.getValueseparator());
        char tmp[] = new char[st.countTokens()];
        int tokenct = 0;

        while (st.hasMoreTokens()) {
            tmp[tokenct++] = unescapeChar(st.nextToken());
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
    public int unescapeInt() throws NumberFormatException {
        if (!getValue().substring(0, 4).equalsIgnoreCase("&#0x") || getValue().indexOf(";", 4) == -1) {
            throw (new NumberFormatException("Input to JSCSVDocument.unescapeInt(String) should be in the format \"&#0x<hex>;\""));
        }
        return Integer.valueOf(getValue().substring(4, getValue().length() - 1), 16).intValue();
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a byte.
     *
     * @param in
     * @return int
     */
    public static int unescapeInt(String input) throws NumberFormatException {
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x") || input.indexOf(";", 4) == -1) {
            throw (new NumberFormatException("Input to JSCSVDocument.unescapeInt(String) should be in the format \"&#0x<hex>;\""));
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
    public int[] unescapeIntArray() throws NumberFormatException {
        StringTokenizer st = new StringTokenizer(getValue(), JSCSVCell.getValueseparator());
        int tmp[] = new int[st.countTokens()];
        int tokenct = 0;

        while (st.hasMoreTokens()) {
            tmp[tokenct++] = unescapeInt(st.nextToken());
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
    public long unescapeLong() throws NumberFormatException {
        if (!getValue().substring(0, 4).equalsIgnoreCase("&#0x") || getValue().indexOf(";", 4) == -1) {
            throw (new NumberFormatException("Input to JSCSVDocument.unescapeLong(String) should be in the format \"&#0x<hex>;\""));
        }
        return Long.valueOf(getValue().substring(4, getValue().length() - 1), 16).longValue();
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a long.
     *
     * @param in
     * @return long
     */
    public static long unescapeLong(String input) throws NumberFormatException {
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x") || input.indexOf(";", 4) == -1) {
            throw (new NumberFormatException("Input to JSCSVDocument.unescapeLong(String) should be in the format \"&#0x<hex>;\""));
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
    public long[] unescapeLongArray() throws NumberFormatException {
        StringTokenizer st = new StringTokenizer(getValue(), JSCSVCell.getValueseparator());
        long tmp[] = new long[st.countTokens()];
        int tokenct = 0;

        while (st.hasMoreTokens()) {
            tmp[tokenct++] = unescapeLong(st.nextToken());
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
    public float unescapeFloat() throws NumberFormatException {
        if (!getValue().substring(0, 4).equalsIgnoreCase("&#0x") || getValue().indexOf(";", 4) == -1) {
            throw (new NumberFormatException("Input to JSCSVDocument.unescapeFloat(String) should be in the format \"&#0x<hex>;\""));
        }
        return Float.valueOf(getValue().substring(4, getValue().length() - 1)).floatValue();
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a float.
     *
     * @param in
     * @return float
     */
    public static float unescapeFloat(String input) throws NumberFormatException {
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x") || input.indexOf(";", 4) == -1) {
            throw (new NumberFormatException("Input to JSCSVDocument.unescapeFloat(String) should be in the format \"&#0x<hex>;\""));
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
    public float[] unescapeFloatArray() throws NumberFormatException {
        StringTokenizer st = new StringTokenizer(getValue(), JSCSVCell.getValueseparator());
        float tmp[] = new float[st.countTokens()];
        int tokenct = 0;

        while (st.hasMoreTokens()) {
            tmp[tokenct++] = unescapeFloat(st.nextToken());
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
    public double unescapeDouble() throws NumberFormatException {
        if (!getValue().substring(0, 4).equalsIgnoreCase("&#0x") || getValue().indexOf(";", 4) == -1) {
            throw (new NumberFormatException("Input to JSCSVDocument.unescapeDouble(String) should be in the format \"&#0x<hex>;\""));
        }
        return Double.valueOf(getValue().substring(4, getValue().length() - 1)).doubleValue();
    }

    // --------------------------------------------------------------------------

    /**
     * Converts the input String to a double.
     *
     * @param in
     * @return double
     */
    public static double unescapeDouble(String input) throws NumberFormatException {
        if (!input.substring(0, 4).equalsIgnoreCase("&#0x") || input.indexOf(";", 4) == -1) {
            throw (new NumberFormatException("Input to JSCSVDocument.unescapeDouble(String) should be in the format \"&#0x<hex>;\""));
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
    public double[] unescapeDoubleArray() throws NumberFormatException {
        StringTokenizer st = new StringTokenizer(getValue(), JSCSVCell.getValueseparator());
        double tmp[] = new double[st.countTokens()];
        int tokenct = 0;

        while (st.hasMoreTokens()) {
            tmp[tokenct++] = unescapeDouble(st.nextToken());
        }
        
        return tmp;
    }
    
    /** Getter for property value.
     * @return Value of property value.
     *
     */
    public java.lang.String getValue() {
        return value;
    }
    
    /** Setter for property value.
     * @param value New value of property value.
     *
     */
    public void setValue(java.lang.String value) {
        this.value = value;
    }
    
    /** Getter for property type.
     * @return Value of property type.
     *
     */
    public int getType() {
        return type;
    }
    
    /** Setter for property type.
     * @param type New value of property type.
     *
     */
    public void setType(int type) {
        this.type = type;
    }

    public String getDataDescr(int datatype) {
        return data_descr[datatype];
    }

    /** Getter for property valueseparator.
     * @return Value of property valueseparator.
     *
     */
    public static java.lang.String getValueseparator() {
        return valueseparator;
    }
    
    /** Setter for property valueseparator.
     * @param valueseparator New value of property valueseparator.
     *
     */
    public void setValueseparator(java.lang.String valueseparator) {
        this.valueseparator = valueseparator;
    }
}
