// --------------------------------------------------------------------------
// The jSyncManager Project -- Source File.
// Copyright (c) 1998 - 2002 Brad BARCLAY <bbarclay@acm.org>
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
// $Id$
// --------------------------------------------------------------------------

package jSyncManager.Tools;

import javax.swing.JTable;

/**
  * @author anonymous
  * @author Lost modified by: $Author: yaztromo $ on $Date: 2002/11/02 08:27:01 $.
  * @version $Revision: 1.2 $
  */

public class LanguageViewerTable extends JTable {
  LanguageViewerTable(Object[][] rowData, Object[] columnNames) {
    super(rowData,columnNames);
  }

  /*
   * Ok, look - all I really want is to not allow editing cells.
   * For now.
   */
  public boolean isCellEditable(int row, int column) {
    return false;
  }
}