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

package jSyncManager.Tools;

import javax.swing.JTable;

/**
  * @author anonymous
  * @author Lost modified by: $Author$ on $Date$.
  * @version $Revision$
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