package org.jSyncManager.API.Conduit.SatelliteForms;

/**
 * Implmentation of SatelliteForms "boolean" column (here called "logical"
 * because the character prefix of the data type is "L").
 * 
 * @author Michael Schwarz
 * @version $Id: SFLogicalColumn.java,v 1.6 2006/04/03 21:13:14 mschwarz Exp $
 * 
 */
public class SFLogicalColumn extends SFColumn {

	public SFLogicalColumn(byte[] cdef, int pos) {
		super(cdef, pos);
		// This is one of those of a fixed size
		colSize = 1;
	}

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
