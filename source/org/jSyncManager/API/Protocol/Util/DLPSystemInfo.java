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
// $Id: DLPSystemInfo.java,v 1.3 2003/01/17 10:12:08 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Protocol.Util;

import org.jSyncManager.API.Protocol.DLPFunctionCallException;
import org.jSyncManager.API.Tools.UnsignedByte;
import java.io.Serializable;


// ==========================================================================

/** DLPSystemInfo class.
  * This class holds system information.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/01/17 10:12:08 $.
  * @version $Revision: 1.3 $
  */

public class DLPSystemInfo implements Serializable {
	private int romVersion=0;
	private int localeID=0;
	private byte prodIDSize=0;
	private int productID=0;
	private DLPVersion dlpVersion=new DLPVersion(1,3); // Claim to be DLP ver 1.3
	private DLPVersion compatibilityVersion=new DLPVersion();
	private int maxRecordSize=-1;
	private boolean extInfo=false;

// ==========================================================================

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

public DLPVersion getCompatibilityVersion() {
	return compatibilityVersion;
} // end-method

// --------------------------------------------------------------------------

public DLPVersion getDlpVersion() {
	return dlpVersion;
} // end-method

// --------------------------------------------------------------------------

public int getLocaleID() {
	return localeID;
} // end-method

// --------------------------------------------------------------------------

public int getMaxRecordSize() {
	return maxRecordSize;
} // end-method

// --------------------------------------------------------------------------

public int getProductID() {
	return productID;
} // end-method

// --------------------------------------------------------------------------

public int getRomVersion() {
	return romVersion;
} // end-method

// --------------------------------------------------------------------------

private void setCompatibilityVersion(DLPVersion dlpversion) {
	compatibilityVersion = dlpversion;
} // end-method

// --------------------------------------------------------------------------

private void setDlpVersion(DLPVersion dlpversion) {
	dlpVersion = dlpversion;
} // end-method

// --------------------------------------------------------------------------

private void setLocaleID(int i) {
	localeID = i;
} // end-method

// --------------------------------------------------------------------------

private void setMaxRecordSize(int i) {
	maxRecordSize = i;
} // end-method

// --------------------------------------------------------------------------

private void setProdIDSize(int i) {
	prodIDSize=(byte)i;
} // end-method

// --------------------------------------------------------------------------

private void setProductID(int i) {
	productID = i;
} // end-method

// --------------------------------------------------------------------------

private void setRomVersion(int i) {
	romVersion = i;
} // end-method

// --------------------------------------------------------------------------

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
