// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License as published by the Free 
// Software Foundation; either version 2 of the License, or (at your option) 
// any later version.
//
// This program is distributed in the hope that it will be useful, but WITHOUT
// ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or 
// FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for 
// more details.
//
// You should have received a copy of the GNU General Public License along 
// with this program; if not, write to the Free Software Foundation, Inc., 
// 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
// $Id: DeleterFrame.java,v 1.2 2003/01/04 16:16:48 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.*;
import java.awt.event.*;
import java.util.EventObject;
import java.util.ResourceBundle;
import javax.swing.*;

/** Creates a frame used by the Deleter jConduit's menu item actions.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: dingodave $ on $Date: 2003/01/04 16:16:48 $.
  * @version $Revision: 1.2 $
  */

public class DeleterFrame extends JFrame implements ActionListener, WindowListener {
	private JPanel ivjContentsPane = null;
	private JCheckBox ivjEnabledCB = null;
	private JButton ivjOkButton = null;
	private static java.util.ResourceBundle resEnglish = (java.util.ResourceBundle)java.util.ResourceBundle.getBundle("org.jSyncManager.Client.LegacyClient.Resources.Text.JSyncManLegacyClientResources");
	private org.jSyncManager.Conduit.Deleter.JConduit deleter = null;

/** Creates a new deleter frame object.
  */

public DeleterFrame() {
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
 */

public void dispose() {
	super.dispose();
	deleter.setState(getEnabledCB().isSelected());
}
/** Returns wether or not the user has specified wether the Deleter jConduit is active for this sync session.
  * @return <b>true</B> if the user has selected to run this jConduit, <B>false</B> otherwise.
  */

public boolean getActiveState() {
	return getEnabledCB().isSelected();
}
private JPanel getContentsPane() {
	if(ivjContentsPane == null) {
		try {
			ivjContentsPane = new JPanel();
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
private JCheckBox getEnabledCB() {
	if(ivjEnabledCB == null) {
		try {
			ivjEnabledCB = new JCheckBox();
			ivjEnabledCB.setName("EnabledCB");
			ivjEnabledCB.setText(resEnglish.getString("DeleterMenuString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjEnabledCB;
}
private JButton getOkButton() {
	if(ivjOkButton == null) {
		try {
			ivjOkButton = new JButton();
			ivjOkButton.setName("OkButton");
			ivjOkButton.setText(resEnglish.getString("uinfoButtonString"));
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
	getEnabledCB().setSelected(flag);
}
/** Sets the handle to the Deleter jConduit attached ot this frame.
  * @param deleter the Deleter jConduit to use with this frame.
  * @see org.jSyncManager.Conduit.Deleter.JConduit
  */

public void setDeleter(org.jSyncManager.Conduit.Deleter.JConduit deleter) {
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
