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
// $Id: LogFrame.java,v 1.5 2003/06/18 05:32:16 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.util.ResourceBundle;

/**
  * A frame for displaying and handling the logging of status and debugging information.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: dingodave $ on $Date: 2003/06/18 05:32:16 $.
  * @version $Revision: 1.5 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class LogFrame extends java.awt.Frame implements java.awt.datatransfer.ClipboardOwner, java.awt.event.ActionListener, java.awt.event.WindowListener {
	private java.awt.Panel ivjContentsPane = null;
	private java.awt.TextArea ivjLogData = null;
	private static ResourceBundle resEnglish;
	private java.awt.MenuItem ivjClearLogMenuItem = null;
	private java.awt.MenuItem ivjCloseLogMenuItem = null;
	private java.awt.MenuItem ivjCopyLogMenuItem = null;
	private java.awt.MenuBar ivjLogFrameMenuBar = null;
	private java.awt.Menu ivjLogMenu = null;
	private java.awt.MenuItem ivjSaveLogMenuItem = null;
	private java.awt.FileDialog ivjFileDialog = null;
/**
 * Creates a new LogFrame object.
 * @param language the Language plug-in to use when displaying this dialog.
 */

/* WARNING: THIS METHOD WILL BE REGENERATED. */
public LogFrame(ResourceBundle language) {
	super();
	resEnglish=language;
	initialize();
}
/**
 * Method to handle events for the ActionListener interface.
 * @param e java.awt.event.ActionEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */

public void actionPerformed(java.awt.event.ActionEvent e) {
	// user code begin {1}
	// user code end
	if ((e.getSource() == getCloseLogMenuItem()) ) {
		connEtoM1(e);
	}
	if ((e.getSource() == getClearLogMenuItem()) ) {
		connEtoM2(e);
	}
	if ((e.getSource() == getCopyLogMenuItem()) ) {
		connEtoC2(e);
	}
	if ((e.getSource() == getSaveLogMenuItem()) ) {
		connEtoC3(e);
	}
	// user code begin {2}
	// user code end
}
/**
 * Appends the given string to the end of the log.
 * @param data the string to append to the end of the log.
 */

public void appendToLog(String data) {
	getLogData().append(data+"\n");
}
/**
 * connEtoC1:  (LogFrame.window.windowClosing(java.awt.event.WindowEvent) --> LogFrame.dispose()V)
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
 * connEtoC2:  (CopyLogMenuItem.action.actionPerformed(java.awt.event.ActionEvent) --> LogFrame.CopyLogToClipboard()V)
 * @param arg1 java.awt.event.ActionEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connEtoC2(java.awt.event.ActionEvent arg1) {
	try {
		// user code begin {1}
		// user code end
		this.CopyLogToClipboard();
		// user code begin {2}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * connEtoC3:  (SaveLogMenuItem.action.actionPerformed(java.awt.event.ActionEvent) --> LogFrame.saveLog()V)
 * @param arg1 java.awt.event.ActionEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connEtoC3(java.awt.event.ActionEvent arg1) {
	try {
		// user code begin {1}
		// user code end
		this.saveLog();
		// user code begin {2}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * connEtoM1:  (ClearBtn.action.actionPerformed(java.awt.event.ActionEvent) --> LogData.text)
 * @param arg1 java.awt.event.ActionEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connEtoM1(java.awt.event.ActionEvent arg1) {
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
 * connEtoM2:  (CloseBtn.action.actionPerformed(java.awt.event.ActionEvent) --> LogFrame.dispose()V)
 * @param arg1 java.awt.event.ActionEvent
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void connEtoM2(java.awt.event.ActionEvent arg1) {
	try {
		// user code begin {1}
		// user code end
		getLogData().setText(new java.lang.String());
		// user code begin {2}
		// user code end
	} catch (java.lang.Throwable ivjExc) {
		// user code begin {3}
		// user code end
		handleException(ivjExc);
	}
}
/**
 * Comment
 */
private void CopyLogToClipboard() {
	java.awt.datatransfer.Clipboard clip=java.awt.Toolkit.getDefaultToolkit().getSystemClipboard();
	java.awt.datatransfer.StringSelection text=new java.awt.datatransfer.StringSelection(getLogData().getText());
	clip.setContents(text, this);
	return;
}
/**
 * Disposes of the dialog.
 */

public void dispose() {
	setVisible(false);
}
/**
 * Return the ClearLogMenuItem property value.
 * @return java.awt.MenuItem
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.MenuItem getClearLogMenuItem() {
	if (ivjClearLogMenuItem == null) {
		try {
			ivjClearLogMenuItem = new java.awt.MenuItem();
			ivjClearLogMenuItem.setLabel(resEnglish.getString("log_clear_button"));
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjClearLogMenuItem;
}
/**
 * Return the CloseLogMenuItem property value.
 * @return java.awt.MenuItem
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.MenuItem getCloseLogMenuItem() {
	if (ivjCloseLogMenuItem == null) {
		try {
			ivjCloseLogMenuItem = new java.awt.MenuItem();
			ivjCloseLogMenuItem.setLabel(resEnglish.getString("log_close_button"));
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjCloseLogMenuItem;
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
			ivjContentsPane.setLayout(new java.awt.BorderLayout());
			getContentsPane().add(getLogData(), "Center");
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
 * Return the CopyLogMenuItem property value.
 * @return java.awt.MenuItem
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.MenuItem getCopyLogMenuItem() {
	if (ivjCopyLogMenuItem == null) {
		try {
			ivjCopyLogMenuItem = new java.awt.MenuItem();
			ivjCopyLogMenuItem.setLabel(resEnglish.getString("log_copy_menuitem"));
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjCopyLogMenuItem;
}
/**
 * Return the FileDialog1 property value.
 * @return java.awt.FileDialog
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.FileDialog getFileDialog() {
	if (ivjFileDialog == null) {
		try {
			ivjFileDialog = new java.awt.FileDialog(this);
			ivjFileDialog.setName("FileDialog");
			ivjFileDialog.setLayout(null);
			ivjFileDialog.setMode(java.awt.FileDialog.SAVE);
			ivjFileDialog.setTitle(resEnglish.getString("log_filedlg_title"));
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjFileDialog;
}
/**
 * Return the LogData property value.
 * @return java.awt.TextArea
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.TextArea getLogData() {
	if (ivjLogData == null) {
		try {
			ivjLogData = new java.awt.TextArea();
			ivjLogData.setName("LogData");
			ivjLogData.setEnabled(true);
			ivjLogData.setEditable(false);
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjLogData;
}
/**
 * Return the LogFrameMenuBar property value.
 * @return java.awt.MenuBar
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.MenuBar getLogFrameMenuBar() {
	if (ivjLogFrameMenuBar == null) {
		try {
			ivjLogFrameMenuBar = new java.awt.MenuBar();
			ivjLogFrameMenuBar.add(getLogMenu());
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjLogFrameMenuBar;
}
/**
 * Return the LogMenu property value.
 * @return java.awt.Menu
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.Menu getLogMenu() {
	if (ivjLogMenu == null) {
		try {
			ivjLogMenu = new java.awt.Menu();
			ivjLogMenu.setLabel(resEnglish.getString("LogMenuLabel"));
			ivjLogMenu.add(getSaveLogMenuItem());
			ivjLogMenu.add(getCopyLogMenuItem());
			ivjLogMenu.add(getClearLogMenuItem());
			ivjLogMenu.add(getCloseLogMenuItem());
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjLogMenu;
}
/**
 * Return the SaveLogMenuItem property value.
 * @return java.awt.MenuItem
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private java.awt.MenuItem getSaveLogMenuItem() {
	if (ivjSaveLogMenuItem == null) {
		try {
			ivjSaveLogMenuItem = new java.awt.MenuItem();
			ivjSaveLogMenuItem.setLabel(resEnglish.getString("log_save_menuitem"));
			// user code begin {1}
			// user code end
		} catch (java.lang.Throwable ivjExc) {
			// user code begin {2}
			// user code end
			handleException(ivjExc);
		}
	};
	return ivjSaveLogMenuItem;
}
/**
 * Called whenever the part throws an exception.
 * @param exception java.lang.Throwable
 */
private void handleException(Throwable exception) {

	/* Uncomment the following lines to print uncaught exceptions to stdout */
	// System.err.println("--------- UNCAUGHT EXCEPTION ---------");
	// exception.printStackTrace(System.err);
}
/**
 * Initializes connections
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void initConnections() {
	// user code begin {1}
	// user code end
	this.addWindowListener(this);
	getCloseLogMenuItem().addActionListener(this);
	getClearLogMenuItem().addActionListener(this);
	getCopyLogMenuItem().addActionListener(this);
	getSaveLogMenuItem().addActionListener(this);
}
/**
 * Initialize the class.
 */
/* WARNING: THIS METHOD WILL BE REGENERATED. */
private void initialize() {
	// user code begin {1}
	// user code end
	setName("LogFrame");
	setMenuBar(getLogFrameMenuBar());
	setLayout(new java.awt.BorderLayout());
	setSize(426, 240);
	setTitle(resEnglish.getString("log_title"));
	add(getContentsPane(), "Center");
	initConnections();
	// user code begin {2}
	// user code end
}
/**
 * This method is called when the LogFrame class loses ownership of the clipboard object.
 * @param clipboard the clipboard that is no longer owned.
 * @param contents the contents which this owner had placed on the clipboard.
 */
		
public void lostOwnership(java.awt.datatransfer.Clipboard clipboard, java.awt.datatransfer.Transferable contents) {
	// Do nothing
	return;
}
/**
 * Comment
 */
private void saveLog() {
	try {
		getFileDialog().setFile("jsyncmanager.log");
		getFileDialog().setVisible(true);
		String path=getFileDialog().getDirectory();
		String file=getFileDialog().getFile();
		String seperator=System.getProperty("file.separator");
		String saveAs=path+(path.endsWith(seperator)?"":seperator)+file;
		try {
			java.io.FileOutputStream fos=new java.io.FileOutputStream(saveAs);
			java.io.DataOutputStream dos=new java.io.DataOutputStream(fos);
			dos.writeBytes(getLogData().getText());
			dos.flush();
			dos.close();
			fos.flush();
			fos.close();
			return;
		} catch (java.io.IOException e) {
			// Write the exception to the log
			appendToLog("*** Error writing log: "+e.toString());
		}		
	} catch (Exception e1) {
		// do nothing -- user selected to cancel.
		appendToLog("*** Save log encountered exception: "+e1.toString());
	}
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
