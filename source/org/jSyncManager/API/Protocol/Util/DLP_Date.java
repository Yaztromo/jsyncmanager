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
// $Id: DLP_Date.java,v 1.1.1.1 2002/11/27 17:28:11 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;
import java.util.*;

/** DLP_Date class.
  * This class holds date information.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:11 $.
  * @version $Revision: 1.1.1.1 $
  */
  
public class DLP_Date implements Serializable {
	private char year;
	private byte month;
	private byte day;
	private byte hour;
	private byte minute;
	private byte second;
public DLP_Date() {
	GregorianCalendar gregoriancalendar = new GregorianCalendar();
	gregoriancalendar.setTime(new Date());
	year = (char)gregoriancalendar.get(1);
	month = (byte)gregoriancalendar.get(2);
	day = (byte)gregoriancalendar.get(5);
	hour = (byte)gregoriancalendar.get(11);
	if(hour == 24) hour = 0;
	minute = (byte)gregoriancalendar.get(12);
	second = (byte)gregoriancalendar.get(13);
}
public DLP_Date(Calendar calendar) throws InvalidDLPDateException {
	if(calendar == null) throw new InvalidDLPDateException("Calendar object is null.");
	year = (char)calendar.get(1);
	month = (byte)(calendar.get(2) + 1);
	day = (byte)calendar.get(5);
	hour = (byte)calendar.get(11);
	if(hour == 24) hour = 0;
	minute = (byte)calendar.get(12);
	second = (byte)calendar.get(13);
}
public DLP_Date(byte abyte0[]) throws InvalidDLPDateException {
	if(abyte0.length != 8) throw new InvalidDLPDateException("This is not a date array!");
	year = (char)(UnsignedByte.intValue(abyte0[0]) * 256 + UnsignedByte.intValue(abyte0[1]));

	if(year < '\u076C') {
		year = 0;
		month = 0;
		day = 0;
		hour = 0;
		minute = 0;
		second = 0;
		return;
	}

	month = abyte0[2];
	day = abyte0[3];
	hour = abyte0[4];
	minute = abyte0[5];
	second = abyte0[6];

	if(((((((((((year < '\u076C') | (month < 1)) | (month > 12)) | (day < 1)) | (day > 31)) | (hour < 0)) | (hour > 23)) | (minute < 0)) | (minute > 59)) | (second < 0)) | (second > 59)) {
		throw new InvalidDLPDateException("Invalid date array values detected!");
	} else {
		return;
	}
}
public static char calendar2DateType(Calendar calendar) {
	int i = 0;
	int j = calendar.get(1) - 1904;
	int k = calendar.get(2) + 1;
	int l = calendar.get(5);
	i += j * 512;
	i += k * 32;
	i += l;
	return (char)i;
}
public byte[] convertToBytes() throws InvalidDLPDateException {
	byte abyte0[] = new byte[8];
	abyte0[0] = (byte)(year / 256);
	abyte0[1] = (byte)(year % 256);
	abyte0[2] = month;
	abyte0[3] = day;
	abyte0[4] = hour;
	abyte0[5] = minute;
	abyte0[6] = second;
	abyte0[7] = 0;
	return abyte0;
}
public Calendar convertToCalendar() throws InvalidDLPDateException {
	GregorianCalendar gregoriancalendar = new GregorianCalendar();
	gregoriancalendar.set(year, month - 1, day, hour, minute, second);
	return gregoriancalendar;
}
public int convertToSeconds() {
	long l;

	try {
		Calendar calendar = convertToCalendar();
		long l1 = calendar.getTime().getTime();
		long l3 = new GregorianCalendar(1904, 0, 1, 0, 0, 0).getTime().getTime();
		return (int)(l1 - l3);
	} catch(Exception ex) {
		l = new GregorianCalendar().getTime().getTime();
	}

	long l2 = new GregorianCalendar(1904, 0, 1, 0, 0, 0).getTime().getTime();
	return (int)(l - l2);
}
public static Calendar dateType2Calendar(byte abyte0[], int i) {
	char c = UnsignedByte.unsignedBytes2Char(abyte0[i], abyte0[i + 1]);
	int j = 1904;
	int k = -1;
	j += (c & 0xfe00) / 512;
	k += (c & 0x1e0) / 32;
	int l = c & 0x1f;
	return new GregorianCalendar(j, k, l);
}
static Calendar seconds2Calendar(int i) {
	GregorianCalendar gregoriancalendar = new GregorianCalendar(1904, 0, 1, 0, 0, 0);
	GregorianCalendar gregoriancalendar1 = new GregorianCalendar();
	Date date = new Date();
	date.setTime((long)i + gregoriancalendar.getTime().getTime());
	gregoriancalendar1.setTime(date);
	return gregoriancalendar1;
}
public String toString() {
	if(year != 0) {
		try {
			return convertToCalendar().getTime().toString();
		} catch(InvalidDLPDateException ex) {
			return "error";
		}
	} else {
		return "null";
	}
}
}
