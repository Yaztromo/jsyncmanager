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

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

import java.io.IOException;
import java.io.InputStream;


public class ImageConverter8bpp extends ColorImageConverter {
	private static int[] r = new int[230];
	private static int[] g = new int[230];
	private static int[] b = new int[230];
	private static boolean paletteLoaded;
	protected static final int[] matrix = { 0, 0, 7, 3, 5, 1 };

	public ImageConverter8bpp(BufferedImage image) {
		super(image);
		loadPalette();
		convert();
	}

	static void loadPalette() {
		if (paletteLoaded) {
			return;
		}
		try {
			InputStream in = ImageConverter8bpp.class.getClassLoader().getResourceAsStream("net/sf/jpluck/palm/bitmap/system8bit.pal");
			for (int i = 0; i < 230; i++) {
				r[i] = in.read();
				g[i] = in.read();
				b[i] = in.read();
			}
			in.close();
			paletteLoaded = true;
		} catch (IOException e) {
		}
	}

	private int compute(int value, int factor, int dr, int dg, int db) {
		int r = ((value >> 16) & 0xff) + (int) ((factor / 16f) * dr);
		if (r < 0) {
			r = 0;
		}
		if (r > 255) {
			r = 255;
		}

		int g = ((value >> 8) & 0xff) + (int) ((factor / 16f) * dg);
		if (g < 0) {
			g = 0;
		}
		if (g > 255) {
			g = 255;
		}

		int b = ((value) & 0xff) + (int) ((factor / 16f) * db);
		if (b < 0) {
			b = 0;
		}
		if (b > 255) {
			b = 255;
		}
		return (r << 16) + (g << 8) + b;
	}

	private void convert() {
		int[] source = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
		byte[] pixelData = new byte[source.length];
		int width = image.getWidth();
		int height = image.getHeight();
		int offset = 0;
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int red = (source[offset] >> 16) & 0xff;
				int green = (source[offset] >> 8) & 0xff;
				int blue = source[offset] & 0xff;
				int minDist = Integer.MAX_VALUE;
				int index = 0;
				for (int j = 0; j < 230; j++) {
					int a = red - r[j];
					int dist = a * a;
					a = green - g[j];
					dist += (a * a);
					a = blue - b[j];
					dist += (a * a);
					if (dist < minDist) {
						minDist = dist;
						index = j;
					}
				}
				pixelData[offset] = (byte) (index & 0xff);

				int dr = red - r[index];
				int dg = green - g[index];
				int db = blue - b[index];
				if (x < (width - 1)) {
					source[offset + 1] = compute(source[offset + 1], 7, dr, dg, db);
					if (y < (height - 1)) {
						source[offset + width + 1] = compute(source[offset + width + 1], 1, dr, dg, db);
					}
				}
				if (y < (height - 1)) {
					source[offset + width] = compute(source[offset + width], 5, dr, dg, db);
					if (x > 0) {
						source[(offset + width) - 1] = compute(source[(offset + width) - 1], 3, dr, dg, db);
					}
				}
				offset++;
			}
		}
		bitmap = createBitmap(width, height, 8, pixelData);
	}
}
