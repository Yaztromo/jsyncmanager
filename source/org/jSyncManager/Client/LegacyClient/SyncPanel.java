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
// $Id: SyncPanel.java,v 1.5 2003/06/18 05:32:16 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.PrintStream;
import java.util.EventObject;
import java.util.ResourceBundle;

/** The main jSyncManager synchronization window.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: dingodave $ on $Date: 2003/06/18 05:32:16 $.
  * @version $Revision: 1.5 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class SyncPanel extends Panel {
	private Label ivjConnectingLabel = null;
	private Label ivjDoneLabel = null;
	private Panel ivjDoSyncCanvas = null;
	private Panel ivjEndSyncCanvas = null;
	private Button ivjHideButton = null;
	private TextField ivjInfoChoice = null;
	private Panel ivjInfoPanel = null;
	private Panel ivjMainPanel = null;
	private Panel ivjStartSyncCanvas = null;
	private Label ivjSyncLabel = null;
	private static ResourceBundle resStrings = (ResourceBundle)ResourceBundle.getBundle("org.jSyncManager.Client.LegacyClient.Resources.Text.JSyncManLegacyClientResources");
	private ImageCanvas ivjConnDimCanvas = null;
	private ImageCanvas ivjConnNormalCanvas = null;
	private ImageCanvas ivjDoneDimCanvas = null;
	private ImageCanvas ivjDoneNormalCanvas = null;
	private ImageCanvas ivjSyncDimCanvas = null;
	private ImageCanvas ivjSyncNormalCanvas = null;
	private Image syncStartDim = null;
	private Image syncStartNormal = null;
	private Image syncSyncDim = null;
	private Image syncSyncNormal = null;
	private Image syncDoneDim = null;
	private Image syncDoneNormal = null;
	private MediaTracker mt = null;
/** Constructs a new Synchronization Window.
  * @param frame the parent frame for this dialog.
  * @param language the language class currently in use.
  */

public SyncPanel() {
	super();
	mt = new MediaTracker(this);
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == getHideButton()) connEtoM1(actionevent);
}
private void connEtoM1(ActionEvent actionevent) {
	try {
		setVisible(false);
	} catch(Throwable throwable) {
		handleException(throwable);
	}
}
private ImageCanvas getConnDimCanvas() {
	if(ivjConnDimCanvas == null) {
		try {
			ivjConnDimCanvas = new ImageCanvas();
			ivjConnDimCanvas.setName("ConnDimCanvas");

         try {
            java.net.URL resURL=getClass().getResource("Resources/Images/start-dim.gif");
			   if (resURL==null) return ivjConnDimCanvas;
            syncStartDim = Toolkit.getDefaultToolkit().getImage(resURL);
         } /* endtry */
         catch (Throwable t) {
            // Do nothing
         } /* endcatch */

			mt.addImage(syncStartDim, 0);
			mt.waitForAll();
			ivjConnDimCanvas.setImage(syncStartDim);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjConnDimCanvas;
}
private Label getConnectingLabel() {
	if(ivjConnectingLabel == null) {
		try {
			ivjConnectingLabel = new Label();
			ivjConnectingLabel.setName("ConnectingLabel");
			ivjConnectingLabel.setAlignment(1);
			ivjConnectingLabel.setText(resStrings.getString("syncConnectingString"));
			ivjConnectingLabel.setEnabled(true);
			ivjConnectingLabel.setForeground(Color.darkGray);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjConnectingLabel;
}
private ImageCanvas getConnNormalCanvas() {
	if(ivjConnNormalCanvas == null) {
		try {
			ivjConnNormalCanvas = new ImageCanvas();
			ivjConnNormalCanvas.setName("ConnNormalCanvas");
         java.net.URL resURL=getClass().getResource("Resources/Images/start.gif");
         if (resURL==null) return ivjConnNormalCanvas;
			syncStartNormal = Toolkit.getDefaultToolkit().getImage(resURL);
			mt.addImage(syncStartNormal, 0);
			ivjConnNormalCanvas.setImage(syncStartNormal);
		} catch(Throwable throwable) {
			// Do nothing
		}
	}
	return ivjConnNormalCanvas;
}
private ImageCanvas getDoneDimCanvas() {
	if(ivjDoneDimCanvas == null) {
		try {
			ivjDoneDimCanvas = new ImageCanvas();
			ivjDoneDimCanvas.setName("DoneDimCanvas");
         java.net.URL resURL=getClass().getResource("Resources/Images/done-dim.gif");
         if (resURL==null) return ivjDoneDimCanvas;
			syncDoneDim = Toolkit.getDefaultToolkit().getImage(resURL);
			mt.addImage(syncDoneDim, 0);
			ivjDoneDimCanvas.setImage(syncDoneDim);
		} catch(Throwable throwable) {
			// Do nothing
		}
	}
	return ivjDoneDimCanvas;
}
private Label getDoneLabel() {
	if(ivjDoneLabel == null) {
		try {
			ivjDoneLabel = new Label();
			ivjDoneLabel.setName("DoneLabel");
			ivjDoneLabel.setAlignment(1);
			ivjDoneLabel.setText(resStrings.getString("syncFinishingString"));
			ivjDoneLabel.setForeground(Color.darkGray);
			ivjDoneLabel.setEnabled(true);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjDoneLabel;
}
private ImageCanvas getDoneNormalCanvas() {
	if(ivjDoneNormalCanvas == null) {
		try {
			ivjDoneNormalCanvas = new ImageCanvas();
			ivjDoneNormalCanvas.setName("DoneNormalCanvas");
         java.net.URL resURL=getClass().getResource("Resources/Images/done.gif");
         if (resURL==null) return ivjDoneNormalCanvas;
			syncDoneNormal = Toolkit.getDefaultToolkit().getImage(resURL);
			mt.addImage(syncDoneNormal, 0);
			ivjDoneNormalCanvas.setImage(syncDoneNormal);
		} catch(Throwable throwable) {
			// Do nothing
		}
	}
	return ivjDoneNormalCanvas;
}
private Panel getDoSyncCanvas() {
	if(ivjDoSyncCanvas == null) {
		try {
			ivjDoSyncCanvas = new Panel();
			ivjDoSyncCanvas.setName("DoSyncCanvas");
			ivjDoSyncCanvas.setLayout(new CardLayout());
			ivjDoSyncCanvas.setBackground(new Color(0, 0, 80));
			ivjDoSyncCanvas.setEnabled(false);
			getDoSyncCanvas().add(getSyncDimCanvas(), getSyncDimCanvas().getName());
			getDoSyncCanvas().add(getSyncNormalCanvas(), getSyncNormalCanvas().getName());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjDoSyncCanvas;
}
private Panel getEndSyncCanvas() {
	if(ivjEndSyncCanvas == null) {
		try {
			ivjEndSyncCanvas = new Panel();
			ivjEndSyncCanvas.setName("EndSyncCanvas");
			ivjEndSyncCanvas.setLayout(new CardLayout());
			ivjEndSyncCanvas.setBackground(new Color(0, 0, 80));
			ivjEndSyncCanvas.setEnabled(false);
			getEndSyncCanvas().add(getDoneDimCanvas(), getDoneDimCanvas().getName());
			getEndSyncCanvas().add(getDoneNormalCanvas(), getDoneNormalCanvas().getName());
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjEndSyncCanvas;
}
Button getHideButton() {
	if(ivjHideButton == null) {
		try {
			ivjHideButton = new Button();
			ivjHideButton.setName("HideButton");
			ivjHideButton.setBackground(SystemColor.control);
			ivjHideButton.setVisible(true);
			ivjHideButton.setEnabled(true);
			ivjHideButton.setLabel(resStrings.getString("syncHideBtnString"));
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjHideButton;
}
private TextField getInfoChoice() {
	if(ivjInfoChoice == null) {
		try {
			ivjInfoChoice = new TextField();
			ivjInfoChoice.setName("InfoChoice");
			ivjInfoChoice.setText(resStrings.getString("WelcomeString"));
			ivjInfoChoice.setBackground(Color.white);
			ivjInfoChoice.setForeground(Color.black);
			ivjInfoChoice.setEditable(false);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjInfoChoice;
}
private Panel getInfoPanel() {
	GridBagConstraints gridbagconstraints = new GridBagConstraints();
	GridBagConstraints gridbagconstraints1 = new GridBagConstraints();
	if(ivjInfoPanel == null) {
		try {
			ivjInfoPanel = new Panel();
			ivjInfoPanel.setName("InfoPanel");
			ivjInfoPanel.setLayout(new GridBagLayout());
			ivjInfoPanel.setBackground(SystemColor.control);
			gridbagconstraints.gridx = 0;
			gridbagconstraints.gridy = 0;
			gridbagconstraints.gridwidth = 1;
			gridbagconstraints.gridheight = 1;
			gridbagconstraints.fill = 2;
			gridbagconstraints.anchor = 10;
			gridbagconstraints.weightx = 0.80000000000000004D;
			gridbagconstraints.weighty = 0.0D;
			gridbagconstraints.insets = new Insets(5, 10, 5, 10);
			getInfoPanel().add(getInfoChoice(), gridbagconstraints);
			gridbagconstraints1.gridx = 1;
			gridbagconstraints1.gridy = 0;
			gridbagconstraints1.gridwidth = 1;
			gridbagconstraints1.gridheight = 1;
			gridbagconstraints1.anchor = 10;
			gridbagconstraints1.weightx = 0.0D;
			gridbagconstraints1.weighty = 0.0D;
			gridbagconstraints1.insets = new Insets(0, 0, 0, 10);
			getInfoPanel().add(getHideButton(), gridbagconstraints1);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjInfoPanel;
}
private Panel getMainPanel() {
	GridBagConstraints gridbagconstraints = new GridBagConstraints();
	GridBagConstraints gridbagconstraints1 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints2 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints3 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints4 = new GridBagConstraints();
	GridBagConstraints gridbagconstraints5 = new GridBagConstraints();

	if(ivjMainPanel == null) {
		try {
			ivjMainPanel = new Panel();
			ivjMainPanel.setName("MainPanel");
			ivjMainPanel.setLayout(new GridBagLayout());
			gridbagconstraints.gridx = 1;
			gridbagconstraints.gridy = 2;
			gridbagconstraints.gridwidth = 1;
			gridbagconstraints.gridheight = 1;
			gridbagconstraints.anchor = 10;
			gridbagconstraints.weightx = 0.0D;
			gridbagconstraints.weighty = 0.0D;
			gridbagconstraints.ipadx = -1;
			gridbagconstraints.insets = new Insets(6, 36, 13, 9);
			getMainPanel().add(getConnectingLabel(), gridbagconstraints);
			gridbagconstraints1.gridx = 2;
			gridbagconstraints1.gridy = 2;
			gridbagconstraints1.gridwidth = 1;
			gridbagconstraints1.gridheight = 1;
			gridbagconstraints1.anchor = 10;
			gridbagconstraints1.weightx = 0.0D;
			gridbagconstraints1.weighty = 0.0D;
			gridbagconstraints1.ipadx = 18;
			gridbagconstraints1.insets = new Insets(6, 10, 13, 9);
			getMainPanel().add(getSyncLabel(), gridbagconstraints1);
			gridbagconstraints2.gridx = 3;
			gridbagconstraints2.gridy = 2;
			gridbagconstraints2.gridwidth = 1;
			gridbagconstraints2.gridheight = 1;
			gridbagconstraints2.anchor = 10;
			gridbagconstraints2.weightx = 0.0D;
			gridbagconstraints2.weighty = 0.0D;
			gridbagconstraints2.ipadx = 30;
			gridbagconstraints2.insets = new Insets(6, 9, 13, 37);
			getMainPanel().add(getDoneLabel(), gridbagconstraints2);
			gridbagconstraints3.gridx = 1;
			gridbagconstraints3.gridy = 1;
			gridbagconstraints3.gridwidth = 1;
			gridbagconstraints3.gridheight = 1;
			gridbagconstraints3.anchor = 10;
			gridbagconstraints3.weightx = 0.0D;
			gridbagconstraints3.weighty = 0.0D;
			gridbagconstraints3.insets = new Insets(31, 36, 6, 9);
			getMainPanel().add(getStartSyncCanvas(), gridbagconstraints3);
			gridbagconstraints4.gridx = 2;
			gridbagconstraints4.gridy = 1;
			gridbagconstraints4.gridwidth = 1;
			gridbagconstraints4.gridheight = 1;
			gridbagconstraints4.anchor = 10;
			gridbagconstraints4.weightx = 0.0D;
			gridbagconstraints4.weighty = 0.0D;
			gridbagconstraints4.insets = new Insets(31, 27, 6, 27);
			getMainPanel().add(getDoSyncCanvas(), gridbagconstraints4);
			gridbagconstraints5.gridx = 3;
			gridbagconstraints5.gridy = 1;
			gridbagconstraints5.gridwidth = 1;
			gridbagconstraints5.gridheight = 1;
			gridbagconstraints5.anchor = 10;
			gridbagconstraints5.weightx = 0.0D;
			gridbagconstraints5.weighty = 0.0D;
			gridbagconstraints5.insets = new Insets(31, 9, 6, 37);
			getMainPanel().add(getEndSyncCanvas(), gridbagconstraints5);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjMainPanel;
}
private Panel getStartSyncCanvas() {
	if(ivjStartSyncCanvas == null) {
		try {
			ivjStartSyncCanvas = new Panel();
			ivjStartSyncCanvas.setName("StartSyncCanvas");
			ivjStartSyncCanvas.setLayout(new CardLayout());
			ivjStartSyncCanvas.setBackground(new Color(0, 0, 80));
			ivjStartSyncCanvas.setEnabled(false);
			getStartSyncCanvas().add(getConnDimCanvas(), getConnDimCanvas().getName());
			getStartSyncCanvas().add(getConnNormalCanvas(), getConnNormalCanvas().getName());
 		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjStartSyncCanvas;
}
private ImageCanvas getSyncDimCanvas() {
	if(ivjSyncDimCanvas == null) {
		try {
			ivjSyncDimCanvas = new ImageCanvas();
			ivjSyncDimCanvas.setName("SyncDimCanvas");
         java.net.URL resURL=getClass().getResource("Resources/Images/sync-dim.gif");
         if (resURL==null) return ivjSyncDimCanvas;
			syncSyncDim = Toolkit.getDefaultToolkit().getImage(resURL);
			mt.addImage(syncSyncDim, 0);
			ivjSyncDimCanvas.setImage(syncSyncDim);
		} catch(Throwable throwable) {
			// Do nothing
		}
	}
	return ivjSyncDimCanvas;
}
private Label getSyncLabel() {
	if(ivjSyncLabel == null) {
		try {
			ivjSyncLabel = new Label();
			ivjSyncLabel.setName("SyncLabel");
			ivjSyncLabel.setAlignment(1);
			ivjSyncLabel.setText(resStrings.getString("syncSynchronizingString"));
			ivjSyncLabel.setForeground(Color.darkGray);
			ivjSyncLabel.setEnabled(true);
		} catch(Throwable throwable) {
			handleException(throwable);
		}
	}
	return ivjSyncLabel;
}
private ImageCanvas getSyncNormalCanvas() {
	if(ivjSyncNormalCanvas == null) {
		try
		{
			ivjSyncNormalCanvas = new ImageCanvas();
			ivjSyncNormalCanvas.setName("SyncNormalCanvas");
         java.net.URL resURL=getClass().getResource("Resources/Images/sync.gif");
         if (resURL==null) return ivjSyncNormalCanvas;
			syncSyncNormal = Toolkit.getDefaultToolkit().getImage(resURL);
			mt.addImage(syncSyncNormal, 0);
			ivjSyncNormalCanvas.setImage(syncSyncNormal);
		} catch(Throwable throwable) {
			// Do nothing
		}
	}
	return ivjSyncNormalCanvas;
}
private void handleException(Throwable throwable) {
}
private void initialize() {
	setName("SyncWindow");
	setLayout(new BorderLayout());
	setBackground(SystemColor.control);
	add(getInfoPanel(), "South");
	add(getMainPanel(), "Center");
	validate();
	getInfoPanel().validate();

	try {
		mt.waitForAll();
	} catch(InterruptedException ex) {}
	if(mt.isErrorID(0)) System.err.println("Graphic Loading Error encountered!");
}
/** Sets wether the Connecting state is enabled or not.
  * @param <B>true</B> to enable this state, <B>false</B> otherwise.
  */

void setConnectingEnabled(boolean flag) {
	String s = flag ? getConnNormalCanvas().getName() : getConnDimCanvas().getName();
	Color color = flag ? Color.blue : Color.darkGray;
	getConnectingLabel().setForeground(color);
	((CardLayout)getStartSyncCanvas().getLayout()).show(getStartSyncCanvas(), s);
}
/** Sets wether the Done state is enabled or not.
  * @param <B>true</B> to enable this state, <B>false</B> otherwise.
  */

void setDoneEnabled(boolean flag) {
	String s = flag ? getDoneNormalCanvas().getName() : getDoneDimCanvas().getName();
	Color color = flag ? Color.blue : Color.darkGray;
	getDoneLabel().setForeground(color);
	((CardLayout)getEndSyncCanvas().getLayout()).show(getEndSyncCanvas(), s);
}
/** Sets wether the Hide state is enabled or not.
  * @param <B>true</B> to enable this state, <B>false</B> otherwise.
  */

void setHideEnabled(boolean flag) {
	getHideButton().setEnabled(flag);
}
/** Sets wether the Hide Button state is enabled or not.
  * @param <B>true</B> to enable this state, <B>false</B> otherwise.
  */

void setHideVisible(boolean flag) {
	getHideButton().setVisible(flag);
	getInfoPanel().validate();
}
/** Places the specified string into the Sync Windows status bar.
 * @param s the string to add to the status bar.
 */

void setStatus(String s) {
	getInfoChoice().setText(s);
}
/** Sets wether the Synchronizing state is enabled or not.
  * @param <B>true</B> to enable this state, <B>false</B> otherwise.
  */

void setSynchronizingEnabled(boolean flag) {
	String s = flag ? getSyncNormalCanvas().getName() : getSyncDimCanvas().getName();
	Color color = flag ? Color.blue : Color.darkGray;
	getSyncLabel().setForeground(color);
	((CardLayout)getDoSyncCanvas().getLayout()).show(getDoSyncCanvas(), s);
}
}
