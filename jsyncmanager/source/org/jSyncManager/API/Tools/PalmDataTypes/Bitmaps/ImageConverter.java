package org.jSyncManager.API.Tools.PalmDataTypes.Bitmaps;

import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;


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

public abstract class ImageConverter {
	Bitmap bitmap;
	BufferedImage image;

	ImageConverter(BufferedImage image) {
		this.image = image;
	}

	public static Bitmap convert(BufferedImage image, int bpp) {
		switch (bpp) {
			case 1:
			case 2:
			case 4:
				return new GrayscaleImageConverter(image, bpp).bitmap;
			case 8:
				return new ImageConverter8bpp(image).bitmap;
			case 16:
				return new ImageConverter16bpp(image).bitmap;
			default:
				throw new RuntimeException("BPP not supported: " + bpp);
		}
	}

	/**
	 * Resizes image to fit within the specified dimensions, taking into account the 60K framebuffer limit.
	 */
	public static BufferedImage rescale(BufferedImage image, int bpp, int maxWidth, int maxHeight) {
		int width = image.getWidth();
		int height = image.getHeight();
		int maxPixels = (int) (60000 * (8d / bpp));
		int maxPossibleWidth = (int) Math.floor(Math.sqrt(maxPixels * ((double) width / (double) height)));
		maxPossibleWidth--; // Allow for rounding errors

		int maxPossibleHeight = (int) Math.floor(Math.sqrt(maxPixels * ((double) height / (double) width)));
		maxPossibleHeight--; // Allow for rounding errors
		if ((maxWidth > 0) && (maxWidth > maxPossibleWidth)) {
			maxWidth = maxPossibleWidth;
		}
		if ((maxHeight > 0) && (maxHeight > maxPossibleHeight)) {
			maxHeight = maxPossibleHeight;
		}
		return ImageConverter.rescale(image, maxWidth, maxHeight);
	}

	public static BufferedImage rescale(BufferedImage image, int maxWidth, int maxHeight) {
		if ((maxWidth == 0 || (image.getWidth() < maxWidth)) && (maxHeight==0 ||(image.getHeight() < maxHeight))) {
			return image;
		}

		int originalWidth = image.getWidth();
		int originalHeight = image.getHeight();
		double scaleFactor;
		if (maxWidth > 0) {
			scaleFactor = (double) maxWidth / (double) originalWidth;

			double tHeight = originalHeight * scaleFactor;
			if ((maxHeight > 0) && (tHeight > maxHeight)) {
				scaleFactor = (double) maxHeight / (double) originalHeight;
			}
		} else {
			scaleFactor = (double) maxHeight / (double) originalHeight;

			double tWidth = Math.round(originalWidth * scaleFactor);
			if ((maxWidth > 0) && (tWidth > maxWidth)) {
				scaleFactor = (double) maxWidth / (double) originalWidth;
			}
		}

		RenderingHints hints = new RenderingHints(RenderingHints.KEY_INTERPOLATION,
												  RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		AffineTransformOp op = new AffineTransformOp(AffineTransform.getScaleInstance(scaleFactor, scaleFactor),
													 hints);
		return op.filter(image, null);
	}

	Bitmap createBitmap(int width, int height, int bpp, byte[] data) {
		try {
			int bytesPerRow;
			if (bpp == 16) {
				bytesPerRow = width * 2;
			} else {
				int pixelsPerByte = 8 / bpp;
				bytesPerRow = (width / pixelsPerByte) + (((width % pixelsPerByte) > 0) ? 1 : 0);
				if ((bytesPerRow % 2) == 1) {
					// We have an uneven number of bytes per row
					// We need to copy the array per row and skip the last byte
					byte[] newData = new byte[(bytesPerRow + 1) * height];
					int offset = 0;
					for (int y = 0; y < height; y++) {
						System.arraycopy(data, y * bytesPerRow, newData, offset, bytesPerRow);
						offset += (bytesPerRow + 1);
					}
					data = newData;
					bytesPerRow++;
				}
			}

			int flags = 0;
			if (bpp == 16) {
				flags = flags | Bitmap.FLAG_DIRECT_COLOR;
			}

			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream out = new DataOutputStream(baos);
			out.writeShort(width);
			out.writeShort(height);
			out.writeShort(bytesPerRow);
			out.writeShort(flags);
			out.writeByte(bpp);
			out.writeByte(2); // Version
			out.writeShort(0); // nextDepthOffset, not supported
			out.writeByte(0); // Index transparent color, not supported
			out.writeByte(0); // Compression method
			out.writeShort(0); // Reserved
			if (bpp == 16) {
				out.writeByte(5); // 5 bits red
				out.writeByte(6); // 6 bits green
				out.writeByte(5); // 5 bits blue
				out.writeByte(0);
				out.writeByte(0);
				out.writeByte(0);
				out.writeByte(0);
				out.writeByte(0);
			}
			if ((flags & Bitmap.FLAG_COMPRESSED) != 0) {
				out.writeShort(data.length + 2);
			}
			out.write(data);
			out.close();
			return new Bitmap(baos.toByteArray());
		} catch (IOException e) {
			// Should not occur
			throw new RuntimeException(e);
		}
	}
}
