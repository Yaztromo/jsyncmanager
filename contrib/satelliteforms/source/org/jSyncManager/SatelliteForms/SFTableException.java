/*
 * $Id: SFTableException.java,v 1.2 2005/06/22 16:29:41 mschwarz Exp $
 * Created on Jun 13, 2005
 */
package org.jSyncManager.SatelliteForms;

/**
 * Exception base type for SatFormsDB package.
 * 
 * @version $Revision: 1.2 $
 * @author $Author: mschwarz $
 */
public class SFTableException extends Exception {
	public SFTableException(String msg) {
		super(msg);
	}
}
