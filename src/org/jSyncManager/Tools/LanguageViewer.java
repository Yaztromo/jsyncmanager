// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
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
// $Id: LanguageViewer.java,v 1.3 2002/11/15 14:47:46 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Tools;

import org.jSyncManager.Resources.*;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;

/**
  * A class to view resource bundles in a bunch of languages at once.
  * @author anonymous
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/15 14:47:46 $.
  * @version $Revision: 1.3 $
  */

public class LanguageViewer {

  public static void main(String args[]) {
    LanguageViewer lv = new LanguageViewer();
  }

  /**
   * 
   */
  private LanguageViewer() {
    /* 
     * We stupidly search for the following hardcoded languages:
     * 
     * JSyncManResources
     * JSyncManResources_de
     * JSyncManResources_eo
     * JSyncManResources_pt_BR
     * 
     * If I were less lazy, I would search the Resources directory for loadable
     * classes.  Oh well, you get what you pay for. :-)
     *
     * In order to add a language, you'll need to add a block of code that
     * mirrors the other languages.
     */

    JFrame mainFrame = new JFrame();
    JTabbedPane tabs = new JTabbedPane();
    Object[] cols = {"Key","Value"};

    /*
     * Build a table and tab for each language, one tab at a time
     */

    /*
     * English!
     */
    JSyncManResources resStrings = (JSyncManResources)ListResourceBundle.getBundle("org.jSyncManager.Resources.JSyncManResources");
    LanguageViewerTable englishTable = new LanguageViewerTable(resStrings.getContents(),cols);
    englishTable.setPreferredScrollableViewportSize(new Dimension(550,300));
    englishTable.setCellSelectionEnabled(false);
    englishTable.setRowSelectionAllowed(true); 
    englishTable.sizeColumnsToFit(JTable.AUTO_RESIZE_LAST_COLUMN);
    JScrollPane englishScroller = new JScrollPane(englishTable);
    englishScroller.setPreferredSize(new Dimension(550,300));
    tabs.add(resStrings.getString("Language"),englishScroller);

    /*
     * German!
     */
    JSyncManResources_de deStrings = (JSyncManResources_de)ListResourceBundle.getBundle("org.jSyncManager.Resources.JSyncManResources_de");
    JTable deTable = new JTable(deStrings.getContents(),cols);
    deTable.setPreferredScrollableViewportSize(new Dimension(550,300));
    deTable.setCellSelectionEnabled(false);
    deTable.setRowSelectionAllowed(true);
    JScrollPane deScroller = new JScrollPane(deTable);
    deScroller.setPreferredSize(new Dimension(550,300));
    tabs.add(deStrings.getString("Language"),deScroller);

    /*
     * Esperanto!
     */
    JSyncManResources_eo eoStrings = (JSyncManResources_eo)ListResourceBundle.getBundle("org.jSyncManager.Resources.JSyncManResources_eo");
    JTable eoTable = new JTable(eoStrings.getContents(),cols);
    eoTable.setPreferredScrollableViewportSize(new Dimension(550,300));
    eoTable.setCellSelectionEnabled(false);
    eoTable.setRowSelectionAllowed(true);
    JScrollPane eoScroller = new JScrollPane(eoTable);
    eoScroller.setPreferredSize(new Dimension(550,300));
    tabs.add(eoStrings.getString("Language"),eoScroller);

    /*
     * Brazilian Portugese!
     */
    JSyncManResources_pt_BR pt_BRStrings = (JSyncManResources_pt_BR)ListResourceBundle.getBundle("org.jSyncManager.Resources.JSyncManResources_pt_BR");
    JTable pt_BRTable = new JTable(pt_BRStrings.getContents(),cols);
    pt_BRTable.setPreferredScrollableViewportSize(new Dimension(550,300));
    pt_BRTable.setCellSelectionEnabled(false);
    pt_BRTable.setRowSelectionAllowed(true);
    JScrollPane pt_BRScroller = new JScrollPane(pt_BRTable);
    pt_BRScroller.setPreferredSize(new Dimension(550,300));
    tabs.add(pt_BRStrings.getString("Language"),pt_BRScroller);

    /*
     * Finally, tidy up the frame and show it.
     */
    mainFrame.getContentPane().add(tabs);
    mainFrame.setTitle(resStrings.getString("jHotSyncTitle")+" Language Viewer");
    mainFrame.addWindowListener(new WindowCloseMonitor());
    mainFrame.pack();
    mainFrame.show();
  }

  public class WindowCloseMonitor extends WindowAdapter {
    public void windowClosing(WindowEvent e) {
      Window w = e.getWindow();
      w.setVisible(false);
      w.dispose();
      System.exit(0);
    }
  }

}