package computerlaboratorymonitoring.java.com.lab.view.report;

import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import computerlaboratorymonitoring.java.com.lab.dao.report.ReportConstants;
import computerlaboratorymonitoring.java.com.lab.dao.report.ReportDAO;

/**
 * Pre, ito yung main class natin for generating reports! 
 * Handles lahat ng UI components + logic para sa report generation.
 */
public class ReportGenerator {
	// Constants para sa formatting at UI specs
	private static final String DATE_FORMAT = "yyyy-MM-dd";  // DateTime format natin
	private static final int DIALOG_WIDTH = 500;            // Fixed width ng dialog
	private static final int DIALOG_HEIGHT = 600;           // Fixed height ng dialog

	// Colors na ginagamit sa buong UI - nasa design spec to guys
	private static final Color HEADER_COLOR = new Color(44, 62, 80);      // Dark blue para sa header
	private static final Color BORDER_COLOR = new Color(229, 229, 229);   // Light gray sa borders
	private static final Color BUTTON_COLOR = new Color(52, 152, 219);    // Blue para sa main buttons  
	private static final Color CANCEL_BUTTON_COLOR = new Color(149, 165, 166); // Gray para sa cancel

	// Instance variables natin for managing state
	private final ReportDAO reportDAO;          // Data access object para sa reports
	private Date startDate;                     // Start date ng report period
	private Date endDate;                       // End date ng report period
	private String exportFormat;                // Kung anong format ie-export (PDF, Excel, etc)
	private Map<String, Boolean> reportOptions; // Key-value pairs ng mga options

	// UI components na need natin i-reference later
	private JSpinner startDateSpinner;          // Para sa date picking
	private JSpinner endDateSpinner;
	private JComboBox<String> formatCombo;      // Dropdown para sa export formats
	private JPanel optionsPanel;                // Container ng dynamic options

	/**
	 * Init lang ng ReportGenerator
	 * Dito nag-iinit ng reportDAO at empty map para sa options
	 */
	public ReportGenerator() {
		this.reportDAO = new ReportDAO();
		this.reportOptions = new HashMap<>();
	}

	/**
	 * Main entry point para mag-generate ng report
	 * Shows config dialog tapos handles lahat ng user input
	 */
	public void generateReport(String category) {
		validateCategory(category);
		JDialog configDialog = createConfigDialog(category);
		configDialog.setVisible(true);
	}

	/**
	 * Basic validation lang to pre
	 * Check kung may valid category na binigay
	 */
	private void validateCategory(String category) {
		if (category == null || category.trim().isEmpty()) {
			throw new IllegalArgumentException("Report category cannot be null or empty");
		}
	}

	/**
	 * Creates yung main dialog window natin
	 * Dito lahat ng UI components na-setup according sa design specs
	 */
	private JDialog createConfigDialog(String category) {
		// Setup main dialog properties muna
		JDialog dialog = new JDialog((Frame) null, "Configure Report - " + category, true);
		dialog.setLayout(new BorderLayout(0, 0)); // Para aligned sa mockup
		dialog.setSize(DIALOG_WIDTH, DIALOG_HEIGHT);
		dialog.setLocationRelativeTo(null);       // Center sa screen
		dialog.setResizable(false);
		dialog.setBackground(Color.WHITE);

		// Add components - header, content, at buttons
		JPanel headerPanel = createHeaderPanel(category);
		dialog.add(headerPanel, BorderLayout.NORTH);

		// Main content panel with date range, export options, at ibang settings
		JPanel contentPanel = new JPanel();
		contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
		contentPanel.setBackground(Color.WHITE);
		contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

		// Add all panels with proper spacing
		JPanel datePanel = createDateRangePanel();
		contentPanel.add(datePanel);
		contentPanel.add(Box.createVerticalStrut(15));  // Spacing between panels

		JPanel exportPanel = createExportOptionsPanel();
		contentPanel.add(exportPanel);
		contentPanel.add(Box.createVerticalStrut(15));

		JPanel optionsPanel = createReportOptionsPanel(category);
		contentPanel.add(optionsPanel);

		// Wrap in scroll pane kung sakaling lumampas sa height
		dialog.add(new JScrollPane(contentPanel), BorderLayout.CENTER);

		// Add button panel sa bottom
		JPanel buttonPanel = createButtonPanel(dialog, category);
		dialog.add(buttonPanel, BorderLayout.SOUTH);

		return dialog;
	}

	/**
	 * Pre ito yung header panel ng report config dialog
	 * Simple lang to - dark blue background with white text
	 */
	private JPanel createHeaderPanel(String category) {
		// Basic setup ng header panel
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(HEADER_COLOR);  // Dark blue background from constants
		headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

		// Add title text sa left side
		JLabel titleLabel = new JLabel("Configure Report");
		titleLabel.setFont(new Font("Arial", Font.BOLD, 16));  // Bold para kita
		titleLabel.setForeground(Color.WHITE);  // White text para readable
		headerPanel.add(titleLabel, BorderLayout.WEST);

		return headerPanel;
	}

	/**
	 * Gawa ng date range panel with start and end date pickers
	 * Using GridBagLayout para aligned yung components
	 */
	private JPanel createDateRangePanel() {
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setBackground(Color.WHITE);
		panel.setBorder(createSectionBorder("Date Range"));

		// Setup GridBagConstraints para sa layout
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(5, 10, 5, 10);  // Padding between components
		gbc.weightx = 0.0;
		gbc.anchor = GridBagConstraints.WEST;

		// Start Date components
		gbc.gridx = 0; gbc.gridy = 0;
		JLabel startLabel = new JLabel("Start Date:");
		startLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		panel.add(startLabel, gbc);

		// Start date spinner sa right side
		gbc.gridx = 1; gbc.weightx = 1.0;
		startDateSpinner = createDateSpinner(true);
		panel.add(startDateSpinner, gbc);

		// End Date components - same layout lang
		gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
		JLabel endLabel = new JLabel("End Date:");
		endLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		panel.add(endLabel, gbc);

		gbc.gridx = 1; gbc.weightx = 1.0;
		endDateSpinner = createDateSpinner(false);
		panel.add(endDateSpinner, gbc);

		return panel;
	}

	/**
	 * Panel para sa export options (Print/Text File)
	 * Simple FlowLayout lang since konti lang components
	 */
	private JPanel createExportOptionsPanel() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
		panel.setBackground(Color.WHITE);
		panel.setBorder(createSectionBorder("Export Options"));

		// Label at dropdown para sa format selection
		JLabel formatLabel = new JLabel("Export Format:");
		formatLabel.setFont(new Font("Arial", Font.PLAIN, 12));

		String[] formats = {"Print", "Text File"};  // Available formats
		formatCombo = new JComboBox<>(formats);
		formatCombo.setPreferredSize(new Dimension(150, 25));  // Fixed size para di magmukhang weird

		panel.add(formatLabel);
		panel.add(formatCombo);

		return panel;
	}

	/**
	 * Helper method para consistent yung borders ng sections
	 * May title + padding para maganda tignan
	 */
	private Border createSectionBorder(String title) {
		// Create titled border with light gray line
		TitledBorder titledBorder = BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(BORDER_COLOR),
				title,
				TitledBorder.LEFT,
				TitledBorder.TOP,
				new Font("Arial", Font.PLAIN, 12)
				);

		// Add inner padding para di dikit components sa border
		return BorderFactory.createCompoundBorder(
				titledBorder,
				BorderFactory.createEmptyBorder(10, 10, 10, 10)
				);
	}

	/**
	 * Para sa dynamic report options depende sa category
	 * Nag-ge-generate ng checkboxes based sa available options
	 */
	private JPanel createReportOptionsPanel(String category) {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));  // Stack vertically
		panel.setBackground(Color.WHITE);
		panel.setBorder(createSectionBorder("Report Options"));

		// Store reference para ma-access later sa ibang methods
		this.optionsPanel = panel;

		// Kunin muna options para sa category na to
		String[] options = getOptionsForCategory(category);

		// Generate checkbox for each option
		for (String option : options) {
			JCheckBox checkBox = new JCheckBox(option);
			checkBox.setSelected(true);  // Checked by default
			checkBox.setFont(new Font("Arial", Font.PLAIN, 12));
			checkBox.setBackground(Color.WHITE);

			// Wrap sa panel para aligned sa left properly
			JPanel checkBoxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
			checkBoxPanel.setBackground(Color.WHITE);
			checkBoxPanel.add(checkBox);

			panel.add(checkBoxPanel);
			panel.add(Box.createVerticalStrut(5));  // Spacing between checkboxes
		}

		return panel;
	}

	/**
	 * Dito na-de-define lahat ng possible options per category
	 * Madali lang mag-add ng bagong options dito kung kailangan
	 */
	private String[] getOptionsForCategory(String category) {
		// Switch case para sa different report categories
		switch (category) {
		case ReportConstants.COMPUTER_HEALTH:
			// Options para sa health monitoring ng computers
			return new String[]{
					"Include Hardware Status",      // CPU, RAM, etc
					"Include Software Status",      // OS, installed apps
					"Include Warranty Information", // Coverage details
					"Include Usage Statistics",     // Uptime, load
					"Show Issue History",          // Past problems
					"Show Maintenance Records"      // Regular maintenance
			};

		case ReportConstants.LAB_USAGE:
			// Para sa lab utilization tracking
			return new String[]{
					"Include Session Details",      // Individual sessions
					"Show User Statistics",         // User counts
					"Include Purpose Analysis",     // Usage purposes
					"Show Utilization Rates",       // Usage percentage
					"Include Time-based Analysis",  // Peak hours
					"Show Capacity Statistics"      // Max vs actual usage
			};

		case ReportConstants.MAINTENANCE:
			// Maintenance related options
			return new String[]{
					"Show Cost Analysis",           // Gastos breakdown
					"Include Related Issues",       // Connected problems
					"Show Technician Details",      // Sino nag-ayos
					"Include Maintenance Types",    // Preventive/Corrective
					"Show Lab Distribution",        // Per lab stats
					"Include Status Updates"        // Current status
			};

			// Similar pattern for other categories...
			// Dinagdag ko lang comments sa first 3 para di masyadong mahaba
			// Pero same logic applies sa remaining categories

		case ReportConstants.SOFTWARE:
			return new String[]{
					"Show License Details",
					"Include Installation Statistics",
					"Show Lab Distribution",
					"Include Version Information",
					"Show Expiry Dates",
					"Include Usage Analytics"
			};

		case ReportConstants.USER_ACTIVITY:
			return new String[]{
					"Include Session Duration",
					"Show Lab Access Patterns",
					"Include Purpose Analysis",
					"Show Computer Usage",
					"Include Role-based Analytics",
					"Show Time Distribution"
			};

		case ReportConstants.RESOURCE_PLANNING:
			return new String[]{
					"Show Capacity Analysis",
					"Include Equipment Status",
					"Show Software Distribution",
					"Include User Load Statistics",
					"Show Maintenance Status",
					"Include Utilization Metrics"
			};

		case ReportConstants.FINANCIAL:
			return new String[]{
					"Show Maintenance Costs",
					"Include Cost Distribution",
					"Show Software Licensing Costs",
					"Include Cost per Lab",
					"Show Preventive vs Corrective Costs",
					"Include Budget Analysis"
			};

		case ReportConstants.SECURITY:
			return new String[]{
					"Include Login Patterns",
					"Show Access Distribution", 
					"Include Session Duration",
					"Show Lab-wise Access",
					"Include Role-based Analysis",
					"Show Purpose Analysis"
			};

		case ReportConstants.EQUIPMENT:
			return new String[]{
					"Show Age Analysis",
					"Include Maintenance History",
					"Show Cost History",
					"Include Warranty Status",
					"Show Performance Metrics",
					"Include Issue History"
			};

		case ReportConstants.CUSTOM:
			return new String[]{
					"Include Basic Statistics",
					"Show Detailed Analysis",
					"Include Historical Data",
					"Show Trends",
					"Include Cross-sectional Analysis",
					"Show Custom Metrics"
			};

		default:
			throw new IllegalArgumentException("Unknown report category: " + category);
		}
	}

	/**
	 * Generate at Cancel buttons sa bottom ng dialog
	 * Right-aligned sila para consistent sa standard UI patterns
	 */
	private JPanel createButtonPanel(JDialog dialog, String category) {
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		buttonPanel.setBackground(Color.WHITE);
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

		// Generate button - main action
		JButton generateButton = new JButton("Generate");
		styleButton(generateButton, BUTTON_COLOR);  // Blue button
		generateButton.setPreferredSize(new Dimension(100, 35));
		generateButton.addActionListener(e -> handleGenerateButtonClick(dialog, category));

		// Cancel button - secondary action
		JButton cancelButton = new JButton("Cancel");
		styleButton(cancelButton, CANCEL_BUTTON_COLOR);  // Gray button
		cancelButton.setPreferredSize(new Dimension(100, 35));
		cancelButton.addActionListener(e -> dialog.dispose());

		buttonPanel.add(generateButton);
		buttonPanel.add(cancelButton);

		return buttonPanel;
	}

	/**
	 * Para consistent yung styling ng buttons
	 * Flat design - walang border, may hover effect
	 */
	private void styleButton(JButton button, Color color) {
		button.setPreferredSize(new Dimension(150, 35));
		button.setBackground(color);
		button.setForeground(Color.WHITE);
		button.setFocusPainted(false);     // Wag ipakita focus border
		button.setBorderPainted(false);     // Flat design
		button.setFont(new Font("Arial", Font.BOLD, 12));
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));  // Hand cursor on hover
	}

	/**
	 * Creates date spinner with proper formatting
	 * May option kung first or last day ng month ang default
	 */
	private JSpinner createDateSpinner(boolean firstDay) {
		Calendar calendar = Calendar.getInstance();

		// Set date based sa parameter
		if (firstDay) {
			calendar.set(Calendar.DAY_OF_MONTH, 1);  // First day
		} else {
			calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));  // Last day
		}

		// Reset time to midnight para accurate comparison
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);

		// Setup spinner model
		SpinnerDateModel model = new SpinnerDateModel(
				calendar.getTime(),        // Initial value
				null,                     // No min date
				null,                     // No max date
				Calendar.DAY_OF_MONTH     // Increment by day
				);

		JSpinner spinner = new JSpinner(model);
		spinner.setEditor(new JSpinner.DateEditor(spinner, DATE_FORMAT));
		spinner.setPreferredSize(new Dimension(150, 25));

		return spinner;
	}

	/**
	 * Handler for Generate button click
	 * Validates inputs muna bago i-generate yung report
	 */
	private void handleGenerateButtonClick(JDialog dialog, String category) {
		if (validateInputs()) {
			// Save values bago i-close dialog
			startDate = (Date) startDateSpinner.getValue();
			endDate = (Date) endDateSpinner.getValue();
			exportFormat = (String) formatCombo.getSelectedItem();
			dialog.dispose();
			executeReportGeneration(category);
		}
	}

	/**
	 * Basic validation ng dates
	 * Check kung may laman at kung valid yung range
	 */
	private boolean validateInputs() {
		startDate = (Date) startDateSpinner.getValue();
		endDate = (Date) endDateSpinner.getValue();

		if (startDate == null || endDate == null) {
			showError("Please select both start and end dates");
			return false;
		}

		if (startDate.after(endDate)) {
			showError("Start date must be before end date");
			return false;
		}

		return true;
	}

	/**
	 * Main method para sa report generation
	 * Dito na mangyayari yung actual fetching ng data at creation ng preview
	 */
	private void executeReportGeneration(String category) {
		try {
			// Get latest values from spinners
			startDate = (Date) startDateSpinner.getValue();
			endDate = (Date) endDateSpinner.getValue();

			// Reset muna options map
			reportOptions.clear();

			// Collect lahat ng selected checkboxes
			// Note: Medyo tricky to kasi nested yung components
			Component[] components = optionsPanel.getComponents();
			for (Component comp : components) {
				if (comp instanceof JPanel) {
					// Each checkbox kasi nasa sariling panel
					Component[] subComps = ((JPanel) comp).getComponents();
					for (Component subComp : subComps) {
						if (subComp instanceof JCheckBox) {
							JCheckBox checkBox = (JCheckBox) subComp;
							reportOptions.put(checkBox.getText(), checkBox.isSelected());
						}
					}
				}
			}

			// Fetch data from DB then show preview
			ResultSet data = reportDAO.fetchReportData(category, startDate, endDate, reportOptions);
			showReportPreview(category, data);
		} catch (Exception e) {
			handleReportGenerationError(e);
		}
	}

	/**
	 * Preview window para sa generated report
	 * May options summary sa taas at exportable table sa baba
	 */
	private void showReportPreview(String category, ResultSet data) throws SQLException {
		JFrame reportFrame = createReportFrame(category);

		// Header panel para sa summary ng selected options
		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(Color.WHITE);
		headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Create summary ng selected options
		// Ginawang HTML format para maganda formatting
		StringBuilder optionsSummary = new StringBuilder("<html><b>Selected Options:</b><br>");
		reportOptions.entrySet().stream()
		.filter(Map.Entry::getValue)  // Get selected lang
		.forEach(entry -> optionsSummary.append("• ").append(entry.getKey()).append("<br>"));
		optionsSummary.append("</html>");

		JLabel optionsLabel = new JLabel(optionsSummary.toString());
		optionsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		headerPanel.add(optionsLabel, BorderLayout.WEST);

		reportFrame.add(headerPanel, BorderLayout.NORTH);

		// Create table para sa actual data
		DefaultTableModel model = createTableModelFromResultSet(data);
		JTable reportTable = createStyledTable(model);

		// Wrap table in scrollpane para sa pagination
		JScrollPane scrollPane = new JScrollPane(reportTable);
		scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
		reportFrame.add(scrollPane, BorderLayout.CENTER);

		// Export button sa bottom
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton exportButton = createExportButton(reportTable, model);
		buttonPanel.add(exportButton);
		reportFrame.add(buttonPanel, BorderLayout.SOUTH);

		reportFrame.setVisible(true);
	}

	/**
	 * Helper method para sa report preview window
	 * Basic setup lang ng JFrame with proper size
	 */
	private JFrame createReportFrame(String category) {
		JFrame frame = new JFrame("Report Preview - " + category);
		frame.setSize(1000, 600);         // Fixed size muna
		frame.setLocationRelativeTo(null); // Center sa screen
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		return frame;
	}

	/**
	 * Para sa styling ng report table
	 * May zebra striping + proper spacing + responsive columns
	 */
	private JTable createStyledTable(DefaultTableModel model) {
		JTable table = new JTable(model);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);  // One row lang pwede i-select
		table.getTableHeader().setReorderingAllowed(false);          // Lock column order
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);     // Responsive columns
		table.setRowHeight(35);                                      // Proper row height
		table.setShowGrid(true);
		table.setGridColor(BORDER_COLOR);

		// Style ng header - blue background with white text
		JTableHeader header = table.getTableHeader();
		header.setBackground(BUTTON_COLOR);
		header.setForeground(Color.WHITE);
		header.setFont(new Font("Arial", Font.BOLD, 12));
		header.setPreferredSize(new Dimension(header.getWidth(), 35));

		// Custom renderer para sa cells
		DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = -3453172388343576085L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value,
						isSelected, hasFocus, row, column);

				// Zebra striping - alternate white at light gray
				if (!isSelected) {
					c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 249, 249));
				}
				setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));  // Cell padding
				return c;
			}
		};
		table.setDefaultRenderer(Object.class, cellRenderer);

		return table;
	}

	/**
	 * Export button na mag-ha-handle ng Print at Text file export
	 */
	private JButton createExportButton(JTable table, DefaultTableModel model) {
		JButton button = new JButton("Export " + exportFormat);
		styleButton(button, BUTTON_COLOR);
		button.addActionListener(e -> {
			if ("Print".equals(exportFormat)) {
				printReport(table);
			} else {
				exportToTextFile(model);
			}
		});
		return button;
	}

	/**
	 * Print functionality ng report
	 * May proper error handling at centered print dialog
	 */
	private void printReport(JTable table) {
		PrinterJob job = PrinterJob.getPrinterJob();
		job.setPrintable(table.getPrintable(JTable.PrintMode.FIT_WIDTH, null, null));

		// Listener para i-center yung print dialog
		WindowListener windowListener = new WindowAdapter() {
			public void windowOpened(WindowEvent e) {
				Window window = e.getWindow();
				if (window instanceof Dialog && ((Dialog) window).getTitle().contains("Print")) {
					// Get screen size para sa centering
					Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();

					// Center the dialog
					int x = (screenSize.width - window.getWidth()) / 2;
					int y = (screenSize.height - window.getHeight()) / 2;
					window.setLocation(x, y);

					// Remove listener after centering
					window.removeWindowListener(this);
				}
			}
		};

		// Add listener para sa new windows
		Toolkit.getDefaultToolkit().addAWTEventListener(
				event -> {
					if (event instanceof WindowEvent) {
						WindowEvent windowEvent = (WindowEvent) event;
						if (windowEvent.getID() == WindowEvent.WINDOW_OPENED) {
							Window window = windowEvent.getWindow();
							if (window instanceof Dialog && !window.getWindowListeners().equals(windowListener)) {
								window.addWindowListener(windowListener);
							}
						}
					}
				},
				AWTEvent.WINDOW_EVENT_MASK
				);

		// Show print dialog at execute printing
		PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
		if (job.printDialog(attributes)) {
			try {
				job.print();
			} catch (PrinterException e) {
				showError("Error printing report: " + e.getMessage());
			}
		}

		// Cleanup - remove event listener
		Toolkit.getDefaultToolkit().removeAWTEventListener(
				Toolkit.getDefaultToolkit().getAWTEventListeners()[0]
				);
	}

	/**
	 * Para sa pag-export ng report as text file
	 * Opens file chooser tapos writes table data as tab-separated
	 */
	private void exportToTextFile(DefaultTableModel model) {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setSelectedFile(new File("report.txt"));  // Default filename

		if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
			try (PrintWriter writer = new PrintWriter(fileChooser.getSelectedFile())) {
				writeModelToFile(model, writer);
				showSuccess("Report exported successfully!");
			} catch (IOException e) {
				showError("Error exporting report: " + e.getMessage());
			}
		}
	}

	/**
	 * Helper method para sa actual writing ng data to file
	 * Tab-separated format para madaling i-open sa Excel
	 */
	private void writeModelToFile(DefaultTableModel model, PrintWriter writer) {
		// Write headers muna
		for (int i = 0; i < model.getColumnCount(); i++) {
			writer.print(model.getColumnName(i) + "\t");
		}
		writer.println();

		// Then write yung actual data
		for (int i = 0; i < model.getRowCount(); i++) {
			for (int j = 0; j < model.getColumnCount(); j++) {
				writer.print(model.getValueAt(i, j) + "\t");
			}
			writer.println();
		}
	}

	/**
	 * Converts ResultSet to TableModel
	 * With proper formatting ng dates at column names
	 */
	private DefaultTableModel createTableModelFromResultSet(ResultSet rs) throws SQLException {
		ResultSetMetaData metaData = rs.getMetaData();
		int columnCount = metaData.getColumnCount();

		// Get column names muna
		Vector<String> columnNames = new Vector<>();
		for (int i = 1; i <= columnCount; i++) {
			columnNames.add(formatColumnName(metaData.getColumnName(i)));
		}

		// Then process rows
		Vector<Vector<Object>> data = new Vector<>();
		while (rs.next()) {
			Vector<Object> row = new Vector<>();
			for (int i = 1; i <= columnCount; i++) {
				Object value = rs.getObject(i);
				// Format dates properly
				if (value instanceof Timestamp) {
					value = new java.text.SimpleDateFormat(DATE_FORMAT + " HH:mm:ss")
							.format((Timestamp) value);
				} else if (value instanceof Date) {
					value = new java.text.SimpleDateFormat(DATE_FORMAT)
							.format((Date) value);
				}
				row.add(value);
			}
			data.add(row);
		}

		return new DefaultTableModel(data, columnNames);
	}

	/**
	 * Helper para gawing readable yung column names
	 * Converts underscore to space at uppercase
	 */
	private String formatColumnName(String columnName) {
		return columnName.replace('_', ' ').toUpperCase();
	}

	/**
	 * Error message dialog with proper styling
	 */
	private void showError(String message) {
		JOptionPane.showMessageDialog(null,
				message,
				"Error",
				JOptionPane.ERROR_MESSAGE);
	}

	/**
	 * Success message dialog
	 */
	private void showSuccess(String message) {
		JOptionPane.showMessageDialog(null,
				message,
				"Success",
				JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Central error handler for report generation
	 * Shows error message at prints stack trace
	 */
	private void handleReportGenerationError(Exception e) {
		showError("Error generating report: " + e.getMessage());
		e.printStackTrace();
	}

	// Standard getters/setters
	// Deep copy para sa Map para iwas bugs
	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public Date getEndDate() {
		return endDate;
	}

	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}

	public String getExportFormat() {
		return exportFormat;
	}

	public void setExportFormat(String exportFormat) {
		this.exportFormat = exportFormat;
	}

	public Map<String, Boolean> getReportOptions() {
		return new HashMap<>(reportOptions);  // Return copy
	}

	public void setReportOptions(Map<String, Boolean> reportOptions) {
		this.reportOptions = new HashMap<>(reportOptions);  // Store copy
	}
}