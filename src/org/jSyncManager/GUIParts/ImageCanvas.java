package jSyncManager.GUIParts;

import java.awt.*;

/**
  * A canvas used for displaying a bitmapped image. 
  * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
  * @version 1.0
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
