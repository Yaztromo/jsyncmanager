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

import jSyncManager.*;
import java.rmi.*;

/** An application for managing remote jSyncManager Servers.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class ServerManager extends java.awt.Frame {
	private java.awt.Panel ivjContentsPane = null;
	IvjEventHandler ivjEventHandler = new IvjEventHandler();
	private java.awt.Button ivjConnectButton = null;
	private java.awt.Label ivjLabel1 = null;
	private java.awt.Label ivjLabel2 = null;
	private java.awt.Label ivjLabel3 = null;
	private java.awt.Label ivjLabel4 = null;
	private java.awt.Label ivjLabel5 = null;
	private java.awt.Panel ivjPanel1 = null;
	private java.awt.TextField ivjPasswordField = null;
	private java.awt.TextField ivjRemoteHostNameField = null;
	private java.awt.Button ivjStopServerButton = null;
	private java.awt.Button ivjButton1 = null;
	private java.awt.Panel ivjContentsPane1 = null;
	private java.awt.Dialog ivjErrorDialog = null;
	private jSyncManager.RemoteManagementListener rmiServer = null;
	private java.awt.Label ivjErrorDialogText = null;
	private boolean connected = false;

class IvjEventHandler implements java.awt.event.ActionListener, java.awt.event.WindowListener {
		public void actionPerformed(java.awt.event.ActionEvent e) {
			if (e.getSource() == ServerManager.this.getConnectButton()) 
				connEtoC2(e);
			if (e.getSource() == ServerManager.this.getButton1()) 
				connEtoM1(e);
			if (e.getSource() == ServerManager.this.getStopServerButton()) 
				connEtoC3(e);
		};
		public void windowActivated(java.awt.event.WindowEvent e) {};
		public void windowClosed(java.awt.event.WindowEvent e) {};
		public void windowClosing(java.awt.event.WindowEvent e) {
			if (e.getSource() == ServerManager.this) 
				connEtoC1(e);
		};
		public void windowDeactivated(java.awt.event.WindowEvent e) {};
		public void windowDeiconified(java.awt.event.WindowEvent e) {};
		public void windowIconified(java.awt.event.WindowEvent e) {};
		public void windowOpened(java.awt.event.WindowEvent e) {};
	};
/**
 * Construct a new ServerManager object.
 */

public ServerManager() {
	super();
	initialize();
}
/**
 * Connects this ServerManager to the remote jSyncManager Server.
 */

public void connectToServer() {
	String rmiRemoteObjName=new String("//"+getRemoteHostNameField().getText()+"/JSyncManServer");

	if(connected) {
		// Disconnect
		getConnectButton().setLabel("Connect");
		getStopServerButton().setEnabled(false);
		rmiServer=null;
		connected=false;
		return;
	}
	
	try {
		rmiServer=(RemoteManagementListener)Naming.lookup(rmiRemoteObjName);
		getStopServerButton().setEnabled(true);
		getConnectButton().setLabel("Disconnect");
		connected=true;
	} catch (Exception e) {
		getErrorDialogText().setText("Unable to connect to the remote server.");
		getErrorDialog().setTitle("Connection Error!");
		getErrorDialog().pack();
		getErrorDialog().show();
	}
}
/**
 * connEtoC1:  (ServerManager.window.windowClosing(java.awt.event.WindowEvent) --> ServerManager.dispose()V)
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
 * connEtoC2:  (ConnectButton.action.actionPerformed(java.awt.event.ActionEvent) --> ServerManager.connectToServer()V)
 * @param arg1 java.awt.event.ActionEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connEtoC2(java.awt.event.ActionEvent arg1) {
	try {
		// user code begin {1}
		// user code end
		this.connectToServer();
		// user code begin {2}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * connEtoC3:  (StopServerButton.action.actionPerformed(java.awt.event.ActionEvent) --> ServerManager.stopServer()V)
 * @param arg1 java.awt.event.ActionEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connEtoC3(java.awt.event.ActionEvent arg1) {
	try {
		// user code begin {1}
		// user code end
		this.stopServer();
		// user code begin {2}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * connEtoM1:  (Button1.action.actionPerformed(java.awt.event.ActionEvent) --> ErrorDialog.setVisible(Z)V)
 * @param arg1 java.awt.event.ActionEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connEtoM1(java.awt.event.ActionEvent arg1) {
	try {
		// user code begin {1}
		// user code end
		getErrorDialog().setVisible(false);
		// user code begin {2}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * Return the Button1 property value.
 * @return java.awt.Button
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Button getButton1() {
	if (ivjButton1 == null) {
		try {
			ivjButton1 = new java.awt.Button();
			ivjButton1.setName("Button1");
			ivjButton1.setLabel("Ok");
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjButton1;
}
/**
 * Return the ConnectButton property value.
 * @return java.awt.Button
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Button getConnectButton() {
	if (ivjConnectButton == null) {
		try {
			ivjConnectButton = new java.awt.Button();
			ivjConnectButton.setName("ConnectButton");
			ivjConnectButton.setLabel("Connect");
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjConnectButton;
}
/**
 * Return the ContentsPane property value.
 * @return java.awt.Panel
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Panel getContentsPane() {
	if (ivjContentsPane == null) {
		try {
			ivjContentsPane = new java.awt.Panel();
			ivjContentsPane.setName("ContentsPane");
			ivjContentsPane.setLayout(new java.awt.GridBagLayout());

			java.awt.GridBagConstraints constraintsLabel1 = new java.awt.GridBagConstraints();
			constraintsLabel1.gridx = 0; constraintsLabel1.gridy = 0;
			constraintsLabel1.gridwidth = 3;
			constraintsLabel1.insets = new java.awt.Insets(4, 4, 4, 4);
			getContentsPane().add(getLabel1(), constraintsLabel1);

			java.awt.GridBagConstraints constraintsLabel2 = new java.awt.GridBagConstraints();
			constraintsLabel2.gridx = 0; constraintsLabel2.gridy = 1;
			constraintsLabel2.gridwidth = 3;
			constraintsLabel2.insets = new java.awt.Insets(4, 4, 4, 4);
			getContentsPane().add(getLabel2(), constraintsLabel2);

			java.awt.GridBagConstraints constraintsLabel3 = new java.awt.GridBagConstraints();
			constraintsLabel3.gridx = 0; constraintsLabel3.gridy = 2;
			constraintsLabel3.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsLabel3.insets = new java.awt.Insets(4, 10, 4, 4);
			getContentsPane().add(getLabel3(), constraintsLabel3);

			java.awt.GridBagConstraints constraintsRemoteHostNameField = new java.awt.GridBagConstraints();
			constraintsRemoteHostNameField.gridx = 1; constraintsRemoteHostNameField.gridy = 2;
			constraintsRemoteHostNameField.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsRemoteHostNameField.weightx = 1.0;
			constraintsRemoteHostNameField.insets = new java.awt.Insets(4, 4, 4, 4);
			getContentsPane().add(getRemoteHostNameField(), constraintsRemoteHostNameField);

			java.awt.GridBagConstraints constraintsConnectButton = new java.awt.GridBagConstraints();
			constraintsConnectButton.gridx = 2; constraintsConnectButton.gridy = 2;
constraintsConnectButton.gridheight = 2;
			constraintsConnectButton.fill = java.awt.GridBagConstraints.VERTICAL;
			constraintsConnectButton.insets = new java.awt.Insets(4, 4, 4, 10);
			getContentsPane().add(getConnectButton(), constraintsConnectButton);

			java.awt.GridBagConstraints constraintsPanel1 = new java.awt.GridBagConstraints();
			constraintsPanel1.gridx = 0; constraintsPanel1.gridy = 4;
			constraintsPanel1.gridwidth = 3;
			constraintsPanel1.fill = java.awt.GridBagConstraints.BOTH;
			constraintsPanel1.weightx = 1.0;
			constraintsPanel1.weighty = 1.0;
			constraintsPanel1.insets = new java.awt.Insets(25, 25, 25, 25);
			getContentsPane().add(getPanel1(), constraintsPanel1);

			java.awt.GridBagConstraints constraintsLabel5 = new java.awt.GridBagConstraints();
			constraintsLabel5.gridx = 0; constraintsLabel5.gridy = 3;
			constraintsLabel5.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsLabel5.insets = new java.awt.Insets(4, 10, 4, 4);
			getContentsPane().add(getLabel5(), constraintsLabel5);

			java.awt.GridBagConstraints constraintsPasswordField = new java.awt.GridBagConstraints();
			constraintsPasswordField.gridx = 1; constraintsPasswordField.gridy = 3;
			constraintsPasswordField.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsPasswordField.weightx = 1.0;
			constraintsPasswordField.insets = new java.awt.Insets(4, 4, 4, 4);
			getContentsPane().add(getPasswordField(), constraintsPasswordField);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjContentsPane;
}
/**
 * Return the ContentsPane1 property value.
 * @return java.awt.Panel
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Panel getContentsPane1() {
	if (ivjContentsPane1 == null) {
		try {
			ivjContentsPane1 = new java.awt.Panel();
			ivjContentsPane1.setName("ContentsPane1");
			ivjContentsPane1.setLayout(new java.awt.BorderLayout());
			getContentsPane1().add(getButton1(), "South");
			getContentsPane1().add(getErrorDialogText(), "Center");
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjContentsPane1;
}
/**
 * Return the ErrorDialog property value.
 * @return java.awt.Dialog
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Dialog getErrorDialog() {
	if (ivjErrorDialog == null) {
		try {
			ivjErrorDialog = new java.awt.Dialog(this);
			ivjErrorDialog.setName("ErrorDialog");
			ivjErrorDialog.setLayout(new java.awt.BorderLayout());
			ivjErrorDialog.setBounds(107, 377, 357, 114);
			getErrorDialog().add(getContentsPane1(), "Center");
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjErrorDialog;
}
/**
 * Return the Label6 property value.
 * @return java.awt.Label
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Label getErrorDialogText() {
	if (ivjErrorDialogText == null) {
		try {
			ivjErrorDialogText = new java.awt.Label();
			ivjErrorDialogText.setName("ErrorDialogText");
			ivjErrorDialogText.setAlignment(java.awt.Label.CENTER);
			ivjErrorDialogText.setText("MessageText");
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjErrorDialogText;
}
/**
 * Return the Label1 property value.
 * @return java.awt.Label
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Label getLabel1() {
	if (ivjLabel1 == null) {
		try {
			ivjLabel1 = new java.awt.Label();
			ivjLabel1.setName("Label1");
			ivjLabel1.setFont(new java.awt.Font("dialog", 2, 24));
			ivjLabel1.setAlignment(java.awt.Label.CENTER);
			ivjLabel1.setText("jSyncManager Server Admin Tool v1.0");
			ivjLabel1.setForeground(java.awt.Color.red);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjLabel1;
}
/**
 * Return the Label2 property value.
 * @return java.awt.Label
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Label getLabel2() {
	if (ivjLabel2 == null) {
		try {
			ivjLabel2 = new java.awt.Label();
			ivjLabel2.setName("Label2");
			ivjLabel2.setAlignment(java.awt.Label.CENTER);
			ivjLabel2.setText("Written by Brad BARCLAY <yaztromo@idirect.com>");
			ivjLabel2.setForeground(java.awt.Color.blue);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjLabel2;
}
/**
 * Return the Label3 property value.
 * @return java.awt.Label
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Label getLabel3() {
	if (ivjLabel3 == null) {
		try {
			ivjLabel3 = new java.awt.Label();
			ivjLabel3.setName("Label3");
			ivjLabel3.setText("Server address:");
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjLabel3;
}
/**
 * Return the Label4 property value.
 * @return java.awt.Label
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Label getLabel4() {
	if (ivjLabel4 == null) {
		try {
			ivjLabel4 = new java.awt.Label();
			ivjLabel4.setName("Label4");
			ivjLabel4.setText("Administration Functions:");
			ivjLabel4.setForeground(java.awt.Color.blue);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjLabel4;
}
/**
 * Return the Label5 property value.
 * @return java.awt.Label
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Label getLabel5() {
	if (ivjLabel5 == null) {
		try {
			ivjLabel5 = new java.awt.Label();
			ivjLabel5.setName("Label5");
			ivjLabel5.setText("Password:");
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjLabel5;
}
/**
 * Return the Panel1 property value.
 * @return java.awt.Panel
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Panel getPanel1() {
	if (ivjPanel1 == null) {
		try {
			ivjPanel1 = new java.awt.Panel();
			ivjPanel1.setName("Panel1");
			ivjPanel1.setLayout(new java.awt.GridBagLayout());
			ivjPanel1.setBackground(java.awt.Color.lightGray);
			ivjPanel1.setEnabled(true);

			java.awt.GridBagConstraints constraintsLabel4 = new java.awt.GridBagConstraints();
			constraintsLabel4.gridx = 0; constraintsLabel4.gridy = 0;
			constraintsLabel4.fill = java.awt.GridBagConstraints.HORIZONTAL;
			constraintsLabel4.weightx = 1.0;
			constraintsLabel4.insets = new java.awt.Insets(4, 10, 4, 4);
			getPanel1().add(getLabel4(), constraintsLabel4);

			java.awt.GridBagConstraints constraintsStopServerButton = new java.awt.GridBagConstraints();
			constraintsStopServerButton.gridx = 0; constraintsStopServerButton.gridy = 1;
constraintsStopServerButton.gridheight = 2;
			constraintsStopServerButton.insets = new java.awt.Insets(4, 4, 4, 4);
			getPanel1().add(getStopServerButton(), constraintsStopServerButton);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjPanel1;
}
/**
 * Return the PasswordField property value.
 * @return java.awt.TextField
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.TextField getPasswordField() {
	if (ivjPasswordField == null) {
		try {
			ivjPasswordField = new java.awt.TextField();
			ivjPasswordField.setName("PasswordField");
			ivjPasswordField.setEchoChar('*');
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjPasswordField;
}
/**
 * Return the RemoteHostNameField property value.
 * @return java.awt.TextField
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.TextField getRemoteHostNameField() {
	if (ivjRemoteHostNameField == null) {
		try {
			ivjRemoteHostNameField = new java.awt.TextField();
			ivjRemoteHostNameField.setName("RemoteHostNameField");
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjRemoteHostNameField;
}
/**
 * Return the StopServerButton property value.
 * @return java.awt.Button
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Button getStopServerButton() {
	if (ivjStopServerButton == null) {
		try {
			ivjStopServerButton = new java.awt.Button();
			ivjStopServerButton.setName("StopServerButton");
			ivjStopServerButton.setBackground(java.awt.Color.red);
			ivjStopServerButton.setForeground(java.awt.Color.yellow);
			ivjStopServerButton.setLabel("Stop Server");
			ivjStopServerButton.setFont(new java.awt.Font("dialog", 1, 18));
			ivjStopServerButton.setEnabled(false);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	}
	return ivjStopServerButton;
}
/**
 * Called whenever the part throws an exception.
 * @param exception java.lang.Throwable
 */
private void handleException(java.lang.Throwable exception) {

	/* Uncomment the following lines to print uncaught exceptions to stdout */
	// System.out.println("--------- UNCAUGHT EXCEPTION ---------");
	// exception.printStackTrace(System.out);
}
/**
 * Initializes connections
 * @exception java.lang.Exception The exception description.
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void initConnections() throws java.lang.Exception {
	// user code begin {1}
	// user code end
	this.addWindowListener(ivjEventHandler);
	getConnectButton().addActionListener(ivjEventHandler);
	getButton1().addActionListener(ivjEventHandler);
	getStopServerButton().addActionListener(ivjEventHandler);
}
/**
 * Initialize the class.
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void initialize() {
	try {
		// user code begin {1}
		// user code end
		setName("ServerManager");
		setLayout(new java.awt.BorderLayout());
		setSize(484, 298);
		setTitle("jSyncManager Server Management Tool v1.0");
		add(getContentsPane(), "Center");
		initConnections();
	} catch (java.lang.Throwable ivjExc) {
		handleException(ivjExc);
	}
	// user code begin {2}
	// user code end
}
/**
 * Starts execution of the jSyncManager Server Manager.
 * @param args no arguments are required.
 */

public static void main(java.lang.String[] args) {
	if (System.getSecurityManager() == null) {
		System.setSecurityManager(new RMISecurityManager());
	}
	
	try {
		ServerManager aServerManager;
		aServerManager = new ServerManager();
		aServerManager.addWindowListener(new java.awt.event.WindowAdapter() {
			public void windowClosing(java.awt.event.WindowEvent e) {
				System.exit(0);
			};
		});
		aServerManager.setVisible(true);
	} catch (Throwable exception) {
		System.err.println("Exception occurred in main() of java.awt.Frame");
		exception.printStackTrace(System.out);
	}
}
/**
 * Stops the remote jSyncManager Server.
 */

public void stopServer() {
	if(rmiServer!=null) {
		try {
			if(!rmiServer.stopServer(getPasswordField().getText()).booleanValue()) {
				getErrorDialogText().setText("The specified password was rejected by the server.");
				getErrorDialog().setTitle("Invalid Password!");
				getErrorDialog().pack();
				getErrorDialog().show();
			} else {
				getErrorDialogText().setText("The server was successfully shut down.");
				getErrorDialog().setTitle("Server shutdown complete.");
				getErrorDialog().pack();
				getErrorDialog().show();

				getConnectButton().setLabel("Connect");
				getStopServerButton().setEnabled(false);
				connected=false;
				rmiServer=null;
			}
		} catch (RemoteException e) {
			getErrorDialogText().setText("An RMI Remote Exception occured.");
			getErrorDialog().setTitle("RMI Exception.");
			getErrorDialog().pack();
			getErrorDialog().show();
		}
	}
}
}
