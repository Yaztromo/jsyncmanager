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
// $Id: DatabaseViewer.java,v 1.4 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import org.jSyncManager.API.Protocol.Util.DLPDatabaseInfo;
import java.awt.*;
import java.awt.event.*;
import java.util.EventObject;
import java.util.*;

/** A dialog for displaying information about PalmPilot Databases. 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
  * @version $Revision: 1.4 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class DatabaseViewer extends Dialog implements ActionListener, ItemListener, WindowListener {
	private Panel ivjContentsPane = null;
	private Choice ivjDBChoice = null;
	private TextArea ivjDBInfoArea = null;
	private Label ivjInfoLabel = null;
	private Vector dbList = new Vector();
	private Panel ivjInfoPanel = null;
	private Button ivjQuitButton = null;
	private ResourceBundle resLanguageStrings;
/** Creates a new instance of the DatabaseViewer dialog. 
  * @param parent The parent frame to this DatabaseViewer.
  * @param language the Language class to use for this dialog's display.
  */

public DatabaseViewer(Frame parent, ResourceBundle language) {
	super(parent);
	resLanguageStrings=language;
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getQuitButton()) connEtoM1(actionevent);
}
/** Adds a database entry for viewing with this DatabaseViewer. 
  * @param info The Database Info class to display. 
  * @see org.jSyncManager.API.Protocol.Util.DLPDatabaseInfo
  */
  
public void addDBEntry(DLPDatabaseInfo info) {
	dbList.addElement(info);
	getDBChoice().add(info.getName());
}
/** Clears all entries from the Database Viewer text area.
  */

public void clearEntries() {
	getDBChoice().removeAll();
}
private void connEtoC1(WindowEvent windowevent) {
	try {
		dispose();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoC2(ItemEvent itemevent) {
	try {
		dBChoice_ItemStateChanged(itemevent);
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
private void dBChoice_ItemStateChanged(ItemEvent itemevent) {
	getDBInfoArea().setText(((DLPDatabaseInfo)dbList.elementAt(getDBChoice().getSelectedIndex())).toString());
}
private Panel getContentsPane() {
	if(ivjContentsPane == null) {
		try {
			ivjContentsPane = new Panel();
			ivjContentsPane.setName("ContentsPane");
			ivjContentsPane.setLayout(new BorderLayout());
			getContentsPane().add(getDBInfoArea(), "Center");
			getContentsPane().add(getInfoLabel(), "North");
			getContentsPane().add(getInfoPanel(), "South");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjContentsPane;
}
private Choice getDBChoice() {
	if(ivjDBChoice == null) {
		try {
			ivjDBChoice = new Choice();
			ivjDBChoice.setName("DBChoice");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjDBChoice;
}
private TextArea getDBInfoArea() {
	if(ivjDBInfoArea == null) {
		try {
			ivjDBInfoArea = new TextArea();
			ivjDBInfoArea.setName("DBInfoArea");
			ivjDBInfoArea.setFont(new Font("monospaced", 0, 14));
			ivjDBInfoArea.setEnabled(true);
			ivjDBInfoArea.setEditable(false);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjDBInfoArea;
}
private Label getInfoLabel() {
	if(ivjInfoLabel == null) {
		try {
			ivjInfoLabel = new Label();
			ivjInfoLabel.setName("InfoLabel");
			ivjInfoLabel.setAlignment(1);
			ivjInfoLabel.setText("Please Select a Database to View from the Choice at Bottom.");
			ivjInfoLabel.setForeground(Color.blue);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjInfoLabel;
}
private Panel getInfoPanel() {
	if(ivjInfoPanel == null) {
		try {
			ivjInfoPanel = new Panel();
			ivjInfoPanel.setName("InfoPanel");
			ivjInfoPanel.setLayout(new BorderLayout());
			getInfoPanel().add(getQuitButton(), "East");
			getInfoPanel().add(getDBChoice(), "Center");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjInfoPanel;
}
private Button getQuitButton() {
	if(ivjQuitButton == null) {
		try {
			ivjQuitButton = new Button();
			ivjQuitButton.setName("QuitButton");
			ivjQuitButton.setLabel("Quit");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjQuitButton;
}
private void handleException(Throwable throwable) {

}
private void initConnections() {
	addWindowListener(this);
	getDBChoice().addItemListener(this);
	getQuitButton().addActionListener(this);
}
private void initialize() {
	setName("DatabaseViewer");
	setLayout(new BorderLayout());
	setSize(591, 371);
	setTitle("Database Entry Viewer");
	add(getContentsPane(), "Center");
	initConnections();
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - 591) / 2, (dimension.height - 371) / 2, 591, 371);
}
/** Method to handle events for the ItemListener interface. 
  * @param itemevent java.awt.event.ItemEvent.
  */

public void itemStateChanged(ItemEvent itemevent) {
	if(itemevent.getSource() == getDBChoice()) connEtoC2(itemevent);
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
