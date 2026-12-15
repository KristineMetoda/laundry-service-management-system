package view.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class UITable extends JPanel {

    // TABLE COMPONENTS
    private final JTable Table;
    private final DefaultTableModel TableModel;

    // CONSTRUCTOR
    public UITable(String[] Columns) {

        setLayout(new BorderLayout());
        setBackground(UITheme.SURFACE);

        // CREATE NON-EDITABLE TABLE MODEL
        TableModel = new DefaultTableModel(Columns, 0) {

            @Override
            public boolean isCellEditable(
                    int Row, int Column) {

                return false;
            }
        };

        // CREATE TABLE
        Table = new JTable(TableModel);

        Table.setFont(UITheme.BODY_FONT);
        Table.setForeground(UITheme.TEXT);
        Table.setBackground(UITheme.SURFACE);

        Table.setRowHeight(UITheme.TABLE_ROW_HEIGHT);

        Table.setGridColor(UITheme.BORDER);
        Table.setShowHorizontalLines(true);
        Table.setShowVerticalLines(false);

        // TABLE SELECTION
        Table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        Table.setSelectionBackground(UITheme.PRIMARY);
        Table.setSelectionForeground(Color.WHITE);

        // ENABLE COLUMN SORTING
        Table.setAutoCreateRowSorter(true);

        // CONFIGURE TABLE HEADER
        JTableHeader Header = Table.getTableHeader();

        Header.setFont(UITheme.LABEL_FONT);
        Header.setBackground(UITheme.TABLE_HEADER);
        Header.setForeground(UITheme.TEXT);
        Header.setReorderingAllowed(false);

        Header.setPreferredSize(
                new java.awt.Dimension(0, 40)
        );

        // ALTERNATING ROW COLORS
        Table.setDefaultRenderer(
                Object.class,
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable CurrentTable,
                    Object Value,
                    boolean IsSelected,
                    boolean HasFocus,
                    int Row,
                    int Column) {

                Component Cell =
                        super.getTableCellRendererComponent(
                                CurrentTable,
                                Value,
                                IsSelected,
                                HasFocus,
                                Row,
                                Column
                        );

                if (!IsSelected) {

                    if (Row % 2 == 0) {
                        Cell.setBackground(UITheme.SURFACE);
                    } else {
                        Cell.setBackground(UITheme.BACKGROUND);
                    }

                    Cell.setForeground(UITheme.TEXT);
                }

                setBorder(
                        BorderFactory.createEmptyBorder(
                                0, 10, 0, 10
                        )
                );

                return Cell;
            }
        });

        // CREATE SCROLL PANE
        JScrollPane ScrollPane = new JScrollPane(Table);

        ScrollPane.setBorder(
                BorderFactory.createLineBorder(
                        UITheme.BORDER
                )
        );

        ScrollPane.getViewport().setBackground(
                UITheme.SURFACE
        );

        Table.setFillsViewportHeight(true);

        add(ScrollPane, BorderLayout.CENTER);
    }

    // ADD A SINGLE ROW
    public void addRow(Object[] RowData) {

        TableModel.addRow(RowData);
    }

    // CLEAR ALL ROWS
    public void clearRows() {

        TableModel.setRowCount(0);
    }

    // REPLACE ALL TABLE RECORDS
    public void setRows(Object[][] Rows) {

        clearRows();

        for (Object[] Row : Rows) {

            TableModel.addRow(Row);
        }
    }

    // GET SELECTED ROW INDEX
    public int getSelectedRow() {

        int SelectedRow = Table.getSelectedRow();

        if (SelectedRow == -1) {

            return -1;
        }

        return Table.convertRowIndexToModel(
                SelectedRow
        );
    }

    // GET VALUE FROM SELECTED ROW
    public Object getSelectedValue(int Column) {

        int SelectedRow = getSelectedRow();

        if (SelectedRow == -1) {

            return null;
        }

        return TableModel.getValueAt(
                SelectedRow, Column
        );
    }

    // GET TOTAL NUMBER OF ROWS
    public int getRowCount() {

        return TableModel.getRowCount();
    }

    // CLEAR TABLE SELECTION
    public void clearSelection() {

        Table.clearSelection();
    }

    // GET TABLE COMPONENT
    public JTable getTable() {

        return Table;
    }
}