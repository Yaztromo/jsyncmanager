// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: ConnectionPanel.java,v 3.8 2004/09/03 10:50:23 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.io.*;
import java.awt.event.*;

import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.Transport.*;
import org.jSyncManager.API.Transport.*;

// ==========================================================================

/** The Connection Panel.
  * This class handles the Connections (Transports) panel.
  * @author Ian DALLAS 
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/09/03 10:50:23 $.
  * @version $Revision: 3.8 $
  */

public final class ConnectionPanel extends AbstractSettingsPanel {
   private JComboBox connection;
   private SLPTransportInterface[] transports;
   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
   private SLPTransportInterface transport = null;
   private TransportChangedListener transListener = null;
   private SettingsDialog parent;
   private int index = 0;
    
// ==========================================================================

   /** Creates a new ConnectionPanel instance.
     * @param preferences the user application preferences object.
     * @param parent the SettingsDialog parent.
     */    
   public ConnectionPanel(RegistrationData preferences, SettingsDialog parent) {
      super(preferences);
      try {
         populatePanel();
         connection.setSelectedIndex(index);
      } /* endtry */
      catch (Exception e) {
         e.printStackTrace(System.err);
         System.exit(33);
      } /* endcatch */
      this.parent=parent;
   } // end-constructor
    
// ==========================================================================

   /** Retreives the selected plug-in.
     * @return the selected plug-in object.
     */    
   protected Object getSelectedPlugin() {
      return connection.getSelectedItem();
   } // end-method
    
// --------------------------------------------------------------------------

   /** Adds the specified plug-in settings to this panel.
     * @param settings the plug-in settings to add to this panel.
     */    
   protected void addPluginSettings(PluginSettings settings) {
      String name = settings.getName();
      this.connection.addItem(name);
      this.pluginSettingsHashMap.put(name, settings);
      this.connection.addActionListener(this);
   } // end-method
    
// --------------------------------------------------------------------------

   /** Creates the plug-in selection panel.
     * @return the plug-in selection panel.
     */
   protected JPanel buildPluginSelectionPanel() {
      java.awt.GridBagConstraints gridBagConstraints;
      JPanel panel = new JPanel();
      panel.setLayout(new GridBagLayout());
        
      connection = new JComboBox();
      connection.setOpaque(false);
      connection.setBorder(BorderFactory.createLineBorder(Color.orange));
      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = 0;
      gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      gridBagConstraints.weightx = 1.0;
      gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
      panel.add(connection, gridBagConstraints);
        
      // Future extension
      JButton install = new JButton(rb.getString("install"));
      install.setVisible(false);
      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = 1;
      gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      gridBagConstraints.weightx = 1.0;
      gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
      panel.add(install, gridBagConstraints);

      JButton remove = new JButton(rb.getString("remove"));
      remove.setVisible(false);
      gridBagConstraints = new java.awt.GridBagConstraints();
      gridBagConstraints.gridx = 0;
      gridBagConstraints.gridy = 2;
      gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      gridBagConstraints.weightx = 1.0;
      gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
      panel.add(remove, gridBagConstraints);
        
      panel.setBackground(Color.white);
      return panel;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Populates the panel.
     * @exception Exception thrown if any problems are encountered.
     */    
   protected void populatePanel() throws Exception {
      // Query the transport list from the properties file
      FileWriter fw;
      PrintWriter pw;
      StringBuffer sb=new StringBuffer();
      String s = Synchronizer.getHomeDirectory();
      String s1 = System.getProperty("file.separator");
      SLPTransportInterface savedTransport=preferences.getTransport();
        
      sb.append(s);
      if(!s.endsWith(s1)) sb.append(s1);
      sb.append("jsyncman_transports.properties");
      File transFile=new File(sb.toString());

      if (!transFile.exists()) {
         // Transports file doesn't exist.  Create a basic one.
         fw=new FileWriter(transFile);
         pw=new PrintWriter(fw);
         pw.println("# jSyncManager Transport Properties File\n");
         pw.println("jsyncman.transport.0=CommAPITransport");
         pw.println("jsyncman.transport.1=ModemTransport");
         pw.println("jsyncman.transport.2=JavaxUSBTransport");
         pw.println("jsyncman.transport.3=JUSBTransport");
         pw.println("jsyncman.transport.4=TCPSocketTransport");
         pw.println("jsyncman.transport.5=JSerialTransport");
			pw.println("jsyncman.transport.6=RXTXTransport");
         pw.flush();fw.flush();
         pw.close();fw.close();
      } /* endif */
        
      FileInputStream fis;
      try {
         fis=new FileInputStream(transFile);
      } /* endtry */
      catch (FileNotFoundException e) {
         // Properties file not found!
         JOptionPane.showMessageDialog(null, rb.getString("comselect.transpropfoferr"),
         rb.getString("comselect.transpropfoftitle"), JOptionPane.ERROR_MESSAGE);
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
         JOptionPane.showMessageDialog(null, rb.getString("comselect.notransports"),
         rb.getString("comselect.transpropfoftitle"), JOptionPane.ERROR_MESSAGE);
         throw new Exception("File \"jsyncman_transports.properties\" contains no transports!");
      } /* endif */
        
      // Load the transports
      Vector v1=new Vector();
      Class c;

      // Setup the transport init error log file
      sb=new StringBuffer();
      sb.append(s);
      if(!s.endsWith(s1)) sb.append(s1);
      sb.append("jsyncman_transports_init_errors.log");

      try {
         fw=new FileWriter(sb.toString(), false);
         pw=new PrintWriter(fw);
      } /* endtry */
      catch (IOException e) {
         System.err.println("The jSyncManager couldn't open the \"jsyncman_transports_init_errors.log\" file.\nContinuing without logging transport initialization errors.");
         fw=null;pw=null;
      } /* endcatch */

      // Query the transport list from the properties file
      for (int j=0;j<i;j++) {
         try {
            c=Class.forName("org.jSyncManager.Transport."+values.elementAt(j));
            if (savedTransport!=null && savedTransport.getClass().equals(c)) {
                v1.addElement(savedTransport);
            } else {
               v1.addElement(c.newInstance());
            } /* endif */
                
         } /* endtry */
         catch (Throwable t) {
            // Argh.  The user has a transport in their properties file that doesn't actually exist.
            // We won't do anything here.  If it doesn't exist, it won't get added to the Vector.
            if (pw!=null) {
               pw.println("An error was encountered while attempting to initialize transport #"+j+":");
               t.printStackTrace(pw);
            } /* endif */
         } /* endcatch */
      } /* endfor */

      if (pw!=null) {
         pw.flush();fw.flush();
         pw.close();fw.close();
      } /* endif */
        
      if (v1.size()==0) {
         // We didn't find any Transports...
         JOptionPane.showMessageDialog(null, rb.getString("comselect.notransportsfound"),
         rb.getString("comselect.transpropfoftitle"), JOptionPane.ERROR_MESSAGE);
         throw new Exception("Couldn't find any of the transports listed in file \"jsyncman_transports.properties\"!");
      } /* endif */
        
      PluginSettings ps = null;
        
      transports=new SLPTransportInterface[v1.size()];
        
      for (i=0;i<v1.size();i++) {
         transports[i]=(SLPTransportInterface)v1.elementAt(i);
         if (transports[i]==savedTransport) index=i;
         ps=new PluginSettings();
         ps.setName(transports[i].getTransportName());
         ps.setDescription(transports[i].getTransportDescription());
         ps.setFieldsJPanel(transports[i].getConfigPanel());
         ps.setAssociation(transports[i]);
         addPluginSettings(ps);
      } /* endfor */
        
      transport=savedTransport;
   } // end-method
    
// --------------------------------------------------------------------------

   /** Sets the active transport changed listener.
     * @param listener the transport changed listener to use when the user 
     *        modifies their connection settings.
     */
   void setTransportListener(TransportChangedListener listener) {
      transListener=listener;
      if (transport!=null && listener!=null) transListener.changeTransport(transport);
   } // end-method
    
// --------------------------------------------------------------------------

   private SLPTransportInterface getSelectedTransport() {
      return transports[connection.getSelectedIndex()];
   } // end-method
    
// --------------------------------------------------------------------------

   /** A method to process an action event.
     * @param ae the ActionEvent object to be processed.
     */    
   public void handleActionEvent(ActionEvent ae) {
      if (parent!=null && ae.getSource()==parent.getOk()) {
         if (transport!=getSelectedTransport()) {
            transport=getSelectedTransport();
            try {
               transport.initialize();
            } /* endtry */
            catch (Exception e) {
               System.err.println(e.toString());
               e.printStackTrace(System.err);
            } /* endcatch */
            preferences.setTransport(transport);
            transListener.changeTransport(transport);
         } /* endif */
      } /* endif */
   } // end-method
    
// ==========================================================================
    
} // end-class

