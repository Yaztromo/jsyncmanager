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
// $Id: RestoreDBVerifyDlg.java,v 1.6 2003/06/26 02:28:43 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import javax.swing.*;

/** A simple dialog to verify a restore procedure from the Default Conduit.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/06/26 02:28:43 $.
  * @version $Revision: 1.6 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class RestoreDBVerifyDlg extends JFrame implements ActionListener {
	private JButton ivjAllJButton = null;
	private JPanel ivjJButtonJPanel = null;
	private GridLayout ivjJButtonJPanelGridLayout = null;
	private JLabel ivjdbNameLabel = null;
	private JButton ivjNoJButton = null;
	private JLabel ivjQuestionLabel = null;
	private JButton ivjRemoveJButton = null;
	private JButton ivjYesJButton = null;
	private static ResourceBundle resEnglish = (ResourceBundle)ResourceBundle.getBundle("org.jSyncManager.Client.LegacyClient.Resources.Text.JSyncManLegacyClientResources");
	private int resultCode=0;
/** Creates a new Restore Database Verification Dialog.
 */

public RestoreDBVerifyDlg() {
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getYesJButton())	connEtoC1(actionevent);
	if(actionevent.getSource() == getNoJButton())	connEtoC2(actionevent);
	if(actionevent.getSource() == getAllJButton())	connEtoC3(actionevent);
	if(actionevent.getSource() == getRemoveJButton())connEtoC4(actionevent);
	if(actionevent.getSource() == getYesJButton())	connEtoM1(actionevent);
	if(actionevent.getSource() == getNoJButton())	connEtoM2(actionevent);
	if(actionevent.getSource() == getAllJButton())	connEtoM3(actionevent);
	if(actionevent.getSource() == getRemoveJButton())connEtoM4(actionevent);
}
private void connEtoC1(ActionEvent actionevent) {
	try {
		setResultCode(1);
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoC2(ActionEvent actionevent) {
	try {
		setResultCode(2);
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoC3(ActionEvent actionevent) {
	try {
		setResultCode(3);
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoC4(ActionEvent actionevent) {
	try {
		setResultCode(4);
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
private void connEtoM3(ActionEvent actionevent) {
	try {
		dispose();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM4(ActionEvent actionevent) {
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
	synchronized(this) {
		notifyAll();
	}
}
private JButton getAllJButton() {
	if(ivjAllJButton == null) {
		try {
			ivjAllJButton = new JButton();
			ivjAllJButton.setName("AllJButton");
			ivjAllJButton.setText(resEnglish.getString("restoreDBDlgAllBtn"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjAllJButton;
}
private JPanel getButtonPanel() {
	if(ivjJButtonJPanel == null) {
		try {
			ivjJButtonJPanel = new JPanel();
			ivjJButtonJPanel.setName("JButtonJPanel");
			ivjJButtonJPanel.setLayout(getButtonPanelGridLayout());
			getButtonPanel().add(getYesJButton(), getYesJButton().getName());
			getButtonPanel().add(getNoJButton(), getNoJButton().getName());
			getButtonPanel().add(getAllJButton(), getAllJButton().getName());
			getButtonPanel().add(getRemoveJButton(), getRemoveJButton().getName());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjJButtonJPanel;
}
private GridLayout getButtonPanelGridLayout() {
	GridLayout gridlayout = null;
	try {
		gridlayout = new GridLayout(1, 4);
	} catch(Throwable throwable) {
		handleException(throwable);
	}
	return gridlayout;
}
private JLabel getdbNameLabel() {
	if(ivjdbNameLabel == null) {
		try {
			ivjdbNameLabel = new JLabel();
			ivjdbNameLabel.setName("dbNameLabel");
			ivjdbNameLabel.setText("<dbname>");
			ivjdbNameLabel.setForeground(Color.red);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjdbNameLabel;
}

private JButton getNoJButton() {
	if(ivjNoJButton == null) {
		try {
			ivjNoJButton = new JButton();
			ivjNoJButton.setName("NoJButton");
			ivjNoJButton.setText(resEnglish.getString("restoreDlgNoBtn"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjNoJButton;
}
private JLabel getQuestionLabel() {
	if(ivjQuestionLabel == null) {
		try {
			ivjQuestionLabel = new JLabel();
			ivjQuestionLabel.setName("QuestionLabel");
			ivjQuestionLabel.setText(resEnglish.getString("restoreDlgQuery"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjQuestionLabel;
}
private JButton getRemoveJButton() {
	if(ivjRemoveJButton == null) {
		try {
			ivjRemoveJButton = new JButton();
			ivjRemoveJButton.setName("RemoveJButton");
			ivjRemoveJButton.setText(resEnglish.getString("restoreDBDlgRemoveBtn"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjRemoveJButton;
}
/** Returns the result code corresponding to the users selection.
 * @return an integer representing the result code.
 */

public int getResultCode() {
	return resultCode;
}
private JButton getYesJButton() {
	if(ivjYesJButton == null) {
		try {
			ivjYesJButton = new JButton();
			ivjYesJButton.setName("YesJButton");
			ivjYesJButton.setText(resEnglish.getString("restoreDBYesBtn"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjYesJButton;
}
private void handleException(Throwable throwable) {
}
private void initConnections() {
	getYesJButton().addActionListener(this);
	getNoJButton().addActionListener(this);
	getAllJButton().addActionListener(this);
	getRemoveJButton().addActionListener(this);
}
private void initialize() {
	setName("RestoreDBVerifyDlg");
	getContentPane().setLayout(new BorderLayout());
	setSize(620, 115);
	setTitle(resEnglish.getString("restoreDlgTitle"));
	getContentPane().add(getButtonPanel(), "South");
	getContentPane().add(getQuestionLabel(), "North");
	getContentPane().add(getdbNameLabel(), "Center");
	initConnections();
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - 620) / 2, (dimension.height - 115) / 2, 620, 115);
}
private void setResultCode(int i) {
	resultCode = i;
}
/** Displays the dialog using the selected database name.
 * @param s the name of the database to prompt the user about deleting.
 */

public void show(String s) {
	getdbNameLabel().setText(s);
	setVisible(true);
	synchronized(this) {
		try {
			wait();
		} catch(InterruptedException ex) {}
	}
	return;
}
}
