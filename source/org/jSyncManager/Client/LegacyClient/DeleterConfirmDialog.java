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
// $Id: DeleterConfirmDialog.java,v 1.5 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.*;
import java.awt.event.*;
import java.util.EventObject;
import java.util.ResourceBundle;
import javax.swing.*;

/** A simple dialog used by the Deleter jConduit to confirm the deletion of a given database.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
  * @version $Revision: 1.5 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class DeleterConfirmDialog extends JDialog implements ActionListener, WindowListener {
	private JLabel ivjLabel1 = null;
	private JButton ivjNoButton = null;
	private JPanel ivjPanel1 = null;
	private GridLayout ivjPanel1GridLayout = null;
	private JList ivjSelectedList = null;
	private JButton ivjYesButton = null;
	private static java.util.ResourceBundle resEnglish = (java.util.ResourceBundle)java.util.ResourceBundle.getBundle("org.jSyncManager.Client.LegacyClient.Resources.Text.JSyncManLegacyClientResources");
	private boolean endState=false;

/** Creates a new Deleter jConduit Confirm JDialog.
  * @param parent the parent frame.
  * @param language the Language object to use when displaying this dialog.
  */

public DeleterConfirmDialog(Dialog parent) {
	super(parent);
	initialize();
}

/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getYesButton())	connEtoC2(actionevent);
	if(actionevent.getSource() == getNoButton())	connEtoC3(actionevent);
	if(actionevent.getSource() == getYesButton())	connEtoM1(actionevent);
	if(actionevent.getSource() == getNoButton())	connEtoM2(actionevent);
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
		setEndState(true);
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoC3(ActionEvent actionevent) {
	try {
		setEndState(false);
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
private void connEtoM2(ActionEvent actionevent) {
	try {
		dispose();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void setupContentsPane() {
	getContentPane().setLayout(new BorderLayout());
	getContentPane().add(getLabel1(), "North");
   getContentPane().add(getPanel1(), "South");
   JScrollPane scrollPane = new JScrollPane();
   scrollPane.getViewport().setView(getSelectedList());
	getContentPane().add(scrollPane, "Center");
}
/** Used to retrieve wether the user wishes to delete the selected database.
  * @return <B>true</B> if the user wishes to delete the selected database, <B>false</B> otherwise.
  */

public boolean getEndState() {
	return endState;
}
private JLabel getLabel1() {
	if(ivjLabel1 == null) {
		try {
			ivjLabel1 = new JLabel();
			ivjLabel1.setName("Label1");
			ivjLabel1.setText(resEnglish.getString("Deleter_Confirm_Msg"));
			ivjLabel1.setForeground(Color.red);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjLabel1;
}
private JButton getNoButton() {
	if(ivjNoButton == null) {
		try {
			ivjNoButton = new JButton();
			ivjNoButton.setName("NoButton");
			ivjNoButton.setText(resEnglish.getString("restoreDlgNoBtn"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjNoButton;
}
private JPanel getPanel1() {
	if(ivjPanel1 == null) {
		try {
			ivjPanel1 = new JPanel();
			ivjPanel1.setName("Panel1");
			ivjPanel1.setLayout(getPanel1GridLayout());
			ivjPanel1.add(getYesButton());
			getPanel1().add(getNoButton(), getNoButton().getName());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjPanel1;
}
private GridLayout getPanel1GridLayout() {
	GridLayout gridlayout = null;
	try {
		gridlayout = new GridLayout();
		gridlayout.setColumns(2);
	} catch(Throwable throwable) {
		handleException(throwable);
	}
	return gridlayout;
}
private JList getSelectedList() {
	if(ivjSelectedList == null) {
		try {
			ivjSelectedList = new JList(new DefaultListModel());
			ivjSelectedList.setName("SelectedList");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjSelectedList;
}
private JButton getYesButton() {
	if(ivjYesButton == null) {
		try {
			ivjYesButton = new JButton();
			ivjYesButton.setName("YesButton");
			ivjYesButton.setText(resEnglish.getString("restoreDBYesBtn"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjYesButton;
}
private void handleException(Throwable throwable) {
}
private void initConnections() {
	addWindowListener(this);
	getYesButton().addActionListener(this);
	getNoButton().addActionListener(this);
}
private void initialize() {
	setName("DeleterConfirmDialog");
   setupContentsPane();
	setSize(426, 163);
	setModal(true);
	setTitle(resEnglish.getString("Deleter_Selection_Confirm"));
	initConnections();
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - 426) / 2, (dimension.height - 163) / 2, 426, 163);
}
private void setEndState(boolean flag) {
	endState = flag;
}
/** Sets the list of data to be displayed to the user.
  * @param data an array of strings containing the data to be displayed.
  */

public void setListData(Object data[]) {
	for(int i = 0; i < data.length; i++) ((DefaultListModel)(getSelectedList().getModel())).addElement(data[i]);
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
