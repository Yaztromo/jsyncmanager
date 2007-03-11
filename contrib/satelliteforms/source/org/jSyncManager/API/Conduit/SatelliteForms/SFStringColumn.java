/*
 * $Id: SFStringColumn.java,v 1.1 2005/08/31 18:03:57 evilpenguin Exp $
 * 
 * Created on Jun 8, 2005
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

/**
 * This class is a concrete instance of {@link SFColumn}that handles String
 * type SatelliteForms fields.
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public class SFStringColumn extends SFColumn {

	public SFStringColumn(byte[] cdef, int pos) {
		super(cdef, pos);
	}

	/**
	 * Create the data column fragment from the "futureValue" of this
	 * column. This takes the value set for the column and
	 * converts it to a byte array compatible with a SatelliteForms
	 * table.
	 * 
	 * @see org.jSyncManager.API.Conduit.SatelliteForms.SFColumn#setValue(java.lang.String)
	 */
	public byte[] getDBItem() throws SFTableException {
		byte[] dbitem = null;
		byte[] data;
		int indx = 0;

		if (futureValue == null) {
			futureValue = "";
		}

		// This is the length of the string data
		int len = futureValue.length();
		// This is the length of the string data plus trailing null
		int dlen = len + 1;

		data = futureValue.getBytes();

		if (len > 253) {
			dbitem = new byte[len + 4];
			dbitem[indx++] = (byte) 0x00ff;
			dbitem[indx++] = (byte) ((dlen & 0x00ff00) >> 8);
			dbitem[indx++] = (byte) (dlen & 0x00ff);
		} else {
			dbitem = new byte[len + 2];
			dbitem[indx++] = (byte) (dlen & 0x00ff);
		}

		for (int i = 0; i < len; i++) {
			dbitem[indx + i] = data[i];
		}

		// Put on the trailing null
		dbitem[indx + len] = (byte) 0;

		return dbitem;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.jSyncManager.API.Conduit.SatelliteForms.SFColumn#getValue()
	 */
	public String getValue() throws SFTableException {
		String rv = null;

		rv = new String(getDataArray());

		if (rv.length() < 1) {
			return "";
		}

		rv = rv.substring(0, rv.length() - 1);

		return rv;
	}

}
