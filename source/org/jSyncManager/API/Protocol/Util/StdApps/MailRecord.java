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
// $Id: MailRecord.java,v 1.16 2003/03/24 04:19:37 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util.StdApps;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Protocol.Util.DLPRecord;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.util.*;

// ==========================================================================

/** Record parser/generater for the Mail Database record format.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/03/24 04:19:37 $.
  * @version $Revision: 1.16 $
  */

public class MailRecord extends DLPRecord {
   protected static ResourceBundle rb=ResourceBundle.getBundle("org.jSyncManager.API.Resources.Text.JSyncManAPIResources");

   private Calendar messageTime = null;
   private byte flags = (byte)0;
   private String subject = null;
   private String from = null;
   private String to = null;
   private String cc = null;
   private String bcc = null;
   private String replyTo = null;
   private String sentTo = null;
   private String body = null;

   public static final byte PRIORITY_HIGH    = (byte)0x00;
   public static final byte PRIORITY_NORMAL  = (byte)0x01;
   public static final byte PRIORITY_LOW     = (byte)0x10;

   public static final byte READ_FLAG                 = (byte)0x80;
   public static final byte SIGNATURE_FLAG            = (byte)0x40;
   public static final byte CONFIRM_READ_FLAG         = (byte)0x20;
   public static final byte CONFIRM_DELIVERY_FLAG     = (byte)0x10;
   public static final byte PRIORITY_FLAG             = (byte)0x0C;
   public static final byte ADDRESSING_FLAG           = (byte)0x03;

   public static final int READ_FLAG_ROTATE              = 7;   
   public static final int SIGNATURE_FLAG_ROTATE         = 6;
   public static final int CONFIRM_READ_FLAG_ROTATE      = 5;
   public static final int CONFIRM_DELIVERY_FLAG_ROTATE  = 4;
   public static final int PRIORITY_FLAG_ROTATE          = 2;
   public static final int ADDRESSING_FLAG_ROTATE        = 0;

   public static final int ADDRESSING_SENT_TO            = 0x00;
   public static final int ADDRESSING_SENT_CC            = 0x01;
   public static final int ADDRESSING_SENT_BCC           = 0x02;

// ==========================================================================

/**
  *
  */
public MailRecord() {
   super();
} //end-method

// --------------------------------------------------------------------------

/**
  *
  * @param record org.jSyncManager.API.Protocol.Util.DLPRecord
  */

public MailRecord(DLPRecord record) {
	this.recordID=record.getRecordID();
	this.index=record.getIndex();
	this.recordSize=record.getRecordSize();
	this.attributes=record.getAttributes();
	this.category=record.getCategory();
	this.data=record.getData();
	parseFields();
} //end-method

// ==========================================================================


public void setRecord(MailRecord record) {
	this.recordID=record.getRecordID();
	this.index=record.getIndex();
	this.recordSize=record.getRecordSize();
	this.attributes=record.getAttributes();
	this.category=record.getCategory();
	this.data=record.getData();
	parseFields();
} // end-method

// --------------------------------------------------------------------------

/**
  */
protected void parseFields() {
   int i=0;int j;

   // Check to ensure there is something to parse first.
   // There should be at least 14 bytes.
   if (data==null || data.length<14 || checkAttribute(DLPRecord.DELETED)) return;

   // Start by parsing the date and time
   char date = UnsignedByte.unsignedBytes2Char(data[i++], data[i++]);
   byte hours = data[i++];
   byte minutes = data[i++];
   messageTime = DateBookRecordEntry.convertDateTime(hours, minutes, date);

   flags = data[i++];
   i++;                 // Skip the reserved byte

   subject = parseString(data, i);
   if (subject!=null) i+=subject.length()+1;
   else i++;

   from = parseString(data, i);
   if (from!=null) i+=from.length()+1;
   else i++;

   to = parseString(data, i);
   if (to !=null) i+=to.length()+1;
   else i++;

   cc = parseString(data, i);
   if (cc!=null) i+=cc.length()+1;
   else i++;

   bcc = parseString(data, i);
   if (bcc!=null) i+=bcc.length()+1;
   else i++;

   replyTo = parseString(data, i);
   if (replyTo!=null) i+=replyTo.length()+1;
   else i++;

   sentTo = parseString(data, i);
   if (sentTo!=null) i+=sentTo.length()+1;
   else i++;

   body = parseString(data, i);
} // end-method

// --------------------------------------------------------------------------

protected synchronized void generateData() {
   // Calculate the new size for the record
   int size=14;                // Date, Time, and Flags, plus the null terminations for the char array fields.
   if (subject!=null)   size+=subject.length();
   if (from!=null)      size+=from.length();
   if (to!=null)        size+=to.length();
   if (cc!=null)        size+=cc.length();
   if (bcc!=null)       size+=bcc.length();
   if (replyTo!=null)   size+=replyTo.length();
   if (sentTo!=null)    size+=sentTo.length();
   if (body!=null)      size+=body.length();

   // Ensure we have an even number of bytes
   if (size%2==1) size++;

   data = new byte[size];
   int i=0;

   // Convert the messageTime to a set of date/time bytes.
   // DateBookRecordEntry has a method that does this already, 
   // but it does the conversion in time/date format to conform to
   // Palm's database format.  Why can't they just keep these things consistent???

   byte[] datetime = DateBookRecordEntry.getDateBytesFromCalendar(messageTime);
   byte[] temp;

   // Swap the bytes around
   data[i++] = datetime[2];data[i++] = datetime[3];   // Date
   data[i++] = datetime[0];data[i++] = datetime[1];   // Time

   // Write in the flags.
   data[i++]=flags;
   data[i++]=(byte)0;      // Add the reserved byte

   // Write in all of the byte arrays
   
   if (subject!=null) {
      temp=subject.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
   } /* endif */
   data[i++] = (byte)0;

   if (from!=null) {
      temp=from.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
   } /* endif */
   data[i++] = (byte)0;

   if (to!=null) {
      temp=to.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
   } /* endif */
   data[i++] = (byte)0;

   if (cc!=null) {
      temp=cc.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
   } /* endif */
   data[i++] = (byte)0;

   if (bcc!=null) {
      temp=bcc.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
   } /* endif */
   data[i++] = (byte)0;

   if (replyTo!=null) {
      temp=replyTo.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
   } /* endif */
   data[i++] = (byte)0;

   if (sentTo!=null) {
      temp=sentTo.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
   } /* endif */
   data[i++] = (byte)0;

   if (body!=null) {
      temp=body.getBytes();
      System.arraycopy(temp, 0, data, i, temp.length);
      i+=temp.length;
   } /* endif */
   data[i++] = (byte)0;

   // Alignment byte, if necessary.
   if (i<data.length) data[i++] = (byte)0;
} // end-method

// --------------------------------------------------------------------------

private String parseString(byte[] array, int i) {
   int j=0, k=i, m=0;

   // If the first byte is null, or if we're past the end of the data array, return a null string
   if (k>=array.length || array[k]==(byte)0) return null;

   // Count up the bytes
   while (k+m<array.length && array[k+m]!=(byte)0) m++;
   byte[] temp = new byte[m];

   while (array[k]!=(byte)0) {
      temp[j++]=array[k++];
   } /* endwhile */

   return new String(temp);
} // end-method

// --------------------------------------------------------------------------

public Calendar getTime() {
   return messageTime;
} // end-method

// --------------------------------------------------------------------------

public String getSubject() {
   return subject;
} // end-method

// --------------------------------------------------------------------------

public String getFrom() {
   return from;
} // end-method

// --------------------------------------------------------------------------

public String getTo() {
   return to;
} // end-method

// --------------------------------------------------------------------------

public String getCC() {
   return cc;
} // end-method

// --------------------------------------------------------------------------

public String getBCC() {
   return bcc;
} // end-method

// --------------------------------------------------------------------------

public String getReplyTo() {
   return replyTo;
} // end-method

// --------------------------------------------------------------------------

public String getSentTo() {
   return sentTo;
} // end-method

// --------------------------------------------------------------------------

public String getMessageBody() {
   return body;
} // end-method

// --------------------------------------------------------------------------

public byte getFlags() {
   return flags;
} // end-method

// --------------------------------------------------------------------------

public void setTime(Calendar s) {
   messageTime = s;
} // end-method

// --------------------------------------------------------------------------

public void setSubject(String s) {
   subject = s;
} // end-method

// --------------------------------------------------------------------------

public void setFrom(String s) {
   from = s;
} // end-method

// --------------------------------------------------------------------------

public void setTo(String s) {
   to = s;
} // end-method

// --------------------------------------------------------------------------

public void setCC(String s) {
   cc = s;
} // end-method

// --------------------------------------------------------------------------

public void setBCC(String s) {
   bcc = s;
} // end-method

// --------------------------------------------------------------------------

public void setReplyTo(String s) {
   replyTo = s;
} // end-method

// --------------------------------------------------------------------------

public void setSentTo(String s) {
   sentTo = s;
} // end-method

// --------------------------------------------------------------------------

public void setMessageBody(String s) {
   body = s;
} // end-method

// --------------------------------------------------------------------------

public void setFlags(byte newflags) {
   flags = newflags;
} // end-method

// --------------------------------------------------------------------------

public boolean getReadFlag() {
   return ((flags & READ_FLAG) >> READ_FLAG_ROTATE) == 1;
} // end-method

// --------------------------------------------------------------------------

public boolean getSignatureFlag() {
   return ((flags & SIGNATURE_FLAG) >> SIGNATURE_FLAG_ROTATE) == 1;
} // end-method

// --------------------------------------------------------------------------

public boolean getConfirmReadFlag() {
   return ((flags & CONFIRM_READ_FLAG) >> CONFIRM_READ_FLAG_ROTATE) == 1;
} // end-method

// --------------------------------------------------------------------------

public boolean getConfirmDeliveryFlag() {
   return ((flags & CONFIRM_DELIVERY_FLAG) >> CONFIRM_DELIVERY_FLAG_ROTATE) == 1;
} // end-method

// --------------------------------------------------------------------------

public int getPriority() {
   return (flags & PRIORITY_FLAG) >> PRIORITY_FLAG_ROTATE;
} // end-method

// --------------------------------------------------------------------------

public int getAddressing() {
   return (flags & ADDRESSING_FLAG) >> ADDRESSING_FLAG_ROTATE;
} // end-method

// --------------------------------------------------------------------------

public void setReadFlag(boolean b) {
   if (b) flags|=READ_FLAG;
   else flags&=(256-READ_FLAG);
} // end-method

// --------------------------------------------------------------------------

public void setSignatureFlag(boolean b) {
   if (b) flags |= SIGNATURE_FLAG;
   else flags &= (256 - SIGNATURE_FLAG);
} // end-method

// --------------------------------------------------------------------------

public void setConfirmReadFlag(boolean b) {
   if (b) flags |= CONFIRM_READ_FLAG;
   else flags &= (256 - CONFIRM_READ_FLAG);
} // end-method

// --------------------------------------------------------------------------

public void setConfirmDeliveryFlag(boolean b) {
   if (b) flags |= CONFIRM_DELIVERY_FLAG;
   else flags &= (256 - CONFIRM_DELIVERY_FLAG);
} // end-method

// --------------------------------------------------------------------------

public void setPriority(int priority) throws IndexOutOfBoundsException {
   if (priority <0 || priority > 2) throw new IndexOutOfBoundsException("Value "+priority+" is either less than 0 or greater than 2.");
   if (priority==PRIORITY_HIGH) flags &= (256-PRIORITY_FLAG);  // Clear the flags
   if (priority==PRIORITY_LOW) flags|=PRIORITY_FLAG;           // Set both flags
   if (priority==PRIORITY_NORMAL) {
      flags|=0x04;   // Set the high bit   
      flags&=0xF7;   // Clear the low bit
   } /* endif */
} // end-method

// --------------------------------------------------------------------------

public void setAddressing(int addressing) throws IndexOutOfBoundsException {
   if (addressing <0 || addressing > 2) throw new IndexOutOfBoundsException("Value "+addressing+" is either less than 0 or greater than 2.");
   if (addressing==ADDRESSING_SENT_TO) flags &= (256-ADDRESSING_FLAG);  // Clear the flags
   if (addressing==ADDRESSING_SENT_BCC) flags|=ADDRESSING_FLAG;           // Set both flags
   if (addressing==ADDRESSING_SENT_CC) {
      flags|=0x02;   // Set the high bit   
      flags&=0xFE;   // Clear the low bit
   } /* endif */
} // end-method

// --------------------------------------------------------------------------

public String toString() {
   StringBuffer sb=new StringBuffer();
   int i;

   if (to!=null) {
      sb.append(rb.getString("To"));
      for (i=0;i<16-rb.getString("To").length();i++) sb.append(' ');
      sb.append(to);
      sb.append('\n');
   } // end-if

   if (from!=null) {
      sb.append(rb.getString("From"));
      for (i=0;i<16-rb.getString("From").length();i++) sb.append(' ');
      sb.append(from);
      sb.append('\n');
   } // end-if

   if (cc!=null) {
      sb.append(rb.getString("CC"));
      for (i=0;i<16-rb.getString("CC").length();i++) sb.append(' ');
      sb.append(cc);
      sb.append('\n');
   } // end-if

   if (bcc!=null) {
      sb.append(rb.getString("BCC"));
      for (i=0;i<16-rb.getString("BCC").length();i++) sb.append(' ');
      sb.append(bcc);
      sb.append('\n');
   } // end-if

   if (sentTo!=null) {
      sb.append(rb.getString("SentTo"));
      for (i=0;i<16-rb.getString("SentTo").length();i++) sb.append(' ');
      sb.append(sentTo);
      sb.append('\n');
   } // end-if

   if (replyTo!=null) {
      sb.append(rb.getString("ReplyTo"));
      for (i=0;i<16-rb.getString("ReplyTo").length();i++) sb.append(' ');
      sb.append(replyTo);
      sb.append('\n');
   } // end-if

   if (subject!=null) {
      sb.append(rb.getString("Subject"));
      for (i=0;i<16-rb.getString("Subject").length();i++) sb.append(' ');
      sb.append(subject);
      sb.append('\n');
   } // end-if

   sb.append("--------------------\n\n");

   if (body!=null) {
      sb.append(body);
      sb.append('\n');
   } // end-if

   return sb.toString();
} // end-method

// ==========================================================================

} // end-class
