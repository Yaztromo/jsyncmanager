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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;

/** A simple dialog to verify a restore procedure from the Default Conduit.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class RestoreDBVerifyDlg extends Frame implements ActionListener {
	private Button ivjAllButton = null;
	private Panel ivjButtonPanel = null;
	private GridLayout ivjButtonPanelGridLayout = null;
	private Panel ivjContentsPane = null;
	private Label ivjdbNameLabel = null;
	private Button ivjNoButton = null;
	private Label ivjQuestionLabel = null;
	private Button ivjRemoveButton = null;
	private Button ivjYesButton = null;
	private static ListResourceBundle resEnglish = (ListResourceBundle)ListResourceBundle.getBundle("jSyncManager.Resources.JSyncManResources");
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
	if(actionevent.getSource() == getYesButton())	connEtoC1(actionevent);
	if(actionevent.getSource() == getNoButton())	connEtoC2(actionevent);
	if(actionevent.getSource() == getAllButton())	connEtoC3(actionevent);
	if(actionevent.getSource() == getRemoveButton())connEtoC4(actionevent);
	if(actionevent.getSource() == getYesButton())	connEtoM1(actionevent);
	if(actionevent.getSource() == getNoButton())	connEtoM2(actionevent);
	if(actionevent.getSource() == getAllButton())	connEtoM3(actionevent);
	if(actionevent.getSource() == getRemoveButton())connEtoM4(actionevent);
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
 * @see java.awt.Component.dispose
 */

public void dispose() {
	super.dispose();
	synchronized(this) {
		notifyAll();
	}
}
private Button getAllButton() {
	if(ivjAllButton == null) {
		try {
			ivjAllButton = new Button();
			ivjAllButton.setName("AllButton");
			ivjAllButton.setLabel(resEnglish.getString("restoreDBDlgAllBtn"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjAllButton;
}
private Panel getButtonPanel() {
	if(ivjButtonPanel == null) {
		try {
			ivjButtonPanel = new Panel();
			ivjButtonPanel.setName("ButtonPanel");
			ivjButtonPanel.setLayout(getButtonPanelGridLayout());
			getButtonPanel().add(getYesButton(), getYesButton().getName());
			getButtonPanel().add(getNoButton(), getNoButton().getName());
			getButtonPanel().add(getAllButton(), getAllButton().getName());
			getButtonPanel().add(getRemoveButton(), getRemoveButton().getName());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjButtonPanel;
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
private Label getdbNameLabel() {
	if(ivjdbNameLabel == null) {
		try {
			ivjdbNameLabel = new Label();
			ivjdbNameLabel.setName("dbNameLabel");
			ivjdbNameLabel.setAlignment(1);
			ivjdbNameLabel.setText("<dbname>");
			ivjdbNameLabel.setForeground(Color.red);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjdbNameLabel;
}
private Button getNoButton() {
	if(ivjNoButton == null) {
		try {
			ivjNoButton = new Button();
			ivjNoButton.setName("NoButton");
			ivjNoButton.setLabel(resEnglish.getString("restoreDlgNoBtn"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjNoButton;
}
private Label getQuestionLabel() {
	if(ivjQuestionLabel == null) {
		try {
			ivjQuestionLabel = new Label();
			ivjQuestionLabel.setName("QuestionLabel");
			ivjQuestionLabel.setAlignment(1);
			ivjQuestionLabel.setText(resEnglish.getString("restoreDlgQuery"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjQuestionLabel;
}
private Button getRemoveButton() {
	if(ivjRemoveButton == null) {
		try {
			ivjRemoveButton = new Button();
			ivjRemoveButton.setName("RemoveButton");
			ivjRemoveButton.setLabel(resEnglish.getString("restoreDBDlgRemoveBtn"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjRemoveButton;
}
/** Returns the result code corresponding to the users selection.
 * @return an integer representing the result code.
 */

public int getResultCode() {
	return resultCode;
}
private Button getYesButton() {
	if(ivjYesButton == null) {
		try {
			ivjYesButton = new Button();
			ivjYesButton.setName("YesButton");
			ivjYesButton.setLabel(resEnglish.getString("restoreDBYesBtn"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjYesButton;
}
private void handleException(Throwable throwable) {
}
private void initConnections() {
	getYesButton().addActionListener(this);
	getNoButton().addActionListener(this);
	getAllButton().addActionListener(this);
	getRemoveButton().addActionListener(this);
}
private void initialize() {
	setName("RestoreDBVerifyDlg");
	setLayout(new BorderLayout());
	setSize(620, 115);
	setTitle(resEnglish.getString("restoreDlgTitle"));
	add(getButtonPanel(), "South");
	add(getQuestionLabel(), "North");
	add(getdbNameLabel(), "Center");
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
