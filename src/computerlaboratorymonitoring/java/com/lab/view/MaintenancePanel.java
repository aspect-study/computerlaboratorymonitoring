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
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

import computerlaboratorymonitoring.java.com.lab.dao.MaintenanceRecordDAO;
import computerlaboratorymonitoring.java.com.lab.dao.ComputerDAO;
import computerlaboratorymonitoring.java.com.lab.dao.UserDAO;
import computerlaboratorymonitoring.java.com.lab.model.MaintenanceRecord;
import computerlaboratorymonitoring.java.com.lab.model.Computer;
import computerlaboratorymonitoring.java.com.lab.model.User;

public class MaintenancePanel extends JPanel {

	private static final long serialVersionUID = 1L;

	// Main components ng UI natin
	private JTable table;
	private DefaultTableModel tableModel;
	private MaintenanceRecordDAO maintenanceDAO;
	private ComputerDAO computerDAO;
	private UserDAO userDAO;

	// Form components
	private JComboBox<Computer> computerComboBox;
	private JComboBox<User> technicianComboBox;
	private JComboBox<String> maintenanceTypeComboBox;
	private JComboBox<String> statusComboBox;
	private JTextArea descriptionArea;
	private JTextField maintenanceDateField;
	private JTextField costField;

	// Buttons para sa CRUD operations
	private JButton addButton;
	private JButton editButton;
	private JButton deleteButton;
	private MaintenanceRecord selectedRecord;

	public MaintenancePanel() {
		maintenanceDAO = new MaintenanceRecordDAO();
		computerDAO = new ComputerDAO();
		userDAO = new UserDAO();
		initComponents();
		loadMaintenanceRecords();
	}

	private void initComponents() {
		setLayout(new BorderLayout());
		setBackground(Color.WHITE);

		// Header section
		JPanel headerPanel = createHeaderPanel();
		add(headerPanel, BorderLayout.NORTH);

		// Main content panel
		JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
		contentPanel.setBackground(Color.WHITE);
		contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		// Form panel
		JPanel formPanel = createFormPanel();
		contentPanel.add(formPanel, BorderLayout.NORTH);

		// Table panel
		JPanel tablePanel = createTablePanel();
		contentPanel.add(tablePanel, BorderLayout.CENTER);

		add(contentPanel, BorderLayout.CENTER);
		loadComboBoxData();
		setupComboBoxRenderers();
	}

	private JPanel createHeaderPanel() {
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(new Color(44, 62, 80));
		headerPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(20, 20, 20, 20)
				));

		JLabel titleLabel = new JLabel("Maintenance Records");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
		titleLabel.setForeground(Color.WHITE);
		headerPanel.add(titleLabel, BorderLayout.WEST);

		JButton refreshButton = new JButton("Refresh");
		refreshButton.addActionListener(e -> loadMaintenanceRecords());
		headerPanel.add(refreshButton, BorderLayout.EAST);

		return headerPanel;
	}

	private JPanel createFormPanel() {
		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setBackground(Color.WHITE);
		formPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(15, 15, 15, 15)
				));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		// First row
		gbc.gridx = 0; gbc.gridy = 0;
		formPanel.add(new JLabel("Computer:"), gbc);
		gbc.gridx = 1;
		computerComboBox = new JComboBox<>();
		computerComboBox.setPreferredSize(new Dimension(300, 25));
		formPanel.add(computerComboBox, gbc);

		gbc.gridx = 2;
		formPanel.add(new JLabel("Technician:"), gbc);
		gbc.gridx = 3;
		technicianComboBox = new JComboBox<>();
		technicianComboBox.setPreferredSize(new Dimension(200, 25));
		formPanel.add(technicianComboBox, gbc);

		// Second row
		gbc.gridx = 0; gbc.gridy = 1;
		formPanel.add(new JLabel("Maintenance Type:"), gbc);
		gbc.gridx = 1;
		maintenanceTypeComboBox = new JComboBox<>(new String[]{"Preventive", "Corrective"});
		formPanel.add(maintenanceTypeComboBox, gbc);

		gbc.gridx = 2;
		formPanel.add(new JLabel("Status:"), gbc);
		gbc.gridx = 3;
		statusComboBox = new JComboBox<>(new String[]{"Pending", "In Progress", "Completed", "Cancelled"});
		formPanel.add(statusComboBox, gbc);

		// Third row
		gbc.gridx = 0; gbc.gridy = 2;
		formPanel.add(new JLabel("Maintenance Date:"), gbc);
		gbc.gridx = 1;
		maintenanceDateField = new JTextField();
		formPanel.add(maintenanceDateField, gbc);

		gbc.gridx = 2;
		formPanel.add(new JLabel("Cost:"), gbc);
		gbc.gridx = 3;
		costField = new JTextField();
		formPanel.add(costField, gbc);

		// Fourth row - Description
		gbc.gridx = 0; gbc.gridy = 3;
		formPanel.add(new JLabel("Description:"), gbc);
		gbc.gridx = 1; gbc.gridwidth = 3;
		descriptionArea = new JTextArea(3, 20);
		descriptionArea.setLineWrap(true);
		descriptionArea.setWrapStyleWord(true);
		JScrollPane descScrollPane = new JScrollPane(descriptionArea);
		formPanel.add(descScrollPane, gbc);

		// Buttons panel
		gbc.gridx = 0; gbc.gridy = 4;
		gbc.gridwidth = 4;
		JPanel buttonPanel = createButtonPanel();
		formPanel.add(buttonPanel, gbc);

		return formPanel;
	}

	private JPanel createButtonPanel() {
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		buttonPanel.setBackground(Color.WHITE);

		// Init ng buttons natin
		addButton = new JButton("Add Record");
		editButton = new JButton("Update");
		deleteButton = new JButton("Delete");
		JButton clearButton = new JButton("Clear");

		// Para maganda tignan yung buttons natin pre
		styleButton(addButton, new Color(52, 152, 219));     // Blue
		styleButton(editButton, new Color(46, 204, 113));    // Green
		styleButton(deleteButton, new Color(231, 76, 60));   // Red
		styleButton(clearButton, new Color(149, 165, 166));  // Gray

		// Add ng mga listeners
		addButton.addActionListener(e -> handleAddRecord());
		editButton.addActionListener(e -> handleUpdateRecord());
		deleteButton.addActionListener(e -> handleDeleteRecord());
		clearButton.addActionListener(e -> clearForm());

		// Di muna pwede mag-edit/delete hanggat walang selected
		editButton.setEnabled(false);
		deleteButton.setEnabled(false);

		buttonPanel.add(addButton);
		buttonPanel.add(editButton);
		buttonPanel.add(deleteButton);
		buttonPanel.add(clearButton);

		return buttonPanel;
	}

	private void styleButton(JButton button, Color color) {
		button.setPreferredSize(new Dimension(120, 35));
		button.setBackground(color);
		button.setForeground(Color.WHITE);
		button.setFocusPainted(false);
		button.setBorderPainted(false);
		button.setFont(new Font("Arial", Font.BOLD, 12));
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));
	}

	private JPanel createTablePanel() {
		JPanel tablePanel = new JPanel(new BorderLayout());
		tablePanel.setBackground(Color.WHITE);

		String[] columns = {"ID", "Computer", "Technician", "Type", "Description", 
				"Date", "Cost", "Status", "Created At"};
		tableModel = new DefaultTableModel(columns, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		table = new JTable(tableModel);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.getTableHeader().setReorderingAllowed(false);
		table.setRowHeight(35); 
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		table.setShowGrid(true);
		table.setGridColor(new Color(229, 229, 229));

		JTableHeader header = table.getTableHeader();
		header.setBackground(new Color(51, 122, 183)); // Match the blue in image
		header.setForeground(Color.WHITE);
		header.setFont(new Font("Arial", Font.BOLD, 12));
		header.setPreferredSize(new Dimension(header.getWidth(), 35));

		// Custom header renderer for better formatting
		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {

			private static final long serialVersionUID = 3752318749315890967L;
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
				// Add tooltips for column headers
				//setToolTipText(getColumnTooltip(value.toString()));
				return c;
			}
		};

		// Apply header renderer to all columns
		for (int i = 0; i < table.getColumnCount(); i++) {
			table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}

		table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value,
						isSelected, hasFocus, row, column);
				if (!isSelected) {
					c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 249, 249));
				}
				
				setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(229, 229, 229)),
						BorderFactory.createEmptyBorder(2, 5, 2, 5)
						));

				if (column == 0 || column == 5 || column == 8) {
					setHorizontalAlignment(JLabel.CENTER);
				} else {
					setHorizontalAlignment(JLabel.LEFT);
				}

				return c;
			}
		});
		
		// Apply renderers and set column widths
	    for (int i = 0; i < table.getColumnCount(); i++) {
	    	TableColumn column = table.getColumnModel().getColumn(i);
	    	 // Apply the appropriate renderer
	        if (i == 4) { // Description
	            column.setPreferredWidth(250);
	        }
	    }

		// Selection listener
		table.getSelectionModel().addListSelectionListener(e -> handleTableSelection());

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBackground(Color.WHITE);
		scrollPane.getViewport().setBackground(Color.WHITE);
		scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 229, 229)));

		tablePanel.add(scrollPane, BorderLayout.CENTER);
		return tablePanel;
	}

	private void loadComboBoxData() {
		try {
			// Load computers
			List<Computer> computers = computerDAO.getAll();
			computerComboBox.setModel(new DefaultComboBoxModel<>(computers.toArray(new Computer[0])));

			// Load technicians (users with Lab Technician role)
			List<User> technicians = userDAO.getTechnicians();
			technicianComboBox.setModel(new DefaultComboBoxModel<>(technicians.toArray(new User[0])));
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this,
					"Error loading reference data: " + e.getMessage(),
					"Database Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void setupComboBoxRenderers() {
		computerComboBox.setRenderer(new ListCellRenderer<Computer>() {
			protected DefaultListCellRenderer defaultRenderer = new DefaultListCellRenderer();

			@Override
			public Component getListCellRendererComponent(JList<? extends Computer> list, 
					Computer value, int index, boolean isSelected, boolean cellHasFocus) {
				Component c = defaultRenderer.getListCellRendererComponent(
						list, value, index, isSelected, cellHasFocus);

				if (value != null) {
					((JLabel) c).setText(String.format("%s - %s [%s]", 
							value.getHostname(), 
							value.getIpAddress(), 
							value.getStatus()));
				}
				return c;
			}
		});

		technicianComboBox.setRenderer(new ListCellRenderer<User>() {
			protected DefaultListCellRenderer defaultRenderer = new DefaultListCellRenderer();

			@Override
			public Component getListCellRendererComponent(JList<? extends User> list, 
					User value, int index, boolean isSelected, boolean cellHasFocus) {
				Component c = defaultRenderer.getListCellRendererComponent(
						list, value, index, isSelected, cellHasFocus);

				if (value != null) {
					((JLabel) c).setText(String.format("%s (%s)", 
							value.getFullName(), 
							value.getUsername()));
				}
				return c;
			}
		});
	}

	private void loadMaintenanceRecords() {
		loadComboBoxData();
		tableModel.setRowCount(0);
		try {
			List<MaintenanceRecord> records = maintenanceDAO.getAll();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			SimpleDateFormat tsdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

			for (MaintenanceRecord record : records) {
				Object[] row = {
						record.getRecordId(),
						record.getComputer().getHostname(),
						record.getTechnician().getFullName(),
						record.getMaintenanceType(),
						record.getDescription(),
						sdf.format(record.getMaintenanceDate()),
						record.getCost(),
						record.getStatus(),
						tsdf.format(record.getCreatedAt())
				};
				tableModel.addRow(row);
			}
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this,
					"Error loading maintenance records: " + e.getMessage(),
					"Database Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleTableSelection() {
		int selectedRow = table.getSelectedRow();
		if (selectedRow >= 0) {
			try {
				int recordId = (Integer) table.getValueAt(selectedRow, 0);
				selectedRecord = maintenanceDAO.getById(recordId);

				// Populate form fields
				computerComboBox.setSelectedItem(selectedRecord.getComputer());
				technicianComboBox.setSelectedItem(selectedRecord.getTechnician());
				maintenanceTypeComboBox.setSelectedItem(selectedRecord.getMaintenanceType());
				statusComboBox.setSelectedItem(selectedRecord.getStatus());
				descriptionArea.setText(selectedRecord.getDescription());

				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				maintenanceDateField.setText(sdf.format(selectedRecord.getMaintenanceDate()));
				costField.setText(selectedRecord.getCost().toString());

				editButton.setEnabled(true);
				deleteButton.setEnabled(true);
				addButton.setEnabled(false);

			} catch (Exception e) {
				JOptionPane.showMessageDialog(this,
						"Error loading maintenance record details: " + e.getMessage(),
						"Database Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void handleAddRecord() {
		if (validateForm()) {
			try {
				MaintenanceRecord record = new MaintenanceRecord();
				populateRecordFromForm(record);

				maintenanceDAO.insert(record);
				loadMaintenanceRecords();
				clearForm();
				JOptionPane.showMessageDialog(this, "Maintenance record added successfully!");
			} catch (Exception e) {
				JOptionPane.showMessageDialog(this,
						"Error adding maintenance record: " + e.getMessage(),
						"Database Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void handleUpdateRecord() {
		if (selectedRecord != null && validateForm()) {
			try {
				populateRecordFromForm(selectedRecord);

				maintenanceDAO.update(selectedRecord);
				loadMaintenanceRecords();
				clearForm();
				JOptionPane.showMessageDialog(this, "Maintenance record updated successfully!");
			} catch (Exception e) {
				JOptionPane.showMessageDialog(this,
						"Error updating maintenance record: " + e.getMessage(),
						"Database Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void handleDeleteRecord() {
		if (selectedRecord != null) {
			int confirm = JOptionPane.showConfirmDialog(this,
					"Are you sure you want to delete this maintenance record?",
					"Confirm Delete",
					JOptionPane.YES_NO_OPTION);

			if (confirm == JOptionPane.YES_OPTION) {
				try {
					maintenanceDAO.delete(selectedRecord.getRecordId());
					loadMaintenanceRecords();
					clearForm();
					JOptionPane.showMessageDialog(this, "Maintenance record deleted successfully!");
				} catch (Exception e) {
					JOptionPane.showMessageDialog(this,
							"Error deleting maintenance record: " + e.getMessage(),
							"Database Error",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		}
	}

	private boolean validateForm() {
		if (computerComboBox.getSelectedItem() == null) {
			JOptionPane.showMessageDialog(this, "Please select a computer!");
			return false;
		}
		if (technicianComboBox.getSelectedItem() == null) {
			JOptionPane.showMessageDialog(this, "Please select a technician!");
			return false;
		}
		if (descriptionArea.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Description is required!");
			return false;
		}
		if (maintenanceDateField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Maintenance date is required!");
			return false;
		}
		if (costField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Cost is required!");
			return false;
		}

		// Validate date format
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			sdf.setLenient(false);
			sdf.parse(maintenanceDateField.getText().trim());
		} catch (ParseException e) {
			JOptionPane.showMessageDialog(this,
					"Invalid date format. Please use yyyy-MM-dd",
					"Validation Error",
					JOptionPane.ERROR_MESSAGE);
			return false;
		}

		// Validate cost is a number
		try {
			new BigDecimal(costField.getText().trim());
		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(this,
					"Invalid cost value. Please enter a valid number",
					"Validation Error",
					JOptionPane.ERROR_MESSAGE);
			return false;
		}

		return true;
	}

	private void populateRecordFromForm(MaintenanceRecord record) throws ParseException {
		Computer selectedComputer = (Computer) computerComboBox.getSelectedItem();
		User selectedTechnician = (User) technicianComboBox.getSelectedItem();

		record.setComputerId(selectedComputer.getComputerId());
		record.setTechnicianId(selectedTechnician.getUserId());
		record.setMaintenanceType((String) maintenanceTypeComboBox.getSelectedItem());
		record.setDescription(descriptionArea.getText().trim());

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date maintenanceDate = sdf.parse(maintenanceDateField.getText().trim());
		record.setMaintenanceDate(maintenanceDate);

		record.setCost(new BigDecimal(costField.getText().trim()));
		record.setStatus((String) statusComboBox.getSelectedItem());
	}

	private void clearForm() {
		computerComboBox.setSelectedIndex(0);
		technicianComboBox.setSelectedIndex(0);
		maintenanceTypeComboBox.setSelectedIndex(0);
		statusComboBox.setSelectedIndex(0);
		descriptionArea.setText("");
		maintenanceDateField.setText("");
		costField.setText("");

		selectedRecord = null;
		table.clearSelection();
		editButton.setEnabled(false);
		deleteButton.setEnabled(false);
		addButton.setEnabled(true);
	}
}