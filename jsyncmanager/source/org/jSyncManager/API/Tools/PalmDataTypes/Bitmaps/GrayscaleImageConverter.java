// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 2005 Brad BARCLAY <bbarclay@jsyncmanager.org>
// Copyright (c) Laurens M. Fridael <fridael@users.sourceforge.net>
// --------------------------------------------------------------------------
// OSI Certified Open Source Software
// --------------------------------------------------------------------------
//
// This library is free software; you can redistribute it and/or modify it
// under the terms of the GNU Lesser General Public License as published 
// by the Free Software Foundation; either version 2.1 of the License, or 
// (at your option) any later version.
//
// This library is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of 
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU 
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public 
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
//
// --------------------------------------------------------------------------
//
// Portions of this class are taken from the JPluck project (http://jpluck.sf.net),
// and are licensed under the BSD license as follows:
// Redistribution and use in source and binary forms, with or without modification,
// are permitted provided that the following conditions are met:
//
// - Redistributions of source code must retain the above copyright notice,
// this list of conditions and the following disclaimer.
//
// - Redistributions in binary form must reproduce the above copyright notice,
// this list of conditions and the following disclaimer in the documentation
// and/or other materials provided with the distribution.
//
// - Neither the name of the JPluck Development Group nor the names of its
// contributors may be used to endorse or promote products derived from this
// software without specific prior written permission.
//
// THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
// AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
// IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
// ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE
// LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR 
// CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF 
// SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS 
// INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN 
// CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) 
// ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
// POSSIBILITY OF SUCH DAMAGE.
//
// --------------------------------------------------------------------------
// $Id: PluckerAbstractDataRecord.java,v 1.10 2005/01/10 20:29:27 yaztromo Exp $
// --------------------------------------------------------------------------

package org.jSyncManager.API.Tools.PalmDataTypes.Bitmaps;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;


public class GrayscaleImageConverter extends ImageConverter {
	private static final int[] bpp4 = {
										  0, 15, 30, 45, 60, 75, 90, 105, 120, 135, 150, 165, 180, 195, 210, 225,
										  240, 255
									  };
	private static final int[] bpp2 = { 0, 63, 127, 191, 255 };
	private static final int[] bpp1 = { 0, 255 };
	private int bpp;

	public GrayscaleImageConverter(BufferedImage image, int bpp) {
		super(image);
		this.bpp = bpp;

		// Draw the image on a white background to eliminate transparency
		// TODO: Add dedicated transparency support
		BufferedImage newImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
		Graphics2D graphics = newImage.createGraphics();
		graphics.setBackground(Color.WHITE);
		graphics.clearRect(0, 0, image.getWidth(), image.getHeight());
		graphics.drawImage(image, null, 0, 0);
		this.image = newImage;
		convert();
	}

	private short compute(short value, int factor, int distance) {
		return (short) (value + ((factor / 16f) * distance));
	}

	private void convert() {
		int width = image.getWidth();
		int height = image.getHeight();
		int pixelsPerByte = 8 / bpp;
		int bytesPerRow = ((width / pixelsPerByte) + (((width % pixelsPerByte) > 0) ? 1 : 0));
		byte[] data = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
		short[] source = new short[data.length];
		for (int i = 0; i < data.length; i++) {
			source[i] = (short) (data[i] & 0xff);
		}
		data = null;

		byte[] pixelData = new byte[bytesPerRow * height];
		int[] bppTable = null;
		if (bpp == 4) {
			bppTable = bpp4;
		} else if (bpp == 2) {
			bppTable = bpp2;
		} else {
			bppTable = bpp1;
		}

		int offset = 0;
		int pixelOffset = 0;
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width;) {
				int pixel = 0;
				for (int i = 0; i < pixelsPerByte; i++) {
					pixel = pixel << bpp;
					if (x < width) {
						short v = source[offset];
						if (v < 0) {
							v = 0;
						} else if (v > 255) {
							v = 255;
						}

						int p = v >> (8 - bpp);
						pixel = pixel + p;

						int dist = v - bppTable[p];
						if (x < (width - 1)) {
							source[offset + 1] = compute(source[offset + 1], 7, dist);
							if (y < (height - 1)) {
								source[offset + width + 1] = compute(source[offset + width + 1], 1, dist);
							}
						}
						if (y < (height - 1)) {
							source[offset + width] = compute(source[offset + width], 5, dist);
							if (x > 0) {
								source[(offset + width) - 1] = compute(source[(offset + width) - 1], 3, dist);
							}
						}
						offset++;
						x++;
					}
				}
				pixelData[pixelOffset++] = (byte) (~(pixel & 0xff));
			}
		}
		bitmap = createBitmap(width, height, bpp, pixelData);
	}
}
