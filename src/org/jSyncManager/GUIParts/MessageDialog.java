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
import java.util.*;

/** A simple dialog class for displaying multipart messages to the user's display. Message Dialogs include both a one-line message, and a multi-line description. 
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class MessageDialog extends Dialog implements WindowListener {
	private Panel ivjContentsPane = null;
	private TextArea ivjMessageDetails = null;
	private Label ivjMessageLabel = null;
	private Button ivjOkButton = null;
	private ListResourceBundle resEnglish;
/** Creates a new MessageDialog. 
  * @param parent The parent frame for this MessageDialog.
  * @param language the Language plug-in to use when displaying text strings.
  */

public MessageDialog(Frame parent, ListResourceBundle language) {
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
