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
import java.io.PrintStream;
import java.util.*;
import java.awt.List;

/** The frame subclass used by the Installer jConduit to allow the user to select databases for installation.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class InstallerFrame extends Frame implements ActionListener, WindowListener {
	private Panel ivjContentsPane = null;
	private FileDialog ivjDatabaseSelector = null;
	private Button ivjExitButton = null;
	private Button ivjInstallButton = null;
	private Label ivjLabel1 = null;
	private List ivjList1 = null;
	private Panel ivjPanel1 = null;
	private Button ivjRemoveDatabase = null;
	private Button ivjLoadViaURL = null;
	private jSyncManager.Conduit.Installer.JConduit installer = null;
	private ListResourceBundle resEnglish = (ListResourceBundle)ListResourceBundle.getBundle("jSyncManager.Resources.JSyncManResources");
/** Creates a new Installer Frame.
  */

public InstallerFrame() {
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getExitButton())		connEtoM2(actionevent);
	if(actionevent.getSource() == getRemoveDatabase()) 	connEtoC2(actionevent);
	if(actionevent.getSource() == getInstallButton())	connEtoC3(actionevent);
	if(actionevent.getSource() == getLoadViaURL())		addFromURL();
}
/** Adds a database to the Installer jConduits list of databases for installation during the next jHotSync action.
  * This method queries the user for the database to be installed, and thus takes no parameters.
  */

public void addDatabase() {
	getDatabaseSelector().setVisible(true);
	String s = getDatabaseSelector().getDirectory();
	s = s + System.getProperty("file.separator");
	s = s + getDatabaseSelector().getFile();
	//System.out.println("User has selected the file: " + s);
	installer.addDatabase(s);
}
/** Adds a database entry to the selected databases list.
  * This method will add the name of the selected database to the 
  * list visible to the user of databases selected for installation.
  * @param s the name of the database to be installed.
  */

public void addDatabaseEntry(String s) {
	getList1().add(s);
}
/** Adds a database to be installed via a URL.
  * This method will query the user for the URL to the selected database
  * for installation.  The URL should point to a PRC or PDB file directly.
  */

public void addFromURL() {
	GetURLDialog geturldialog = new GetURLDialog(this, resEnglish);
	geturldialog.show();
	if(geturldialog.getUrl() != null) installer.getFromURL(geturldialog.getUrl());
}
/** Clears the list of databases to be installed.
  * This method is normally called by the Installer jConduit after it
  * has successfully synchronized with the Palm, with all previously
  * selected databases correctly installed.
  */

public void clear() {
	getList1().removeAll();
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
		removeSelected();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoC3(ActionEvent actionevent) {
	try {
		addDatabase();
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
private Panel getContentsPane() {
	if(ivjContentsPane == null) {
		try {
			ivjContentsPane = new Panel();
			ivjContentsPane.setName("ContentsPane");
			ivjContentsPane.setLayout(new BorderLayout());
			getContentsPane().add(getLabel1(), "North");
			getContentsPane().add(getList1(), "Center");
			getContentsPane().add(getPanel1(), "South");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjContentsPane;
}
private FileDialog getDatabaseSelector() {
	if(ivjDatabaseSelector == null) {
		try {
			ivjDatabaseSelector = new FileDialog(this);
			ivjDatabaseSelector.setName("DatabaseSelector");
			ivjDatabaseSelector.setLayout(null);
			ivjDatabaseSelector.setTitle("Select a Database to Install...");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjDatabaseSelector;
}
private Button getExitButton() {
	if(ivjExitButton == null) {
		try {
			ivjExitButton = new Button();
			ivjExitButton.setName("ExitButton");
			ivjExitButton.setLabel("Exit");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjExitButton;
}
private Button getInstallButton() {
	if(ivjInstallButton == null) {
		try {
			ivjInstallButton = new Button();
			ivjInstallButton.setName("InstallButton");
			ivjInstallButton.setLabel("Add from Disk");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjInstallButton;
}
private Label getLabel1() {
	if(ivjLabel1 == null) {
		try {
			ivjLabel1 = new Label();
			ivjLabel1.setName("Label1");
			ivjLabel1.setAlignment(1);
			ivjLabel1.setText("Databases scheduled for installation:");
			ivjLabel1.setBackground(Color.white);
			ivjLabel1.setForeground(Color.red);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjLabel1;
}
private List getList1() {
	if(ivjList1 == null) {
		try {
			ivjList1 = new List();
			ivjList1.setName("List1");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjList1;
}
private Button getLoadViaURL() {
	if(ivjLoadViaURL == null) {
		try {
			ivjLoadViaURL = new Button();
			ivjLoadViaURL.setName("Add from URL");
			ivjLoadViaURL.setLabel("Add from URL");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjLoadViaURL;
}
private Panel getPanel1() {
	if(ivjPanel1 == null) {
		try {
			ivjPanel1 = new Panel();
			ivjPanel1.setName("Panel1");
			ivjPanel1.setLayout(new FlowLayout());
			ivjPanel1.add(getInstallButton());
			ivjPanel1.add(getLoadViaURL());
			getPanel1().add(getRemoveDatabase(), getRemoveDatabase().getName());
			getPanel1().add(getExitButton(), getExitButton().getName());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjPanel1;
}
private Button getRemoveDatabase() {
	if(ivjRemoveDatabase == null) {
		try {
			ivjRemoveDatabase = new Button();
			ivjRemoveDatabase.setName("RemoveDatabase");
			ivjRemoveDatabase.setLabel("Remove Database");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjRemoveDatabase;
}
private void handleException(Throwable throwable) {
}
private void initConnections() {
	addWindowListener(this);
	getExitButton().addActionListener(this);
	getRemoveDatabase().addActionListener(this);
	getInstallButton().addActionListener(this);
	getLoadViaURL().addActionListener(this);
}
private void initialize() {
	setName("InstallerFrame");
	setLayout(new BorderLayout());
	setSize(450, 220);
	setTitle("Database Installer Setup");
	add(getContentsPane(), "Center");
	initConnections();
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - 450) / 2, (dimension.height - 220) / 2, 450, 220);
}
/** Removes the selected Database from the to-be-installed list.
  * This method assumes that the database to be removed has been
  * selected in the list box by the user prior to being called.
  * It will remove both the line entry from the list box and the corresponding
  * database from the Installer jConduit's internal list.
  */

public void removeSelected() {
	installer.removeDatabase(getList1().getSelectedItem());
	getList1().remove(getList1().getSelectedIndex());
}
/** This method sets the home directory to be used as the base
  * for reading PRC and PDB files.
  * The specified directory will be used by the Installer Frame as
  * the directory first shown to the user in the File Selection Dialog
  * used to select PRC and PDB databases.
  * @param s the full path to the home directory.
  */

public void setHomeDirectory(String s) {
	getDatabaseSelector().setDirectory(s);
}
/** Sets the link to the active Installer jConduit.
  * As this class must communicate the the active Installer jConduit,
  * the active Installer jConduit can register itself by passing itself
  * to this method
  * @param installer the active Installer jConduit.
  */

public void setInstaller(jSyncManager.Conduit.Installer.JConduit  installer) {
	this.installer = installer;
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
