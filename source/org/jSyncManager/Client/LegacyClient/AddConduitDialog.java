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
// $Id: AddConduitDialog.java,v 1.6 2003/06/26 02:28:43 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import org.jSyncManager.API.Conduit.AbstractConduit;
import java.awt.*;
import java.awt.event.*;
import java.util.EventObject;
import java.util.ResourceBundle;
import java.io.*;

/** This class is a simple dialog used for accepting user input for user-installed Conduits.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * @author Last modified by: $Author: yaztromo $ on $Date: 2003/06/26 02:28:43 $.
  * @version $Revision: 1.6 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class AddConduitDialog extends Dialog implements ActionListener, WindowListener {
	private Button ivjButton2= null;
	private Panel ivjContentsPane= null;
	private Label ivjInstructionLabel= null;
	private Button ivjOkButton= null;
	private Label ivjpackageLabel= null;
	private TextField ivjTextField1= null;
	private ResourceBundle resEnglishStrings;
	private JSyncManagerFrame parent;
	private MessageDialog mDlg;
/** Creates a new AddCounduitDialog. 
  * @param parent The jSyncManger to which the new conduit is being installed 
  * @param message A handle to the error message dialog.
  * @param language The language module to use when displaying this dialog.
  */

public AddConduitDialog(JSyncManagerFrame parent, MessageDialog message, ResourceBundle language) {
	super(parent);
	resEnglishStrings = language;
	this.parent = parent;
	mDlg = message;
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getButton2()) connEtoM1(actionevent);
	if(actionevent.getSource() == getOkButton()) connEtoC2(actionevent);
	if(actionevent.getSource() == getTextField1()) connEtoC2(actionevent);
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
		okButton_ActionPerformed(actionevent);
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
private Button getButton2() {
	if(ivjButton2 == null) {
		try {
			ivjButton2 = new Button();
			ivjButton2.setName("Button2");
			ivjButton2.setActionCommand("CancelButton");
			ivjButton2.setLabel(resEnglishStrings.getString("cancelButton"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjButton2;
}
private Panel getContentsPane() {
	GridBagConstraints gridbagconstraints = new GridBagConstraints();
	GridBagConstraints gridbagconstraints1 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints2 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints3 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints4 = new GridBagConstraints();
	if(ivjContentsPane == null) {
		try {
			ivjContentsPane = new Panel();
			ivjContentsPane.setName("ContentsPane");
			ivjContentsPane.setLayout(new GridBagLayout());
			gridbagconstraints.gridx = 0;
			gridbagconstraints.gridy = 3;
			gridbagconstraints.gridwidth = 1;
			gridbagconstraints.gridheight = 1;
			gridbagconstraints.fill = 2;
			gridbagconstraints.anchor = 10;
			gridbagconstraints.weightx = 0.5D;
			gridbagconstraints.weighty = 0.0D;
			gridbagconstraints.insets = new Insets(0, 10, 0, 5);
			getContentsPane().add(getOkButton(), gridbagconstraints);
			gridbagconstraints1.gridx = 1;
			gridbagconstraints1.gridy = 3;
			gridbagconstraints1.gridwidth = 1;
			gridbagconstraints1.gridheight = 1;
			gridbagconstraints1.fill = 2;
			gridbagconstraints1.anchor = 10;
			gridbagconstraints1.weightx = 0.5D;
			gridbagconstraints1.weighty = 0.0D;
			gridbagconstraints1.insets = new Insets(0, 5, 0, 10);
			getContentsPane().add(getButton2(), gridbagconstraints1);
			gridbagconstraints2.gridx = 0;
			gridbagconstraints2.gridy = 0;
			gridbagconstraints2.gridwidth = 2;
			gridbagconstraints2.gridheight = 1;
			gridbagconstraints2.anchor = 10;
			gridbagconstraints2.weightx = 0.0D;
			gridbagconstraints2.weighty = 0.0D;
			gridbagconstraints2.insets = new Insets(0, 0, 5, 0);
			getContentsPane().add(getInstructionLabel(), gridbagconstraints2);
			gridbagconstraints3.gridx = 0;
			gridbagconstraints3.gridy = 1;
			gridbagconstraints3.gridwidth = 2;
			gridbagconstraints3.gridheight = 1;
			gridbagconstraints3.anchor = 10;
			gridbagconstraints3.weightx = 0.0D;
			gridbagconstraints3.weighty = 0.0D;
			gridbagconstraints3.insets = new Insets(0, 0, 5, 0);
			getContentsPane().add(getpackageLabel(), gridbagconstraints3);
			gridbagconstraints4.gridx = 0;
			gridbagconstraints4.gridy = 2;
			gridbagconstraints4.gridwidth = 2;
			gridbagconstraints4.gridheight = 1;
			gridbagconstraints4.fill = 2;
			gridbagconstraints4.anchor = 10;
			gridbagconstraints4.weightx = 0.0D;
			gridbagconstraints4.weighty = 0.0D;
			gridbagconstraints4.insets = new Insets(0, 10, 5, 10);
			getContentsPane().add(getTextField1(), gridbagconstraints4);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjContentsPane;
}
private Label getInstructionLabel() {
	if(ivjInstructionLabel == null) {
		try {
			ivjInstructionLabel = new Label();
			ivjInstructionLabel.setName("InstructionLabel");
			ivjInstructionLabel.setAlignment(1);
			ivjInstructionLabel.setText(resEnglishStrings.getString("addConduitDlgInstructions"));
			ivjInstructionLabel.setForeground(Color.blue);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjInstructionLabel;
}
private Button getOkButton() {
	if(ivjOkButton == null) {
		try {
			ivjOkButton = new Button();
			ivjOkButton.setName("OkButton");
			ivjOkButton.setLabel(resEnglishStrings.getString("uinfoButtonString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjOkButton;
}
private Label getpackageLabel() {
	if(ivjpackageLabel == null) {
		try {
			ivjpackageLabel = new Label();
			ivjpackageLabel.setName("packageLabel");
			ivjpackageLabel.setAlignment(1);
			ivjpackageLabel.setText("org.jSyncManager.Conduit.");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjpackageLabel;
}
private TextField getTextField1() {
	if(ivjTextField1 == null) {
		try {
			ivjTextField1 = new TextField();
			ivjTextField1.setName("TextField1");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjTextField1;
}
private void handleException(Throwable throwable) {
	
}
private void initConnections() {
	addWindowListener(this);
	getButton2().addActionListener(this);
	getOkButton().addActionListener(this);
	getTextField1().addActionListener(this);
}
private void initialize() {
	setName("AddConduitDialog");
	setLayout(new BorderLayout());
	setSize(360, 140);
	setTitle(resEnglishStrings.getString("addConduitDialogTitle"));
	add(getContentsPane(), "Center");
	initConnections();
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - 360) / 2, (dimension.height - 160) / 2, 360, 160);
}
private void okButton_ActionPerformed(ActionEvent actionevent) {
	String s = getTextField1().getText();
	Object obj = null;
	AbstractConduit conduit = null;
	if(s.equals("")) return;
	dispose();

	try {
		Class class1 = Class.forName("org.jSyncManager.Conduit." +s+"."+s);
		conduit = (AbstractConduit)class1.newInstance();
	} catch(Throwable t) {
      StringWriter sw=new StringWriter();
      PrintWriter pw=new PrintWriter(sw, true);
      t.printStackTrace(pw);
      pw.flush();pw.close();
      sw.flush();
		mDlg.show("Error installing Conduit Plug-In!", "Unable to find selected conduit (see details)", "Unable to load class " + s + "\n due to exception: " + t.toString()+"\n"+sw.toString());
      try {
         sw.close();
      } /* endtry */
      catch (Throwable t1) {
         // Blah
      } /* endcatch */
      return;
	}
	
	if(!(conduit instanceof AbstractConduit)) {
		mDlg.show("Error installing Conduit Plug-In!", "Unable to find selected conduit (see details)", "The specified package, \norg.jSyncManager.Conduit." + s + "\ndoes not contain a valid conduit class.");
		return;
	} else {
		parent.addConduit(conduit);
		getTextField1().setText("");
		return;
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
