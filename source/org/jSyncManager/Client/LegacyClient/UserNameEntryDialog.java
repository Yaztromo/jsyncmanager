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
// $Id: UserNameEntryDialog.java,v 1.4 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.EventObject;
import java.util.ResourceBundle;

/** A simple dialog to allow the user to enter their user name.
  * This dialog is used when the jSyncManager finds no existing user
  * information on the Palm device.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
  * @version $Revision: 1.4 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class UserNameEntryDialog extends Dialog implements ActionListener {
	private Panel ivjContentsPane = null;
	private Label ivjLabel1 = null;
	private Button ivjOkButton = null;
	private TextField ivjUserNameField = null;
	private static ResourceBundle resEnglish;
	private String userName = null;
/** Constructs a new User Name Entry Dialog.
  * @param frame the parent frame for this dialog.
  * @param language the language class currently in use.
  */

public UserNameEntryDialog(Frame frame, ResourceBundle language) {
	super(frame);
	resEnglish=language;
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getOkButton()) connEtoC1(actionevent);
}
private void connEtoC1(ActionEvent actionevent) {
	try {
		okPressed();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private Panel getContentsPane() {
	GridBagConstraints gridbagconstraints = new GridBagConstraints();
	GridBagConstraints gridbagconstraints1 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints2 = new GridBagConstraints();

	if(ivjContentsPane == null) {
		try {
			ivjContentsPane = new Panel();
			ivjContentsPane.setName("ContentsPane");
			ivjContentsPane.setLayout(new GridBagLayout());
			gridbagconstraints.gridx = 0;
			gridbagconstraints.gridy = 0;
			gridbagconstraints.gridwidth = 1;
			gridbagconstraints.gridheight = 1;
			gridbagconstraints.fill = 2;
			gridbagconstraints.anchor = 10;
			gridbagconstraints.weightx = 1.0D;
			gridbagconstraints.weighty = 0.0D;
			getContentsPane().add(getLabel1(), gridbagconstraints);
			gridbagconstraints1.gridx = 0;
			gridbagconstraints1.gridy = 1;
			gridbagconstraints1.gridwidth = 1;
			gridbagconstraints1.gridheight = 1;
			gridbagconstraints1.fill = 2;
			gridbagconstraints1.anchor = 10;
			gridbagconstraints1.weightx = 0.0D;
			gridbagconstraints1.weighty = 0.0D;
			gridbagconstraints1.insets = new Insets(5, 10, 5, 10);
			getContentsPane().add(getUserNameField(), gridbagconstraints1);
			gridbagconstraints2.gridx = 0;
			gridbagconstraints2.gridy = 2;
			gridbagconstraints2.gridwidth = 1;
			gridbagconstraints2.gridheight = 1;
			gridbagconstraints2.fill = 2;
			gridbagconstraints2.anchor = 10;
			gridbagconstraints2.weightx = 0.0D;
			gridbagconstraints2.weighty = 0.0D;
			getContentsPane().add(getOkButton(), gridbagconstraints2);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjContentsPane;
}
private Label getLabel1() {
	if(ivjLabel1 == null) {
		try {
			ivjLabel1 = new Label();
			ivjLabel1.setName("Label1");
			ivjLabel1.setAlignment(1);
			ivjLabel1.setText(resEnglish.getString("userNameDlgQuery"));
 		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjLabel1;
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
/** A method to get the specified user name.
  * @return the name entered by the user.
  */

public String getUserName() {
	return userName;
}
private TextField getUserNameField() {
	if(ivjUserNameField == null) {
		try {
			ivjUserNameField = new TextField();
			ivjUserNameField.setName("UserNameField");
			ivjUserNameField.setBackground(Color.white);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjUserNameField;
}
private void handleException(Throwable throwable) {
}
private void initConnections() {
	getOkButton().addActionListener(this);
}
private void initialize() {
	setName("UserNameEntryDialog");
	setResizable(true);
	setLayout(new BorderLayout());
	setModal(true);
	setTitle(resEnglish.getString("userNameDlgTitle"));
	add(getContentsPane(), "Center");
	initConnections();
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - 360) / 2, (dimension.height - 140) / 2, 360, 140);
}
private void okPressed() {
	if(!getUserNameField().getText().equals("")) {
		setUserName(getUserNameField().getText());
		dispose();
	}
}
private void setUserName(String s) {
	userName = s;
}
}
