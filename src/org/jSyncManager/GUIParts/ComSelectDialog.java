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

/**
  * A dialog to permit the user to configure their serial port.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class ComSelectDialog extends java.awt.Dialog implements java.awt.event.ItemListener, java.awt.event.WindowListener {
	private java.awt.Button ivjCancelButton = null;
	private java.awt.Panel ivjContentsPane = null;
	private java.awt.Label ivjDialogLabel = null;
	private java.awt.Button ivjOkButton = null;
	private java.awt.Choice ivjSerialChoice = null;
	private static java.util.ListResourceBundle resEnglish = (java.util.ListResourceBundle)java.util.ListResourceBundle.getBundle("jSyncManager.Resources.JSyncManResources"); //$NON-NLS-1$;
	private java.awt.CheckboxGroup ivjCheckboxGroup1 = null;
	private java.awt.Checkbox ivjDockCheckBox = null;
	private java.awt.Label ivjInitStringLabel = null;
	private java.awt.Checkbox ivjModemCheckBox = null;
	private java.awt.TextField ivjModemInitField = null;
	private JSyncManagerFrame myParent;
/**
 * Creates a new ComSelectDialog object using the given parent Frame.
 * @param parent the parent frame to this dialog.
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
public ComSelectDialog(JSyncManagerFrame parent) {
	super(parent);
	myParent=parent;
	initialize();
}
/**
 * connEtoC1:  (ComSelectDialog.window.windowClosing(java.awt.event.WindowEvent) --> ComSelectDialog.dispose()V)
 * @param arg1 java.awt.event.WindowEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connEtoC1(java.awt.event.WindowEvent arg1) {
	try {
		// user code begin {1}
		// user code end
		this.dispose();
		// user code begin {2}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * connEtoC3:  (ModemCheckBox.item.itemStateChanged(java.awt.event.ItemEvent) --> ComSelectDialog.modemCheckBox_ItemStateChanged()V)
 * @param arg1 java.awt.event.ItemEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connEtoC3(java.awt.event.ItemEvent arg1) {
	try {
		// user code begin {1}
		// user code end
		this.modemCheckBox_ItemStateChanged();
		// user code begin {2}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * connEtoC4:  (DockCheckBox.item.itemStateChanged(java.awt.event.ItemEvent) --> ComSelectDialog.modemCheckBox_ItemStateChanged()V)
 * @param arg1 java.awt.event.ItemEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connEtoC4(java.awt.event.ItemEvent arg1) {
	try {
		// user code begin {1}
		// user code end
		this.modemCheckBox_ItemStateChanged();
		// user code begin {2}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * connPtoP1SetTarget:  (CheckboxGroup1.this <--> DockCheckBox.checkboxGroup)
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connPtoP1SetTarget() {
	/* Set the target from the source */
	try {
		getDockCheckBox().setCheckboxGroup(getCheckboxGroup1());
		// user code begin {1}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * connPtoP2SetTarget:  (CheckboxGroup1.this <--> ModemCheckBox.checkboxGroup)
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connPtoP2SetTarget() {
	/* Set the target from the source */
	try {
		getModemCheckBox().setCheckboxGroup(getCheckboxGroup1());
		// user code begin {1}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * Return the CancelButton property value.
 * @return java.awt.Button
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
java.awt.Button getCancelButton() {
	if (ivjCancelButton == null) {
		try {
			ivjCancelButton = new java.awt.Button();
			ivjCancelButton.setName("CancelButton");
			ivjCancelButton.setLabel(resEnglish.getString("cancelButton"));
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjCancelButton;
}
/**
 * Return the CheckboxGroup1 property value.
 * @return java.awt.CheckboxGroup
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.CheckboxGroup getCheckboxGroup1() {
	if (ivjCheckboxGroup1 == null) {
		try {
			ivjCheckboxGroup1 = new java.awt.CheckboxGroup();
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjCheckboxGroup1;
}
/**
 * Queries the connection type selected for this com port.
 * @return <B>true</B> if this is a modem connection, <B>false</B> otherwise.
 */

public boolean getConnectionType() {
	return getModemCheckBox().getState();
}
/**
 * Return the ContentsPane property value.
 * @return java.awt.Panel
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Panel getContentsPane() {
	java.awt.GridBagConstraints constraintsDialogLabel = new java.awt.GridBagConstraints();
	java.awt.GridBagConstraints constraintsSerialChoice = new java.awt.GridBagConstraints();
	java.awt.GridBagConstraints constraintsOkButton = new java.awt.GridBagConstraints();
	java.awt.GridBagConstraints constraintsCancelButton = new java.awt.GridBagConstraints();
	java.awt.GridBagConstraints constraintsDockCheckBox = new java.awt.GridBagConstraints();
	java.awt.GridBagConstraints constraintsModemCheckBox = new java.awt.GridBagConstraints();
	java.awt.GridBagConstraints constraintsInitStringLabel = new java.awt.GridBagConstraints();
	java.awt.GridBagConstraints constraintsModemInitField = new java.awt.GridBagConstraints();
	if (ivjContentsPane == null) {
		try {
			ivjContentsPane = new java.awt.Panel();
			ivjContentsPane.setName("ContentsPane");
			ivjContentsPane.setLayout(new java.awt.GridBagLayout());

			constraintsDialogLabel.gridx = 1; constraintsDialogLabel.gridy = 1;
			constraintsDialogLabel.gridwidth = 2; constraintsDialogLabel.gridheight = 1;
			constraintsDialogLabel.fill = java.awt.GridBagConstraints.BOTH;
			constraintsDialogLabel.anchor = java.awt.GridBagConstraints.CENTER;
			constraintsDialogLabel.weightx = 0.0;
			constraintsDialogLabel.weighty = 0.0;
			getContentsPane().add(getDialogLabel(), constraintsDialogLabel);

			constraintsSerialChoice.gridx = 1; constraintsSerialChoice.gridy = 2;
			constraintsSerialChoice.gridwidth = 2; constraintsSerialChoice.gridheight = 1;
			constraintsSerialChoice.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsSerialChoice.anchor = java.awt.GridBagConstraints.CENTER;
			constraintsSerialChoice.weightx = 0.0;
			constraintsSerialChoice.weighty = 0.0;
			constraintsSerialChoice.insets = new java.awt.Insets(10, 10, 10, 10);
			getContentsPane().add(getSerialChoice(), constraintsSerialChoice);

			constraintsOkButton.gridx = 1; constraintsOkButton.gridy = 6;
			constraintsOkButton.gridwidth = 1; constraintsOkButton.gridheight = 1;
			constraintsOkButton.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsOkButton.anchor = java.awt.GridBagConstraints.CENTER;
			constraintsOkButton.weightx = 0.0;
			constraintsOkButton.weighty = 0.0;
			constraintsOkButton.insets = new java.awt.Insets(0, 10, 0, 0);
			getContentsPane().add(getOkButton(), constraintsOkButton);

			constraintsCancelButton.gridx = 2; constraintsCancelButton.gridy = 6;
			constraintsCancelButton.gridwidth = 1; constraintsCancelButton.gridheight = 1;
			constraintsCancelButton.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsCancelButton.anchor = java.awt.GridBagConstraints.CENTER;
			constraintsCancelButton.weightx = 0.0;
			constraintsCancelButton.weighty = 0.0;
			constraintsCancelButton.insets = new java.awt.Insets(0, 0, 0, 10);
			getContentsPane().add(getCancelButton(), constraintsCancelButton);

			constraintsDockCheckBox.gridx = 1; constraintsDockCheckBox.gridy = 3;
			constraintsDockCheckBox.gridwidth = 1; constraintsDockCheckBox.gridheight = 1;
			constraintsDockCheckBox.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsDockCheckBox.anchor = java.awt.GridBagConstraints.CENTER;
			constraintsDockCheckBox.weightx = 0.0;
			constraintsDockCheckBox.weighty = 0.0;
			constraintsDockCheckBox.insets = new java.awt.Insets(0, 20, 0, 0);
			getContentsPane().add(getDockCheckBox(), constraintsDockCheckBox);

			constraintsModemCheckBox.gridx = 1; constraintsModemCheckBox.gridy = 4;
			constraintsModemCheckBox.gridwidth = 1; constraintsModemCheckBox.gridheight = 1;
			constraintsModemCheckBox.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsModemCheckBox.anchor = java.awt.GridBagConstraints.CENTER;
			constraintsModemCheckBox.weightx = 0.0;
			constraintsModemCheckBox.weighty = 0.0;
			constraintsModemCheckBox.insets = new java.awt.Insets(0, 20, 0, 0);
			getContentsPane().add(getModemCheckBox(), constraintsModemCheckBox);

			constraintsInitStringLabel.gridx = 1; constraintsInitStringLabel.gridy = 5;
			constraintsInitStringLabel.gridwidth = 1; constraintsInitStringLabel.gridheight = 1;
			constraintsInitStringLabel.anchor = java.awt.GridBagConstraints.CENTER;
			constraintsInitStringLabel.weightx = 0.0;
			constraintsInitStringLabel.weighty = 0.0;
			getContentsPane().add(getInitStringLabel(), constraintsInitStringLabel);

			constraintsModemInitField.gridx = 2; constraintsModemInitField.gridy = 5;
			constraintsModemInitField.gridwidth = 1; constraintsModemInitField.gridheight = 1;
			constraintsModemInitField.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsModemInitField.anchor = java.awt.GridBagConstraints.CENTER;
			constraintsModemInitField.weightx = 1.0;
			constraintsModemInitField.weighty = 0.0;
			constraintsModemInitField.insets = new java.awt.Insets(0, 0, 0, 10);
			getContentsPane().add(getModemInitField(), constraintsModemInitField);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjContentsPane;
}
/**
 * Return the DialogLabel property value.
 * @return java.awt.Label
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Label getDialogLabel() {
	if (ivjDialogLabel == null) {
		try {
			ivjDialogLabel = new java.awt.Label();
			ivjDialogLabel.setName("DialogLabel");
			ivjDialogLabel.setAlignment(java.awt.Label.CENTER);
			ivjDialogLabel.setText(resEnglish.getString("transportDlgMsg"));
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjDialogLabel;
}
/**
 * Return the DockCheckBox property value.
 * @return java.awt.Checkbox
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Checkbox getDockCheckBox() {
	if (ivjDockCheckBox == null) {
		try {
			ivjDockCheckBox = new java.awt.Checkbox();
			ivjDockCheckBox.setName("DockCheckBox");
			ivjDockCheckBox.setLabel(resEnglish.getString("useDockString"));
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjDockCheckBox;
}
/**
 * Return the InitStringLabel property value.
 * @return java.awt.Label
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Label getInitStringLabel() {
	if (ivjInitStringLabel == null) {
		try {
			ivjInitStringLabel = new java.awt.Label();
			ivjInitStringLabel.setName("InitStringLabel");
			ivjInitStringLabel.setText(resEnglish.getString("initStringLabel"));
			ivjInitStringLabel.setEnabled(false);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjInitStringLabel;
}
/**
 * Return the ModemCheckBox property value.
 * @return java.awt.Checkbox
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Checkbox getModemCheckBox() {
	if (ivjModemCheckBox == null) {
		try {
			ivjModemCheckBox = new java.awt.Checkbox();
			ivjModemCheckBox.setName("ModemCheckBox");
			ivjModemCheckBox.setLabel(resEnglish.getString("useModem"));
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjModemCheckBox;
}
/**
 * Return the ModemInitField property value.
 * @return java.awt.TextField
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.TextField getModemInitField() {
	if (ivjModemInitField == null) {
		try {
			ivjModemInitField = new java.awt.TextField();
			ivjModemInitField.setName("ModemInitField");
			ivjModemInitField.setText("ATS0=1");
			ivjModemInitField.setEnabled(false);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjModemInitField;
}
/**
 * Queries the user-specified modem initialization string.
 * @return the user-specified init string.
 */

public String getModemInitString() {
	return getModemInitField().getText();
}
/**
 * Return the OkButton property value.
 * @return java.awt.Button
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
java.awt.Button getOkButton() {
	if (ivjOkButton == null) {
		try {
			ivjOkButton = new java.awt.Button();
			ivjOkButton.setName("OkButton");
			ivjOkButton.setLabel(resEnglish.getString("uinfoButtonString"));
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjOkButton;
}
/**
 * Retrieves a string representing the port selected by the user.
 * @return the port selected by the user, represented as a String.
 */

public String getSelectedPort() {
	return getSerialChoice().getSelectedItem();
}
/**
 * Return the SerialChoice property value.
 * @return java.awt.Choice
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
java.awt.Choice getSerialChoice() {
	if (ivjSerialChoice == null) {
		try {
			ivjSerialChoice = new java.awt.Choice();
			ivjSerialChoice.setName("SerialChoice");
			ivjSerialChoice.setBackground(java.awt.SystemColor.control);
			ivjSerialChoice.setEnabled(true);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjSerialChoice;
}
/**
 * Called whenever the part throws an exception.
 * @param exception java.lang.Throwable
 */
private void handleException(Throwable exception) {

	/* Uncomment the following lines to print uncaught exceptions to stdout */
	// System.out.println("--------- UNCAUGHT EXCEPTION ---------");
	// exception.printStackTrace(System.out);
}
/**
 * Initializes connections
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void initConnections() {
	// user code begin {1}
	// user code end
	this.addWindowListener(this);
	getOkButton().addActionListener(myParent);
	getCancelButton().addActionListener(myParent);
	getModemCheckBox().addItemListener(this);
	getDockCheckBox().addItemListener(this);
	connPtoP1SetTarget();
	connPtoP2SetTarget();
}
/**
 * Initialize the class.
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void initialize() {
	// user code begin {1}
	// user code end
	setName("ComSelectDialog");
	setLayout(new java.awt.BorderLayout());
	setSize(426, 189);
	setTitle(resEnglish.getString("transportDlgTitle"));
	add(getContentsPane(), "Center");
	initConnections();
	// user code begin {2}
	getDockCheckBox().setState(true);
	pack();
	java.awt.Dimension dimension = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
	java.awt.Rectangle bounds=getBounds();
	setBounds((dimension.width - bounds.width) / 2, (dimension.height - bounds.height) / 2, bounds.width, bounds.height);
	// user code end
}
/**
 * Method to handle events for the ItemListener interface.
 * @param e java.awt.event.ItemEvent
 */

/* WARNING: THIS METHOD WILL BE REGENERATED. */
public void itemStateChanged(java.awt.event.ItemEvent e) {
	// user code begin {1}
	// user code end
	if ((e.getSource() == getModemCheckBox()) ) {
		connEtoC3(e);
	}
	if ((e.getSource() == getDockCheckBox()) ) {
		connEtoC4(e);
	}
	// user code begin {2}
	// user code end
}
/**
 * Comment
 */

private void modemCheckBox_ItemStateChanged() {
	if (getModemCheckBox().getState()) {
		getInitStringLabel().setEnabled(true);
		getModemInitField().setEnabled(true);
	} else {
		getInitStringLabel().setEnabled(false);
		getModemInitField().setEnabled(false);
	}
}
/**
 * Displays this ComSelectDialog to the user.
 */

public void show() {
	String[] portNames=jSyncManager.Transport.CommAPITransport.getPortNames();
	getSerialChoice().removeAll();
	for (int i=0;i<portNames.length;i++) {
		String nextName = portNames[i];
		if (System.getProperty("jsyncman.comdebug")!=null && System.getProperty("jsyncman.comdebug").toLowerCase().equals("true")) System.out.println("Got Port :"+nextName);
		if (nextName==null) continue;
		getSerialChoice().add(nextName);
	}
	super.show();
}
/**
 * Method to handle events for the WindowListener interface.
 * @param e java.awt.event.WindowEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
public void windowActivated(java.awt.event.WindowEvent e) {
	// user code begin {1}
	// user code end
	// user code begin {2}
	// user code end
}
/**
 * Method to handle events for the WindowListener interface.
 * @param e java.awt.event.WindowEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
public void windowClosed(java.awt.event.WindowEvent e) {
	// user code begin {1}
	// user code end
	// user code begin {2}
	// user code end
}
/**
 * Method to handle events for the WindowListener interface.
 * @param e java.awt.event.WindowEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
public void windowClosing(java.awt.event.WindowEvent e) {
	// user code begin {1}
	// user code end
	if ((e.getSource() == this) ) {
		connEtoC1(e);
	}
	// user code begin {2}
	// user code end
}
/**
 * Method to handle events for the WindowListener interface.
 * @param e java.awt.event.WindowEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
public void windowDeactivated(java.awt.event.WindowEvent e) {
	// user code begin {1}
	// user code end
	// user code begin {2}
	// user code end
}
/**
 * Method to handle events for the WindowListener interface.
 * @param e java.awt.event.WindowEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
public void windowDeiconified(java.awt.event.WindowEvent e) {
	// user code begin {1}
	// user code end
	// user code begin {2}
	// user code end
}
/**
 * Method to handle events for the WindowListener interface.
 * @param e java.awt.event.WindowEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
public void windowIconified(java.awt.event.WindowEvent e) {
	// user code begin {1}
	// user code end
	// user code begin {2}
	// user code end
}
/**
 * Method to handle events for the WindowListener interface.
 * @param e java.awt.event.WindowEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
public void windowOpened(java.awt.event.WindowEvent e) {
	// user code begin {1}
	// user code end
	// user code begin {2}
	// user code end
}
}
