/*
 * Created on Jun 8, 2005
 * $Id: SFTable.java,v 1.2 2007/03/11 20:30:30 evilpenguin Exp $
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

import java.util.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.*;

/**
 * <p>This class takes the AppBlock returned from a SatelliteForms table and will
 * produce a HashMap of data table columns (column name is the String key) of
 * the abstract {@link SFColumn}type.</p>
 *
 * <p>How to use Conduit.SatelliteForms:</p>
 *
 * <p>As you should know from using jSyncManager, a Palm DB has an
 * "AppBlock" in addition to the data table. What SatelliteForms does
 * is to store the "column definitions" for the data table in the
 * AppBlock. Pass the AppBlock (as a jSyncManager DLPRecord type)
 * to the constructor for this class, and it will parse the structure,
 * allowing you to get at data from the corresponding data records.</p>
 *
 * <p>See the documentation for the various methods on this class
 * to see how to get at data.</p>
 *
 * 
 * @version $Revision: 1.2 $
 * @author $Author: evilpenguin $
 *  
 */
public class SFTable {
	/** The size of an SF byte (in bytes) */
	public static final int SFBYTESIZE = 1;

	/** The size of a SF column definition structure */
	public static final int SFCOLDEFSIZE = 44;

	/** The SF data version stamp supported by this library */
	public static final int SFDBVER = 0x0210;

	/** The size of an SF integer type (in bytes) */
	public static final int SFINTSIZE = 2;

	/** The size of an SF long type (in bytes) */
	public static final int SFLONGSIZE = 4;

	public static void main(String[] args) {
		// Put test code in here
	}

	/** Stores column definitions by column name */
	private HashMap cols;

	/** Flags, purpose unknown */
	private long flags;

	/** Last update date (Java type) */
	private GregorianCalendar lastUpdate;

	/** Number of fields in table */
	private int numFields;

	/** Stores column definitions in order parsed */
	private ArrayList orderedCols;

	/** SF database version */
	private int sfDBVer;

	/** SF Table signature */
	private String sig;

	/** Last update date (PalmOS type) */
	private long updDate;

	/**
	 * Construct the SFTable from the AppBlock for the table. The DLPBlock
	 * contains a description of the columns that are embedded in each record of
	 * the database.
	 * 
	 * @param d
	 *            The AppBlock in raw form.
	 */
	public SFTable(DLPBlock d) throws SFTableException {
		byte[] data = d.getData();
		int indx = 0;

		cols = new HashMap();
		orderedCols = new ArrayList();

		sig = new String(data, 0, SFLONGSIZE);
		indx += SFLONGSIZE;

		if (!sig.equals("SFTB")) {
			throw new SFTableException(
					"Database does not have SatelliteForms signature");
		}

		sfDBVer = (data[indx] << 8) + data[indx + 1];
		indx += SFINTSIZE;

		// Next is last update date, which we are not interested in right now.
		indx += SFLONGSIZE;

		if (sfDBVer != SFDBVER) {
			throw new SFTableException(
					"Database not right version.  Expected [" + SFDBVER
							+ "].  Got [" + sfDBVer + "].");
		}

		// The next int is "row size," which isn't used in apps like this one.
		// So we skip it.

		indx += SFINTSIZE;

		// Next comes number of fields, an int
		numFields = (data[indx] << 8) + data[indx + 1];
		indx += SFINTSIZE;

		// We don't care about the 4 byte dwKey, nor the 4 byte OEM code
		indx += SFLONGSIZE + SFLONGSIZE;

		// Next comes the 4 byte "flags" field. Author doesn't know what
		// the flags are, but will make the long available
		flags = (data[indx] << 24) + (data[indx + 1] << 16)
				+ (data[indx + 2] << 8) + (data[indx + 3]);
		indx += SFLONGSIZE;

		// The next 64 bits are reserved. That's two LONGs
		indx += (SFLONGSIZE * 2);

		// At this point, indx points at the first Column definition array
		// element.
		// This is the thing we pass to the column factory class.

		int relativeFieldPos = 0;

		for (int i = 0; i < numFields; i++) {
			byte[] colRec = new byte[SFCOLDEFSIZE];

			System.arraycopy(data, indx, colRec, 0, SFCOLDEFSIZE);
			indx += SFCOLDEFSIZE;

			SFColumn col = SFColumnFactory.genColumn(colRec, relativeFieldPos);
			relativeFieldPos++;

			cols.put(col.getName(), col);
			orderedCols.add(col);
		}
	}

	/**
	 * This method returns a HashMap of data columns. This version of the method
	 * returns the map "as it is." Upon table initialization, this is the
	 * columns as scanned from the constructor data. We don't recommend using
	 * this one, since it is hard to know what data is stored in here.
	 * 
	 * @return
	 */
	public HashMap getColumns() {
		return cols;
	}

	/**
	 * Load the table's internal column set with data from the
	 * DLPRecord passed in. So long as the DLPRecord is a data
	 * record from the SatelliteForms table whose AppBlock was used
	 * as this instance's constructor, the result is a HashMap
	 * whose keys are the SatelliteForms column names and whose
	 * values are {@link SFColumn} subclasses that may be used
	 * to get or set the data stored in that column.
	 */
	public HashMap getColumns(DLPRecord d) {
		Iterator i;
		SFColumn col;

		i = orderedCols.iterator();

		while (i.hasNext()) {
			col = (SFColumn) i.next();
			col.setCurRec(d);
		}

		return cols;
	}

	/**
	 * Set the column named by "key" to the value specified in "value."
	 * This method, the {@link getColumns} method, and the
	 * {@link getDataRecord} method provide all you need to read and
	 * write data to/from a SatelliteForms application. The
	 * {@link getColumns} method provides a means to read data.
	 * This method provides the means to write data, and the
	 * {@link getDataRecord} method provides a DLPRecord you can
	 * send back to the Palm device with jSyncManager to save your
	 * changes on the handheld.
	 * 
	 */
	public void setColumn(String key, String value) throws SFTableException {
		SFColumn col = (SFColumn) cols.get(key);
		col.setValue(value);
	}

	/**
	 * Make a SatelliteForms record out of the current columns contents
	 * of this class. That DLPRecord is suitable for write back to the
	 * Palm device with jSyncManager.
	 *
	 * @param d
	 * @param h
	 * @return
	 */
	public DLPRecord getDataRecord() throws SFTableException {
		DLPRecord rv = null;
		ArrayList dbItems = new ArrayList();
		Iterator i;
		int recLen = 0;
		SFColumn curCol;

		i = orderedCols.iterator();

		while (i.hasNext()) {
			curCol = (SFColumn) i.next();
			byte[] dbitem = curCol.getDBItem();
			dbItems.add(dbitem);
			recLen += dbitem.length;
		}

		byte[] record = new byte[recLen];
		int indx = 0;

		i = dbItems.iterator();

		while (i.hasNext()) {
			byte[] item = (byte[]) i.next();

			for (int x = 0; x < item.length; x++) {
				record[indx + x] = item[x];
			}

			indx += item.length;
		}

		try {
			rv = new DLPRecord();
			rv.setData(record);
		} catch (Exception dfce) {
			throw new SFTableException("Record construction failed.  Reason ["
					+ dfce.getMessage() + "]");
		}

		return rv;
	}
}
