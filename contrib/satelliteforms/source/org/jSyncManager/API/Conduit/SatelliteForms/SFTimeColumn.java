/*
 * $Id: SFTimeColumn.java,v 1.1 2005/08/31 18:03:57 evilpenguin Exp $
 * Created on Jun 15, 2005
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 * This class represents a SatelliteForms time field.
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public class SFTimeColumn extends SFColumn {

	/**
	 * @param cdef
	 * @param pos
	 */
	public SFTimeColumn(byte[] cdef, int pos) {
		super(cdef, pos);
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
		// This defines the format being passed in
		SimpleDateFormat df = new SimpleDateFormat("HH:mm:ss");
		// This defines the format in the record
		SimpleDateFormat dfts = new SimpleDateFormat("HH:mm:ss");
		java.util.Date dateToSet = null;
		int startPos = 0;
		byte[] rv = new byte[9];

		try {
			dateToSet = df.parse(futureValue);
		} catch (Exception e) {
			// We decided that missing times would just be set to midnight
			//			throw new SFTableException("Could not parse time, reason ["
			//					+ e.getMessage() + "]");
			try {
				dateToSet = df.parse("00:00:00");
			} catch (Exception e2) {
				// Always works
			}
		}

		rv[0] = 0x08; // Size of a time field

		String dts = dfts.format(dateToSet);
		byte[] dtsb = dts.getBytes();

		for (int x = 1; x < 9; x++) {
			rv[x] = dtsb[x - 1];
		}

		return rv;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.jSyncManager.API.Conduit.SatelliteForms.SFColumn#getValue(org.jSyncManager.API.Protocol.Util.DLPRecord)
	 */
	public String getValue() throws SFTableException {
		SimpleDateFormat df = new SimpleDateFormat("HH:mm:ss");
		SimpleDateFormat dfrv = new SimpleDateFormat("HH:mm:ss");
		byte[] data = new byte[8];
		java.util.Date parsedDate = null;

		System.arraycopy(this.getDataArray(), 0, data, 0, this.getDataSize());
		String strToParse = new String(data);

		try {
			parsedDate = df.parse(strToParse);
		} catch (ParseException e) {
			throw new SFTableException("Could not parse time, reason ["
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
