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
// $Id: GetURLDialog.java,v 1.4 2003/04/13 22:48:10 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import java.util.*;

/** A simple dialog to accept URL input from the user.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/04/13 22:48:10 $.
  * @version $Revision: 1.4 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class GetURLDialog extends Dialog implements ActionListener, WindowListener {
	private Button ivjCancelButton = null;
	private Panel ivjContentsPane = null;
	private Label ivjLabel1 = null;
	private Button ivjOkButton = null;
	private TextField ivjURLEntryField = null;
	private URL url = null;
	private ResourceBundle resEnglish;
/** Creates a new URL Dialog.
  * @param frame The parent frame for this dialog.
  * @param language the ResourceBundle being used by the parent for NLV strings.
  */

public GetURLDialog(Frame frame, ResourceBundle language) {
	super(frame);
	resEnglish=language;
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getOkButton()) connEtoC2(actionevent);
	if(actionevent.getSource() == getCancelButton()) connEtoM1(actionevent);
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
		setUrl(getURLEntryField().getText());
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
private Button getCancelButton() {
	if(ivjCancelButton == null) {
		try {
			ivjCancelButton = new Button();
			ivjCancelButton.setName("CancelButton");
			ivjCancelButton.setLabel("Cancel");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjCancelButton;
}
private Panel getContentsPane() {
	GridBagConstraints gridbagconstraints = new GridBagConstraints();
	GridBagConstraints gridbagconstraints1 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints2 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints3 = new GridBagConstraints();
	if(ivjContentsPane == null) {
		try {
			ivjContentsPane = new Panel();
			ivjContentsPane.setName("ContentsPane");
			ivjContentsPane.setLayout(new GridBagLayout());
			gridbagconstraints.gridx = 0;
			gridbagconstraints.gridy = 0;
			gridbagconstraints.gridwidth = 2;
			gridbagconstraints.gridheight = 1;
			gridbagconstraints.fill = 2;
			gridbagconstraints.anchor = 10;
			gridbagconstraints.weightx = 1.0D;
			gridbagconstraints.weighty = 0.0D;
			getContentsPane().add(getLabel1(), gridbagconstraints);
			gridbagconstraints1.gridx = 0;
			gridbagconstraints1.gridy = 1;
			gridbagconstraints1.gridwidth = 2;
			gridbagconstraints1.gridheight = 1;
			gridbagconstraints1.fill = 2;
			gridbagconstraints1.anchor = 10;
			gridbagconstraints1.weightx = 1.0D;
			gridbagconstraints1.weighty = 0.0D;
			gridbagconstraints1.insets = new Insets(5, 10, 5, 10);
			getContentsPane().add(getURLEntryField(), gridbagconstraints1);
			gridbagconstraints2.gridx = 0;
			gridbagconstraints2.gridy = 2;
			gridbagconstraints2.gridwidth = 1;
			gridbagconstraints2.gridheight = 1;
			gridbagconstraints2.fill = 2;
			gridbagconstraints2.anchor = 10;
			gridbagconstraints2.weightx = 0.5D;
			gridbagconstraints2.weighty = 0.0D;
			gridbagconstraints2.insets = new Insets(0, 10, 0, 5);
			getContentsPane().add(getOkButton(), gridbagconstraints2);
			gridbagconstraints3.gridx = 1;
			gridbagconstraints3.gridy = 2;
			gridbagconstraints3.gridwidth = 1;
			gridbagconstraints3.gridheight = 1;
			gridbagconstraints3.fill = 2;
			gridbagconstraints3.anchor = 10;
			gridbagconstraints3.weightx = 0.5D;
			gridbagconstraints3.weighty = 0.0D;
			gridbagconstraints3.insets = new Insets(0, 5, 0, 10);
			getContentsPane().add(getCancelButton(), gridbagconstraints3);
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
			ivjLabel1.setText("Please specify the URL of the database to install:");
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
			ivjOkButton.setLabel("Ok");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjOkButton;
}
/** Returns the user-specified URL.
  * @return the user specified URL object.
  */

public URL getUrl() {
	return url;
}
private TextField getURLEntryField() {
	if(ivjURLEntryField == null) {
		try {
			ivjURLEntryField = new TextField();
			ivjURLEntryField.setName("URLEntryField");
			ivjURLEntryField.setText("http://");
			ivjURLEntryField.setBackground(Color.white);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjURLEntryField;
}
private void handleException(Throwable throwable) {
}
private void initConnections() {
	addWindowListener(this);
	getOkButton().addActionListener(this);
	getCancelButton().addActionListener(this);
}
private void initialize() {
	setName("GetURLDiglog");
	setLayout(new BorderLayout());
	setSize(492, 100);
	setTitle("Specify URL...");
	add(getContentsPane(), "Center");
	initConnections();
	setModal(true);
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - 492) / 2, (dimension.height - 120) / 2, 492, 120);
}
private void setUrl(String s) {
	try {
		url = new URL(s);
		dispose();
	} catch(Exception ex) {
		url = null;
		getURLEntryField().setText("http://");
	}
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
