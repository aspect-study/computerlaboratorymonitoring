package computerlaboratorymonitoring.java.com.lab.view.dashboard;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

// DashboardFrame.java
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.block.BlockBorder;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.data.category.DefaultCategoryDataset;

import computerlaboratorymonitoring.java.com.lab.dao.dashboard.DashBoardDAO;
import computerlaboratorymonitoring.java.com.lab.dao.dashboard.DashBoardDAO.DashboardMetrics;
import computerlaboratorymonitoring.java.com.lab.dao.dashboard.DashboardChartDAO;
import computerlaboratorymonitoring.java.com.lab.model.LabUsageData;
import computerlaboratorymonitoring.java.com.lab.model.MaintenanceData;
import computerlaboratorymonitoring.java.com.lab.model.User;
import computerlaboratorymonitoring.java.com.lab.view.ComputerPanel;
import computerlaboratorymonitoring.java.com.lab.view.ComputerSoftwarePanel;
import computerlaboratorymonitoring.java.com.lab.view.IssuesPanel;
import computerlaboratorymonitoring.java.com.lab.view.IssuesPanel;
import computerlaboratorymonitoring.java.com.lab.view.LaboratoryPanel;
import computerlaboratorymonitoring.java.com.lab.view.LoginFrame;
import computerlaboratorymonitoring.java.com.lab.view.MaintenancePanel;
import computerlaboratorymonitoring.java.com.lab.view.ReportsPanel;
import computerlaboratorymonitoring.java.com.lab.view.SoftwarePanel;
import computerlaboratorymonitoring.java.com.lab.view.UserPanel;

public class DashboardFrame extends JFrame {
	// Pre, eto yung version ID na required ng Java para sa serialization
	// Wag mo na i-edit to, auto-generated naman
	private static final long serialVersionUID = 6647794861438893092L;

	// Mga main components natin pre
	private User currentUser;
	private JPanel mainPanel;
	private JPanel sidebarPanel;
	private JPanel contentPanel;
	private CardLayout cardLayout;

	// Colors para sa UI natin, pang-material design feels
	private Color sidebarColor = new Color(44, 62, 80);      // dark blue
	private Color activeButtonColor = new Color(52, 73, 94);  // medyo lighter
	private Color hoverButtonColor = new Color(52, 152, 219); // pang-hover effect
	private Color textColor = Color.WHITE;                    // syempre white para kita
	private JButton activeButton = null;

	// Dito ilalagay yung mga values sa dashboard
	private JLabel labsValueLabel;
	private JLabel computersValueLabel;
	private JLabel usersValueLabel;
	private JLabel issuesValueLabel;

	// Para sa charts natin boss
	private JPanel labUsageChartPanel;
	private JPanel maintenanceChartPanel;

	// Main constructor - dito nagstart lahat
	public DashboardFrame(User user) throws SQLException {
		this.currentUser = user;
		initComponents();
		setupLayout();
		startAutoRefresh(); // Para auto-update yung data pre

		// Basic window setup
		setTitle("Computer Laboratory Monitoring System");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1800, 1200);
		setLocationRelativeTo(null); // Para center sa screen
	}

	private void initComponents() throws SQLException {
		// Initialize muna lahat ng panels
		mainPanel = new JPanel(new BorderLayout());
		sidebarPanel = new JPanel();
		cardLayout = new CardLayout();
		contentPanel = new JPanel(cardLayout);

		// Setup ng sidebar pre
		// 250 width lang para hindi masyadong malaki
		sidebarPanel.setPreferredSize(new Dimension(250, getHeight()));
		sidebarPanel.setBackground(sidebarColor);
		sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));

		// Lagay muna natin yung profile section sa taas
		addUserProfile();

		// Add navigation buttons based on user role
		String userRole = currentUser.getRole();
		// Ayusin na natin yung navigation buttons
		// Always add Dashboard
		addNavigationButton("Dashboard", "dashboard");

		// Add other buttons based on role
		if (hasMenuAccess("laboratories", userRole)) {
			addNavigationButton("Laboratories", "laboratories");
		}
		if (hasMenuAccess("maintenance", userRole)) {
			addNavigationButton("Maintenance", "maintenance");
		}
		if (hasMenuAccess("computers", userRole)) {
			addNavigationButton("Computers", "computers");
		}
		if (hasMenuAccess("software", userRole)) {
			addNavigationButton("Software", "software");
		}
		if (hasMenuAccess("reports", userRole)) {
			addNavigationButton("Reports", "reports");
		}
		if (hasMenuAccess("issues", userRole)) {
			addNavigationButton("Issues", "issues");
		}
		if (hasMenuAccess("users", userRole)) {
			addNavigationButton("Users", "users");
		}
		if (hasMenuAccess("computersoftware", userRole)) {
			addNavigationButton("Computer Software", "computersoftware");
		}

		// Lagay ng space sa bottom bago yung logout
		sidebarPanel.add(Box.createVerticalGlue());
		addLogoutButton();

		// Init lahat ng panels - yung iba commented out muna kasi hindi pa tapos
		// Add panels to content area based on role
		contentPanel.add(createDashboardPanel(), "dashboard");

		// Only add panels that the user has access to
		if (hasMenuAccess("laboratories", userRole)) {
			contentPanel.add(new LaboratoryPanel(), "laboratories");
		}
		if (hasMenuAccess("maintenance", userRole)) {
			contentPanel.add(new MaintenancePanel(), "maintenance");
		}
		if (hasMenuAccess("computers", userRole)) {
			contentPanel.add(new ComputerPanel(), "computers");
		}
		if (hasMenuAccess("software", userRole)) {
			contentPanel.add(new SoftwarePanel(), "software");
		}
		if (hasMenuAccess("reports", userRole)) {
			contentPanel.add(new ReportsPanel(), "reports");
		}
		if (hasMenuAccess("issues", userRole)) {
			contentPanel.add(new IssuesPanel(), "issues");
		}
		if (hasMenuAccess("users", userRole)) {
			contentPanel.add(new UserPanel(), "users");
		}
		if (hasMenuAccess("computersoftware", userRole)) {
			contentPanel.add(new ComputerSoftwarePanel(), "computersoftware");
		}
	}

	private boolean hasMenuAccess(String menu, String userRole) {
		switch (menu.toLowerCase()) {
		case "dashboard":
			return true; // All roles can access dashboard
		case "laboratories":
			return userRole.equals("Admin") || userRole.equals("Lab Technician");
		case "maintenance":
			return userRole.equals("Admin") || userRole.equals("Lab Technician");
		case "computers":
			return userRole.equals("Admin") || userRole.equals("Lab Technician");
		case "software":
			return userRole.equals("Admin") || userRole.equals("Lab Technician");
		case "reports":
			return !userRole.equals("Student"); // All except students
		case "issues":
			return true; // All roles can report/view issues
		case "users":
			return userRole.equals("Admin"); // Only admin can manage users
		case "computersoftware":
			return userRole.equals("Admin") || userRole.equals("Lab Technician");
		default:
			return false;
		}
	}

	// Para sa user profile section ng sidebar
	private void addUserProfile() {
		// Container ng buong profile
		JPanel profilePanel = new JPanel();
		profilePanel.setLayout(new BoxLayout(profilePanel, BoxLayout.Y_AXIS));
		profilePanel.setBackground(sidebarColor);
		profilePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));  // Para may spacing

		// Dito yung profile picture pre
		// Todo: Palitan ng proper profile pic implementation
		JLabel iconLabel = new JLabel(new ImageIcon("src/images/admin.png")); 
		iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);  // Center align muna

		// Name ng user na naka-login
		JLabel nameLabel = new JLabel(currentUser.getFullName());
		nameLabel.setForeground(textColor);
		nameLabel.setFont(new Font("Arial", Font.BOLD, 16));  // Medyo malaki font para kitang-kita
		nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Role ng user (admin, etc)
		JLabel roleLabel = new JLabel(currentUser.getRole());
		roleLabel.setForeground(new Color(189, 195, 199));  // Gray-ish para hindi masyadong intense
		roleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Add components with spacing pre
		profilePanel.add(iconLabel);
		profilePanel.add(Box.createRigidArea(new Dimension(0, 10)));  // Spacing after icon
		profilePanel.add(nameLabel);
		profilePanel.add(Box.createRigidArea(new Dimension(0, 5)));   // Konting space
		profilePanel.add(roleLabel);

		sidebarPanel.add(profilePanel);
		sidebarPanel.add(new JSeparator());  // Para may line after profile
	}

	// Helper method para sa nav buttons
	private void addNavigationButton(String text, String cardName) {
		JButton button = new JButton(text);
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		buttonPanel.setBackground(sidebarColor);
		buttonPanel.setMaximumSize(new Dimension(250, 40));

		styleButton(button);  // Apply yung common styles natin

		// Click handler pre
		button.addActionListener(e -> {
			cardLayout.show(contentPanel, cardName);
			if (activeButton != null) {
				activeButton.setBackground(sidebarColor);  // Reset muna yung dating active
			}
			button.setBackground(activeButtonColor);  // Highlight yung bagong click
			activeButton = button;
		});

		// Para sa hover effects boss
		button.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				if (button != activeButton) {
					button.setBackground(hoverButtonColor);  // Highlight pag hover
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				if (button != activeButton) {
					button.setBackground(sidebarColor);  // Back to normal pag wala na mouse
				}
			}
		});

		// Set active agad yung Dashboard by default
		if (text.equals("Dashboard")) {
			button.setBackground(activeButtonColor);
			activeButton = button;
		}
		buttonPanel.add(button);
		sidebarPanel.add(buttonPanel);
	}

	// Para sa logout button sa baba ng sidebar
	private void addLogoutButton() {
		// Para mapunta sa bottom yung logout
		sidebarPanel.add(Box.createVerticalGlue());

		// Gawa ng container para sa logout
		JPanel logoutPanel = new JPanel();
		logoutPanel.setLayout(new BoxLayout(logoutPanel, BoxLayout.Y_AXIS));
		logoutPanel.setBackground(sidebarColor);
		logoutPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 20, 15));


		ImageIcon icon = new ImageIcon("src/images/buttons/logout.png");
		Image img = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
		ImageIcon resizedIcon = new ImageIcon(img);
		// Setup ng logout button
		JButton logoutButton = new JButton("Logout");
		logoutButton.setIcon(resizedIcon);
		styleButton(logoutButton);  // Apply yung common style natin
		logoutButton.setBackground(new Color(192, 57, 43));  // Red para obvious na logout
		logoutButton.setMaximumSize(new Dimension(220, 40));
		logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		logoutButton.setHorizontalTextPosition(JButton.LEFT);
		logoutButton.setIconTextGap(120);

		// Dagdag ng hover effect para fancy
		logoutButton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				logoutButton.setBackground(new Color(231, 76, 60));  // Mas light na red pag hover
			}

			@Override
			public void mouseExited(MouseEvent e) {
				logoutButton.setBackground(new Color(192, 57, 43));  // Balik sa original na red
			}
		});

		logoutButton.addActionListener(e -> handleLogout());

		// Separator muna bago logout button para clean tingnan
		JSeparator separator = new JSeparator();
		separator.setMaximumSize(new Dimension(220, 1));
		separator.setForeground(new Color(70, 90, 101));
		separator.setBackground(new Color(70, 90, 101));

		logoutPanel.add(separator);
		logoutPanel.add(Box.createRigidArea(new Dimension(0, 10)));
		logoutPanel.add(logoutButton);

		sidebarPanel.add(logoutPanel);
	}

	// Helper para consistent yung style ng buttons
	private void styleButton(JButton button) {
		button.setPreferredSize(new Dimension(250, 40));     
		button.setMaximumSize(new Dimension(250, 40));
		button.setFont(new Font("Arial", Font.PLAIN, 14));   
		button.setForeground(textColor);
		button.setBackground(sidebarColor);
		button.setBorderPainted(false);                      
		button.setFocusPainted(false);
		button.setContentAreaFilled(true);
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));    

		// Reset alignment properties
		button.setHorizontalAlignment(SwingConstants.LEFT);   
		button.setHorizontalTextPosition(SwingConstants.LEFT);
		button.setAlignmentX(Component.LEFT_ALIGNMENT);
		button.setBorder(null);
		// Add margin using empty border instead
		button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
	}

	// Main layout setup pre
	private void setupLayout() {
		mainPanel.add(sidebarPanel, BorderLayout.WEST);      // Sidebar nasa left
		mainPanel.add(contentPanel, BorderLayout.CENTER);    // Content takes remaining space
		add(mainPanel);
	}

	// Dashboard panel creation
	private JPanel createDashboardPanel() {
		JPanel dashboardPanel = new JPanel(new BorderLayout());
		dashboardPanel.setBackground(Color.WHITE);

		// Header muna nasa taas
		JPanel headerPanel = createHeaderPanel();
		dashboardPanel.add(headerPanel, BorderLayout.NORTH);

		// Main content panel with GridBagLayout para flexible positioning
		JPanel contentPanel = new JPanel(new GridBagLayout());
		contentPanel.setBackground(Color.WHITE);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);  // Spacing between components

		// Add yung components ng dashboard
		addSummaryCards(contentPanel, gbc);     // Para sa quick stats
		addChartsPanel(contentPanel, gbc);      // Para sa graphs/charts
		addRecentActivitiesPanel(contentPanel, gbc);  // Para sa latest activities

		// Wrap in scroll pane para pag madaming content
		JScrollPane scrollPane = new JScrollPane(contentPanel);
		scrollPane.setBorder(null);  // No border para clean
		dashboardPanel.add(scrollPane, BorderLayout.CENTER);

		return dashboardPanel;
	}

	// Header panel creation - pang title at refresh button
	private JPanel createHeaderPanel() {
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(new Color(44, 62, 80));
		// Add border sa bottom lang para may separator, tapos padding sa lahat ng sides
		headerPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(20, 20, 20, 20)
				));

		// Malaking title na "Dashboard"
		JLabel titleLabel = new JLabel("Dashboard");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
		titleLabel.setForeground(Color.WHITE);
		headerPanel.add(titleLabel, BorderLayout.WEST);

		// Refresh button sa right side
		JButton refreshButton = new JButton("Refresh");
		refreshButton.setPreferredSize(new Dimension(120, 35));
		refreshButton.setBackground(new Color(149, 165, 166));
		refreshButton.setForeground(Color.WHITE);
		refreshButton.setFocusPainted(false);
		refreshButton.setBorderPainted(false);
		refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
		refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		refreshButton.addActionListener(e -> updateDashboardMetrics());  // Manual refresh
		headerPanel.add(refreshButton, BorderLayout.EAST);

		return headerPanel;
	}

	// Auto-refresh implementation para updated lagi
	private void startAutoRefresh() {
		// Every 30 seconds mag-update, para di masyado mabigat sa system
		Timer refreshTimer = new Timer(30000, e -> updateDashboardMetrics());
		refreshTimer.start();
	}

	// Dito yung mga summary cards sa taas ng dashboard
	private void addSummaryCards(JPanel panel, GridBagConstraints gbc) {
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 1;
		gbc.weightx = 1.0;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		// Gawa ng 4 cards, iba-iba kulay para madaling makita difference
		// Labs card (blue)
		JPanel labsCard = createSummaryCard("Total Laboratories", "0", new Color(52, 152, 219));
		labsValueLabel = (JLabel) ((BorderLayout) labsCard.getLayout()).getLayoutComponent(BorderLayout.CENTER);
		panel.add(labsCard, gbc);

		// Computers card (green)
		gbc.gridx = 1;
		JPanel computersCard = createSummaryCard("Total Computers", "0", new Color(46, 204, 113));
		computersValueLabel = (JLabel) ((BorderLayout) computersCard.getLayout()).getLayoutComponent(BorderLayout.CENTER);
		panel.add(computersCard, gbc);

		// Users card (purple)
		gbc.gridx = 2;
		JPanel usersCard = createSummaryCard("Active Users", "0", new Color(155, 89, 182));
		usersValueLabel = (JLabel) ((BorderLayout) usersCard.getLayout()).getLayoutComponent(BorderLayout.CENTER);
		panel.add(usersCard, gbc);

		// Issues card (red)
		gbc.gridx = 3;
		JPanel issuesCard = createSummaryCard("Pending Issues", "0", new Color(231, 76, 60));
		issuesValueLabel = (JLabel) ((BorderLayout) issuesCard.getLayout()).getLayoutComponent(BorderLayout.CENTER);
		panel.add(issuesCard, gbc);

		// I-update agad first time
		updateDashboardMetrics();
	}

	// Method para i-update lahat ng numbers sa dashboard
	private void updateDashboardMetrics() {
		// Kunin muna latest data from DAO
		DashboardMetrics metrics = DashBoardDAO.getDashboardMetrics();

		// Safe UI update using invokeLater para iwas freezing
		SwingUtilities.invokeLater(() -> {
			labsValueLabel.setText(String.valueOf(metrics.totalLaboratories));
			computersValueLabel.setText(String.valueOf(metrics.totalComputers));
			usersValueLabel.setText(String.valueOf(metrics.activeUsers));
			issuesValueLabel.setText(String.valueOf(metrics.pendingIssues));

			// Update din yung charts
			updateCharts();
		});
	}

	// Para sa mga summary cards sa taas ng dashboard
	private JPanel createSummaryCard(String title, String value, Color color) {
		// Init ng card container
		JPanel card = new JPanel(new BorderLayout());
		card.setPreferredSize(new Dimension(200, 100));  // Fixed size para pantay-pantay
		card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
		card.setBackground(Color.WHITE);

		// Lagyan ng border na may kulay depende sa card type
		// Ginawa nating compound para may outer border + inner padding
		card.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(color, 2),     // 2px solid border
				BorderFactory.createEmptyBorder(15, 15, 15, 15)  // Inner padding
				));

		// Title ng card (Labs, Computers, etc)
		JLabel titleLabel = new JLabel(title);
		titleLabel.setForeground(new Color(100, 100, 100));  // Gray text

		// Value mismo (yung number)
		JLabel valueLabel = new JLabel(value);
		valueLabel.setFont(new Font("Arial", Font.BOLD, 24));  // Malaking bold numbers
		valueLabel.setForeground(color);  // Match sa border color

		// Layout ng components
		card.add(titleLabel, BorderLayout.NORTH);   // Title nasa taas
		card.add(valueLabel, BorderLayout.CENTER);  // Value nasa gitna

		return card;
	}

	// Para sa charts section ng dashboard
	private void addChartsPanel(JPanel panel, GridBagConstraints gbc) {
		// Setup ng position at sizing
		gbc.gridx = 0;
		gbc.gridy = 1;  // Second row, after summary cards
		gbc.gridwidth = 4;  // Span all columns
		gbc.weightx = 1.0;
		gbc.weighty = 1.0;
		gbc.fill = GridBagConstraints.BOTH;  // Fill available space

		// Container para sa dalawang charts
		JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 10, 0));  // 2 columns, may spacing
		chartsPanel.setBackground(Color.WHITE);

		// Initialize chart panels
		labUsageChartPanel = new JPanel(new BorderLayout());
		maintenanceChartPanel = new JPanel(new BorderLayout());

		// Style ng first chart container
		labUsageChartPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(229, 229, 229)),  // Light gray border
				BorderFactory.createEmptyBorder(15, 15, 15, 15)  // Padding
				));

		// Style ng second chart container (same style)
		maintenanceChartPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(229, 229, 229)),
				BorderFactory.createEmptyBorder(15, 15, 15, 15)
				));

		// Add charts sa container
		chartsPanel.add(labUsageChartPanel);    // Left side
		chartsPanel.add(maintenanceChartPanel); // Right side

		panel.add(chartsPanel, gbc);

		// Update agad yung charts first time
		updateCharts();
	}

	private void updateCharts() {
		// First chart: Lab Usage
		// Create dataset para sa lab usage chart
		DefaultCategoryDataset labDataset = new DefaultCategoryDataset();
		List<LabUsageData> labUsageData = DashboardChartDAO.getLaboratoryUsage();

		// Populate dataset from DAO
		for (LabUsageData data : labUsageData) {
			labDataset.addValue(data.getTotalHours(), "Usage", data.getLabName());
		}

		// Gawa ng bar chart para sa lab usage
		JFreeChart labUsageChart = ChartFactory.createBarChart(
				"Laboratory Usage (Last 7 Days)",    // Title
				"Laboratory",                        // X-axis
				"Hours Used",                        // Y-axis
				labDataset,
				PlotOrientation.VERTICAL,
				false,  // No legend needed dito
				true,   // May tooltips
				false   // No URLs
				);

		customizeChart(labUsageChart, new Color(52, 152, 219));  // Blue theme

		// Second chart: Maintenance History
		// Create dataset para sa maintenance chart
		DefaultCategoryDataset maintenanceDataset = new DefaultCategoryDataset();
		List<MaintenanceData> maintenanceData = DashboardChartDAO.getMaintenanceHistory();

		// Group by week para di masyadong crowded
		for (MaintenanceData  data : maintenanceData) {
			maintenanceDataset.addValue(data.getPreventiveCount(), "Preventive Maintenance", data.getMonth());
			maintenanceDataset.addValue(data.getCorrectiveCount(), "Corrective Maintenance", data.getMonth());
		}

		// Gawa ng maintenance chart
		JFreeChart maintenanceChart = ChartFactory.createBarChart(
				"Maintenance History (Last Month)", 
				"Week",
				"Number of Maintenances",
				maintenanceDataset,
				PlotOrientation.VERTICAL,
				true,   // Need legend dito kasi may 2 types
				true,   // Tooltips on
				false   // No URLs
				);

		// Customize maintenance chart para mas maganda tignan
		CategoryPlot plot = (CategoryPlot) maintenanceChart.getPlot();
		plot.setBackgroundPaint(Color.WHITE);
		plot.setDomainGridlinesVisible(true);
		plot.setRangeGridlinesVisible(true);
		plot.setDomainGridlinePaint(new Color(220, 220, 220));  // Light gray grid
		plot.setRangeGridlinePaint(new Color(220, 220, 220));

		// Set colors ng bars
		BarRenderer renderer = (BarRenderer) plot.getRenderer();
		renderer.setSeriesPaint(0, new Color(46, 204, 113));  // Green para sa preventive
		renderer.setSeriesPaint(1, new Color(231, 76, 60));   // Red naman sa corrective
		renderer.setBarPainter(new StandardBarPainter());     // Solid bars, no gradient
		renderer.setShadowVisible(false);
		renderer.setItemMargin(0.2);  // Space between bars

		// X-axis customization
		CategoryAxis domainAxis = plot.getDomainAxis();
		domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);  // Angled labels
		domainAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 12));
		domainAxis.setLabelFont(new Font("SansSerif", Font.BOLD, 12));

		// Y-axis customization
		NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
		rangeAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 12));
		rangeAxis.setLabelFont(new Font("SansSerif", Font.BOLD, 12));
		rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		rangeAxis.setAutoRangeIncludesZero(true);  // Start from zero

		// Title at legend customization
		maintenanceChart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 14));
		maintenanceChart.getLegend().setFrame(BlockBorder.NONE);
		maintenanceChart.getLegend().setBackgroundPaint(Color.WHITE);
		maintenanceChart.getLegend().setPosition(RectangleEdge.BOTTOM);

		// Update charts sa UI using SwingUtilities para smooth
		SwingUtilities.invokeLater(() -> {
			// Clear muna existing content
			labUsageChartPanel.removeAll();
			maintenanceChartPanel.removeAll();

			// Add new chart panels with proper size
			ChartPanel labChartPanel = new ChartPanel(labUsageChart);
			labChartPanel.setPreferredSize(new Dimension(400, 300));
			labUsageChartPanel.add(labChartPanel, BorderLayout.CENTER);

			ChartPanel chartPanel = new ChartPanel(maintenanceChart);
			chartPanel.setPreferredSize(new Dimension(400, 300));
			maintenanceChartPanel.add(chartPanel, BorderLayout.CENTER);

			// Refresh UI
			labUsageChartPanel.revalidate();
			maintenanceChartPanel.revalidate();
		});
	}

	// Helper method para i-customize yung chart appearance
	private void customizeChart(JFreeChart chart, Color mainColor) {
		// White background para clean tingnan
		chart.setBackgroundPaint(Color.WHITE);

		CategoryPlot plot = (CategoryPlot) chart.getPlot();
		plot.setBackgroundPaint(Color.WHITE);
		// Light gray grid lines lang para di masakit sa mata
		plot.setDomainGridlinePaint(new Color(229, 229, 229));
		plot.setRangeGridlinePaint(new Color(229, 229, 229));

		// Setup ng bars
		BarRenderer renderer = (BarRenderer) plot.getRenderer();
		renderer.setSeriesPaint(0, mainColor);   // Main color ng bars
		renderer.setItemMargin(0.1);  // Spacing between bars

		// Pag multiple series, slightly darker yung second color
		if (plot.getDataset().getRowCount() > 1) {
			renderer.setSeriesPaint(1, mainColor.darker());
		}

		// Font settings para sa axis labels
		CategoryAxis domainAxis = plot.getDomainAxis();
		domainAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));

		NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
		rangeAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));

		// Title font
		chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 14));
	}

	// Recent activities section ng dashboard
	private void addRecentActivitiesPanel(JPanel panel, GridBagConstraints gbc) {
		// Setup position at size
		gbc.gridx = 0;
		gbc.gridy = 2;  // Third row
		gbc.gridwidth = 4;  // Span all columns
		gbc.weightx = 1.0;
		gbc.weighty = 0.5;  // Half height lang compared sa ibang sections
		gbc.fill = GridBagConstraints.BOTH;

		// Main container ng activities
		JPanel activitiesPanel = new JPanel(new BorderLayout());
		activitiesPanel.setBackground(Color.WHITE);
		activitiesPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(229, 229, 229)),  // Border
				BorderFactory.createEmptyBorder(15, 15, 15, 15)  // Padding
				));

		// Header section with title at legend
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(Color.WHITE);

		// Title
		JLabel titleLabel = new JLabel("Recent Activities");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
		headerPanel.add(titleLabel, BorderLayout.WEST);

		// Legend para sa different types ng activities
		JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		legendPanel.setBackground(Color.WHITE);

		// Add legend items with corresponding colors
		addLegendItem(legendPanel, "Login/Logout", new Color(46, 204, 113));    // Green
		addLegendItem(legendPanel, "Maintenance", new Color(52, 152, 219));     // Blue
		addLegendItem(legendPanel, "Issues", new Color(231, 76, 60));          // Red
		addLegendItem(legendPanel, "Updates", new Color(155, 89, 182));        // Purple

		headerPanel.add(legendPanel, BorderLayout.EAST);
		activitiesPanel.add(headerPanel, BorderLayout.NORTH);

		// Kunin yung activities from DAO tapos display sa list
		List<String> recentActivities = DashBoardDAO.getRecentActivities();
		JList<String> activitiesList = new JList<>(recentActivities.toArray(new String[0]));
		activitiesList.setCellRenderer(new ActivityListCellRenderer());  // Custom renderer
		activitiesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		// Scrollable container with white background
		JScrollPane scrollPane = new JScrollPane(activitiesList);
		scrollPane.setBackground(Color.WHITE);
		scrollPane.getViewport().setBackground(Color.WHITE);
		scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

		activitiesPanel.add(scrollPane, BorderLayout.CENTER);
		panel.add(activitiesPanel, gbc);
	}

	// Helper method para sa legend items
	private void addLegendItem(JPanel legendPanel, String text, Color color) {
		// Container ng isang legend item (color box + label)
		JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
		itemPanel.setBackground(Color.WHITE);

		// Small colored box para sa indicator
		JPanel colorBox = new JPanel();
		colorBox.setPreferredSize(new Dimension(12, 12));  // Square lang, 12x12 pixels
		colorBox.setBackground(color);

		// Text label ng legend item
		JLabel label = new JLabel(text);
		label.setFont(new Font("Arial", Font.PLAIN, 10));  // Small font lang

		// Add sa container
		itemPanel.add(colorBox);
		itemPanel.add(label);
		legendPanel.add(itemPanel);
	}

	// Logout handler pre
	private void handleLogout() {
		// Show muna confirmation dialog
		int confirm = JOptionPane.showConfirmDialog(
				this,
				"Are you sure you want to logout?",
				"Confirm Logout",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE
				);

		// Pag nag-yes, proceed sa logout
		if (confirm == JOptionPane.YES_OPTION) {
			dispose();  // Close current window
			// Create new login window
			SwingUtilities.invokeLater(() -> {
				LoginFrame loginFrame = new LoginFrame();
				loginFrame.setVisible(true);
			});
		}
	}
}