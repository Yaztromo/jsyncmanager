package jSyncManager.Tools;

import javax.swing.JTable;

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