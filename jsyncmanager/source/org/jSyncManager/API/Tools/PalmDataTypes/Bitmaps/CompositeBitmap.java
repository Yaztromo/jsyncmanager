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

import java.util.ArrayList;
import java.util.List;


public class CompositeBitmap {
	private List rowList = new ArrayList();

	private CompositeBitmap(BufferedImage image, int bitDepth) {
		slice(image, bitDepth);
	}

	public static CompositeBitmap create(BufferedImage image, int bitDepth) {
		return new CompositeBitmap(image, bitDepth);
	}

	public Bitmap getBitmapAt(int row, int column) {
		Bitmap[] bitmaps = (Bitmap[]) rowList.get(row);
		return bitmaps[column];
	}

	public int getColumns() {
		Bitmap[] bitmaps = (Bitmap[]) rowList.get(0);
		return bitmaps.length;
	}

	public int getRows() {
		return rowList.size();
	}

	private void addRow(Bitmap[] bitmap) {
		rowList.add(bitmap);
	}

	private void slice(BufferedImage image, int bitDepth) {
		int width = image.getWidth();
		int totalHeight = image.getHeight();
		int maxBytes = (int) (60000 * (8d / bitDepth));

		int segmentHeight = maxBytes / width;
		int remainingHeight = totalHeight;
		int numSegments = 0;
		while (remainingHeight > 0) {
			numSegments++;
			remainingHeight -= segmentHeight;
		}
		remainingHeight = segmentHeight + remainingHeight;
		for (int i = 0; i < numSegments; i++) {
			int height = segmentHeight;
			if ((i == (numSegments - 1)) && (remainingHeight > 0)) {
				height = remainingHeight;
			}

			BufferedImage subImage = image.getSubimage(0, i * segmentHeight, width, height);
			Bitmap bitmap = ImageConverter.convert(subImage, bitDepth);
			addRow(new Bitmap[] { bitmap });
		}
	}
}
