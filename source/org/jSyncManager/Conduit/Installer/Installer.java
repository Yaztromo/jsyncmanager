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
// $Id: Installer.java,v 1.5 2003/06/16 04:27:02 dingodave Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.Installer;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Conduit.ConduitHandler;
import org.jSyncManager.API.Conduit.ConduitHandlerException;
import java.awt.Component;
import java.io.*;
import java.net.URL;
import java.util.Vector;
import org.jSyncManager.API.Protocol.NotConnectedException;
import org.jSyncManager.API.Conduit.AbstractConduit;
import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import javax.swing.filechooser.FileFilter;

/** A jConduit used to install PRC and PDB files.
 * This jConduit allows the user to install PRC and PDB files from
 * either a local or network filesystem, or via a specified URL.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * <br>Last modified by: $Author: dingodave $ on $Date: 2003/06/16 04:27:02 $.
 * @version $Revision: 1.5 $
 */

// ==========================================================================

public class Installer extends AbstractInstaller implements ActionListener {
    private Vector dbList=null;
    private transient JButton addFromDisk=null;
    private transient JButton addFromURL=null;
    private transient JButton removeDB=null;
    private transient JList dblist=null;
    private transient DefaultListModel dlm=null;
    private transient JDialog loadFromURLDlg=null;
    private transient JButton urlOkButton=null;
    private transient JButton urlCancelButton=null;
    private transient JTextField urlEntryField=null;
    
    class DatabaseFileFilter extends FileFilter {
        public boolean accept(File file) {
            // Accept only PRC and PDB files
            if (file.getName().toUpperCase().endsWith("PRC")
            || file.getName().toUpperCase().endsWith("PDB")
            || file.isDirectory()) {
                return true;
            } else {
                return false;
            } /* endif */
        } // end-method
        
        public String getDescription() {
            return getChooserDescription();
        } // end-method
    } // end-class
    
    private transient DatabaseFileFilter dbFileFilter=null;
    
    // ==========================================================================
    
    public Installer() {
        dbList = new Vector();
    } // end-constructor
    
    // ==========================================================================
    
    private void addDBFromFile(File file) {
        try {
            DLPDatabase dlpdatabase = DLPDatabase.importFromFile(file);
            dbList.addElement(dlpdatabase);
            dlm.addElement(dlpdatabase.getDatabaseInfo().getName());
        } catch(DatabaseFormatException databaseformatexception) {
            System.err.println(getConduitResourceBundle().getString("installer.dbopenerror") + databaseformatexception.toString());
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    private void addDBFromURL(URL url) {
        try {
            DLPDatabase dlpdatabase = DLPDatabase.importFromURL(url);
            dbList.addElement(dlpdatabase);
            dlm.addElement(dlpdatabase.getDatabaseInfo().getName());
        } catch(DatabaseFormatException databaseformatexception) {
            System.err.println(getConduitResourceBundle().getString("installer.dbopenerror") + databaseformatexception.toString());
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /**
     * Insert the method's description here.
     * Creation date: (02-09-23 18:46:12)
     * @return byte
     */
    public byte getPriority() {
        return (byte)-127;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    public void removeDatabase(String s) {
        for(int i = 0; i < dbList.size(); i++) {
            if(((DLPDatabase)dbList.elementAt(i)).getDatabaseInfo().getName().equals(s)) {
                dbList.removeElementAt(i);
            }
        }
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Retrieves the name of the class to use as the Conduits Resource Bundle.
     * @return the fully-qualified classname of the class to use as this jConduits resource bundle.
     */
    
    protected String getResourceBundleName() {
        return "org.jSyncManager.Conduit.Resources.Text.InstallerConduitResources";
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Constructs a configuration panel for this jConduit.
     * @return a JPanel containing the configuration widgets for the Installer jConduit.
     */
    
    protected JPanel constructConfigPanel() {
        // Init our components
        JPanel ret=null;
        JLabel topLabel=null;
        JScrollPane scrollPane=null;
        JPanel buttonPanel=null;
        
        ret=new JPanel();
        topLabel=new JLabel(getConduitResourceBundle().getString("installer.toplabel"));
        dlm=new DefaultListModel();
        dblist=new JList(dlm);
        scrollPane = new JScrollPane(dblist);
        buttonPanel=new JPanel();
        addFromDisk=new JButton(getConduitResourceBundle().getString("installer.addfromdisk"));
        addFromURL=new JButton(getConduitResourceBundle().getString("installer.addfromURL"));
        removeDB=new JButton(getConduitResourceBundle().getString("installer.removedb"));
        
        // Init our layouts
        //   ret.setLayout(new BorderLayout());
        ret.setLayout(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        buttonPanel.setLayout(new FlowLayout());
        
        // Init the button listeners
        addFromDisk.addActionListener(this);
        addFromURL.addActionListener(this);
        removeDB.addActionListener(this);
        
        // Put the components into their panels
        buttonPanel.add(addFromDisk);
        buttonPanel.add(addFromURL);
        buttonPanel.add(removeDB);
        
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(5, 0, 0, 5);
        constraints.weightx = 0.0;
        constraints.weighty = 0.0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
//        ret.add(topLabel, BorderLayout.NORTH);
        ret.add(topLabel, constraints);
        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.insets = new Insets(5, 0, 0, 5);
        constraints.weighty = 1.0;
        constraints.weighty = 1.0;
        constraints.fill = GridBagConstraints.BOTH;
//        ret.add(scrollPane, BorderLayout.CENTER);
        ret.add(scrollPane, constraints);
        constraints.gridx = 0;
        constraints.gridy = 2;
        constraints.insets = new Insets(5, 0, 5, 5);
        constraints.weightx = 0.1;
        constraints.weighty = 0.1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
//        ret.add(buttonPanel, BorderLayout.SOUTH);
        ret.add(buttonPanel, constraints);
        
        // Done!
        return ret;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Implementation of ActionListener.actionPerformed(ActionEvent).
     * Whenever one of the config buttons is pressed, this method will be called.
     * @param e the incoming action event.
     */
    
    public void actionPerformed(ActionEvent e) {
        Object source=e.getSource();
        
        if (source==addFromDisk) {
            // Bring up a file dialog, and get the selected file
            JFileChooser chooser=new JFileChooser();
            if (dbFileFilter==null) dbFileFilter=new DatabaseFileFilter();
            chooser.setFileFilter(dbFileFilter);
            int ret_val=chooser.showOpenDialog(getConfigurationPanel());
            
            if (ret_val==JFileChooser.APPROVE_OPTION) {
                // Get the file object selected, and attempt to load it.
                File selected=chooser.getSelectedFile();
                addDBFromFile(chooser.getSelectedFile());
            } /* endif */
            return;
        } /* endif */
        
        if (source==addFromURL) {
            // Bring up the add from URL input dialog.
            getLoadFromURLDialog().setVisible(true);
            return;
        } /* endif */
        
        if (source==removeDB) {
            // Remove the selected database.
            int index=dblist.getSelectedIndex();
            if (index==-1) return;
            String dbname=(String)dlm.getElementAt(index);
            dlm.remove(index);
            removeDatabase(dbname);
            return;
        } /* endif */
        
        if (source==urlOkButton) {
            // User hit "Ok" on the URL selection dialog.
            try {
                addDBFromURL(new URL(urlEntryField.getText()));
            } /* endtry */
            catch (Throwable t) {
                // Eventually we should display an error dialog.  But for now, do nothing.
                // We get here if the entry field has no text, if the URL is invalid, or if any errors occur.
            } finally {
                // Hide the dialog
                getLoadFromURLDialog().setVisible(false);
            } /* endcatch */
            return;
        } /* endif */
        
        if (source==urlCancelButton) {
            // User hit "Ok" on the URL selection dialog.
            getLoadFromURLDialog().setVisible(false);
            return;
        } /* endif */
        
    } // end-method
    
    // --------------------------------------------------------------------------
    
    private JDialog getLoadFromURLDialog() {
        //urlEntryField=null;
        
        if (loadFromURLDlg==null) {
            // Init the dialog.
            urlOkButton=new JButton(getConduitResourceBundle().getString("installer.urldlg.okbtn"));
            urlCancelButton=new JButton(getConduitResourceBundle().getString("installer.urldlg.cancelbtn"));
            JLabel urlLabel=new JLabel(getConduitResourceBundle().getString("installer.urldlg.label"));
            urlEntryField=new JTextField();
            loadFromURLDlg=new JDialog();
            loadFromURLDlg.setLocationRelativeTo(getConfigurationPanel());
            loadFromURLDlg.setTitle(getConduitResourceBundle().getString("installer.urldlg.title"));
            
            // Setup button panel
            JPanel btnPane=new JPanel();
            btnPane.setLayout(new FlowLayout());
            btnPane.add(urlOkButton);
            btnPane.add(urlCancelButton);
            
            // Add the button listener
            urlOkButton.addActionListener(this);
            urlCancelButton.addActionListener(this);
            
            // Setup dialog
            loadFromURLDlg.getContentPane().setLayout(new BorderLayout());
            loadFromURLDlg.getContentPane().add(urlLabel, BorderLayout.NORTH);
            loadFromURLDlg.getContentPane().add(urlEntryField, BorderLayout.CENTER);
            loadFromURLDlg.getContentPane().add(btnPane, BorderLayout.SOUTH);
            
            // Pack it up
            loadFromURLDlg.pack();
        } /* endif */
        
        return loadFromURLDlg;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Determines wether or not this database should be installed.
     * This implementation will attempt to install all the databases, and thus always returns <b>true</b>
     * @param db the database object to be installed.
     * @param handler the ConduitHandler object for this sync (so you can check handheld data if necessary)
     * @param user the DLPUserInfo object for the currently syncing user.
     * @return <b>true</b>.  Always :).
     */
    
    protected boolean isDatabaseInstallAllowed(DLPDatabase db, ConduitHandler handler, DLPUserInfo user) {
        return true;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** A method to clear the database list vector.
     */
    
    protected void clearDatabaseList() {
        dbList.removeAllElements();
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** A method to handle when a database is to be installed.
     * We'll just tell the user that we're installing the specified database.
     * @param db the database that is about to be installed.
     */
    
    protected void installingDatabase(DLPDatabase db, ConduitHandler handler) {
        handler.setStatus(getConduitResourceBundle().getString("installer.writingdb") + db.getDatabaseInfo().getName());
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** A method to handle when a database is to be skipped (ie: not installed).
     * This jConduit never skips installing a database, thus this jConduit has a null implementation
     * for this method.
     * @param db the database that is about to be skipped.
     */
    
    protected void skippingDatabase(DLPDatabase db, ConduitHandler handler) {
        return;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** A method to handle when an exception is encountered while trying to install a database.
     * You may use this method to provide an alert to the user when the installation of a database
     * is aborted due to a ConduitHandlerException.  You may refer to the exception to determine why
     * the exception occurred, and to then display a message to the user.
     * @param db the database that was being installed when the exception occurred.
     */
    
    protected void exceptionInstallingDatabase(DLPDatabase db, ConduitHandler handler, ConduitHandlerException e) {
        handler.postToLog(getConduitResourceBundle().getString("installer.instdberror") + e.toString());
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Returns a list of databases to be installed to the handheld at sync time.
     * @return an array of DLPDatabas objects.
     * @see org.jSyncManager.API.Protocol.Util.DLPDatabase
     */
    
    protected DLPDatabase[] getDatabaseList() {
        DLPDatabase[] dbArray=new DLPDatabase[dbList.size()];
        for (int i=0;i<dbList.size();i++) {
            dbArray[i]=(DLPDatabase)dbList.elementAt(i);
        } /* endfor */
        return dbArray;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Gets the description for the file chooser dialog.
     * This is here to satisfy those compiling under Java 1.1, as the previous
     * direct retreival of this in the inner class confused the 1.1 Java compiler.
     * @return the title to use for the file chooser dialog.
     */
    
    private String getChooserDescription() {
        return getConduitResourceBundle().getString("installer.chooser.description");
    } // end-method
    
    // ==========================================================================
    
} // end-class
