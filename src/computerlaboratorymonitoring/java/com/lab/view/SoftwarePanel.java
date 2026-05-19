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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import computerlaboratorymonitoring.java.com.lab.dao.SoftwareInventoryDAO;
import computerlaboratorymonitoring.java.com.lab.model.SoftwareInventory;

public class SoftwarePanel extends JPanel {

	private static final long serialVersionUID = 1L;

	// Main components ng UI natin
	private JTable table;
	private DefaultTableModel tableModel;
	private SoftwareInventoryDAO softwareDAO;

	// Text fields para sa software details
	private JTextField softwareNameField;
	private JTextField versionField;
	private JTextField licenseKeyField;
	private JTextField licenseExpiryField;

	// Buttons para sa CRUD operations
	private JButton addButton;
	private JButton editButton;
	private JButton deleteButton;
	private SoftwareInventory selectedSoftware;

	// Constructor - dito nag-start lahat
	public SoftwarePanel() {
		softwareDAO = new SoftwareInventoryDAO();
		initComponents();
		loadSoftware();
	}

	// Setup ng main layout ng panel
	private void initComponents() {
		setLayout(new BorderLayout());
		setBackground(Color.WHITE);

		// Ayusin muna yung header pre
		JPanel headerPanel = createHeaderPanel();
		add(headerPanel, BorderLayout.NORTH);

		// Main panel natin - dito lahat ng content
		JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
		contentPanel.setBackground(Color.WHITE);
		contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		// Form panel para sa inputs
		JPanel formPanel = createFormPanel();
		contentPanel.add(formPanel, BorderLayout.NORTH);

		// Table panel para makita yung list ng software
		JPanel tablePanel = createTablePanel();
		contentPanel.add(tablePanel, BorderLayout.CENTER);

		add(contentPanel, BorderLayout.CENTER);
	}

	// Header section - para sa title at refresh button
	private JPanel createHeaderPanel() {
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(new Color(44, 62, 80));
		headerPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(20, 20, 20, 20)
				));

		// Title ng page natin boss
		JLabel titleLabel = new JLabel("Software Management");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
		titleLabel.setForeground(Color.WHITE);
		headerPanel.add(titleLabel, BorderLayout.WEST);

		// Para mag-reload ng data kung may changes
		JButton refreshButton = new JButton("Refresh");
		refreshButton.addActionListener(e -> loadSoftware());
		headerPanel.add(refreshButton, BorderLayout.EAST);

		return headerPanel;
	}

	// Form panel - lahat ng fields para sa software info nasa dito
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

		// Software Name saka Version fields
		gbc.gridx = 0; gbc.gridy = 0;
		formPanel.add(new JLabel("Software Name:"), gbc);

		gbc.gridx = 1;
		softwareNameField = new JTextField(20);
		formPanel.add(softwareNameField, gbc);

		gbc.gridx = 2;
		formPanel.add(new JLabel("Version:"), gbc);

		gbc.gridx = 3;
		versionField = new JTextField(20);
		formPanel.add(versionField, gbc);

		// License Key saka Expiry fields
		gbc.gridx = 0; gbc.gridy = 1;
		formPanel.add(new JLabel("License Key:"), gbc);

		gbc.gridx = 1;
		licenseKeyField = new JTextField(20);
		formPanel.add(licenseKeyField, gbc);

		gbc.gridx = 2;
		formPanel.add(new JLabel("License Expiry (yyyy-MM-dd):"), gbc);

		gbc.gridx = 3;
		licenseExpiryField = new JTextField(20);
		formPanel.add(licenseExpiryField, gbc);

		// Buttons panel sa baba
		gbc.gridx = 0; gbc.gridy = 2;
		gbc.gridwidth = 4;
		JPanel buttonPanel = createButtonPanel();
		formPanel.add(buttonPanel, gbc);

		return formPanel;
	}

	// Buttons panel - para sa CRUD operations
	private JPanel createButtonPanel() {
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		buttonPanel.setBackground(Color.WHITE);

		// Init ng buttons natin
		addButton = new JButton("Add Software");
		editButton = new JButton("Update");
		deleteButton = new JButton("Delete");
		JButton clearButton = new JButton("Clear");

		// Para maganda tignan yung buttons natin pre
		styleButton(addButton, new Color(52, 152, 219));      // Blue para sa add
		styleButton(editButton, new Color(46, 204, 113));     // Green para sa edit
		styleButton(deleteButton, new Color(231, 76, 60));    // Red para sa delete
		styleButton(clearButton, new Color(149, 165, 166));   // Gray para sa clear

		// Add ng mga listeners para may mangyari pag click
		addButton.addActionListener(e -> handleAddSoftware());
		editButton.addActionListener(e -> handleUpdateSoftware());
		deleteButton.addActionListener(e -> handleDeleteSoftware());
		clearButton.addActionListener(e -> clearForm());

		// Di muna pwede mag-edit/delete hanggat walang selected
		editButton.setEnabled(false);
		deleteButton.setEnabled(false);

		// Add lahat ng buttons sa panel
		buttonPanel.add(addButton);
		buttonPanel.add(editButton);
		buttonPanel.add(deleteButton);
		buttonPanel.add(clearButton);

		return buttonPanel;
	}

	// Para maganda tignan yung buttons - design stuff lang to
	private void styleButton(JButton button, Color color) {
		button.setPreferredSize(new Dimension(120, 35));
		button.setBackground(color);
		button.setForeground(Color.WHITE);
		button.setFocusPainted(false);
		button.setBorderPainted(false);
		button.setFont(new Font("Arial", Font.BOLD, 12));
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));
	}

	// Table panel - dito makikita yung list ng software
	private JPanel createTablePanel() {
		JPanel tablePanel = new JPanel(new BorderLayout());
		tablePanel.setBackground(Color.WHITE);

		// Columns ng table natin
		String[] columns = {"ID", "Software Name", "Version", "License Key", 
				"License Expiry", "Created At", "Updated At"};
		tableModel = new DefaultTableModel(columns, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		// Setup ng main table
		table = new JTable(tableModel);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.getTableHeader().setReorderingAllowed(false);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		table.setRowHeight(35); // Increased row height to match image;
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

		// Wrap sa ScrollPane para may scrollbar
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 229, 229)));

		tablePanel.add(scrollPane, BorderLayout.CENTER);
		// Para malaman kung may na-select na row
		table.getSelectionModel().addListSelectionListener(e -> handleTableSelection());
		return tablePanel;
	}

	// Load software from DB to table
	private void loadSoftware() {
		tableModel.setRowCount(0);
		try {
			List<SoftwareInventory> softwareList = softwareDAO.getAll();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			SimpleDateFormat tsdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

			for (SoftwareInventory software : softwareList) {
				Object[] row = {
						software.getSoftwareId(),
						software.getSoftwareName(),
						software.getVersion(),
						software.getLicenseKey(),
						sdf.format(software.getLicenseExpiry()),
						tsdf.format(software.getCreatedAt()),
						tsdf.format(software.getUpdatedAt())
				};
				tableModel.addRow(row);
			}
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, 
					"Error loading software: " + e.getMessage(),
					"Database Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}
	// Pag may na-select na row sa table
	private void handleTableSelection() {
		int selectedRow = table.getSelectedRow();
		if (selectedRow >= 0) {
			try {
				// Kunin muna yung software ID from table tapos i-fetch sa DB
				int softwareId = (Integer) table.getValueAt(selectedRow, 0);
				selectedSoftware = softwareDAO.getById(softwareId);

				// Populate lahat ng fields sa form
				softwareNameField.setText(selectedSoftware.getSoftwareName());
				versionField.setText(selectedSoftware.getVersion());
				licenseKeyField.setText(selectedSoftware.getLicenseKey());

				// Format yung date para sa display
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				licenseExpiryField.setText(sdf.format(selectedSoftware.getLicenseExpiry()));

				// Enable/disable buttons base sa selection
				editButton.setEnabled(true);
				deleteButton.setEnabled(true);
				addButton.setEnabled(false);

			} catch (Exception e) {
				JOptionPane.showMessageDialog(this,
						"Error loading software details: " + e.getMessage(),
						"Database Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Pag mag-add ng bagong software
	private void handleAddSoftware() {
		if (validateForm()) {  // Check muna kung kumpleto lahat
			try {
				// Create new software object tapos populate from form
				SoftwareInventory software = new SoftwareInventory();
				software.setSoftwareName(softwareNameField.getText().trim());
				software.setVersion(versionField.getText().trim());
				software.setLicenseKey(licenseKeyField.getText().trim());

				// Parse yung date from field
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				Date expiryDate = sdf.parse(licenseExpiryField.getText().trim());
				software.setLicenseExpiry(expiryDate);

				// Save sa DB tapos refresh table
				softwareDAO.insert(software);
				loadSoftware();
				clearForm();
				JOptionPane.showMessageDialog(this, "Software added successfully!");
			} catch (ParseException e) {
				JOptionPane.showMessageDialog(this,
						"Invalid date format. Please use yyyy-MM-dd",
						"Validation Error",
						JOptionPane.ERROR_MESSAGE);
			} catch (Exception e) {
				JOptionPane.showMessageDialog(this,
						"Error adding software: " + e.getMessage(),
						"Database Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Para sa pag-update ng existing software
	private void handleUpdateSoftware() {
		if (selectedSoftware != null && validateForm()) {
			try {
				// Update software details from form
				selectedSoftware.setSoftwareName(softwareNameField.getText().trim());
				selectedSoftware.setVersion(versionField.getText().trim());
				selectedSoftware.setLicenseKey(licenseKeyField.getText().trim());

				// Parse and update expiry date
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				Date expiryDate = sdf.parse(licenseExpiryField.getText().trim());
				selectedSoftware.setLicenseExpiry(expiryDate);

				// Save changes sa DB
				softwareDAO.update(selectedSoftware);
				loadSoftware();
				clearForm();
				JOptionPane.showMessageDialog(this, "Software updated successfully!");
			} catch (ParseException e) {
				JOptionPane.showMessageDialog(this,
						"Invalid date format. Please use yyyy-MM-dd",
						"Validation Error",
						JOptionPane.ERROR_MESSAGE);
			} catch (Exception e) {
				JOptionPane.showMessageDialog(this,
						"Error updating software: " + e.getMessage(),
						"Database Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Delete software function
	private void handleDeleteSoftware() {
		if (selectedSoftware != null) {
			// Double check muna kung sure na mag-delete
			int confirm = JOptionPane.showConfirmDialog(this,
					"Are you sure you want to delete this software?",
					"Confirm Delete",
					JOptionPane.YES_NO_OPTION);

			if (confirm == JOptionPane.YES_OPTION) {
				try {
					softwareDAO.delete(selectedSoftware.getSoftwareId());
					loadSoftware();
					clearForm();
					JOptionPane.showMessageDialog(this, "Software deleted successfully!");
				} catch (Exception e) {
					JOptionPane.showMessageDialog(this,
							"Error deleting software: " + e.getMessage(),
							"Database Error",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		}
	}

	// Para check kung kumpleto na yung form
	private boolean validateForm() {
		// Check required fields one by one
		if (softwareNameField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Software name is required!");
			return false;
		}
		if (versionField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Version is required!");
			return false;
		}
		if (licenseKeyField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "License key is required!");
			return false;
		}
		if (licenseExpiryField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "License expiry date is required!");
			return false;
		}

		// Validate date format
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			sdf.setLenient(false);
			sdf.parse(licenseExpiryField.getText().trim());
		} catch (ParseException e) {
			JOptionPane.showMessageDialog(this, 
					"Invalid date format. Please use yyyy-MM-dd",
					"Validation Error",
					JOptionPane.ERROR_MESSAGE);
			return false;
		}

		return true;
	}

	// Reset lahat ng fields sa form
	private void clearForm() {
		// Clear text fields
		softwareNameField.setText("");
		versionField.setText("");
		licenseKeyField.setText("");
		licenseExpiryField.setText("");

		// Reset selection at buttons
		selectedSoftware = null;
		table.clearSelection();
		editButton.setEnabled(false);
		deleteButton.setEnabled(false);
		addButton.setEnabled(true);
	}
}