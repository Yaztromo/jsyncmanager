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
// $Id: ImageCanvas.java,v 1.6 2003/09/13 19:08:28 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.Client.LegacyClient;

import java.awt.*;

/**
  * A canvas used for displaying a bitmapped image. 
  * @author Brad BARCLAY &lt;bbarclay@jsyncmanager.org&gt;
  * <br>Last modified by: $Author: yaztromo $ on $Date: 2003/09/13 19:08:28 $.
  * @version $Revision: 1.6 $
  * @deprecated This class has been completely deprecated by the new Swing GUI client classes.
  * It is provided here as completely unsupported code, so please use at your own risk!
  */

public class ImageCanvas extends Canvas {
	private Image image;
/** Creates a new instance of ImageCanvas.
  */

public ImageCanvas() {
	image = null;
	initialize();
}
private void handleException(Throwable throwable) {
}
private void initialize() {
	setName("ImageCanvas");
	setSize(80, 80);
}
/** Paints the canvas. 
  * @param g The graphics object to paint.
  */

public void paint(Graphics g) {
	if(image != null) {
		Rectangle rectangle = getBounds();
		g.drawImage(image, 5, 5, rectangle.width - 10, rectangle.height - 10, this);
	} else {
		super.paint(g);
	}
}
/** Sets the image for this ImageCanvas to display. 
  * @param image1 The Image object to display.
  */
  
public void setImage(Image image1) {
	image = image1;
	repaint();
}
}
