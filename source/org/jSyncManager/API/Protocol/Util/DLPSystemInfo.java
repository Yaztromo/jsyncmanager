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
// $Id: DLPSystemInfo.java,v 1.4 2003/04/13 22:48:09 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;


// ==========================================================================

/** The DLP System Info object class.
  * This class holds system information for the handheld.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:09 $.
  * @version $Revision: 1.4 $
  */

public class DLPSystemInfo implements Serializable {
   /** The ROM version of the device.                                   */
	private int romVersion=0;

   /** The locale ID of the handheld device.                            */
	private int localeID=0;

   /** The product ID size of the handheld.                             */
	private byte prodIDSize=0;

   /** The product ID of the handheld.                                  */
	private int productID=0;

   /** The DLP Version to report to the handheld.
     * Default is v1.3.
     */
	private DLPVersion dlpVersion=new DLPVersion(1,3); // Claim to be DLP ver 1.3

   /** The compatibility version to report to the handheld.
     * Default is 1.0.
     */
	private DLPVersion compatibilityVersion=new DLPVersion();

   /** The maximum size of a record.                                    */
	private int maxRecordSize=-1;

   /** A flag to denote wether or not extended info was reported.
     * This is set to <b>true</b> if extended info was reported, <b>false</b> otherwise.
     */
	private boolean extInfo=false;

// ==========================================================================

/** Construct a new System Info object based on the received arguments.
  * @param arg1 the first argument received in response to the system info request.
  * @param the secord argument received, or null if no second argument was received.
  * @exception DLPFunctionCallException if any parsing errors are detected.
  */
public DLPSystemInfo(byte arg1[], byte arg2[]) throws DLPFunctionCallException {
	int i = 0;

	try {
		setRomVersion(UnsignedByte.unsignedBytes2Int(arg1[i++], arg1[i++], arg1[i++], arg1[i++]));
		setLocaleID(UnsignedByte.unsignedBytes2Int(arg1[i++], arg1[i++], arg1[i++], arg1[i++]));
		i++;
		setProdIDSize(UnsignedByte.intValue(arg1[i++]));
		setProductID(UnsignedByte.unsignedBytes2Int(arg1[i++], arg1[i++], arg1[i++], arg1[i++]));

		if(arg2 != null) {
			int j = 0;
			extInfo = true;
			setDlpVersion(new DLPVersion(UnsignedByte.intValue(arg2[j++]) * 256 + UnsignedByte.intValue(arg2[j++]), UnsignedByte.intValue(arg2[j++]) * 256 + UnsignedByte.intValue(arg2[j++])));
			setCompatibilityVersion(new DLPVersion(UnsignedByte.intValue(arg2[j++]) * 256 + UnsignedByte.intValue(arg2[j++]), UnsignedByte.intValue(arg2[j++]) * 256 + UnsignedByte.intValue(arg2[j++])));
			setMaxRecordSize(UnsignedByte.unsignedBytes2Int(arg2[j++], arg2[j++], arg2[j++], arg2[j++]));
		}
	} catch(Throwable t) {
		throw new DLPFunctionCallException("Error while parsing System Info: " + t.toString()+"\n"+toString(), DLPFunctionCallException.NO_DLP_ERROR);
	}
} // end-constructor

// ==========================================================================

/** Get the compatibility DLP version for the handheld.
  * @return the compatibility DLP version of the handheld.
  */
public DLPVersion getCompatibilityVersion() {
	return compatibilityVersion;
} // end-method

// --------------------------------------------------------------------------

/** Get the DLP version for the handheld.
  * @return the DLP version of the handheld.
  */
public DLPVersion getDlpVersion() {
	return dlpVersion;
} // end-method

// --------------------------------------------------------------------------

/** Get the locale ID for the handheld.
  * @return the locale ID for the handheld.
  */
public int getLocaleID() {
	return localeID;
} // end-method

// --------------------------------------------------------------------------

/** Get the maximum record size for the handheld.
  * @return the maximum record size for the handheld.
  */
public int getMaxRecordSize() {
	return maxRecordSize;
} // end-method

// --------------------------------------------------------------------------

/** Get the product ID for the handheld.
  * @return the product ID for the handheld.
  */
public int getProductID() {
	return productID;
} // end-method

// --------------------------------------------------------------------------

/** Get the ROM version for the handheld.
  * @return the ROM version for the handheld.
  */
public int getRomVersion() {
	return romVersion;
} // end-method

// --------------------------------------------------------------------------

/** Set the compatibility DLP version of the handheld.
  * @param ver the compatibility DLP version of the handheld.
  */
private void setCompatibilityVersion(DLPVersion ver) {
	compatibilityVersion = ver;
} // end-method

// --------------------------------------------------------------------------

/** Set the DLP version of the handheld.
  * @param ver the DLP version of the handheld.
  */
private void setDlpVersion(DLPVersion ver) {
	dlpVersion = ver;
} // end-method

// --------------------------------------------------------------------------

/** Set the locale ID of the handheld.
  * @param i the locale ID of the handheld.
  */
private void setLocaleID(int i) {
	localeID = i;
} // end-method

// --------------------------------------------------------------------------

/** Set the maximum record size of the handheld.
  * @param ver the maximum record size of the handheld.
  */
private void setMaxRecordSize(int i) {
	maxRecordSize = i;
} // end-method

// --------------------------------------------------------------------------

/** Set the product ID size of the handheld.
  * @param ver the product ID size of the handheld.
  */
private void setProdIDSize(int i) {
	prodIDSize=(byte)i;
} // end-method

// --------------------------------------------------------------------------

/** Set the product ID of the handheld.
  * @param ver the product ID of the handheld.
  */
private void setProductID(int i) {
	productID = i;
} // end-method

// --------------------------------------------------------------------------

/** Set the ROM version of the handheld.
  * @param ver the ROM version of the handheld.
  */
private void setRomVersion(int i) {
	romVersion = i;
} // end-method

// --------------------------------------------------------------------------

/** Retrieve a human-readable String representing this object.
  * @return a human-readable String representing this object.
  */
public String toString() {
	StringBuffer stringbuffer = new StringBuffer();
	stringbuffer.append("ROM Version:           " + romVersion + "\n");
	stringbuffer.append("Locale ID:             " + localeID + "\n");
	stringbuffer.append("Product ID:            " + productID + "\n");

	if(!extInfo) {
		return stringbuffer.toString();
	} else {
		stringbuffer.append("DLP Version:           " + dlpVersion.toString() + "\n");
		stringbuffer.append("Compatibility Version: " + compatibilityVersion.toString() + "\n");
		stringbuffer.append("Maximum record Size:   " + maxRecordSize + "\n");
		return stringbuffer.toString();
	}
} // end-method

// ==========================================================================

} // end-class

