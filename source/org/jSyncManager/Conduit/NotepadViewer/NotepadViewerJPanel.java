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
// $Id: NotepadViewerJPanel.java,v 1.4 2003/06/26 02:25:23 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.NotepadViewer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.util.*;
import org.jSyncManager.API.Protocol.Util.StdApps.NotepadRecord;

// ==========================================================================

/** 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $.
  * @version $Revision: 1.4 $
  */

final class NotepadViewerJPanel extends JPanel implements ActionListener {
   private ResourceBundle rb = ResourceBundle.getBundle("org.jSyncManager.Conduit.Resources.Text.NotepadViewerConduitResources");
   private JButton nextButton = null;
   private JButton prevButton = null;
   private JLabel titleLabel = null;
   private JLabel title = null;
   private JLabel creationTimeLabel = null;
   private JLabel creationTime = null;
   private JLabel modificationTimeLabel = null;
   private JLabel modificationTime = null;
   private JLabel alarmTimeLabel = null;
   private JLabel alarmTime = null;
   private JLabel imageNumLabel = null;
   private JLabel imageNum = null;
   private JPanel buttonPanel = null;
   private JPanel infoPanel = null;
   private Vector images = new Vector();
   private int currentImage = -1;
   private ImagePanel imgPanel=null;

// ==========================================================================

   public NotepadViewerJPanel() {
      super();

      // Put together the panel here.
   
      // Init the parts
      nextButton = new JButton(rb.getString("notepadviewer.jpanel.next"));
      prevButton = new JButton(rb.getString("notepadviewer.jpanel.prev"));
      titleLabel = new JLabel(rb.getString("notepadviewer.jpanel.titlelabel"));
      creationTimeLabel = new JLabel(rb.getString("notepadviewer.jpanel.creationtimelabel"));
      modificationTimeLabel = new JLabel(rb.getString("notepadviewer.jpanel.modificationtimelabel"));
      alarmTimeLabel = new JLabel(rb.getString("notepadviewer.jpanel.alarmtimelabel"));
      imageNumLabel = new JLabel(rb.getString("notepadviewer.jpanel.imgnumlabel"));

      title = new JLabel();
      creationTime = new JLabel();
      modificationTime = new JLabel();
      alarmTime = new JLabel();

      prevButton.setEnabled(false);
      nextButton.setEnabled(false);

      infoPanel = new JPanel();
      imgPanel = new ImagePanel();
      buttonPanel = new JPanel();

      infoPanel.setLayout(new GridLayout(0, 2));
      buttonPanel.setLayout(new FlowLayout());

      infoPanel.add(titleLabel);
      infoPanel.add(title);
      infoPanel.add(creationTimeLabel);
      infoPanel.add(creationTime);
      infoPanel.add(modificationTimeLabel);
      infoPanel.add(modificationTime);
      infoPanel.add(alarmTimeLabel);
      infoPanel.add(alarmTime);

      buttonPanel.add(prevButton);
      buttonPanel.add(nextButton);
      
      setLayout(new BorderLayout());
      add(infoPanel, BorderLayout.NORTH);
      add(imgPanel, BorderLayout.CENTER);
      add(buttonPanel, BorderLayout.SOUTH);
      add(Box.createVerticalStrut(352), BorderLayout.EAST);
      imgPanel.setSize(160, 352);
   
      nextButton.addActionListener(this);
      prevButton.addActionListener(this);
   } // end-constructor

// ==========================================================================

   void addImage(NotepadRecord img) {
      images.addElement(img);

      if (getImageCount()>1) {
         nextButton.setEnabled(true);
         prevButton.setEnabled(true);
      } /* endif */

      if (getImageCount()==1) {
         currentImage=0;
         showImage(currentImage);
      } /* endif */
   } // end-method

// --------------------------------------------------------------------------

   void clearImages() {
      nextButton.setEnabled(false);
      prevButton.setEnabled(false);
      images.removeAllElements();
      currentImage=-1;
   } // end-method

// --------------------------------------------------------------------------

   protected int getImageCount() {
      return images.size();
   } // end-method

// --------------------------------------------------------------------------

   protected void showImage(int i) {
      NotepadRecord data= (NotepadRecord)images.elementAt(i);

      imgPanel.setImage(imgPanel.createImage(data.getImage()));
      imgPanel.repaint();   

      if (data.getTitle()!=null) title.setText(data.getTitle());
      else title.setText(rb.getString("notepadviewer.jpanel.notset"));
  
      if (data.getCreationTime()!=null) creationTime.setText(data.getCreationTime().getTime().toString());
      else creationTime.setText(rb.getString("notepadviewer.jpanel.notset"));

      if (data.getModificationTime()!=null) modificationTime.setText(data.getModificationTime().getTime().toString());
      else modificationTime.setText(rb.getString("notepadviewer.jpanel.notset"));

      if (data.getAlarmTime()!=null) alarmTime.setText(data.getAlarmTime().getTime().toString());
      else alarmTime.setText(rb.getString("notepadviewer.jpanel.notset"));
   } // end-method

// --------------------------------------------------------------------------

   protected void showNextImage() {
      if (++currentImage>=getImageCount()) currentImage=0;
      showImage(currentImage);
   } // end-method

// --------------------------------------------------------------------------

   protected void showPreviousImage() {
      --currentImage;
      if (currentImage<0) currentImage=0;
      showImage(currentImage);
   } // end-method

// --------------------------------------------------------------------------

   public void actionPerformed(ActionEvent ae) {
      if (!(ae.getSource() instanceof JButton)) return;
      JButton source=(JButton)ae.getSource();

      if (source==nextButton) {
         // Show the next image in the list
         showNextImage();
         return;
      } /* endif */

      if (source==prevButton) {
         // Show the previous image in the list
         showPreviousImage();
         return;
      } /* endif */
   } // end-method

// ==========================================================================

} // end-class

