/*
 * $Id: SFTableException.java,v 1.1 2005/08/31 18:03:57 evilpenguin Exp $
 * Created on Jun 13, 2005
 */
package org.jSyncManager.API.Conduit.SatelliteForms;

/**
 * This is the SatelliteForms package exception class. If
 * I've done my job correctly, the classes in this package will
 * only throw exceptions of this type. I do not guarantee that
 * I've done my job correctly ;-)
 * 
 * @version $Revision: 1.1 $
 * @author $Author: evilpenguin $
 */
public class SFTableException extends Exception {
	public SFTableException(String msg) {
		super(msg);
	}
}
