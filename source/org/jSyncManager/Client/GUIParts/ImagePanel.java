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
