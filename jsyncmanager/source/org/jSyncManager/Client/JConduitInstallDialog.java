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
// $Id: JConduitInstallDialog.java,v 3.6 2004/08/03 06:41:07 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.ResourceBundle;

import org.jSyncManager.API.Conduit.AbstractConduit;
import org.jSyncManager.API.Threads.Synchronizer;

// ==========================================================================

/** The jConduit Install Dialog.
 * This class prompts the user to select the jConduit they wish to install.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * <br>Last modified by: $Author: yaztromo $ on $Date: 2004/08/03 06:41:07 $.
 * @version $Revision: 3.6 $
 */

public final class JConduitInstallDialog extends JDialog implements java.awt.event.ActionListener {
   private static java.util.Properties stdjconduits = null;
   private JConduitRadioButton conduitbuttons[] = null;
   private JEditorPane descrPane = null;
   private JScrollPane descrComp = null;
   private java.util.Map conduitmap = null;
    
   private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
   private JLabel directionLabel = new JLabel(rb.getString("conduit.dlg.directuser"));

   /** The "Ok" button instance.                      */
   JButton okButton      = new JButton(rb.getString("ok_button"));

   /** The "Cancel" button instance.                      */
   JButton cancelButton  = new JButton(rb.getString("cancel_button"));

   private JRadioButton newentry = null;
   
   /** This radio button exists in the button group, but not on the panel itself.
     * We use this button to clear the other buttons by selecting it.
     */
   private JRadioButton hiddenRadioButton = null;
   private JTextField entryField = new JTextField();
   
   /** This field is used to store a throwable for later display in an error dialog if we can't load a jConduit.
     */
   private Throwable thrownException = null;
    
   private class JConduitRadioButton extends JRadioButton {
      AbstractConduit conduit = null;
      JConduitRadioButton(AbstractConduit conduit) {
         super(conduit.getConduitName());
         this.conduit=conduit;
      } // end-inner-constructor
        
      public AbstractConduit getConduit() {
         return conduit;
      }
   } // end-inner-class
    
// ==========================================================================
    
   /** Construct a new JConduitInstallDialog using the specified owner Frame.
     * @param owner the owning Frame object for this dialog.
     */
   public JConduitInstallDialog(Dialog owner) {
      super(owner, rb.getString("conduit.dlg.dlgtitle"), true);
      entryField.setText("");
      entryField.setEnabled(false);
      setupComponents();
   } // end-constructor
    
// ==========================================================================
    
   /** Setup and layout the components for this dialog.
     */
   private void setupComponents() {
      Container cp=getContentPane();
      GridBagLayout layout = new GridBagLayout();
      GridBagConstraints constraints = new GridBagConstraints();
      cp.setLayout(layout);
      int row = 0;
        
      constraints.gridx = 0;
      constraints.gridy = row++;
      constraints.gridwidth = 2;
      constraints.insets = new Insets(5, 5, 5, 5);
      cp.add(directionLabel, constraints);
        
      ButtonGroup bg = new ButtonGroup();
        
      getJConduitResources();
        
      try {
         conduitbuttons = new JConduitRadioButton[stdjconduits.size()];
         conduitmap = new java.util.HashMap();
         for (int i = 0; i < stdjconduits.size(); i++) {
            String name = stdjconduits.getProperty(new String("JCONDUIT." + i));
                
            try {
               // Attempt to load the jConduit
               Class cls = Class.forName("org.jSyncManager.Conduit." +name+"."+name);
               AbstractConduit conduit = (AbstractConduit)cls.newInstance();
               conduitbuttons[i] = new JConduitRadioButton(conduit);
               bg.add(conduitbuttons[i]);
               conduitmap.put(conduitbuttons[i], name);
               conduitbuttons[i].addActionListener(this);
            } /* endtry */
            catch (Throwable t) {
               System.err.println(t);
               continue;
            } /* endcatch */
                
            constraints.gridx = 0;
            constraints.gridy = row++;
            constraints.gridwidth = 1;
            constraints.insets = new Insets(0, 0, 0, 0);
            constraints.fill = GridBagConstraints.HORIZONTAL;
            constraints.anchor = GridBagConstraints.NORTHWEST;
            cp.add(conduitbuttons[i], constraints);
         }
      } catch (NullPointerException exc) {
         //System.err.println("No Standard Conduits found\n" + exc);
         constraints.gridx = 0;
         constraints.gridy = row++;
         constraints.gridwidth = 2;
         constraints.insets = new Insets(10, 10, 10, 10);
         cp.add(new JLabel(rb.getString("conduit.dlg.noentry")), constraints);
      }
        
      newentry = new JRadioButton(rb.getString("conduit.dlg.newentry"));
      bg.add(newentry);
      conduitmap.put(newentry, rb.getString("conduit.dlg.enternewconduit"));
      
      hiddenRadioButton = new JRadioButton("null");
      bg.add(hiddenRadioButton);
            
      newentry.addActionListener(this);
        
      constraints.gridx = 0;
      constraints.gridy = row;
      constraints.insets = new Insets(0, 0, 0, 0);
      constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      constraints.anchor = GridBagConstraints.NORTHWEST;
      cp.add(newentry, constraints);
        
      entryField.getPreferredSize().setSize(200, entryField.getPreferredSize().getHeight());
      
      constraints.gridx = 1;
      constraints.gridy = row++;
      constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
      constraints.weightx = 1.0;
      constraints.anchor = GridBagConstraints.NORTHWEST;
      cp.add(entryField, constraints);
        
      descrComp = buildDescriptionComponent();
      descrComp.setPreferredSize(new Dimension(200, (int)descrComp.getPreferredSize().getHeight()));
      constraints.gridx = 1;
      constraints.gridy = 1;
      constraints.weightx = 0.5;
      constraints.weighty = 0.5;
      constraints.gridheight = row-2;
      constraints.insets = new Insets(0, 0, 0, 0);
      constraints.fill = java.awt.GridBagConstraints.BOTH;
      cp.add(descrComp, constraints);
        
      JPanel buttonPanel = new JPanel(new GridBagLayout());
      GridBagConstraints btnConstraints = new GridBagConstraints();
      btnConstraints.gridx = 0;
      btnConstraints.gridy = 0;
      btnConstraints.weightx = 0.0;
      buttonPanel.add(okButton, btnConstraints);
      btnConstraints.gridx = 1;
      btnConstraints.gridy = 0;
      buttonPanel.add(cancelButton, btnConstraints);

      constraints.gridx = 0;
      constraints.gridy = row;
      constraints.gridwidth = 2;
      constraints.weightx = 1.0;
      constraints.weighty = 1.0;
      constraints.fill = java.awt.GridBagConstraints.BOTH;
      constraints.anchor = GridBagConstraints.CENTER;
      cp.add(buttonPanel, constraints);
        
      pack();
        
      Rectangle rect=getBounds();
      Dimension dimension = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
      setBounds((dimension.width - rect.width) / 2, (dimension.height - rect.height) / 2, rect.width, rect.height);
   } // end-method
    
// --------------------------------------------------------------------------

   /** A method to check and see if a named jConduit is loadable.
     * @param name the fully-qualified classname of the jConduit to test.
     * @return <b>true</b> if this jConduit is initializable, <b>false</b> otherwise.
     */
   private boolean checkConduit(String name) {
      boolean result = false;
      try {
         Class.forName(name);
         result = true;
      } catch (ExceptionInInitializerError err) {
         System.err.println("Error in Initializer for " + name);
         err.printStackTrace(System.err);
      } catch (LinkageError err) {
         System.err.println("Error in linkage for " + name + "\nPossible missing class");
         err.printStackTrace(System.err);
      } catch (ClassNotFoundException exc) {
         System.err.println("Class not found: " + name);
         exc.printStackTrace(System.err);
      }
        
      return result;
   } // end-method
    
// --------------------------------------------------------------------------

   /** A method to initialize the data in this panel from a jConduit properties file list.
     */    
   private void getJConduitResources() {
      try {
         stdjconduits = new java.util.Properties();
         java.io.FileInputStream in = new java.io.FileInputStream(Synchronizer.getHomeDirectory() + System.getProperty("file.separator") + "jsyncman_known_jconduits.properties");
         stdjconduits.load(in);
         in.close();
            
         for (int i = 0; i < stdjconduits.size(); i++) {
            String name = stdjconduits.getProperty(new String("JCONDUIT." + i));
            if (!checkConduit("org.jSyncManager.Conduit."+name+"."+name)) {
               stdjconduits.remove(conduitbuttons[i]);
            }
         }
         if (stdjconduits.size() <= 0) {
            createStdJConduitResources();
         }
      } catch (java.lang.NullPointerException exc) {
         //System.err.println(exc);
         createStdJConduitResources();
      } catch (java.io.FileNotFoundException exc) {
         //System.err.println(exc);
         createStdJConduitResources();
      } catch (java.io.IOException exc) {
         //System.err.println(exc);
         createStdJConduitResources();
      }
   } // end-method
    
// --------------------------------------------------------------------------

   private void createStdJConduitResources() {
      String proptext[] = {
         "Alerter",
         "Deleter",
         "Email",
         "FotoReader",
         "Installer",
         "NetInstaller",
         "NotepadViewer",
         "MemoWriter",
         "TextDump"
      };
      stdjconduits = new java.util.Properties();
        
      for (int i = 0; i < proptext.length; i++) {
         stdjconduits.put(new String("JCONDUIT." + i), proptext[i]);
      }
        
      setJConduitResources();
   } // end-method
    
// --------------------------------------------------------------------------
    
   private void setJConduitResources() {
      try {
         java.io.FileOutputStream out = new java.io.FileOutputStream(Synchronizer.getHomeDirectory() + System.getProperty("file.separator") + "jsyncman_known_jconduits.properties");
         stdjconduits.store(out, "Pre-existing Known JConduits");
         out.flush();
         out.close();
      } catch (java.io.FileNotFoundException exc) {
         System.err.println(exc);
      } catch (java.io.IOException exc) {
         System.err.println(exc);
      }
   } // end-method
    
// --------------------------------------------------------------------------
    
   public static void main(String args[]) {
      JDialog tmp = new JConduitInstallDialog(new JDialog());
      tmp.setVisible(true);
      System.exit(0);
   } // end-static-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property conduitmap.
     * @return Value of property conduitmap.
     */
   public java.util.Map getConduitmap() {
      return conduitmap;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Setter for property conduitmap.
     * @param conduitmap New value of property conduitmap.
     */
   public void setConduitmap(java.util.Map conduitmap) {
      this.conduitmap = conduitmap;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Find selected radio button and return JButton object's text
     * @return Value of property selected.
     */
   public AbstractConduit getSelected() {
      java.util.Iterator keyset = conduitmap.keySet().iterator();
        
      AbstractConduit ret = null;
      while (keyset.hasNext()) {
         JRadioButton tmpbtn = (JRadioButton)keyset.next();
         if (tmpbtn.isSelected()) {
            if (tmpbtn == newentry && !entryField.getText().equals(rb.getString("conduit.dlg.enternewconduit"))) {
               String name = entryField.getText();
               try {
                  // Attempt to load the jConduit
                  Class cls = Class.forName("org.jSyncManager.Conduit." +name+"."+name);
                  ret = (AbstractConduit)cls.newInstance();
               } /* endtry */
               catch (Throwable t) {
                  thrownException = t;
                  //t.printStackTrace(System.err);
                  return null;
               } /* endcatch */
            } else {
               ret = ((JConduitRadioButton)tmpbtn).conduit;
            }
            break;
         }
      }
      if (ret == null) return null;
      ret.initialize();
      return ret;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property newentry.
     * @return Value of property newentry.
     */
   public javax.swing.JRadioButton getNewentry() {
      return newentry;
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Getter for property entryField.
     * @return Value of property entryField.
     */
   public javax.swing.JTextField getEntryField() {
      return entryField;
   } // end-method
    
// --------------------------------------------------------------------------
    
   public void actionPerformed(ActionEvent e) {
      if (e.getSource() == newentry) {
         setDescription("");
         entryField.setEnabled(newentry.isSelected());
         if (entryField.getText().length() > 0) {
            entryField.setText("");
         }
      } else if (e.getSource() instanceof JConduitRadioButton) {
         setDescription(((JConduitRadioButton)e.getSource()).getConduit().getConduitDescription());
      }
   } // end-method
    
// --------------------------------------------------------------------------
    
   /** Creates a JEditorPane to hold <html> text describing a plugin,
     * if such text is supplied by the plugin developer.
     */
   private JScrollPane buildDescriptionComponent() {
      descrPane = new JEditorPane("text/html", "<html></html>");
      descrPane.setEditable(false);
      descrPane.setOpaque(false);
        
      descrComp = new JScrollPane(descrPane);
      descrComp.setBorder(null);
        
      return descrComp;
   } // end-method
    
// --------------------------------------------------------------------------
    
   private void setDescription(String value) {
      // If a description has been supplied, show it
      if (value != null) {
         descrPane.setText(value);
      } else {
         descrPane.setText("");
      }
   } // end-method
    
// --------------------------------------------------------------------------
    
      void clearButtons() {
         hiddenRadioButton.doClick();
      } // end-method

// --------------------------------------------------------------------------
    
      Throwable getFailureThrowable() {
         return thrownException;
      } // end-method

// ==========================================================================
    
} // end-class

