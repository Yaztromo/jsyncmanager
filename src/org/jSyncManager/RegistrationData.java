// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id: RegistrationData.java,v 1.2 2002/11/02 08:27:01 yaztromo Exp $
// --------------------------------------------------------------------------

package jSyncManager;

import jSyncManager.Conduit.AbstractConduit;
import jSyncManager.Conduit.DefaultConduit;
import java.awt.Rectangle;
import java.io.*;
import java.util.Vector;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

/** The RegistrationData class.
  * This persistent, serializable class stores and manages the user-specified
  * program settings for the JSyncManager class.
  * This class can be used by developers for auto-installing jConduits
  * when the jSyncManager is not active.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/02 08:27:01 $.
  * @version $Revision: 1.2 $
  */

public final class RegistrationData implements Serializable {
	private String userName = null;
	private int userID = 0;
	private String serialPort = null;
	private boolean disablePopups = false;
	private boolean manualHide = false;
	private transient Vector conduits = new Vector();
	private Rectangle windowPosition = null;
	private boolean serialPortType = false;
	private boolean syncTimeOption = false;
	private DefaultConduit defaultConduit = new DefaultConduit();
	private int speed = 9600;
	private int allowedIDs[] = new int[64];
	private boolean securityEnabled = false;
	private int numAllowedIDs = 0;
	private boolean configured = false;
	private boolean modemFlag = false;
	private String modemInit = new String("ATZ");
	private boolean useFrameFlag=false;
public RegistrationData() {
}
protected void finalize() throws Throwable {
	String s = System.getProperty("jsyncman.home");
	if(s == null) s = System.getProperty("user.home");
	String s1 = System.getProperty("file.separator");
	FileOutputStream fileoutputstream = new FileOutputStream(s + s1 + "jsyncman.prefs");
	DeflaterOutputStream deflateroutputstream = new DeflaterOutputStream(fileoutputstream);
	ObjectOutputStream objectoutputstream = new ObjectOutputStream(fileoutputstream);
	objectoutputstream.writeObject(this);
	objectoutputstream.flush();
	deflateroutputstream.close();
	fileoutputstream.close();
	super.finalize();
}
public int[] getAllowedIDs() {
	return allowedIDs;
}
public AbstractConduit getConduit(int i) {
	return (AbstractConduit)getConduits().elementAt(i);
}
public AbstractConduit getConduit(String s) throws ConduitNotFoundException {
	for (int i = 0; i < getConduits().size(); i++) {
		if (s.equals(((AbstractConduit) getConduits().elementAt(i)).getConduitName())) {
			return (AbstractConduit) getConduits().elementAt(i);
		}
	}
	throw new ConduitNotFoundException("Conduit \"" + s + "\" not found.");
}
public int getConduitCount() {
	return getConduits().size();
}
/**
 * This method was created in VisualAge.
 */

public synchronized java.util.Vector getConduits() {
	return conduits;
}
public DefaultConduit getDefaultConduit() {
	return defaultConduit;
}
public boolean getDisablePopups() {
	return disablePopups;
}
public boolean getManualHide() {
	return manualHide;
}
/**
 * This method was created in VisualAge.
 * @return boolean
 */
public boolean getModemFlag() {
	return modemFlag;
}
/**
 * This method was created in VisualAge.
 * @return java.lang.String
 */
public String getModemInit() {
	return modemInit;
}
public int getNumAllowedIDs() {
	return numAllowedIDs;
}
public boolean getSecurityEnabled() {
	return securityEnabled;
}
public String getSerialPort() {
	return serialPort;
}
public int getSpeed() {
	return speed;
}
public boolean getSyncTimeOption() {
	return syncTimeOption;
}
public Rectangle getWindowPosition() {
	return windowPosition;
}
/**
 * This method was created in VisualAge.
 * @return boolean
 */
public boolean isConfigured() {
	return configured;
}
public static RegistrationData loadRegistrationData() {
	RegistrationData registrationdata = null;
	String s = System.getProperty("jsyncman.home");
	if(s == null) s = System.getProperty("user.home");
	String s1 = System.getProperty("file.separator");
	
	try {
		FileInputStream fis1 = new FileInputStream(s + s1 + "jsyncman.prefs");
		InflaterInputStream inflaterinputstream = new InflaterInputStream(fis1);
		ObjectInputStream objectinputstream = new ObjectInputStream(inflaterinputstream);
		registrationdata = (RegistrationData)objectinputstream.readObject();
		objectinputstream.close();
		inflaterinputstream.close();
		fis1.close();
	} catch(Exception ex) {
		registrationdata=new RegistrationData();
	}

	try {
		FileInputStream fis2 = new FileInputStream(s + s1 + "jsyncman.jconduits");
		InflaterInputStream inflaterinputstream = new InflaterInputStream(fis2);
		ObjectInputStream objectinputstream = new ObjectInputStream(inflaterinputstream);
		registrationdata.conduits = (Vector)objectinputstream.readObject();
		objectinputstream.close();
		inflaterinputstream.close();
		fis2.close();
	} catch(Exception ex) {
		registrationdata.conduits=new Vector();
	}

	return registrationdata;
}
public void registerConduit(AbstractConduit conduit) {
	conduits.addElement(conduit);
}
public void removeConduit(int i) {
	conduits.removeElementAt(i);
}
public void removeConduit(AbstractConduit conduit) {
	conduits.removeElement(conduit);
}
public void saveSettings() throws Exception {
	configured=true;
	String s = System.getProperty("jsyncman.home");
	if(s == null) s = System.getProperty("user.home");
	String s1 = System.getProperty("file.separator");
	FileOutputStream fis1 = new FileOutputStream(s + s1 + "jsyncman.prefs");
	DeflaterOutputStream deflateroutputstream = new DeflaterOutputStream(fis1);
	ObjectOutputStream objectoutputstream = new ObjectOutputStream(deflateroutputstream);
	objectoutputstream.writeObject(this);
	objectoutputstream.flush();
	deflateroutputstream.close();
	fis1.close();

	FileOutputStream fis2 = new FileOutputStream(s + s1 + "jsyncman.jconduits");
	deflateroutputstream = new DeflaterOutputStream(fis2);
	objectoutputstream = new ObjectOutputStream(deflateroutputstream);
	objectoutputstream.writeObject(conduits);
	objectoutputstream.flush();
	deflateroutputstream.close();
	fis2.close();
}
public void setAllowedIDs(int ai[]) {
	allowedIDs = ai;
	setNumAllowedIDs(ai.length);
}
public void setDisablePopups(boolean flag) {
	disablePopups = flag;
}
/**
 * Insert the method's description here.
 * Creation date: (14/05/00 12:52:21 AM)
 * @param b boolean
 */
public void setFrameFlag(boolean b) {
	useFrameFlag=b;
}
public void setManualHide(boolean flag) {
	manualHide = flag;
}
/**
 * This method was created in VisualAge.
 * @param newValue boolean
 */

public void setModemFlag(boolean newValue) {
	this.modemFlag = newValue;
}
/**
 * This method was created in VisualAge.
 * @param newValue java.lang.String
 */
 
public void setModemInit(String newValue) {
	if(newValue==null) return;
	this.modemInit = newValue;
}
private void setNumAllowedIDs(int i) {
	numAllowedIDs = i;
}
public void setSecurityEnabled(boolean flag) {
	securityEnabled = flag;
}
public void setSerialPort(String s) {
	serialPort = s;
}
public void setSpeed(int i) {
	speed = i;
}
public void setSyncTimeOption(boolean flag) {
	syncTimeOption = flag;
}
public void setWindowPosition(Rectangle rectangle) {
	windowPosition = rectangle;
}
/**
 * Insert the method's description here.
 * Creation date: (14/05/00 12:51:52 AM)
 * @return boolean
 */
public boolean useFrame() {
	return useFrameFlag;
}
}
