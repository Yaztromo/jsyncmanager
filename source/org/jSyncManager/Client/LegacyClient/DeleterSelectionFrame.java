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
// $Id: DeleterSelectionFrame.java,v 1.1.1.1 2002/11/27 17:28:29 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.*;
import java.awt.event.*;
import java.util.EventObject;
import java.util.ResourceBundle;

/** Used by the Deleter jConduit to allow the user to select which databases to flag for deletion.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2002/11/27 17:28:29 $.
  * @version $Revision: 1.1.1.1 $
  */

public class DeleterSelectionFrame extends Dialog implements ActionListener, WindowListener {
	private Panel ivjButtonPanel = null;
	private GridLayout ivjButtonPanelGridLayout = null;
	private Button ivjCancelButton = null;
	private Panel ivjContentsPane = null;
	private Button ivjDeleteSelected = null;
	private List ivjList1 = null;
	private org.jSyncManager.Conduit.Deleter.JConduit deleter = null;
	private boolean state=false;
	private Frame parent = null;
	private DeleterConfirmDialog ivjConfirmDlg = null;
	private static java.util.ResourceBundle resEnglish = (java.util.ResourceBundle)java.util.ResourceBundle.getBundle("org.jSyncManager.Client.LegacyClient.Resources.Text.JSyncManLegacyClientResources");
/** Creates a new DeleterFrame object.
 * @param frame the frame object this dialog will use as it's parent.
 */

public DeleterSelectionFrame(Frame frame) {
	super(frame);
	initialize();
}
/** Creates a new DeleterFrame object.
 * @param frame the frame object this dialog will use as it's parent.
 * @param language the ResourceBundle object to use to retrieve NLV strings.
 */

public DeleterSelectionFrame(Frame frame, ResourceBundle language) {
	super(frame);
	resEnglish=language;
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getCancelButton()) connEtoC2(actionevent);
	if(actionevent.getSource() == getDeleteSelected()) connEtoM2(actionevent);
	if(actionevent.getSource() == getDeleteSelected()) connEtoM1(actionevent);
	if(actionevent.getSource() == getDeleteSelected()) connEtoC3(actionevent);
}
/** Adds an entry to the selection frame List.
 * @param s the String to add to the list.
 */

public synchronized void addEntry(String s) {
	getList1().add(s);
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
		userFinished(false);
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoC3(ActionEvent actionevent) {
	try {
		userFinished(getConfirmDlg().getEndState());
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM1(ActionEvent actionevent) {
	try {
		getConfirmDlg().show();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM2(ActionEvent actionevent) {
	try {
		getConfirmDlg().setListData(getList1().getSelectedItems());
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private Panel getButtonPanel() {
	if(ivjButtonPanel == null) {
		try {
			ivjButtonPanel = new Panel();
			ivjButtonPanel.setName("ButtonPanel");
			ivjButtonPanel.setLayout(getButtonPanelGridLayout());
			ivjButtonPanel.add(getDeleteSelected());
			getButtonPanel().add(getCancelButton(), getCancelButton().getName());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjButtonPanel;
}
private GridLayout getButtonPanelGridLayout() {
	GridLayout gridlayout = null;
	try {
		gridlayout = new GridLayout();
		gridlayout.setColumns(2);
	} catch(Throwable throwable) {
		handleException(throwable);
	}
	return gridlayout;
}
private Button getCancelButton() {
	if(ivjCancelButton == null) {
		try {
			ivjCancelButton = new Button();
			ivjCancelButton.setName("CancelButton");
			ivjCancelButton.setLabel(resEnglish.getString("cancelButton"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjCancelButton;
}
private DeleterConfirmDialog getConfirmDlg() {
	if(ivjConfirmDlg == null) {
		try {
			ivjConfirmDlg = new DeleterConfirmDialog(new Frame(), resEnglish);
			ivjConfirmDlg.setName("ConfirmDlg");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjConfirmDlg;
}
private Panel getContentsPane() {
	if(ivjContentsPane == null) {
		try {
			ivjContentsPane = new Panel();
			ivjContentsPane.setName("ContentsPane");
			ivjContentsPane.setLayout(new BorderLayout());
			getContentsPane().add(getButtonPanel(), "South");
			getContentsPane().add(getList1(), "Center");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjContentsPane;
}
private org.jSyncManager.Conduit.Deleter.JConduit getDeleter() {
	return deleter;
}
private Button getDeleteSelected() {
	if(ivjDeleteSelected == null) {
		try {
			ivjDeleteSelected = new Button();
			ivjDeleteSelected.setName("DeleteSelected");
			ivjDeleteSelected.setVisible(true);
			ivjDeleteSelected.setLabel(resEnglish.getString("Delete_SelectedButton"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjDeleteSelected;
}
private List getList1() {
	if(ivjList1 == null) {
		try {
			ivjList1 = new List();
			ivjList1.setName("List1");
			ivjList1.setMultipleMode(true);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjList1;
}
private String[] getSelectedItems() {
	return getList1().getSelectedItems();
}
/** Returns the state of the dialog.
  * @return <B>true</B> if the dialog has completed, <B>false</B> otherwise.
  */

public synchronized boolean getState() {
	return state;
}
private void handleException(Throwable throwable) {
}
private void initConnections() {
	addWindowListener(this);
	getCancelButton().addActionListener(this);
	getDeleteSelected().addActionListener(this);
}
private void initialize() {
	setName("DeleterSelectionFrame");
	setLayout(new BorderLayout());
	setSize(426, 240);
	setTitle(resEnglish.getString("Deleter_Selection_Frame"));
	add(getContentsPane(), "Center");
	initConnections();
	setModal(true);
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - 426) / 2, (dimension.height - 240) / 2, 426, 240);
}
/** Sets the Deleter jConduit object to be used to handle database deletions.
 * @param deleter the Deleter jConduit object used to delete the databases.
 */

public void setDeleter(org.jSyncManager.Conduit.Deleter.JConduit deleter) {
	this.deleter = deleter;
}
/** A method to specify when the user has finished making their deletion selections.
  * @param flag <B>true</B> if the user has verified the deletion process, <B>false</B> otherwise.
  */  

private void userFinished(boolean flag) {
	state = flag;
	deleter.setDbList(getSelectedItems());
	dispose();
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
