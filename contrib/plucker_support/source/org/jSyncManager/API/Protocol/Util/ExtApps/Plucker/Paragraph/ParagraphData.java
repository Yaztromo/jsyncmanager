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
// $Id: ParagraphData.java,v 1.10 2005/02/11 20:11:39 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.*;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/02/11 20:11:39 $.
  * @version $Revision: 1.10 $
  */

// ==========================================================================

public class ParagraphData implements FunctionAcceptorInterface {

   protected int size = 0;
   protected char attributes = (char)0; // Extra spacing [0 - 7].

   protected Vector functionVector = new Vector();

// ==========================================================================

public ParagraphData() {
   // Do nothing
} // end-constructor

// --------------------------------------------------------------------------

public ParagraphData(char size, char attributes, byte[] buffer, byte offset) {
   this.attributes = attributes;
   parseParagraphData(buffer, offset);
} // end-constructor

// --------------------------------------------------------------------------

public ParagraphData(char size, char attributes) {
   this.attributes = attributes;
   this.size = size;
} // end-constructor

// ==========================================================================

public int getSize() {
   int size = 0;
   for(Enumeration e=functionVector.elements();e.hasMoreElements();) {
      size+=((AbstractTextFunction)e.nextElement()).getLength();
   } // end-for
   
   return size;
} // end-method

// --------------------------------------------------------------------------

public int getExtraSpacing() {
   return attributes & 0x00000007;
} // end-method
 
// --------------------------------------------------------------------------

public char getAttributes() {
   return attributes;
} // end-method

// --------------------------------------------------------------------------

public void setExtraSpacing(int spacing) {
   attributes = (char)((spacing > 7)?spacing%8:spacing);
} // end-method

// --------------------------------------------------------------------------

public AbstractTextFunction getFunctionByIndex(int i) {
   return (AbstractTextFunction)functionVector.elementAt(i);
} // end-method

// --------------------------------------------------------------------------

public int getFunctionCount() {
   return functionVector.size();
} // end-method

// --------------------------------------------------------------------------

public Enumeration getFunctions() {
   return functionVector.elements();
} // end-method

// --------------------------------------------------------------------------

public void addFunction(AbstractTextFunction function) {
   functionVector.addElement(function);
} // end-method

// --------------------------------------------------------------------------

public void removeFunction(AbstractTextFunction function) {
   functionVector.removeElement(function);
} // end-method

// --------------------------------------------------------------------------

public void removeFunctionByIndex(int index) {
   functionVector.removeElementAt(index);
} // end-method

// --------------------------------------------------------------------------

public int writeAsBytes(byte[] buffer, int offset) {
   int i=offset;
   
   for(Enumeration e=functionVector.elements();e.hasMoreElements();) {
      i = ((AbstractTextFunction)e.nextElement()).writeAsBytes(buffer, i);
   } // end-for
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public int parseParagraphData(byte[] buffer, int offset) {
   int i = offset;

   while (i < offset+size && i<buffer.length) {
      AbstractTextFunction next = null;
      if (buffer[i]==0) {
         // Start of a function -- determine which one and parse
         try {
            switch (buffer[i+1]) {
               case AdjustCustomFontGlyphPositionFunction.FUNCTION_ID:
                  next = new AdjustCustomFontGlyphPositionFunction(buffer, i+1);
                  break;
               case BeginCustomFontSpanFunction.FUNCTION_ID:
                  next = new BeginCustomFontSpanFunction(buffer, i+1);
                  break;
               case BeginItalicsFunction.FUNCTION_ID:
                  next = new BeginItalicsFunction(buffer, i+1);
                  break;
               case BeginPageLinkFunction.FUNCTION_ID:
                  next = new BeginPageLinkFunction(buffer, i+1);
                  break;
               case BeginParagraphLinkFunction.FUNCTION_ID:
                  next = new BeginParagraphLinkFunction(buffer, i+1);
                  break;
               case BeginStrikethroughFunction.FUNCTION_ID:
                  next = new BeginStrikethroughFunction(buffer, i+1);
                  break;
               case BeginTableRowFunction.FUNCTION_ID:
                  next = new BeginTableRowFunction(buffer, i+1);
                  break;
               case BeginUnderlineFunction.FUNCTION_ID:
                  next = new BeginUnderlineFunction(buffer, i+1);
                  break;
               case ChangeFontPageFunction.FUNCTION_ID:
                  next = new ChangeFontPageFunction(buffer, i+1);
                  break;
               case EmbedImageFunction.FUNCTION_ID:
                  next = new EmbedImageFunction(buffer, i+1);
                  break;
               case EndCustomFontSpanFunction.FUNCTION_ID:
                  next = new EndCustomFontSpanFunction(buffer, i+1);
                  break;
               case EndItalicsFunction.FUNCTION_ID:
                  next = new EndItalicsFunction(buffer, i+1);
                  break;
               case EndLinkFunction.FUNCTION_ID:
                  next = new EndLinkFunction(buffer, i+1);
                  break;
               case EndStrikethroughFunction.FUNCTION_ID:
                  next = new EndStrikethroughFunction(buffer, i+1);
                  break;
               case EndUnderlineFunction.FUNCTION_ID:
                  next = new EndUnderlineFunction(buffer, i+1);
                  break;
               case HorizontalRuleFunction.FUNCTION_ID:
                  next = new HorizontalRuleFunction(buffer, i+1);
                  break;
               case InsertTableFunction.FUNCTION_ID:
                  next = new InsertTableFunction(buffer, i+1);
                  break;
               case MultiEmbedImageFunction.FUNCTION_ID:
                  next = new MultiEmbedImageFunction(buffer, i+1);
                  break;
               case NewLineFunction.FUNCTION_ID:
                  next = new NewLineFunction(buffer, i+1);
                  break;
               case SetFontFunction.FUNCTION_ID:
                  next = new SetFontFunction(buffer, i+1);
                  break;
               case SetMarginFunction.FUNCTION_ID:
                  next = new SetMarginFunction(buffer, i+1);
                  break;
               case SetTextColourFunction.FUNCTION_ID:
                  next = new SetTextColourFunction(buffer, i+1);
                  break;
               case TableCellDataFunction.FUNCTION_ID:
                  next = new TableCellDataFunction(buffer, i+1);
                  break;
               case TextAlignmentFunction.FUNCTION_ID:
                  next = new TextAlignmentFunction(buffer, i+1);
                  break;
               case UnicodeChar16Function.FUNCTION_ID:
                  next = new UnicodeChar16Function(buffer, i+1);
                  break;
               case UnicodeChar32Function.FUNCTION_ID:
                  next = new UnicodeChar32Function(buffer, i+1);
                  break;
               default:
                  System.err.println("Unknown function code: "+buffer[i+1]+" at i = "+i+1);
            } // end-switch
         } catch (InvalidFunctionException e) {
            System.err.println("ParagraphData attempted to mis-parse a text function:\n"+e.toString());
            e.printStackTrace(System.err);
            continue;
         } // end-catch
      } else {
         // Start of a text block.  Parse away...
         next = new TextString(buffer, i);
      } // end-if
      
      i+=next.getLength();
      functionVector.addElement(next);
   } // end-while
   
   return i;
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   StringBuffer sb = new StringBuffer();
   for(Enumeration e = functionVector.elements();e.hasMoreElements();) {
      sb.append(e.nextElement().toString());
   } // end-for
   //sb.append("\n\n");
   
   return sb.toString();
} // end-method

// ==========================================================================

} // end-method
