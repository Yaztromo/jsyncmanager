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
// $Id: ImageSetPanel.java,v 1.4 2003/05/01 18:58:21 yaztromo Exp $
// --------------------------------------------------------------------------

/*
 * ImagePanel.java
 *
 * Created on April 22, 2003, 7:28 AM
 */

package org.jSyncManager.Client.GUIParts;

import java.awt.*;
import javax.swing.*;

/**
 *
 * @author  dingodave
 */
public class ImageSetPanel extends javax.swing.JPanel {
    private static final int START_NORM = 0;
    private static final int START_DIM = 1;
    private static final int MID_NORM = 2;
    private static final int MID_DIM = 3;
    private static final int END_NORM = 4;
    private static final int END_DIM = 5;

    private JButton startSyncButton = null;
    private JButton midSyncButton = null;
    private JButton endSyncButton = null;
    private ImageIcon startSyncIcon = null;
    private ImageIcon midSyncIcon = null;
    private ImageIcon endSyncIcon = null;
    
    /** Creates new form ImagePanel */
    public ImageSetPanel() {
        super();
        initComponents();
    }
    
    /** This method is called from within the constructor to
     * initialize the form.
     */
    private void initComponents() {
        loadImages();

        startSyncButton = new JButton(startSyncIcon);
        midSyncButton = new JButton(midSyncIcon);
        endSyncButton = new JButton(endSyncIcon);

        startSyncButton.setBorderPainted(false);
        midSyncButton.setBorderPainted(false);
        endSyncButton.setBorderPainted(false);
        
        add(startSyncButton);
        add(midSyncButton);
        add(endSyncButton);
        setStartImages();
    }

    private void loadImages() {
        java.net.URL resURL=getClass().getResource("Resources/Images/start.gif");
        if (resURL==null) {
            System.out.println("*** start.gif not loaded!");
            return;
        }
        startSyncIcon=new ImageIcon(resURL);

        resURL=getClass().getResource("Resources/Images/sync.gif");
        if (resURL==null) {
            System.out.println("*** sync.gif not loaded!");
            return;
        }
        midSyncIcon=new ImageIcon(resURL);

        resURL=getClass().getResource("Resources/Images/done.gif");
        if (resURL==null) {
            System.out.println("*** done.gif not loaded!");
            return;
        }
        endSyncIcon=new ImageIcon(resURL);
    }

    public synchronized void setStartImages() {
        startSyncButton.setEnabled(true);
        midSyncButton.setEnabled(false);
        endSyncButton.setEnabled(false);
        repaint();
    }
    
    public synchronized void setSyncImages() {
        startSyncButton.setEnabled(false);
        midSyncButton.setEnabled(true);
        repaint();
    }
    
    public synchronized void setEndImages() {
        midSyncButton.setEnabled(false);
        endSyncButton.setEnabled(true);
        repaint();
    }
}
