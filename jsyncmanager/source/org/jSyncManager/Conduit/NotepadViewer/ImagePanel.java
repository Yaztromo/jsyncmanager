// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2004 Brad BARCLAY <bbarclay@jsyncmanager.org>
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
// $Id: ImagePanel.java,v 3.0001 2003/10/29 19:39:17 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.NotepadViewer;

import java.awt.*;
import java.awt.image.*;
import javax.swing.*;

// ==========================================================================

/** This class provides a Panel which can paint an Image object inside itself.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $.
  * @version $Revision: 3.0001 $
  */

class ImagePanel extends JPanel {
   /** Stores a handle to the image to be pointed.       */
   private Image image=null;

// ==========================================================================

   /** Constructs a new ImagePanel with the specified image.
     * @param img the image to be painted into the panel.
     */
   public ImagePanel(Image img) {
      super();
      image=img;
   } // end-constructor

// --------------------------------------------------------------------

   /** Constructs a new ImagePanel with a null image.
     */
   public ImagePanel() {
      super();
   } // end-constructor

// ==========================================================================

   /** Sets the image to be painted onto this panel.
     * @param img the image to be painted into the panel.
     */
   public void setImage(Image img) {
      image=img;
   } // end-method

// --------------------------------------------------------------------

   /** Causes the panel to be painted.
     * @param g the Graphics object to use for the image painting.
     */
   public void paintComponent(Graphics g) {
      super.paintComponent(g); //paint background
      if (image!=null) g.drawImage(image, 0, 0, this);
   } // end-method

// ==========================================================================

} // end-class

