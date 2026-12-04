package pl.sprint.bot.dialer.gui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;

/**
 * Central FlatLaf theme configuration and UI styling helpers for the application.
 */
public final class ModernTheme {

    public static final Color APP_BG = new Color(0x0F, 0x17, 0x2A);
    public static final Color SURFACE_BG = new Color(0x1E, 0x29, 0x3B);
    public static final Color BORDER_COLOR = new Color(0x33, 0x41, 0x55);
    public static final Color TEXT_PRIMARY = new Color(0xF8, 0xFA, 0xFC);
    public static final Color TEXT_MUTED = new Color(0x94, 0xA3, 0xB8);

    public static final Color PRIMARY_BG = new Color(0x3B, 0x82, 0xF6);
    public static final Color PRIMARY_FG = Color.WHITE;

    public static final Color SUCCESS_BG = new Color(0x16, 0xA3, 0x4A);
    public static final Color SUCCESS_FG = Color.WHITE;

    public static final Color DANGER_BG = new Color(0xDC, 0x26, 0x26);
    public static final Color DANGER_FG = Color.WHITE;

    public static final Color WARNING_BG = new Color(0xF5, 0x9E, 0x0B);
    public static final Color WARNING_FG = new Color(0x0F, 0x17, 0x2A);

    public static final Color ALT_ROW_BG = new Color(0x17, 0x20, 0x33);
    public static final Color SELECTION_BG = new Color(0x1E, 0x3A, 0x8A);
    public static final Color SELECTION_FG = new Color(0xF8, 0xFA, 0xFC);

    private ModernTheme() {
    }

    /**
     * Installs FlatDarkLaf and configures modern dark UI defaults.
     */
    public static void setup() {
        FlatDarkLaf.setup();

        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.trackInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));

        UIManager.put("Panel.background", APP_BG);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.accentColor", PRIMARY_BG);
        UIManager.put("Component.borderColor", BORDER_COLOR);
        UIManager.put("Component.focusedBorderColor", PRIMARY_BG);

        UIManager.put("TextField.background", SURFACE_BG);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", TEXT_PRIMARY);
        UIManager.put("TextField.placeholderForeground", TEXT_MUTED);

        UIManager.put("PasswordField.background", SURFACE_BG);
        UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", TEXT_PRIMARY);
        UIManager.put("PasswordField.placeholderForeground", TEXT_MUTED);

        UIManager.put("Button.background", new Color(0x27, 0x35, 0x49));
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("Button.hoverBackground", BORDER_COLOR);
        UIManager.put("Button.borderColor", BORDER_COLOR);

        UIManager.put("TabbedPane.tabHeight", 40);
        UIManager.put("TabbedPane.tabInsets", new java.awt.Insets(8, 18, 8, 18));
        UIManager.put("TabbedPane.showTabSeparators", false);
        UIManager.put("TabbedPane.background", APP_BG);
        UIManager.put("TabbedPane.foreground", TEXT_MUTED);
        UIManager.put("TabbedPane.selectedBackground", SURFACE_BG);
        UIManager.put("TabbedPane.selectedForeground", TEXT_PRIMARY);
        UIManager.put("TabbedPane.focusColor", SURFACE_BG);
        UIManager.put("TabbedPane.hoverColor", new Color(0x27, 0x35, 0x49));
        UIManager.put("TabbedPane.underlineColor", PRIMARY_BG);
        UIManager.put("TabbedPane.inactiveUnderlineColor", PRIMARY_BG);
        UIManager.put("TabbedPane.contentAreaColor", BORDER_COLOR);
        UIManager.put("TabbedPane.contentSeparatorHeight", 1);

        UIManager.put("Table.background", SURFACE_BG);
        UIManager.put("Table.foreground", TEXT_PRIMARY);
        UIManager.put("Table.alternateRowColor", ALT_ROW_BG);
        UIManager.put("Table.selectionBackground", SELECTION_BG);
        UIManager.put("Table.selectionForeground", SELECTION_FG);
        UIManager.put("Table.gridColor", BORDER_COLOR);
        UIManager.put("TableHeader.background", ALT_ROW_BG);
        UIManager.put("TableHeader.foreground", TEXT_MUTED);
        UIManager.put("TableHeader.separatorColor", BORDER_COLOR);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDER_COLOR);

        UIManager.put("List.background", SURFACE_BG);
        UIManager.put("List.foreground", TEXT_PRIMARY);
        UIManager.put("List.selectionBackground", SELECTION_BG);
        UIManager.put("List.selectionForeground", SELECTION_FG);
    }

    /**
     * Creates a clean card border with subtle 1px outline and inner padding.
     */
    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );
    }

    /**
     * Styles a panel as a white surface card with subtle border.
     */
    public static void styleCardPanel(JPanel panel) {
        panel.setBackground(SURFACE_BG);
        panel.setBorder(createCardBorder());
    }

    /**
     * Applies modern row height, grid lines, and header styling to a JTable.
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(SURFACE_BG);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
            header.setFont(header.getFont().deriveFont(Font.BOLD, 12f));
        }
    }

    /**
     * Applies comfortable row height and padding to a JList.
     */
    public static void styleList(JList<?> list) {
        list.setFixedCellHeight(32);
        list.setBackground(SURFACE_BG);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> l, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(l, value, index, isSelected, cellHasFocus);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
    }

    /**
     * Styles a JScrollPane with a subtle 1px border instead of heavy default bevels.
     */
    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
        scrollPane.getViewport().setBackground(SURFACE_BG);
    }

    /**
     * Adds placeholder text, clear button, and dark slate styling to a search/filter text field.
     */
    public static void styleSearchField(JTextField field, String placeholder) {
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        field.setMargin(new java.awt.Insets(4, 10, 4, 10));
        field.setBackground(SURFACE_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setPreferredSize(new Dimension(Math.max(field.getPreferredSize().width, 220), 32));
    }

    public static void stylePrimaryButton(JButton button) {
        applyButtonColors(button, PRIMARY_BG, PRIMARY_FG, true);
    }

    public static void styleSuccessButton(JButton button) {
        applyButtonColors(button, SUCCESS_BG, SUCCESS_FG, true);
    }

    public static void styleDangerButton(JButton button) {
        applyButtonColors(button, DANGER_BG, DANGER_FG, true);
    }

    public static void styleWarningButton(JButton button) {
        applyButtonColors(button, WARNING_BG, WARNING_FG, true);
    }

    public static void styleDefaultButton(JButton button, Color defaultBg, Color defaultFg) {
        button.setBackground(defaultBg);
        button.setForeground(defaultFg);
        button.setFont(button.getFont().deriveFont(Font.PLAIN));
    }

    private static void applyButtonColors(JButton button, Color bg, Color fg, boolean bold) {
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        if (bold) {
            button.setFont(button.getFont().deriveFont(Font.BOLD));
        }
    }
}
