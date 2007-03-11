/*
 * $Id: SFColumnFactory.java,v 1.1 2005/08/31 18:03:57 evilpenguin Exp $
 * Created on Jun 13, 2005
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

/**
 * This class will instantiate a specific subclass of SFColumn, returning it as
 * a reference to the abstract class. This is a static factory class.
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public class SFColumnFactory {
	/**
	 * This method takes a byte array pointing at a SatelliteForms column
	 * definition array entry from the App Block of a SatelliteForms database,
	 * instantiates the approriate subclass of {@link SFColumn}and returns a
	 * reference to the abstract class.
	 * 
	 * @param cdef
	 *            A byte array pointing at an SF column array entry.
	 * @param pos
	 *            The position (relative to start of data) of the column within
	 *            a data record
	 * @return SFColumn An instance of an SFColumn subclass.
	 */
	public static SFColumn genColumn(byte[] cdef, int pos)
			throws SFTableException {
		SFColumn rv = null;
		char colType;

		byte[] oneByte = new byte[1];
		System.arraycopy(cdef, 34, oneByte, 0, 1);
		colType = new String(oneByte).charAt(0);

		switch (colType) {
		case 'C':
			rv = new SFStringColumn(cdef, pos);
			break;

		case 'D':
			rv = new SFDateColumn(cdef, pos);
			break;

		case 'N':
			rv = new SFIntColumn(cdef, pos);
			break;

		case 'F':
			rv = new SFFloatColumn(cdef, pos);
			break;

		case 'Q':
			rv = new SFLongColumn(cdef, pos);
			break;

		case 'T':
			rv = new SFTimeColumn(cdef, pos);
			break;

		case 'G':
			rv = new SFBinaryColumn(cdef, pos);
			break;

		case 'L':
			rv = new SFLogicalColumn(cdef, pos);
			break;

		case 'S':
		// TODO: Implement timestamp

		default:
			throw new SFTableException("Unhandled column type [" + colType
					+ "]");

		}

		System.out.println(rv.toString());

		return rv;
	}

}
