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
// $Id: PluckerAppBlock.java,v 1.7 2005/02/11 20:10:46 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.ExtApps.Plucker;

import org.jSyncManager.API.Tools.PalmDataTypes.Bitmaps.Bitmap;
import org.jSyncManager.API.Protocol.Util.DLPBlock;
import org.jSyncManager.API.Protocol.Util.ParseException;
import org.jSyncManager.API.Tools.UnsignedByte;

// ==========================================================================

/** A class to represent a Plucker application block.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2005/02/11 20:10:46 $.
  * @version $Revision: 1.7 $
  */

public class PluckerAppBlock extends DLPBlock {

   private static final int SIGNATURE = 0x6C6E6368;
   private static final char HEADER_VERSION = (short)0x0003;
   private static final char HEADER_ENCODING = (short)0x0000;
   
   private String versionInfoString;
   private String titleString;
   
   private Bitmap primaryIcon;
   private Bitmap smallIcon;

// ==========================================================================

/** Constructs an empty Plucker application block.
  */
public PluckerAppBlock() {
	super();
} // end-constructor

// --------------------------------------------------------------------------

/** Constructs an application block based on the block information passed.
  * @param block the DLPBlock containing the Plucker application block to parse.
  */
public PluckerAppBlock(DLPBlock block) throws ParseException {
   this.data=block.getData();
   this.blockSize=block.getBlockSize();
   parseFields();
} // end-constructor

// ==========================================================================

/** Takes this classes fields and uses them to generate a byte 
  * array representation of the App Block.
  */
protected void generateData() {
   // Calculate the size of the data
   int size = 16;    // The size of the fixed sized fields
   size+=versionInfoString.length()+(versionInfoString.length()%2==0?2:1);
   size+=titleString.length()+(titleString.length()%2==0?2:1);

   byte[] primaryIconData = primaryIcon.toByteArray();
   byte[] smallIconData = smallIcon.toByteArray();
   size+=primaryIconData.length;
   size+=smallIconData.length;
   
   data = new byte[size];
   int i=0;
   
   // Start generating the data
   i=UnsignedByte.copyIntToByteArray(SIGNATURE, data, i);
   i=UnsignedByte.copyCharToByteArray(HEADER_VERSION, data, i);
   i=UnsignedByte.copyCharToByteArray(HEADER_ENCODING, data, i);

   // Add in the version information
   char size2 = (char)(versionInfoString.length()/2 + 2*((versionInfoString.length()+1)%2));
   i=UnsignedByte.copyCharToByteArray(size2, data, i);
   System.arraycopy(versionInfoString.getBytes(), 0, data, i, versionInfoString.length());
   i+=versionInfoString.length();
   data[i++] = 0;
   if ((versionInfoString.length()+1) % 2 == 1) i = UnsignedByte.copyCharToByteArray((char)0, data, i);

   // Add in the title information
   size2 = (char)(titleString.length()/2 + 2*((titleString.length()+1)%2));
   i=UnsignedByte.copyCharToByteArray(size2, data, i);
   System.arraycopy(titleString.getBytes(), 0, data, i, titleString.length());
   i+=titleString.length();
   data[i++] = 0;
   if ((titleString.length()+1) % 2 == 1) i = UnsignedByte.copyCharToByteArray((char)0, data, i);

   // Add in the primary icon information
   System.arraycopy(primaryIconData, 0, data, i, primaryIconData.length);
   i+=primaryIconData.length;

   // Add in the small icon information   
   System.arraycopy(smallIconData, 0, data, i, smallIconData.length);
   i+=smallIconData.length;

   // Done!
} // end-method

// --------------------------------------------------------------------------

/** Parses the data array into a set of class fields.
  * @throws ParseException if the data cannot be parsed correctly.
  */
protected void parseFields() throws ParseException {
   int i = 0;
   int signature = UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
   
   if (signature != SIGNATURE) {
      // This isn't a Plucker application block.
      throw new ParseException("Invalid signature", 0);
   } // end-if
   
   char headerVersion = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   if (headerVersion != HEADER_VERSION) {
      // This isn't the right document version.
      throw new ParseException("Invalid version", 4);
   } // end-if
   
   char headerEncoding = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   if (headerEncoding != HEADER_ENCODING) {
      // This isn't the right document version.
      throw new ParseException("Invalid encoding", 6);
   } // end-if

   int numBytes = (int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++]) * 2;
   
   byte[] buffer = new byte[numBytes];
   System.arraycopy(data, i, buffer, 0, numBytes);
   
   try {
      versionInfoString = new String(buffer, "ISO-8859-1");
   } catch (java.io.UnsupportedEncodingException e) {
      // Unsupported character set.  Should never happen, but throw a parsing exception just in case
      throw new ParseException("Your platform doesn't support ISO-8859-1 encoding!", i);
   } // end-catch
   i+=numBytes;
   
   numBytes = (int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++]) * 2;
   
   buffer = new byte[numBytes];
   System.arraycopy(data, i, buffer, 0, numBytes);
   
   try {
      titleString = new String(buffer, "ISO-8859-1");
   } catch (java.io.UnsupportedEncodingException e) {
      // Unsupported character set.  Should never happen, but throw a parsing exception just in case
      throw new ParseException("Your platform doesn't support ISO-8859-1 encoding!", i);
   } // end-catch
   i+=numBytes;
   
   numBytes = (int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++]) * 2;
   
   buffer = new byte[numBytes];
   System.arraycopy(data, i, buffer, 0, numBytes);
   i+=numBytes;
   
   primaryIcon = new Bitmap(buffer);
   
   numBytes = (int)UnsignedByte.unsignedBytes2Char(data[i++], data[i++]) * 2;
   buffer = new byte[numBytes];
   System.arraycopy(data, i, buffer, 0, numBytes);
   i+=numBytes;
   
   smallIcon = new Bitmap(buffer);
} // end-method

// --------------------------------------------------------------------------

/** Returns the name of the database on the Palm this app block processes.
  * @return the name of the database on the Palm this app block processes.
  */
public static String getDatabaseName() {
   return "DataPlkr";
} // end-static-method

// --------------------------------------------------------------------------

/** Retrieves the version information string for this app block.
  * @return the version information string for this app block.
  */
public String getVersionInfo() {
   return versionInfoString;
} // end-method

// --------------------------------------------------------------------------

/** Sets the version information string for this app block.
  * @param ver the version info string for this app block.
  */
public void setVersionInfo(String ver) {
   versionInfoString = ver;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the title information string for this app block.
  * @return the title information string for this app block.
  */
public String getTitle() {
   return titleString;
} // end-method

// --------------------------------------------------------------------------

/** Sets the title information string for this app block.
  * @param title the title info string for this app block.
  */
public void setTitle(String title) {
   titleString = title;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the primary icon for this app block.
  * @return the primary icon for this app block.
  */
public Bitmap getPrimaryIcon() {
   return primaryIcon;
} // end-method

// --------------------------------------------------------------------------

/** Sets the primary icon for this app block.
  * @param icon primary icon for this app block.
  */
public void setPrimaryIcon(Bitmap icon) {
   primaryIcon = icon;
} // end-method

// --------------------------------------------------------------------------

/** Retrieves the small icon for this app block.
  * @return the small icon for this app block.
  */
public Bitmap getSmallIcon() {
   return smallIcon;
} // end-method

// --------------------------------------------------------------------------

/** Sets the small icon for this app block.
  * @param icon small icon for this app block.
  */
public void setSmallIcon(Bitmap icon) {
   smallIcon = icon;
} // end-method

// --------------------------------------------------------------------------

/** Returns the contents of this object as a human-readable String.
  * @return the contents of this object as a human-readable String.
  */
public String toString() {
   StringBuffer sb = new StringBuffer();

   sb.append("Signature:                        0x6C6E6368\n");
   sb.append("Header Version:                   3\n");
   sb.append("Header Encoding:                  0\n");
   sb.append("Version Information String:       ").append(versionInfoString).append('\n');
   sb.append("Title String:                     ").append(titleString).append('\n');

   return sb.toString();
} // end-method

// ==========================================================================

} // end-class
