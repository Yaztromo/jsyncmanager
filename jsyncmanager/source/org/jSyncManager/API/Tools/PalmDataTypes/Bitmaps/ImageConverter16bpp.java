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


class ImageConverter16bpp extends ColorImageConverter {
	ImageConverter16bpp(BufferedImage image) {
		super(image);
		convert();
	}

	private void convert() {
		int[] source = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
		byte[] bitmapData = new byte[source.length * 2];
		for (int i = 0; i < source.length; i++) {
			// 16-bit RGB (5bit R, 6bit G, 5bit B)
			//int rgb = ((source[i] >> 3) << 11) | ((source[i+1] >> 2) << 5) | (source[i+2] >> 3);
			int r = (source[i] >> 19) << 11;
			int g = ((source[i] & 65535) >> 10) << 5;
			int b = (source[i] & 255) >> 3;
			int rgb = r + g + b;
			bitmapData[i * 2] = (byte) ((rgb >>> 8) & 0xFF);
			bitmapData[(i * 2) + 1] = (byte) (rgb & 0xFF);
		}
		bitmap = createBitmap(image.getWidth(), image.getHeight(), 16, bitmapData);
	}
}
