/*
 * Created on Jun 8, 2005
 * $Id: SFColumn.java,v 1.1 2005/08/31 18:03:57 evilpenguin Exp $
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

import org.jSyncManager.API.Protocol.Util.DLPRecord;

/**
 * This class represents a SatelliteForms column description. This is
 * an abstract base class. Derived classes implement the specific
 * SatelliteForms data types. Alse see {@link SFColumnFactory} which
 * will pass through a table and produce a set of derived classes
 * for that the table's column types.
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public abstract class SFColumn {

	public static void main(String[] args) {
		// Class test code
	}

	protected int colDec;

	protected String colName;

	protected int colPos;

	protected int colSize;

	protected char colType;

	protected DLPRecord d;

	protected int dbItemSize;

	protected String futureValue = null;

	/**
	 * Construct a SFColumnDef from an array slice. The byte array "cdef" should
	 * contain one entry from the fields array of the AppBlock. The methods of
	 * SFColumn allow you to get and set the value of the column in a
	 * {@link DLPRecord}object passed to the {@link #getValue}or
	 * {@link #setValue}calls. SFColumn is an abstract class. There are
	 * specific concrete implementation classes for each SatelliteForms column
	 * type.
	 * 
	 * @param cdef
	 *            The byte array of the field descriptor
	 * @param pos
	 *            The position (relative to the start of data) of the field in
	 *            the data record.
	 */
	public SFColumn(byte[] cdef, int pos) {
		int indx = 0;

		colPos = pos;

		// Parse out the name
		colName = new String(cdef, 0, 32);
		colName = colName.replaceAll("[^A-Z0-9]*", "");

		indx += 32;

		byte hibyte = cdef[indx];
		byte lobyte = cdef[indx + 1];

		colSize = ((hibyte << 8) & 0x0000ff00);
		colSize += lobyte & 0x000000ff;
		colSize &= 0x0000ffff;

		indx += SFTable.SFINTSIZE;

		// Parse out the type
		byte[] oneByte = new byte[1];
		System.arraycopy(cdef, indx, oneByte, 0, 1);
		colType = new String(oneByte).charAt(0);
		indx++;

		colDec = cdef[indx] & 0x00ff;
	}

	public int getColSize() {
		return colSize;
	}

	protected byte[] getDataArray() throws SFTableException {
		byte[] rv = new byte[getDataSize()];
		byte[] data = d.getData();

		System.arraycopy(data, getDataOffset(), rv, 0, getDataSize());

		return rv;
	}

	/**
	 * Returns the offset of the data array for this data column in the current
	 * record.
	 * 
	 * @return Offset of this columns data as an int
	 * @throws SFTableException
	 */
	protected int getDataOffset() throws SFTableException {
		byte[] data = d.getData();
		int indx = 0;
		int dsize = 0;

		for (int i = 0; i < colPos; i++) {
			if ((data[indx] & 0x00ff) < 0x00ff) {
				dsize = data[indx] & 0x000000ff;
				// The "+1" covers the size byte itself
				indx += dsize + 1;
			} else {
				indx++;
				dsize = (((data[indx] << 8) & 0x0000ff00)
						+ (data[indx + 1] & 0x00ff) & 0x0000ffff);
				//				dsize = (data[indx] << 8) + data[indx + 1];
				indx += SFTable.SFINTSIZE;
				indx += dsize;
			}
		}

		// We are now at the requested item
		if ((data[indx] & 0x00ff) < 0x00ff) {
			dsize = data[indx] & 0x000000ff;
			indx++;
		} else {
			indx++;
			dsize = (((data[indx] << 8) & 0x0000ff00)
					+ (data[indx + 1] & 0x00ff) & 0x0000ffff);
			//			dsize = (data[indx] << 8) + data[indx + 1];
			indx += SFTable.SFINTSIZE;
		}

		return indx;
	}

	protected int getDataSize() throws SFTableException {
		byte[] data = d.getData();
		int indx = 0;
		int dsize = 0;

		for (int i = 0; i < colPos; i++) {
			if ((data[indx] & 0x00ff) < 0x00ff) {
				dsize = data[indx] & 0x000000ff;
				// The "+1" covers the size byte itself
				indx += dsize + 1;
			} else {
				indx++;
				dsize = (((data[indx] << 8) & 0x0000ff00)
						+ (data[indx + 1] & 0x000000ff) & 0x0000ffff);
				//				dsize = (data[indx] << 8) + data[indx + 1];
				indx += SFTable.SFINTSIZE;
				indx += dsize;
			}
		}

		// We are now at the requested item
		if ((data[indx] & 0x00ff) < 0x00ff) {
			dsize = data[indx] & 0x000000ff;
			indx++;
		} else {
			indx++;
			dsize = (((data[indx] << 8) & 0x0000ff00)
					+ (data[indx + 1] & 0x000000ff) & 0x0000ffff);
			indx += SFTable.SFINTSIZE;
		}

		return dsize;
	}

	public abstract byte[] getDBItem() throws SFTableException;

	public int getDecimals() {
		return colDec;
	}

	public String getName() {
		return colName;
	}

	public char getType() {
		return colType;
	}

	public abstract String getValue() throws SFTableException;

	public void setCurRec(DLPRecord rec) {
		d = rec;
	}

	public void setValue(String st) throws SFTableException {
		futureValue = st;
	}

	public String toString() {
		String rv = "COL Name [" + colName + "] Type [" + colType + "] Pos ["
				+ colPos + "] " + " Size [" + colSize + "] Decimals [" + colDec
				+ "]";

		return rv;
	}
}
