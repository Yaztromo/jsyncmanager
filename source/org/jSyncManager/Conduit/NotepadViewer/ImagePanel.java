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
// $Id: ImagePanel.java,v 1.2 2003/06/26 02:25:23 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Conduit.NotepadViewer;

import java.awt.*;
import java.awt.image.*;
import javax.swing.*;

// ==========================================================================

/** This class provides a Panel which can paint an Image object inside itself.
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $.
  * @version $Revision: 1.2 $
  */

class ImagePanel extends JPanel {
   Image image=null;

// ==========================================================================

   public ImagePanel(Image img) {
      super();
      image=img;
   } // end-constructor

// --------------------------------------------------------------------

   public ImagePanel() {
      super();
   } // end-constructor

// ==========================================================================

   public void setImage(Image i) {
      image=i;
   } // end-method

// --------------------------------------------------------------------

   public void paintComponent(Graphics g) {
      super.paintComponent(g); //paint background
      if (image!=null) g.drawImage(image, 0, 0, this);
   } // end-method

// ==========================================================================

} // end-class

