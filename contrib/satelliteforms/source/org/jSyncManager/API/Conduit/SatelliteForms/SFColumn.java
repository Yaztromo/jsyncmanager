/*
 * Created on Jun 8, 2005
 * $Id: SFColumn.java,v 1.3 2007/03/13 20:48:29 evilpenguin Exp $
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

import org.jSyncManager.API.Protocol.Util.DLPRecord;

/**
 * This class represents a SatelliteForms column description. This is
 * an abstract base class. Derived classes implement the specific
 * SatelliteForms data types. Alse see {@link SFColumnFactory} which
 * will takes the column desciptions as stored in the AppRecord of
 * a table and produce a set of derived classes
 * for that the table's column types. For the most part, you need
 * only treat data columns as instances of this type. Everything is
 * a string when you use this class.
 * 
 * @version $Revision: 1.3 $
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

	/**
 	 * Returns the declared size of the column (the AppBlock size).
 	 */
	public int getColSize() {
		return colSize;
	}

	/**
 	 * Returns the raw byte array of this column's data as stored
 	 * in SatelliteForms' internal format. In general, you will not
 	 * directly use this method. Use {@link getValue} instead, which
 	 * returns a string parsed by the typed subclass.
 	 */
	protected byte[] getDataArray() throws SFTableException {
		byte[] rv = new byte[getDataSize()];
		byte[] data = d.getData();

		System.arraycopy(data, getDataOffset(), rv, 0, getDataSize());

		return rv;
	}

	/**
	 * Returns the offset of the data array for this data column in the current
	 * record. In general, you will not use this method unless you need
	 * to manipulate raw SF data.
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

	/**
 	 * Returns the size of the raw column data (in bytes). In general,
 	 * you will not use this method directly unless you need to handle
 	 * raw SF data for some reason.
 	 */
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

	/**
 	 * Returns the name of the column as defined in SatelliteForms.
 	 * This value is used as the column's key in the
 	 * {@link SFTable.getColumns} method.
 	 */
	public String getName() {
		return colName;
	}

	/**
 	 * Returns the single character "type" of this column as
 	 * used in {@link SFColumnFactory}.
 	 */
	public char getType() {
		return colType;
	}

	/**
 	 * Get this column's current data value as a string. This
 	 * is an abstract method implemented by the type-specific
 	 * subclass. Since this always returns a string, it 
 	 * makes a nice "typeless" interface. Be aware that the
 	 * {@link SFTableException} may be thrown if the string
 	 * value is incompatible with the underlying subclass.
 	 * Note that the value returned by this method is ALWAYS
 	 * the value parsed from the DLPRecord used to construct.
 	 * In other words, {@link #setValue} doesn't change this
 	 * value.
 	 */
	public abstract String getValue() throws SFTableException;

	public void setCurRec(DLPRecord rec) {
		d = rec;
	}

	/**
 	 * Sets the "new" value for this column. This is something to
 	 * be aware of. For various reasons related to the application
 	 * for which I developed this library, the value of column as
 	 * parsed from a DLPRecord remains available, even after calling
 	 * this method to set the value that will be returned by the
 	 * {@link SFTable.getDataRecord} method. The value you set
 	 * with this method is saved in an internal attribute called
 	 * "futureValue." This value will appear when {@link SFTable.getDataRecord}
 	 * is called, but the column hash will still have the "original" value
 	 * in it. The value you set here will likewise NOT be returned by
 	 * the {@link SFColumn.getValue} call. The original value will be
 	 * returned.
 	 *
 	 * I leave it to users of the library whether to change this behavior
 	 * and I suggest that if you do, you should have getValue return
 	 * the value set by this method (if any) and the original value
 	 * if none is set, and add a new method called "getOriginalValue" 
 	 * that works like the current "getValue" works.
 	 */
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
