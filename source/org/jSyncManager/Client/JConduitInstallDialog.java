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
// $Id: JConduitInstallDialog.java,v 1.3 2003/06/16 07:01:05 dingodave Exp $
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
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/06/16 07:01:05 $.
 * @version $Revision: 1.3 $
 */

public class JConduitInstallDialog extends JDialog implements java.awt.event.ActionListener {
    private static java.util.Properties stdjconduits = null;
    private JConduitRadioButton conduitbuttons[] = null;
    private java.util.Map conduitmap = null;
    
    private static ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Client.Resources.Text.JSyncManClientResources");
    private JLabel directionLabel = new JLabel(rb.getString("conduit.dlg.directuser"));
    JButton okButton      = new JButton(rb.getString("ok_button"));
    JButton cancelButton  = new JButton(rb.getString("cancel_button"));
    private JRadioButton newentry = null;
    private JTextField entryField = new JTextField();
    
    private String selected = null;
    
    class JConduitRadioButton extends JRadioButton {
       AbstractConduit conduit = null;
       JConduitRadioButton(AbstractConduit conduit) {
          super(conduit.getConduitName());
          this.conduit=conduit;
       } // end-inner-constructor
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
        
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(5, 5, 5, 5);
        cp.add(directionLabel, constraints);
        
        JPanel rbpanel = new JPanel();
        rbpanel.setLayout(layout);
        
        ButtonGroup bg = new ButtonGroup();

        getJConduitResources();
        
        int row = 0;
        try {
            conduitbuttons = new JConduitRadioButton[stdjconduits.size()];
            conduitmap = new java.util.HashMap();
            for (int i = 0; i < stdjconduits.size(); i++, row++) {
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
                constraints.gridy = row;
                constraints.insets = new Insets(0, 0, 0, 0);
                constraints.fill = GridBagConstraints.HORIZONTAL;
                constraints.anchor = GridBagConstraints.NORTHWEST;
                rbpanel.add(conduitbuttons[i], constraints);
            }
        }
        catch (NullPointerException exc) {
            System.err.println("No Standard Conduits found\n" + exc);
            constraints.gridx = 0;
            constraints.gridy = row++;
            constraints.gridwidth = 2;
            constraints.insets = new Insets(10, 10, 10, 10);
            rbpanel.add(new JLabel(rb.getString("conduit.dlg.noentry")), constraints);
            rbpanel.setPreferredSize(new Dimension(400, (int)cp.getPreferredSize().getHeight()+30));
        }

        JPanel otherPanel = new JPanel(new GridBagLayout());
        GridBagConstraints otherconstraints = new GridBagConstraints();

        newentry = new JRadioButton(rb.getString("conduit.dlg.newentry"));
        bg.add(newentry);
        conduitmap.put(newentry, rb.getString("conduit.dlg.enternewconduit"));

        newentry.addActionListener(this);

        otherconstraints.gridx = 0;
        otherconstraints.gridy = 0;
        otherconstraints.insets = new Insets(0, 0, 0, 0);
        otherconstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        otherconstraints.anchor = GridBagConstraints.NORTHWEST;
        otherPanel.add(newentry, otherconstraints);

        entryField.getPreferredSize().setSize(200, entryField.getPreferredSize().getHeight());
        
        otherconstraints.gridx = 1;
        otherconstraints.gridy = 0;
        otherconstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        otherconstraints.weightx = 1.0;
        otherconstraints.anchor = GridBagConstraints.NORTHWEST;
        otherPanel.add(entryField, otherconstraints);

        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 1.0;
        constraints.insets = new Insets(0, 0, 0, 0);
        constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        rbpanel.add(otherPanel, constraints);

        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.insets = new Insets(5, 5, 0, 5);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        cp.add(rbpanel, constraints);
        
        final JDialog temp = this;
        JPanel btnPanel=new JPanel();
        btnPanel.setLayout(new FlowLayout());
        btnPanel.add(okButton);
        
        btnPanel.add(cancelButton);
//        cancelButton.addActionListener(new ActionListener() {
//            public void actionPerformed(ActionEvent e) {
//                ((JDialog)((JButton)e.getSource()).getParent()).dispose();
//            }
//        });
        
        constraints.gridx = 0;
        constraints.gridy = 3;
        cp.add(btnPanel, constraints);
        
        pack();
        
        Rectangle rect=getBounds();
        Dimension dimension = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        setBounds((dimension.width - rect.width) / 2, (dimension.height - rect.height) / 2, rect.width, rect.height);
    } // end-method
    
    // --------------------------------------------------------------------------

    protected boolean checkConduit(String name) {
        boolean result = false;
        try {
            Class testclass = Class.forName(name);
            System.err.println("Loading " + name);
            result = true;
        }
        catch (ExceptionInInitializerError err) {
            System.err.println("Error in Initializer for " + name);
            err.printStackTrace(System.err);
        }
        catch (LinkageError err) {
            System.err.println("Error in linkage for " + name + "\nPossible missing class");
            err.printStackTrace(System.err);
        }
        catch (ClassNotFoundException exc) {
            System.err.println("Class not found: " + name);
            exc.printStackTrace(System.err);
        }
        
        return result;
    }
    
    // --------------------------------------------------------------------------
    
    protected void getJConduitResources() {
        try {
            stdjconduits = new java.util.Properties();
            java.io.FileInputStream in = new java.io.FileInputStream(Synchronizer.getHomeDirectory() + System.getProperty("file.separator") + "jsyncman_known_jconduits.properties");
            stdjconduits.load(in);
            in.close();
            
            for (int i = 0; i < stdjconduits.size(); i++) {
                String name = stdjconduits.getProperty(new String("JCONDUIT." + i));
                if (!checkConduit("org.jSyncManager.Conduit."+name+"."+name))
                {
                    stdjconduits.remove(conduitbuttons[i]);
                }
            }
            if (stdjconduits.size() <= 0) {
                createStdJConduitResources();
            }
        }
        catch (java.lang.NullPointerException exc) {
            System.err.println(exc);
            createStdJConduitResources();
        }
        catch (java.io.FileNotFoundException exc) {
            System.err.println(exc);
            createStdJConduitResources();
        }
        catch (java.io.IOException exc) {
            System.err.println(exc);
            createStdJConduitResources();
        }
    }
    
    // --------------------------------------------------------------------------
    
    protected void createStdJConduitResources() {
        String proptext[] = {
            "Alerter", 
            "Deleter", 
            "Email", 
            "Installer", 
            "TextDump",
            "NotepadViewer"
        };
        stdjconduits = new java.util.Properties();
        
        for (int i = 0; i < proptext.length; i++) {
            stdjconduits.put(new String("JCONDUIT." + i), proptext[i]);
        }

        setJConduitResources();
    }
    
    // --------------------------------------------------------------------------

    protected void setJConduitResources() {
        try {
            java.io.FileOutputStream out = new java.io.FileOutputStream(System.getProperty("user.home") + System.getProperty("file.separator") + ".jsyncmanager/jsyncman_known_jconduits.properties");
            stdjconduits.store(out, "Pre-existing Known JConduits");
            out.flush();
            out.close();
        }
        catch (java.io.FileNotFoundException exc) {
            System.err.println(exc);
        }
        catch (java.io.IOException exc) {
            System.err.println(exc);
        }
    }
    
    // --------------------------------------------------------------------------
    
    public static void main(String args[]) {
        JDialog tmp = new JConduitInstallDialog(new JDialog());
        tmp.setVisible(true);
        System.exit(0);
    }
    
    // end-static-method
    
    // --------------------------------------------------------------------------
    
    /** Getter for property conduitmap.
     * @return Value of property conduitmap.
     *
     */
    public java.util.Map getConduitmap() {
        return conduitmap;
    }
    
    
    // --------------------------------------------------------------------------
    
    /** Setter for property conduitmap.
     * @param conduitmap New value of property conduitmap.
     *
     */
    public void setConduitmap(java.util.Map conduitmap) {
        this.conduitmap = conduitmap;
    }
    
    
    // --------------------------------------------------------------------------
    
    /** Find selected radio button and return JButton object's text
     * @return Value of property selected.
     *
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
                       t.printStackTrace(System.err);
                       return null;
                    } /* endcatch */
                }
                else {
                    ret = ((JConduitRadioButton)tmpbtn).conduit;
                }
                break;
            }
        }
        return ret;
    }
    
    // --------------------------------------------------------------------------
    
    /** Getter for property newentry.
     * @return Value of property newentry.
     *
     */
    public javax.swing.JRadioButton getNewentry() {
        return newentry;
    }
    
    // --------------------------------------------------------------------------
    
    /** Getter for property entryField.
     * @return Value of property entryField.
     *
     */
    public javax.swing.JTextField getEntryField() {
        return entryField;
    }
    
    public void actionPerformed(ActionEvent e) {
        entryField.setEnabled(newentry.isSelected());
        if (entryField.getText().length() > 0) {
            entryField.setText("");
        }
    }
    
    // ==========================================================================
    
} // end-class

