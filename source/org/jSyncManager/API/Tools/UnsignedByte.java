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
// $Id: UnsignedByte.java,v 1.4 2002/11/19 00:25:30 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Tools;

/** A simple class for manipulating standard Java signed bytes as if 
  * they were Unsigned bytes.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/19 00:25:30 $.
  * @version $Revision: 1.4 $
  */

public class UnsignedByte {

/** This class is populated with static methods, and thus 
  * cannot be instantiated.
  */

private UnsignedByte() {
}
/** Increments the given byte by one.
  * Note that if b = 255 unsigned (-1 signed), incrementing it by one
  * will return zero.
  * @param b the byte to increment.
  * @return b incremented by 1.
  */

public static byte increment(byte b) {
	if(b == 127) return -128;
	else return ++b;
}
/** Returns the value of the specified byte in unsigned form as an integer.
  * @param b the byte the unsign and return as an int.
  * @return unsigned b represened as an integer.
  */

public static int intValue(byte b) {
	if(b >= 0) return b;
	else return 256 + b;
}
/** Returns the string representation of the specified byte
  * in unsigned form as a two-digit hex value.
  * @param b the byte to represent as a hex string
  * @return b represented as a hex string.
  */

public static String toString(byte b) {
	int i = intValue(b);
	char c;
	if(i / 16 < 10) c = (char)(i / 16 + 48);
	else c = (char)(i / 16 + 55);

	char c1;
	if(i % 16 < 10) c1 = (char)(i % 16 + 48);
	else c1 = (char)(i % 16 + 55);

	return new String("" + c + "" + c1);
}
/** Converts two bytes into a single char value.
  * @param b1 the first (high order) byte.
  * @param b2 the second (low-order) byte.
  * @return b1 and b2 as a single char.
  */

public static char unsignedBytes2Char(byte b1, byte b2) {
	return (char)(intValue(b1) * 256 + intValue(b2));
}
/** Converts two bytes into a single int value.
  * @param b1 the first (high order) byte.
  * @param b2 the second byte.
  * @param b3 the third byte.
  * @param b4 the fourth (low-order) byte.
  * @return b1, b2, b3 and b4 as a single int.
  */

public static int unsignedBytes2Int(byte b1, byte b2, byte b3, byte b4) {
	return intValue(b1) * 0x1000000 + intValue(b2) * 0x10000 + intValue(b3) * 256 + intValue(b4);
}
}
