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
// $Id: TextString.java,v 1.6 2005/01/10 20:28:51 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker.Paragraph;

import org.jSyncManager.API.Tools.StringManipulator;

// ==========================================================================

public class TextString extends AbstractTextFunction {

   public static final byte FUNCTION_ID = -1;
   
   protected String text;

// ==========================================================================

public TextString(String s) {
   super(FUNCTION_ID);
   text = s.replace('\n', ' ').replace('\r', ' ');
} // end-constructor

// --------------------------------------------------------------------------

public TextString(byte[] buffer, int offset) {
   super(FUNCTION_ID);

   int len = StringManipulator.getCharArrayLength(buffer, offset)-1;
   text = new String(buffer, offset, len);
} // end-constructor

// ==========================================================================

public String getText() {
   return text;
} // end-method

// --------------------------------------------------------------------------

public void setText(String s) {
   text = s.replace('\n', ' ').replace('\r', ' ');
} // end-method

// --------------------------------------------------------------------------

public int writeAsBytes(byte[] buffer, int offset) {
   byte[] data = text.getBytes();
   System.arraycopy(data, 0, buffer, offset, data.length);
   
   return offset+data.length;
} // end-method

// --------------------------------------------------------------------------

public int getLength() {
   return text.length();
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   return text;
} // end-method

// ==========================================================================

} // end-class
