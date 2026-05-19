package computerlaboratorymonitoring.java.com.lab.view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Date;

import computerlaboratorymonitoring.java.com.lab.dao.*;
import computerlaboratorymonitoring.java.com.lab.model.*;

public class IssuesPanel extends JPanel {
	// Pre, serial version ID lang to para sa Java serialization. Wag mo na masyado intindihin
	private static final long serialVersionUID = -578883490120267601L;

	// Yung main table components natin pre
	private JTable issueTable;
	private DefaultTableModel tableModel;

	// Mga DAO objects para sa database operations natin
	private IssueDAO issueDAO;
	private ComputerDAO computerDAO;
	private UserDAO userDAO;

	// Lahat ng form fields natin nasa baba pre
	// Para sa dropdown selections
	private JComboBox<Computer> computerCombo;     // Kung anong PC may issue
	private JComboBox<User> reportedByCombo;       // Sino nag-report
	private JComboBox<User> assignedToCombo;       // Kanino naka-assign
	private JComboBox<String> issueTypeCombo;      // Klaseng issue
	private JTextArea descriptionArea;             // Description nung problema
	private JComboBox<String> priorityCombo;       // Gaano ka-urgent
	private JComboBox<String> statusCombo;         // Current status
	private JTextArea resolutionNotesArea;         // Notes para sa resolution
	private JLabel resolvedDateLabel;              // Kelan na-resolve

	// Buttons pre - may styling na din para maganda tignan
	private JButton addButton;          // Para mag-add ng bagong issue
	private JButton editButton;         // Pang-edit ng existing
	private JButton deleteButton;       // Delete button (ingat lang dito pre)
	private JButton refreshButton;      // Para i-refresh yung table

	// Constructor - dito nag-iinit lahat
	public IssuesPanel() throws SQLException {
		// Initialize muna yung mga DAO objects natin
		issueDAO = new IssueDAO();
		computerDAO = new ComputerDAO();
		userDAO = new UserDAO();

		// Basic panel setup pre
		setLayout(new BorderLayout());
		setBackground(Color.WHITE);
		initComponents();              // Tawag sa helper method para sa UI components
		refreshTableData();           // Load agad yung data sa table
	}

	// Helper method para sa pag-init ng components
	private void initComponents() {
		// Add muna yung header sa taas
		add(createHeaderPanel(), BorderLayout.NORTH);

		// Main content setup with proper spacing
		JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
		contentPanel.setBackground(Color.WHITE);
		contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		// Lagay na yung table sa gitna ng content panel
		contentPanel.add(createTablePanel(), BorderLayout.CENTER);

		// Add na yung content panel sa main panel
		add(contentPanel, BorderLayout.CENTER);
	}

	// Pre, dito yung creation ng header panel - yung may title at buttons sa taas
	private JPanel createHeaderPanel() {
		// Basic header setup with dark blue theme
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(new Color(44, 62, 80));  // Dark blue bg pre para clean tignan
		headerPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(20, 20, 20, 20)
				));

		// Title setup - malaki para kitang kita
		JLabel titleLabel = new JLabel("Issue Management");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
		titleLabel.setForeground(Color.WHITE);
		headerPanel.add(titleLabel, BorderLayout.WEST);

		// Dito naman yung mga buttons sa right side pre
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		buttonPanel.setBackground(new Color(44, 62, 80));

		// Initialize buttons with text
		addButton = new JButton("Add Issue");
		editButton = new JButton("Edit Issue");
		deleteButton = new JButton("Delete Issue");
		refreshButton = new JButton("Refresh");

		// Ayusin yung kulay ng buttons para maganda tignan
		styleButton(addButton, new Color(52, 152, 219));     // Blue para sa add
		styleButton(editButton, new Color(46, 204, 113));    // Green sa edit
		styleButton(deleteButton, new Color(231, 76, 60));   // Red sa delete syempre
		styleButton(refreshButton, new Color(149, 165, 166)); // Gray lang sa refresh

		// Action listeners para sa buttons
		// Try-catch blocks para safe tayo sa errors pre
		addButton.addActionListener(e -> {
			try {
				showIssueDialog(null);  // Null kasi new issue to
			} catch (SQLException ex) {
				ex.printStackTrace();
				JOptionPane.showMessageDialog(this, "Error adding issue: " + ex.getMessage());
			}
		});

		editButton.addActionListener(e -> {
			try {
				handleEditIssue();
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		});

		deleteButton.addActionListener(e -> {
			try {
				handleDeleteIssue();
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		});

		refreshButton.addActionListener(e -> {
			try {
				refreshTableData();
			} catch (SQLException ex) {
				ex.printStackTrace();
				JOptionPane.showMessageDialog(this, "Error refreshing data: " + ex.getMessage());
			}
		});

		// Add na lahat ng buttons sa panel
		buttonPanel.add(addButton);
		buttonPanel.add(editButton);
		buttonPanel.add(deleteButton);
		buttonPanel.add(refreshButton);

		// Lagay na yung button panel sa right side ng header
		headerPanel.add(buttonPanel, BorderLayout.EAST);

		return headerPanel;
	}

	// Pre, eto yung helper method para mag-style ng buttons natin
	// Para consistent yung look ng lahat ng buttons sa app
	private void styleButton(JButton button, Color color) {
		button.setPreferredSize(new Dimension(120, 35));     // Size ng button pre
		button.setBackground(color);                         // Kulay na binigay
		button.setForeground(Color.WHITE);                   // White text para kitang kita
		button.setFocusPainted(false);                      // Para walang focus border
		button.setBorderPainted(false);                     // No border din pre
		button.setFont(new Font("Arial", Font.BOLD, 12));   // Bold arial font, 12px
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));   // Hand cursor pag hover
	}

	// Eto naman yung panel para sa main table natin pre
	private JPanel createTablePanel() {
		JPanel tablePanel = new JPanel(new BorderLayout());
		tablePanel.setBackground(Color.WHITE);

		setupTable();  // Setup muna yung table components

		// Lagyan ng scroll para pag madaming data
		JScrollPane scrollPane = new JScrollPane(issueTable);
		scrollPane.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(229, 229, 229)),  // Light gray border
				BorderFactory.createEmptyBorder(1, 1, 1, 1)               // Small padding
				));

		tablePanel.add(scrollPane, BorderLayout.CENTER);
		return tablePanel;
	}

	// Dito yung main setup ng table pre, medyo mahaba to kasi detailed styling
	private void setupTable() {
		// Column headers pre - para malinaw ano yung nasa bawat column
		String[] columns = {
				"ID", "Computer", "Laboratory", "Reported By", "Assigned To", 
				"Issue Type", "Description", "Priority", "Status", 
				"Report Date", "Resolution Date", "Resolution Notes"
		};

		// Create table model - non-editable cells para iwas aksidente
		tableModel = new DefaultTableModel(columns, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;  // Bawal i-edit directly sa table
			}
		};

		// Basic table setup pre
		issueTable = new JTable(tableModel);
		issueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);  // Isa lang pwede i-select
		issueTable.getTableHeader().setReorderingAllowed(false);          // Bawal i-drag yung columns
		issueTable.setRowHeight(35);                                      // Para hindi masikip
		issueTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);            // Manual sizing ng columns
		issueTable.setShowGrid(true);
		issueTable.setGridColor(new Color(229, 229, 229));               // Light gray grid

		// Para maganda yung header ng table pre
		JTableHeader header = issueTable.getTableHeader();
		header.setBackground(new Color(51, 122, 183));        // Blue background
		header.setForeground(Color.WHITE);                    // White text
		header.setFont(new Font("Arial", Font.BOLD, 13));     // Bold text
		header.setBorder(BorderFactory.createLineBorder(new Color(45, 108, 162))); 
		header.setPreferredSize(new Dimension(header.getPreferredSize().width, 35));

		// Custom renderer para sa header cells pre
		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value,
						isSelected, hasFocus, row, column);

				// Styling ng header cells
				setBackground(new Color(51, 122, 183));
				setForeground(Color.WHITE);
				setFont(new Font("Arial", Font.BOLD, 13));
				setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(45, 108, 162)),
						BorderFactory.createEmptyBorder(2, 5, 2, 5)
						));
				setHorizontalAlignment(JLabel.CENTER);

				// Tooltip para sa headers
				setToolTipText(getColumnTooltip(value.toString()));

				return c;
			}
		};

		// Apply header renderer sa lahat ng columns
		for (int i = 0; i < issueTable.getColumnCount(); i++) {
			issueTable.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}

		// Custom renderer naman para sa cells pre
		DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value,
						isSelected, hasFocus, row, column);

				// Zebra striping para madaling basahin
				if (!isSelected) {
					c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
				}

				// Border at padding
				setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(229, 229, 229)),
						BorderFactory.createEmptyBorder(2, 5, 2, 5)
						));

				// I-center yung specific columns lang pre
				if (column == 0 || column == 7 || column == 8) { // ID, Priority, Status
					setHorizontalAlignment(JLabel.CENTER);
				} else {
					setHorizontalAlignment(JLabel.LEFT);
				}

				return c;
			}
		};

		// Special renderer para sa description at notes - para readable kahit mahaba
		DefaultTableCellRenderer textAreaRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				JTextArea textArea = new JTextArea();
				textArea.setWrapStyleWord(true);
				textArea.setLineWrap(true);
				textArea.setText(value != null ? value.toString() : "");
				textArea.setBackground(isSelected ? table.getSelectionBackground() : 
					row % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
				textArea.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
				textArea.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
				textArea.setFont(table.getFont());
				return textArea;
			}
		};

		// I-apply na yung renderers at column widths pre
		for (int i = 0; i < issueTable.getColumnCount(); i++) {
			TableColumn column = issueTable.getColumnModel().getColumn(i);

			// Apply renderer based sa content
			if (i == 6 || i == 11) { // Description at Resolution Notes
				column.setCellRenderer(textAreaRenderer);
			} else {
				column.setCellRenderer(cellRenderer);
			}

			// Set width ng bawat column para hindi masikip
			switch (i) {
			case 0:  column.setPreferredWidth(60);  break; // ID - pinakamaliit
			case 1:  column.setPreferredWidth(120); break; // Computer
			case 2:  column.setPreferredWidth(150); break; // Laboratory - medyo malaki
			case 3:  column.setPreferredWidth(120); break; // Reported By
			case 4:  column.setPreferredWidth(120); break; // Assigned To
			case 5:  column.setPreferredWidth(100); break; // Issue Type
			case 6:  column.setPreferredWidth(250); break; // Description - malaki to
			case 7:  column.setPreferredWidth(80);  break; // Priority
			case 8:  column.setPreferredWidth(100); break; // Status
			case 9:  column.setPreferredWidth(130); break; // Report Date
			case 10: column.setPreferredWidth(130); break; // Resolution Date
			case 11: column.setPreferredWidth(500); break; // Resolution Notes - pinakamalaki
			}
		}
	}

	// Pre, eto yung tooltip helper natin para mas informative yung headers
	private String getColumnTooltip(String columnName) {
	   switch (columnName) {
	   case "ID": return "Issue Identifier";                        // ID number ng issue
	   case "Computer": return "Computer Hostname";                 // Hostname nung PC
	   case "Laboratory": return "Laboratory Location";             // Saang lab to
	   case "Reported By": return "User who reported the issue";    // Sino nag-report
	   case "Assigned To": return "Technician assigned to resolve the issue";  // Tech na naka-assign
	   case "Issue Type": return "Type of issue (Hardware/Software/Network/Other)";  // Klaseng issue
	   case "Description": return "Detailed description of the issue";         // Details ng problema
	   case "Priority": return "Issue priority level (Low/Medium/High)";       // Gaano ka-urgent
	   case "Status": return "Current status of the issue";                   // Current status
	   case "Report Date": return "Date when the issue was reported";         // Kelan ni-report
	   case "Resolution Date": return "Date when the issue was resolved";     // Kelan na-resolve
	   case "Resolution Notes": return "Notes about the issue resolution";    // Notes sa resolution
	   default: return columnName;
	   }
	}

	// Dialog para sa add/edit ng issue pre
	private void showIssueDialog(Issue issue) throws SQLException {
	   // Setup ng main dialog window
	   JDialog dialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), 
	           issue == null ? "Add New Issue" : "Edit Issue", true);  // True para modal
	   dialog.setLayout(new BorderLayout());

	   // Main form panel pre
	   JPanel form = new JPanel(new GridBagLayout());
	   form.setBackground(Color.WHITE);
	   form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));  // Padding para hindi masikip

	   // Grid layout constraints
	   GridBagConstraints gbc = new GridBagConstraints();
	   gbc.gridwidth = 1;
	   gbc.fill = GridBagConstraints.HORIZONTAL;
	   gbc.insets = new Insets(5, 5, 5, 5);  // Spacing ng elements

	   // Initialize lahat ng form fields natin
	   computerCombo = new JComboBox<>(computerDAO.getAll().toArray(new Computer[0]));      // List ng computers
	   reportedByCombo = new JComboBox<>(userDAO.getAll().toArray(new User[0]));           // List ng users
	   assignedToCombo = new JComboBox<>(userDAO.getTechnicians().toArray(new User[0]));    // List ng techs
	   issueTypeCombo = new JComboBox<>(new String[]{"Hardware", "Software", "Network", "Other"});
	   descriptionArea = createStyledTextArea();  // Custom text area para sa description
	   priorityCombo = new JComboBox<>(new String[]{"Low", "Medium", "High"});
	   statusCombo = new JComboBox<>(new String[]{"Open", "In Progress", "Resolved", "Closed"});
	   resolutionNotesArea = createStyledTextArea();  // Para sa resolution notes
	   resolvedDateLabel = new JLabel("Not Resolved");

	   // Add lahat ng components sa form
	   addFormRow(form, gbc, 0, "Computer:", computerCombo);
	   addFormRow(form, gbc, 1, "Reported By:", reportedByCombo);
	   addFormRow(form, gbc, 2, "Assigned To:", assignedToCombo);
	   addFormRow(form, gbc, 3, "Issue Type:", issueTypeCombo);
	   addFormRow(form, gbc, 4, "Description:", new JScrollPane(descriptionArea));
	   addFormRow(form, gbc, 5, "Priority:", priorityCombo);
	   addFormRow(form, gbc, 6, "Status:", statusCombo);
	   addFormRow(form, gbc, 7, "Resolution Notes:", new JScrollPane(resolutionNotesArea));
	   addFormRow(form, gbc, 8, "Resolved Date:", resolvedDateLabel);

	   // Listener para sa status changes - para automatic mag-update yung resolved date
	   statusCombo.addActionListener(e -> {
	       String selectedStatus = (String) statusCombo.getSelectedItem();
	       if ("Resolved".equals(selectedStatus)) {
	           resolvedDateLabel.setText(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")
	                   .format(new Date()));
	       }
	   });

	   // Kung edit mode, i-populate yung existing data
	   if (issue != null) {
	       populateFormFields(issue);
	   }

	   // Button panel sa baba
	   JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
	   buttonPanel.setBackground(Color.WHITE);

	   // Save at Cancel buttons
	   JButton saveButton = new JButton("Save");
	   JButton cancelButton = new JButton("Cancel");

	   styleButton(saveButton, new Color(46, 204, 113));     // Green para sa save
	   styleButton(cancelButton, new Color(149, 165, 166));  // Gray sa cancel

	   // Button actions
	   saveButton.addActionListener(e -> {
	       try {
	           saveIssue(issue);
	           dialog.dispose();
	       } catch (SQLException ex) {
	           ex.printStackTrace();
	           JOptionPane.showMessageDialog(dialog, "Error saving issue: " + ex.getMessage());
	       }
	   });

	   cancelButton.addActionListener(e -> dialog.dispose());

	   buttonPanel.add(saveButton);
	   buttonPanel.add(cancelButton);

	   // Finalize dialog layout
	   dialog.add(form, BorderLayout.CENTER);
	   dialog.add(buttonPanel, BorderLayout.SOUTH);

	   dialog.pack();
	   dialog.setLocationRelativeTo(this);  // Center sa parent window
	   dialog.setVisible(true);
	}

	// Helper para gumawa ng consistent na styled text areas
	private JTextArea createStyledTextArea() {
	   JTextArea area = new JTextArea(3, 30);  // 3 rows, 30 cols default size
	   area.setLineWrap(true);                 // Auto wrap text
	   area.setWrapStyleWord(true);            // Wrap by word hindi by char
	   area.setBorder(BorderFactory.createCompoundBorder(
	           BorderFactory.createLineBorder(new Color(229, 229, 229)),  // Light gray border
	           BorderFactory.createEmptyBorder(5, 5, 5, 5)               // Padding
	   ));
	   return area;
	}

	// Helper para consistent yung form layout
	private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, Component component) {
	   gbc.gridy = row;
	   gbc.gridx = 0;
	   gbc.weightx = 0.0;
	   JLabel lblComponent = new JLabel(label);
	   lblComponent.setFont(new Font("Arial", Font.PLAIN, 12));
	   form.add(lblComponent, gbc);

	   gbc.gridx = 1;
	   gbc.weightx = 1.0;
	   form.add(component, gbc);
	}

	// Para sa pag-edit ng existing issue
	private void handleEditIssue() throws SQLException {
	   int selectedRow = issueTable.getSelectedRow();
	   if (selectedRow >= 0) {  // May selected row ba?
	       int issueId = (int) issueTable.getValueAt(selectedRow, 0);
	       Issue issue = issueDAO.getById(issueId);
	       try {
	           showIssueDialog(issue);  // Show edit dialog
	       } catch (SQLException e) {
	           e.printStackTrace();
	           JOptionPane.showMessageDialog(this, "Error editing issue: " + e.getMessage());
	       }
	   } else {
	       JOptionPane.showMessageDialog(this, "Please select an issue to edit", 
	               "No Selection", JOptionPane.WARNING_MESSAGE);  // Walang selected row
	   }
	}

	// Para sa pag-delete ng issue pre
	private void handleDeleteIssue() throws SQLException {
	   int selectedRow = issueTable.getSelectedRow();
	   if (selectedRow >= 0) {  // May selected row ba?
	       int confirm = JOptionPane.showConfirmDialog(this,
	               "Are you sure you want to delete this issue?",  // Double check muna pre
	               "Confirm Delete",
	               JOptionPane.YES_NO_OPTION);

	       if (confirm == JOptionPane.YES_OPTION) {
	           int issueId = (int) issueTable.getValueAt(selectedRow, 0);
	           issueDAO.delete(issueId);  // Delete sa database
	           try {
	               refreshTableData();  // Refresh table para updated
	           } catch (SQLException e) {
	               e.printStackTrace();
	               JOptionPane.showMessageDialog(this, "Error refreshing data: " + e.getMessage());
	           }
	       }
	   } else {
	       JOptionPane.showMessageDialog(this, "Please select an issue to delete",
	               "No Selection", JOptionPane.WARNING_MESSAGE);  // Walang napiling row
	   }
	}

	// Para i-refresh yung table data natin pre
	private void refreshTableData() throws SQLException {
	   tableModel.setRowCount(0);  // Clear muna lahat
	   List<Issue> issues = issueDAO.getAll();  // Kunin lahat ng issues

	   // Loop through each issue para mapunta sa table
	   for (Issue issue : issues) {
	       // Kunin muna yung related data
	       Computer computer = computerDAO.getById(issue.getComputerId());
	       User reporter = userDAO.getById(issue.getReportedBy());
	       User assignee = userDAO.getById(issue.getAssignedTo());

	       // Create row data array
	       Object[] row = new Object[]{
	           issue.getIssueId(),
	           computer != null ? computer.getHostname() : "N/A",
	           // Check kung may lab info yung computer
	           computer != null && computer.getLaboratory() != null ? 
	               computer.getLaboratory().getLabName() : "N/A",
	           reporter != null ? reporter.getFullName() : "N/A",
	           assignee != null ? assignee.getFullName() : "N/A",
	           issue.getIssueType(),
	           issue.getDescription(),
	           issue.getPriority(),
	           issue.getStatus(),
	           formatDate(issue.getReportedDate()),
	           formatDate(issue.getResolvedDate()),
	           issue.getResolutionNotes()
	       };
	       tableModel.addRow(row);  // Add sa table
	   }
	}

	// Para mag-save ng issue - either bagong issue o existing
	private void saveIssue(Issue issue) throws SQLException {
	   if (!validateForm()) {  // I-check muna kung valid lahat
	       return;
	   }

	   boolean isNew = (issue == null);
	   if (isNew) {  // Kung new issue
	       issue = new Issue();
	       issue.setReportedDate(new Date());
	       issue.setReportedBy(1); // TODO: Palitan to ng current user's ID
	   }

	   // Kunin lahat ng values sa form
	   Computer selectedComputer = (Computer) computerCombo.getSelectedItem();
	   User selectedReporter = (User) reportedByCombo.getSelectedItem();
	   User selectedTechnician = (User) assignedToCombo.getSelectedItem();

	   // Update yung issue object
	   issue.setComputerId(selectedComputer.getComputerId());
	   issue.setReportedBy(selectedReporter.getUserId());
	   issue.setAssignedTo(selectedTechnician.getUserId());
	   issue.setIssueType((String) issueTypeCombo.getSelectedItem());
	   issue.setDescription(descriptionArea.getText());
	   issue.setPriority((String) priorityCombo.getSelectedItem());
	   issue.setStatus((String) statusCombo.getSelectedItem());
	   issue.setResolutionNotes(resolutionNotesArea.getText());

	   // Auto-set resolved date kung naging Resolved
	   if ("Resolved".equals(issue.getStatus()) && issue.getResolvedDate() == null) {
	       issue.setResolvedDate(new Date());
	   }

	   // Save sa database
	   if (isNew) {
	       issueDAO.insert(issue);
	       JOptionPane.showMessageDialog(this, 
	               "Issue added successfully", 
	               "Success", 
	               JOptionPane.INFORMATION_MESSAGE);
	   } else {
	       issueDAO.update(issue);
	       JOptionPane.showMessageDialog(this, 
	               "Issue updated successfully", 
	               "Success", 
	               JOptionPane.INFORMATION_MESSAGE);
	   }

	   refreshTableData();  // Refresh para updated
	}

	// Para i-check kung kumpleto at valid yung form
	private boolean validateForm() {
	   // Check computer
	   if (computerCombo.getSelectedItem() == null) {
	       showError("Please select a computer");
	       return false;
	   }

	   // Check tech assignment
	   if (assignedToCombo.getSelectedItem() == null) {
	       showError("Please assign a technician");
	       return false;
	   }

	   // Check description
	   if (descriptionArea.getText().trim().isEmpty()) {
	       showError("Please provide a description of the issue");
	       return false;
	   }

	   // Check issue type
	   if (issueTypeCombo.getSelectedItem() == null) {
	       showError("Please select an issue type");
	       return false;
	   }

	   // Check priority
	   if (priorityCombo.getSelectedItem() == null) {
	       showError("Please select a priority level");
	       return false;
	   }

	   // Check status
	   if (statusCombo.getSelectedItem() == null) {
	       showError("Please select a status");
	       return false;
	   }

	   return true;  // All good!
	}

	// Para sa error messages
	private void showError(String message) {
	   JOptionPane.showMessageDialog(this,
	           message,
	           "Validation Error",
	           JOptionPane.ERROR_MESSAGE);
	}

	// Para i-populate yung form fields kung mag-eedit ng issue
	private void populateFormFields(Issue issue) throws SQLException {
	   // Set computer
	   for (int i = 0; i < computerCombo.getItemCount(); i++) {
	       Computer comp = computerCombo.getItemAt(i);
	       if (comp.getComputerId() == issue.getComputerId()) {
	           computerCombo.setSelectedIndex(i);
	           break;
	       }
	   }

	   // Set technician
	   for (int i = 0; i < assignedToCombo.getItemCount(); i++) {
	       User tech = assignedToCombo.getItemAt(i);
	       if (tech.getUserId() == issue.getAssignedTo()) {
	           assignedToCombo.setSelectedIndex(i);
	           break;
	       }
	   }

	   // Set yung ibang fields
	   issueTypeCombo.setSelectedItem(issue.getIssueType());
	   descriptionArea.setText(issue.getDescription());
	   priorityCombo.setSelectedItem(issue.getPriority());
	   statusCombo.setSelectedItem(issue.getStatus());
	   resolutionNotesArea.setText(issue.getResolutionNotes());
	}

	// Para i-format yung dates natin
	private String formatDate(Date date) {
	   if (date == null) return "N/A";
	   return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(date);
	}

	// Para sa table selection listener pre - pang-enable/disable ng buttons
	private void setupTableSelectionListener() {
	   issueTable.getSelectionModel().addListSelectionListener(e -> {
	       if (!e.getValueIsAdjusting()) {
	           int selectedRow = issueTable.getSelectedRow();
	           editButton.setEnabled(selectedRow >= 0);  // Enable lang kung may selected
	           deleteButton.setEnabled(selectedRow >= 0);
	       }
	   });
	}

	// Override ng addNotify para sa initialization
	@Override
	public void addNotify() {
	   super.addNotify();
	   setupTableSelectionListener();

	   // I-disable muna yung buttons hanggat walang selected
	   editButton.setEnabled(false);
	   deleteButton.setEnabled(false);
	}
}