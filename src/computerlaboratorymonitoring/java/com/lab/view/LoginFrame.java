package computerlaboratorymonitoring.java.com.lab.view;


import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import computerlaboratorymonitoring.java.com.lab.dao.UserDAO;
import computerlaboratorymonitoring.java.com.lab.model.User;
import computerlaboratorymonitoring.java.com.lab.view.dashboard.DashboardFrame;

public class LoginFrame extends JFrame {

	// Identifier para sa serialization
	private static final long serialVersionUID = -477284992216779690L;

	// Main UI components
	private JPanel mainPanel;
	private JPanel leftPanel;      // Para sa background image at system name
	private JPanel rightPanel;     // Para sa login form
	private JTextField usernameField;
	private JPasswordField passwordField;
	private JButton loginButton;
	private JCheckBox showPasswordCheckbox;
	private UserDAO userDAO;
	private Image backgroundImage;

	// Constructor - setup lahat ng needed sa login window
	public LoginFrame() {
		userDAO = new UserDAO();
		initComponents();      // Initialize UI components
		setupLayout();        // Arrange components 
		setupListeners();     // Add event handlers

		// Window properties
		setTitle("Computer Laboratory Monitoring System");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1800, 1200);
		setLocationRelativeTo(null);  // Center sa screen
		setResizable(false);  // Fixed size window
	}

	// Initialize all UI components
	private void initComponents() {
		// Main container with 2-column layout
		mainPanel = new JPanel(new GridLayout(1, 2));

		// Load background image
		setBackgroundImage("src/images/login.png");

		// Left panel with custom painting for background
		leftPanel = new JPanel() {
			private static final long serialVersionUID = 867324272449379772L;

			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2d = (Graphics2D) g;

				// Para smooth yung text rendering
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
						RenderingHints.VALUE_ANTIALIAS_ON);

				if (backgroundImage != null) {
					// Scale background image to fill panel
					g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);

					// Add overlay para readable yung text
					g2d.setColor(new Color(0, 0, 0, 128));  // Semi-transparent black
					g2d.fillRect(0, 0, getWidth(), getHeight());
				} else {
					// Fallback gradient kung walang image
					GradientPaint gradient = new GradientPaint(
							0, 0, new Color(41, 128, 185),
							getWidth(), getHeight(), new Color(44, 62, 80)
							);
					g2d.setPaint(gradient);
					g2d.fillRect(0, 0, getWidth(), getHeight());
				}

				// Draw system name/title
				g2d.setFont(new Font("Georgia", Font.BOLD, 32));
				g2d.setColor(Color.WHITE);
				String title = "Computer Laboratory";
				String subtitle = "Monitoring System";
				FontMetrics fm = g2d.getFontMetrics();

				// Center align text
				int titleWidth = fm.stringWidth(title);
				int subtitleWidth = fm.stringWidth(subtitle);
				int baseY = (getHeight() / 2) - 130;  // Offset up by 100px

				g2d.drawString(title, (getWidth() - titleWidth) / 2, baseY);
				g2d.drawString(subtitle, (getWidth() - subtitleWidth) / 2, baseY + 40);
			}
		};



		// Right panel para sa login form
		rightPanel = new JPanel();
		showPasswordCheckbox = new JCheckBox("Show Password");

		// Initialize form fields with sizes
		usernameField = new JTextField(20);
		usernameField.setPreferredSize(new Dimension(300, 40));
		passwordField = new JPasswordField(20);
		passwordField.setPreferredSize(new Dimension(300, 40));

		// Apply styles sa text fields
		styleTextField(usernameField, "Username");
		styleTextField(passwordField, "Password");

		// Style login button
		loginButton = new JButton("Login");
		loginButton.setPreferredSize(new Dimension(300, 45));
		loginButton.setBackground(new Color(41, 128, 185));  // Blue theme
		loginButton.setForeground(Color.LIGHT_GRAY);
		loginButton.setFont(new Font("Arial", Font.BOLD, 14));
		loginButton.setFocusPainted(false);
		loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		loginButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
	}

	// Load and set background image for login window
	public void setBackgroundImage(String imagePath) {
		try {
			// Check muna kung existing yung image file
			File file = new File(imagePath);
			if (file.exists()) {
				ImageIcon imageIcon = new ImageIcon(imagePath);
				backgroundImage = imageIcon.getImage();
				repaint();  // Refresh para lumabas agad yung background
			} else {
				// Log lang kung missing yung image
				System.out.println("Background image not found: " + imagePath);
			}
		} catch (Exception e) {
			System.out.println("Error loading background image: " + e.getMessage());
		}
	}

	// Apply common text field styling
	// Para consistent look ng input fields
	private void styleTextField(JTextField textField, String placeholder) {
		// Add border with padding
		textField.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(200, 200, 200)),  // Light gray border
				BorderFactory.createEmptyBorder(5, 10, 5, 10)  // Padding
				));
		textField.setFont(new Font("Arial", Font.PLAIN, 14));

		// Setup placeholder text based sa field type
		if (textField instanceof JPasswordField) {
			addPasswordPlaceholder((JPasswordField) textField, placeholder);
		} else {
			addPlaceholder(textField, placeholder);
		}
	}

	// Add placeholder text sa normal text fields
	// Para alam agad ng user kung ano dapat i-input
	private void addPlaceholder(JTextField textField, String placeholder) {
		textField.setText(placeholder);
		textField.setForeground(Color.GRAY);  // Gray text para mukhang placeholder

		textField.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				// Clear placeholder pag nag-focus
				if (textField.getText().equals(placeholder)) {
					textField.setText("");
					textField.setForeground(Color.BLACK);  // Normal text color
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				// Restore placeholder kung walang input
				if (textField.getText().isEmpty()) {
					textField.setText(placeholder);
					textField.setForeground(Color.GRAY);
				}
			}
		});
	}

	// Add placeholder text sa password field
	// Special handling kasi may bullet characters pag password
	private void addPasswordPlaceholder(JPasswordField passwordField, String placeholder) {
		// Hide muna yung bullet characters para makita yung placeholder
		passwordField.setEchoChar((char) 0);
		passwordField.setText(placeholder);
		passwordField.setForeground(Color.GRAY);  // Gray text para mukhang placeholder

		passwordField.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				// Pag nag-focus, clear placeholder tapos show bullets
				if (String.valueOf(passwordField.getPassword()).equals(placeholder)) {
					passwordField.setText("");
					passwordField.setEchoChar('●');  // Show bullet characters
					passwordField.setForeground(Color.BLACK);  // Normal text color
				}
			}

			@Override
			public void focusLost(FocusEvent e) {
				// Pag walang input at nawala focus, restore placeholder
				if (String.valueOf(passwordField.getPassword()).isEmpty()) {
					passwordField.setEchoChar((char) 0);  // Hide bullets ulit
					passwordField.setText(placeholder);
					passwordField.setForeground(Color.GRAY);
				}
			}
		});
	}

	private void setupLayout() {
		mainPanel.add(leftPanel);

		// Right panel layout
		rightPanel.setLayout(new GridBagLayout());
		rightPanel.setBackground(Color.WHITE);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridwidth = GridBagConstraints.REMAINDER;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(5, 30, 5, 30);

		// Login label
		JLabel loginLabel = new JLabel("Login to your Account");
		loginLabel.setFont(new Font("Arial", Font.BOLD, 24));
		loginLabel.setHorizontalAlignment(SwingConstants.CENTER);
		gbc.insets = new Insets(0, 30, 20, 30);
		rightPanel.add(loginLabel, gbc);

		// Username field
		gbc.insets = new Insets(5, 30, 5, 30);
		rightPanel.add(usernameField, gbc);

		// Password field
		rightPanel.add(Box.createRigidArea(new Dimension(0, 10)), gbc);
		rightPanel.add(passwordField, gbc);

		// Show password checkbox
		gbc.insets = new Insets(0, 30, 10, 30);
		rightPanel.add(showPasswordCheckbox, gbc);

		// Login button
		gbc.insets = new Insets(15, 30, 5, 30);
		rightPanel.add(loginButton, gbc);

		mainPanel.add(rightPanel);
		add(mainPanel);
	}

	private void setupListeners() {
		loginButton.addActionListener(e -> handleLogin());

		// Show/Hide password listener
		showPasswordCheckbox.addActionListener(e -> {
			if (showPasswordCheckbox.isSelected()) {
				passwordField.setEchoChar((char) 0);
			} else {
				passwordField.setEchoChar('●');
			}
		});

		// Add Enter key listener
		passwordField.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					handleLogin();
				}
			}
		});

		// Add hover effect to login button
		loginButton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				loginButton.setBackground(new Color(52, 152, 219));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				loginButton.setBackground(new Color(41, 128, 185));
			}
		});
	}

	private void handleLogin() {
		String username = usernameField.getText();
		String password = new String(passwordField.getPassword());

		// Check if the fields contain placeholder text
		if (username.equals("Username") || password.equals("Password")) {
			showError("Please enter both username and password");
			return;
		}

		// Show loading cursor
		setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
		loginButton.setEnabled(false);

		// Use SwingWorker for background processing
		SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
			@Override
			protected User doInBackground() throws Exception {
				return userDAO.validateLogin(username, password);
			}

			@Override
			protected void done() {
				try {
					User user = get();
					if (user != null) {
						// Login successful
						dispose();
						SwingUtilities.invokeLater(() -> {
							DashboardFrame dashboard = null;
							try {
								dashboard = new DashboardFrame(user);
							} catch (SQLException e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
							dashboard.setVisible(true);
						});
					} else {
						showError("Invalid username or password");
					}
				} catch (Exception ex) {
					showError("An error occurred during login");
					ex.printStackTrace();
				} finally {
					setCursor(Cursor.getDefaultCursor());
					loginButton.setEnabled(true);
				}
			}
		};

		worker.execute();
	}

	private void showError(String message) {
		JOptionPane.showMessageDialog(this,
				message,
				"Login Error",
				JOptionPane.ERROR_MESSAGE);
	}
}