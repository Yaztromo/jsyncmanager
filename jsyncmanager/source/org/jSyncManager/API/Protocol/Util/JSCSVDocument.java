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
// $Id: JSCSVDocument.java,v 3.0001 2003/10/29 19:39:16 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import java.io.*;
import java.util.GregorianCalendar;
import java.text.DateFormat;
import java.util.StringTokenizer;
import java.util.Vector;

// ==========================================================================

/** A JSCSVDocument class to hold a CSV delimited document for use.
 * Each "cell" in the record will be a double-quoted String, escaped if necessary.
 *
 * @see org.jSyncManager.API.Protocol.Util.JSCSVCell
 * @see org.jSyncManager.API.Protocol.Util.DLPRecordCSV
 * @deprecated This class has been moved to the org.jSyncManager.API.Conduit.Tools package.
 * Please update your code to use this new package instead.
 *
 * @author David A. Bartmess &lt;dingodave@edingo.net&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/10/29 19:39:16 $.
 * @version $Revision: 3.0001 $
 */
public class JSCSVDocument extends java.lang.Object {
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
   
/** Create a default empty JSCSVDocument type. */
public JSCSVDocument() {
   super();
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Create new JSCSVDocument with java.io.File document instance.
 * @param document External File object to be parsed into the document.
 * @exception IOException
 */
public JSCSVDocument(java.io.File document) throws java.io.IOException {
   parse(document);
} // end-constructor
    
// --------------------------------------------------------------------------
    
/** Create new JSCSVDocument from an InputStreamReader stream.
 * @param inputfile InputStreamReader stream to parse the document contents from.
 * @exception IOException
 */
public JSCSVDocument(InputStreamReader inputfile) throws  java.io.IOException {
   readDocument(inputfile);
} // end-constructor
    
// ==========================================================================
    
/** Read and parse the contents from an InputStreamReader stream.
 * @param inputfile InputStreamReader stream to parse the document contents from.
 * @exception IOException
 */
public void readDocument(InputStreamReader inputfile) throws  java.io.IOException {
   parse(inputfile);
} // end-method
    
// --------------------------------------------------------------------------
    
/** Set a JSCSVCell object at the row,col given.
 * @param cell JSCSVCell type value to insert into the document.
 * @param row Row number (index starts at 0) to insert the cell.
 * @param col Column number (index starts at 0) to insert the cell.
 */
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
    
/** Set a JSCSVCell object at the row,col given with the given title String.
 * @param cell JSCSVCell type value to insert into the document.
 * @param title String value of title row for this column.
 * @param row Row number (index starts at 0) to insert the cell.
 * @param col Column number (index starts at 0) to insert the cell.
 */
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
    
/** Get a JSCSVCell object at the row,col given.
 * @param row Row number (index starts at 0) to insert the cell.
 * @param col Column number (index starts at 0) to insert the cell.
 * @return cell JSCSVCell type value to insert into the document.
 * @exception ArraIndexOutOfBoundException Thrown if the row,col given is outside the boundaries of the current document's values.
 */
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

/** Parse the document and insert elements as needed.
 * @exception IOException
 */
protected void parse() throws java.io.IOException {
   String line = null;
        
   do {
      parseRow(reader.readLine());
   } while (line != null);
} // end-method
    
// --------------------------------------------------------------------------
    
/** Parse the document from the input BufferedReader stream and insert elements as needed.
 * @param input BufferedReader stream to be parsed.
 * @exception IOException
 */
public void parse(BufferedReader input) throws java.io.IOException {
   reader = input;
   parse();
} // end-method
    
// --------------------------------------------------------------------------
    
/** Parse a CSV style document from the input InputStreamReader stream and insert elements as needed.
 * @param input InputStreamReader stream to be parsed.
 * @exception IOException
 */
public void parse(InputStreamReader input) throws java.io.IOException {
   parse(new BufferedReader(input));
} // end-method
    
// --------------------------------------------------------------------------
    
/** Parse the document from the input java.io.File and insert elements as needed.
 * @param input File object to be parsed.
 * @exception FileNotFoundException
 * @exception IOException
 */
public void parse(File input) throws java.io.FileNotFoundException, java.io.IOException  {
   parse(new BufferedReader(new FileReader(input)));
} // end-method
    
// --------------------------------------------------------------------------
    
/** Parse the data types from the DATATYPE_ROW row String given. This gives the types of the 
 * various columns (assuming the columns' values are the same type) and allows 
 * proper parsing of the cell values.
 * @param line String value of the DATATYPE_ROW.
 */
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
    
/** Parse the titles for the TITLE_ROW row of the document. This gives the titles of the 
 * various columns for the document.
 * @param line String value of the TITLE_ROW.
 */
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
    
/** Parse the data values for the next row. This gives the values of the 
 * various columns.
 * @param line String value of the row values separated by commas.
 */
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
    
/** Retrieve the JSCSVCell object from the given row and column.
 * @param row Row number of the desired cell.
 * @param col Column number of the desired cell.
 * @return JSCSVCell JSCSVCell object at the given row and column.
 */
public JSCSVCell getCell(int row, int col) {
   JSCSVCell newcell = null;
        
   try {
      newcell = (JSCSVCell)((Vector)document.elementAt(row)).elementAt(col);
   } catch (NullPointerException exc) {
      System.err.println(exc.getMessage());
      System.err.println("newcell=" + (newcell == null ? "null" : newcell.toString()));
      System.err.println("Row=" + row + "  Col=" + col);
      System.err.println("Rows avail: " + document.size());
      if (((Vector)document.elementAt(row)) != null) {
         System.err.println("Cols avail: " + ((Vector)document.elementAt(row)).size());
      } else {
         System.err.println("Row is NULL");
      }
      throw(exc);
   }
   return newcell;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Retrieve the String value from the JSCSVCell at the given row and column.
 * @param row Row number of the desired cell.
 * @param col Column number of the desired cell.
 * @return String String value of the contents of the JSCSVCell object at the given row and column.
 */
public String getValue(int row, int col) {
   return (String)getCell(row, col).getValue();
} // end-method
    
// --------------------------------------------------------------------------
   
/** Write the current document to the given OutputStreamWriter stream.
 * @param outputfile OutputStreamWriter to output the document to.
 * @exception java.io.IOException
 */
public void writeDocument(OutputStreamWriter outputfile) throws java.io.IOException {
   BufferedWriter writer = new BufferedWriter(outputfile);
   writeDocument(writer);
} // end-method
    
// --------------------------------------------------------------------------
    
/** Write the current document to the given BufferedWriter stream.
 * @param outputfile BufferedWriter to output the document to.
 * @exception java.io.IOException
 */
public void writeDocument(BufferedWriter outputfile) throws java.io.IOException {
   for (int row = 0; row < document.size(); row++) {
      writeDataRow(outputfile, row);
      outputfile.write(System.getProperty("line.separator"));
      outputfile.flush();
   }
} // end-method
    
// --------------------------------------------------------------------------
    
/** Write the document row at the given index row to the given BufferedWriter stream.
 * @param outputfile BufferedWriter to output the document to.
 * @exception java.io.IOException
 */
public void writeDataRow(BufferedWriter outputfile, int row) throws java.io.IOException {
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
  * @return Vector value of property document.
  */
public Vector getDocument() {
   if (document == null) document = new Vector(1,1);
   return document;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Setter for property document.
  * @param document New Vector value of property document contents.
  */
public void setDocument(Vector document) {
   this.document = document;
} // end-method
    
// --------------------------------------------------------------------------

/** Get String value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return String value.
 */
public String readStringCell(JSCSVCell  node) {
   return node.getValue();
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get String array value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return String[] value.
 */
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
    
/** Get GregorianCalendar value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @exception java.text.ParseException Thrown if the cell contents are NOT a Calendar type.
 * @return GregorianCalendar value.
 */
public GregorianCalendar readCalendarCell(JSCSVCell  node) throws java.text.ParseException {
   DateFormat df = DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.FULL);
   GregorianCalendar tmpcal = new GregorianCalendar(java.util.TimeZone.getDefault(), java.util.Locale.getDefault());
   tmpcal.setTime(df.parse(node.getValue()));
        
   return tmpcal;
} // end-method
    
// --------------------------------------------------------------------------
   
/** Get boolean value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return boolean value.
 */
public boolean readBooleanCell(JSCSVCell  node) {
   return node.getValue().equalsIgnoreCase("true");
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get byte value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return byte value.
 */
public byte readByteCell(JSCSVCell  node) { 
   return node.unescapeByte();
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get byte array value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return byte[] value.
 */
public byte[] readByteArrayCell(JSCSVCell  node) {
   StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
   byte tmp[] = new byte[st.countTokens()];
   int tokenct = 0;
        
   while (st.hasMoreTokens()) {
      tmp[tokenct++] = JSCSVCell.unescapeByte(st.nextToken());
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get char value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return char value.
 */
public char readCharCell(JSCSVCell  node) {
   char tmp = 0x00;
   tmp = node.unescapeChar();
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get char array value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return char[] value.
 */
public char[] readCharArrayCell(JSCSVCell  node) {
   StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
   char tmp[] = new char[st.countTokens()];
   int tokenct = 0;
        
   while (st.hasMoreTokens()) {
      tmp[tokenct++] = JSCSVCell.unescapeChar(st.nextToken());
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get int value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return int value.
 */
public int readIntCell(JSCSVCell  node) {
   return node.unescapeInt();
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get int array value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return int[] value.
 */
public int[] readIntArrayCell(JSCSVCell  node) {
   StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
   int tmp[] = new int[st.countTokens()];
   int tokenct = 0;
        
   while (st.hasMoreTokens()) {
      tmp[tokenct++] = JSCSVCell.unescapeInt(st.nextToken());
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get long value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return long value.
 */
public long readLongCell(JSCSVCell  node) {
   return node.unescapeLong();
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get long array value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return long[] value.
 */
public long[] readLongArrayCell(JSCSVCell  node) {
   StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
   long tmp[] = new long[st.countTokens()];
   int tokenct = 0;
        
   while (st.hasMoreTokens()) {
      tmp[tokenct++] = JSCSVCell.unescapeLong(st.nextToken());
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get float value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return float value.
 */
public float readFloatCell(JSCSVCell  node) {
   return node.unescapeFloat();
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get float array value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return float[] value.
 */
public float[] readFloatArrayCell(JSCSVCell  node) { 
   StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
   float tmp[] = new float[st.countTokens()];
   int tokenct = 0;
        
   while (st.hasMoreTokens()) {
      tmp[tokenct++] = JSCSVCell.unescapeFloat(st.nextToken());
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get double value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return double value.
 */
public double readDoubleCell(JSCSVCell  node) {
   return node.unescapeDouble();
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get double array value of node JSCSVCell object.
 * @param node JSCSVCell to get value from.
 * @return double[] value.
 */
public double[] readDoubleArrayCell(JSCSVCell  node) {
   StringTokenizer st = new StringTokenizer(node.getValue(), node.getValueseparator());
   double tmp[] = new double[st.countTokens()];
   int tokenct = 0;
        
   while (st.hasMoreTokens()) {
      tmp[tokenct++] = JSCSVCell.unescapeDouble(st.nextToken());
   }
        
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input string.
  * @param in String value to replace escape values for.
  * @return String value of escaped input string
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
    
/** Escapes any html characters in the input byte.
  * @param in byte value to replace escape values for.
  * @return String value of escaped input byte.
  */
public String escape(byte in) {
   return "&#0x" + Integer.toString(in, 16) + ";";
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input byte array.
  * @param in byte array value to replace escape values for.
  * @return String[] Array value of escaped input byte array
  */
public String[] escape(byte in[]) {
   String tmp[] = new String[in.length];
   for (int i = 0; i < tmp.length; i++) {
      tmp[i] = escape(in[i]);
   }
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input char.
  * @param in char value to replace escape values for.
  * @return String value of escaped input char array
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
    
/** Escapes any html characters in the input char array.
  * @param in char array value to replace escape values for.
  * @return String[] Array value of escaped input char array
  */
public String[] escape(char in[]) {
   String tmp[] = new String[in.length];
   for (int i = 0; i < tmp.length; i++) tmp[i] = escape(in[i]);
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input int.
  * @param in int value to replace escape values for.
  * @return String value of escaped input int.
  */
public String escape(int in) {
   return "&#0x" + Integer.toString(in, 16) + ";";
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input int array.
  * @param in int array value to replace escape values for.
  * @return String[] Array value of escaped input int array
  */
public String[] escape(int in[]) {
   String tmp[] = new String[in.length];
   for (int i = 0; i < tmp.length; i++) tmp[i] = "&#0x" + Integer.toString(in[i], 16) + ";";
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input long value.
  * @param in long value to replace escape values for.
  * @return String value of escaped input long value.
  */
public String escape(long in) {
   return "&#0x" + Long.toString(in, 16) + ";";
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input long array.
  * @param in long array value to replace escape values for.
  * @return String[] Array value of escaped input long array
  */
public String[] escape(long in[]) {
   String tmp[] = new String[in.length];
   for (int i = 0; i < tmp.length; i++)  tmp[i] = "&#0x" + Long.toString(in[i], 16) + ";";
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input float value.
  * @param in float value to replace escape values for.
  * @return String value of escaped input float value.
  */
public String escape(float in) {
   return "&#0x" + Float.toString(in) + ";";
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input float array value.
  * @param in float array value to replace escape values for.
  * @return String[] value of escaped input float array value.
  */
public String[] escape(float in[]) {
   String tmp[] = new String[in.length];
   for (int i = 0; i < tmp.length; i++) tmp[i] = "&#0x" + Float.toString(in[i]) + ";";
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input double value.
  * @param in double value to replace escape values for.
  * @return String value of escaped input double value.
  */
public String escape(double in) {
   return "&#0x" + Double.toString(in) + ";";
} // end-method
    
// --------------------------------------------------------------------------
    
/** Escapes any html characters in the input double array value.
  * @param in double array value to replace escape values for.
  * @return String[] Array value of escaped input double array value.
  */
public String[] escape(double in[]) {
   String tmp[] = new String[in.length];
   for (int i = 0; i < tmp.length; i++) tmp[i] = "&#0x" + Double.toString(in[i]) + ";";
   return tmp;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Getter for property reader.
  * @return Value of property reader.
  */
public java.io.BufferedReader getReader() {
   return reader;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Setter for property reader.
  * @param reader New value of property reader.
  */
public void setReader(java.io.BufferedReader reader) {
   this.reader = reader;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Setter for property reader.
  * @param reader New value of property reader.
  */
public void setReader(java.io.InputStreamReader reader) {
   this.reader = new BufferedReader(reader);
} // end-method
    
// --------------------------------------------------------------------------
    
/** Setter for property reader from java.io.File instance.
  * @param file New value of property reader.
  */
public void setReader(java.io.File file) throws java.io.FileNotFoundException {
   this.reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
} // end-method
    
// --------------------------------------------------------------------------
    
/** Getter for property separator which separates the columns in each row in the document.
  * @return Value of property separator.
  */
public java.lang.String getSeparator() {
   return separator;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Setter for property separator which separates the columns in each row in the document.
  * @param separator New value of property separator.
  */
public void setSeparator(java.lang.String separator) {
   this.separator = separator;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get boolean value showing whether the titles should be shown in the output document or not.
  * @return Value of property showtitles.
  */
public boolean isShowtitles() {
   return showtitles;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Setter for property showtitles with boolean value showing whether the 
  * titles should be shown in the output document or not.
  * @param showtitles New value of property showtitles.
  */
public void setShowtitles(boolean showtitles) {
   this.showtitles = showtitles;
   setHeaderrows();
} // end-method
    
// --------------------------------------------------------------------------
    
/** Getter for property headerrows.
  * @return Number of header rows included.
  */
public int getHeaderrows() {
   return headerrows;
} // end-method
    
// --------------------------------------------------------------------------
    
/** Setter for property headerrows.
  */
public void setHeaderrows() {
   this.headerrows = (isShowtitles() ? 2 : 1);
} // end-method
    
// --------------------------------------------------------------------------
    
/** Get current internal Row number taken from given record number plus the number of header rows.
  * @return Number of the given record's row in the document.
  */
public int getRowNo(int recordno) {
   return recordno + getHeaderrows();
} // end-method
    
// ==========================================================================
    
} // end-class
