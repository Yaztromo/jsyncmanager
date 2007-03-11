/*
 * $Id: SFBinaryColumn.java,v 1.1 2005/08/31 18:03:57 evilpenguin Exp $
 * Created on Jun 15, 2005
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

/**
 * This class is the concrete implementation of {@link SFColumn}that handles
 * binary large objects from SatelliteForms. The INK control is the most common
 * of these, and in fact this class has special methods for handling ink
 * controls.
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public class SFBinaryColumn extends SFColumn {

	/**
	 * Constructor. Generally, the superclass constructor in
	 * {@link SFColumn} is sufficient.
	 *
	 * @param cdef
	 * @param pos
	 */
	public SFBinaryColumn(byte[] cdef, int pos) {
		super(cdef, pos);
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
		byte[] dbitem = null;
		byte[] data;
		int indx = 0;
		int len = futureValue.length();
		// This is the string length plus one for trailing null
		// see SFStringColumn.java
		int dlen = len + 1;

		data = futureValue.getBytes();

		if (len > 254) {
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

		dbitem[indx + len] = (byte) 0;

		return dbitem;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.jSyncManager.API.Conduit.SatelliteForms.SFColumn#getValue(org.jSyncManager.API.Protocol.Util.DLPRecord)
	 */
	public String getValue() throws SFTableException {
		byte[] data = new byte[getDataSize()];

		System.arraycopy(this.getDataArray(), 0, data, 0, getDataSize());

		return new String(data);
	}

}
