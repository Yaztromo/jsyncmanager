// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.GUIParts;

import java.awt.*;
import java.awt.event.*;
import java.util.EventObject;
import java.util.ListResourceBundle;

/** Creates a frame used by the Deleter jConduit's menu item actions.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class DeleterFrame extends Frame implements ActionListener, WindowListener {
	private Panel ivjContentsPane = null;
	private Checkbox ivjEnabledCB = null;
	private Button ivjOkButton = null;
	private static java.util.ListResourceBundle resEnglish = (java.util.ListResourceBundle)java.util.ListResourceBundle.getBundle("jSyncManager.Resources.JSyncManResources");
	private jSyncManager.Conduit.Deleter.JConduit deleter = null;
/** Creates a new deleter frame object.
  */

public DeleterFrame() {
	initialize();
}
/** Creates a new deleter frame object.
  * @param language a ResourceBundle containing the language strings to display.
  */

public DeleterFrame(ListResourceBundle language) {
	resEnglish=language;
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getOkButton()) connEtoM1(actionevent);
}
private void connEtoC1(WindowEvent windowevent) {
	try {
		dispose();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM1(ActionEvent actionevent) {
	try {
		dispose();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
/**
 * Disposes of the dialog.
 * @see java.awt.Component.dispose
 */

public void dispose() {
	super.dispose();
	deleter.setState(getEnabledCB().getState());
}
/** Returns wether or not the user has specified wether the Deleter jConduit is active for this sync session.
  * @return <b>true</B> if the user has selected to run this jConduit, <B>false</B> otherwise.
  */

public boolean getActiveState() {
	return getEnabledCB().getState();
}
private Panel getContentsPane() {
	if(ivjContentsPane == null) {
		try {
			ivjContentsPane = new Panel();
			ivjContentsPane.setName("ContentsPane");
			ivjContentsPane.setLayout(new BorderLayout());
			ivjContentsPane.setBackground(SystemColor.control);
			getContentsPane().add(getEnabledCB(), "Center");
			getContentsPane().add(getOkButton(), "South");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjContentsPane;
}
private Checkbox getEnabledCB() {
	if(ivjEnabledCB == null) {
		try {
			ivjEnabledCB = new Checkbox();
			ivjEnabledCB.setName("EnabledCB");
			ivjEnabledCB.setLabel(resEnglish.getString("DeleterMenuString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjEnabledCB;
}
private Button getOkButton() {
	if(ivjOkButton == null) {
		try {
			ivjOkButton = new Button();
			ivjOkButton.setName("OkButton");
			ivjOkButton.setLabel(resEnglish.getString("uinfoButtonString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjOkButton;
}
private void handleException(Throwable throwable) {
}
private void initConnections() {
	addWindowListener(this);
	getOkButton().addActionListener(this);
}
private void initialize() {
	setName("DeleterFrame");
	setLayout(new BorderLayout());
	setSize(321, 74);
	setTitle(resEnglish.getString("Deleter_Setup_Title"));
	add(getContentsPane(), "Center");
	initConnections();
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - 321) / 2, (dimension.height - 75) / 2, 321, 75);
}
/** Sets wether or not the corresponding Deleter jConduit should be active during the next sync.
  * @param flag <B>true</B> if the Deleter jConduit should be run during the next sync, <B>false</B> otherwise.
  */

public void setActiveState(boolean flag) {
	getEnabledCB().setState(flag);
}
/** Sets the handle to the Deleter jConduit attached ot this frame.
  * @param deleter the Deleter jConduit to use with this frame.
  * @see com.ibm.jSyncManager.Conduit.Deleter
  */

public void setDeleter(jSyncManager.Conduit.Deleter.JConduit deleter) {
	this.deleter = deleter;
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowActivated(WindowEvent windowevent) {
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowClosed(WindowEvent windowevent) {
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowClosing(WindowEvent windowevent) {
	if(windowevent.getSource() == this) connEtoC1(windowevent);
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowDeactivated(WindowEvent windowevent) {
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowDeiconified(WindowEvent windowevent) {
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowIconified(WindowEvent windowevent) {
}
/** Method to handle events for the WindowListener interface. 
  * @param windowevent java.awt.event.WindowEvent.
  */

public void windowOpened(WindowEvent windowevent) {
}
}
