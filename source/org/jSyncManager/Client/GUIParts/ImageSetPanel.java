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
// $Id: ImageSetPanel.java,v 1.7 2003/06/26 02:25:23 yaztromo Exp $
// --------------------------------------------------------------------------


package org.jSyncManager.Client.GUIParts;

import java.awt.*;
import javax.swing.*;

// ==========================================================================

/** The ImageSet Panel class.
  * This class is used to hold a set of images for display.
  * @author Dave BARTMESS &lt;dbartmess@jsyncmanager.org&gt;
  * <br>Last modified by: $Author$ on $Date$.
  * @version $Revision$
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
    
// ==========================================================================

   /** Creates a new ImagePanel object.
     */
   public ImageSetPanel() {
      super();
      initComponents();
   } // end-constructor
    
// ==========================================================================

   /** This method is called from within the constructor to initialize this panel.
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
   } // end-constructor

// --------------------------------------------------------------------------

   private void loadImages() {
      java.net.URL resURL=getClass().getResource("Resources/Images/start.gif");
      if (resURL==null) {
         System.err.println("*** start.gif not loaded!");
         return;
      }
      startSyncIcon=new ImageIcon(resURL);

      resURL=getClass().getResource("Resources/Images/sync.gif");
      if (resURL==null) {
         System.err.println("*** sync.gif not loaded!");
         return;
      }
      midSyncIcon=new ImageIcon(resURL);

      resURL=getClass().getResource("Resources/Images/done.gif");
      if (resURL==null) {
         System.err.println("*** done.gif not loaded!");
         return;
      }
      endSyncIcon=new ImageIcon(resURL);
   } // end-constructor

// --------------------------------------------------------------------------

   /** Sets the start-of-sync images.
     */
   public synchronized void setStartImages() {
      startSyncButton.setEnabled(true);
      midSyncButton.setEnabled(false);
      endSyncButton.setEnabled(false);
      repaint();
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Sets the synchronization images.
     */
   public synchronized void setSyncImages() {
      startSyncButton.setEnabled(false);
      midSyncButton.setEnabled(true);
      repaint();
   } // end-constructor
    
// --------------------------------------------------------------------------

   /** Sets the end-of-sync images.
     */
   public synchronized void setEndImages() {
      midSyncButton.setEnabled(false);
      endSyncButton.setEnabled(true);
      repaint();
   } // end-constructor

// ==========================================================================

} // end-class

