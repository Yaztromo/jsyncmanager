// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2003 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: SecurityDialog.java,v 1.4 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.awt.List;

/** A simple dialog to allow a user to manage security issues.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
  * @version $Revision: 1.4 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class SecurityDialog extends Dialog implements ActionListener, WindowListener {
	private Button ivjAddID = null;
	private Panel ivjContentsPane = null;
	private Button ivjRemoveID = null;
	private Checkbox ivjSecurityEnabledCB = null;
	private TextField ivjTextField1 = null;
	private List ivjUserIDList = null;
	private static ResourceBundle resEnglish;
	private Button ivjCloseButton = null;
	private Button ivjAddLastID = null;
	private JSyncManagerFrame manager = null;
/** Constructs a new Security Dialog.
 * @param frame the parent frame for this dialog.
 * @param language the language class currently in use.
 */

public SecurityDialog(Frame frame, ResourceBundle language) {
	super(frame);
	resEnglish=language;
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getAddID())		connEtoC2(actionevent);
	if(actionevent.getSource() == getRemoveID())	connEtoM1(actionevent);
	if(actionevent.getSource() == getAddID())		connEtoM2(actionevent);
	if(actionevent.getSource() == getCloseButton())	connEtoM3(actionevent);
	if(actionevent.getSource() == getAddLastID())	connEtoC3(actionevent);
}
/** Adds the last sucessfully synchronized ID to the security panel.
 */

public void addLastID() {
	int i = manager.getUserIDNumber();
	if(i == 0) {
		return;
	} else {
		getUserIDList().add("" + i);
		return;
	}
}
/** Adds the given user ID to the security panel.
 * @param id the user ID to add.
 */

public void addNewID(int id) {
	if((id < 1) | (id > 9999)) {
		return;
	} else {
		getUserIDList().add("" + id);
		return;
	}
}
/** Adds the selected user ID (represented as a string) to 
 * the security dialog.
 * @param id the id to add to the dialog.
 */

public void addUserID(String id) {
	try {
		int i = Integer.parseInt(id);
		if((i > 9999) | (i < 1)) throw new NumberFormatException();
		getUserIDList().add("" + i);
	}
	catch(NumberFormatException ex) {}
}
private void connEtoC1(WindowEvent windowevent) {
	try {
		dispose();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoC2(ActionEvent actionevent) {
	try {
		addUserID(getTextField1().getText());
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoC3(ActionEvent actionevent) {
	try {
		addLastID();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM1(ActionEvent actionevent) {
	try {
		getUserIDList().remove(getUserIDList().getSelectedItem());
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM2(ActionEvent actionevent) {
	try {
		getTextField1().setText(new String());
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM3(ActionEvent actionevent) {
	try {
		dispose();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private Button getAddID() {
	if(ivjAddID == null) {
		try {
			ivjAddID = new Button();
			ivjAddID.setName("AddID");
			ivjAddID.setLabel(resEnglish.getString("Security_add"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjAddID;
}
private Button getAddLastID() {
	if(ivjAddLastID == null) {
		try {
			ivjAddLastID = new Button();
			ivjAddLastID.setName("AddLastID");
			ivjAddLastID.setLabel(resEnglish.getString("Security_AddLastID"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjAddLastID;
}
private Button getCloseButton() {
	if(ivjCloseButton == null) {
		try {
			ivjCloseButton = new Button();
			ivjCloseButton.setName("CloseButton");
			ivjCloseButton.setLabel(resEnglish.getString("Security_button"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjCloseButton;
}
private Panel getContentsPane() {
	GridBagConstraints gridbagconstraints = new GridBagConstraints();
	GridBagConstraints gridbagconstraints1 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints2 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints3 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints4 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints5 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints6 = new GridBagConstraints();
	if(ivjContentsPane == null) {
		try {
			ivjContentsPane = new Panel();
			ivjContentsPane.setName("ContentsPane");
			ivjContentsPane.setLayout(new GridBagLayout());
			gridbagconstraints.gridx = 0;
			gridbagconstraints.gridy = 0;
			gridbagconstraints.gridwidth = 5;
			gridbagconstraints.gridheight = 1;
			gridbagconstraints.fill = 2;
			gridbagconstraints.anchor = 17;
			gridbagconstraints.weightx = 1.0D;
			gridbagconstraints.weighty = 0.0D;
			gridbagconstraints.insets = new Insets(0, 5, 0, 5);
			getContentsPane().add(getSecurityEnabledCB(), gridbagconstraints);
			gridbagconstraints1.gridx = 0;
			gridbagconstraints1.gridy = 1;
			gridbagconstraints1.gridwidth = 5;
			gridbagconstraints1.gridheight = 1;
			gridbagconstraints1.fill = 1;
			gridbagconstraints1.anchor = 10;
			gridbagconstraints1.weightx = 1.0D;
			gridbagconstraints1.weighty = 1.0D;
			gridbagconstraints1.insets = new Insets(5, 10, 5, 10);
			getContentsPane().add(getUserIDList(), gridbagconstraints1);
			gridbagconstraints2.gridx = 0;
			gridbagconstraints2.gridy = 2;
			gridbagconstraints2.gridwidth = 1;
			gridbagconstraints2.gridheight = 1;
			gridbagconstraints2.fill = 2;
			gridbagconstraints2.anchor = 10;
			gridbagconstraints2.weightx = 1.0D;
			gridbagconstraints2.weighty = 0.0D;
			getContentsPane().add(getTextField1(), gridbagconstraints2);
			gridbagconstraints3.gridx = 1;
			gridbagconstraints3.gridy = 2;
			gridbagconstraints3.gridwidth = 1;
			gridbagconstraints3.gridheight = 1;
			gridbagconstraints3.anchor = 10;
			gridbagconstraints3.weightx = 0.0D;
			gridbagconstraints3.weighty = 0.0D;
			getContentsPane().add(getAddID(), gridbagconstraints3);
			gridbagconstraints4.gridx = 2;
			gridbagconstraints4.gridy = 2;
			gridbagconstraints4.gridwidth = 1;
			gridbagconstraints4.gridheight = 1;
			gridbagconstraints4.anchor = 10;
			gridbagconstraints4.weightx = 0.0D;
			gridbagconstraints4.weighty = 0.0D;
			getContentsPane().add(getRemoveID(), gridbagconstraints4);
			gridbagconstraints5.gridx = 4;
			gridbagconstraints5.gridy = 2;
			gridbagconstraints5.gridwidth = 1;
			gridbagconstraints5.gridheight = 1;
			gridbagconstraints5.anchor = 10;
			gridbagconstraints5.weightx = 0.0D;
			gridbagconstraints5.weighty = 0.0D;
			getContentsPane().add(getCloseButton(), gridbagconstraints5);
			gridbagconstraints6.gridx = 3;
			gridbagconstraints6.gridy = 2;
			gridbagconstraints6.gridwidth = 1;
			gridbagconstraints6.gridheight = 1;
			gridbagconstraints6.anchor = 10;
			gridbagconstraints6.weightx = 0.0D;
			gridbagconstraints6.weighty = 0.0D;
			getContentsPane().add(getAddLastID(), gridbagconstraints6);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjContentsPane;
}
/** Returns a list of allowable ID's stored in this security dialog.
  * @return a list of allowable ID's stored in this security dialog.
  */

public int[] getIDList() {
	int ai[] = new int[getUserIDList().getItemCount()];
	for(int i = 0; i < ai.length; i++) {
		try {
			ai[i] = Integer.parseInt(getUserIDList().getItem(i));
		} catch(NumberFormatException ex) {
			ai[i] = 0;
		}
	}
	return ai;
}
private JSyncManagerFrame getManager() {
	return manager;
}
private Button getRemoveID() {
	if(ivjRemoveID == null) {
		try {
			ivjRemoveID = new Button();
			ivjRemoveID.setName("RemoveID");
			ivjRemoveID.setLabel(resEnglish.getString("Security_remove"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjRemoveID;
}
private Checkbox getSecurityEnabledCB() {
	if(ivjSecurityEnabledCB == null) {
		try {
			ivjSecurityEnabledCB = new Checkbox();
			ivjSecurityEnabledCB.setName("SecurityEnabledCB");
			ivjSecurityEnabledCB.setLabel(resEnglish.getString("Security_enablement"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjSecurityEnabledCB;
}
private TextField getTextField1() {
	if(ivjTextField1 == null) {
		try {
			ivjTextField1 = new TextField();
			ivjTextField1.setName("TextField1");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjTextField1;
}
private List getUserIDList() {
	if(ivjUserIDList == null) {
		try {
			ivjUserIDList = new List();
			ivjUserIDList.setName("UserIDList");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjUserIDList;
}
private void handleException(Throwable throwable) {
}
/** Checks to see wether a given ID is allowed to 
 * synchronize on this machine.
 * @param id the ID to verify.
 * @return <B>true</B> if this ID is allowed to sync on this machine, <B>false</B> otherwise.
 */

public boolean idAllowed(int id) {
	if(!getSecurityEnabledCB().getState()) return true;
	for(int j = 0; j < getUserIDList().getItemCount(); j++) {
		try {
			if(Integer.parseInt(getUserIDList().getItem(j)) == id) return true;
		} catch(NumberFormatException ex) {}
	}
	return false;
}
private void initConnections() {
	addWindowListener(this);
	getAddID().addActionListener(this);
	getRemoveID().addActionListener(this);
	getCloseButton().addActionListener(this);
	getAddLastID().addActionListener(this);
}
private void initialize() {
	setName("SecurityDialog");
	setLayout(new BorderLayout());
	setSize(408, 180);
	setTitle(resEnglish.getString("Security_title"));
	add(getContentsPane(), "Center");
	initConnections();
	pack();
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - getBounds().width) / 2, (dimension.height - getBounds().height) / 2,getBounds().width, getBounds().height);
}
/** Checks to see wether security has been enabled by the user.
 * @return <B>true</B> if security has been enabled, <B>false</B> otherwise.
 */

public boolean isSecurityEnabled() {
	return getSecurityEnabledCB().getState();
}
/** Sets the current jSyncManager instance to communicate with.
 * @param jsm the current jSyncManager instance.
 */

public void setManager(JSyncManagerFrame jsm) {
	manager = jsm;
}
/** Enable or disable security.
 * @param flag <B>true</B> to enable security, <B>false</B> otherwise.
 */

public void setSecurityOption(boolean flag) {
	getSecurityEnabledCB().setState(flag);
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
