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
public class ImagePanel extends javax.swing.JPanel {
    private Image image = null;
    private int width = 40;
    private int height = 40;
    
    /** Creates new form ImagePanel */
    public ImagePanel() {
        initComponents();
    }
    
    /** This method is called from within the constructor to
     * initialize the form.
     */
    private void initComponents() {
        setLayout(new java.awt.BorderLayout());
    }

    protected void paintComponent(java.awt.Graphics graphics) {
        graphics.drawImage(image,0,0, this);
    }
    
    public void setImage(Image newimage, Dimension dim) {
        this.image = newimage.getScaledInstance((int)dim.getWidth(), (int)dim.getHeight(), Image.SCALE_DEFAULT);
        repaint();
    }

    public void setImage(Image newimage) {
        this.image = newimage.getScaledInstance(getWidth(), getHeight(), Image.SCALE_DEFAULT);
        repaint();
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
    
    /** Getter for property image.
     * @return Value of property image.
     *
     */
    public java.awt.Image getImage() {
        return image;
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
