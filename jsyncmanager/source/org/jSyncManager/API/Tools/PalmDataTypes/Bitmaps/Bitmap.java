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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * An image in Palm TBMP format. A Bitmap holds the raw TBMP data and exposes meta information such as width, height,
 * bits per pixel, and compression type.
 * <p>
 * This class is most useful when used in conjunction with an {@link net.sf.jpluck.palm.bitmap.BitmapConverter}. An BitmapConverter can, for
 * instance, convert images to Bitmaps in a batch procedure and save the TBMP data in files.
 * (For an example see {@link net.sf.jpluck.palm.tools.BatchImageConverter}.)
 * An application can then directly incorporate the TBMP data in a PDB by reading the pregenerated data from
 * those files. This may save a lot of work at runtime, as image conversion is generally the most time-consuming task
 * during PDB creation.
 * <p>
 * You can obtain a copy of the raw TBMP data using the {@link #toByteArray} method.
 * <p>
 * You can access the meta information using the various getXXX() methods.
 */
public class Bitmap {
    public static final int FLAG_COMPRESSED = 0x8000;
    public static final int FLAG_HAS_COLOR_TABLE = 0x4000;
    public static final int FLAG_TRANSPARENCY = 0x2000;
    public static final int FLAG_DIRECT_COLOR = 0x0400;

    public static final int SCANLINE_COMPRESSION = 0;
    public static final int RLE_COMPRESSION = 0x01;
    public static final int PACKBITS_COMPRESSION = 0x02;

    private byte[] data;
    private int width;
    private int height;
    private int bytesPerRow;
    private boolean compressed;
    private boolean colorTable;
    private boolean transparency;
    private boolean directColor;
    private int bitDepth;
    private int version;
    private int transparentIndex;
    private int compressionType;

    /**
     * Constructs a Bitmap from a File.
     * @param file	The File to read the TBMP data from.
     */
    public Bitmap(File file) throws IOException {
        FileInputStream in = new FileInputStream(file);
        try {
            loadFromStream(in);
            parseHeader();
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }

    /**
     * Constructs a Bitmap from an InputStream.
     * Note that the InputStream is read completely.
     * @param in	The InputStream to read the TBMP data from.
     */
    public Bitmap(InputStream in) throws IOException {
        loadFromStream(in);
        parseHeader();
    }

    /**
     * Constructs a TBMP from a byte array.
     * @param data	The raw TBMP data.
     */
    public Bitmap(byte[] data) {
        byte[] newData = new byte[data.length];
        System.arraycopy(data, 0, newData, 0, data.length);
        this.data = newData;
        parseHeader();
    }

    private void loadFromStream(InputStream in) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int bytesRead;
        while ((bytesRead = in.read(buf)) != -1) {
            baos.write(buf, 0, bytesRead);
        }
        data = baos.toByteArray();
    }

    private void parseHeader() {
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
            width = in.readShort();
            height = in.readShort();
            bytesPerRow = in.readShort();
            int flags = in.readShort();
            compressed = ((flags & FLAG_COMPRESSED) != 0);
            colorTable = ((flags & FLAG_HAS_COLOR_TABLE) != 0);
            transparency = ((flags & FLAG_TRANSPARENCY) != 0);
            directColor = ((flags & FLAG_DIRECT_COLOR) != 0);
            bitDepth = in.readByte();
            version = in.readByte();
            in.readShort(); // NextDepthOffset, ignored
            transparentIndex = in.readByte();
            compressionType = in.readByte();
            in.close();
        } catch (IOException e) {
            // Should not occur            
            throw new RuntimeException(e);
        }
    }

    /**
     * @return A byte array containing the raw TBMP data.
     */
    public byte[] toByteArray() {
        byte[] newData = new byte[data.length];
        System.arraycopy(data, 0, newData, 0, data.length);
        return newData;
    }

    /**
     * @return The size in bytes of this Bitmap.
     */
    public int getSize() {
        return data.length;
    }

    /**
     * @return The width in pixels of this bitmap.
     */
    public int getWidth() {
        return width;
    }

    /**
     * @return The height in pixels of this bitmap.
     */
    public int getHeight() {
        return height;
    }

    /**
     * @return	The number of bytes per row. The number of bytes per row is the (bitDepth/8) * width, rounded above
     * 			to an even number. (The padding byte contains no image data.)
     */
    public int getBytesPerRow() {
        return bytesPerRow;
    }

    /**
     * @return	A boolean indicating if the bitmap is compressed through scanline, run-length, or packbits encoding.
     * @see		#getCompressionType
     */
    public boolean isCompressed() {
        return compressed;
    }

    /**
     * @return	A boolean indicating if the bitmap has a color lookup table. A color lookup table is used only in
     * 			8-bit bitmap.
     */
    public boolean hasColorTable() {
        return colorTable;
    }

    /**
     * @return	A boolean indicating if the bitmap has a transparent color.
     * @see		#getTransparencyIndex
     */
    public boolean isTransparent() {
        return transparency;
    }

    /**
     * @return	A boolean indicating if the bitmap uses a direct color model. A direct color model is used only in
     * 			16-bit bitmaps.
     */
    public boolean isDirectColor() {
        return directColor;
    }

    /**
     * @return	The bits per pixel.
     * 			<p>
     * 			1, 2, 4 bpp: 2, 4, 16 shades of gray respectively<br>
     * 			8, 16 bpp: 256, 65536 colors respectively
     */
    public int getBitDepth() {
        return bitDepth;
    }

    /**
     * @return	The version number of the bitmap.
     * 			<p>
     * 			0 = Palm OS 1<br>
     * 			1 = Palm OS 3 (	adds scanline compression)<br>
     * 			2 = Palm OS 3.5 (adds RLE compression and transparency)<br>
     * 			3 = Palm OS 4 (adds packbits compression)
     */
    public int getVersion() {
        return version;
    }

    /**
     * @return	The index of the transparent color in this bitmap.
     * @see		#isTransparent
     */
    public int getTransparencyIndex() {
        return transparentIndex;
    }

    /**
     * @return	The type of compression used in the bitmap.
     * 			<p>
     * 			0 = scanline<br>
     * 			1 = RLE<br>
     * 			2 = packbits
     * @see		#isCompressed
     */
    public int getCompressionType() {
        return compressionType;
    }

    public int getUncompressedSize() {
        return (int) Math.round(width * height * (bitDepth / 8d));
    }
}
