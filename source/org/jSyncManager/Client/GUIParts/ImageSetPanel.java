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
// $Id: gpl_java_source_header.txt,v 1.1 2003/04/23 03:35:23 yaztromo Exp $
// --------------------------------------------------------------------------

/*
 * ImagePanel.java
 *
 * Created on April 22, 2003, 7:28 AM
 */

package org.jSyncManager.Client.GUIParts;

import java.awt.*;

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

    private int width = 40;
    private int height = 40;
    
    private static Image images[] = new Image[6];
    
    private static MediaTracker tracker = null;
    
    private ImagePanel endPanel;
    private ImagePanel midPanel;
    private ImagePanel startPanel;

    /** Creates new form ImagePanel */
    public ImageSetPanel() {
        tracker = new MediaTracker(this);
        initComponents();
        // Wait until all images have loaded
        try {
            tracker.waitForAll();
        }
        catch (java.lang.InterruptedException exc) {
            this.setVisible(false);
        }
    }
    
    /** Creates new form ImagePanel */
    public ImageSetPanel(int width, int height) {
        this.width = width;
        this.height = height;
        tracker = new MediaTracker(this);
        initComponents();
        // Wait until all images have loaded
        try {
            tracker.waitForAll();
        }
        catch (java.lang.InterruptedException exc) {
            this.setVisible(false);
        }
    }
    
    /** This method is called from within the constructor to
     * initialize the form.
     */
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints = null;

        setLayout(new java.awt.GridBagLayout());
        startPanel = new ImagePanel();
        startPanel.setWidth(width);
        startPanel.setHeight(height);
        midPanel = new ImagePanel();
        midPanel.setWidth(width);
        midPanel.setHeight(height);
        endPanel = new ImagePanel();
        endPanel.setWidth(width);
        endPanel.setHeight(height);
        loadImages();
        
        setPreferredSize(new java.awt.Dimension(width+20, height+10));
        
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        add(startPanel, gridBagConstraints);

        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        add(midPanel, gridBagConstraints);

        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        add(endPanel, gridBagConstraints);
    }

    protected void paintComponent(java.awt.Graphics graphics) {
        super.paintComponent(graphics);
    }    
    
    /** Getter for property tracker.
     * @return Value of property tracker.
     *
     */
    public java.awt.MediaTracker getTracker() {
        return tracker;
    }    
    
    /** Setter for property tracker.
     * @param tracker New value of property tracker.
     *
     */
    public void setTracker(java.awt.MediaTracker tracker) {
        this.tracker = tracker;
    }

    public void loadImages() {
        java.net.URL resURL=getClass().getResource("Resources/Images/start.gif");
        if (resURL==null) {
            System.out.println("*** start.gif not loaded!");
            return;
        }
        images[0] = Toolkit.getDefaultToolkit().getImage(resURL);
        getTracker().addImage(images[0], START_NORM);

        resURL=getClass().getResource("Resources/Images/start-dim.gif");
        if (resURL==null) {
            System.out.println("*** start-dim.gif not loaded!");
            return;
        }
        images[1] = Toolkit.getDefaultToolkit().getImage(resURL);
        getTracker().addImage(images[1], START_DIM);

        resURL=getClass().getResource("Resources/Images/sync.gif");
        if (resURL==null) {
            System.out.println("*** sync.gif not loaded!");
            return;
        }
        images[2] = Toolkit.getDefaultToolkit().getImage(resURL);
        getTracker().addImage(images[2], MID_NORM);

        resURL=getClass().getResource("Resources/Images/sync-dim.gif");
        if (resURL==null) {
            System.out.println("*** sync-dim.gif not loaded!");
            return;
        }
        images[3] = Toolkit.getDefaultToolkit().getImage(resURL);
        getTracker().addImage(images[3], MID_DIM);

        resURL=getClass().getResource("Resources/Images/done.gif");
        if (resURL==null) {
            System.out.println("*** done.gif not loaded!");
            return;
        }
        images[4] = Toolkit.getDefaultToolkit().getImage(resURL);
        getTracker().addImage(images[4], END_NORM);

        resURL=getClass().getResource("Resources/Images/done-dim.gif");
        if (resURL==null) {
            System.out.println("*** done-dim.gif not loaded!");
            return;
        }
        images[5] = Toolkit.getDefaultToolkit().getImage(resURL);
        getTracker().addImage(images[5], END_DIM);
        
        setStartImages();
    }

    public void setStartImages() {
        startPanel.setImage(images[START_NORM], new Dimension(width, height));
        midPanel.setImage(images[MID_DIM], new Dimension(width, height));
        endPanel.setImage(images[END_DIM], new Dimension(width, height));
    }
    
    public void setSyncImages() {
        startPanel.setImage(images[START_DIM], new Dimension(width, height));
        midPanel.setImage(images[MID_NORM], new Dimension(width, height));
        endPanel.setImage(images[END_DIM], new Dimension(width, height));
    }
    
    public void setEndImages() {
        startPanel.setImage(images[START_DIM], new Dimension(width, height));
        midPanel.setImage(images[MID_DIM], new Dimension(width, height));
        endPanel.setImage(images[END_NORM], new Dimension(width, height));
    }
    
    /** Getter for property height.
     * @return Value of property height.
     *
     */
    public int getHeight() {
        return height;
    }
    
    /** Setter for property height.
     * @param height New value of property height.
     *
     */
    public void setHeight(int height) {
        this.height = height;
    }
    
    /** Getter for property width.
     * @return Value of property width.
     *
     */
    public int getWidth() {
        return width;
    }
    
    /** Setter for property width.
     * @param width New value of property width.
     *
     */
    public void setWidth(int width) {
        this.width = width;
    }
    
}
