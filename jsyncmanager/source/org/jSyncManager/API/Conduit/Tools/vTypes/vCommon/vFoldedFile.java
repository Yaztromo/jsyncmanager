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
// $Id: vFoldedFile.java,v 1.5 2004/11/05 16:06:09 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Conduit.Tools.vTypes.vCommon;

import java.io.*;
import java.util.*;

/** vFoldedFile is a class meant to read a file that is possibly "folded", that 
 *  is, that contains lines ending with a CRLF(0x0D0A) combination with the next line 
 *  "folded" by inserting as the first character either a tab (0x09) or space (0x20).
 *  These lines must be "unfolded" before parsing, therefore the LinkedList
 *  class will contain all folded lines as unfolded strings.
 *
 * @author  dingodave
 */
public class vFoldedFile extends java.util.LinkedList {
   int lineno = 0;
   
// ==========================================================================
   
   /** Creates a new instance of vFoldedLine */
   public vFoldedFile() {
   }
   
// --------------------------------------------------------------------------
   
   /** Creates a new instance of vFoldedLine */
   public vFoldedFile(String filepath) throws java.io.IOException {
      this(new BufferedReader(new FileReader(filepath)));
   }

// --------------------------------------------------------------------------
   
   /** Creates a new instance of vFoldedLine */
   public vFoldedFile(InputStreamReader inputfile) throws java.io.IOException {
      this(new BufferedReader(inputfile));
   }   

// --------------------------------------------------------------------------   
   
   /** Creates a new instance of vFoldedLine.
    * @param reader java.io.BufferedReader
    */
   public vFoldedFile(java.io.BufferedReader reader) throws java.io.IOException {
      String line = null;
      try {
         line = readNextLine(reader);
         while (line != null && !line.startsWith("null")) {
            add(line);
            line = readNextLine(reader);
//            if (line != null) {
//               line = line.trim();
//            }
         }
      }
      catch (EOFException exc) {}
      catch (Exception exc) {
         exc.printStackTrace(System.err);
      }

      parseFoldedLines();
   }

// --------------------------------------------------------------------------
   
   /** Creates a new vFoldedFile from the specified InputStream.
     * @param stream the InputStream object to use for input.
     * @exception java.io.IOException if an IO exception occurs.
     */
   public vFoldedFile(InputStream stream) throws java.io.IOException {
      this(new InputStreamReader(stream));
   } // end-constructor
   
// ==========================================================================
   
   /** Read BufferedReader to determine if the line is folded, or not.
    * A mark is set on the BufferedReader, and needs to be acted upon, dependent
    * on the outcome of the method.
    * If the method returns null, the line is not folded, and the mark should be reset
    * and the line re-read. A lot of overhead, but needs to be done.*/
   protected void parseFoldedLines() {
      String line = new String();
      String nextline = null;
      
      for (int i = 0; i < size(); i++) {
         line = (String)get(i);
         if (line.endsWith(System.getProperty("line.separator")) || (line.charAt(line.length()-2) == 0x0D && line.charAt(line.length() - 1) == 0x0A)) {
            if ((i+1) < size()) {
               nextline = (String)get(i+1);
            }
            else {
               this.set(i, line.trim());
               break;
            }
            while (nextline.charAt(0) == 0x20 || nextline.charAt(0) == 0x09) {
               line = line.trim() + nextline.trim();
               this.remove(i+1);
               if ((i+1) < size()) {
                  nextline = (String)get(i+1);
               }
               else {
                  break;
               }
            }
         }
         
         this.set(i, line.trim());
      }
   } // end-method
   
// --------------------------------------------------------------------------
   
   private String readNextLine(BufferedReader reader) throws java.io.IOException {
      String tmpstr = null;
      char ch = '\0';
      char ch2 = '\0';
      
      int tmpint = reader.read();
      while (tmpint != -1) {
         ch2 = (char)tmpint;
         if ((ch == 0x0D && ch2 == 0x0A)) {
                if (tmpstr == null) {
                   tmpstr = new String();
                }
                tmpstr += ch;
                tmpstr += ch2;
                break;
         }
         else {
            if (ch2 == System.getProperty("line.separator").charAt(0)) {
               tmpstr += ch;
               tmpstr += ch2;
               break;
            }
            else {
               if (tmpstr == null) {
                  tmpstr = new String();
               }
               if (ch != '\0') {
                  tmpstr += ch;
               }
               ch = ch2;
            }
         }
         tmpint = reader.read();
      }
      
      return tmpstr;
   }  // end-method
   
// --------------------------------------------------------------------------
   
   public String getLine() throws EOFException {
      String tmpstr = null;
      if (getLineno() < this.size()) {
         tmpstr = ((String)this.get(getLineno())).trim();
      }
      return tmpstr;
   } // end-method
   
// --------------------------------------------------------------------------
   /**
    * Getter for property lineno.
    * @return Value of property lineno.
    */
   public int getLineno() {
      return lineno;
   } // end-method
   
// --------------------------------------------------------------------------
   /**
    * Setter for property lineno.
    * @param lineno New value of property lineno.
    */
   public void setLineno(int lineno) {
      this.lineno = lineno;
   } // end-method
   
// --------------------------------------------------------------------------
   /**
    * Increment property lineno by one (1).
    */
   public void incrementLineno() throws EOFException {
      this.lineno = lineno + 1;
      if (getLineno() > this.size()) {
         throw(new java.io.EOFException());
      }
   } // end-method
   
// ==========================================================================

   public static void main(String args[]) {
      try {
         vFoldedFile obj = new vFoldedFile(args[0]);

         for (int i = 0; i < obj.size(); i++) {
            System.out.println(i + ": " + ((String)obj.get(i)));
         }
      }
      catch (EOFException exc) {
         System.err.println("End of stream");
      }
      catch (IOException exc) {
         exc.printStackTrace(System.err);
      }
   }
   
// ==========================================================================
}
