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
// $Id: MessageDialog.java,v 1.5 2003/06/26 02:28:43 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.*;
import java.awt.event.*;
import java.util.*;

/** A simple dialog class for displaying multipart messages to the user's display. Message Dialogs include both a one-line message, and a multi-line description. 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/06/26 02:28:43 $.
  * @version $Revision: 1.5 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class MessageDialog extends Dialog implements WindowListener {
	private Panel ivjContentsPane = null;
	private TextArea ivjMessageDetails = null;
	private Label ivjMessageLabel = null;
	private Button ivjOkButton = null;
	private ResourceBundle resEnglish;
/** Creates a new MessageDialog. 
  * @param parent The parent frame for this MessageDialog.
  * @param language the Language plug-in to use when displaying text strings.
  */

public MessageDialog(Frame parent, ResourceBundle language) {
	super(parent);
	resEnglish=language;
	initialize();
}
private void connEtoC1(WindowEvent windowevent) {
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
			getContentsPane().add(getMessageLabel(), "North");
			getContentsPane().add(getOkButton(), "South");
			getContentsPane().add(getMessageDetails(), "Center");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjContentsPane;
}
private TextArea getMessageDetails() {
	if(ivjMessageDetails == null) {
		try {
			ivjMessageDetails = new TextArea();
			ivjMessageDetails.setName("MessageDetails");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjMessageDetails;
}
private Label getMessageLabel() {
	if(ivjMessageLabel == null) {
		try {
			ivjMessageLabel = new Label();
			ivjMessageLabel.setName("MessageLabel");
			ivjMessageLabel.setAlignment(1);
			ivjMessageLabel.setText("Message goes here!");
			ivjMessageLabel.setForeground(Color.red);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjMessageLabel;
}
/** Grabs a handle to the Ok button.
  * This method is used by the JSyncManager class, in order to
  * redirect the buttons ActionListener class.  This is generally only
  * used for fatal errors where the JSyncManager class wants to
  * shut itself down after displaying the error message.
  * @return this classes Ok button object.
  */

Button getOkButton() {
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
private void handleException(Throwable throwable) {
}
private void initConnections() {
	addWindowListener(this);
}
private void initialize() {
	setName("MessageDialog");
	setLayout(new BorderLayout());
	setSize(360, 190);
	setTitle("Title!");
	add(getContentsPane(), "Center");
	initConnections();
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - 360) / 2, (dimension.height - 190) / 2, 360, 190);
}
/** Show (make visible) this MessageDialog with the given message data. 
  * @param title The String to display as the Dialog Title. 
  * @param message The one-line message to display in the MessageDialog. 
  * @param details The multi-line message to display in the MessageDialog. 
  */

public void show(String title, String message, String details) {
	setTitle(title);
	getMessageLabel().setText(message);
	getMessageDetails().setText(details);
	pack();
	setVisible(true);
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
