/*
 * DLP_XMLDTD_Interface.java
 *
 * Created on December 10, 2002, 1:40 PM
 */

package org.jSyncManager.API.Protocol.Util;

/**
 *
 * @author  dingodave
 */
public interface DLP_XMLDTD_Interface {
	
	String getDTD(int indent, boolean needHeader);
	String getXML(int indent);
	
}
