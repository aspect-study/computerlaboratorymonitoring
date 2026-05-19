package computerlaboratorymonitoring.java.com.lab.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import computerlaboratorymonitoring.java.com.lab.dao.ComputerDAO;
import computerlaboratorymonitoring.java.com.lab.dao.ComputerSoftwareDAO;
import computerlaboratorymonitoring.java.com.lab.dao.SoftwareInventoryDAO;
import computerlaboratorymonitoring.java.com.lab.model.Computer;
import computerlaboratorymonitoring.java.com.lab.model.ComputerSoftware;
import computerlaboratorymonitoring.java.com.lab.model.SoftwareInventory;

public class ComputerSoftwarePanel extends JPanel {

	private static final long serialVersionUID = 1818634983218665790L;
	// Main components natin dito pre
    private JTable table;
    private DefaultTableModel tableModel;
    private ComputerSoftwareDAO computerSoftwareDAO;
    private ComputerDAO computerDAO;
    private SoftwareInventoryDAO softwareDAO;

    // Dropdown boxes para sa selection ng computer tsaka software
    private JComboBox<ComputerWrapper> computerCombo;
    private JComboBox<SoftwareWrapper> softwareCombo;
    private JButton installButton;
    private JButton uninstallButton;

    // Constructor natin boss - initialize lahat ng needed components
    public ComputerSoftwarePanel() {
        computerSoftwareDAO = new ComputerSoftwareDAO();
        computerDAO = new ComputerDAO();
        softwareDAO = new SoftwareInventoryDAO();
        initComponents();
        loadData();
    }

    // Setup ng main UI layout pre
    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Header part muna natin boss
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Dito naman yung main content panel natin
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Para sa mga controls natin tsaka table
        JPanel controlPanel = createControlPanel();
        contentPanel.add(controlPanel, BorderLayout.NORTH);

        // Eto naman yung table panel pre
        JPanel tablePanel = createTablePanel();
        contentPanel.add(tablePanel, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }

    // Para sa header ng system natin to pare
    private JPanel createHeaderPanel() {
        // Design ng header - dark blue background with white text
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(44, 62, 80));
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 229, 229)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Title ng system natin pre
        JLabel titleLabel = new JLabel("Computer Software Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Para ma-refresh yung data kapag may changes
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadData());
        headerPanel.add(refreshButton, BorderLayout.EAST);

        return headerPanel;
    }

    // Dito naman yung controls panel pre - yung may dropdown boxes
    private JPanel createControlPanel() {
        // Setup muna ng panel layout tsaka design
        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 229, 229)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Para organized yung layout ng components
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Dropdown para sa computer selection
        gbc.gridx = 0; gbc.gridy = 0;
        controlPanel.add(new JLabel("Select Computer:"), gbc);

        gbc.gridx = 1;
        computerCombo = new JComboBox<>();
        computerCombo.setPreferredSize(new Dimension(200, computerCombo.getPreferredSize().height));
        computerCombo.addActionListener(e -> updateTable());  // Auto-update kapag may napili
        controlPanel.add(computerCombo, gbc);

        // Para naman sa software selection
        gbc.gridx = 2;
        controlPanel.add(new JLabel("Select Software:"), gbc);

        gbc.gridx = 3;
        softwareCombo = new JComboBox<>();
        softwareCombo.setPreferredSize(new Dimension(200, softwareCombo.getPreferredSize().height));
        controlPanel.add(softwareCombo, gbc);

        // Dito naman yung buttons panel pre
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 4;
        JPanel buttonPanel = createButtonPanel();
        controlPanel.add(buttonPanel, gbc);

        return controlPanel;
    }

 // Dito naman yung mga buttons natin pre - install tsaka uninstall
    private JPanel createButtonPanel() {
       JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
       buttonPanel.setBackground(Color.WHITE);

       // Initialize ng buttons natin boss
       installButton = new JButton("Install Software"); 
       uninstallButton = new JButton("Uninstall Software");

       // Ayusin natin kulay nung buttons para maganda tingnan
       styleButton(installButton, new Color(52, 152, 219));     // Blue para sa install
       styleButton(uninstallButton, new Color(231, 76, 60));    // Red para sa uninstall 

       // Add ng event handlers pag click ng buttons
       installButton.addActionListener(e -> handleInstallSoftware());
       uninstallButton.addActionListener(e -> handleUninstallSoftware());

       buttonPanel.add(installButton);
       buttonPanel.add(uninstallButton);

       return buttonPanel;
    }

    // Para consistent yung style ng buttons natin pre
    private void styleButton(JButton button, Color color) {
       // Size at design ng buttons para mukhang modern
       button.setPreferredSize(new Dimension(150, 35));
       button.setBackground(color);
       button.setForeground(Color.WHITE);
       button.setFocusPainted(false);
       button.setBorderPainted(false);
       button.setFont(new Font("Arial", Font.BOLD, 12));
       button.setCursor(new Cursor(Cursor.HAND_CURSOR));  // Para mag-hand cursor pag hover
    }

    // Dito naman yung main table natin na display ng software inventory
    private JPanel createTablePanel() {
       JPanel tablePanel = new JPanel(new BorderLayout());
       tablePanel.setBackground(Color.WHITE);
       tablePanel.setPreferredSize(new Dimension(800, 400));

       // Columns ng table natin pre
       String[] columns = {"Computer", "Software", "Version", "Installation Date", "License Expiry", "Status"};
       
       // Custom table model para di ma-edit yung cells
       tableModel = new DefaultTableModel(columns, 0) {
           private static final long serialVersionUID = 1L;
           @Override
           public boolean isCellEditable(int row, int column) {
               return false;  // Readonly lahat ng cells para iwas accidents
           }
       };

       // Setup ng main table properties
       table = new JTable(tableModel);
       table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);  // Isa lang pwede i-select
       table.getTableHeader().setReorderingAllowed(false);  // Lock yung columns para di magalaw
       table.setRowHeight(35);  
       table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
       table.setShowGrid(true);
       table.setGridColor(new Color(229, 229, 229));  // Light gray na grid

       // Pampaganda ng table header pre
       JTableHeader header = table.getTableHeader();
       header.setBackground(new Color(51, 122, 183));  // Blue theme na header
       header.setForeground(Color.WHITE);
       header.setFont(new Font("Arial", Font.BOLD, 13));
       header.setBorder(BorderFactory.createLineBorder(new Color(45, 108, 162))); 
       header.setPreferredSize(new Dimension(header.getPreferredSize().width, 35));

       // Custom renderer para sa header para mas maganda
       DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
           private static final long serialVersionUID = 1L;

           @Override
           public Component getTableCellRendererComponent(JTable table, Object value,
                   boolean isSelected, boolean hasFocus, int row, int column) {
               Component c = super.getTableCellRendererComponent(table, value,
                       isSelected, hasFocus, row, column);
               
               // Design ng header cells
               setBackground(new Color(51, 122, 183));
               setForeground(Color.WHITE);
               setFont(new Font("Arial", Font.BOLD, 13));
               setBorder(BorderFactory.createCompoundBorder(
                       BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(45, 108, 162)),
                       BorderFactory.createEmptyBorder(2, 5, 2, 5)
                       ));
               setHorizontalAlignment(JLabel.CENTER);
               return c;
           }
       };

       // Apply header renderer sa lahat ng columns
       for (int i = 0; i < table.getColumnCount(); i++) {
           table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
       }

       // Para may zebra stripes yung table rows - mas madaling basahin
       table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
           private static final long serialVersionUID = 1L;
           @Override
           public Component getTableCellRendererComponent(JTable table, Object value,
                   boolean isSelected, boolean hasFocus, int row, int column) {
               Component c = super.getTableCellRendererComponent(table, value,
                       isSelected, hasFocus, row, column);
               
               // Alternate colors kada row
               if (!isSelected) {
                   c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 249, 249));
               }
               
               // Border at padding ng cells
               setBorder(BorderFactory.createCompoundBorder(
                       BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(229, 229, 229)),
                       BorderFactory.createEmptyBorder(2, 5, 2, 5)
                       ));
               
               // Center align lang yung first column, left align yung iba
               if (column == 0) {
                   setHorizontalAlignment(JLabel.CENTER);
               } else {
                   setHorizontalAlignment(JLabel.LEFT);
               }
               return c;
           }
       });

       // Wrap sa scroll pane para may scrollbar
       JScrollPane scrollPane = new JScrollPane(table);
       scrollPane.setBorder(BorderFactory.createCompoundBorder(
               BorderFactory.createLineBorder(new Color(229, 229, 229)),
               BorderFactory.createEmptyBorder(1, 1, 1, 1)
               ));

       tablePanel.add(scrollPane, BorderLayout.CENTER);
       return tablePanel;
    }

 // Para mag-load ng data sa dropdowns at table natin
    private void loadData() {
       // Clear muna lahat ng computers sa dropdown
       computerCombo.removeAllItems();
       List<Computer> computers = computerDAO.getAll();
       for (Computer computer : computers) {
           computerCombo.addItem(new ComputerWrapper(computer));
       }

       // Tapos i-load naman yung software list
       softwareCombo.removeAllItems(); 
       List<SoftwareInventory> softwareList = softwareDAO.getAll();
       for (SoftwareInventory software : softwareList) {
           softwareCombo.addItem(new SoftwareWrapper(software));
       }

       // I-update na rin yung table
       updateTable();
    }

    // I-refresh yung table data base sa selected computer
    private void updateTable() {
       tableModel.setRowCount(0);  // Clear muna existing rows
       ComputerWrapper selectedComputer = (ComputerWrapper) computerCombo.getSelectedItem();

       if (selectedComputer != null) {
           // Para maganda format ng dates pre
           SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
           
           // Kunin lahat ng installed software sa computer na to
           List<ComputerSoftware> installations = computerSoftwareDAO.getByComputer(selectedComputer.computer.getComputerId());

           // Populate table rows
           for (ComputerSoftware installation : installations) {
               SoftwareInventory software = softwareDAO.getById(installation.getSoftwareId());
               if (software != null) {
                   Object[] row = {
                       selectedComputer.toString(),
                       software.getSoftwareName(),
                       software.getVersion(),
                       sdf.format(installation.getInstallationDate()),
                       sdf.format(software.getLicenseExpiry()),
                       getLicenseStatus(software.getLicenseExpiry())
                   };
                   tableModel.addRow(row);
               }
           }
       }
    }

    // Check kung active pa yung license ng software
    private String getLicenseStatus(java.util.Date expiryDate) {
       java.util.Date now = new java.util.Date();
       
       // Pag expired na
       if (expiryDate.before(now)) {
           return "Expired";
       } 
       // Pag malapit na mag-expire (less than 30 days)
       else if (expiryDate.getTime() - now.getTime() < 30L * 24 * 60 * 60 * 1000) {
           return "Expiring Soon";
       }
       // Kung hindi naman, active pa
       return "Active";
    }

    // Handler para sa pag-install ng software sa computer
    private void handleInstallSoftware() {
       ComputerWrapper selectedComputer = (ComputerWrapper) computerCombo.getSelectedItem();
       SoftwareWrapper selectedSoftware = (SoftwareWrapper) softwareCombo.getSelectedItem();

       // Validation muna pre
       if (selectedComputer == null || selectedSoftware == null) {
           JOptionPane.showMessageDialog(this, "Please select both computer and software!");
           return;
       }

       // Check kung installed na yung software
       if (computerSoftwareDAO.isInstalled(selectedComputer.computer.getComputerId(),
               selectedSoftware.software.getSoftwareId())) {
           JOptionPane.showMessageDialog(this, "Software is already installed on this computer!");
           return;
       }

       // Create new installation record
       ComputerSoftware installation = new ComputerSoftware();
       installation.setComputerId(selectedComputer.computer.getComputerId());
       installation.setSoftwareId(selectedSoftware.software.getSoftwareId());
       installation.setInstallationDate(new java.util.Date());

       // Save sa database tapos update table
       computerSoftwareDAO.insert(installation);
       updateTable();
       JOptionPane.showMessageDialog(this, "Software installed successfully!");
    }

 // Handler pag mag-uninstall ng software pre
    private void handleUninstallSoftware() {
       // Check muna kung may selected row sa table
       int selectedRow = table.getSelectedRow();
       if (selectedRow < 0) {
           JOptionPane.showMessageDialog(this, "Please select a software to uninstall!");
           return;
       }

       // Double check muna kay user kung sure siya
       int confirm = JOptionPane.showConfirmDialog(this,
           "Are you sure you want to uninstall this software?",
           "Confirm Uninstall", 
           JOptionPane.YES_NO_OPTION);

       if (confirm == JOptionPane.YES_OPTION) {
           // Kunin details nung software na ia-uninstall
           ComputerWrapper selectedComputer = (ComputerWrapper) computerCombo.getSelectedItem();
           String softwareName = (String) table.getValueAt(selectedRow, 1);
           String version = (String) table.getValueAt(selectedRow, 2);

           // Hanapin yung exact software sa database
           List<SoftwareInventory> softwareList = softwareDAO.getAll();
           for (SoftwareInventory software : softwareList) {
               if (software.getSoftwareName().equals(softwareName) &&
                   software.getVersion().equals(version)) {
                   // Delete record sa database
                   computerSoftwareDAO.delete(selectedComputer.computer.getComputerId(),
                       software.getSoftwareId());
                   break;
               }
           }

           // Update table para mag-reflect yung changes
           updateTable();
           JOptionPane.showMessageDialog(this, "Software uninstalled successfully!");
       }
    }

    // Mga wrapper classes para sa dropdowns natin pre
    // Para mas maganda display ng data sa UI

    // Para sa computer dropdown
    private static class ComputerWrapper {
       private Computer computer;

       public ComputerWrapper(Computer computer) {
           this.computer = computer;
       }

       @Override
       public String toString() {
           return computer.getHostname();  // Display hostname lang sa dropdown
       }
    }

    // Para naman sa software dropdown
    private static class SoftwareWrapper {
       private SoftwareInventory software;

       public SoftwareWrapper(SoftwareInventory software) {
           this.software = software;
       }

       @Override
       public String toString() {
           // Show both name and version sa dropdown
           return software.getSoftwareName() + " " + software.getVersion();
       }
    }
    }