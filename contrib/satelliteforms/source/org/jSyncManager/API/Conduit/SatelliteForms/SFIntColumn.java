/*
 * $Id: SFIntColumn.java,v 1.1 2005/08/31 18:03:57 evilpenguin Exp $
 * 
 * Created on Jun 14, 2005
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

/**
 * Subclass of {@link SFColumn}to handle integer SF data.
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public class SFIntColumn extends SFColumn {

	public SFIntColumn(byte[] cdef, int pos) {
		super(cdef, pos);
		// This is one of those of a fixed size
		colSize = 4;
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
		byte[] rv = new byte[5];
		Integer i;

		try {
			i = new Integer(futureValue);
		} catch (Exception pe) {
			i = new Integer(0);
		}

		int val = i.intValue();
		int startPos = 0;

		rv[startPos++] = 0x04; // Size of an int

		rv[startPos++] = (byte) ((val >> 24) & 0x000000ff);
		rv[startPos++] = (byte) ((val >> 16) & 0x000000ff);
		rv[startPos++] = (byte) ((val >> 8) & 0x000000ff);
		rv[startPos++] = (byte) (val & 0x000000ff);

		return rv;
	}

	/**
	 * The getValue for integer columns never returns null. A Null is a zero.
	 * 
	 * @see org.jSyncManager.API.Conduit.SatelliteForms.SFColumn#getValue(org.jSyncManager.API.Protocol.Util.DLPRecord)
	 */
	public String getValue() throws SFTableException {
		byte[] val = null;
		int i = 0;

		try {
			val = this.getDataArray();
		} catch (SFTableException ste) {
			if (ste.getMessage().startsWith("NULL data")) {
				return "0";
			}
		}

		if ((val == null) || (val.length != 4)) {
			return "0";
		}

		i += (val[0] << 24) & 0xff000000;
		i += (val[1] << 16) & 0x00ff0000;
		i += (val[2] << 8) & 0x0000ff00;
		i += (val[3]) & 0x000000ff;

		return "" + i;
	}

}
