/*
 * $Id: SFDateColumn.java,v 1.1 2005/08/31 18:03:57 evilpenguin Exp $
 * Created on Jun 15, 2005
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

import java.text.*;

/**
 * This is a concrete class that implements a SatelliteForms Date field.
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public class SFDateColumn extends SFColumn {

	/**
	 * @param cdef
	 * @param pos
	 */
	public SFDateColumn(byte[] cdef, int pos) {
		super(cdef, pos);

		// A date is one of those fixed size columns
		colSize = 8;
	}

	/**
	 * Create the data column fragment from the "futureValue" of this
	 * column. This takes the value set for the column and
	 * converts it to a byte array compatible with a SatelliteForms
	 * table.
	 * 
	 * @see org.jSyncManager.API.Conduit.SatelliteForms.SFColumn#setValue(org.jSyncManager.API.Protocol.Util.DLPRecord,
	 *      java.lang.String)
	 */
	public byte[] getDBItem() throws SFTableException {
		byte[] dbItem = new byte[9];
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat dfts = new SimpleDateFormat("yyyyMMdd");
		java.util.Date dateToSet = null;
		int startPos = 1;

		dbItem[0] = 0x08; // Size of a date field

		try {
			if (futureValue != null)
				dateToSet = df.parse(futureValue);
		} catch (ParseException e) {
			throw new SFTableException("Could not parse date, reason ["
					+ e.getMessage() + "]");
		}

		String dts = "19710101";

		if (dateToSet != null) {
			dts = dfts.format(dateToSet);
		}

		byte[] dtsb = dts.getBytes();

		for (int x = 1; x < 9; x++) {
			dbItem[x] = dtsb[x - 1];
		}

		return dbItem;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.jSyncManager.API.Conduit.SatelliteForms.SFColumn#getValue(org.jSyncManager.API.Protocol.Util.DLPRecord)
	 */
	public String getValue() throws SFTableException {
		SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd");
		SimpleDateFormat dfrv = new SimpleDateFormat("yyyy-MM-dd");
		byte[] data = new byte[8];
		java.util.Date parsedDate = null;

		System.arraycopy(this.getDataArray(), 0, data, 0, this.getDataSize());
		String strToParse = new String(data);

		try {
			parsedDate = df.parse(strToParse);
		} catch (ParseException e) {
			throw new SFTableException("Could not parse date, reason ["
					+ e.getMessage() + "]");
		}

		String rv = dfrv.format(parsedDate);

		return rv;
	}

	public String toString() {
		String rv = super.toString();

		try {
			rv = rv + " Value [" + new String(this.getDataArray()) + "]";
		} catch (Exception e) {
			// toString *NEVER* fails!
		}

		return rv;
	}

}
