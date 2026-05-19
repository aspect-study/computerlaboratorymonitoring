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
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

import computerlaboratorymonitoring.java.com.lab.dao.LaboratoryDAO;
import computerlaboratorymonitoring.java.com.lab.model.Laboratory;

public class LaboratoryPanel extends JPanel {

	// Serial ID para sa serialization
	private static final long serialVersionUID = 725826090316595037L;

	// Main components ng Laboratory Management Panel
	private JTable table;
	private DefaultTableModel tableModel;
	private LaboratoryDAO laboratoryDAO;

	// Form fields para sa lab details
	private JTextField labNameField;
	private JTextField locationField;
	private JSpinner capacitySpinner;

	// Action buttons
	private JButton addButton;
	private JButton editButton;
	private JButton deleteButton;

	// Track kung anong lab currently selected
	private Laboratory selectedLaboratory;

	// Constructor - initialize everything we need
	public LaboratoryPanel() {
		laboratoryDAO = new LaboratoryDAO();  // Data access layer natin
		initComponents();  // Setup UI components
		loadLaboratories();  // Load initial data
	}

	// Setup lahat ng UI components at layout
	private void initComponents() {
		setLayout(new BorderLayout());
		setBackground(Color.WHITE);

		// Header section na may title at refresh button
		JPanel headerPanel = createHeaderPanel();
		add(headerPanel, BorderLayout.NORTH);

		// Main content area with padding
		JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
		contentPanel.setBackground(Color.WHITE);
		contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		// Form section para sa lab details
		JPanel formPanel = createFormPanel();
		contentPanel.add(formPanel, BorderLayout.NORTH);

		// Table section para sa list ng labs
		JPanel tablePanel = createTablePanel();
		contentPanel.add(tablePanel, BorderLayout.CENTER);

		add(contentPanel, BorderLayout.CENTER);
	}

	// Create header section with title and refresh button
	private JPanel createHeaderPanel() {
		// Setup header container
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(new Color(44, 62, 80));

		// Add border with line separator sa bottom
		headerPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(20, 20, 20, 20)
				));

		// Title text
		JLabel titleLabel = new JLabel("Laboratory Management");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
		titleLabel.setForeground(Color.WHITE);
		headerPanel.add(titleLabel, BorderLayout.WEST);

		// Refresh button sa right side
		// Para ma-reload yung data kung may changes
		JButton refreshButton = new JButton("Refresh");
		refreshButton.addActionListener(e -> loadLaboratories());
		headerPanel.add(refreshButton, BorderLayout.EAST);

		return headerPanel;
	}

	// Create form panel para sa lab details input
	private JPanel createFormPanel() {
		// Main container ng form
		// Grid layout para aligned lahat ng fields
		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setBackground(Color.WHITE);

		// Light border + padding para maganda tingnan
		formPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(15, 15, 15, 15)
				));

		// Setup GridBagConstraints para sa layout
		// Para maayos positioning ng components
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);  // Spacing between components
		gbc.fill = GridBagConstraints.HORIZONTAL;

		// Laboratory Name field
		// Usually ito una nila hinahanap eh
		gbc.gridx = 0; gbc.gridy = 0;
		formPanel.add(new JLabel("Laboratory Name:"), gbc);

		gbc.gridx = 1; gbc.gridy = 0;
		gbc.weightx = 1.0;  // Para mag-stretch horizontally
		labNameField = new JTextField(20);
		formPanel.add(labNameField, gbc);

		// Location field
		// Para alam kung nasaan yung lab
		gbc.gridx = 2; gbc.gridy = 0;
		gbc.weightx = 0.0;  // Reset weight
		formPanel.add(new JLabel("Location:"), gbc);

		gbc.gridx = 3; gbc.gridy = 0;
		gbc.weightx = 1.0;
		locationField = new JTextField(20);
		formPanel.add(locationField, gbc);

		// Capacity field using spinner
		// Para di manually type-in yung number
		gbc.gridx = 4; gbc.gridy = 0;
		gbc.weightx = 0.0;
		formPanel.add(new JLabel("Capacity:"), gbc);

		gbc.gridx = 5; gbc.gridy = 0;
		// Min 1, max 100 PCs per lab
		capacitySpinner = new JSpinner(new SpinnerNumberModel(20, 1, 100, 1));
		formPanel.add(capacitySpinner, gbc);

		// Add, Edit, Delete buttons sa ilalim
		gbc.gridx = 0; gbc.gridy = 1;
		gbc.gridwidth = 6;  // Span across all columns
		JPanel buttonPanel = createButtonPanel();
		formPanel.add(buttonPanel, gbc);

		return formPanel;
	}

	// Create panel para sa action buttons (Add, Update, Delete, Clear)
	private JPanel createButtonPanel() {
		// Center-aligned buttons with spacing
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
		buttonPanel.setBackground(Color.WHITE);

		// Initialize buttons
		addButton = new JButton("Add Lab");
		editButton = new JButton("Update");
		deleteButton = new JButton("Delete");
		JButton clearButton = new JButton("Clear");

		// Lagyan ng kulay yung buttons para mas madaling i-identify
		// Blue para sa Add, Green sa Update, Red sa Delete
		styleButton(addButton, new Color(52, 152, 219));     // Blue
		styleButton(editButton, new Color(46, 204, 113));    // Green 
		styleButton(deleteButton, new Color(231, 76, 60));   // Red
		styleButton(clearButton, new Color(149, 165, 166));  // Gray

		// Add click handlers
		addButton.addActionListener(e -> handleAddLaboratory());
		editButton.addActionListener(e -> handleUpdateLaboratory());
		deleteButton.addActionListener(e -> handleDeleteLaboratory());
		clearButton.addActionListener(e -> clearForm());

		// By default, Add lang dapat enabled
		// Edit/Delete need muna pumili ng row sa table
		editButton.setEnabled(false);
		deleteButton.setEnabled(false);

		// Add buttons sa panel
		buttonPanel.add(addButton);
		buttonPanel.add(editButton);
		buttonPanel.add(deleteButton);
		buttonPanel.add(clearButton);

		return buttonPanel;
	}

	// Common button styling para consistent look
	private void styleButton(JButton button, Color color) {
		button.setPreferredSize(new Dimension(120, 35));  // Fixed size
		button.setBackground(color);
		button.setForeground(Color.WHITE);  // White text
		button.setFocusPainted(false);      // Remove focus outline
		button.setBorderPainted(false);     // Flat design
		button.setFont(new Font("Arial", Font.BOLD, 12));
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));  // Hand cursor on hover
	}

	private JPanel createTablePanel() {
		JPanel tablePanel = new JPanel(new BorderLayout());
		tablePanel.setBackground(Color.WHITE);

		// Setup table columns to match the image
		String[] columns = {"Lab ID", "Laboratory Name", "Location", "Capacity"};
		tableModel = new DefaultTableModel(columns, 0) {
			private static final long serialVersionUID = -5181823575615394877L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		// Initialize table with proper settings
		table = new JTable(tableModel);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.getTableHeader().setReorderingAllowed(false);
		table.setRowHeight(35); // Increased row height to match image
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS); // Make columns fill width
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
	            setToolTipText(getColumnTooltip(value.toString()));
				return c;
			}
		};
		
		   // Apply header renderer to all columns
	    for (int i = 0; i < table.getColumnCount(); i++) {
	    	table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
	    }

		// Cell renderer for content
		DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
			
			private static final long serialVersionUID = 3631870601296576865L;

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

				// Center align Lab ID and Capacity columns
				if (column == 0 || column == 3) {
					setHorizontalAlignment(JLabel.CENTER);
				} else {
					setHorizontalAlignment(JLabel.LEFT);
				}

				return c;
			}
		};

		// Apply renderer to all columns and set column preferences
		for (int i = 0; i < table.getColumnCount(); i++) {
			TableColumn column = table.getColumnModel().getColumn(i);
			column.setCellRenderer(cellRenderer);

			// Set relative column widths to match image
			switch (i) {
			case 0: // Lab ID
				column.setPreferredWidth(80);
				column.setMinWidth(80);
				break;
			case 1: // Laboratory Name
				column.setPreferredWidth(200);
				column.setMinWidth(200);
				break;
			case 2: // Location
				column.setPreferredWidth(250);
				column.setMinWidth(250);
				break;
			case 3: // Capacity
				column.setPreferredWidth(100);
				column.setMinWidth(100);
				break;
			}
		}

		// Selection listener
		table.getSelectionModel().addListSelectionListener(e -> handleTableSelection());

		// Scroll pane with white background and subtle border
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBackground(Color.WHITE);
		scrollPane.getViewport().setBackground(Color.WHITE);
		scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 229, 229)));

		tablePanel.add(scrollPane, BorderLayout.CENTER);
		return tablePanel;
	}

	// Helper method for column tooltips
	private String getColumnTooltip(String columnName) {
		switch (columnName) {
		case "Lab ID": 
			return "Unique identifier for the laboratory";
		case "Laboratory Name": 
			return "Name of the computer laboratory";
		case "Location": 
			return "Physical location of the laboratory";
		case "Capacity": 
			return "Maximum number of computers that can be accommodated";
		default: 
			return columnName;
		}
	}

	// Load/refresh laboratories data sa table
	private void loadLaboratories() {
		tableModel.setRowCount(0);  // Clear muna current data
		List<Laboratory> laboratories = laboratoryDAO.getAll();

		// Add each lab sa table
		for (Laboratory lab : laboratories) {
			Object[] row = {
					lab.getLabId(),
					lab.getLabName(),
					lab.getLocation(),
					lab.getCapacity()
			};
			tableModel.addRow(row);
		}
	}

	// Handle table row selection
	// Para ma-populate yung form fields for viewing/editing
	private void handleTableSelection() {
		int selectedRow = table.getSelectedRow();
		if (selectedRow >= 0) {  // May selected row
			// Create new Laboratory object from selected row data
			selectedLaboratory = new Laboratory();
			selectedLaboratory.setLabId((Integer) table.getValueAt(selectedRow, 0));
			selectedLaboratory.setLabName((String) table.getValueAt(selectedRow, 1));
			selectedLaboratory.setLocation((String) table.getValueAt(selectedRow, 2));
			selectedLaboratory.setCapacity((Integer) table.getValueAt(selectedRow, 3));

			// Fill up form fields
			labNameField.setText(selectedLaboratory.getLabName());
			locationField.setText(selectedLaboratory.getLocation());
			capacitySpinner.setValue(selectedLaboratory.getCapacity());

			// Update button states
			// Enable edit/delete since may selected na
			editButton.setEnabled(true);
			deleteButton.setEnabled(true);
			addButton.setEnabled(false);
		}
	}

	// Add new laboratory record
	private void handleAddLaboratory() {
		// Validate muna bago mag-save
		if (validateForm()) {
			Laboratory lab = new Laboratory();
			// Get values from form fields
			lab.setLabName(labNameField.getText());
			lab.setLocation(locationField.getText());
			lab.setCapacity((Integer) capacitySpinner.getValue());

			// Save to DB tapos refresh display
			laboratoryDAO.insert(lab);
			loadLaboratories();
			clearForm();
			JOptionPane.showMessageDialog(this, "Laboratory added successfully!");
		}
	}

	// Update existing laboratory
	private void handleUpdateLaboratory() {
		// Check if may selected at valid ang form
		if (selectedLaboratory != null && validateForm()) {
			// Update values from form
			selectedLaboratory.setLabName(labNameField.getText());
			selectedLaboratory.setLocation(locationField.getText());
			selectedLaboratory.setCapacity((Integer) capacitySpinner.getValue());

			// Save changes sa DB
			laboratoryDAO.update(selectedLaboratory);
			loadLaboratories();
			clearForm();
			JOptionPane.showMessageDialog(this, "Laboratory updated successfully!");
		}
	}

	// Delete laboratory
	private void handleDeleteLaboratory() {
		if (selectedLaboratory != null) {
			// Ask confirmation muna
			// Baka accidental click lang
			int confirm = JOptionPane.showConfirmDialog(
					this,
					"Are you sure you want to delete this laboratory?",
					"Confirm Delete",
					JOptionPane.YES_NO_OPTION
					);

			if (confirm == JOptionPane.YES_OPTION) {
				// Delete from DB then refresh
				laboratoryDAO.delete(selectedLaboratory.getLabId());
				loadLaboratories();
				clearForm();
				JOptionPane.showMessageDialog(this, "Laboratory deleted successfully!");
			}
		}
	}

	// Validate form fields before saving
	private boolean validateForm() {
		// Check required fields
		if (labNameField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Laboratory name is required!");
			return false;
		}
		if (locationField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Location is required!");
			return false;
		}
		return true;  // All required fields filled
	}

	// Reset form to initial state
	private void clearForm() {
		// Clear all fields
		labNameField.setText("");
		locationField.setText("");
		capacitySpinner.setValue(20);  // Default value

		// Reset selection tracking
		selectedLaboratory = null;
		table.clearSelection();

		// Reset button states
		editButton.setEnabled(false);
		deleteButton.setEnabled(false);
		addButton.setEnabled(true);
	}
}
