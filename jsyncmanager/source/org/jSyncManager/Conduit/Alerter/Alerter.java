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
// $Id: Alerter.java,v 3.5 2004/10/08 08:00:59 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Alerter;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Protocol.Util.DLPUserInfo;
import org.jSyncManager.API.Threads.VersionInfo;

import java.net.*;
import java.util.*;
import javax.swing.*;
import java.io.*;
import java.awt.*;
import java.awt.event.*;

import javax.xml.parsers.*;
import org.w3c.dom.*;

// ==========================================================================

/** This simple jConduit will alert the user when a newer version of the jSyncManager is
  * available for download from our online website.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $.
  * @version $Revision: 3.5 $
  */

public final class Alerter extends AbstractConduit {
   /** The URL for the new version information.       */
   protected static final String versionInfoURLString = "http://www.jsyncmanager.org/releases.xml";

   private static final long serialVersionUID = 4540396673719071129L;
   
   private int comboBoxSelectedIndex = 0;
   private boolean cb1state = false;
   private boolean cb2state = false;
   private boolean cb3state = false;

// ==========================================================================

   /** The constructor used to initialize a new Alerter jConduit.
     */
   public Alerter() {
      super();
   } // end-constructor

// ==========================================================================

   /** Retrieves the name of the class to use as the Conduits Resource Bundle.
     * @return the fully-qualified classname of the class to use as this jConduits resource bundle.
     */
   protected String getResourceBundleName() {
      return "org.jSyncManager.Conduit.Resources.Text.AlerterConduitResources";
   } // end-method

// --------------------------------------------------------------------------

   /** This method returns the jConduits priority byte.
     * This jConduit is set to the max, so that alerting the user to a new version 
     * is the first thing to occur.
     * @return the jConduits priority ordering byte of 127.
     */
   public byte getPriority() {
   	return (byte)127;
   } // end-method

// --------------------------------------------------------------------------

   /** This method is called when this jConduit is given the opportunity to synchronize.
     * @param conduitHandler the handle to the active ConduitHandler to use for synchronization.
     * @param user the user information object for the handhelds owner.
     * @exception NotConnectedException thrown if the connection to the Palm is lost during sync.
     */
   public void startSync(ConduitHandler conduitHandler, DLPUserInfo user) throws NotConnectedException {
      conduitHandler.startTickles();

      try {
         Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(versionInfoURLString);
         Element docElement = doc.getDocumentElement();
         NodeList nodes = docElement.getElementsByTagName("release");
         
         VersionInfo[] versions = new VersionInfo[nodes.getLength()];
         
         for(int i=0;i<nodes.getLength();i++) {
            versions[i]=new VersionInfo((Element)nodes.item(i));
         } // end-for

         for(int i=0;i<versions.length;i++) { 
            // We have all the version info -- now do something with it.
            if (VersionInfo.compareVersionToCurrent(versions[i])>0 && versions[i].getReleaseType()>=comboBoxSelectedIndex) {
               // A new version is available -- alert the user.
               conduitHandler.setStatus(getConduitResourceBundle().getString("alerter.newversionavailable"));

               if (cb1state) {
                  // Write it to the local sync log.
                  conduitHandler.postToLog(getConduitResourceBundle().getString("alerter.newversion.urlinfo"));
               } // end-if
               
               if (cb2state) {
                  conduitHandler.addSyncLogEntry(getConduitResourceBundle().getString("alerter.newversionavailable"));
                  conduitHandler.addSyncLogEntry(getConduitResourceBundle().getString("alerter.newversion.urlinfo"));
               } // end-if
               
               if (cb3state) {
                  JOptionPane.showMessageDialog(   null,
                                                   getConduitResourceBundle().getString("alerter.newversion.urlinfo"),
                                                   getConduitResourceBundle().getString("alerter.newversionavailable"),
                                                   JOptionPane.INFORMATION_MESSAGE);
               } // end-if

               synchronized(this) {
                  // Pause for three seconds to ensure the user can see the alert
                  try {
                     wait(3000);
                  } /* endtry */
                  catch (InterruptedException ie) {
                     // Who cares? :)
                  } /* endcatch */
               } // end-synchronized
            } /* endif */
         } /* endfor */
      } /* endtry */
      catch (NullPointerException e1) {
         conduitHandler.postToLog(getConduitResourceBundle().getString("alerter.seriouserror"));
      } /* endcatch */
      catch (Exception e) {
         conduitHandler.postToLog(getConduitResourceBundle().getString("alerter.unabletoconnect"));
      } /* endcatch */
      finally {
         conduitHandler.stopTickles();
      } /* endfinally */
   } // end-method

// --------------------------------------------------------------------------

   /** Constructs a configuration panel for this jConduit.
     * @return a JPanel containing whatever configuration widgets this jConduit requires.
     */
   protected JPanel constructConfigPanel() {
      JPanel ret=new JPanel();
      ret.setLayout(new BorderLayout());

      // Setup the combo box's panel.
      JPanel comboPanel = new JPanel();
      comboPanel.setLayout(new FlowLayout());
      JLabel cl1 = new JLabel(getConduitResourceBundle().getString("alerter.release.label1"));
      JLabel cl2 = new JLabel(getConduitResourceBundle().getString("alerter.release.label2"));
      
      String[] elements = new String[4];
      elements[0]=getConduitResourceBundle().getString("alerter.release.alpha");
      elements[1]=getConduitResourceBundle().getString("alerter.release.beta");
      elements[2]=getConduitResourceBundle().getString("alerter.release.gamma");
      elements[3]=getConduitResourceBundle().getString("alerter.release.final");

      JComboBox cb = new JComboBox(elements);
      cb.setSelectedIndex(comboBoxSelectedIndex);
      cb.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
            comboBoxSelectedIndex = ((JComboBox)e.getSource()).getSelectedIndex();
         } // end-method;
      });

      comboPanel.add(cl1);
      comboPanel.add(cb);
      comboPanel.add(cl2);

      // Setup the check box panel
      JPanel checkboxPanel = new JPanel();
      checkboxPanel.setLayout(new GridLayout(3, 1));
      
      JCheckBox cb1 = new JCheckBox(getConduitResourceBundle().getString("alerter.alert.synclog"));
      JCheckBox cb2 = new JCheckBox(getConduitResourceBundle().getString("alerter.alert.handheld.synclog"));
      JCheckBox cb3 = new JCheckBox(getConduitResourceBundle().getString("alerter.alert.popup"));

      cb1.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
            cb1state = ((JCheckBox)e.getSource()).isSelected();
         } // end-method;
      });

      cb2.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
            cb2state = ((JCheckBox)e.getSource()).isSelected();
         } // end-method;
      });

      cb3.addActionListener(new ActionListener() {
         public void actionPerformed(ActionEvent e) {
            cb3state = ((JCheckBox)e.getSource()).isSelected();
         } // end-method;
      });

      cb1.setSelected(cb1state);
      cb2.setSelected(cb2state);
      cb3.setSelected(cb3state);

      checkboxPanel.add(cb1);
      checkboxPanel.add(cb2);
      checkboxPanel.add(cb3);

      ret.add(comboPanel, BorderLayout.CENTER);
      ret.add(checkboxPanel, BorderLayout.SOUTH);
      return ret;
   } // end-method

// ==========================================================================

} // end-class
