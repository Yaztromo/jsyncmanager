// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: JSCSVCell.java,v 3.3 2004/07/14 03:49:49 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.text.DateFormat;
import java.util.GregorianCalendar;

// ==========================================================================

/** A class for holding a single cell of data for a CSV delimited document.
 * This class holds a single cell of data for a CSV delimited document.
 * In the event that a cell contains more than one data item (byte[], int[], etc)
 * &nbsp;&nbsp;the value will be the concatenation of the encoded string values
 * for all the data items.
 * All binary values will be encoded using the "0x<hex>;" XML-compatible encoding.
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/07/14 03:49:49 $.
 * @version $Revision: 3.3 $
 */

public class JSCSVCell extends java.lang.Object implements java.io.Serializable {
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
    public final static int BOOLEAN = 14;
    public final static int DATE = 15;
    
    /** Data type description array.
     * <br>Gives the data type of the JSCSVCell.
     */
    private final static String data_descr[] = {
        "String", "char", "byte", "int", "long", "double",
        "String[]", "char[]", "byte[]", "int[]", "long[]", "double[]", "boolean", "Date"
    };
    
    private String value = null;
    private static String DEFAULT_VALUE_SEPARATOR = "\n";
    private String valueseparator = DEFAULT_VALUE_SEPARATOR;
    private int type = 0;
    
    // ==========================================================================
    
    /** Creates a new default empty instance of JSCSVCell.
     */
    public JSCSVCell() {
        super();
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSCSVCell from the value given.
     * @param value Value of JSCSVCell instance (encoded if necessary)
     */
    public JSCSVCell(String value) {
        setValue(escape(value));
        setType(STRING);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSCSVCell from an unparsed String and the datatype.
     * @param value Value of JSCSVCell instance (encoded if binary)
     * @param newtype Type of data contained in the cell
     */
    public JSCSVCell(String value, int newtype) {
        setValue(escape(value));
        setType(newtype);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSCSVCell from a char value.
     * @param value char value for new JSCSVCell instance, encoded if necessary.
     */
    public JSCSVCell(char value) {
        setValue(escape(value));
        setType(CHAR);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSCSVCell from a byte value.
     * @param value byte value for new JSCSVCell instance, encoded if necessary.
     */
    public JSCSVCell(byte value) {
        setValue(Byte.toString(value));
        setType(BYTE);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSCSVCell from a int value.
     * @param value int value for new JSCSVCell instance, encoded if necessary.
     */
    public JSCSVCell(int value) {
        setValue(Integer.toString(value));
        setType(INT);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSCSVCell from a long value.
     * @param value long value for new JSCSVCell instance, encoded if necessary.
     */
    public JSCSVCell( long value) {
        setValue(Long.toString(value));
        setType(LONG);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSCSVCell from a float value.
     * @param value float value for new JSCSVCell instance, encoded if necessary.
     */
    public JSCSVCell( float value) {
        setValue(Float.toString(value));
        setType(FLOAT);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSCSVCell from a double value.
     * @param value double value for new JSCSVCell instance, encoded if necessary.
     */
    public JSCSVCell( double value) {
        setValue(Double.toString(value));
        setType(DOUBLE);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSCSVCell from a boolean value.
     * @param value boolean value for new JSCSVCell instance, encoded if necessary.
     */
    public JSCSVCell( boolean value) {
        setValue(value == true ? "true" : "false");
        setType(BOOLEAN);
    } // end-constructor
    
    // --------------------------------------------------------------------------
    
    /** Creates a new instance of JSCSVCell from a GregorianCalendar value.
     * @param dateentry GregorianCalendar value for new JSCSVCell instance, encoded if necessary.
     */
    public JSCSVCell(GregorianCalendar dateentry) {
        DateFormat df = DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.FULL);
        String tmpstr = df.format(dateentry.getTime());
        setValue(escape(tmpstr));
        setType(DATE);
    } // end-constructor
    
    // ==========================================================================
    
    /** Writes the cell to the BufferedWriter output stream.
     * @param output BufferedOutput stream to be written to.
     * @exception java.io.IOException
     */
    public void write(java.io.BufferedWriter output) throws IOException {
        String tmpstr = new String("\"");
        tmpstr += getValue();
        tmpstr += "\"";
        output.write(tmpstr);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Escapes the value in the input string.
     * @param in String to be escaped
     * @return String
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
    
    /** Escapes the value in the input byte.
     * @param in
     * @return String
     */
    public String escape(byte in) {
        return Integer.toString(in, 10);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Escapes the value in the input char.
     * @param in
     * @return String
     */
    public String escape(char in) {
        String out = new String();
        
        if ((in < 32 || in > 126) &&
        !(in == 10 || in == 9 || in == 12)) {
            out += Integer.toString(in);
        } else {
            out += in;
        }
        
        return out;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Escapes the value in the input integer.
     * @param in
     * @return String
     */
    public String escape(int in) {
        return Integer.toString(in, 10);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Escapes the value in the input long.
     * @param in
     * @return String
     */
    public String escape(long in) {
        return Long.toString(in, 10);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Escapes the value in the input float.
     * @param in
     * @return String
     */
    public String escape(float in) {
        return Float.toString(in);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Escapes the value in the input double.
     * @param in
     * @return String
     */
    public String escape(double in) {
        return Double.toString(in);
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Escapes the value in the input boolean.
     * @param in
     * @return String
     */
    public String escape(boolean in) {
        return (in == true ? "true" : "false");
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the String value of the cell.
     * @return String
     */
    public String unescapeString() {
        return new String(unescapeString(getValue()));
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the String value given.
     * @param input String value to be handled.
     * @return String
     */
    public static String unescapeString(String input) {
        String tmpstr = new String();
        int index = 0;
        
        while (index < input.length() && input.substring(index).length() > 0) {
            if (input.substring(index, 2).equalsIgnoreCase("0x") && input.indexOf(";", index + 2) != -1) {
                tmpstr += (char)Integer.parseInt(input.substring(index + 2, input.indexOf(";", index + 2) - 1), 16);
                index += input.indexOf(";", index + 2) + 1;
            } else {
                tmpstr += tmpstr.charAt(0);
                index++;
            }
        }
        return tmpstr;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the current JSCSVCell.
     * @return byte byte value of the cell
     * @exception NumberFormatException If the cell value is not a numerical value.
     */
    public byte unescapeByte() throws NumberFormatException {
        return Byte.valueOf(getValue(), 10).byteValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the given String.
     * @param input String value to be handled.
     * @return byte byte value of the cell
     * @exception NumberFormatException If the cell value is not a numerical value.
     */
    public static byte unescapeByte(String input) throws NumberFormatException {
        return Byte.valueOf(input, 10).byteValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the cell to a char type.
     * @return char Char value of the cell
     */
    public char unescapeChar() {
        char tmp = (char)0;
        if (!getValue().substring(0, 2).equalsIgnoreCase("0x") || getValue().indexOf(";", 2) == -1) {
            tmp = (char)Integer.parseInt(getValue().substring(2, getValue().indexOf(";", 2) - 1), 16);
        } else {
            tmp = getValue().charAt(0);
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the given String to a char type.
     * @param input String value to be handled.
     * @return char Char value of the cell
     */
    public static char unescapeChar(String input) {
        char tmp = (char)0;
        if (!input.substring(0, 2).equalsIgnoreCase("0x") || input.indexOf(";", 2) == -1) {
            tmp = (char)Integer.parseInt(input.substring(2, input.indexOf(";", 2) - 1), 16);
        } else {
            tmp = input.charAt(0);
        }
        
        return tmp;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the cell content to a int type.
     * @return Integer value of the cell
     * @exception java.lang.NumberFormatException
     */
    public int unescapeInt() throws NumberFormatException {
        return Integer.valueOf(getValue(), 10).intValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the given String to a int type.
     * @param input String value to be handled.
     * @return int Integer value of the cell
     * @exception java.lang.NumberFormatException
     */
    public static int unescapeInt(String input) throws NumberFormatException {
        return Integer.valueOf(input, 10).intValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the cell content to a long type.
     * @return long Long value of the cell
     * @exception java.lang.NumberFormatException
     */
    public long unescapeLong() throws NumberFormatException {
        return Long.valueOf(getValue(), 10).longValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the given String to a long type.
     * @param input String value to be handled.
     * @return long Long value of the cell
     * @exception java.lang.NumberFormatException
     */
    public static long unescapeLong(String input) throws NumberFormatException {
        return Long.valueOf(input, 10).longValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the cell content to a float type.
     * @return float Float value of the cell
     * @exception java.lang.NumberFormatException
     */
    public float unescapeFloat() throws NumberFormatException {
        return Float.valueOf(getValue()).floatValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the given String to a float type.
     * @param input String value to be handled.
     * @return float Float value of the cell
     * @exception java.lang.NumberFormatException
     */
    public static float unescapeFloat(String input) throws NumberFormatException {
        return Float.valueOf(input).floatValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the cell content to a double type.
     * @return double Double value of the cell
     * @exception java.lang.NumberFormatException
     */
    public double unescapeDouble() throws NumberFormatException {
        return Double.valueOf(getValue()).doubleValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the given String to a double type.
     * @param input String value to be handled.
     * @return double Double value of the cell
     * @exception java.lang.NumberFormatException
     */
    public static double unescapeDouble(String input) throws NumberFormatException {
        return Double.valueOf(input).doubleValue();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Unescapes the value of the cell content to a boolean type.
     * @return boolean Boolean value of the cell
     * @exception java.lang.IllegalArgumentException If the value of the cell content is not "true" or "false".
     */
    public boolean unescapeBoolean() throws IllegalArgumentException {
        boolean tmpbool = false;
        if (!getValue().equalsIgnoreCase("true") && !getValue().equalsIgnoreCase("false")) {
            throw(new IllegalArgumentException("Value is not equal to a boolean argument"));
        }
        if (getValue().equalsIgnoreCase("true")) {
            tmpbool = true;
        } else {
            tmpbool = false;
        }
        return tmpbool;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Getter for property value.
     * @return String Value of property value.
     */
    public String getValue() {
        return value;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property value.
     * @param value New String value of property value.
     */
    public void setValue(String value) {
        this.value = value;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Get int value for property type.
     * @return Value of property type.
     */
    public int getType() {
        return type;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Set int value of property type.
     * @param type New int value of property type.
     */
    public void setType(int type) {
        this.type = type;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Get Description string of given datatype index.
     * @param datatype Identifier of data type.
     * @return String value of Data Description 
     */
    public String getDataDescr(int datatype) {
        return data_descr[datatype];
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Getter for property valueseparator.
     * @return Value of property valueseparator.
     */
    public String getValueseparator() {
        return valueseparator;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property valueseparator.
     * @param valueseparator New String value of property valueseparator.
     */
    public void setValueseparator(String valueseparator) {
        this.valueseparator = valueseparator;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Getter for the default value separator.
     * @return Value of the default value separator.
     */
    public static String getDefaultValueseparator() {
        return DEFAULT_VALUE_SEPARATOR;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Setter for property valueseparator.
     * @param valueseparator New String value of property valueseparator.
     */
    public static void setDefaultValueseparator(String valueseparator) {
        DEFAULT_VALUE_SEPARATOR = valueseparator;
    } // end-method
    
    // ==========================================================================
    
} // end-class

