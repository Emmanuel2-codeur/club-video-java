package clubvideo.util;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

/** Table stylée — thème clair (fond blanc, en-tête gris clair, lignes alternées). */
public class StyledTable extends JTable {

    public StyledTable(DefaultTableModel model) {
        super(model);
        setBackground(Theme.BG_CARD);
        setForeground(Theme.TEXT_PRIMARY);
        setFont(Theme.FONT_TABLE_B);
        setRowHeight(44);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setSelectionBackground(Theme.ROW_SELECTED);
        setSelectionForeground(Theme.TEXT_PRIMARY);
        setFocusable(false);
        setBorder(null);
        getTableHeader().setBackground(Theme.TABLE_HEADER);
        getTableHeader().setForeground(Theme.TEXT_SECONDARY);
        getTableHeader().setFont(Theme.FONT_TABLE_H);
        getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR));
        getTableHeader().setPreferredSize(new Dimension(0, 42));
        getTableHeader().setReorderingAllowed(false);
        setDefaultRenderer(Object.class, new StripedRenderer());
    }

    private static class StripedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(0, 16, 0, 16)));
            if (sel) {
                setBackground(Theme.ROW_SELECTED);
                setForeground(Theme.TEXT_PRIMARY);
            } else {
                setBackground(row % 2 == 0 ? Theme.ROW_EVEN : Theme.ROW_ODD);
                setForeground(Theme.TEXT_PRIMARY);
            }
            setFont(Theme.FONT_TABLE_B);
            return this;
        }
    }

    public JScrollPane inScrollPane() {
        JScrollPane sp = new JScrollPane(this);
        sp.setBorder(null);
        sp.setBackground(Theme.BG_CARD);
        sp.getViewport().setBackground(Theme.BG_CARD);
        return sp;
    }

    /** Retourne la table déjà encartée dans une "card" blanche arrondie avec ombre. */
    public JPanel wrapInCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        JScrollPane sp = new JScrollPane(this);
        sp.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        sp.getViewport().setBackground(Theme.BG_CARD);
        sp.setColumnHeaderView(getTableHeader());
        card.add(sp, BorderLayout.CENTER);
        return card;
    }
}
