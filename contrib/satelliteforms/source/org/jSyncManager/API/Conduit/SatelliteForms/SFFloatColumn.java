/*
 * $Id: SFFloatColumn.java,v 1.1 2005/08/31 18:03:57 evilpenguin Exp $
 * 
 * Created on Jun 15, 2005
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

/**
 * This class handles the SatelliteForms floating point field type.
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public class SFFloatColumn extends SFColumn {

	/**
	 * @param cdef
	 * @param pos
	 */
	public SFFloatColumn(byte[] cdef, int pos) {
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
		Double dval;

		try {
			dval = new Double(futureValue);
		} catch (Exception e) {
			dval = new Double("0.0");
		}

		byte[] rv = new byte[9];
		long val = Double.doubleToLongBits(dval.doubleValue());
		int startPos = 0;

		rv[startPos++] = 0x08; // Size of a double
		rv[startPos++] = (byte) ((val >> 56) & 0x00ff);
		rv[startPos++] = (byte) ((val >> 48) & 0x00ff);
		rv[startPos++] = (byte) ((val >> 40) & 0x00ff);
		rv[startPos++] = (byte) ((val >> 32) & 0x00ff);
		rv[startPos++] = (byte) ((val >> 24) & 0x00ff);
		rv[startPos++] = (byte) ((val >> 16) & 0x00ff);
		rv[startPos++] = (byte) ((val >> 8) & 0x00ff);
		rv[startPos++] = (byte) (val & 0x00ff);

		return rv;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.jSyncManager.API.Conduit.SatelliteForms.SFColumn#getValue(org.jSyncManager.API.Protocol.Util.DLPRecord)
	 */
	public String getValue() throws SFTableException {
		byte[] val = null;
		long i = 0;

		try {
			val = this.getDataArray();
		} catch (SFTableException ste) {
			if (ste.getMessage().startsWith("NULL data")) {
				return "0.0";
			}
		}

		if ((val == null) || (val.length != 8)) {
			return "0.0";
		}

		i += (((val[0] & 0x00ffL) << 56) & 0xff00000000000000L);
		i += (((val[1] & 0x00ffL) << 48) & 0x00ff000000000000L);
		i += (((val[2] & 0x00ffL) << 40) & 0x0000ff0000000000L);
		i += (((val[3] & 0x00ffL) << 32) & 0x000000ff00000000L);
		i += (((val[4] & 0x00ffL) << 24) & 0x00000000ff000000L);
		i += (((val[5] & 0x00ffL) << 16) & 0x0000000000ff0000L);
		i += (((val[6] & 0x00ffL) << 8) & 0x000000000000ff00L);
		i += ((val[7] & 0x00ffL) & 0x00000000000000ffL);

		return "" + Double.longBitsToDouble(i);
	}

}
