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
// $Id: SyncFrame.java,v 1.5 2003/06/26 02:28:43 yaztromo Exp $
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
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/06/26 02:28:43 $.
  * @version $Revision: 1.5 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class SyncFrame extends Dialog implements ActionListener {
	SyncPanel syncPanel;
	private static ResourceBundle resStrings = (ResourceBundle)ResourceBundle.getBundle("org.jSyncManager.Client.LegacyClient.Resources.Text.JSyncManLegacyClientResources");
/** Constructs a new Synchronization Window.
  * @param frame the parent frame for this dialog.
  * @param sync the sync panel currently in use.
  */

public SyncFrame(Frame frame, SyncPanel sync) {
	super(frame);
	syncPanel=sync;
	initialize();
}
/** Method to handle events for the ActionListener interface. 
  * @param actionevent java.awt.event.ActionEvent.
  */

public void actionPerformed(ActionEvent actionevent) {
	if(actionevent.getSource() == syncPanel.getHideButton()) connEtoM1(actionevent);
}
private void connEtoM1(ActionEvent actionevent) {
	setVisible(false);
}
private void initConnections() {
	syncPanel.getHideButton().addActionListener(this);
}
private void initialize() {
	setName("SyncWindow");
	setLayout(new BorderLayout());
	setBackground(SystemColor.control);
	setTitle(resStrings.getString("jHotSyncTitle"));
	add(syncPanel, "Center");
	pack();
	Rectangle rect=getBounds();
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - rect.width) / 2, (dimension.height - rect.height) / 2, rect.width, rect.height);
	validate();
	initConnections();
}
/** Sets wether the Connecting state is enabled or not.
  * @param flag <B>true</B> to enable this state, <B>false</B> otherwise.
  */

public void setConnectingEnabled(boolean flag) {
	syncPanel.setConnectingEnabled(flag);
}
/** Sets wether the Done state is enabled or not.
  * @param flag <B>true</B> to enable this state, <B>false</B> otherwise.
  */

public void setDoneEnabled(boolean flag) {
	syncPanel.setDoneEnabled(flag);
}
/** Sets wether the Hide state is enabled or not.
  * @param flag <B>true</B> to enable this state, <B>false</B> otherwise.
  */

public void setHideEnabled(boolean flag) {
	syncPanel.setHideEnabled(flag);
}
/** Sets wether the Hide Button state is enabled or not.
  * @param flag <B>true</B> to enable this state, <B>false</B> otherwise.
  */

public void setHideVisible(boolean flag) {
	syncPanel.setHideVisible(flag);
}
/** Places the specified string into the Sync Windows status bar.
  * @param s the string to add to the status bar.
  */

public void setStatus(String s) {
	syncPanel.setStatus(s);
}
/** Sets wether the Synchronizing state is enabled or not.
  * @param flag <B>true</B> to enable this state, <B>false</B> otherwise.
  */

public void setSynchronizingEnabled(boolean flag) {
	syncPanel.setSynchronizingEnabled(flag);
}
}
