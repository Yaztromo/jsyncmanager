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

import jSyncManager.Resources.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.PrintStream;
import java.util.EventObject;
import java.util.ListResourceBundle;

/** The main jSyncManager synchronization window.
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
  */

public class SyncFrame extends Dialog implements ActionListener {
	SyncPanel syncPanel;
	private static ListResourceBundle resStrings = (ListResourceBundle)ListResourceBundle.getBundle("jSyncManager.Resources.JSyncManResources");
/** Constructs a new Synchronization Window.
  * @param frame the parent frame for this dialog.
  * @param language the language class currently in use.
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
  * @param <B>true</B> to enable this state, <B>false</B> otherwise.
  */

public void setConnectingEnabled(boolean flag) {
	syncPanel.setConnectingEnabled(flag);
}
/** Sets wether the Done state is enabled or not.
  * @param <B>true</B> to enable this state, <B>false</B> otherwise.
  */

public void setDoneEnabled(boolean flag) {
	syncPanel.setDoneEnabled(flag);
}
/** Sets wether the Hide state is enabled or not.
  * @param <B>true</B> to enable this state, <B>false</B> otherwise.
  */

public void setHideEnabled(boolean flag) {
	syncPanel.setHideEnabled(flag);
}
/** Sets wether the Hide Button state is enabled or not.
  * @param <B>true</B> to enable this state, <B>false</B> otherwise.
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
  * @param <B>true</B> to enable this state, <B>false</B> otherwise.
  */

public void setSynchronizingEnabled(boolean flag) {
	syncPanel.setSynchronizingEnabled(flag);
}
}
