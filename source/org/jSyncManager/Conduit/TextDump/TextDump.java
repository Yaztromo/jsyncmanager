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
// $Id: TextDump.java,v 1.11 2003/04/13 22:48:11 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.TextDump;

import org.jSyncManager.API.Conduit.*;
import org.jSyncManager.API.Protocol.*;
import org.jSyncManager.API.Protocol.Util.*;
import org.jSyncManager.API.Protocol.Util.StdApps.*;
import org.jSyncManager.API.Threads.Synchronizer;
import org.jSyncManager.API.Tools.UnsignedByte;

import java.io.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

// ==========================================================================

/** This jConduit simply dumps the contents of the standard Palm application
 * databases to nicely formatted text files in the users home directory.
 * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
 * @author Last modified by: $Author: yaztromo $.
 * @version $Revision: 1.11 $
 */

public class TextDump extends AbstractConduit {
    protected transient JCheckBox toHRF_CB = null;  // CheckBox for human-readable format
    protected transient JCheckBox toCSV_CB = null;  // CheckBox for comma seperated value format
    protected transient JCheckBox toXML_CB = null;  // CheckBox for XML format
    protected transient JCheckBox toHex_CB = null;  // CheckBox for hex dump format
    protected transient JCheckBox clean_CB = null;  // CheckBox for cleanup database option.
    protected transient JCheckBox showDeleted_CB = null;  // CheckBox show deleted records option
    protected transient JCheckBox showArchived_CB = null; // CheckBox show archived records option
    protected transient JCheckBox dirtyOnly_CB = null;    // CheckBox sync only dirty records option
    protected transient JCheckBox includeSecret_CB = null;   // CheckBox include secret records
    protected transient JCheckBox resetDirty_CB = null;      // CheckBox reset all dirty flags
    
    protected transient JList databaseList = null;  // A JList object to hold the databases for selection
    
    protected transient JPanel dumpTypePanel  = null;  // Used to hold the dump type checkboxes
    protected transient JPanel listPanel      = null;  // Used to hold the database list
    protected transient JPanel optionsPanel   = null;  // Used to hold the sync options
    
    protected transient TitledBorder dumpPanelBorder = null;
    protected transient TitledBorder listPanelBorder = null;
    protected transient TitledBorder optionsPanelBorder = null;
    
    protected transient FileWriter hrffos = null;
    protected transient PrintWriter hrfdos = null;
    protected transient FileWriter csvfos = null;
    protected transient BufferedWriter csvdos = null;
    protected transient FileWriter xmlfos = null;
    //   protected transient XMLWriter xmldos = null;
    protected transient OutputStreamWriter xmldos = null;
    protected transient FileWriter hexfos = null;
    protected transient PrintWriter hexdos = null;
    public static final String DUMP_DIRNAME = "TextDump";
    protected static String[] databases={"AddressDB", "DatebookDB", "ExpenseDB", "MailDB", "MemoDB", "ToDoDB"};
    
    private transient boolean xmlheader = true;
    private transient boolean xmltrailer = false;
    private transient AddressDBXML addressxml = null;
    private transient DateBookDBXML datebookxml = null;
    private transient ToDoListDBXML todolistxml = null;
    private transient MemoDBXML memoxml = null;
    private transient MailDBXML mailxml = null;
    private transient ExpenseDBXML expensexml = null;

    private transient AddressDBCSV addresscsv = null;
    private transient DateBookDBCSV datebookcsv = null;
    private transient ToDoListDBCSV todolistcsv = null;
    private transient MemoDBCSV memocsv = null;
    private transient MailDBCSV mailcsv = null;
    private transient ExpenseDBCSV expensecsv = null;
    // ==========================================================================
    
    /**
     * Create a new AddressTextDump object.
     */
    public TextDump() {
        super();
/*        if (toXML_CB.isSelected()) {
            addressxml = new AddressDBXML();
            datebookxml = new DateBookDBXML();
            todolistxml = new ToDoListDBXML();
            memoxml = new MemoDBXML();
            expensexml = new ExpenseDBXML();
            mailxml = new MailDBXML();
        }
        if (toCSV_CB.isSelected()) {
            addresscsv = new AddressDBCSV();
            datebookcsv = new DateBookDBCSV();
            todolistcsv = new ToDoListDBCSV();
            memocsv = new MemoDBCSV();
            expensecsv = new ExpenseDBCSV();
            mailcsv = new MailDBCSV();
        } */
    } // end-constructor
    
    // ==========================================================================
    
    /** This method is called when this jConduit is given the opportunity to synchronize.
     * @param conduitHandler he handle to the active ConduitHandler to use for synchronization.
     * @exception NotConnectedException thrown if the connection to the Palm is lost.
     */
    
    public void startSync(ConduitHandler conduitHandler, DLPUserInfo user) throws NotConnectedException {
        Object[] databases=databaseList.getSelectedValues();
        AddressAppBlock addrAppBlock=null;
        DLPRecord dlpRec=null;
        byte dbHandle=0;
        int pos;
        StringWriter sw=new StringWriter();
        PrintWriter pw=new PrintWriter(sw, true);
        
        (new File(Synchronizer.getHomeDirectory()+System.getProperty("file.separator")+DUMP_DIRNAME)).mkdirs();
        
        for(int x=0;x<databases.length;x++) {
            try {
                dlpRec=null;
                conduitHandler.postToLog("\n");
                conduitHandler.setStatus("Dumping "+(String)databases[x]);
                openStreams((String)databases[x]);
                
                byte mode=DLPDatabase.READ_MODE;
                if (clean_CB.isSelected()) mode|=DLPDatabase.WRITE_MODE;
                if (includeSecret_CB.isSelected()) mode|=DLPDatabase.SHOW_SECRET;
                
                dbHandle=conduitHandler.openDatabase((String)databases[x], mode);
                conduitHandler.openConduit();
                
                int count=conduitHandler.getOpenDatabaseInfo(dbHandle);
                conduitHandler.postToLog("Database claims "+count+" records.");
                
                DLPBlock appBlock=conduitHandler.getApplicationBlock(dbHandle);
                
                pos=getDBNamePos((String)databases[x]);
                if (pos==0) addrAppBlock=new AddressAppBlock(appBlock);
                
                if (toXML_CB.isSelected()) {
                    xmlheader = true;
                }
                
                for(int i=0;i<count;i++) {
                    dlpRec=conduitHandler.readRecordByIndex(dbHandle, (char)i);
                    if (i == count-1) {
                        xmltrailer = true;
                    }
                    
                    switch(pos) {
                        case 0: AddressRecord addrRec=new AddressRecord(dlpRec);
                        writeRecord(addrRec, dlpRec);
                        break;
                        case 1: DateBookRecord dbRec=new DateBookRecord(dlpRec);
                        writeRecord(dbRec, dlpRec);
                        break;
                        case 2: ExpenseRecord expRec=new ExpenseRecord(dlpRec);
                        writeRecord(expRec, dlpRec);
                        break;
                        case 3: MailRecord mailRec=new MailRecord(dlpRec);
                        writeRecord(mailRec, dlpRec);
                        break;
                        case 4: MemoRecord memoRec=new MemoRecord(dlpRec);
                        writeRecord(memoRec, dlpRec);
                        break;
                        case 5: ToDoListRecord todoRec=new ToDoListRecord(dlpRec);
                        writeRecord(todoRec, dlpRec);
                        break;
                        default:break;
                    }
                }
                    
                switch (pos) {
                    case 0:
                        if (addressxml != null) {
                            addressxml.writeDocument(xmldos);
                        }
                        if (addresscsv != null) {
                            addresscsv.writeDocument(csvdos);
                        }
                        break;
                    case 1:
                        if (datebookxml != null) {
                            datebookxml.writeDocument(xmldos);
                        }
                        if (datebookcsv != null) {
                            datebookcsv.writeDocument(csvdos);
                        }
                        break;
                    case 2:
                        if (expensexml != null) {
                            expensexml.writeDocument(xmldos);
                        }
                        if (expensecsv != null) {
                            expensecsv.writeDocument(csvdos);
                        }
                        break;
                    case 3:
                        if (mailxml != null) {
                            mailxml.writeDocument(xmldos);
                        }
                        if (mailcsv != null) {
                            mailcsv.writeDocument(csvdos);
                        }
                        break;
                    case 4:
                        if (memoxml != null) {
                            memoxml.writeDocument(xmldos);
                        }
                        if (memocsv != null) {
                            memocsv.writeDocument(csvdos);
                        }
                        break;
                    case 5:
                        if (todolistxml != null) {
                            todolistxml.writeDocument(xmldos);
                        }
                        if (todolistcsv != null) {
                            todolistcsv.writeDocument(csvdos);
                        }
                        break;
                }
                
                closeStreams();
                
                if (clean_CB.isSelected()) conduitHandler.cleanupDatabase(dbHandle);
                if (resetDirty_CB.isSelected()) conduitHandler.resetSyncFlags(dbHandle);
                
                conduitHandler.closeDatabase(dbHandle);
            } catch (ConduitHandlerException e) {
                conduitHandler.postToLog("\n1> Caught exception: "+e.toString());
                if (dlpRec!=null) {
                    conduitHandler.postToLog("Failed on record: \n"+dlpRec.toString()+"\n");
                    conduitHandler.postToLog("Record size: "+dlpRec.getData().length+"\n\n");
                    e.printStackTrace();
                }
                try {
                    conduitHandler.closeDatabase(dbHandle);
                } catch (Exception e1) {
                    // Ignore
                }
                continue;
            } catch (Throwable e) {
                e.printStackTrace(pw);
                conduitHandler.postToLog("\nTextDump 2>Caught exception: "+e.toString());
                conduitHandler.postToLog(sw.toString());
                if (dlpRec!=null) {
                    conduitHandler.postToLog("Failed on record: \n"+dlpRec.toString()+"\n");
                    conduitHandler.postToLog("Record size: "+dlpRec.getData().length+"\n\n");
                    e.printStackTrace();
                }
                try {
                    conduitHandler.closeDatabase(dbHandle);
                } catch (Exception e1) {
                    // Ignore
                }
                continue;
            }
        }
        
        try {
            pw.close();
            sw.close();
        } /* endtry */
        catch (Exception e) {
            // Ignore.
        } /* endcatch */
    } // end-method
    
    // --------------------------------------------------------------------------
    /** Retrieves the name of the class to use as the Conduits Resource Bundle.
     * This method should return a String containing the fully-qualified classname
     * of the class to use for this jConduits textual resources.
     * You may return null from this method, however if you do so you're expected to
     * override the getConduitName and getConduitDescription methods to return suitable data.
     * We suggest using Resource Bundles to ensure that your jConduits can be translated to other
     * languages.
     * @return the fully-qualified classname of the class to use as this jConduits resource bundle.
     */
    
    protected String getResourceBundleName() {
        return "org.jSyncManager.Conduit.Resources.Text.TextDumpConduitResources";
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** Constructs a configuration panel for this jConduit.
     * If your jConduit requires user supplied configuration information, you may
     * construct a JPanel here to be associated with your jConduit, which GUI applications can use
     * to display to the user prior to synchronization.  How this panel is accessed will be
     * application specific.  You may return null here to signify that no setting panel is required.
     * @return a JPanel containing whatever configuration widgets your jConduit requires.
     */
    
    protected JPanel constructConfigPanel() {
        JPanel ret = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();

        JLabel dirLabel = new JLabel(getConduitResourceBundle().getString("textdump.dirlabel"));
        JTextField dirField = new JTextField(Synchronizer.getHomeDirectory());
        
        databaseList = new JList(databases);
        databaseList.setAutoscrolls(true);
        databaseList.setVisibleRowCount(Math.min(6, databases.length));
        databaseList.setFixedCellHeight(databaseList.getFontMetrics(databaseList.getFont()).getHeight());
        JScrollPane scrollPane = new JScrollPane(databaseList);
        
        toHRF_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.tohrf"));
        toCSV_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.tocsv"));
        toXML_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.toxml"));
        toHex_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.tohex"));
        clean_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.cleanupdb"));
        showDeleted_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.dumpdeleted"));
        showArchived_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.dumparchived"));
        dirtyOnly_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.dirtyonly"));
        includeSecret_CB = new JCheckBox(getConduitResourceBundle().getString("textdump.incsecret"));
        resetDirty_CB =  new JCheckBox(getConduitResourceBundle().getString("textdump.resetdirty"));
        
        dumpTypePanel  = new JPanel();
        listPanel      = new JPanel();
        optionsPanel   = new JPanel();
        
        dumpPanelBorder=BorderFactory.createTitledBorder(getConduitResourceBundle().getString("textdump.dumpPanelBorder"));
        listPanelBorder=BorderFactory.createTitledBorder(getConduitResourceBundle().getString("textdump.listPanelBorder"));
        optionsPanelBorder=BorderFactory.createTitledBorder(getConduitResourceBundle().getString("textdump.optionsPanelBorder"));
        
        dumpTypePanel.setBorder(dumpPanelBorder);
        listPanel.setBorder(listPanelBorder);
        optionsPanel.setBorder(optionsPanelBorder);
        
        dumpTypePanel.setLayout(new GridBagLayout());
        optionsPanel.setLayout(new GridBagLayout());
        listPanel.setLayout(new GridBagLayout());
//        ret.setLayout(new BorderLayout());
        
        dirField.setEditable(false);
        
        // Not implemented yet -- disable these two options.
        //toCSV_CB.setEnabled(false);
        
        // Setup the panel
        constraints.insets = new Insets(0, 0, 0, 0);
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.weightx = 1.0;
        constraints.weighty = 1.0;
        dumpTypePanel.add(toHRF_CB, constraints);
        constraints.gridy = 1;
        dumpTypePanel.add(toCSV_CB, constraints);
        constraints.gridy = 2;
        dumpTypePanel.add(toXML_CB, constraints);
        constraints.gridy = 3;
        dumpTypePanel.add(toHex_CB, constraints);

        constraints.gridx = 0;
        constraints.gridy = 0;
        optionsPanel.add(dirtyOnly_CB, constraints);
        constraints.gridy = 1;
        optionsPanel.add(resetDirty_CB, constraints);
        constraints.gridy = 2;
        optionsPanel.add(includeSecret_CB, constraints);

        JPanel directoryPanel = new JPanel(new GridBagLayout());
        
        constraints.gridx = 0;
        constraints.gridy = 0;
        directoryPanel.add(dirLabel, constraints);
        constraints.gridx = 1;
        constraints.gridy = 0;
        constraints.weightx = 1.0;
        directoryPanel.add(dirField, constraints);

        constraints.gridx = 0;
        constraints.gridy = 3;
        constraints.gridwidth = 2;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        optionsPanel.add(directoryPanel, constraints);

        constraints.gridwidth = 1;
        constraints.gridx = 1;
        constraints.gridy = 0;
        optionsPanel.add(showDeleted_CB, constraints);
        constraints.gridy = 1;
        optionsPanel.add(showArchived_CB, constraints);
        constraints.gridy = 2;
        optionsPanel.add(clean_CB, constraints);

        constraints.gridx = 0;
        constraints.gridy = 0;
        listPanel.add(scrollPane, constraints);

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.fill = java.awt.GridBagConstraints.BOTH;
        constraints.insets = new java.awt.Insets(5, 0, 5, 0);
        constraints.weightx = 0.5;
        constraints.weighty = 0.0;
        ret.add(dumpTypePanel, constraints);
        constraints.gridx = 1;
        constraints.gridy = 0;
        constraints.fill = java.awt.GridBagConstraints.BOTH;
        constraints.insets = new java.awt.Insets(5, 0, 5, 0);
        constraints.weightx = 0.0;
        constraints.weighty = 1.0;
        ret.add(listPanel, constraints);
        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        constraints.insets = new java.awt.Insets(5, 0, 5, 0);
        constraints.gridwidth = 2;
        constraints.weightx = 0.0;
        constraints.weighty = 0.0;
        ret.add(optionsPanel, constraints);

        return ret;
    } // end-method
    
    // --------------------------------------------------------------------------
    
    protected void writeRecord(DLPRecord record, DLPRecord rawRecord) {
        String seperator = "-----------------------------------------------------------------------------\n";
        
        // Don't write the record if it has been deleted or is flagged as archived.
        if ((rawRecord.checkAttribute(DLPRecord.DELETED) && !showDeleted_CB.isSelected())
        ||(rawRecord.checkAttribute(DLPRecord.ARCHIVED) && !showArchived_CB.isSelected())) return;
        
        // Skip this record if the user has selected to sync dirty records only, and this record isn't dirty.
        if (dirtyOnly_CB.isSelected() && !rawRecord.checkAttribute(DLPRecord.DIRTY)) return;
        
        try {
            if (toHRF_CB.isSelected()) {
                hrfdos.println(seperator);
                hrfdos.println(record.toString());
                hrfdos.flush();
            } /* endif */
        } /* endtry */
        catch (Throwable e) {
            hrfdos.println(e.toString()+"\n");
            e.printStackTrace(hrfdos);
        } /* endcatch */
        
        try {
            if (toXML_CB.isSelected()) {
                if (record.getClass().getName().endsWith("AddressRecord")) {
                    if (addressxml == null) {
                        addressxml = new AddressDBXML();
                    }
                    addressxml.insertRecord((AddressRecord)record);
                }
                if (record.getClass().getName().endsWith("MemoRecord")) {
                    if (memoxml == null) {
                        memoxml = new MemoDBXML();
                    }
                    memoxml.insertRecord((MemoRecord)record);
                }
                if (record.getClass().getName().endsWith("MailRecord")) {
                    if (mailxml == null) {
                        mailxml = new MailDBXML();
                    }
                    mailxml.insertRecord((MailRecord)record);
                }
                if (record.getClass().getName().endsWith("DateBookRecord")) {
                    if (datebookxml == null) {
                        datebookxml = new DateBookDBXML();
                    }
                    datebookxml.insertRecord((DateBookRecord)record);
                }
                if (record.getClass().getName().endsWith("ToDoListRecord")) {
                    if (todolistxml == null) {
                        todolistxml = new ToDoListDBXML();
                    }
                    todolistxml.insertRecord((ToDoListRecord)record);
                }
                if (record.getClass().getName().endsWith("ExpenseRecord")) {
                    if (expensexml == null) {
                        expensexml = new ExpenseDBXML();
                    }
                    expensexml.insertRecord((ExpenseRecord)record);
                }
                
                xmldos.flush();
            } /* endif */
            
            if (toCSV_CB.isSelected()) {
                if (record.getClass().getName().endsWith("AddressRecord")) {
                    if (addresscsv == null) {
                        addresscsv = new AddressDBCSV();
                    }
                    addresscsv.insertRecord((AddressRecord)record);
                }
                if (record.getClass().getName().endsWith("DateBookRecord")) {
                    if (datebookcsv == null) {
                        datebookcsv = new DateBookDBCSV();
                    }
                    datebookcsv.insertRecord((DateBookRecord)record);
                }
                if (record.getClass().getName().endsWith("ExpenseRecord")) {
                    if (expensecsv == null) {
                        expensecsv = new ExpenseDBCSV();
                    }
                    expensecsv.insertRecord((ExpenseRecord)record);
                }
                if (record.getClass().getName().endsWith("MemoRecord")) {
                    if (memocsv == null) {
                        memocsv = new MemoDBCSV();
                    }
                    memocsv.insertRecord((MemoRecord)record);
                }
                if (record.getClass().getName().endsWith("MailRecord")) {
                    if (mailcsv == null) {
                        mailcsv = new MailDBCSV();
                    }
                    mailcsv.insertRecord((MailRecord)record);
                }
                if (record.getClass().getName().endsWith("ToDoListRecord")) {
                    if (todolistcsv == null) {
                        todolistcsv = new ToDoListDBCSV();
                    }
                    todolistcsv.insertRecord((ToDoListRecord)record);
                }
            } /* endif */
        } /* endtry */
        catch (Throwable e) {
            try {
                if (toXML_CB.isSelected()) {
                    xmldos.write(e.toString()+"\n");
                    e.printStackTrace(new java.io.PrintWriter(xmldos));
                }
                if (toCSV_CB.isSelected()) {
                    csvdos.write(e.toString()+"\n");
                    e.printStackTrace(new java.io.PrintWriter(csvdos));
                }
            }
            catch (IOException exc) {
                // do nothing
            }
        } /* endcatch */
        
        try {
            if (toHex_CB.isSelected()) {
                hexdos.println(seperator);
                hexdos.println(rawRecord.toString());
                hexdos.flush();
            } /* endif */
        } /* endtry */
        catch (Throwable e) {
            hexdos.println(e.toString()+"\n");
            e.printStackTrace(hexdos);
        } /* endcatch */
    } // end-method
    
    // --------------------------------------------------------------------------
    
    protected void openStreams(String rootName) throws IOException {
        String s1 = System.getProperty("file.separator");
        
        if (toHRF_CB.isSelected()) {
            hrffos=new FileWriter(Synchronizer.getHomeDirectory()+s1+DUMP_DIRNAME+s1+rootName+".TXT");
            hrfdos=new PrintWriter(hrffos);
        } /* endif */
        
        if (toCSV_CB.isSelected()) {
            csvfos=new FileWriter(Synchronizer.getHomeDirectory()+s1+DUMP_DIRNAME+s1+rootName+".CSV");
            csvdos=new BufferedWriter(csvfos);
        } /* endif */
        
        if (toXML_CB.isSelected()) {
            xmlfos=new FileWriter(Synchronizer.getHomeDirectory()+s1+DUMP_DIRNAME+s1+rootName+".XML");
            //      xmldos=new XMLWriter(xmlfos);
            xmldos = new OutputStreamWriter(new FileOutputStream(Synchronizer.getHomeDirectory()+s1+DUMP_DIRNAME+s1+rootName+".XML"));
        } /* endif */
        
        if (toHex_CB.isSelected()) {
            hexfos=new FileWriter(Synchronizer.getHomeDirectory()+s1+DUMP_DIRNAME+s1+rootName+".HEX");
            hexdos=new PrintWriter(hexfos);
        } /* endif */
    } // end-method
    
    // --------------------------------------------------------------------------
    
    //protected void openStreams(XMLWriter out) throws FileNotFoundException {
    protected void openStreams(OutputStreamWriter out) throws FileNotFoundException {
        if (toHRF_CB.isSelected()) {
            hrfdos=new PrintWriter(out);
        } /* endif */
        
        if (toCSV_CB.isSelected()) {
            csvdos=new BufferedWriter(out);
        } /* endif */
        
        if (toXML_CB.isSelected()) {
            //      xmldos=new XMLWriter(out);
            xmldos = out;
        } /* endif */
        
        if (toHex_CB.isSelected()) {
            hexdos=new PrintWriter(out);
        } /* endif */
    } // end-method
    
    // --------------------------------------------------------------------------
    
    protected void closeStreams() throws IOException {
        if (toHRF_CB.isSelected()) {
            hrfdos.close();
            //      hrffos.close();
            hrfdos=null;
            //      hrffos=null;
        } /* endif */
        
        if (toCSV_CB.isSelected()) {
            csvdos.close();
            //      csvfos.close();
            csvdos=null;
            //      csvfos=null;
        } /* endif */
        
        if (toXML_CB.isSelected()) {
            xmldos.close();
            //      xmlfos.close();
            xmldos=null;
            //      xmlfos=null;
        } /* endif */
        
        if (toHex_CB.isSelected()) {
            hexdos.flush();
            hexdos.close();
            //      hexfos.close();
            hexdos=null;
            //      hexfos=null;
        } /* endif */
    } // end-method
    
    // --------------------------------------------------------------------------
    
    /** This method returns the integer position for the specified database in the database array.
     * @param dbName the name of the database.
     * @return the databases position in the databases array.
     */
    
    private int getDBNamePos(String dbName) {
        for (int i=0;i<databases.length;i++) if (databases[i].equals(dbName)) return i;
        return -1;
    } // end-method
    
    // ==========================================================================
    
} // end-class
