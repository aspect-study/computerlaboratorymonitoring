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
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import computerlaboratorymonitoring.java.com.lab.dao.UserDAO;
import computerlaboratorymonitoring.java.com.lab.model.User;

public class UserPanel extends JPanel {

	// Pre-defined stuff para sa Java Swing
	private static final long serialVersionUID = 6250861140884929290L;

	// Main components ng UI natin
	private JTable table;
	private DefaultTableModel tableModel;
	private UserDAO userDAO;

	// Text fields para sa user details
	private JTextField usernameField;
	private JTextField fullNameField;
	private JTextField emailField;
	private JTextField contactField;
	private JPasswordField passwordField;
	private JComboBox<String> roleComboBox;

	// Buttons para sa CRUD operations
	private JButton addButton;
	private JButton editButton;
	private JButton deleteButton;
	private User selectedUser;

	// Constructor - dito nag-start lahat
	public UserPanel() {
		userDAO = new UserDAO();
		initComponents();
		loadUsers();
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

		// Table panel para makita yung list ng users
		JPanel tablePanel = createTablePanel();
		contentPanel.add(tablePanel, BorderLayout.CENTER);

		add(contentPanel, BorderLayout.CENTER);
	}

	// Header section - para sa title at refresh button
	private JPanel createHeaderPanel() {
		// Basic setup ng header
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(new Color(44, 62, 80));
		headerPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(20, 20, 20, 20)
				));

		// Title ng page natin boss
		JLabel titleLabel = new JLabel("User Management");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
		titleLabel.setForeground(Color.WHITE);
		headerPanel.add(titleLabel, BorderLayout.WEST);

		// Para mag-reload ng data kung may changes
		JButton refreshButton = new JButton("Refresh");
		refreshButton.addActionListener(e -> loadUsers());
		headerPanel.add(refreshButton, BorderLayout.EAST);

		return headerPanel;
	}

	// Form panel - lahat ng fields para sa user info nasa dito
	private JPanel createFormPanel() {
		// Setup ng form layout gamit GridBag - mas flexible kasi to pre
		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setBackground(Color.WHITE);
		formPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(15, 15, 15, 15)
				));

		// Para hindi magdikit-dikit yung components
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		// Username saka Full Name fields
		gbc.gridx = 0; gbc.gridy = 0;
		formPanel.add(new JLabel("Username:"), gbc);

		gbc.gridx = 1;
		usernameField = new JTextField(20);
		formPanel.add(usernameField, gbc);

		gbc.gridx = 2;
		formPanel.add(new JLabel("Full Name:"), gbc);

		gbc.gridx = 3;
		fullNameField = new JTextField(20);
		formPanel.add(fullNameField, gbc);

		// Role dropdown saka Password field naman
		gbc.gridx = 0; gbc.gridy = 1;
		formPanel.add(new JLabel("Role:"), gbc);

		gbc.gridx = 1;
		roleComboBox = new JComboBox<>(new String[]{"Admin", "Lab Technician", "Instructor", "Student"});
		formPanel.add(roleComboBox, gbc);

		gbc.gridx = 2;
		formPanel.add(new JLabel("Password:"), gbc);

		gbc.gridx = 3;
		passwordField = new JPasswordField(20);
		formPanel.add(passwordField, gbc);

		// Email saka Contact number fields
		gbc.gridx = 0; gbc.gridy = 2;
		formPanel.add(new JLabel("Email:"), gbc);

		gbc.gridx = 1;
		emailField = new JTextField(20);
		formPanel.add(emailField, gbc);

		gbc.gridx = 2;
		formPanel.add(new JLabel("Contact:"), gbc);

		gbc.gridx = 3;
		contactField = new JTextField(20);
		formPanel.add(contactField, gbc);

		// Buttons panel sa baba
		gbc.gridx = 0; gbc.gridy = 3;
		gbc.gridwidth = 4;
		JPanel buttonPanel = createButtonPanel();
		formPanel.add(buttonPanel, gbc);

		return formPanel;
	}

	// Buttons panel - para sa CRUD operations
	private JPanel createButtonPanel() {
		// Layout ng buttons - naka-right align para mas maganda tignan
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		buttonPanel.setBackground(Color.WHITE);

		// Init ng buttons natin
		addButton = new JButton("Add User");
		editButton = new JButton("Update");
		deleteButton = new JButton("Delete");
		JButton clearButton = new JButton("Clear");

		// Para maganda tignan yung buttons natin pre
		styleButton(addButton, new Color(52, 152, 219));      // Blue para sa add
		styleButton(editButton, new Color(46, 204, 113));     // Green para sa edit
		styleButton(deleteButton, new Color(231, 76, 60));    // Red para sa delete
		styleButton(clearButton, new Color(149, 165, 166));   // Gray para sa clear

		// Add ng mga listeners para may mangyari pag click
		addButton.addActionListener(e -> handleAddUser());
		editButton.addActionListener(e -> handleUpdateUser());
		deleteButton.addActionListener(e -> handleDeleteUser());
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
		button.setPreferredSize(new Dimension(120, 35));      // Size ng button
		button.setBackground(color);                          // Kulay ng background 
		button.setForeground(Color.WHITE);                    // White text palagi
		button.setFocusPainted(false);                        // Tanggalin yung focus border
		button.setBorderPainted(false);                       // No border din
		button.setFont(new Font("Arial", Font.BOLD, 12));     // Font style
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));     // Para mag-hand cursor pag hover
	}

	// Table panel - dito makikita yung list ng users
	private JPanel createTablePanel() {
		JPanel tablePanel = new JPanel(new BorderLayout());
		tablePanel.setBackground(Color.WHITE);

		// Columns ng table natin
		String[] columns = {"ID", "Username", "Full Name", "Role", "Email", "Contact", "Created At"};
		tableModel = new DefaultTableModel(columns, 0) {
			private static final long serialVersionUID = -1320088975117698468L;

			// Para di ma-edit yung cells directly sa table
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		// Setup ng main table
		table = new JTable(tableModel);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);    // Isa lang pwede i-select
		table.getTableHeader().setReorderingAllowed(false);            // Para di magalaw yung columns
		table.setRowHeight(35); 
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);                                     // Para hindi masikip tignan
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


		// Alternate colors para madaling basahin - zebra style ang peg
		table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			private static final long serialVersionUID = -7542105628636628300L;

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
				if (column == 0) {
					setHorizontalAlignment(JLabel.CENTER);
				} else {
					setHorizontalAlignment(JLabel.LEFT);
				}
				return c;
			}
		});
		// Para malaman kung may na-select na row
		table.getSelectionModel().addListSelectionListener(e -> handleTableSelection());
		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBackground(Color.WHITE);
		scrollPane.getViewport().setBackground(Color.WHITE);
		scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 229, 229)));
		tablePanel.add(scrollPane, BorderLayout.CENTER);
		return tablePanel;
	}

	// Load users from DB to table
	private void loadUsers() {
		tableModel.setRowCount(0);    // Clear muna lahat para fresh
		try {
			List<User> users = userDAO.getAll();
			for (User user : users) {
				// Convert user object to table row
				Object[] row = {
						user.getUserId(),
						user.getUsername(),
						user.getFullName(),
						user.getRole(),
						user.getEmail(),
						user.getContactNumber(),
						user.getCreatedAt()
				};
				tableModel.addRow(row);
			}
		} catch (SQLException e) {
			// Pag may error sa DB, show error message
			JOptionPane.showMessageDialog(this, 
					"Error loading users: " + e.getMessage(),
					"Database Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	// Pag may na-select na row sa table
	private void handleTableSelection() {
		int selectedRow = table.getSelectedRow();
		if (selectedRow >= 0) {
			try {
				// Kunin muna yung user ID from table tapos i-fetch sa DB
				int userId = (Integer) table.getValueAt(selectedRow, 0);
				selectedUser = userDAO.getById(userId);

				// Populate lahat ng fields sa form
				usernameField.setText(selectedUser.getUsername());
				fullNameField.setText(selectedUser.getFullName());
				roleComboBox.setSelectedItem(selectedUser.getRole());
				emailField.setText(selectedUser.getEmail());
				contactField.setText(selectedUser.getContactNumber());
				passwordField.setText("");  // Clear muna password for security

				// Enable/disable buttons base sa selection
				editButton.setEnabled(true);
				deleteButton.setEnabled(true);
				addButton.setEnabled(false);

			} catch (SQLException e) {
				JOptionPane.showMessageDialog(this,
						"Error loading user details: " + e.getMessage(),
						"Database Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Pag mag-add ng bagong user
	private void handleAddUser() {
		if (validateForm()) {  // Check muna kung kumpleto lahat
			try {
				// Create new user object tapos populate from form
				User user = new User();
				user.setUsername(usernameField.getText().trim());
				user.setPasswordHash(new String(passwordField.getPassword()));
				user.setFullName(fullNameField.getText().trim());
				user.setRole((String) roleComboBox.getSelectedItem());
				user.setEmail(emailField.getText().trim());
				user.setContactNumber(contactField.getText().trim());

				// Save sa DB tapos refresh table
				userDAO.insert(user);
				loadUsers();
				clearForm();
				JOptionPane.showMessageDialog(this, "User added successfully!");
			} catch (SQLException e) {
				JOptionPane.showMessageDialog(this,
						"Error adding user: " + e.getMessage(),
						"Database Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Para sa pag-update ng existing user
	private void handleUpdateUser() {
		if (selectedUser != null && validateForm()) {
			try {
				// Update user details from form
				selectedUser.setUsername(usernameField.getText().trim());
				selectedUser.setFullName(fullNameField.getText().trim());
				selectedUser.setRole((String) roleComboBox.getSelectedItem());
				selectedUser.setEmail(emailField.getText().trim());
				selectedUser.setContactNumber(contactField.getText().trim());

				// Check kung may bagong password
				String newPassword = new String(passwordField.getPassword());
				if (!newPassword.isEmpty()) {
					userDAO.updatePassword(selectedUser.getUserId(), newPassword);
				}

				// Save changes sa DB
				userDAO.update(selectedUser);
				loadUsers();
				clearForm();
				JOptionPane.showMessageDialog(this, "User updated successfully!");
			} catch (SQLException e) {
				JOptionPane.showMessageDialog(this,
						"Error updating user: " + e.getMessage(),
						"Database Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	// Delete user function
	private void handleDeleteUser() {
		if (selectedUser != null) {
			// Double check muna kung sure na mag-delete
			int confirm = JOptionPane.showConfirmDialog(this,
					"Are you sure you want to delete this user?",
					"Confirm Delete",
					JOptionPane.YES_NO_OPTION);

			if (confirm == JOptionPane.YES_OPTION) {
				try {
					userDAO.delete(selectedUser.getUserId());
					loadUsers();
					clearForm();
					JOptionPane.showMessageDialog(this, "User deleted successfully!");
				} catch (SQLException e) {
					JOptionPane.showMessageDialog(this,
							"Error deleting user: " + e.getMessage(),
							"Database Error",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		}
	}

	// Para check kung kumpleto na yung form
	private boolean validateForm() {
		// Check required fields one by one
		if (usernameField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Username is required!");
			return false;
		}
		if (fullNameField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Full name is required!");
			return false;
		}
		if (passwordField.getPassword().length == 0 && selectedUser == null) {
			JOptionPane.showMessageDialog(this, "Password is required for new users!");
			return false;
		}
		if (emailField.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Email is required!");
			return false;
		}
		return true;
	}

	// Reset lahat ng fields sa form
	private void clearForm() {
		// Clear text fields
		usernameField.setText("");
		fullNameField.setText("");
		passwordField.setText("");
		emailField.setText("");
		contactField.setText("");
		roleComboBox.setSelectedIndex(0);

		// Reset selection at buttons
		selectedUser = null;
		table.clearSelection();
		editButton.setEnabled(false);
		deleteButton.setEnabled(false);
		addButton.setEnabled(true);
	}
}