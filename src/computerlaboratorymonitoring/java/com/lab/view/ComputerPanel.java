package computerlaboratorymonitoring.java.com.lab.view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Date;
import computerlaboratorymonitoring.java.com.lab.model.Computer;
import computerlaboratorymonitoring.java.com.lab.model.Laboratory;
import computerlaboratorymonitoring.java.com.lab.dao.ComputerDAO;
import computerlaboratorymonitoring.java.com.lab.dao.LaboratoryDAO;

public class ComputerPanel extends JPanel {

	// Pare required to ng Java for serialization, wag mo na i-edit
	private static final long serialVersionUID = 3524340816823180256L;

	// Main components ng panel natin pre
	private JTable table;                           // Dito ilalagay yung list ng computers
	private DefaultTableModel tableModel;           // Para sa data handling ng table
	private ComputerDAO computerDAO;                // Database operations para sa computers
	private LaboratoryDAO laboratoryDAO;            // Kailangan din natin lab info eh

	// Eto yung mga fields sa form pre
	private JComboBox<Laboratory> labComboBox;      // Dropdown para sa lab assignment
	private JTextField hostnameField;               // Para sa computer name
	private JTextField ipAddressField;              // Yung IP address pre
	private JTextField macAddressField;             // MAC address din needed
	private JTextArea specificationsArea;           // Specs ng PC (RAM, CPU, etc.)
	private JComboBox<String> statusComboBox;       // Working, Maintenance, etc.

	// Buttons natin boss
	private JButton addButton;                      // Add new computer
	private JButton editButton;                     // Edit existing
	private JButton deleteButton;                   // Delete computer entry

	// Kung may selected na computer sa table
	private Computer selectedComputer;              // Track kung ano yung currently selected

	// Constructor pre - dito nagsisimula lahat
	public ComputerPanel() {
		computerDAO = new ComputerDAO();            // Init muna DAOs natin
		laboratoryDAO = new LaboratoryDAO();
		initComponents();                           // Setup ng UI
		loadComputers();                           // Load agad data para di empty
	}

	// Setup lahat ng UI components 
	private void initComponents() {
		setLayout(new BorderLayout());
		setBackground(Color.WHITE);                // Clean look muna tayo pre

		// Header section na may title
		JPanel headerPanel = createHeaderPanel();
		add(headerPanel, BorderLayout.NORTH);

		// Main content div natin
		JPanel contentPanel = new JPanel(new BorderLayout(10, 10));  // May spacing para di magdikit
		contentPanel.setBackground(Color.WHITE);
		contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));  // Padding sa edges

		// Form panel sa taas pre
		JPanel formPanel = createFormPanel();
		contentPanel.add(formPanel, BorderLayout.NORTH);

		// Table sa baba ng form
		JPanel tablePanel = createTablePanel();
		contentPanel.add(tablePanel, BorderLayout.CENTER);

		add(contentPanel, BorderLayout.CENTER);
	}

	// Gawa ng header panel pre
	private JPanel createHeaderPanel() {
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(new Color(44, 62, 80));
		headerPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 229, 229)),  // Line sa bottom lang
				BorderFactory.createEmptyBorder(20, 20, 20, 20)  // Para may space
				));

		// Malaking title pre
		JLabel titleLabel = new JLabel("Computer Management");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
		titleLabel.setForeground(Color.WHITE);
		headerPanel.add(titleLabel, BorderLayout.WEST);

		// Refresh button sa right side
		JButton refreshButton = new JButton("Refresh");
		refreshButton.addActionListener(e -> loadComputers());  // Para ma-refresh yung table
		headerPanel.add(refreshButton, BorderLayout.EAST);

		return headerPanel;
	}

	// Para sa form panel ng computer details
	private JPanel createFormPanel() {
		// Main container ng form
		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setBackground(Color.WHITE);
		// Border + padding para maganda tignan
		formPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(15, 15, 15, 15)
				));

		// Setup GridBag constraints pre
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);  // Spacing between components
		gbc.fill = GridBagConstraints.HORIZONTAL;

		// Laboratory dropdown boss
		gbc.gridx = 0; gbc.gridy = 0;
		gbc.weightx = 0.0;
		formPanel.add(new JLabel("Laboratory:"), gbc);

		gbc.gridx = 1; gbc.gridy = 0;
		gbc.weightx = 1.0;
		gbc.gridwidth = 3;  // Span 3 columns para malaki
		labComboBox = new JComboBox<>();
		loadLaboratories();  // Load agad yung labs data
		formPanel.add(labComboBox, gbc);

		// Hostname field pre
		gbc.gridx = 0; gbc.gridy = 1;
		gbc.weightx = 0.0;
		gbc.gridwidth = 1;
		formPanel.add(new JLabel("Hostname:"), gbc);

		gbc.gridx = 1; gbc.gridy = 1;
		gbc.weightx = 1.0;
		gbc.gridwidth = 3;
		hostnameField = new JTextField(20);
		formPanel.add(hostnameField, gbc);

		// Status dropdown 
		gbc.gridx = 0; gbc.gridy = 2;
		gbc.weightx = 0.0;
		gbc.gridwidth = 1;
		formPanel.add(new JLabel("Status:"), gbc);

		gbc.gridx = 1; gbc.gridy = 2;
		gbc.weightx = 1.0;
		gbc.gridwidth = 3;
		statusComboBox = new JComboBox<>(new String[]{"Working", "Under Maintenance", "Out of Order"});
		formPanel.add(statusComboBox, gbc);

		// Specifications text area
		gbc.gridx = 0; gbc.gridy = 3;
		gbc.weightx = 0.0;
		gbc.gridwidth = 1;
		formPanel.add(new JLabel("Specifications:"), gbc);

		gbc.gridx = 1; gbc.gridy = 3;
		gbc.weightx = 1.0;
		gbc.gridwidth = 3;
		specificationsArea = new JTextArea(2, 20);
		specificationsArea.setLineWrap(true);  // Para automatic mag-wrap yung text
		specificationsArea.setWrapStyleWord(true);
		JScrollPane specScrollPane = new JScrollPane(specificationsArea);
		formPanel.add(specScrollPane, gbc);

		// IP Address field
		gbc.gridx = 0; gbc.gridy = 4;
		gbc.weightx = 0.0;
		gbc.gridwidth = 1;
		formPanel.add(new JLabel("IP Address:"), gbc);

		gbc.gridx = 1; gbc.gridy = 4;
		gbc.weightx = 1.0;
		ipAddressField = new JTextField(15);
		formPanel.add(ipAddressField, gbc);

		// MAC Address field - katabi lang ng IP
		gbc.gridx = 2; gbc.gridy = 4;
		gbc.weightx = 0.0;
		formPanel.add(new JLabel("MAC Address:"), gbc);

		gbc.gridx = 3; gbc.gridy = 4;
		gbc.weightx = 1.0;
		macAddressField = new JTextField(15);
		formPanel.add(macAddressField, gbc);

		// Buttons sa bottom
		gbc.gridx = 0; gbc.gridy = 5;
		gbc.gridwidth = 4;
		JPanel buttonPanel = createButtonPanel();
		formPanel.add(buttonPanel, gbc);

		// Dagdag padding sa edges para di masikip tignan
		formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		return formPanel;
	}

	// Para sa action buttons ng form
	private JPanel createButtonPanel() {
		// Container ng buttons, nasa right side lahat
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		buttonPanel.setBackground(Color.WHITE);

		// Init ng buttons pre
		addButton = new JButton("Add Computer");
		editButton = new JButton("Update");
		deleteButton = new JButton("Delete");
		JButton clearButton = new JButton("Clear");

		// Colors para alam agad function
		styleButton(addButton, new Color(52, 152, 219));    // Blue para sa add
		styleButton(editButton, new Color(46, 204, 113));   // Green para sa update
		styleButton(deleteButton, new Color(231, 76, 60));  // Red syempre sa delete
		styleButton(clearButton, new Color(149, 165, 166)); // Gray lang sa clear

		// Click handlers pre
		addButton.addActionListener(e -> handleAddComputer());
		editButton.addActionListener(e -> handleUpdateComputer());
		deleteButton.addActionListener(e -> handleDeleteComputer());
		clearButton.addActionListener(e -> clearForm());

		// Di pa pwedeng mag-edit/delete hanggat walang selected
		editButton.setEnabled(false);
		deleteButton.setEnabled(false);

		// Add sa container
		buttonPanel.add(addButton);
		buttonPanel.add(editButton);
		buttonPanel.add(deleteButton);
		buttonPanel.add(clearButton);

		return buttonPanel;
	}

	// Pre-defined button style para consistent yung look ng lahat ng buttons natin
	// Parameters: 
	// - button: yung JButton na isu-style natin
	// - color: kung anong background color gusto mo
	private void styleButton(JButton button, Color color) {
		button.setPreferredSize(new Dimension(120, 35));
		button.setBackground(color);
		button.setForeground(Color.WHITE);      // Para kitang-kita yung text
		button.setFocusPainted(false);          // Wag na i-highlight pag na-click
		button.setBorderPainted(false);         // Flat design without border para modern tingnan
		button.setFont(new Font("Arial", Font.BOLD, 12));  // Bold para emphasis
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));  // Para may hover effect
	}

	private JPanel createTablePanel() {
		// Main container ng table natin pre
		JPanel tablePanel = new JPanel(new BorderLayout());
		tablePanel.setBackground(Color.WHITE);

		// Eto yung columns ng table pare, follow tayo sa specs
		String[] columns = {"ID", "Laboratory", "Hostname", "IP Address", "MAC Address", "Status", "Specifications"};

		// Custom table model para di ma-edit yung cells accidentally
		tableModel = new DefaultTableModel(columns, 0) {
			private static final long serialVersionUID = 9131208746632139478L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		// Setup ng main table
		table = new JTable(tableModel);
		// Single selection lang para iwas aksidente pag may delete operations
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		// Lock na natin columns para di ma-drag accidentally
		table.getTableHeader().setReorderingAllowed(false);
		table.setRowHeight(35); // Increased row height to match image
		// Horizontal scroll enabled para makita lahat ng data kahit mahaba
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		// Para mas readable yung table:
		// - may light grid lines
		// - alternating colors ng rows (zebra stripes)
		table.setShowGrid(true);
		table.setGridColor(new Color(229, 229, 229));

		JTableHeader header = table.getTableHeader();
		header.setBackground(new Color(51, 122, 183)); // Match the blue in image
		header.setForeground(Color.WHITE);
		header.setFont(new Font("Arial", Font.BOLD, 12));
		header.setPreferredSize(new Dimension(header.getWidth(), 35));

		// Custom header renderer for better formatting
		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 3271462544269986274L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value,
						isSelected, hasFocus, row, column);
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
		for (int i = 0; i < table.getColumnCount(); i++) {
			table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}
		table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 3271462544269986274L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value,
						isSelected, hasFocus, row, column);

				// Alternate row colors para madali basahin
				if (!isSelected) {
					c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 249, 249));
				}
				setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(229, 229, 229)),
						BorderFactory.createEmptyBorder(2, 5, 2, 5)
						));
				if (column == 0) {
					setHorizontalAlignment(JLabel.CENTER);
				} else {
					setHorizontalAlignment(JLabel.LEFT);
				}
				return c;
			}
		});

		// Add listener para sa row selection events
		// Tapos na sa UI setup, dagdag nalang ng functionality
		table.getSelectionModel().addListSelectionListener(e -> handleTableSelection());
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBackground(Color.WHITE);
		scrollPane.getViewport().setBackground(Color.WHITE);
		scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 229, 229)));
		tablePanel.add(scrollPane, BorderLayout.CENTER);
		return tablePanel;
	}

	// Load lahat ng labs sa dropdown
	// Useful pag add/edit ng computer records
	private void loadLaboratories() {
		labComboBox.removeAllItems();  // Clear muna para walang duplicates
		List<Laboratory> laboratories = laboratoryDAO.getAll();
		for (Laboratory lab : laboratories) {
			labComboBox.addItem(lab);
		}
	}

	// Populate yung table ng computers
	// Gets data from DB tapos display sa UI
	private void loadComputers() {
		loadLaboratories();
		tableModel.setRowCount(0);  // Reset muna table para fresh data
		List<Computer> computers = computerDAO.getAll();

		// Loop through computers tapos add sa table
		// Need i-fetch din yung lab details para sa lab name
		for (Computer computer : computers) {
			Laboratory lab = laboratoryDAO.getById(computer.getLabId());
			Object[] row = {
					computer.getComputerId(),
					lab != null ? lab.getLabName() : "Unknown",  // Fallback sa Unknown kung walang lab
							computer.getHostname(),
							computer.getIpAddress(),
							computer.getMacAddress(),
							computer.getStatus(),
							computer.getSpecifications()
			};
			tableModel.addRow(row);
		}
	}

	// Tawag to kapag may ni-click na row sa table
	// Auto-fill ng details sa form para ready na for viewing/editing
	private void handleTableSelection() {
		int selectedRow = table.getSelectedRow();
		if (selectedRow >= 0) {  // Check muna if may selected talaga
			selectedComputer = new Computer();
			selectedComputer.setComputerId((Integer) table.getValueAt(selectedRow, 0));

			// I-match yung lab sa dropdown based sa name
			// Para ma-highlight yung correct lab
			String labName = (String) table.getValueAt(selectedRow, 1);
			for (int i = 0; i < labComboBox.getItemCount(); i++) {
				Laboratory lab = (Laboratory) labComboBox.getItemAt(i);
				if (lab.getLabName().equals(labName)) {
					labComboBox.setSelectedIndex(i);
					break;
				}
			}

			// Fill up lahat ng fields based sa selected row
			// Para ready na for editing kung need
			hostnameField.setText((String) table.getValueAt(selectedRow, 2));
			ipAddressField.setText((String) table.getValueAt(selectedRow, 3));
			macAddressField.setText((String) table.getValueAt(selectedRow, 4));
			statusComboBox.setSelectedItem(table.getValueAt(selectedRow, 5));
			specificationsArea.setText((String) table.getValueAt(selectedRow, 6));

			// Update button states
			// Pag may selected, pwede na mag-edit/delete pero di pwede mag-add
			editButton.setEnabled(true);
			deleteButton.setEnabled(true);
			addButton.setEnabled(false);
		}
	}

	// Function para mag-add ng new computer record
	// Called pag pinindot yung Add button
	private void handleAddComputer() {
		// Check muna kung valid lahat ng fields
		if (validateForm()) {
			Computer computer = new Computer();
			// Get selected lab from dropdown
			Laboratory selectedLab = (Laboratory) labComboBox.getSelectedItem();

			// Set values from form fields
			// Lahat ng details ilalagay sa computer object
			computer.setLabId(selectedLab.getLabId());
			computer.setHostname(hostnameField.getText());
			computer.setIpAddress(ipAddressField.getText());
			computer.setMacAddress(macAddressField.getText());
			computer.setSpecifications(specificationsArea.getText());
			computer.setStatus((String) statusComboBox.getSelectedItem());

			// Save sa DB tapos refresh table
			computerDAO.insert(computer);
			loadComputers();
			clearForm();
			JOptionPane.showMessageDialog(this, "Computer added successfully!");
		}
	}

	// Update existing computer record
	// Triggered pag clinick yung Update/Save button
	private void handleUpdateComputer() {
		// Double check kung may selected computer at valid ang form
		if (selectedComputer != null && validateForm()) {
			// Update values from form fields
			Laboratory selectedLab = (Laboratory) labComboBox.getSelectedItem();
			selectedComputer.setLabId(selectedLab.getLabId());
			selectedComputer.setHostname(hostnameField.getText());
			selectedComputer.setIpAddress(ipAddressField.getText());
			selectedComputer.setMacAddress(macAddressField.getText());
			selectedComputer.setSpecifications(specificationsArea.getText());
			selectedComputer.setStatus((String) statusComboBox.getSelectedItem());

			// Update record sa DB tapos refresh display
			computerDAO.update(selectedComputer);
			loadComputers();
			clearForm();
			JOptionPane.showMessageDialog(this, "Computer updated successfully!");
		}
	}

	// Delete computer record
	// May confirmation muna bago mag-delete para iwas accidents
	private void handleDeleteComputer() {
		if (selectedComputer != null) {
			// Show confirmation dialog muna
			// Baka na-misclick lang yung delete
			int confirm = JOptionPane.showConfirmDialog(
					this,
					"Are you sure you want to delete this computer?",
					"Confirm Delete",
					JOptionPane.YES_NO_OPTION
					);

			// Proceed lang kung nag-Yes si user
			if (confirm == JOptionPane.YES_OPTION) {
				computerDAO.delete(selectedComputer.getComputerId());
				loadComputers();
				clearForm();
				JOptionPane.showMessageDialog(this, "Computer deleted successfully!");
			}
		}
	}

	// Check kung kumpleto at valid lahat ng required fields
	// Returns false + show error message kung may kulang
	private boolean validateForm() {
		// Laboratory required kasi need malaman kung nasaan yung PC
		if (labComboBox.getSelectedItem() == null) {
			JOptionPane.showMessageDialog(this, "Please select a laboratory!");
			return false;
		}

		// Required din yung hostname para ma-identify yung PC
		if (hostnameField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Hostname is required!");
			return false;
		}

		// IP address crucial din para sa network management
		if (ipAddressField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "IP Address is required!");
			return false;
		}

		// MAC address needed para uniquely ma-identify yung hardware
		if (macAddressField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "MAC Address is required!");
			return false;
		}

		return true;  // Ok na lahat ng required fields
	}

	// Reset lahat ng fields sa form
	// Para ready ulit for new entry or after mag-save
	private void clearForm() {
		// Reset dropdown selections
		labComboBox.setSelectedIndex(0);
		statusComboBox.setSelectedIndex(0);

		// Clear text fields
		hostnameField.setText("");
		ipAddressField.setText("");
		macAddressField.setText("");
		specificationsArea.setText("");

		// Reset selection tracking
		selectedComputer = null;
		table.clearSelection();

		// Reset button states
		// Pag fresh form, add lang dapat enabled
		editButton.setEnabled(false);
		deleteButton.setEnabled(false);
		addButton.setEnabled(true);
	}
}