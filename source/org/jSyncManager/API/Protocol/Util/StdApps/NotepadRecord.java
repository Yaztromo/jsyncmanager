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
// $Id: NotepadRecord.java,v 1.4 2003/04/13 22:48:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Tools.*;

import java.util.*;
import java.awt.*;
import java.awt.image.*;

// ==========================================================================

/** This class represents a Notepad record.
  * Notepad records are RLE compressed bitmapped images.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by$.
  * @version $Revision: 1.4 $
  */

public class NotepadRecord extends DLPRecord {
   protected static ResourceBundle rb=ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");
   private Calendar creationTime = null;
   private Calendar modificationTime = null;
   private Calendar alarmTime = null;
   private char flags = '\0';
   private String title=null;
   private int width = 0;
   private int height = 0;
   private int bodyLength = 0;
   private int l1=0;
   private int l2=0;
   private int dataLength = 0;

   class NotepadDataRecord {
      byte repeat = (byte)0;
      byte data   = (byte)0;
         NotepadDataRecord(byte r, byte d) {
            repeat=r;
            data=d;
         } // end-inner-constructor
   }; // end-inner-class

   private NotepadDataRecord[] recordSet;

   public static final char NOTEPAD_HAS_BODY    = (char)0x0001;
   public static final char NOTEPAD_HAS_NAME    = (char)0x0002;
   public static final char NOTEPAD_HAS_ALARM   = (char)0x0004;

// ==========================================================================
/** NotepadRecord default constructor.
 */
public NotepadRecord() {
   super();
} // end-constructor

// --------------------------------------------------------------------------

/** Create a NotepadRecord using the given DLPRecord.
 * @param record org.jSyncManager.API.Protocol.Util.DLPRecord
 */

public NotepadRecord(DLPRecord record) {
   this.recordID=record.getRecordID();
   this.index=record.getIndex();
   this.recordSize=record.getRecordSize();
   this.attributes=record.getAttributes();
   this.category=record.getCategory();
   this.data=record.getData();
   parseFields();
} // end-constructor

// ==========================================================================

/** Generate the raw data block from the existing fields.
 */
protected void generateData() {
} // end-method

// --------------------------------------------------------------------------

/** Parse the data fields.
 */
protected void parseFields() {
   int second, minute, hour, day, month, year;
   int i=0;
   
   // Parse out the creation time
   second=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   minute=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   hour=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   day=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   month=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   year=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   creationTime=new GregorianCalendar(year, month, day, hour, minute, second);

   // Skip 2 unknown bytes
   i+=2;

   // Parse out the modification time
   second=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   minute=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   hour=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   day=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   month=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   year=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   modificationTime=new GregorianCalendar(year, month, day, hour, minute, second);

   // Skip 2 unknown bytes
   i+=2;

   // Parse out the flags
   flags=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);

   if ((flags & NOTEPAD_HAS_ALARM)!=0) {
      // Parse out the alarm fields
      second=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
      minute=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
      hour=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
      day=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
      month=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
      year=UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
      alarmTime=new GregorianCalendar(year, month, day, hour, minute, second);
      // Skip 2 unknown bytes
      i+=2;
   } /* endif */

   if ((flags & NOTEPAD_HAS_NAME) !=0) {
      // Parse out the title
      int k=i, m=0;
      for (m=0;data[k++]!=(byte)0;m++); // Get the number of bytes in the string
      byte[] titleBytes=new byte[m];
      // Copy the data
      System.arraycopy(data, i, titleBytes, 0, m);
      // Make it a string
      title=new String(titleBytes);
      i+=m+1;
   } /* endif */

   if ((flags & NOTEPAD_HAS_BODY)!=0) {
      // Parse out the data info and the data points
      bodyLength=UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
      width=UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
      height=UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
      l1=UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
      l2=UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);
      dataLength=UnsignedByte.unsignedBytes2Int(data[i++], data[i++], data[i++], data[i++]);

      recordSet=new NotepadDataRecord[dataLength/2];

      for (int k=0;k<recordSet.length;k++) {
         recordSet[k]=new NotepadDataRecord(data[i++], data[i++]);
      } /* endfor */
   } /* endif */

   // Done!
} // end-method

// --------------------------------------------------------------------------
/** Parse the recordset data and return an ImageProducer image set.
 * @return ImageProducer
 */
public ImageProducer getImage() {
   //BufferedImage ret=new BufferedImage(width+8, height, BufferedImage.TYPE_BYTE_BINARY);

   // Tally the total number of bytes needed.
   int count = 0, x=0;
   for (int i=0;i<recordSet.length;i++) count+=UnsignedByte.intValue(recordSet[i].repeat)*8;

   // Create out data buffer array
   int[] buf=new int[count];

   for (int i=0;i<recordSet.length;i++) {
      // Unpack the records into the buffer
      for (int j=0;j<UnsignedByte.intValue(recordSet[i].repeat);j++) {
         //buf[x++]=recordSet[i].data;
         for (int k=0;k<8;k++) {
            if ((recordSet[i].data & 1<<(7-k))!=0) {
               buf[x++]=(255 << 24);
            } else {
               buf[x++]=Integer.MAX_VALUE;
            } /* endif */
         } /* endfor */
      } /* endfor */
   } /* endfor */

   //// Init the image objects
   //DataBufferByte buffer=new DataBufferByte(buf, count);
   //WritableRaster wr=Raster.createPackedRaster(buffer, width+8, height, 1, null);
   //ret.setData(wr);
   
   MemoryImageSource mis=new MemoryImageSource(getWidth(), getHeight(), buf, 0, getWidth());
   return mis;
} // end-method

// --------------------------------------------------------------------------
/** Get the creation time of this Notepad record.
 * @return Calendar Calendar time value.
 */
public Calendar getCreationTime() {
   return creationTime;
} // end-method

// --------------------------------------------------------------------------
/** Get the modification time of this Notepad record.
 * @return Calendar Calendar time value.
 */
public Calendar getModificationTime() {
   return modificationTime;
} // end-method

// --------------------------------------------------------------------------
/** Get the alarm time of this Notepad record.
 * @return Calendar Calendar time value.
 */
public Calendar getAlarmTime() {
   return alarmTime;
} // end-method

// --------------------------------------------------------------------------
/** Get the title string of this Notepad record.
 * @return String Title String value.
 */
public String getTitle() {
   return title;
} // end-method
         
// --------------------------------------------------------------------------
/** Get the width of the Notepad record image buffer.
 * @return int Width of the Notepad image.
 */
public int getWidth() {
   return width+8;
} // end-method

// --------------------------------------------------------------------------

/** Get the height of the Notepad record image buffer.
 * @return int height of the Notepad image.
 */
public int getHeight() {
   return height;
} // end-method

// ==========================================================================

} // end-class

