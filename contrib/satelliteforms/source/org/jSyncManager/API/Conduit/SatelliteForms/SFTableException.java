/*
 * $Id: SFTableException.java,v 1.1 2005/08/31 17:08:39 evilpenguin Exp $
 * Created on Jun 13, 2005
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

/**
 * Exception base type for SatFormsDB package.
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public class SFTableException extends Exception {
	public SFTableException(String msg) {
		super(msg);
	}
}
