/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.gui;


import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import org.slf4j.LoggerFactory;
import pl.sprint.bot.dialer.client.Base64Coder;
import pl.sprint.bot.dialer.client.Config;
import pl.sprint.bot.dialer.client.SprintBotApiClient;
import pl.sprint.bot.dialer.client.TokenExpiredException;
import pl.sprint.bot.dialer.client.Tools;
import pl.sprint.bot.dialer.model.Billing;
import pl.sprint.bot.dialer.model.Campaign;
import pl.sprint.bot.dialer.model.CampaignModel;
import pl.sprint.bot.dialer.model.ContactRecordModel;
import pl.sprint.bot.dialer.model.CsvFile;
import pl.sprint.bot.dialer.model.Customer;
import pl.sprint.bot.dialer.model.PhoneInfo;
import pl.sprint.bot.dialer.model.RecordsCounts;
import pl.sprint.bot.dialer.model.SortDir;
import pl.sprint.bot.dialer.model.StatusRecord;
import pl.sprint.bot.dialer.model.StrategiesModel;
import pl.sprint.bot.dialer.model.StrategyModel;
import pl.sprint.bot.dialer.model.UploadFileResponse;

/**
 *
 * @author Sławomir Kostrzewa
 */
public class Main extends javax.swing.JFrame {

    private static final String VERSION = loadVersion();

    private static String loadVersion() {
        try (InputStream is = Main.class.getResourceAsStream("/version.properties")) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                String version = props.getProperty("app.version");
                if (version != null && !version.isBlank() && !version.contains("${")) {
                    return version.trim();
                }
            }
        } catch (Exception ex) {
            logger.warn("Could not read version.properties", ex);
        }
        String manifestVersion = Main.class.getPackage().getImplementationVersion();
        return (manifestVersion != null && !manifestVersion.isBlank()) ? manifestVersion : "dev";
    }
    
    private final Color defaultButtonColor;
    private final Color defaultButtonForeground;
    private final static org.slf4j.Logger logger = LoggerFactory.getLogger(Main.class); 
    private final SprintBotApiClient apiClient;
    private List<Campaign> campaigns;
    private List<String> strategies;
    private int selectedCampaignIdx = -1;
    private int selectedStrategyIdx = -1;
    private long selectedRecord = -1;
    private int selectedFilter = 3;
    private final Timer timer;
    private final Border defaultTableBorder;
    private final AtomicBoolean campaignsLoading = new AtomicBoolean(false);
    private final AtomicInteger activeRequests = new AtomicInteger(0);
    private final LoadingOverlay loadingOverlay = new LoadingOverlay();
    private Point hintCell;
    
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm";
    /**
     * Creates new form Main
     */
    public Main() {
        $$$setupUI$$$();
        setContentPane(rootPanel);
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SprintBot Dialer client");
        
        initTableModels();
        initListeners();

        ClassLoader classloader = Thread.currentThread().getContextClassLoader();
        ImageIcon img = new ImageIcon(Objects.requireNonNull(classloader.getResource("dialer.png")));
        this.setIconImage(img.getImage());
        
        this.setResizable(true);
        this.setMinimumSize(new Dimension(1080, 680));
        this.jListCampaigns.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.jListStrategies.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);        
        this.jListCampaignsRec.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.jTableRecords.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.jButtonDelteRecord.setEnabled(false);
        
        this.jTableCampaignReadOnly.setEnabled(false);
           
        
        
        this.apiClient = new SprintBotApiClient(); 
        this.setCampaigns(0, true,"Main");
        
        this.setStrategies(0);
        
        MouseListener mljListCampaigns = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                if (SwingUtilities.isLeftMouseButton(evt)) {
                    if (jListCampaigns.getSelectedIndex() != -1) {
                        int index = jListCampaigns.locationToIndex(evt.getPoint());                        
                        logger.debug("mljListCampaigns index: " + index);
                        setSelectedCampaign(index);             
                    }
                }
            }
        };
        jListCampaigns.addMouseListener(mljListCampaigns);
                
        
       ListSelectionListener listSelectionListenerCampaignsForRecords = listSelectionEvent -> {
         jButtonDelteRecord.setEnabled(false);
         boolean adjust = listSelectionEvent.getValueIsAdjusting();
         if (!adjust) {
             JList<?> list = (JList<?>) listSelectionEvent.getSource();
             int[] selections = list.getSelectedIndices();
             for (int selection : selections) {
                 setSelectedCampaignForRecords(selection);
             }
         }
       };
         jListCampaignsRec.addListSelectionListener(listSelectionListenerCampaignsForRecords); 
                           
         
        ListSelectionListener listSelectionListenerStrategies = listSelectionEvent -> {
            boolean adjust = listSelectionEvent.getValueIsAdjusting();
            if (!adjust) {
              JList<?> list = (JList<?>) listSelectionEvent.getSource();
            int[] selections = list.getSelectedIndices();
              for (int selection : selections) {
                  setSelectedStrategy(selection);
              }
          }
        };
         jListStrategies.addListSelectionListener(listSelectionListenerStrategies);   
         
        //timer event
        ActionListener al = ae -> setCampaignsAsync(selectedCampaignIdx, true, "Timer");
         
        timer = new Timer(5000, al);
        timer.start();
         
         
        ChangeListener changeListener = changeEvent -> {
             jButtonDelteRecord.setEnabled(false);
             JTabbedPane sourceTabbedPane = (JTabbedPane) changeEvent.getSource();
             int index = sourceTabbedPane.getSelectedIndex();
             if (index < 0) {
                 return;
             }
             String title = sourceTabbedPane.getTitleAt(index);

             sourceTabbedPane.revalidate();
             sourceTabbedPane.repaint();

             logger.debug("tab changed to: {}, selectedCampaignIdx: {}", title, selectedCampaignIdx);
             if (title.equalsIgnoreCase("Campaign")) {
                 setTimer(true);
                 setCampaignsAsync(selectedCampaignIdx, true, "JTabbedPane - Campaign");
             } else if (title.equalsIgnoreCase("Record")) {
                 setTimer(false);
                 setCampaignsAsync(selectedCampaignIdx, false, "JTabbedPane - Record");
             } else if (title.equalsIgnoreCase("PhoneInfo")) {
                 setTimer(false);
                 runAsync(
                         apiClient::getAllPhoneInfos,
                         this::updatePhoneInfoTable,
                         ex -> {
                             logger.error("changeListener getAllPhoneInfos Error", ex);
                             msgBox("Problem with getting PhoneInfo error: " + ex.getMessage());
                         });
             } else if (title.equalsIgnoreCase("Billing")) {
                 setTimer(false);
                 runAsync(
                         apiClient::getAllBillings,
                         this::updateBillingTable,
                         ex -> {
                             logger.error("changeListener getAllBillings Error", ex);
                             msgBox("Problem with getting getAllBillings error: " + ex.getMessage());
                         });
             } else if (title.equalsIgnoreCase("Customer")) {
                 setTimer(false);
                 runAsync(
                         apiClient::getCustomers,
                         this::updateCustomerTable,
                         ex -> {
                             logger.error("changeListener getCustomers Error", ex);
                             msgBox("Problem with getting getCustomers error: " + ex.getMessage());
                         });
             }
         };
         this.jTabbedPaneMain.addChangeListener(changeListener);                                   
         
        defaultButtonColor = jButtonCampaignRefrech.getBackground();
        defaultButtonForeground = jButtonCampaignRefrech.getForeground();
        applyModernStyling();
        setGlassPane(loadingOverlay);
        defaultTableBorder = jTableCampaignEditable.getBorder();
                
        this.setTitle("Sprint Dialer Client v." + VERSION);
        pack();
        setSize(new Dimension(Math.max(getWidth(), 1180), Math.max(getHeight(), 740)));
        setLocationRelativeTo(null);
    }

    private void applyModernStyling() {
        rootPanel.setBackground(ModernTheme.APP_BG);
        rootPanel.setOpaque(true);
        rootPanel.setDoubleBuffered(true);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        jTabbedPaneMain.setOpaque(true);
        jTabbedPaneMain.setBackground(ModernTheme.APP_BG);
        jTabbedPaneMain.setDoubleBuffered(true);

        JPanel[] tabContainers = {jPanel2, jPanel3, jPanel4, jPanel8, jPanel9, jPanel10};
        for (JPanel panel : tabContainers) {
            panel.setBackground(ModernTheme.APP_BG);
            panel.setOpaque(true);
            panel.setDoubleBuffered(true);
            panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));
        }

        ModernTheme.styleCardPanel(jPanel5);
        ModernTheme.styleCardPanel(jPanleCampaign);
        ModernTheme.styleCardPanel(jPanel6);
        ModernTheme.styleCardPanel(jPanel7);
        for (JPanel card : new JPanel[]{jPanel5, jPanleCampaign, jPanel6, jPanel7}) {
            card.setOpaque(true);
            card.setDoubleBuffered(true);
        }

        jPanleCampaign.remove(cName);
        cName.setFont(cName.getFont().deriveFont(Font.BOLD, 16f));
        cName.setForeground(ModernTheme.TEXT_PRIMARY);
        cName.setHorizontalAlignment(SwingConstants.RIGHT);
        cName.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
        JPanel tabTrailingPanel = new JPanel(new BorderLayout());
        tabTrailingPanel.setOpaque(false);
        tabTrailingPanel.add(cName, BorderLayout.EAST);
        jTabbedPaneMain.putClientProperty(FlatClientProperties.TABBED_PANE_TRAILING_COMPONENT, tabTrailingPanel);

        JScrollPane[] scrollPanes = {
            jScrollPane1, jScrollPane2, jScrollPane3, jScrollPane4, jScrollPane5,
            jScrollPane6, jScrollPane7, jScrollPane8, jScrollPane9, jScrollPane10
        };
        for (JScrollPane sp : scrollPanes) {
            ModernTheme.styleScrollPane(sp);
        }

        ModernTheme.styleList(jListCampaigns);
        ModernTheme.styleList(jListStrategies);
        ModernTheme.styleList(jListCampaignsRec);

        JTable[] tables = {
            jTableCampaignEditable, jTableCampaignReadOnly, jTableStrategy,
            jTableRecords, jTablePhoneInfo, jTableBilling, jTableCustomer
        };
        for (JTable table : tables) {
            ModernTheme.styleTable(table);
        }

        ModernTheme.styleSearchField(jTextFilter, "Filter records...");
        ModernTheme.styleSearchField(jTextFilterPhoneInfo, "Filter phone info...");
        ModernTheme.styleSearchField(jTextFilterBilling, "Filter billing...");
        ModernTheme.styleSearchField(jTextFilterCustomer, "Filter customers...");

        ModernTheme.stylePrimaryButton(jButtonAddCampaign);
        ModernTheme.stylePrimaryButton(jButtonAddStrategy);
        ModernTheme.stylePrimaryButton(jButtonUpload);

        ModernTheme.styleDangerButton(jButtonDeleteCampaign);
        ModernTheme.styleDangerButton(jButtonUpdateStrategy1);
        ModernTheme.styleDangerButton(jButtonDelteRecord);
    }
        
    
        

    private void initTableModels() {
        jTableCampaignEditable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "NAME", "VALUE"
            }
        ));

        jTableCampaignReadOnly.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "NAME", "VALUE"
            }
        ));

        jTablePhoneInfo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "CNT", "DNC", "PHONE"
            }
        ) {
            final boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        if (jTablePhoneInfo.getColumnModel().getColumnCount() > 0) {
            jTablePhoneInfo.getColumnModel().getColumn(0).setResizable(false);
            jTablePhoneInfo.getColumnModel().getColumn(0).setPreferredWidth(5);
            jTablePhoneInfo.getColumnModel().getColumn(1).setResizable(false);
            jTablePhoneInfo.getColumnModel().getColumn(2).setResizable(false);
            jTablePhoneInfo.getColumnModel().getColumn(3).setResizable(false);
        }

        jTableBilling.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "CAMPAIGN", "CUSTOMER ID", "PHONE", "PHONE STATUS", "DATE TIME"
            }
        ) {
            final boolean[] canEdit = new boolean [] {
                false, false, false, false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        if (jTableBilling.getColumnModel().getColumnCount() > 0) {
            jTableBilling.getColumnModel().getColumn(0).setResizable(false);
            jTableBilling.getColumnModel().getColumn(0).setPreferredWidth(5);
            jTableBilling.getColumnModel().getColumn(1).setResizable(false);
            jTableBilling.getColumnModel().getColumn(2).setResizable(false);
            jTableBilling.getColumnModel().getColumn(3).setResizable(false);
            jTableBilling.getColumnModel().getColumn(4).setResizable(false);
            jTableBilling.getColumnModel().getColumn(5).setResizable(false);
        }

        jTableCustomer.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "CUSTOMER ID", "NAME", "SURNAME", "NOTES"
            }
        ) {
            final boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        if (jTableCustomer.getColumnModel().getColumnCount() > 0) {
            jTableCustomer.getColumnModel().getColumn(0).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(0).setPreferredWidth(5);
            jTableCustomer.getColumnModel().getColumn(1).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(2).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(3).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(4).setResizable(false);
        }
    }

    private void initListeners() {
        // Campaign tab buttons
        jButtonAddCampaign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonAddCampaignActionPerformed(evt);
            }
        });
        jButtonUpdateCampaign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonUpdateCampaignActionPerformed(evt);
            }
        });
        jButtonDeleteCampaign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonDeleteCampaignActionPerformed(evt);
            }
        });
        jButtonPause.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonPauseActionPerformed(evt);
            }
        });
        jButtonStopStart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonStopStartActionPerformed(evt);
            }
        });
        jButtonCampaignRefrech.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonCampaignRefrechActionPerformed(evt);
            }
        });

        // Strategy tab buttons
        jButtonAddStrategy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonAddStrategyActionPerformed(evt);
            }
        });
        jButtonUpdateStrategy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonUpdateStrategyActionPerformed(evt);
            }
        });
        jButtonUpdateStrategy1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonUpdateStrategy1ActionPerformed(evt);
            }
        });
        jButtonStrategyRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonStrategyRefreshActionPerformed(evt);
            }
        });

        // Record tab buttons
        jButtonUpload.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonUploadActionPerformed(evt);
            }
        });
        jButtonAllRecords.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonAllRecordsActionPerformed(evt);
            }
        });
        jButtonActive.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonActiveActionPerformed(evt);
            }
        });
        jButtonClosedRecords.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonClosedRecordsActionPerformed(evt);
            }
        });
        jButtonWaitingRecords.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonWaitingRecordsActionPerformed(evt);
            }
        });
        jButtonRefreshRecords.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonRefreshRecordsActionPerformed(evt);
            }
        });
        jButtonDelteRecord.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonDelteRecordActionPerformed(evt);
            }
        });

        // Tables and Text fields listeners
        jTableCampaignEditable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jTableCampaignEditableMousePressed(evt);
            }
        });

        jTableRecords.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jTableRecordsMousePressed(evt);
            }
        });

        jTextFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextFilterActionPerformed(evt);
            }
        });
        jTextFilter.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextFilterKeyReleased(evt);
            }
        });

        jTextFilterPhoneInfo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextFilterPhoneInfoKeyReleased(evt);
            }
        });

        jTextFilterBilling.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextFilterBillingKeyReleased(evt);
            }
        });

        jTextFilterCustomer.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextFilterCustomerKeyReleased(evt);
            }
        });
    }

    private void setSelectedStrategy(int idx) {
        String strategyName = strategies.get(idx);   
        
        selectedStrategyIdx = idx;
        
        try {
            StrategiesModel s = apiClient.getStrategyByName(strategyName); 
            
            DefaultTableModel dtm = new DefaultTableModel(0, 0) {
                @Override
                public boolean isCellEditable(int row, int column)
                {    
                    // make read only fields except column 1
                    return column == 1 || column == 2 || column == 3 || column == 4;
                }
            };
            
            String[] columnNames = new String[] {"NAME", "COUNT", "INTERVAL", "RECORDSTATUS"};
            dtm.setColumnIdentifiers(columnNames);
            dtm.addRow(new Object[] 
            {
                "UNKNOWN", 
                s.getStrategy_UNKNOWN().getIterance(),
                s.getStrategy_UNKNOWN().getInteraction(),
                s.getStrategy_UNKNOWN().getRecordStatus(),
            });
            dtm.addRow(new Object[] 
            {
                "NEW", 
                s.getStrategy_NEW().getIterance(),
                s.getStrategy_NEW().getInteraction(),
                s.getStrategy_NEW().getRecordStatus(),
            });
            
            dtm.addRow(new Object[] 
            {
                "BUSY", 
                s.getStrategy_BUSY().getIterance(),
                s.getStrategy_BUSY().getInteraction(),
                s.getStrategy_BUSY().getRecordStatus(),
            });
            dtm.addRow(new Object[] 
            {
                "NO_ANSWER", 
                s.getStrategy_NO_ANSWER().getIterance(),
                s.getStrategy_NO_ANSWER().getInteraction(),
                s.getStrategy_NO_ANSWER().getRecordStatus(),
            });
            dtm.addRow(new Object[] 
            {
                "FAX", 
                s.getStrategy_FAX().getIterance(),
                s.getStrategy_FAX().getInteraction(),
                s.getStrategy_FAX().getRecordStatus(),
            });
            dtm.addRow(new Object[] 
            {
                "VOICEMAIL", 
                s.getStrategy_VOICEMAIL().getIterance(),
                s.getStrategy_VOICEMAIL().getInteraction(),
                s.getStrategy_VOICEMAIL().getRecordStatus(),
            });
            dtm.addRow(new Object[] 
            {
                "ERROR", 
                s.getStrategy_ERROR().getIterance(),
                s.getStrategy_ERROR().getInteraction(),
                s.getStrategy_ERROR().getRecordStatus(),
            });
            dtm.addRow(new Object[] 
            {
                "DNC", 
                s.getStrategy_DNC().getIterance(),
                s.getStrategy_DNC().getInteraction(),
                s.getStrategy_DNC().getRecordStatus(),
            });
            dtm.addRow(new Object[] 
            {
                "EMPTY", 
                s.getStrategy_EMPTY().getIterance(),
                s.getStrategy_EMPTY().getInteraction(),
                s.getStrategy_EMPTY().getRecordStatus(),
            });
            
            
            
            
            this.jTableStrategy.setModel(dtm);
            
        } catch (Exception ex) {
            logger.error("setSelectedStrategy getStrategyByName Error : " + ex, ex);
            JOptionPane.showMessageDialog(this, "Problem with getting Strategy error: " + ex.getMessage());
        }
        
        
    }
    
    private void setSelectedCampaign(int idx){
        Campaign c = campaigns.get(idx);
        
        selectedCampaignIdx = idx;
                        
        RecordsCounts cnts = new RecordsCounts(); 
        
        try {
            cnts = apiClient.getCampaignCounts(c.getId()); 
        } catch (Exception ex) {
            logger.error("setSelectedCampaign getCampaignCounts Error : " + ex, ex); 
        }
        
        
        boolean inProgress = false;
        if(cnts.getCntActive() > 0)
            inProgress = true;
                        
        
        jButtonStopStart.setEnabled(!inProgress);
        
        cName.setText(c.getName().toUpperCase());
        
        DefaultTableModel dtmRO = new DefaultTableModel(0, 0);
        String[] columnNames = new String[] {"NAME", "VALUE"};
        dtmRO.setColumnIdentifiers(columnNames);
        
        
        dtmRO.addRow(new Object[] {"ID", c.getId()});
        dtmRO.addRow(new Object[] {"FILE", c.getFile()});
        dtmRO.addRow(new Object[] {"ACTIVE", c.isActive()});
        dtmRO.addRow(new Object[] {"PAUSED", c.isPaused()});
        dtmRO.addRow(new Object[] {"STARTED", c.getStartTimestamp()});
        dtmRO.addRow(new Object[] {"STOPPED", c.getStopTimestamp()});
        dtmRO.addRow(new Object[] {"IN PROGRESS",inProgress});
        
        dtmRO.addRow(new Object[] {"ALL RECORDS", cnts.getCntAll()});
        dtmRO.addRow(new Object[] {"ACTIVE RECORDS", cnts.getCntActive()});
        dtmRO.addRow(new Object[] {"CLOSED RECORDS", cnts.getCntClosed()});
        dtmRO.addRow(new Object[] {"WAITING RECORDS", cnts.getCntWaiting()});
        dtmRO.addRow(new Object[] {"", ""});
        dtmRO.addRow(new Object[] {"", ""});
        
        
       
        this.jTableCampaignReadOnly.setModel(dtmRO);
                        
        DefaultTableModel dtmEdit = new DefaultTableModel(0, 0) {

            @Override
            public boolean isCellEditable(int row, int column)
            {    
                // make read only fields except column 1
                return column == 1;
            }
            
            @Override
            public void fireTableCellUpdated(int firstRow, int lastRow) {

            }
        };
        
        
        
        dtmEdit.setColumnIdentifiers(columnNames);
        
        dtmEdit.addRow(new Object[] {"BOTNAME", c.getBotname()});
        dtmEdit.addRow(new Object[] {"START CAMPAIGN", (c.getStartCampaign())});
        dtmEdit.addRow(new Object[] {"STOP CAMPAIGN", (c.getStopCampaign())});
        dtmEdit.addRow(new Object[] {"START TIME", c.getStarttime()});
        dtmEdit.addRow(new Object[] {"STOP TIME", c.getEndtime()});
        dtmEdit.addRow(new Object[] {"CHANNELS", c.getChannels()});
        dtmEdit.addRow(new Object[] {"BOT PHONE", c.getDnis()});
        dtmEdit.addRow(new Object[] {"IGNORE DNC", c.isIgnoreDNC()});        
        dtmEdit.addRow(new Object[] {"DESCRIPTION", c.getDescription()});
        dtmEdit.addRow(new Object[] {"STRATEGY", c.getStrategyName()});
        dtmEdit.addRow(new Object[] {"TRANSFER GENERAL VDN", c.getGeneralTransferNo()});
        dtmEdit.addRow(new Object[] {"SORT BY", c.getSortBy()});
        dtmEdit.addRow(new Object[] {"SORT DIR", c.getSortDir()});
        dtmEdit.addRow(new Object[] {"MAX RECORD LIFE MINUTES", c.getMaxRecordLifeMinutes()});
        dtmEdit.addRow(new Object[] {"PREFIX", c.getPrefix()});
        dtmEdit.addRow(new Object[] {"PRIORITY", c.getPriority()});
        
        this.jTableCampaignEditable.setModel(dtmEdit);
        
        
        if(c.isActive()) {
            this.jButtonStopStart.setText("STOP");
            ModernTheme.styleDangerButton(this.jButtonStopStart);
        } else {
            this.jButtonStopStart.setText("START");
            ModernTheme.styleSuccessButton(this.jButtonStopStart);
        }
        if(c.isPaused()) {
            this.jButtonPause.setText("UNPAUSE");
            ModernTheme.styleWarningButton(this.jButtonPause);
        } else {
            this.jButtonPause.setText("PAUSE");
            ModernTheme.styleDefaultButton(this.jButtonPause, defaultButtonColor, defaultButtonForeground);
        }
    }
    private void setSelectedCampaignForRecords(int idx) {
        if (campaigns == null || idx < 0 || idx >= campaigns.size()) {
            return;
        }
        Campaign c = campaigns.get(idx);
        logger.debug("setSelectedCampaignForRecords idx: " + idx);

        selectedCampaignIdx = idx;
        selectedFilter = 3;
        long campaignId = c.getId();
        runAsync(
                () -> apiClient.getRecordsByCampaignId(campaignId),
                records -> {
                    updateRecordsTable(records);
                    applyRecordFilterAndResetSelection();
                },
                ex -> logger.error("setSelectedCampaignForRecords getRecordsByCampaignId Error : " + ex, ex));
    }
    private void getRecordsByCampaignIdAndStatus(StatusRecord status) {
        Campaign c = campaigns.get(selectedCampaignIdx);
                
        List<ContactRecordModel> records = new ArrayList<>(); 
        try {
            records = apiClient.getRecordsByCampaignIdAndStatus(c.getId(), status);
        } catch (Exception ex) {
            logger.error("setSelectedCampaignForRecords getRecordsByCampaignId Error : " + ex, ex); 
        }
        
        updateRecordsTable(records);
        
    }
    private void getRecordsByCampaignId()
    {
        Campaign c = campaigns.get(selectedCampaignIdx);
                
        List<ContactRecordModel> records = new ArrayList<>(); 
        try {
            records = apiClient.getRecordsByCampaignId(c.getId());
        } catch (Exception ex) {
            logger.error("getRecordsByCampaignId Error : " + ex, ex); 
        }
        
        updateRecordsTable(records);
        
    }
    
    
    
    private void updateRecordsTable(List<ContactRecordModel> records) {
        DefaultTableModel dtm = TableHelper.createReadOnlyModel(
                "ID", "STATUS", "CUSTOMERID", "PHONE1", "STATUS", "CNT", "PHONE2", "STATUS", "CNT");

        for (ContactRecordModel crm : records) {
            dtm.addRow(new Object[] {
                crm.getId(), crm.getStatus(),
                crm.getCustomer().getCustomerId(),
                crm.getPhoneModel().getPhone1(), crm.getPhoneModel().getStatusPhone1(), crm.getPhoneModel().getCntPhone1(),
                crm.getPhoneModel().getPhone2(), crm.getPhoneModel().getStatusPhone2(), crm.getPhoneModel().getCntPhone2()
            });
        }

        TableHelper.applyModel(this.jTableRecords, dtm, 30, 0, 5, 8);
    }

    private void updatePhoneInfoTable(List<PhoneInfo> phoneInfo) {
        DefaultTableModel dtm = TableHelper.createReadOnlyModel("PHONE", "COUNT", "DNC");

        for (PhoneInfo pi : phoneInfo) {
            dtm.addRow(new Object[] {
                pi.getPhone(),
                pi.getCnt(),
                pi.isDnc()
            });
        }

        TableHelper.applyModel(this.jTablePhoneInfo, dtm, 0);
    }

    private void updateBillingTable(List<Billing> billing) {
        DefaultTableModel dtm = TableHelper.createReadOnlyModel(
                "PHONE", "PHONE STATUS", "CAMPAIGN", "CUSTOMER ID", "DATE TIME");

        for (Billing b : billing) {
            dtm.addRow(new Object[] {
                b.getPhoneNumber(),
                b.getPhoneStatus(),
                b.getCampaigName(),
                b.getCustomerId(),
                b.getTs()
            });
        }

        TableHelper.applyModel(this.jTableBilling, dtm, 10, 0);
    }

    private void updateCustomerTable(List<Customer> customer) {
        DefaultTableModel dtm = TableHelper.createReadOnlyModel(
                "ID", "CUSTOMER ID", "NAME", "SURNAME", "NOTES");

        for (Customer c : customer) {
            dtm.addRow(new Object[] {
                c.getId(),
                c.getCustomerId(),
                c.getName(),
                c.getSurname(),
                c.getNotes()
            });
        }

        TableHelper.applyModel(this.jTableCustomer, dtm, 10, 0);
        
    }
    
    
    
    private void beginLoadingIndicator() {
        if (activeRequests.incrementAndGet() > 0) {
            loadingOverlay.setActive(true);
        }
    }

    private void endLoadingIndicator() {
        if (activeRequests.decrementAndGet() <= 0) {
            activeRequests.set(0);
            loadingOverlay.setActive(false);
        }
    }

    private <T> void runAsync(Callable<T> task, Consumer<T> onSuccess, Consumer<Exception> onError) {
        runAsync(task, onSuccess, onError, true);
    }

    private <T> void runAsync(Callable<T> task, Consumer<T> onSuccess, Consumer<Exception> onError, boolean blockUI) {
        if (blockUI) {
            beginLoadingIndicator();
        }
        new SwingWorker<T, Void>() {
            private Exception error;

            @Override
            protected T doInBackground() {
                try {
                    return task.call();
                } catch (Exception ex) {
                    this.error = ex;
                    return null;
                }
            }

            @Override
            protected void done() {
                if (blockUI) {
                    endLoadingIndicator();
                }
                if (error != null) {
                    onError.accept(error);
                    return;
                }
                try {
                    onSuccess.accept(get());
                } catch (Exception ex) {
                    onError.accept(ex);
                }
            }
        }.execute();
    }

    private void setCampaignsAsync(int idx, boolean auto, String source) {
        if (!campaignsLoading.compareAndSet(false, true)) {
            logger.debug("Skipping overlapping setCampaignsAsync from source: {}", source);
            return;
        }
        boolean blockUI = !"Timer".equals(source);
        logger.debug("setCampaignsAsync idx: {} auto: {} source: {}", idx, auto, source);
        runAsync(
                () -> {
                    try {
                        return apiClient.getCampaigns();
                    } catch (TokenExpiredException tex) {
                        logger.warn("Token expired during {}, refreshing token", source);
                        refreshAuthToken();
                        return apiClient.getCampaigns();
                    }
                },
                fetchedCampaigns -> {
                    campaignsLoading.set(false);
                    applyCampaignsToUI(fetchedCampaigns, idx, auto);
                },
                ex -> {
                    campaignsLoading.set(false);
                    logger.error("setCampaignsAsync Error (" + source + ") : " + ex, ex);
                    if (blockUI) {
                        msgBox("Problem with getting Campaigns error: " + ex.getMessage());
                    }
                },
                blockUI);
    }

    private void applyCampaignsToUI(List<Campaign> fetchedCampaigns, int idx, boolean auto) {
        campaigns = fetchedCampaigns;
        DefaultListModel<String> campaignList = new DefaultListModel<>();

        if (campaigns == null || campaigns.isEmpty()) {
            this.jListCampaigns.setModel(campaignList);
            this.jListCampaignsRec.setModel(campaignList);
            return;
        }

        for (Campaign c : campaigns) {
            campaignList.addElement(c.getName());
        }

        int safeIdx = (idx >= 0 && idx < campaigns.size()) ? idx : 0;
        this.jListCampaigns.setModel(campaignList);
        this.jListCampaigns.setSelectedIndex(safeIdx);

        if (!auto) {
            this.jListCampaignsRec.setModel(campaignList);
            this.jListCampaignsRec.setSelectedIndex(safeIdx);
        }

        setSelectedCampaign(safeIdx);
    }

    private void setCampaigns(int idx, boolean auto, String source) {
        logger.debug("setCampaigns idx: " + idx + " auto: " + auto + " source: " + source);
        try {
            applyCampaignsToUI(apiClient.getCampaigns(), idx, auto);
        } catch (TokenExpiredException tex) {
            logger.error("setCampaigns Error : " + tex, tex);
            refreshAuthToken();
        } catch (Exception ex) {
            logger.error("setCampaigns Error : " + ex, ex);
            JOptionPane.showMessageDialog(this, "Problem with getting Campaigns error: " + ex.getMessage());
        }
    }
    private void setStrategies(int idx)
    {
        try {                         
            strategies = apiClient.getAllStrategyNames();
            
            DefaultListModel<String> strategyList = new DefaultListModel<>();
                        
            for(String s: strategies)
            {                 
                strategyList.addElement(s);   
            }            
            this.jListStrategies.setModel(strategyList);
            this.jListStrategies.setSelectedIndex(idx);     
            
            setSelectedStrategy(idx);
            
        } catch (Exception ex) {
            logger.error("setStrategies Error : " + ex, ex); 
            JOptionPane.showMessageDialog(this, "Problem with getting Strategies error: " + ex.getMessage());
        }
    }
    
    private void msgBoxOption(String message, String title, int option)
    {
        JOptionPane.showMessageDialog(this, message,title, option);
    }
    
    private void msgBox(String message)
    {
        JOptionPane.showMessageDialog(this, message);
    }
    
    
    private void refreshAuthToken() {
        Config.token = apiClient.serverLogin(
                Config.getSavedUsername(),
                Config.getSavedPassword());
    }

    private void applyRecordFilterAndResetSelection() {
        String query = jTextFilter.getText();
        if (!Tools.isEmpty(query)) {
            TableHelper.applyFilter(jTableRecords, query);
        }
        jButtonDelteRecord.setEnabled(false);
    }
    
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    
    
    
    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        rootPanel = new javax.swing.JPanel();
        rootPanel.setLayout(new GridLayoutManager(1, 1, new Insets(5, 5, 5, 5), -1, -1));

        jTabbedPaneMain = new javax.swing.JTabbedPane();
        rootPanel.add(jTabbedPaneMain, new GridConstraints(0,
                0,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                null,
                null,
                0,
                false));

        // Tab 1: Campaign
        jPanel2 = new javax.swing.JPanel();
        jPanel2.setLayout(new GridLayoutManager(1,
                1,
                new Insets(0, 0, 0, 0),
                -1,
                -1));
        jTabbedPaneMain.addTab("Campaign", jPanel2);

        jPanel5 = new javax.swing.JPanel();
        jPanel5.setBorder(BorderFactory.createEtchedBorder());
        jPanel5.setLayout(new GridLayoutManager(1,
                2,
                new Insets(5, 5, 5, 5),
                6,
                6));
        jPanel2.add(jPanel5, new GridConstraints(0,
                0,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                null,
                null,
                0,
                false));

        jScrollPane1 = new javax.swing.JScrollPane();
        jListCampaigns = new javax.swing.JList<>();
        jScrollPane1.setViewportView(jListCampaigns);
        jPanel5.add(jScrollPane1, new GridConstraints(0,
                0,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_FIXED,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                new java.awt.Dimension(160, -1),
                null,
                0,
                false));

        jPanleCampaign = new javax.swing.JPanel();
        jPanleCampaign.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanleCampaign.setLayout(new GridLayoutManager(3,
                6,
                new Insets(5, 5, 5, 5),
                6,
                6));
        jPanel5.add(jPanleCampaign, new GridConstraints(0,
                1,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                null,
                null,
                0,
                false));

        cName = new javax.swing.JLabel();
        cName.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        cName.setText("cName");
        jPanleCampaign.add(cName, new GridConstraints(0,
                0,
                1,
                6,
                GridConstraints.ANCHOR_EAST,
                GridConstraints.FILL_NONE,
                GridConstraints.SIZEPOLICY_FIXED,
                GridConstraints.SIZEPOLICY_FIXED,
                null,
                null,
                null,
                0,
                false));

        jScrollPane3 = new javax.swing.JScrollPane();
        jTableCampaignEditable = new javax.swing.JTable();
        jTableCampaignEditable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "NAME", "VALUE"
            }
        ));
        jScrollPane3.setViewportView(jTableCampaignEditable);
        jPanleCampaign.add(jScrollPane3, new GridConstraints(1,
                0,
                1,
                3,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                null,
                null,
                0,
                false));

        jScrollPane2 = new javax.swing.JScrollPane();
        jTableCampaignReadOnly = new javax.swing.JTable();
        jTableCampaignReadOnly.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "NAME", "VALUE"
            }
        ));
        jScrollPane2.setViewportView(jTableCampaignReadOnly);
        jPanleCampaign.add(jScrollPane2, new GridConstraints(1,
                3,
                1,
                3,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                new java.awt.Dimension(280, -1),
                null,
                0,
                false));

        jButtonAddCampaign = new javax.swing.JButton();
        jButtonAddCampaign.setText("ADD");
        jPanleCampaign.add(jButtonAddCampaign, new GridConstraints(2,
                0,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                GridConstraints.SIZEPOLICY_FIXED,
                null,
                null,
                null,
                0,
                false));

        jButtonUpdateCampaign = new javax.swing.JButton();
        jButtonUpdateCampaign.setText("UPDATE");
        jPanleCampaign.add(jButtonUpdateCampaign, new GridConstraints(2,
                1,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                GridConstraints.SIZEPOLICY_FIXED,
                null,
                null,
                null,
                0,
                false));

        jButtonDeleteCampaign = new javax.swing.JButton();
        jButtonDeleteCampaign.setText("DELETE");
        jPanleCampaign.add(jButtonDeleteCampaign, new GridConstraints(2,
                2,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                GridConstraints.SIZEPOLICY_FIXED,
                null,
                null,
                null,
                0,
                false));

        jButtonPause = new javax.swing.JButton();
        jButtonPause.setText("UNPAUSE");
        jPanleCampaign.add(jButtonPause, new GridConstraints(2,
                3,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                GridConstraints.SIZEPOLICY_FIXED,
                null,
                null,
                null,
                0,
                false));

        jButtonStopStart = new javax.swing.JButton();
        jButtonStopStart.setText("START");
        jPanleCampaign.add(jButtonStopStart, new GridConstraints(2,
                4,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                GridConstraints.SIZEPOLICY_FIXED,
                null,
                null,
                null,
                0,
                false));

        jButtonCampaignRefrech = new javax.swing.JButton();
        jButtonCampaignRefrech.setText("REFRESH");
        jPanleCampaign.add(jButtonCampaignRefrech, new GridConstraints(2,
                5,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                GridConstraints.SIZEPOLICY_FIXED,
                null,
                null,
                null,
                0,
                false));

        // Tab 2: Strategy
        jPanel3 = new javax.swing.JPanel();
        jPanel3.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1,
                1,
                new java.awt.Insets(0, 0, 0, 0),
                -1,
                -1));
        jTabbedPaneMain.addTab("Strategy", jPanel3);

        jPanel6 = new javax.swing.JPanel();
        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel6.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(2,
                2,
                new java.awt.Insets(5, 5, 5, 5),
                6,
                6));
        jPanel3.add(jPanel6, new GridConstraints(0,
                0,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                null,
                null,
                0,
                false));

        jScrollPane4 = new javax.swing.JScrollPane();
        jListStrategies = new javax.swing.JList<>();
        jScrollPane4.setViewportView(jListStrategies);
        jPanel6.add(jScrollPane4, new GridConstraints(0,
                0,
                2,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_FIXED,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                new java.awt.Dimension(160, -1),
                null,
                0,
                false));

        jScrollPane5 = new javax.swing.JScrollPane();
        jTableStrategy = new javax.swing.JTable();
        jScrollPane5.setViewportView(jTableStrategy);
        jPanel6.add(jScrollPane5, new GridConstraints(0,
                1,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                null,
                null,
                0,
                false));

        javax.swing.JPanel pbtns = new javax.swing.JPanel();
        pbtns.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1,
                5,
                new java.awt.Insets(0, 0, 0, 0),
                6,
                6));
        jPanel6.add(pbtns, new GridConstraints(1,
                1,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW,
                GridConstraints.SIZEPOLICY_FIXED,
                null,
                null,
                null,
                0,
                false));

        jButtonAddStrategy = new javax.swing.JButton();
        jButtonAddStrategy.setText("ADD");
        pbtns.add(jButtonAddStrategy, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(140, -1), null, 0, false));

        jButtonUpdateStrategy = new javax.swing.JButton();
        jButtonUpdateStrategy.setText("UPDATE");
        pbtns.add(jButtonUpdateStrategy, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(140, -1), null, 0, false));

        jButtonUpdateStrategy1 = new javax.swing.JButton();
        jButtonUpdateStrategy1.setText("DELETE");
        pbtns.add(jButtonUpdateStrategy1, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(140, -1), null, 0, false));

        jButtonStrategyRefresh = new javax.swing.JButton();
        jButtonStrategyRefresh.setText("REFRESH");
        pbtns.add(jButtonStrategyRefresh, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(140, -1), null, 0, false));

        pbtns.add(new Spacer(), new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));

        // Tab 3: Record
        jPanel4 = new javax.swing.JPanel();
        jPanel4.setLayout(new GridLayoutManager(1, 1, new java.awt.Insets(0, 0, 0, 0), -1, -1));
        jTabbedPaneMain.addTab("Record", jPanel4);

        jPanel7 = new javax.swing.JPanel();
        jPanel7.setBorder(BorderFactory.createEtchedBorder());
        jPanel7.setLayout(new GridLayoutManager(2, 9, new java.awt.Insets(5, 5, 5, 5), 6, 6));
        jPanel4.add(jPanel7, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));

        jScrollPane6 = new JScrollPane();
        jListCampaignsRec = new JList<>();
        jScrollPane6.setViewportView(jListCampaignsRec);
        jPanel7.add(jScrollPane6, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new java.awt.Dimension(160, -1), null, 0, false));

        jScrollPane7 = new JScrollPane();
        jTableRecords = new JTable();
        jScrollPane7.setViewportView(jTableRecords);
        jPanel7.add(jScrollPane7, new GridConstraints(0, 1, 1, 8, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));

        jButtonUpload = new JButton();
        jButtonUpload.setText("UPLOAD");
        jPanel7.add(jButtonUpload, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(160, -1), null, 0, false));

        jButtonAllRecords = new JButton();
        jButtonAllRecords.setText("ALL");
        jPanel7.add(jButtonAllRecords, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(90, -1), null, 0, false));

        jButtonActive = new JButton();
        jButtonActive.setText("ACTIVE");
        jPanel7.add(jButtonActive, new GridConstraints(1, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(90, -1), null, 0, false));

        jButtonClosedRecords = new JButton();
        jButtonClosedRecords.setText("CLOSED");
        jPanel7.add(jButtonClosedRecords, new GridConstraints(1, 3, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(90, -1), null, 0, false));

        jButtonWaitingRecords = new JButton();
        jButtonWaitingRecords.setText("WAITING");
        jPanel7.add(jButtonWaitingRecords, new GridConstraints(1, 4, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(90, -1), null, 0, false));

        jButtonRefreshRecords = new JButton();
        jButtonRefreshRecords.setText("REFRESH");
        jPanel7.add(jButtonRefreshRecords, new GridConstraints(1, 5, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(90, -1), null, 0, false));

        jPanel7.add(new Spacer(), new GridConstraints(1,
                6,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_WANT_GROW,
                1,
                null,
                null,
                null,
                0,
                false));

        jButtonDelteRecord = new JButton();
        jButtonDelteRecord.setText("DELETE");
        jPanel7.add(jButtonDelteRecord, new GridConstraints(1, 7, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(90, -1), null, 0, false));

        jTextFilter = new JTextField();
        jPanel7.add(jTextFilter, new GridConstraints(1,
                8,
                1,
                1,
                GridConstraints.ANCHOR_WEST,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_FIXED,
                GridConstraints.SIZEPOLICY_FIXED,
                null,
                new java.awt.Dimension(180, -1),
                null,
                0,
                false));

        // Tab 4: PhoneInfo
        jPanel8 = new javax.swing.JPanel();
        jPanel8.setLayout(new GridLayoutManager(2,
                2,
                new java.awt.Insets(0, 0, 0, 0),
                6,
                6));
        jTabbedPaneMain.addTab("PhoneInfo", jPanel8);

        jScrollPane8 = new javax.swing.JScrollPane();
        jTablePhoneInfo = new javax.swing.JTable();
        jTablePhoneInfo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "CNT", "DNC", "PHONE"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        if (jTablePhoneInfo.getColumnModel().getColumnCount() > 0) {
            jTablePhoneInfo.getColumnModel().getColumn(0).setResizable(false);
            jTablePhoneInfo.getColumnModel().getColumn(0).setPreferredWidth(5);
            jTablePhoneInfo.getColumnModel().getColumn(1).setResizable(false);
            jTablePhoneInfo.getColumnModel().getColumn(2).setResizable(false);
            jTablePhoneInfo.getColumnModel().getColumn(3).setResizable(false);
        }
        jScrollPane8.setViewportView(jTablePhoneInfo);
        jPanel8.add(jScrollPane8, new GridConstraints(0,
                0,
                1,
                2,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                null,
                null,
                0,
                false));

        jPanel8.add(new Spacer(), new GridConstraints(1,
                0,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_WANT_GROW,
                1,
                null,
                null,
                null,
                0,
                false));

        jTextFilterPhoneInfo = new JTextField();
        jPanel8.add(jTextFilterPhoneInfo, new GridConstraints(1,
                1,
                1,
                1,
                GridConstraints.ANCHOR_EAST,
                GridConstraints.FILL_NONE,
                GridConstraints.SIZEPOLICY_FIXED,
                GridConstraints.SIZEPOLICY_FIXED,
                null,
                new Dimension(314, -1),
                null,
                0,
                false));

        // Tab 5: Billing
        jPanel9 = new javax.swing.JPanel();
        jPanel9.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(2,
                2,
                new java.awt.Insets(0, 0, 0, 0),
                6,
                6));
        jTabbedPaneMain.addTab("Billing", jPanel9);

        jScrollPane9 = new javax.swing.JScrollPane();
        jTableBilling = new javax.swing.JTable();
        jTableBilling.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "CAMPAIGN", "CUSTOMER ID", "PHONE", "PHONE STATUS", "DATE TIME"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        if (jTableBilling.getColumnModel().getColumnCount() > 0) {
            jTableBilling.getColumnModel().getColumn(0).setResizable(false);
            jTableBilling.getColumnModel().getColumn(0).setPreferredWidth(5);
            jTableBilling.getColumnModel().getColumn(1).setResizable(false);
            jTableBilling.getColumnModel().getColumn(2).setResizable(false);
            jTableBilling.getColumnModel().getColumn(3).setResizable(false);
            jTableBilling.getColumnModel().getColumn(4).setResizable(false);
            jTableBilling.getColumnModel().getColumn(5).setResizable(false);
        }
        jScrollPane9.setViewportView(jTableBilling);
        jPanel9.add(jScrollPane9, new GridConstraints(0,
                0,
                1,
                2,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW,
                null,
                null,
                null,
                0,
                false));

        jPanel9.add(new Spacer(), new GridConstraints(1,
                0,
                1,
                1,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_WANT_GROW,
                1,
                null,
                null,
                null,
                0,
                false));

        jTextFilterBilling = new JTextField();
        jPanel9.add(jTextFilterBilling, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_EAST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(314, -1), null, 0, false));

        // Tab 6: Customer
        jPanel10 = new javax.swing.JPanel();
        jPanel10.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(2, 2, new java.awt.Insets(0, 0, 0, 0), 6, 6));
        jTabbedPaneMain.addTab("Customer", jPanel10);

        jScrollPane10 = new javax.swing.JScrollPane();
        jTableCustomer = new javax.swing.JTable();
        jTableCustomer.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "CUSTOMER ID", "NAME", "SURNAME", "NOTES"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        if (jTableCustomer.getColumnModel().getColumnCount() > 0) {
            jTableCustomer.getColumnModel().getColumn(0).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(0).setPreferredWidth(5);
            jTableCustomer.getColumnModel().getColumn(1).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(2).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(3).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(4).setResizable(false);
        }
        jScrollPane10.setViewportView(jTableCustomer);
        jPanel10.add(jScrollPane10, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 2, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_BOTH, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));

        jPanel10.add(new com.intellij.uiDesigner.core.Spacer(), new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));

        jTextFilterCustomer = new javax.swing.JTextField();
        jPanel10.add(jTextFilterCustomer, new com.intellij.uiDesigner.core.GridConstraints(1, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_EAST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new java.awt.Dimension(314, -1), null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public javax.swing.JComponent $$$getRootComponent$$$() {
        return rootPanel;
    }

    private void jButtonWaitingRecordsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonWaitingRecordsActionPerformed
        getRecordsByCampaignIdAndStatus(StatusRecord.WAIT);
        selectedFilter = StatusRecord.WAIT.getValue();
        applyRecordFilterAndResetSelection();
    }//GEN-LAST:event_jButtonWaitingRecordsActionPerformed

    private void jButtonRefreshRecordsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonRefreshRecordsActionPerformed

        switch(selectedFilter)
        {
            case 0:
            getRecordsByCampaignIdAndStatus(StatusRecord.ACTIVE);
            break;
            case 1:
            getRecordsByCampaignIdAndStatus(StatusRecord.WAIT);
            break;
            case 2:
            getRecordsByCampaignIdAndStatus(StatusRecord.CLOSE);
            break;
            case 3:
            getRecordsByCampaignId();
            break;
        }
        applyRecordFilterAndResetSelection();
    }//GEN-LAST:event_jButtonRefreshRecordsActionPerformed

    private void jButtonUploadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonUploadActionPerformed
        jButtonDelteRecord.setEnabled(false);
        JFileChooser f = new JFileChooser();

        File ff = new File(Config.lastDirecotry);
        f.setCurrentDirectory(ff);
        f.setFileSelectionMode(JFileChooser.FILES_ONLY);

        f.setFileFilter(new FileNameExtensionFilter("CSV FILES", "csv"));
        f.setAcceptAllFileFilterUsed(false);

        int dialogResult = f.showOpenDialog(this);
        if (dialogResult != JFileChooser.APPROVE_OPTION || f.getSelectedFile() == null) {
            return;
        }

        File selectedFile = f.getSelectedFile();
        String rawFileName = selectedFile.getName();
        if (!rawFileName.toLowerCase().endsWith(".csv")) {
            msgBoxOption("Please select a valid .csv file.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            CsvFile csvFile = new CsvFile();

            String body = Base64Coder.encoder(selectedFile.toPath().toString());
            if (body == null) {
                msgBoxOption("Failed to read file: " + rawFileName, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sanitizedName = Tools.unaccent(rawFileName);
            if (sanitizedName.toLowerCase().endsWith(".csv")) {
                sanitizedName = sanitizedName.substring(0, sanitizedName.length() - 4) + ".csv";
            }

            csvFile.setFileName(sanitizedName);
            csvFile.setBody(body);

            logger.info("Uploading CSV file: original='{}', sanitized='{}', size={} bytes",
                    rawFileName, sanitizedName, selectedFile.length());
            UploadFileResponse result = apiClient.uploadCsvFile(csvFile);

            if (result == null || !result.isUploaded()) {
                String errorMsg = result != null ? result.getError() : "Empty server response";
                logger.warn("CSV upload rejected: file='{}', error='{}'", sanitizedName, errorMsg);
                msgBoxOption("File is not uploaded! " + errorMsg, "Warning", JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception ex) {
            logger.error("jButtonUploadActionPerformed Error : " + ex, ex);
            msgBoxOption("File is not uploaded, Please check logs for more information. Error\n " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);                       
        }

        setSelectedCampaignForRecords(selectedCampaignIdx);

        Config.lastDirecotry = Tools.checkEndOfFolder(selectedFile.getParent());
        Config.saveConfigFile();
    }//GEN-LAST:event_jButtonUploadActionPerformed

    private void jButtonClosedRecordsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonClosedRecordsActionPerformed
        getRecordsByCampaignIdAndStatus(StatusRecord.CLOSE);
        selectedFilter = StatusRecord.CLOSE.getValue();
        applyRecordFilterAndResetSelection();
    }//GEN-LAST:event_jButtonClosedRecordsActionPerformed

    private void jButtonActiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonActiveActionPerformed
        getRecordsByCampaignIdAndStatus(StatusRecord.ACTIVE);
        selectedFilter = StatusRecord.ACTIVE.getValue();
        applyRecordFilterAndResetSelection();
    }//GEN-LAST:event_jButtonActiveActionPerformed

    private void jButtonAllRecordsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonAllRecordsActionPerformed
        setSelectedCampaignForRecords(selectedCampaignIdx);
        selectedFilter = 3;
        applyRecordFilterAndResetSelection();
    }//GEN-LAST:event_jButtonAllRecordsActionPerformed

    private void jButtonStrategyRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonStrategyRefreshActionPerformed
        setStrategies(0);
    }//GEN-LAST:event_jButtonStrategyRefreshActionPerformed

    private void jButtonUpdateStrategy1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonUpdateStrategy1ActionPerformed
        String strategyName = strategies.get(selectedStrategyIdx);

        if(strategyName.equals("default")) {
            msgBoxOption("Default Strategy cannot be deleted!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {

            boolean ret = apiClient.deleteStrategy(strategyName);
            if(!ret)
            {
                msgBoxOption("Strategy not deleted! Check server logs for more information.", "Warning", JOptionPane.WARNING_MESSAGE);
            }

            setStrategies(0);

        } catch (Exception ex) {
            logger.error("jButtonUpdateStrategy1ActionPerformed Error : " + ex, ex);
            msgBoxOption("Strategy not deleted! Error\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButtonUpdateStrategy1ActionPerformed

    private void jButtonUpdateStrategyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonUpdateStrategyActionPerformed
        StrategiesModel model = new StrategiesModel();

        model.setName(strategies.get(selectedStrategyIdx));

        StrategyModel strategy_UNKNOWN = new StrategyModel(
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(0, 1)),
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(0, 2)),
            Tools.castObjToStatusRecord(jTableStrategy.getModel().getValueAt(0, 3)));

        model.setStrategy_UNKNOWN(strategy_UNKNOWN);

        StrategyModel strategy_NEW = new StrategyModel(
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(1, 1)),
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(1, 2)),
            Tools.castObjToStatusRecord(jTableStrategy.getModel().getValueAt(1, 3)));
        model.setStrategy_NEW(strategy_NEW);

        StrategyModel strategy_BUSY = new StrategyModel(
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(2, 1)),
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(2, 2)),
            Tools.castObjToStatusRecord(jTableStrategy.getModel().getValueAt(2, 3)));
        model.setStrategy_BUSY(strategy_BUSY);

        StrategyModel strategy_NO_ANSWER = new StrategyModel(
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(3, 1)),
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(3, 2)),
            Tools.castObjToStatusRecord(jTableStrategy.getModel().getValueAt(3, 3)));
        model.setStrategy_NO_ANSWER(strategy_NO_ANSWER);

        StrategyModel strategy_FAX = new StrategyModel(
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(4, 1)),
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(4, 2)),
            Tools.castObjToStatusRecord(jTableStrategy.getModel().getValueAt(4, 3)));
        model.setStrategy_FAX(strategy_FAX);

        StrategyModel strategy_VOICEMAIL = new StrategyModel(
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(5, 1)),
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(5, 2)),
            Tools.castObjToStatusRecord(jTableStrategy.getModel().getValueAt(5, 3)));
        model.setStrategy_VOICEMAIL(strategy_VOICEMAIL);

        StrategyModel strategy_ERROR = new StrategyModel(
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(6, 1)),
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(6, 2)),
            Tools.castObjToStatusRecord(jTableStrategy.getModel().getValueAt(6, 3)));
        model.setStrategy_ERROR(strategy_ERROR);

        StrategyModel strategy_DNC = new StrategyModel(
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(7, 1)),
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(7, 2)),
            Tools.castObjToStatusRecord(jTableStrategy.getModel().getValueAt(7, 3)));
        model.setStrategy_DNC(strategy_DNC);
        
        StrategyModel strategy_EMPTY = new StrategyModel(
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(8, 1)),
            Tools.castObjToInt(jTableStrategy.getModel().getValueAt(8, 2)),
            Tools.castObjToStatusRecord(jTableStrategy.getModel().getValueAt(8, 3)));
        model.setStrategy_EMPTY(strategy_EMPTY);

        try {

            model.setName(model.getName());
            boolean ret = apiClient.updateStrategy(model);
            if(!ret)
            {
                msgBoxOption("Strategy not updated! Check server logs for more information.", "Warning", JOptionPane.WARNING_MESSAGE);
            }

            setStrategies(selectedStrategyIdx);

        } catch (Exception ex) {
            logger.error("jButtonUpdateStrategyActionPerformed Error : " + ex, ex);
            msgBoxOption("Strategy not updated, Error\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_jButtonUpdateStrategyActionPerformed

    private void jButtonAddStrategyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonAddStrategyActionPerformed
        String name = JOptionPane.showInputDialog("Enter Strategy name","");

        if(Tools.isEmpty(name))
            return;

        try {
            StrategiesModel model = apiClient.getStrategyByName("default");

            model.setName(name);
            boolean ret = apiClient.addStrategy(model);
            if(!ret)
            {
                msgBoxOption("Strategy not added! Check server logs for more information.", "Warning", JOptionPane.WARNING_MESSAGE);
            }

            setStrategies(strategies.size());

        } catch (Exception ex) {
            logger.error("jButtonAddStrategyActionPerformed Error : " + ex, ex);
            msgBoxOption("Strategy not added, Error " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButtonAddStrategyActionPerformed

    private void jButtonCampaignRefrechActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonCampaignRefrechActionPerformed
        setCampaigns(selectedCampaignIdx, true, "jButtonCampaignRefrechActionPerformed");
    }//GEN-LAST:event_jButtonCampaignRefrechActionPerformed

    private void jButtonStopStartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonStopStartActionPerformed
        Campaign campaign = campaigns.get(selectedCampaignIdx);

        if(campaign.isActive())
        {
            int result = JOptionPane.showConfirmDialog(this,"Are you sure? It will delete all records from campaign.", "Dialer client",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            if(result == JOptionPane.YES_OPTION)
            {
                try {
                    String filename = apiClient.stopCampaign(campaign.getId());
                    
                    logger.info("jButtonStopStartActionPerformed stopCampaign filename: " + filename);
                    
                    if(filename == null || filename.isEmpty())
                    {
                        logger.warn("jButtonStopStartActionPerformed stopCampaign filename is empty!");
                    }
                    else if(filename.equals("ERROR"))
                    {
                        msgBoxOption("Campaign is in progress, please pause campaign before stop.", "Warning", JOptionPane.WARNING_MESSAGE);
                    }
                    else if(filename.equals("IN_PROGRESS"))
                    {
                        msgBoxOption("Campaign is in progress, please pause campaign before stop.", "Warning", JOptionPane.WARNING_MESSAGE);
                    }                    
                    else if(filename.equals("NOT_ACTIVE"))
                    {
                        msgBoxOption("Campaign is not active!", "Warning", JOptionPane.WARNING_MESSAGE);
                    }                    
                    else
                    {
                        
                        byte[] bytes  = apiClient.getFinishedCampaignFile(filename);                    
                    
                        JFileChooser fileChooser = new JFileChooser();
                        File ff = new File(Config.lastDirecotry); 
                        
                        
                        fileChooser.setDialogTitle("Specify a file to save");                           
                        fileChooser.setCurrentDirectory(ff);
                        fileChooser.setSelectedFile( new File(filename)); // added this line
                        FileNameExtensionFilter filter = new FileNameExtensionFilter("CSV File", "csv");
                        fileChooser.setFileFilter(filter);                        
                        int userSelection = fileChooser.showSaveDialog(this);
 
                        if (userSelection == JFileChooser.APPROVE_OPTION) {                                                        
                            File outputFile = fileChooser.getSelectedFile();
                            try (FileOutputStream outputStream = new FileOutputStream(outputFile)) {                                                                            
                                outputStream.write(bytes);
                            }
                        }                                                
                    }
                    

                } catch (Exception ex) {
                    logger.error("jButtonStopStartActionPerformed Error", ex);
                    msgBoxOption("Campaign not stopped, Error " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        else
        {

            if(Tools.isEmpty(campaign.getBotname()))
            {
                msgBoxOption("Please set BOTNAME for " + campaign.getName() + " campaign!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                apiClient.startCampaign(campaign.getId());

            } catch (Exception ex) {
                logger.error("jButtonStopStartActionPerformed Error : " + ex, ex);
                msgBoxOption("Campaign not started, Error " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        setCampaigns(selectedCampaignIdx, false, "jButtonStopStartActionPerformed");

    }//GEN-LAST:event_jButtonStopStartActionPerformed

    private void jButtonPauseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonPauseActionPerformed
        Campaign campaign = campaigns.get(selectedCampaignIdx);
        if(!campaign.isActive())
        {
            msgBoxOption("Campaign " + campaign.getName() + " is not Active!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if(campaign.isPaused())
        {
            try {
                apiClient.pauseCampaign(campaign.getId(), false);

            } catch (Exception ex) {
                logger.error("jButtonStopStartActionPerformed Error", ex);
                msgBoxOption("Campaign not started, Error " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }

        }
        else
        {
            try {
                apiClient.pauseCampaign(campaign.getId(), true);

            } catch (Exception ex) {
                logger.error("jButtonStopStartActionPerformed Error", ex);
                msgBoxOption("Campaign not started, Error " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        setCampaigns(selectedCampaignIdx, false, "jButtonPauseActionPerformed");

    }//GEN-LAST:event_jButtonPauseActionPerformed

    private void jButtonDeleteCampaignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonDeleteCampaignActionPerformed

        Campaign campaign = campaigns.get(selectedCampaignIdx);

        if(campaign.isActive())
        {
            msgBoxOption("Campaign " + campaign.getName() + " is Active, please stop campaign before delete!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {

            int result = JOptionPane.showConfirmDialog(this,"Are you sure?", "Dialer client",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            if(result == JOptionPane.YES_OPTION)
            {

                boolean ret = apiClient.deleteCampaign(campaign.getId());
                logger.info("deleteCampaign ret : " + ret);
                setCampaigns(0, false, "jButtonDeleteCampaignActionPerformed");
            }
        } catch (Exception ex) {
            logger.error("jButtonDeleteCampaignActionPerformed Error", ex);
            msgBoxOption("Campaign not deleted, Error " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_jButtonDeleteCampaignActionPerformed

    private void jButtonUpdateCampaignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonUpdateCampaignActionPerformed

        CampaignModel campaign = new CampaignModel();
        try {
            int col_index = 1;

            campaign.setName(campaigns.get(selectedCampaignIdx).getName());
            campaign.setBotname((String)jTableCampaignEditable.getModel().getValueAt(0, col_index));                           
            campaign.setStartCampaign((String) jTableCampaignEditable.getModel().getValueAt(1, col_index));
            campaign.setStopCampaign((String) jTableCampaignEditable.getModel().getValueAt(2, col_index));                       
                                   
            campaign.setStarttime((String)jTableCampaignEditable.getModel().getValueAt(3, col_index));
            campaign.setEndtime((String)jTableCampaignEditable.getModel().getValueAt(4, col_index));

            int channels = Tools.castObjToInt(jTableCampaignEditable.getModel().getValueAt(5, col_index));
            campaign.setChannels(channels);
            campaign.setDnis((String)jTableCampaignEditable.getModel().getValueAt(6, col_index));

            boolean ignoreDnc = Tools.castObjToBool(jTableCampaignEditable.getModel().getValueAt(7, col_index));
            campaign.setIgnoreDNC(ignoreDnc);
            campaign.setDescription((String)jTableCampaignEditable.getModel().getValueAt(8, col_index));

            String strategyName = (String)jTableCampaignEditable.getModel().getValueAt(9, col_index);                        
            

            String checkStrategy = strategies.stream()
            .filter(s -> s.equals(strategyName))
            .findAny()
            .orElse(null);

            if(checkStrategy == null){
                msgBoxOption("Invalid Strategy Name!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            campaign.setStrategyName(strategyName);

            campaign.setGeneralTransferNo((String)jTableCampaignEditable.getModel().getValueAt(10, col_index));
            campaign.setSortBy((String) jTableCampaignEditable.getModel().getValueAt(11, col_index));
            
           
            
            String sortDirStr = "ASC";
            
            try {
                SortDir sortDir = SortDir.valueOf((String) jTableCampaignEditable.getModel().getValueAt(12, col_index));
                sortDirStr = sortDir.name();
            } catch (IllegalArgumentException ex) {
                logger.error("updaCampaign IllegalArgumentException", ex);
                msgBoxOption("Invalid SortDir value set to default ", "Warning", JOptionPane.WARNING_MESSAGE);
            }                                            
            campaign.setSortDir(sortDirStr);
            
            String oMaxRec = String.valueOf(jTableCampaignEditable.getModel().getValueAt(13, col_index));
            
            if(oMaxRec != null && !oMaxRec.isEmpty() && Tools.isNumeric(oMaxRec)) {
                Long maxRecordLifeMinutes = Tools.castObjToLong(oMaxRec);
                campaign.setMaxRecordLifeMinutes(maxRecordLifeMinutes);
            }
            
            campaign.setPrefix(String.valueOf(jTableCampaignEditable.getModel().getValueAt(14, col_index)));
            
            
            int priority = 1;
            try {                               
                priority = Integer.parseInt(String.valueOf(jTableCampaignEditable.getModel().getValueAt(15, col_index)));
            } catch(Exception ex) {
                logger.warn("invalid input priority", ex);
            }
                
                        
            campaign.setPriority(priority);
            
            

            int ret = apiClient.updateCampaign(campaign);

            setCampaigns(selectedCampaignIdx, false, "jButtonUpdateCampaignActionPerformed");

            logger.info("updateCampaign ret : " + ret);

            setTimer(true);
        } catch (Exception ex) {
            logger.error("jButtonUpdateCampaignActionPerformed Error", ex);
            msgBoxOption("Campaign not updated, Error " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButtonUpdateCampaignActionPerformed

    private void jButtonAddCampaignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonAddCampaignActionPerformed
        String cname = JOptionPane.showInputDialog("Enter Campaign name","");
        
        logger.info("addCampaign name: " + cname);

        if(Tools.isEmpty(cname))
            return;

        LocalDateTime ldt = LocalDateTime.now();
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT);

        CampaignModel campaign = new CampaignModel();

        try {

            campaign.setBotname("");
            campaign.setChannels(1);
            campaign.setDescription("");
            campaign.setDnis("000000000");
            campaign.setEndtime("20:00");
            campaign.setName(cname);
            campaign.setStartCampaign(ldt.format(formatter));
            campaign.setStarttime("08:00");
            campaign.setStopCampaign(ldt.plusDays(1).format(formatter));
            campaign.setStrategyName("default");
            campaign.setGeneralTransferNo("0000");

            int ret = apiClient.addCampaign(campaign);

            logger.info("addCampaign ret : " + ret);
            setCampaigns(campaigns.size(), false,"jButtonAddCampaignActionPerformed");

        } catch (Exception ex) {
            logger.error("jButtonAddCampaignActionPerformed Error", ex);
            msgBoxOption("Campaign not added, Error " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButtonAddCampaignActionPerformed

    private void jTableCampaignEditableMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTableCampaignEditableMousePressed
        JTable table =(JTable) evt.getSource();
        Point point = evt.getPoint();
        //int row = table.rowAtPoint(point);
        if (evt.getClickCount() == 2 && table.getSelectedRow() != -1)
        {
            setTimer(false);
        }
    }//GEN-LAST:event_jTableCampaignEditableMousePressed

    private void jTextFilterPhoneInfoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTextFilterPhoneInfoKeyReleased
        TableHelper.applyFilter(jTablePhoneInfo, jTextFilterPhoneInfo.getText());
    }//GEN-LAST:event_jTextFilterPhoneInfoKeyReleased

    private void jTextFilterBillingKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTextFilterBillingKeyReleased
        TableHelper.applyFilter(jTableBilling, jTextFilterBilling.getText());
    }//GEN-LAST:event_jTextFilterBillingKeyReleased

    private void jTextFilterCustomerKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTextFilterCustomerKeyReleased
        TableHelper.applyFilter(jTableCustomer, jTextFilterCustomer.getText());
    }//GEN-LAST:event_jTextFilterCustomerKeyReleased

    private void jTableRecordsMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTableRecordsMousePressed
        JTable table =(JTable) evt.getSource();
        Point p = evt.getPoint();
        
        int row = jTableRecords.rowAtPoint(p);
        int col = jTableRecords.columnAtPoint(p);

        if ((row > -1 && row < jTableRecords.getRowCount()) && (col > -1 && col < jTableRecords.getColumnCount())) 
        {
            this.jButtonDelteRecord.setEnabled(true);           
            Long value = (Long)jTableRecords.getValueAt(row, 0);
           
            this.selectedRecord = value; 
            try { 
                Map<String, String> map = apiClient.getContactRecordExtData(value);
                JTable t = new JTable();
                ModernTheme.styleTable(t);
                DefaultTableModel dtm = TableHelper.createReadOnlyModel("NAME", "VALUE");

                for (Map.Entry<String, String> entry : map.entrySet()) {
                    dtm.addRow(new Object[] {entry.getKey(), entry.getValue()});
                }

                t.setModel(dtm);
                                
                JOptionPane.showMessageDialog(this, t,"Record Data", JOptionPane.PLAIN_MESSAGE);
                                
            } catch (Exception ex) {
                logger.error("jTableRecordsMousePressed Error : " + ex, ex);
                msgBoxOption("Problem with getting reocrd data, Error " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }            
        }                
    }//GEN-LAST:event_jTableRecordsMousePressed

    private void jButtonDelteRecordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonDelteRecordActionPerformed
        if(selectedRecord > 0)
        {
            
            try 
            {                
                if(!apiClient.deleteContactRecord(selectedRecord))
                {
                    msgBoxOption("Record not deleted!", "Delete Reord", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception e) {
                msgBoxOption("Record not deleted!\n" + e.getMessage(), "Delete Reord", JOptionPane.ERROR_MESSAGE);
            }
            
            jButtonRefreshRecordsActionPerformed(evt);
        }
        jButtonDelteRecord.setEnabled(false);
    }//GEN-LAST:event_jButtonDelteRecordActionPerformed

    private void jTextFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextFilterActionPerformed
        jButtonDelteRecord.setEnabled(false);
    }//GEN-LAST:event_jTextFilterActionPerformed

    private void jTextFilterKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTextFilterKeyReleased
        TableHelper.applyFilter(jTableRecords, jTextFilter.getText());
        jButtonDelteRecord.setEnabled(false);
    }//GEN-LAST:event_jTextFilterKeyReleased

    
    private void setTimer(boolean status)
    {
        if(timer == null)
            return;
        
        //logger.info("setTimer: " + status);
        if(status)
        {
            if(!timer.isRunning())
                timer.start();
            jTableCampaignEditable.setBorder(defaultTableBorder);
            ModernTheme.styleDefaultButton(jButtonUpdateCampaign, defaultButtonColor, defaultButtonForeground);
        }
        else
        {
            if(timer.isRunning())
                timer.stop();   
            Border border = new LineBorder(ModernTheme.WARNING_BG, 2, true);
            jTableCampaignEditable.setBorder(border);
            ModernTheme.styleWarningButton(jButtonUpdateCampaign);
        }
    }
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        ModernTheme.setup();

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Main().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel rootPanel;
    private javax.swing.JLabel cName;
    private javax.swing.JButton jButtonActive;
    private javax.swing.JButton jButtonAddCampaign;
    private javax.swing.JButton jButtonAddStrategy;
    private javax.swing.JButton jButtonAllRecords;
    private javax.swing.JButton jButtonCampaignRefrech;
    private javax.swing.JButton jButtonClosedRecords;
    private javax.swing.JButton jButtonDeleteCampaign;
    private javax.swing.JButton jButtonDelteRecord;
    private javax.swing.JButton jButtonPause;
    private javax.swing.JButton jButtonRefreshRecords;
    private javax.swing.JButton jButtonStopStart;
    private javax.swing.JButton jButtonStrategyRefresh;
    private javax.swing.JButton jButtonUpdateCampaign;
    private javax.swing.JButton jButtonUpdateStrategy;
    private javax.swing.JButton jButtonUpdateStrategy1;
    private javax.swing.JButton jButtonUpload;
    private javax.swing.JButton jButtonWaitingRecords;
    private javax.swing.JList<String> jListCampaigns;
    private javax.swing.JList<String> jListCampaignsRec;
    private javax.swing.JList<String> jListStrategies;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JPanel jPanleCampaign;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JTabbedPane jTabbedPaneMain;
    private javax.swing.JTable jTableBilling;
    private javax.swing.JTable jTableCampaignEditable;
    private javax.swing.JTable jTableCampaignReadOnly;
    private javax.swing.JTable jTableCustomer;
    private javax.swing.JTable jTablePhoneInfo;
    private javax.swing.JTable jTableRecords;
    private javax.swing.JTable jTableStrategy;
    private javax.swing.JTextField jTextFilter;
    private javax.swing.JTextField jTextFilterBilling;
    private javax.swing.JTextField jTextFilterCustomer;
    private javax.swing.JTextField jTextFilterPhoneInfo;
    // End of variables declaration//GEN-END:variables
}
