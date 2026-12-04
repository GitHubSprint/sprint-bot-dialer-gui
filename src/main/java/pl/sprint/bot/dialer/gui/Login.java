package pl.sprint.bot.dialer.gui;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import pl.sprint.bot.dialer.client.Config;
import pl.sprint.bot.dialer.client.SprintBotApiClient;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.sprint.bot.dialer.client.Base64Coder;
import pl.sprint.bot.dialer.client.Tools;

/**
 *
 * @author Sławomir Kostrzewa
 */
public class Login extends JFrame {
    private final static Logger logger = LoggerFactory.getLogger(Login.class); 
    private ClassLoader classloader = Thread.currentThread().getContextClassLoader();

    private javax.swing.JPanel jLoginPanel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JTextField jTextApi;
    private javax.swing.JTextField jTextUsername;
    private javax.swing.JPasswordField jPassword;
    private javax.swing.JButton jButtonLogin;
    private javax.swing.JCheckBox jCheckBoxRemember;

    /**
     * Creates new form Login
     */
    public Login() {
        $$$setupUI$$$();
        applyModernStyling();

        ImageIcon img = new ImageIcon(classloader.getResource("dialer.png"));
        this.setIconImage(img.getImage());
        this.setTitle("SprintBot Dialer - Login");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);
               
        Config.configure();
        this.getRootPane().setDefaultButton(jButtonLogin);
        this.jTextApi.setText(Config.api);
        
        if(Config.lastUser!= null && !Config.lastUser.equals("null"))
        {
            this.jTextUsername.setText(Base64Coder.strdecoder(Config.lastUser));
            if(Config.password != null && Config.password.length() > 0)
            {
                jCheckBoxRemember.setSelected(true);
                jPassword.setText(Tools.passwDecoder(Config.password));                        
            }
            else
                jCheckBoxRemember.setSelected(false);  
        }
        
        this.addWindowListener( new WindowAdapter() {
            public void windowOpened( WindowEvent e ){
                jTextUsername.requestFocus();
            }
        });

        jButtonLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonLoginActionPerformed(evt);
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    private void applyModernStyling() {
        JPanel outer = new JPanel(new BorderLayout(0, 14));
        outer.setBackground(ModernTheme.APP_BG);
        outer.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.X_AXIS));
        header.setOpaque(false);

        ImageIcon rawIcon = new ImageIcon(classloader.getResource("dialer.png"));
        Image scaled = rawIcon.getImage().getScaledInstance(36, 36, Image.SCALE_SMOOTH);
        JLabel iconLabel = new JLabel(new ImageIcon(scaled));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("SprintBot Dialer");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setForeground(ModernTheme.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Sign in to manage campaigns and records");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 12f));
        subtitle.setForeground(ModernTheme.TEXT_MUTED);
        titleBox.add(title);
        titleBox.add(subtitle);

        header.add(iconLabel);
        header.add(Box.createHorizontalStrut(12));
        header.add(titleBox);
        outer.add(header, BorderLayout.NORTH);

        ModernTheme.styleCardPanel(jLoginPanel);
        jLoginPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernTheme.BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        Dimension fieldSize = new Dimension(240, 34);
        jTextApi.setPreferredSize(fieldSize);
        jTextUsername.setPreferredSize(fieldSize);
        jPassword.setPreferredSize(fieldSize);

        jTextApi.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "https://api.example.com");
        jTextUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter username");
        jPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter password");
        jPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");

        jLabel3.setForeground(ModernTheme.TEXT_MUTED);
        jLabel1.setForeground(ModernTheme.TEXT_MUTED);
        jLabel2.setForeground(ModernTheme.TEXT_MUTED);
        jCheckBoxRemember.setOpaque(false);
        jCheckBoxRemember.setText("Remember credentials");

        jButtonLogin.setText("Sign In");
        jButtonLogin.setPreferredSize(new Dimension(240, 36));
        ModernTheme.stylePrimaryButton(jButtonLogin);

        outer.add(jLoginPanel, BorderLayout.CENTER);
        setContentPane(outer);
    }

    private void jButtonLoginActionPerformed(java.awt.event.ActionEvent evt) {
        SprintBotApiClient client = new SprintBotApiClient(); 
        
        if(jTextUsername.getText().length() == 0 || jPassword.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this, "Please enter Username and Password", "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Config.api = jTextApi.getText(); 
        
        String token = client.serverLogin(jTextUsername.getText(), String.valueOf(jPassword.getPassword()));
        
        if(token == null)
        {
            JOptionPane.showMessageDialog(this, "Invalid Username or Password");
        }
        else
        {
            Config.token = token; 
            Config.lastUser = Base64Coder.strencoder(jTextUsername.getText()); 
            
            if(jCheckBoxRemember.isSelected())
                Config.password = Tools.passwdEncoder(jPassword.getPassword());
            else
                Config.password = "";
            
            Config.saveConfigFile();
            Main m = new Main(); 
            m.setVisible(true);
            this.setVisible(false);
        }
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        jLoginPanel = new javax.swing.JPanel();
        jLoginPanel.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(6, 2, new java.awt.Insets(20, 20, 20, 20), 10, 10));
        jLoginPanel.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel3 = new javax.swing.JLabel();
        jLabel3.setText("API URL:");
        jLoginPanel.add(jLabel3, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        jTextApi = new javax.swing.JTextField();
        jLoginPanel.add(jTextApi, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(180, -1), null, 0, false));

        jLabel1 = new javax.swing.JLabel();
        jLabel1.setText("Username:");
        jLoginPanel.add(jLabel1, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        jTextUsername = new javax.swing.JTextField();
        jLoginPanel.add(jTextUsername, new com.intellij.uiDesigner.core.GridConstraints(1, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(180, -1), null, 0, false));

        jLabel2 = new javax.swing.JLabel();
        jLabel2.setText("Password:");
        jLoginPanel.add(jLabel2, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        jPassword = new javax.swing.JPasswordField();
        jLoginPanel.add(jPassword, new com.intellij.uiDesigner.core.GridConstraints(2, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(180, -1), null, 0, false));

        jButtonLogin = new javax.swing.JButton();
        jButtonLogin.setText("Login");
        jLoginPanel.add(jButtonLogin, new com.intellij.uiDesigner.core.GridConstraints(3, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        jCheckBoxRemember = new javax.swing.JCheckBox();
        jCheckBoxRemember.setText("Remember");
        jLoginPanel.add(jCheckBoxRemember, new com.intellij.uiDesigner.core.GridConstraints(4, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));

        com.intellij.uiDesigner.core.Spacer spacer1 = new com.intellij.uiDesigner.core.Spacer();
        jLoginPanel.add(spacer1, new com.intellij.uiDesigner.core.GridConstraints(5, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_VERTICAL, 1, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public javax.swing.JComponent $$$getRootComponent$$$() {
        return jLoginPanel;
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        ModernTheme.setup();

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Login().setVisible(true);
            }
        });
    }
}
