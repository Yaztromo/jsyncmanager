// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// This file is licensed under the GNU General Public License, version 2.
// http://www.opensource.org/licenses/gpl-license.php
// --------------------------------------------------------------------------
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.GUIParts;

import java.awt.*;

/**
  * A canvas used for displaying a bitmapped image. 
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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
  * @param image The Image object to display.
  */
  
public void setImage(Image image1) {
	image = image1;
	repaint();
}
}
