/*
 * $Id: SFLongColumn.java,v 1.1 2005/08/31 18:03:57 evilpenguin Exp $
 * 
 * Created on Jun 15, 2005
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

/**
 * This is the concrete class for a 64-bit integer.
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public class SFLongColumn extends SFColumn {

	/**
	 * @param cdef
	 * @param pos
	 */
	public SFLongColumn(byte[] cdef, int pos) {
		super(cdef, pos);
		// A long is 8 bytes, 64 bits.
		colSize = 8;
	}

	/**
	 * Create the data column fragment from the "futureValue" of this
	 * column. This takes the value set for the column and
	 * converts it to a byte array compatible with a SatelliteForms
	 * table.
	 */
	public byte[] getDBItem() throws SFTableException {
		byte[] rv = new byte[9];
		Long i;

		try {
			i = new Long(futureValue);
		} catch (Exception e) {
			i = new Long("0");
		}

		long val = i.longValue();
		int startPos = 0;

		rv[startPos++] = 0x08; // Size of a long int

		rv[startPos++] = (byte) ((val >> 56) & 0xff);
		rv[startPos++] = (byte) ((val >> 48) & 0xff);
		rv[startPos++] = (byte) ((val >> 40) & 0xff);
		rv[startPos++] = (byte) ((val >> 32) & 0xff);
		rv[startPos++] = (byte) ((val >> 24) & 0xff);
		rv[startPos++] = (byte) ((val >> 16) & 0xff);
		rv[startPos++] = (byte) ((val >> 8) & 0xff);
		rv[startPos++] = (byte) (val & 0xff);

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
				return "0";
			}
		}

		if ((val == null) || (val.length != 8)) {
			return "0";
		}

		i += (val[0] << 56) & 0xff00000000000000L;
		i += (val[1] << 48) & 0x00ff000000000000L;
		i += (val[2] << 40) & 0x0000ff0000000000L;
		i += (val[3] << 32) & 0x000000ff00000000L;
		i += (val[4] << 24) & 0x00000000ff000000L;
		i += (val[5] << 16) & 0x0000000000ff0000L;
		i += (val[6] << 8) & 0x000000000000ff00L;
		i += (val[7]) & 0x00000000000000ffL;

		return "" + i;
	}

}
