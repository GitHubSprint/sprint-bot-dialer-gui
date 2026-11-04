/*
 * Copyright © 2021 Sprint S.A.
 * Contact: slawomir.kostrzewa@sprint.pl

 */
package pl.sprint.bot.dialer.gui;


import java.awt.Color;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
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

    
    private final String VERSION = "1.0.14";
    
    private final Color defaultButtonColor;
    private final static org.slf4j.Logger logger = LoggerFactory.getLogger(Main.class); 
    private SprintBotApiClient apiClient; 
    private List<Campaign> campaigns;
    private List<String> strategies;
    private ClassLoader classloader = Thread.currentThread().getContextClassLoader();
    private int selectedCampaignIdx = -1;
    private int selectedStrategyIdx = -1;
    private long selectedRecord = -1;
    private int selectedFilter = 3;
    private Timer timer;
    private Border defaultTableBorder;
    private Point hintCell;
    
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm";
    /**
     * Creates new form Main
     */
    public Main() {
        initComponents();
        
        ImageIcon img = new ImageIcon(classloader.getResource("dialer.png"));
        this.setIconImage(img.getImage());
        
        this.setResizable(false);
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
                
        
       ListSelectionListener listSelectionListenerCampaignsForRecords = new ListSelectionListener() {           
            public void valueChanged(ListSelectionEvent listSelectionEvent) { 
              jButtonDelteRecord.setEnabled(false);
              boolean adjust = listSelectionEvent.getValueIsAdjusting();              
              if (!adjust) {
                JList list = (JList) listSelectionEvent.getSource();
                int selections[] = list.getSelectedIndices();                
                for (int i = 0, n = selections.length; i < n; i++) {                                    
                    setSelectedCampaignForRecords(selections[i]);                    
                }
              }
            }
          };                 
         jListCampaignsRec.addListSelectionListener(listSelectionListenerCampaignsForRecords); 
                           
         
        ListSelectionListener listSelectionListenerStrategies = new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent listSelectionEvent) {              
              boolean adjust = listSelectionEvent.getValueIsAdjusting();              
              if (!adjust) {
                JList list = (JList) listSelectionEvent.getSource();
                int selections[] = list.getSelectedIndices();                
                for (int i = 0, n = selections.length; i < n; i++) {                                    
                    setSelectedStrategy(selections[i]);
                }
              }
            }
          };        
         jListStrategies.addListSelectionListener(listSelectionListenerStrategies);   
         
        //timer event
        ActionListener al=new ActionListener() {
            public void actionPerformed(ActionEvent ae) 
            {                
                setCampaigns(selectedCampaignIdx, true, "Timer");                                                
            }
        };
         
        timer=new Timer(5000,al);//create the timer which calls the actionperformed method for every 1000 millisecond(1 second=1000 millisecond)
        timer.start();//start the task       
         
         
        ChangeListener changeListener = new ChangeListener() 
        {
           public void stateChanged(ChangeEvent changeEvent) 
           {
                jButtonDelteRecord.setEnabled(false);         
                JTabbedPane sourceTabbedPane = (JTabbedPane) changeEvent.getSource();
                int index = sourceTabbedPane.getSelectedIndex();             

                logger.debug("selectedCampaignIdx: " + selectedCampaignIdx);
                if(sourceTabbedPane.getTitleAt(index).equalsIgnoreCase("Campaign"))
                {
                    setTimer(true);     
                    setCampaigns(selectedCampaignIdx, true, "JTabbedPane - Campaign");
                }
                else if(sourceTabbedPane.getTitleAt(index).equalsIgnoreCase("Record"))
                {
                    try 
                    {                      
                        campaigns = apiClient.getCampaigns();                     
                        setTimer(false);
                        setCampaigns(selectedCampaignIdx, false, "JTabbedPane - Record");                         
                    } 
                    catch (TokenExpiredException tex)
                    {
                        logger.error("setCampaigns Error : " + tex, tex);

                        Config.token = apiClient.serverLogin(
                                Base64Coder.strdecoder(Config.lastUser)
                                ,Tools.passwDecoder(Config.password));                         

                    } 
                    catch (Exception ex) {
                        logger.error("changeListener getCampaigns Error : " + ex, ex);
                    }                 
                 }
                 else if(sourceTabbedPane.getTitleAt(index).equalsIgnoreCase("PhoneInfo"))
                 {
                     List<PhoneInfo> infos = new ArrayList<>(); 
                     try {
                         infos = apiClient.getAllPhoneInfos();
                         setTimer(false);
                     } catch (Exception ex) {
                         logger.error("changeListener getAllPhoneInfos Error : " + ex, ex);
                         JOptionPane.showMessageDialog(null, "Problem with getting PhoneInfo error: " + ex.getMessage());
                     }
                     updatePhoneInfoTable(infos);
                 }
                 else if(sourceTabbedPane.getTitleAt(index).equalsIgnoreCase("Billing"))
                 {
                     List<Billing> billings = new ArrayList<>(); 
                     try {
                         billings = apiClient.getAllBillings();
                         setTimer(false);
                     } catch (Exception ex) {
                         logger.error("changeListener getAllBillings Error : " + ex, ex);
                         JOptionPane.showMessageDialog(null, "Problem with getting getAllBillings error: " + ex.getMessage());
                     }
                     updateBillingTable(billings);
                 }
                 else if(sourceTabbedPane.getTitleAt(index).equalsIgnoreCase("Customer"))
                 {
                     List<Customer> customer = new ArrayList<>(); 
                     try {
                         customer = apiClient.getCustomers();
                        setTimer(false);
                     } catch (Exception ex) {
                         logger.error("changeListener getCustomers Error : " + ex, ex);
                         JOptionPane.showMessageDialog(null, "Problem with getting getCustomers error: " + ex.getMessage());
                     }
                     updateCustomerTable(customer);
                 }
            }
         };
         this.jTabbedPaneMain.addChangeListener(changeListener);                                   
         
        defaultTableBorder = jTableCampaignEditable.getBorder(); 
        defaultButtonColor = jButtonCampaignRefrech.getBackground(); 
                
        this.setTitle("Sprint Dialer Client v." + VERSION);
        
                                
    }
        
    
        
    private void setSelectedStrategy(int idx)
    {
        String strategyName = strategies.get(idx);   
        
        selectedStrategyIdx = idx;
        
        try {
            StrategiesModel s = apiClient.getStrategyByName(strategyName); 
            
            DefaultTableModel dtm = new DefaultTableModel(0, 0)
            {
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
                        
        DefaultTableModel dtmEdit = new DefaultTableModel(0, 0){

            @Override
            public boolean isCellEditable(int row, int column)
            {    
                // make read only fields except column 1
                return column == 1;
            }
            
            @Override
            public void fireTableCellUpdated(int firstRow, int lastRow) {
                //msgBox("changed");
                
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
        
        
        if(c.isActive())
        {
            this.jButtonStopStart.setText("STOP");
            this.jButtonStopStart.setBackground(Color.red);
        }
        else
        {
            this.jButtonStopStart.setText("START");
            this.jButtonStopStart.setBackground(defaultButtonColor);
        }
        if(c.isPaused())
        {
            this.jButtonPause.setText("UNPAUSE");
            this.jButtonPause.setBackground(Color.yellow);
        }
        else
        {
            this.jButtonPause.setText("PAUSE");
            this.jButtonPause.setBackground(defaultButtonColor);
        }
        
        
        
    }
    private void setSelectedCampaignForRecords(int idx)
    {
        Campaign c = campaigns.get(idx);
        
        logger.debug("setSelectedCampaignForRecords idx: " + idx);
        
        selectedCampaignIdx = idx;
        List<ContactRecordModel> records = new ArrayList<>(); 
        try {
            records = apiClient.getRecordsByCampaignId(c.getId());   
            
        } catch (Exception ex) {
            logger.error("setSelectedCampaignForRecords getRecordsByCampaignId Error : " + ex, ex); 
        }
        
        selectedFilter = 3;
        updateRecordsTable(records);
        
    }
    private void getRecordsByCampaignIdAndStatus(StatusRecord status)
    {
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
    
    
    
    private void updateRecordsTable(List<ContactRecordModel> records)
    {               
        
        DefaultTableModel dtm = new DefaultTableModel(0, 0)
            {
            @Override
            public boolean isCellEditable(int row, int column)
            {                        
                return false;
            }
        };
        String[] columnNames = new String[] {"ID", "STATUS", "CUSTOMERID", "PHONE1", "STATUS","CNT", "PHONE2", "STATUS","CNT"};
        dtm.setColumnIdentifiers(columnNames);
        
        for(ContactRecordModel crm: records)
        {
            dtm.addRow
            (
                    new Object[] {crm.getId(), crm.getStatus(), 
                crm.getCustomer().getCustomerId(), 
                crm.getPhoneModel().getPhone1(), crm.getPhoneModel().getStatusPhone1(),crm.getPhoneModel().getCntPhone1(),
                crm.getPhoneModel().getPhone2(), crm.getPhoneModel().getStatusPhone2(),crm.getPhoneModel().getCntPhone2()}
            );
        }
                                                
        this.jTableRecords.setModel(dtm);
        this.jTableRecords.getColumnModel().getColumn(0).setPreferredWidth(30);
        this.jTableRecords.getColumnModel().getColumn(5).setPreferredWidth(30);
        this.jTableRecords.getColumnModel().getColumn(8).setPreferredWidth(30);
        this.jTableRecords.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN); 
        this.jTableRecords.setAutoCreateRowSorter(true);
        
    }
    private void updatePhoneInfoTable(List<PhoneInfo> phoneInfo)
    {               
        
        DefaultTableModel dtm = new DefaultTableModel(0, 0)
            {
            @Override
            public boolean isCellEditable(int row, int column)
            {                        
                return false;
            }
        };
        String[] columnNames = new String[] {"PHONE", "COUNT", "DNC"};
        dtm.setColumnIdentifiers(columnNames);
        
        for(PhoneInfo pi: phoneInfo)
        {
            dtm.addRow
            (
                    new Object[] 
                    {
                        pi.getPhone(), 
                        pi.getCnt(), 
                        pi.isDnc()                                              
                    }
            );
        }
                                                
        this.jTablePhoneInfo.setModel(dtm);
        //this.jTablePhoneInfo.getColumnModel().getColumn(0).setPreferredWidth(10);        
        this.jTablePhoneInfo.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN); 
        this.jTablePhoneInfo.setAutoCreateRowSorter(true);
        
    }
    private void updateBillingTable(List<Billing> billing)
    {               
        
        DefaultTableModel dtm = new DefaultTableModel(0, 0)
            {
            @Override
            public boolean isCellEditable(int row, int column)
            {                        
                return false;
            }
        };
        String[] columnNames = new String[] {"PHONE", "PHONE STATUS", "CAMPAIGN", "CUSTOMER ID", "DATE TIME"};
        dtm.setColumnIdentifiers(columnNames);
        
        for(Billing b: billing)
        {
            dtm.addRow
            (
                    new Object[] 
                    {
                        b.getPhoneNumber(), 
                        b.getPhoneStatus(), 
                        b.getCampaigName(),
                        b.getCustomerId(),                        
                        b.getTs()
                    }
            );
        }
                                                
        this.jTableBilling.setModel(dtm);
        this.jTableBilling.getColumnModel().getColumn(0).setPreferredWidth(10);        
        this.jTableBilling.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN); 
        this.jTableBilling.setAutoCreateRowSorter(true);
        
    }
    private void updateCustomerTable(List<Customer> customer)
    {               
        
        DefaultTableModel dtm = new DefaultTableModel(0, 0)
            {
            @Override
            public boolean isCellEditable(int row, int column)
            {                        
                return false;
            }
        };
        String[] columnNames = new String[] {"ID", "CUSTOMER ID", "NAME", "SURNAME", "NOTES"};
        dtm.setColumnIdentifiers(columnNames);
        
        for(Customer c: customer)
        {
            dtm.addRow
            (
                    new Object[] 
                    {
                        c.getId(),
                        c.getCustomerId(),
                        c.getName(),
                        c.getSurname(),
                        c.getNotes()
                    }
            );
        }
                                                
        this.jTableCustomer.setModel(dtm);
        this.jTableCustomer.getColumnModel().getColumn(0).setPreferredWidth(10);        
        this.jTableCustomer.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN); 
        this.jTableCustomer.setAutoCreateRowSorter(true);
        
    }
    
    
    
    private void setCampaigns(int idx, boolean auto, String source)
    {
        logger.debug("setCampaigns idx: " + idx + " auto: " + auto + " source: " + source) ;
        try { 
                        
            campaigns = apiClient.getCampaigns();
            DefaultListModel campaignList = new DefaultListModel();
            
            if(campaigns.isEmpty()){
                this.jListCampaigns.setModel((DefaultListModel) campaignList);
                this.jListCampaignsRec.setModel((DefaultListModel) campaignList);
                return;
            }
            
                        
            for(Campaign c: campaigns){
                campaignList.addElement(c.getName());                
            }
            
            
            this.jListCampaigns.setModel((DefaultListModel) campaignList);            
            this.jListCampaigns.setSelectedIndex(idx);
                            
            if(!auto)
            {
                this.jListCampaignsRec.setModel((DefaultListModel) campaignList);
                this.jListCampaignsRec.setSelectedIndex(idx);
            }
            
            setSelectedCampaign(idx);
        
        } catch (TokenExpiredException tex)
        {
            logger.error("setCampaigns Error : " + tex, tex);
                       
            Config.token = apiClient.serverLogin(
                    Base64Coder.strdecoder(Config.lastUser)
                    ,Tools.passwDecoder(Config.password));                         
            
        } 
        catch (Exception ex) {
            logger.error("setCampaigns Error : " + ex, ex); 
            JOptionPane.showMessageDialog(this, "Problem with getting Campaigns error: " + ex.getMessage());
        }
    }
    private void setStrategies(int idx)
    {
        try {                         
            strategies = apiClient.getAllStrategyNames();
            
            DefaultListModel strategyList = new DefaultListModel();
                        
            for(String s: strategies)
            {                 
                strategyList.addElement(s);   
            }            
            this.jListStrategies.setModel((DefaultListModel) strategyList);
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
    
    
    private void filter(String query)
    {
        TableRowSorter<TableModel> tr = new TableRowSorter<>(jTableRecords.getModel()); 
        jTableRecords.setRowSorter(tr);
        tr.setRowFilter(RowFilter.regexFilter("(?i)"+ query));
    }
    private void filterPhoneInfo(String query)
    {
        TableRowSorter<TableModel> tr = new TableRowSorter<>(jTablePhoneInfo.getModel()); 
        jTablePhoneInfo.setRowSorter(tr);
        tr.setRowFilter(RowFilter.regexFilter("(?i)" + query));
    }
    private void filterBilling(String query)
    {
        TableRowSorter<TableModel> tr = new TableRowSorter<>(jTableBilling.getModel()); 
        jTableBilling.setRowSorter(tr);
        tr.setRowFilter(RowFilter.regexFilter("(?i)" + query));
    }
    private void filterCustomer(String query)
    {
        TableRowSorter<TableModel> tr = new TableRowSorter<>(jTableCustomer.getModel()); 
        jTableCustomer.setRowSorter(tr);
        tr.setRowFilter(RowFilter.regexFilter("(?i)"+ query));
    }
    
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPaneMain = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jListCampaigns = new javax.swing.JList<>();
        jPanleCampaign = new javax.swing.JPanel();
        cName = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTableCampaignEditable = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTableCampaignReadOnly = new javax.swing.JTable();
        jButtonAddCampaign = new javax.swing.JButton();
        jButtonUpdateCampaign = new javax.swing.JButton();
        jButtonDeleteCampaign = new javax.swing.JButton();
        jButtonPause = new javax.swing.JButton();
        jButtonStopStart = new javax.swing.JButton();
        jButtonCampaignRefrech = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jListStrategies = new javax.swing.JList<>();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTableStrategy = new javax.swing.JTable();
        jButtonAddStrategy = new javax.swing.JButton();
        jButtonUpdateStrategy = new javax.swing.JButton();
        jButtonUpdateStrategy1 = new javax.swing.JButton();
        jButtonStrategyRefresh = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        jListCampaignsRec = new javax.swing.JList<>();
        jScrollPane7 = new javax.swing.JScrollPane();
        jTableRecords = new javax.swing.JTable();
        jButtonAllRecords = new javax.swing.JButton();
        jButtonActive = new javax.swing.JButton();
        jButtonClosedRecords = new javax.swing.JButton();
        jTextFilter = new javax.swing.JTextField();
        jButtonUpload = new javax.swing.JButton();
        jButtonRefreshRecords = new javax.swing.JButton();
        jButtonWaitingRecords = new javax.swing.JButton();
        jButtonDelteRecord = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jTextFilterPhoneInfo = new javax.swing.JTextField();
        jScrollPane8 = new javax.swing.JScrollPane();
        jTablePhoneInfo = new javax.swing.JTable();
        jPanel9 = new javax.swing.JPanel();
        jTextFilterBilling = new javax.swing.JTextField();
        jScrollPane9 = new javax.swing.JScrollPane();
        jTableBilling = new javax.swing.JTable();
        jPanel10 = new javax.swing.JPanel();
        jScrollPane10 = new javax.swing.JScrollPane();
        jTableCustomer = new javax.swing.JTable();
        jTextFilterCustomer = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SprintBot Dialer client");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        jPanel5.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jListCampaigns.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(jListCampaigns);

        jPanleCampaign.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        cName.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        cName.setText("cName");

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
        jTableCampaignEditable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jTableCampaignEditableMousePressed(evt);
            }
        });
        jScrollPane3.setViewportView(jTableCampaignEditable);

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

        jButtonAddCampaign.setText("ADD");
        jButtonAddCampaign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonAddCampaignActionPerformed(evt);
            }
        });

        jButtonUpdateCampaign.setText("UPDATE");
        jButtonUpdateCampaign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonUpdateCampaignActionPerformed(evt);
            }
        });

        jButtonDeleteCampaign.setText("DELETE");
        jButtonDeleteCampaign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonDeleteCampaignActionPerformed(evt);
            }
        });

        jButtonPause.setText("UNPAUSE");
        jButtonPause.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonPauseActionPerformed(evt);
            }
        });

        jButtonStopStart.setText("START");
        jButtonStopStart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonStopStartActionPerformed(evt);
            }
        });

        jButtonCampaignRefrech.setText("REFRESH");
        jButtonCampaignRefrech.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonCampaignRefrechActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanleCampaignLayout = new javax.swing.GroupLayout(jPanleCampaign);
        jPanleCampaign.setLayout(jPanleCampaignLayout);
        jPanleCampaignLayout.setHorizontalGroup(
            jPanleCampaignLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanleCampaignLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanleCampaignLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanleCampaignLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanleCampaignLayout.createSequentialGroup()
                            .addComponent(jButtonAddCampaign, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jButtonUpdateCampaign, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jButtonDeleteCampaign, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jButtonPause, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jButtonStopStart, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButtonCampaignRefrech, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addContainerGap())
                        .addGroup(jPanleCampaignLayout.createSequentialGroup()
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanleCampaignLayout.createSequentialGroup()
                        .addComponent(cName)
                        .addContainerGap())))
        );
        jPanleCampaignLayout.setVerticalGroup(
            jPanleCampaignLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanleCampaignLayout.createSequentialGroup()
                .addComponent(cName)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanleCampaignLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 284, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanleCampaignLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButtonUpdateCampaign, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanleCampaignLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButtonAddCampaign)
                        .addComponent(jButtonDeleteCampaign, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButtonPause, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButtonStopStart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButtonCampaignRefrech)))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanleCampaign, javax.swing.GroupLayout.PREFERRED_SIZE, 752, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanleCampaign, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 373, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(294, 294, 294)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        jTabbedPaneMain.addTab("Campaign", jPanel2);

        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jListStrategies.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane4.setViewportView(jListStrategies);

        jTableStrategy.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane5.setViewportView(jTableStrategy);

        jButtonAddStrategy.setText("ADD");
        jButtonAddStrategy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonAddStrategyActionPerformed(evt);
            }
        });

        jButtonUpdateStrategy.setText("UPDATE");
        jButtonUpdateStrategy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonUpdateStrategyActionPerformed(evt);
            }
        });

        jButtonUpdateStrategy1.setText("DELETE");
        jButtonUpdateStrategy1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonUpdateStrategy1ActionPerformed(evt);
            }
        });

        jButtonStrategyRefresh.setText("REFRESH");
        jButtonStrategyRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonStrategyRefreshActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane5)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jButtonAddStrategy, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonUpdateStrategy, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonUpdateStrategy1, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonStrategyRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 173, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButtonUpdateStrategy1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButtonUpdateStrategy, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButtonAddStrategy, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButtonStrategyRefresh, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 243, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(119, 119, 119))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPaneMain.addTab("Strategy", jPanel3);

        jPanel7.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jListCampaignsRec.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane6.setViewportView(jListCampaignsRec);

        jTableRecords.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTableRecords.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jTableRecordsMousePressed(evt);
            }
        });
        jScrollPane7.setViewportView(jTableRecords);

        jButtonAllRecords.setText("ALL");
        jButtonAllRecords.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonAllRecordsActionPerformed(evt);
            }
        });

        jButtonActive.setText("ACTIVE");
        jButtonActive.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonActiveActionPerformed(evt);
            }
        });

        jButtonClosedRecords.setText("CLOSED");
        jButtonClosedRecords.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonClosedRecordsActionPerformed(evt);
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

        jButtonUpload.setText("UPLOAD");
        jButtonUpload.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonUploadActionPerformed(evt);
            }
        });

        jButtonRefreshRecords.setText("REFRESH");
        jButtonRefreshRecords.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonRefreshRecordsActionPerformed(evt);
            }
        });

        jButtonWaitingRecords.setText("WAITING");
        jButtonWaitingRecords.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonWaitingRecordsActionPerformed(evt);
            }
        });

        jButtonDelteRecord.setText("DELETE");
        jButtonDelteRecord.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonDelteRecordActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane7))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jButtonUpload, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonAllRecords, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonActive, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonClosedRecords, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonWaitingRecords, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonRefreshRecords, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButtonDelteRecord, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(6, 6, 6))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.DEFAULT_SIZE, 294, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButtonUpload)
                    .addComponent(jButtonAllRecords)
                    .addComponent(jButtonActive)
                    .addComponent(jButtonClosedRecords)
                    .addComponent(jButtonWaitingRecords)
                    .addComponent(jButtonRefreshRecords)
                    .addComponent(jButtonDelteRecord)
                    .addComponent(jTextFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, 927, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jTabbedPaneMain.addTab("Record", jPanel4);

        jTextFilterPhoneInfo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextFilterPhoneInfoKeyReleased(evt);
            }
        });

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
        jScrollPane8.setViewportView(jTablePhoneInfo);
        if (jTablePhoneInfo.getColumnModel().getColumnCount() > 0) {
            jTablePhoneInfo.getColumnModel().getColumn(0).setResizable(false);
            jTablePhoneInfo.getColumnModel().getColumn(0).setPreferredWidth(5);
            jTablePhoneInfo.getColumnModel().getColumn(1).setResizable(false);
            jTablePhoneInfo.getColumnModel().getColumn(2).setResizable(false);
            jTablePhoneInfo.getColumnModel().getColumn(3).setResizable(false);
        }

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane8, javax.swing.GroupLayout.DEFAULT_SIZE, 927, Short.MAX_VALUE)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jTextFilterPhoneInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addComponent(jScrollPane8, javax.swing.GroupLayout.DEFAULT_SIZE, 356, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextFilterPhoneInfo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jTabbedPaneMain.addTab("PhoneInfo", jPanel8);

        jTextFilterBilling.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextFilterBillingKeyReleased(evt);
            }
        });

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
        jScrollPane9.setViewportView(jTableBilling);
        if (jTableBilling.getColumnModel().getColumnCount() > 0) {
            jTableBilling.getColumnModel().getColumn(0).setResizable(false);
            jTableBilling.getColumnModel().getColumn(0).setPreferredWidth(5);
            jTableBilling.getColumnModel().getColumn(1).setResizable(false);
            jTableBilling.getColumnModel().getColumn(2).setResizable(false);
            jTableBilling.getColumnModel().getColumn(3).setResizable(false);
            jTableBilling.getColumnModel().getColumn(4).setResizable(false);
            jTableBilling.getColumnModel().getColumn(5).setResizable(false);
        }

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane9, javax.swing.GroupLayout.DEFAULT_SIZE, 927, Short.MAX_VALUE)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jTextFilterBilling, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addComponent(jScrollPane9, javax.swing.GroupLayout.DEFAULT_SIZE, 356, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextFilterBilling, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jTabbedPaneMain.addTab("Billing", jPanel9);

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
        jScrollPane10.setViewportView(jTableCustomer);
        if (jTableCustomer.getColumnModel().getColumnCount() > 0) {
            jTableCustomer.getColumnModel().getColumn(0).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(0).setPreferredWidth(5);
            jTableCustomer.getColumnModel().getColumn(1).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(2).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(3).setResizable(false);
            jTableCustomer.getColumnModel().getColumn(4).setResizable(false);
        }

        jTextFilterCustomer.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                jTextFilterCustomerKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane10, javax.swing.GroupLayout.DEFAULT_SIZE, 927, Short.MAX_VALUE)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jTextFilterCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 314, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addComponent(jScrollPane10, javax.swing.GroupLayout.DEFAULT_SIZE, 356, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextFilterCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jTabbedPaneMain.addTab("Customer", jPanel10);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPaneMain, javax.swing.GroupLayout.PREFERRED_SIZE, 927, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPaneMain))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButtonWaitingRecordsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonWaitingRecordsActionPerformed
        getRecordsByCampaignIdAndStatus(StatusRecord.WAIT);
        selectedFilter = StatusRecord.WAIT.getValue();
        String query = jTextFilter.getText();
        if(!Tools.isEmpty(query))
        filter(query);
        jButtonDelteRecord.setEnabled(false);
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
        String query = jTextFilter.getText();
        if(!Tools.isEmpty(query))
        filter(query);
        jButtonDelteRecord.setEnabled(false);
    }//GEN-LAST:event_jButtonRefreshRecordsActionPerformed

    private void jButtonUploadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonUploadActionPerformed
        jButtonDelteRecord.setEnabled(false);
        JFileChooser f = new JFileChooser();

        File ff = new File(Config.lastDirecotry);
        f.setCurrentDirectory(ff);
        f.setFileSelectionMode(JFileChooser.FILES_ONLY);

        f.setFileFilter(new FileNameExtensionFilter("CSV FILES", "csv"));

        f.showOpenDialog(this);

        if(f.getSelectedFile() ==null)
        return;

        try {
            CsvFile csvFile = new CsvFile();

            String body = Base64Coder.encoder(f.getSelectedFile().toPath().toString());

            
            String fileName = f.getSelectedFile().getName(); 
            
            
            
            csvFile.setFileName(Tools.unaccent(fileName));
            csvFile.setBody(body);

            UploadFileResponse result = apiClient.uploadCsvFile(csvFile);

            if(!result.isUploaded())
            {
                msgBoxOption("File is not uploaded! " + result.getError(), "Warning", JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception ex) {
            logger.error("jButtonUploadActionPerformed Error : " + ex, ex);
            msgBoxOption("File is not uploaded, Please check logs for more information. Error\n " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);                       
        }

        setSelectedCampaignForRecords(selectedCampaignIdx);

        Config.lastDirecotry = Tools.checkEndOfFolder(f.getSelectedFile().getParent());
        Config.saveConfigFile();
    }//GEN-LAST:event_jButtonUploadActionPerformed

    private void jButtonClosedRecordsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonClosedRecordsActionPerformed
        getRecordsByCampaignIdAndStatus(StatusRecord.CLOSE);
        selectedFilter = StatusRecord.CLOSE.getValue();
        String query = jTextFilter.getText();
        if(!Tools.isEmpty(query))
        filter(query);
        jButtonDelteRecord.setEnabled(false);
    }//GEN-LAST:event_jButtonClosedRecordsActionPerformed

    private void jButtonActiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonActiveActionPerformed
        getRecordsByCampaignIdAndStatus(StatusRecord.ACTIVE);
        selectedFilter = StatusRecord.ACTIVE.getValue();
        String query = jTextFilter.getText();
        if(!Tools.isEmpty(query))
        filter(query);
        jButtonDelteRecord.setEnabled(false);
    }//GEN-LAST:event_jButtonActiveActionPerformed

    private void jButtonAllRecordsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonAllRecordsActionPerformed
        setSelectedCampaignForRecords(selectedCampaignIdx);
        selectedFilter = 3;
        String query = jTextFilter.getText();
        if(!Tools.isEmpty(query))
        filter(query);
        jButtonDelteRecord.setEnabled(false);
    }//GEN-LAST:event_jButtonAllRecordsActionPerformed

    private void jButtonStrategyRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonStrategyRefreshActionPerformed
        setStrategies(0);
    }//GEN-LAST:event_jButtonStrategyRefreshActionPerformed

    private void jButtonUpdateStrategy1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonUpdateStrategy1ActionPerformed
        String strategyName = strategies.get(selectedStrategyIdx);

        if(strategyName.equals("default"))
        {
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
                    
                    if(filename == null || filename.length() == 0)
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
                    logger.error("jButtonStopStartActionPerformed Error : " + ex, ex);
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
                logger.error("jButtonStopStartActionPerformed Error : " + ex, ex);
                msgBoxOption("Campaign not started, Error " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }

        }
        else
        {
            try {
                apiClient.pauseCampaign(campaign.getId(), true);

            } catch (Exception ex) {
                logger.error("jButtonStopStartActionPerformed Error : " + ex, ex);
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
            logger.error("jButtonDeleteCampaignActionPerformed Error : " + ex, ex);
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
                logger.error("updaCampaign IllegalArgumentException : " + ex.getMessage());
                msgBoxOption("Ivalid SortDir value set to default ", "Warning", JOptionPane.WARNING_MESSAGE);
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

            logger.info("updaCampaign ret : " + ret);

            setTimer(true);
        } catch (Exception ex) {
            logger.error("jButtonUpdateCampaignActionPerformed Error : " + ex, ex);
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
            logger.error("jButtonAddCampaignActionPerformed Error : " + ex, ex);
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
        String query=jTextFilterPhoneInfo.getText().toUpperCase();
        filterPhoneInfo(query);
    }//GEN-LAST:event_jTextFilterPhoneInfoKeyReleased

    private void jTextFilterBillingKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTextFilterBillingKeyReleased
        String query=jTextFilterBilling.getText().toUpperCase();
        filterBilling(query);
    }//GEN-LAST:event_jTextFilterBillingKeyReleased

    private void jTextFilterCustomerKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jTextFilterCustomerKeyReleased
        String query=jTextFilterCustomer.getText();
        filterCustomer(query);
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
                t.setBorder(BorderFactory.createCompoundBorder());
                
                //t.setEnabled(false);                
                
                DefaultTableModel dtm = new DefaultTableModel(0, 0)
                {
                    @Override
                    public boolean isCellEditable(int row, int column)
                    {                            
                        return false;
                    }
                };
                
                String[] columnNames = new String[] {"NAME", "VALUE"};
                dtm.setColumnIdentifiers(columnNames);
                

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
        String query=jTextFilter.getText().toUpperCase();
        filter(query);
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
            jButtonUpdateCampaign.setBackground(defaultButtonColor);
        }
        else
        {
            if(timer.isRunning())
                timer.stop();   
            Border border = new LineBorder(Color.yellow, 4, true);
            jTableCampaignEditable.setBorder(border);
            jButtonUpdateCampaign.setBackground(Color.yellow);
        }
    }
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Main.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Main().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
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
