// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: JSyncManagerFrame.java,v 1.4 2003/01/13 06:04:58 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Transport.*;
import org.jSyncManager.Transport.*;
import org.jSyncManager.API.Conduit.AbstractConduit;
import org.jSyncManager.Conduit.DefaultConduit;
import org.jSyncManager.API.Threads.*;
import org.jSyncManager.Client.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.lang.reflect.Constructor;
import java.util.*;
import javax.swing.*;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.API.Conduit.ConduitHandler;

/** The JSyncManager class.
  * This class provides a GUI for end-user synchronization, and for managing jConduits.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/01/13 06:04:58 $.
  * @version $Revision: 1.4 $
  */

public final class JSyncManagerFrame extends Frame implements ActionListener, ItemListener, WindowListener, SynchronizerListener {
	private DBSetSelectDialog dbsd=null;
	private DBSetSelectDialog dbsd2=null;
	private MenuBar ivjGetUserInfoMenuBar;
	private ComSelectDialog ivjcommSelectDlg;
	private TextField ivjlastGoodSyncField;
	private TextField ivjlastSyncField;
	private Button ivjokButton;
	private TextField ivjuserIDField;
	private Dialog ivjuserInfoDlg;
	private TextField ivjuserNameField;
	private CheckboxMenuItem ivjdisablePopups;
	private CheckboxMenuItem ivjUseSyncFrame;
	private Menu ivjMenu3;
	private MenuItem ivjMenuSeparator1;
	private CheckboxMenuItem ivjautoHidePopups;
	private ResourceBundle resEnglishStrings = (ResourceBundle)ResourceBundle.getBundle("org.jSyncManager.Client.LegacyClient.Resources.Text.JSyncManLegacyClientResources");
	private RegistrationData registry;
	private SyncWindow ivjSyncWindow;
	private SyncFrame ivjSyncFrame;
	private SLPTransportInterface transport;
	private Menu ivjConduitsMenu;
	private Menu ivjBackupMenu;
	private CheckboxMenuItem ivjBackupMenuItem;
	private CheckboxMenuItem ivjRestoreMenuItem;
	private Label ivjAuthorLabel;
	private Menu ivjInfoMenu;
	private Label ivjLastGoodSyncLabel;
	private Label ivjLastSyncLabel;
	private Panel ivjMainPanel;
	private Label ivjMainTitleLabel;
	private MenuItem ivjQuitMenuItem;
	private MenuItem ivjSerialPortSelectionMenuItem;
	private Menu ivjSetupMenu;
	private Panel ivjUserContentsPanel;
	private Label ivjUserIDLabel;
	private MenuItem ivjUserInfoMenuItem;
	private Label ivjUserNameLabel;
	private Label ivjVersionLabel;
	private Vector conduitMenuItems = new Vector();
	private CheckboxMenuItem ivjTimeSyncMenuItem;
	private MenuItem ivjInstallConduitMenuItem;
	private MenuItem ivjInstallLanguageMenuItem;
	private MenuItem ivjMenuSeparator2;
	private MenuItem ivjRemoveConduitMenuItem;
	private AddConduitDialog ivjAddConduit;
	private RemoveConduitDialog ivjRemoveConduit;
	private MessageDialog messageDlg=new MessageDialog(this, resEnglishStrings);
	private MenuItem ivjExtractDatabasesMenuItem;
	private FileDialog fileDlg;
	private String userPath;
	private String restoreName;
	private SecurityDialog securityDlg;
	private MenuItem securityDialogMenuItem;
	private LogFrame log;
	private MenuItem logFrameMenuItem;
	private StringBuffer palmSyncLogBuffer = null;

	private Synchronizer sync;
	private Thread syncThread;

	class LogStream extends OutputStream {
		StringBuffer in;	// Input buffer
		boolean type=false;
		public LogStream(boolean streamtype) {
			type=streamtype;
			in=new StringBuffer();
		}
		
		public void write(int b) throws IOException {
			if(b!=(int)'\n' && b!=(int)'\r') in.append((char)b);
			else {
				try {
					if(in.charAt(0)=='\n' || in.charAt(0)=='\r') return;
				} catch (Throwable t) {
					return;
				}
				if(type) setStatus(in.toString());
				else postToLog(in.toString());
				in=new StringBuffer();
			}
		}
	}

	private PrintWriter statusStream=new PrintWriter(new LogStream(true));
	private PrintWriter logStream=new PrintWriter(new LogStream(false));
	private boolean exitAfterError=false;
	private SyncPanel syncPanel=null;
	private boolean exitFlag=false;
	private boolean switchSyncPanelType=false;
	private MenuItem ivjDBInfoMenuItem=null;
	private DatabaseViewer ivjdbViewer=null;
	private boolean dbViewerEnabled=false;
/** Creates and initializes a new jSyncManager Frame.
  */

public JSyncManagerFrame() {
	if(System.getProperty("jsyncman.enabledbviewer")!=null && System.getProperty("jsyncman.enabledbviewer").toLowerCase().equals("true")) dbViewerEnabled=true;
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getSerialPortSelectionMenuItem()) {
		connEtoM2(actionevent);
		return;
	}

	if(actionevent.getSource() == getQuitMenuItem()) {
		connEtoM3(actionevent);
		return;
	}

	if(actionevent.getSource() == getDBInfoMenuItem()) {
		connEtoM4(actionevent);
		return;
	}
	
	if(actionevent.getSource() == getUserInfoMenuItem()) {
		connEtoM5(actionevent);
		return;
	}

	if(actionevent.getSource() == getokButton()) {
		connEtoM7(actionevent);
		return;
	}
	
	if(actionevent.getSource() == getautoHidePopups()) {
		connEtoM1(actionevent);
		return;
	}
	
	if(actionevent.getSource() == getInstallConduitMenuItem()) {
		connEtoM10(actionevent);
		return;
	}
	
	if(actionevent.getSource() == getRemoveConduitMenuItem()) {
		connEtoM11(actionevent);
		return;
	}
	
	if(actionevent.getSource() == getExtractDatabasesMenuItem()) {
		if(dbsd==null) dbsd=new DBSetSelectDialog(this);
		dbsd.setLabelRes("dbLoader_Expand");
		dbsd.showMe();
		return;
	}

	if(actionevent.getSource() == getLogFrameMenuItem()) {
		log.setVisible(true);
		return;
	}
		
	if(actionevent.getSource() == getSecurityDialogMenuItem()) {
		getSecurityDlg().setVisible(true);
		return;
	}

	if(actionevent.getSource() == messageDlg.getOkButton()) {
		connEtoM13(actionevent);
		return;
	}
	
	if(dbsd!=null && actionevent.getSource() == dbsd.getDlgOkButton()) {
		File temp=dbsd.getDBSet();
		dbsd.dispose();
		dbsd=null;
		if(temp==null) return;
		expandDBSet(temp);
		return;
	}
	
	if(dbsd2!=null && actionevent.getSource() == dbsd2.getDlgOkButton()) {
		File temp=dbsd2.getDBSet();
		dbsd2.dispose();
		dbsd2=null;
		if(temp==null) return;
		restorePalm(temp);
		return;
	}
	
	if(actionevent.getSource() == messageDlg.getOkButton()) {
		System.exit(1);
		return;
	} else {
		handleConduitMenuSelection(actionevent);
		return;
	}
}
void addConduit(AbstractConduit conduit) {
	registry.registerConduit(conduit);

	if(conduit.getConfigurationPanel()!=null) {
		MenuItem menuitem = new MenuItem(conduit.getConduitName());
		conduitMenuItems.addElement(menuitem);
		menuitem.addActionListener(this);
		menuitem.setActionCommand(conduit.getConduitName());
		getConduitsMenu().add(menuitem);
	}
}
/**
 * This method was created in VisualAge.
 * @param text java.lang.String
 */
void appendToPalmSyncLog(String text) {
	if (palmSyncLogBuffer==null) palmSyncLogBuffer=new StringBuffer();
	palmSyncLogBuffer.append(text);
	palmSyncLogBuffer.append("\n");
}
private void connEtoC1(WindowEvent windowevent) {
	try {
		dispose();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM1(ActionEvent actionevent) {
	try {
		getSyncWindow().setHideEnabled(getautoHidePopups().isEnabled());
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM10(ActionEvent actionevent) {
	try {
		getAddConduit().show();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM11(ActionEvent actionevent) {
	try {
		getRemoveConduit().showMe();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}

/**
 * Insert the method's description here.
 * Creation date: (13/05/00 2:39:25 AM)
 * @param actionevent java.awt.event.ActionEvent
 */

private void connEtoM13(ActionEvent actionevent) {
	messageDlg.setVisible(false);
	if(exitAfterError) System.exit(1);
}
private void connEtoM2(ActionEvent actionevent) {
	getcommSelectDlg().show();
   transport=getcommSelectDlg().getSelectedTransport();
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
		getdbViewer().show();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM5(ActionEvent actionevent) {
	try {
		getuserInfoDlg().show();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
} 
private void connEtoM6(WindowEvent windowevent) {
	try {
		getuserInfoDlg().dispose();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM7(ActionEvent actionevent) {
	try {
		getuserInfoDlg().dispose();
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private void connEtoM8(ItemEvent itemevent) {
	if(!getRestoreMenuItem().getState()) return;
	getRestoreMenuItem().setState(false);
	if(dbsd2==null) dbsd2=new DBSetSelectDialog(this);
	dbsd2.showMe();
}
private void connEtoM9(ItemEvent itemevent) {
	try {
		getRestoreMenuItem().setState(false);
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
/**
 * This method was created in VisualAge.
 */
private void displayTransportError() {
	messageDlg.getOkButton().addActionListener(this);
	messageDlg.show(	"Missing COMM API",
						"*** No Serial Port Handler Found!!!",
						"In order to function, the jSyncManager application requires that the\n"+
						"Sun Java Communications API is installed.\n\n"+
						"For more information on serial port handlers, and links for downloading,\n"+
						"please visit the jSyncManager homepage at:\n\n"+
						"                  http://warp.idirect.com/\n\n"+
						"Press \"Ok\" to exit.");
	exitAfterError=true;
}
/**
 * Disposes of the jSyncManager frame, and exits the application.
 * This method will save all preferences and jConduits prior to exiting.
 */

public void dispose() {
	if(exitFlag) return;
	try {
		exitFlag=true;
		registry.setDisablePopups(getdisablePopups().getState());
		registry.setManualHide(getautoHidePopups().getState());
		registry.setSyncTimeOption(getTimeSyncMenuItem().getState());
		registry.setFrameFlag(getUseSyncFrameMenuItem().getState());

		registry.setWindowPosition(getBounds());
		registry.setAllowedIDs(getSecurityDlg().getIDList());
		registry.setSecurityEnabled(getSecurityDlg().isSecurityEnabled());
      registry.setTransport(transport);

		registry.saveSettings();
	} catch(Exception exception) {
		//System.out.println("*** Error saving preferences: " + exception.toString());
	}

	sync.stopSync();
	syncThread.interrupt();

	super.dispose();	
	System.exit(0);
}
/**
 * Method called by the Synchronizer class to handle end-of-sync.
 * @see org.jSyncManager.API.Threads.SynchronizerListener
 */

public void endOfSync(Synchronizer s) {
	getSyncPanel().setDoneEnabled(true);

	synchronized(this) {
		try {
			wait(2500L);
			getSyncPanel().setConnectingEnabled(false);
			getSyncPanel().setSynchronizingEnabled(false);
			getSyncPanel().setDoneEnabled(false);
			wait(2000L);
		} catch(InterruptedException ex2) {}
	}
			
	if(!getautoHidePopups().getState()) {
		if(!getUseSyncFrameMenuItem().getState()) getSyncWindow().setVisible(false);
		else getSyncFrame().setVisible(false);
		getSyncPanel().invalidate();
	}

	if(getConduitMenuItems().size() > 0) getConduitsMenu().setEnabled(true);
	getUserInfoMenuItem().setEnabled(true);
	getConduitsMenu().setEnabled(true);
	getOptionsMenu().setEnabled(true);
	getBackupMenuItem().setState(false);
	getRestoreMenuItem().setState(false);
	if (dbViewerEnabled) getDBInfoMenuItem().setEnabled(true);
}
private void expandDBSet(File file) {
	DLPDatabaseSet dlpdatabaseset = null;
	if(file==null) return;
	String s=file.getAbsolutePath();
	
	if(!file.exists() || file.isFile()) {
		postToLog("Specified location for database set to extract is invalid.");
		return;
	}
	
	try {
		dlpdatabaseset = new DLPDatabaseSet(s);
	} catch(Exception exception) {
		postToLog("Error while opening database set: " + exception.toString());
		return;
	}

	for(int i = 0; i < dlpdatabaseset.databaseCount(); i++) {
		postToLog("Extracting database: " + dlpdatabaseset.getDatabase(i).getDatabaseInfo().getName());
		dlpdatabaseset.getDatabase(i).exportDatabase(s + System.getProperty("file.separator") + "Extracted");
	}
}
private AddConduitDialog getAddConduit() {
	if(ivjAddConduit == null) {
		try {
			ivjAddConduit = new AddConduitDialog(this, messageDlg, resEnglishStrings);
			ivjAddConduit.setName("AddConduit");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjAddConduit;
}
private Label getAuthorLabel() {
	if(ivjAuthorLabel == null) {
		try {
			ivjAuthorLabel = new Label();
			ivjAuthorLabel.setName("AuthorLabel");
			ivjAuthorLabel.setAlignment(1);
			ivjAuthorLabel.setText(resEnglishStrings.getString("jhsAuthorString") + Synchronizer.author);
			ivjAuthorLabel.setForeground(Color.blue);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjAuthorLabel;
}
private CheckboxMenuItem getautoHidePopups() {
	if(ivjautoHidePopups == null) {
		try {
			ivjautoHidePopups = new CheckboxMenuItem();
			ivjautoHidePopups.setLabel(resEnglishStrings.getString("manualHideMenuItemString"));
			ivjautoHidePopups.setState(false);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjautoHidePopups;
}
private Menu getBackupMenu() {
	if(ivjBackupMenu == null) {
		try {
			ivjBackupMenu = new Menu();
			ivjBackupMenu.setLabel(resEnglishStrings.getString("backupMenu"));
			ivjBackupMenu.add(getBackupMenuItem());
			ivjBackupMenu.add(getRestoreMenuItem());
			ivjBackupMenu.add(getMenuSeparator1());
			ivjBackupMenu.add(getExtractDatabasesMenuItem());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjBackupMenu;
}
private CheckboxMenuItem getBackupMenuItem() {
	if(ivjBackupMenuItem == null) {
		try {
			ivjBackupMenuItem = new CheckboxMenuItem();
			ivjBackupMenuItem.setLabel(resEnglishStrings.getString("backupMenuItem"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjBackupMenuItem;
}
private ComSelectDialog getcommSelectDlg() {
   if(ivjcommSelectDlg == null) {
   try {
      ivjcommSelectDlg = new ComSelectDialog(this);
   } /* endtry */
   catch (Exception e) {
      System.out.println(e.toString());
      System.exit(7);
   } /* endcatch */
      ivjcommSelectDlg.setModal(true);
      ivjcommSelectDlg.setName("commSelectDlg");
	}
   return ivjcommSelectDlg;
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 3:14:42 AM)
 * @return java.util.Vector
 */

private Vector getConduitMenuItems() {
	return conduitMenuItems;
}
/**
 * Grabs a vector containing the jConduits to sync with.
 * @see org.jSyncManager.API.Threads.SynchronizerListener
 * @return a vector containing the jConduits to sync with.
 */

public java.util.Vector getConduits(Synchronizer s) {
	return registry.getConduits();
}
private Menu getConduitsMenu() {
	if(ivjConduitsMenu == null) {
		try {
			ivjConduitsMenu = new Menu();
			ivjConduitsMenu.setEnabled(true);
			ivjConduitsMenu.setLabel(resEnglishStrings.getString("conduitsMenu"));
			ivjConduitsMenu.add(getInstallConduitMenuItem());
			ivjConduitsMenu.add(getRemoveConduitMenuItem());
			ivjConduitsMenu.add(getMenuSeparator2());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjConduitsMenu;
}
private MenuItem getDBInfoMenuItem() {
	if(ivjDBInfoMenuItem == null) {
		try {
			ivjDBInfoMenuItem = new MenuItem();
			ivjDBInfoMenuItem.setEnabled(false);
			ivjDBInfoMenuItem.setLabel(resEnglishStrings.getString("dbInfoMenuItem"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjDBInfoMenuItem;
}
private DatabaseViewer getdbViewer() {
	if(ivjdbViewer == null) {
		try {
			ivjdbViewer = new DatabaseViewer(this, resEnglishStrings);
			ivjdbViewer.setName("dbViewer");
			ivjdbViewer.setModal(true);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjdbViewer;
}
/**
 * Returns a handle to this implementations Default jConduit.
 * @see org.jSyncManager.API.Threads.SynchronizerListener
 * @return the Default jConduit to be used.
 */

public DefaultConduit getDefaultConduit(Synchronizer s) {
	return registry.getDefaultConduit();
}
private CheckboxMenuItem getdisablePopups() {
	if(ivjdisablePopups == null) {
		try {
			ivjdisablePopups = new CheckboxMenuItem();
			ivjdisablePopups.setLabel(resEnglishStrings.getString("disablePopupsMenuItemString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjdisablePopups;
}
private MenuItem getExtractDatabasesMenuItem() {
	if(ivjExtractDatabasesMenuItem == null) {
		try {
			ivjExtractDatabasesMenuItem = new MenuItem();
			ivjExtractDatabasesMenuItem.setLabel(resEnglishStrings.getString("extractDBs"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjExtractDatabasesMenuItem;
}
private FileDialog getFileDialog() {
	if(fileDlg == null) {
		try {
			fileDlg = new FileDialog(this);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return fileDlg;
}
private MenuBar getGetUserInfoMenuBar() {
	if(ivjGetUserInfoMenuBar == null) {
		try {
			ivjGetUserInfoMenuBar = new MenuBar();
			ivjGetUserInfoMenuBar.add(getSetupMenu());
			ivjGetUserInfoMenuBar.add(getInfoMenu());
			ivjGetUserInfoMenuBar.add(getBackupMenu());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjGetUserInfoMenuBar;
}
private Menu getInfoMenu() {
	if(ivjInfoMenu == null) {
		try {
			ivjInfoMenu = new Menu();
			ivjInfoMenu.setLabel(resEnglishStrings.getString("infoMenuString"));
			ivjInfoMenu.add(getUserInfoMenuItem());
			if(dbViewerEnabled) ivjInfoMenu.add(getDBInfoMenuItem());
			ivjInfoMenu.add(getConduitsMenu());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjInfoMenu;
}
private MenuItem getInstallConduitMenuItem() {
	if(ivjInstallConduitMenuItem == null) {
		try {
			ivjInstallConduitMenuItem = new MenuItem();
			ivjInstallConduitMenuItem.setLabel(resEnglishStrings.getString("installConduit"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjInstallConduitMenuItem;
}

/**
 * Returns a handle to the current language resource bundle.
 * @return a handle to the current language resource bundle.
 */

public ResourceBundle getLanguageBundle() {
	return resEnglishStrings;
}

private TextField getlastGoodSyncField() {
	if(ivjlastGoodSyncField == null) {
		try {
			ivjlastGoodSyncField = new TextField();
			ivjlastGoodSyncField.setName("lastGoodSyncField");
			ivjlastGoodSyncField.setEditable(false);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjlastGoodSyncField;
}
private Label getLastGoodSyncLabel() {
	if(ivjLastGoodSyncLabel == null) {
		try {
			ivjLastGoodSyncLabel = new Label();
			ivjLastGoodSyncLabel.setName("LastGoodSyncLabel");
			ivjLastGoodSyncLabel.setText(resEnglishStrings.getString("uinfoLastGoodSyncString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjLastGoodSyncLabel;
}
private TextField getlastSyncField() {
	if(ivjlastSyncField == null) {
		try {
			ivjlastSyncField = new TextField();
			ivjlastSyncField.setName("lastSyncField");
			ivjlastSyncField.setText(resEnglishStrings.getString("uinfoPressHSMsgString"));
			ivjlastSyncField.setEditable(false);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjlastSyncField;
}
private Label getLastSyncLabel() {
	if(ivjLastSyncLabel == null) {
		try {
			ivjLastSyncLabel = new Label();
			ivjLastSyncLabel.setName("LastSyncLabel");
			ivjLastSyncLabel.setText(resEnglishStrings.getString("uinfoLastSyncString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjLastSyncLabel;
}
private MenuItem getLogFrameMenuItem() {
	if(logFrameMenuItem == null) {
		try {
			logFrameMenuItem = new MenuItem();
			logFrameMenuItem.setLabel(resEnglishStrings.getString("logMenuItem"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return logFrameMenuItem;
}
private Panel getMainPanel() {
	GridBagConstraints gridbagconstraints = new GridBagConstraints();
	GridBagConstraints gridbagconstraints1 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints2 = new GridBagConstraints();
	if(ivjMainPanel == null) {
		try {
			ivjMainPanel = new Panel();
			ivjMainPanel.setName("MainPanel");
			ivjMainPanel.setLayout(new GridBagLayout());
			gridbagconstraints.gridx = 0;
			gridbagconstraints.gridy = 0;
			gridbagconstraints.gridwidth = 1;
			gridbagconstraints.gridheight = 1;
			gridbagconstraints.anchor = 10;
			gridbagconstraints.weightx = 0.0D;
			gridbagconstraints.weighty = 0.0D;
			getMainPanel().add(getMainTitleLabel(), gridbagconstraints);
			gridbagconstraints1.gridx = 0;
			gridbagconstraints1.gridy = 1;
			gridbagconstraints1.gridwidth = 1;
			gridbagconstraints1.gridheight = 1;
			gridbagconstraints1.anchor = 10;
			gridbagconstraints1.weightx = 0.0D;
			gridbagconstraints1.weighty = 0.0D;
			getMainPanel().add(getVersionLabel(), gridbagconstraints1);
			gridbagconstraints2.gridx = 0;
			gridbagconstraints2.gridy = 2;
			gridbagconstraints2.gridwidth = 1;
			gridbagconstraints2.gridheight = 1;
			gridbagconstraints2.anchor = 10;
			gridbagconstraints2.weightx = 0.0D;
			gridbagconstraints2.weighty = 0.0D;
			getMainPanel().add(getAuthorLabel(), gridbagconstraints2);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjMainPanel;
}
private Label getMainTitleLabel() {
	if(ivjMainTitleLabel == null) {
		try {
			ivjMainTitleLabel = new Label();
			ivjMainTitleLabel.setName("MainTitleLabel");
			ivjMainTitleLabel.setFont(new Font("serif", 2, 36));
			ivjMainTitleLabel.setAlignment(1);
			ivjMainTitleLabel.setText(resEnglishStrings.getString("jHotSyncTitle"));
			ivjMainTitleLabel.setForeground(Color.red);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjMainTitleLabel;
}
private MenuItem getMenuSeparator1() {
	if(ivjMenuSeparator1 == null) {
		try {
			ivjMenuSeparator1 = new MenuItem();
			ivjMenuSeparator1.setLabel("-");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjMenuSeparator1;
}
private MenuItem getMenuSeparator2() {
	if(ivjMenuSeparator2 == null) {
		try {
			ivjMenuSeparator2 = new MenuItem();
			ivjMenuSeparator2.setLabel("-");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjMenuSeparator2;
}
/**
 * Queries the new user for their user information.
 * @return a new User Info object.
 */

public DLPUserInfo getNewUserInfo(Synchronizer s) {
	DLPUserInfo userInfo;
	UserNameEntryDialog usernameentrydialog = getUserNameEntryDialog();
	usernameentrydialog.show();
	int j = (int)(Math.random() * 10000D);
	userInfo = new DLPUserInfo(j, 1123, 1597, usernameentrydialog.getUserName());
	getuserNameField().setText(userInfo.getUserName());
	getuserIDField().setText("" + userInfo.getUserID());
	getlastSyncField().setText("none");
	getlastGoodSyncField().setText("none");
	return userInfo;
}
private Button getokButton() {
	if(ivjokButton == null) {
		try {
			ivjokButton = new Button();
			ivjokButton.setName("okButton");
			ivjokButton.setLabel(resEnglishStrings.getString("uinfoButtonString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjokButton;
}
private Menu getOptionsMenu() {
	if(ivjMenu3 == null) {
		try {
			ivjMenu3 = new Menu();
			ivjMenu3.setLabel(resEnglishStrings.getString("optionsMenuItemString"));
			ivjMenu3.add(getdisablePopups());
			ivjMenu3.add(getautoHidePopups());
			ivjMenu3.add(getUseSyncFrameMenuItem());
			ivjMenu3.add(getTimeSyncMenuItem());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjMenu3;
}
/**
 * This method was created in VisualAge.
 * @return boolean
 */
boolean getPopupState() {
	return getdisablePopups().getState();
}
private MenuItem getQuitMenuItem() {
	if(ivjQuitMenuItem == null) {
		try {
			ivjQuitMenuItem = new MenuItem();
			ivjQuitMenuItem.setLabel(resEnglishStrings.getString("quitMenuItemString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjQuitMenuItem;
}
private RemoveConduitDialog getRemoveConduit() {
	if(ivjRemoveConduit == null) {
		try {
			ivjRemoveConduit = new RemoveConduitDialog(this, messageDlg, resEnglishStrings);
			ivjRemoveConduit.setName("RemoveConduit");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	ivjRemoveConduit.setConduitVector(registry.getConduits());
	return ivjRemoveConduit;
}
private MenuItem getRemoveConduitMenuItem() {
	if(ivjRemoveConduitMenuItem == null) {
		try {
			ivjRemoveConduitMenuItem = new MenuItem();
			ivjRemoveConduitMenuItem.setLabel(resEnglishStrings.getString("removeConduit"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjRemoveConduitMenuItem;
}
private CheckboxMenuItem getRestoreMenuItem() {
	if(ivjRestoreMenuItem == null) {
		try {
			ivjRestoreMenuItem = new CheckboxMenuItem();
			ivjRestoreMenuItem.setLabel(resEnglishStrings.getString("restoreMenuItem"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjRestoreMenuItem;
}
private MenuItem getSecurityDialogMenuItem() {
	if(securityDialogMenuItem == null) {
		try {
			securityDialogMenuItem = new MenuItem();
			securityDialogMenuItem.setLabel(resEnglishStrings.getString("securityMenuItem"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return securityDialogMenuItem;
}
private SecurityDialog getSecurityDlg() {
	if(securityDlg == null) {
		try {
			securityDlg = new SecurityDialog(this, resEnglishStrings);
			securityDlg.setManager(this);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return securityDlg;
}
private MenuItem getSerialPortSelectionMenuItem() {
	if(ivjSerialPortSelectionMenuItem == null) {
 		try {
			ivjSerialPortSelectionMenuItem = new MenuItem();
			ivjSerialPortSelectionMenuItem.setLabel(resEnglishStrings.getString("serialPortMenuItemString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjSerialPortSelectionMenuItem;
}
private Menu getSetupMenu() {
	if(ivjSetupMenu == null) {
		try {
			ivjSetupMenu = new Menu();
			ivjSetupMenu.setLabel(resEnglishStrings.getString("setupMenu"));
			ivjSetupMenu.add(getSerialPortSelectionMenuItem());
			ivjSetupMenu.add(getSecurityDialogMenuItem());
			ivjSetupMenu.add(getLogFrameMenuItem());
			ivjSetupMenu.add(getOptionsMenu());
			ivjSetupMenu.add(getMenuSeparator1());
			ivjSetupMenu.add(getQuitMenuItem());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjSetupMenu;
}
private SyncFrame getSyncFrame() {
	if(ivjSyncFrame == null) {
		try {
			ivjSyncFrame = new SyncFrame(this, getSyncPanel());
			ivjSyncFrame.setName("SyncFrame");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjSyncFrame;
}
private SyncPanel getSyncPanel() {
	if(syncPanel == null) {
		try {
			syncPanel = new SyncPanel();
			syncPanel.setName("SyncPanel");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return syncPanel;
}
/**
 * Returns the selected synchronization type.
 * @return Synchronizer.BACKUP_SYNC, Synchronizer.RESTORE_SYNC, or Synchronizer.NORMAL_SYNC.
 */

public int getSyncType(Synchronizer s) {
	if(getBackupMenuItem().getState()) return Synchronizer.BACKUP_SYNC;
	else if(getRestoreMenuItem().getState()) return Synchronizer.RESTORE_SYNC;
	else return Synchronizer.NORMAL_SYNC;
}
private SyncWindow getSyncWindow() {
	if(ivjSyncWindow == null) {
		try {
			ivjSyncWindow = new SyncWindow(this, getSyncPanel());
			ivjSyncWindow.setName("SyncWindow");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjSyncWindow;
}
private CheckboxMenuItem getTimeSyncMenuItem() {
	if(ivjTimeSyncMenuItem == null) {
		try {
			ivjTimeSyncMenuItem = new CheckboxMenuItem();
			ivjTimeSyncMenuItem.setLabel(resEnglishStrings.getString("timeSyncMenuItem"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjTimeSyncMenuItem;
}
private Panel getUserContentsPanel() {
	GridBagConstraints gridbagconstraints = new GridBagConstraints();
	GridBagConstraints gridbagconstraints1 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints2 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints3 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints4 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints5 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints6 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints7 = new GridBagConstraints();

	if(ivjUserContentsPanel == null) {
		try {
			ivjUserContentsPanel = new Panel();
			ivjUserContentsPanel.setName("UserContentsPanel");
			ivjUserContentsPanel.setLayout(new GridBagLayout());
			ivjUserContentsPanel.setBackground(Color.lightGray);
			ivjUserContentsPanel.setVisible(true);
			gridbagconstraints.gridx = 0;
			gridbagconstraints.gridy = 0;
			gridbagconstraints.gridwidth = 1;
			gridbagconstraints.gridheight = 1;
			gridbagconstraints.fill = 2;
			gridbagconstraints.anchor = 10;
			gridbagconstraints.weightx = 0.10000000000000001D;
			gridbagconstraints.weighty = 0.0D;
			gridbagconstraints.insets = new Insets(0, 10, 0, 0);
			getUserContentsPanel().add(getUserNameLabel(), gridbagconstraints);
			gridbagconstraints1.gridx = 1;
			gridbagconstraints1.gridy = 0;
			gridbagconstraints1.gridwidth = 1;
			gridbagconstraints1.gridheight = 1;
			gridbagconstraints1.fill = 2;
			gridbagconstraints1.anchor = 10;
			gridbagconstraints1.weightx = 0.45000000000000001D;
			gridbagconstraints1.weighty = 0.0D;
			getUserContentsPanel().add(getuserNameField(), gridbagconstraints1);
			gridbagconstraints2.gridx = 2;
			gridbagconstraints2.gridy = 0;
			gridbagconstraints2.gridwidth = 1;
			gridbagconstraints2.gridheight = 1;
			gridbagconstraints2.fill = 2;
			gridbagconstraints2.anchor = 10;
			gridbagconstraints2.weightx = 0.080000000000000002D;
			gridbagconstraints2.weighty = 0.0D;
			gridbagconstraints2.insets = new Insets(0, 10, 0, 0);
			getUserContentsPanel().add(getUserIDLabel(), gridbagconstraints2);
			gridbagconstraints3.gridx = 3;
			gridbagconstraints3.gridy = 0;
			gridbagconstraints3.gridwidth = 1;
			gridbagconstraints3.gridheight = 1;
			gridbagconstraints3.fill = 2;
			gridbagconstraints3.anchor = 10;
			gridbagconstraints3.weightx = 0.10000000000000001D;
			gridbagconstraints3.weighty = 0.0D;
			getUserContentsPanel().add(getuserIDField(), gridbagconstraints3);
			gridbagconstraints4.gridx = 0;
			gridbagconstraints4.gridy = 1;
			gridbagconstraints4.gridwidth = 1;
			gridbagconstraints4.gridheight = 1;
			gridbagconstraints4.fill = 2;
			gridbagconstraints4.anchor = 10;
			gridbagconstraints4.weightx = 0.0D;
			gridbagconstraints4.weighty = 0.0D;
			gridbagconstraints4.insets = new Insets(0, 10, 0, 0);
			getUserContentsPanel().add(getLastSyncLabel(), gridbagconstraints4);
			gridbagconstraints5.gridx = 1;
			gridbagconstraints5.gridy = 1;
			gridbagconstraints5.gridwidth = 3;
			gridbagconstraints5.gridheight = 1;
			gridbagconstraints5.fill = 2;
			gridbagconstraints5.anchor = 10;
			gridbagconstraints5.weightx = 0.0D;
			gridbagconstraints5.weighty = 0.0D;
			getUserContentsPanel().add(getlastSyncField(), gridbagconstraints5);
			gridbagconstraints6.gridx = 0;
			gridbagconstraints6.gridy = 2;
			gridbagconstraints6.gridwidth = 1;
			gridbagconstraints6.gridheight = 1;
			gridbagconstraints6.fill = 2;
			gridbagconstraints6.anchor = 10;
			gridbagconstraints6.weightx = 0.0D;
			gridbagconstraints6.weighty = 0.0D;
			gridbagconstraints6.insets = new Insets(0, 10, 0, 0);
			getUserContentsPanel().add(getLastGoodSyncLabel(), gridbagconstraints6);
			gridbagconstraints7.gridx = 1;
			gridbagconstraints7.gridy = 2;
			gridbagconstraints7.gridwidth = 3;
			gridbagconstraints7.gridheight = 1;
			gridbagconstraints7.fill = 2;
			gridbagconstraints7.anchor = 10;
			gridbagconstraints7.weightx = 0.0D;
			gridbagconstraints7.weighty = 0.0D;
			getUserContentsPanel().add(getlastGoodSyncField(), gridbagconstraints7);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjUserContentsPanel;
}
private TextField getuserIDField() {
	if(ivjuserIDField == null) {
		try {
			ivjuserIDField = new TextField();
			ivjuserIDField.setName("userIDField");
			ivjuserIDField.setEditable(false);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjuserIDField;
}
private Label getUserIDLabel() {
	if(ivjUserIDLabel == null) {
 		try	{
			ivjUserIDLabel = new Label();
			ivjUserIDLabel.setName("UserIDLabel");
			ivjUserIDLabel.setText(resEnglishStrings.getString("uinfoIDNumString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjUserIDLabel;
}
int getUserIDNumber() {
	try {
		return Integer.parseInt(getuserIDField().getText());
	} catch (Exception e) {
		return 0;
	}
}
private Dialog getuserInfoDlg() {
	if(ivjuserInfoDlg == null) {
		try {
			ivjuserInfoDlg = new Dialog(this);
			ivjuserInfoDlg.setName("userInfoDlg");
			ivjuserInfoDlg.setLayout(new BorderLayout());
			ivjuserInfoDlg.setBounds(398, 289, 376, 147);
			ivjuserInfoDlg.setTitle(resEnglishStrings.getString("userInfoDlgString"));
			getuserInfoDlg().add(getokButton(), "South");
			getuserInfoDlg().add(getUserContentsPanel(), "Center");
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjuserInfoDlg;
}
private MenuItem getUserInfoMenuItem() {
	if(ivjUserInfoMenuItem == null) {
		try {
			ivjUserInfoMenuItem = new MenuItem();
			ivjUserInfoMenuItem.setEnabled(false);
			ivjUserInfoMenuItem.setLabel(resEnglishStrings.getString("userInfoMenuItemString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjUserInfoMenuItem;
}
/**
 * Insert the method's description here.
 * Creation date: (04/03/00 2:07:27 AM)
 * @return jSyncManager.Client.LegacyClient.UserNameEntryDialog
 */
UserNameEntryDialog getUserNameEntryDialog() {
	return new UserNameEntryDialog(this, resEnglishStrings);
}
private TextField getuserNameField() {
	if(ivjuserNameField == null) {
		try {
			ivjuserNameField = new TextField();
			ivjuserNameField.setName("userNameField");
			ivjuserNameField.setEditable(false);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjuserNameField;
}
private Label getUserNameLabel() {
	if(ivjUserNameLabel == null) {
		try {
			ivjUserNameLabel = new Label();
			ivjUserNameLabel.setName("UserNameLabel");
			ivjUserNameLabel.setText(resEnglishStrings.getString("uinfoUserNameString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjUserNameLabel;
}
private CheckboxMenuItem getUseSyncFrameMenuItem() {
	if(ivjUseSyncFrame == null) {
		try {
			ivjUseSyncFrame = new CheckboxMenuItem();
			ivjUseSyncFrame.setLabel(resEnglishStrings.getString("UseSyncFrameMenuItem"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjUseSyncFrame;
}
private Label getVersionLabel() {
	if(ivjVersionLabel == null) {
		try {
			ivjVersionLabel = new Label();
			ivjVersionLabel.setName("VersionLabel");
			ivjVersionLabel.setAlignment(1);
			ivjVersionLabel.setText(resEnglishStrings.getString("versionString") + Synchronizer.getVersion());
			ivjVersionLabel.setForeground(Color.blue);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjVersionLabel;
}
private void handleConduitMenuSelection(ActionEvent actionevent) {
	for(int i = 0; i < registry.getConduitCount(); i++) {
		if(!actionevent.getActionCommand().equals(registry.getConduit(i).getConduitName())) {
			continue;
		}
      
      if (registry.getConduit(i).getConfigurationPanel()!=null) {
         JFrame tempFrame=new JFrame(registry.getConduit(i).getConduitName());
         tempFrame.getContentPane().add(registry.getConduit(i).getConfigurationPanel());
         tempFrame.pack();
         Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	      tempFrame.setBounds((dimension.width - tempFrame.getBounds().width) / 2, (dimension.height - tempFrame.getBounds().height)/2, tempFrame.getBounds().width, tempFrame.getBounds().height);
         tempFrame.show();
      } /* endif */
		break;
	}
}
private void handleException(Throwable throwable) {
	System.out.println("--------- UNCAUGHT EXCEPTION ---------");
	throwable.printStackTrace(System.out);
}
private void initConnections() {
	addWindowListener(this);
	getSerialPortSelectionMenuItem().addActionListener(this);
	getQuitMenuItem().addActionListener(this);
	getUserInfoMenuItem().addActionListener(this);
	getuserInfoDlg().addWindowListener(this);
	getokButton().addActionListener(this);
	getautoHidePopups().addActionListener(this);
	getRestoreMenuItem().addItemListener(this);
	getBackupMenuItem().addItemListener(this);
	getInstallConduitMenuItem().addActionListener(this);
	getRemoveConduitMenuItem().addActionListener(this);
	getExtractDatabasesMenuItem().addActionListener(this);
	getSecurityDialogMenuItem().addActionListener(this);
	getUseSyncFrameMenuItem().addItemListener(this);
	getLogFrameMenuItem().addActionListener(this);
	messageDlg.getOkButton().addActionListener(this);
	getDBInfoMenuItem().addActionListener(this);
}
private void initialize() {
   String s=Synchronizer.getHomeDirectory();
	if(s.endsWith(File.separator)) {
		userPath = s;
	} else {
		userPath = s + File.separator;
	}
	
	registry = RegistrationData.loadRegistrationData();

	setName("GetUserInfo");
	setMenuBar(getGetUserInfoMenuBar());
	setLayout(new BorderLayout());
	setSize(337, 140);
	setTitle(resEnglishStrings.getString("jHotSyncTitle"));
	add(getMainPanel(), "Center");
	initConnections();

   try {
      java.net.URL resURL = getClass().getResource("Resources/Images/icon1.gif");
      if (resURL!=null) {
         Image img=Toolkit.getDefaultToolkit().getImage(resURL);
         setIconImage(img);
      } /* endif */
   } catch(Throwable ex) {}
	
	if(registry.getWindowPosition() != null) {
		setBounds(registry.getWindowPosition());
	} else {
		pack();
	}
	
	getdisablePopups().setState(registry.getDisablePopups());
	getautoHidePopups().setState(registry.getManualHide());
	getUseSyncFrameMenuItem().setState(registry.useFrame());

	for(int i = 0; i < registry.getConduitCount(); i++) {
		if(registry.getConduit(i).getConfigurationPanel()!=null) {
			MenuItem menuitem = new MenuItem(registry.getConduit(i).getConduitName());
			conduitMenuItems.addElement(menuitem);
			menuitem.addActionListener(this);
			menuitem.setActionCommand(registry.getConduit(i).getConduitName());
			getConduitsMenu().add(menuitem);
		}
	}

	if(conduitMenuItems.size() > 0) getConduitsMenu().setEnabled(true);
	if(registry.getSyncTimeOption()) getTimeSyncMenuItem().setState(true);

	log=new LogFrame(resEnglishStrings);
		
	for(int j = 0; j < registry.getNumAllowedIDs(); j++) getSecurityDlg().addNewID(registry.getAllowedIDs()[j]);

	getSecurityDlg().setSecurityOption(registry.getSecurityEnabled());

	ConduitHandler.setFrameHandle(this);

   transport=registry.getTransport();
	if(transport == null) {
      getcommSelectDlg().show();
      transport=getcommSelectDlg().getSelectedTransport();
	} 

	sync=new Synchronizer(transport, this);
	sync.setLogStream(logStream);
	sync.setStatusStream(statusStream);
	
	syncThread=new Thread(sync);
	syncThread.start();
	if (System.getProperty("jsyncman.hide")==null ||  !System.getProperty("jsyncman.hide").equals("true")) setVisible(true);	
}

/**
 * This method is used to determine if this jSyncManager instance
 * is listening to a serial port with a cradle, or a serial port with
 * a modem attached.
 * @return <b>true</B> if the attached serial device is a modem, <B>false</B> otherwise.
 */

boolean isModemListener() {
	return (transport instanceof ModemTransport);
}
/** Method to handle events for the ItemListener interface. 
  * @param itemevent java.awt.event.ItemEvent.
  */

public void itemStateChanged(ItemEvent itemevent) {
	if(itemevent.getSource() == getRestoreMenuItem())	connEtoM8(itemevent);
	if(itemevent.getSource() == getBackupMenuItem()) 	connEtoM9(itemevent);

	if(itemevent.getSource() == getUseSyncFrameMenuItem()) {
		switchSyncPanelType=true;
		return;
	}
}

/**
 * Routine to handle midpoint sync duties.
 * @param s the Synchronizer object requesting the mid sync processing.
 */

public void midSync(Synchronizer s) {
	getSyncPanel().setSynchronizingEnabled(true);
	if(dbViewerEnabled) {
		Vector dbInfo=sync.getDBInfo();
		for(int i=0;i<dbInfo.size();i++) getdbViewer().addDBEntry((DLPDatabaseInfo)dbInfo.elementAt(i));
	}
}
/**
 * This method was created in VisualAge.
 * @param s java.lang.String
 */

void postToLog(String s) {
	log.appendToLog(s);
}
/**
 * Processes incoming user information.
 * @param userInfo the incoming user information.
 */

public void processUser(DLPUserInfo userInfo, Synchronizer s) {
	getuserNameField().setText(userInfo.getUserName());
	getuserIDField().setText("" + userInfo.getUserID());
	getlastSyncField().setText(userInfo.getLastSyncDate().get(1) <= 1980 ? "none" : userInfo.getLastSyncDate().getTime().toString());
	getlastGoodSyncField().setText(userInfo.getLastSuccessfulSyncDate().get(1) <= 1980 ? "none" : userInfo.getLastSuccessfulSyncDate().getTime().toString());
}
void removeConduit(String s) {
	String temp=null;
	if(registry.getConduitCount() == 0) return;
	for(int i = 0; i < registry.getConduitCount(); i++) {
		if(registry.getConduit(i).getConduitName().equals(s)) {
			if (registry.getConduit(i).getConfigurationPanel()!=null) {
				temp=new String(registry.getConduit(i).getConduitName());
			}
			
			registry.removeConduit(i);
			break;
		}
	}

	if (temp!=null) {
		for(int j = 0; j < conduitMenuItems.size(); j++) {
			if(((MenuItem)conduitMenuItems.elementAt(j)).getLabel().equals(temp)) {
				getConduitsMenu().remove((MenuItem)conduitMenuItems.elementAt(j));
			}
		}
	}
}
private void restorePalm(File dir) {
	getRestoreMenuItem().setState(true);
	getBackupMenuItem().setState(false);
	restoreName = dir.getAbsolutePath();
}
void setStatus(String s) {
	getSyncPanel().setStatus(s);
}
/**
 * Handles jobs at the start of synchronization.
 * @param s the Synchronizer object requesting the start of sync processing.
 */

public void startOfSync(Synchronizer s) {
	if(switchSyncPanelType) {
		syncPanel=null;
		ivjSyncWindow=null;
		ivjSyncFrame=null;
		switchSyncPanelType=false;
	}

	if(getautoHidePopups().getState()) {
		getSyncPanel().setHideVisible(true);
	} else {
		getSyncPanel().setHideVisible(false);
	}

	if(dbViewerEnabled) getdbViewer().clearEntries();
	getOptionsMenu().setEnabled(false);
	getSyncPanel().setConnectingEnabled(false);
	getSyncPanel().setSynchronizingEnabled(false);
	getSyncPanel().setDoneEnabled(false);
	getConduitsMenu().setEnabled(false);
	
	if(!getdisablePopups().getState()) {
		if(!getUseSyncFrameMenuItem().getState()) {
			getSyncWindow().setVisible(true);
		} else {
			getSyncFrame().setVisible(true);
		}
	}
	
	getSyncPanel().setConnectingEnabled(true);
}
/**
 * Queries wether time synchronization is enabled or not.
 * @return <b>true</b> if time sync should be enabled for this Synchronizer instance, <b>false</b> otherwise.
 */

public boolean useTimeSync(Synchronizer s) {
	return getTimeSyncMenuItem().getState();
}
/**
 * Validates wether or not the specified user is authorized to sync via
 * the provided Synchronizer object.
 * @return <b>true</b> if this user is allowed to sync, <b>false</b> otherwise.
 * @param userID the user ID from the remote device.
 * @param s the Synchronizer object requesting the user validation.
 */

public boolean validateUser(int userID, Synchronizer s) {
	return getSecurityDlg().idAllowed(userID);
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
	if(windowevent.getSource() == this)				connEtoC1(windowevent);
	if(windowevent.getSource() == getuserInfoDlg()) connEtoM6(windowevent);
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

public DLPDatabaseSet getRestoreDatabaseSet() {
   if (restoreName==null) return null;
   else {
      try {
         return new DLPDatabaseSet(restoreName);
      } /* endtry */
      catch (Exception e) {
         return null;
      } /* endcatch */
   } /* endif */
} // end-method

}
