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
// $Id: ComSelectDialog.java,v 1.10 2003/06/16 07:01:05 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.io.*;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.Transport.*;
import org.jSyncManager.API.Transport.*;
import org.jSyncManager.Client.GUIParts.DetailedErrorMessageDialog;

// ==========================================================================

/**
  * A dialog to permit the user to configure their serial port.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: dingodave $ on $Date: 2003/06/16 07:01:05 $.
  * @version $Revision: 1.10 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class ComSelectDialog extends JDialog implements ItemListener, ActionListener {
   private JRadioButton[] transportRadioBtns;
   private JPanel[] transportPanels;
   private ResourceBundle resources=(ResourceBundle)ResourceBundle.getBundle("org.jSyncManager.Client.LegacyClient.Resources.Text.JSyncManLegacyClientResources");
   private CardLayout transPanelLayout=new CardLayout();
   private TitledBorder border1=BorderFactory.createTitledBorder(resources.getString("transportDlgMsg"));
   private TitledBorder border2=BorderFactory.createTitledBorder(resources.getString("transportSelection"));
   private JPanel radioBtnPanel=new JPanel();
   private JPanel transportsPanel=new JPanel();
   private JButton closeButton=new JButton(resources.getString("Security_button"));
   private SLPTransportInterface[] transports;

// ==========================================================================

public ComSelectDialog(Frame owner) throws Exception {
   super(owner);
   setTitle(resources.getString("transportDlgTitle"));

   // Setup the panel.
   radioBtnPanel.setBorder(border1);
   transportsPanel.setBorder(border2);
   transportsPanel.setLayout(transPanelLayout);
   radioBtnPanel.setLayout(new GridLayout(0, 1));

   // Query the transport list from the properties file
   StringBuffer sb=new StringBuffer();
  	String s = Synchronizer.getHomeDirectory();
	String s1 = System.getProperty("file.separator");

   sb.append(s);
	if(!s.endsWith(s1)) {
		sb.append(s1);
	} 

   sb.append("jsyncman_transports.properties");
   File transFile=new File(sb.toString());
   if (!transFile.exists()) {
      // Transports file doesn't exist.  Create a basic one.
      FileWriter fw=new FileWriter(transFile);
      PrintWriter pw=new PrintWriter(fw);
      pw.println("# jSyncManager Transport Properties File\n");
      pw.println("jsyncman.transport.0=CommAPITransport\n");
      pw.println("jsyncman.transport.1=ModemTransport\n");
      pw.println("jsyncman.transport.2=JUSBTransport\n");
      pw.flush();fw.flush();
      pw.close();fw.close();
   } /* endif */

   FileInputStream fis;
   try {
      fis=new FileInputStream(transFile);
   } /* endtry */
   catch (FileNotFoundException e) {
      // Properties file not found!
       JOptionPane.showMessageDialog(null, resources.getString("comselect.transpropfoferr"),
         resources.getString("comselect.transpropfoftitle"), JOptionPane.ERROR_MESSAGE);
       throw new Exception("File \"jsyncman_transports.properties\" not found!");
   } /* endcatch */

   Properties props=new Properties();
   props.load(fis);

   int i=0;
   Vector values=new Vector();
   String last=null;

   do {
      last=props.getProperty("jsyncman.transport."+i);
      if (last==null) break;
      values.addElement(last);
      i++;
   } while (true); /* enddo */

   if (i==0) {
       JOptionPane.showMessageDialog(null, resources.getString("comselect.notransports"),
         resources.getString("comselect.transpropfoftitle"), JOptionPane.ERROR_MESSAGE);
       throw new Exception("File \"jsyncman_transports.properties\" contains no transports!");
   } /* endif */

   // Load the transports
   Vector v1=new Vector();
   Class c;
   for (int j=0;j<i;j++) {
      try {
         c=Class.forName("org.jSyncManager.Transport."+values.elementAt(j));
         v1.addElement(c.newInstance());
      } /* endtry */
      catch (Throwable t) {
         // Argh.  The user has a transport in their properties file that doesn't actually exist.
         // We won't do anything here.  If it doesn't exist, it won't get added to the Vector.
         System.err.println(t.toString());
      } /* endcatch */
   } /* endfor */

   if (v1.size()==0) {
      // We didn't find any Transports...
       JOptionPane.showMessageDialog(null, resources.getString("comselect.notransportsfound"),
         resources.getString("comselect.transpropfoftitle"), JOptionPane.ERROR_MESSAGE);
       throw new Exception("Couldn't find any of the transports listed in file \"jsyncman_transports.properties\"!");
   } /* endif */

   // Build the radio button and transport panels
   transportRadioBtns=new JRadioButton[v1.size()];
   transportPanels=new JPanel[v1.size()];
   transports=new SLPTransportInterface[v1.size()];
   ButtonGroup bg=new ButtonGroup();

   for (i=0;i<v1.size();i++) {
      transports[i]=(SLPTransportInterface)v1.elementAt(i);
      transportRadioBtns[i]=new JRadioButton(transports[i].getTransportName());
      transportPanels[i]=transports[i].getConfigPanel();
      bg.add(transportRadioBtns[i]);
      radioBtnPanel.add(transportRadioBtns[i]);
      transportsPanel.add(transportPanels[i], transports[i].getTransportName());
      transportRadioBtns[i].addItemListener(this);
   } /* endfor */

   closeButton.addActionListener(this);

   // Put the panel together.
   getContentPane().setLayout(new BorderLayout());
   getContentPane().add(radioBtnPanel, BorderLayout.NORTH);
   getContentPane().add(transportsPanel, BorderLayout.CENTER);
   getContentPane().add(closeButton, BorderLayout.SOUTH);
   pack();

   // Center the dialog
	Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	setBounds((dimension.width - getBounds().width) / 2, (dimension.height - getBounds().height) / 2, getBounds().width, getBounds().height);

   // Select the first element
   transportRadioBtns[0].doClick();
} // end-constructor

// ==========================================================================

public void actionPerformed(ActionEvent e) {
   if ((JButton)e.getSource()==closeButton) {
      try {
         getSelectedTransport().initialize();
         setVisible(false);
      } /* endtry */
      catch (Throwable t) {
         DetailedErrorMessageDialog demd=new DetailedErrorMessageDialog(this, resources.getString("comselect.transportiniterrortitle"));
         demd.setErrorText(resources.getString("comselect.transportiniterrortext"));
         demd.setDescriptionText(resources.getString("comselect.transportiniterrordesc"));
         demd.setDetailsText(t.toString());
         demd.show();
      } /* endcatch */
   } /* endif */
} // end-method

// --------------------------------------------------------------------------

public void itemStateChanged(ItemEvent e) {
   JRadioButton btn=(JRadioButton)e.getItem();
   if (e.getStateChange()==ItemEvent.SELECTED) {
      // Flip to the requested page
      transPanelLayout.show(transportsPanel, btn.getText());
   } /* endif */
} // end-method

// --------------------------------------------------------------------------

public SLPTransportInterface getSelectedTransport() {
   for (int i=0;i<transports.length;i++) {
      if (transportRadioBtns[i].isSelected()) {
         return transports[i];
      } /* endif */
   } /* endfor */
   return null;      // Nothing selected!
} // end-method

// ==========================================================================

} // end-class
