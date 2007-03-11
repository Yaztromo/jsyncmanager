package org.jSyncManager.API.Conduit.SatelliteForms;

/**
 * Implmentation of SatelliteForms "boolean" column (here called "logical"
 * because the character prefix of the data type is "L").
 * 
 * @author Michael Schwarz
 * @version $Id: SFLogicalColumn.java,v 1.1 2007/03/11 19:58:31 evilpenguin Exp $
 * 
 */
public class SFLogicalColumn extends SFColumn {

	public SFLogicalColumn(byte[] cdef, int pos) {
		super(cdef, pos);
		// This is one of those of a fixed size
		colSize = 1;
	}

	/**
	 * Create the data column fragment from the "futureValue" of this
	 * column. This takes the value set for the column and
	 * converts it to a byte array compatible with a SatelliteForms
	 * table.
	 */
	public byte[] getDBItem() throws SFTableException {
		byte[] rv = new byte[2];

		// Size of boolean
		rv[0] = 0x01;

		if (futureValue == null) {
			rv[1] = (byte) ('F' & 0x00ff);
		} else {
			if (futureValue.charAt(0) == 'T') {
				rv[1] = (byte) ('T' & 0x00ff);
			} else {
				rv[1] = (byte) ('F' & 0x00ff);
			}
		}

		System.out.println("Logical getDBItem returning value [" + futureValue
				+ "] as array of length [" + rv.length + "]");

		return rv;
	}

	public String getValue() throws SFTableException {
		byte[] val = null;

		try {
			val = this.getDataArray();
		} catch (SFTableException ste) {
			if (ste.getMessage().startsWith("NULL data")) {
				return "F";
			}
		}

		if (val[0] == (byte) 'T') {
			return "T";
		}

		return "F";
	}

}
