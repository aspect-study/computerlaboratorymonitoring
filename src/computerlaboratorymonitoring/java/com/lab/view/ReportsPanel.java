package computerlaboratorymonitoring.java.com.lab.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import computerlaboratorymonitoring.java.com.lab.view.report.ReportGenerator;

//Panel para sa reports functionality ng system natin pre
public class ReportsPanel extends JPanel {
// Serial version ID - required lang to sa Java
private static final long serialVersionUID = -2509218362255007874L;

// Main components natin
private JPanel mainContent;        // Dito lalagay yung content
private CardLayout cardLayout;     // Para sa switching ng different views

// Constructor
public ReportsPanel() {
    setLayout(new BorderLayout());
    initComponents();  // Initialize agad lahat ng components
}

// Initialize lahat ng UI components
private void initComponents() {
    // Gawa muna ng header sa taas
    JPanel headerPanel = createHeaderPanel();
    add(headerPanel, BorderLayout.NORTH);

    // Setup ng main content area with card layout para madaling mag-switch ng views
    cardLayout = new CardLayout();
    mainContent = new JPanel(cardLayout);

    // Create yung main categories panel (parang menu)
    JPanel categoriesPanel = createCategoriesPanel();
    mainContent.add(categoriesPanel, "CATEGORIES");  // "CATEGORIES" yung key natin for switching

    // Add na yung main content with scrolling capability
    add(new JScrollPane(mainContent), BorderLayout.CENTER);
}

// Para sa header panel na may title
private JPanel createHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(new Color(44, 62, 80));  // Dark blue background
    headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));  // Padding

    // Title setup
    JLabel titleLabel = new JLabel("Reports");
    titleLabel.setFont(new Font("Arial", Font.BOLD, 24));  // Malaking font
    titleLabel.setForeground(Color.WHITE);                 // White text
    headerPanel.add(titleLabel, BorderLayout.WEST);

    return headerPanel;
}

// Para sa main categories panel pre - dito yung list ng lahat ng report types
private JPanel createCategoriesPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(Color.WHITE);
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 10, 10, 10);  // Spacing
    gbc.fill = GridBagConstraints.HORIZONTAL;  // Para full width yung cards

    // Array ng lahat ng report categories natin pre
    // First element = title, second = description
    String[][] categories = {
        // Computer status at health monitoring
        {"Computer Health and Status", "Status overview, warranty tracking, software compliance, utilization rates"},
        
        // Lab usage analytics para sa planning
        {"Laboratory Usage Analytics", "Occupancy patterns, purpose analysis, user type statistics"},
        
        // Para sa maintenance tracking
        {"Maintenance and Issues", "Resolution times, common issues, maintenance costs, schedules"},
        
        // Software management reporting
        {"Software Management", "License expiry tracking, distribution analysis, usage patterns"},
        
        // User activity monitoring
        {"User Activity", "Access logs, student engagement, technician performance"},
        
        // Resource planning tools
        {"Resource Planning", "Capacity utilization, resource allocation, upgrade requirements"},
        
        // Financial analysis reports
        {"Financial Reports", "Maintenance costs, investment planning, license cost analysis"},
        
        // Security at compliance tracking
        {"Security and Compliance", "Access control, software compliance, network security"},
        
        // Equipment lifecycle analysis
        {"Equipment Lifecycle", "Age analysis, replacement planning, performance trends"},
        
        // Para sa custom reports na specific sa needs
        {"Custom Reports", "Cross-laboratory comparison, date range analysis, department-specific"}
    };

 // Loop through categories para gumawa ng cards
    int row = 0;
    for (String[] category : categories) {
       JPanel cardPanel = createReportCard(category[0], category[1]);
       gbc.gridy = row++;         // Sunod-sunod na rows
       gbc.gridx = 0;            // Start sa leftmost
       gbc.gridwidth = GridBagConstraints.REMAINDER;  // Full width
       panel.add(cardPanel, gbc);
    }

    return panel;
    }

    // Method para gumawa ng magandang card para sa bawat report category
    private JPanel createReportCard(String title, String description) {
       JPanel card = new JPanel(new BorderLayout(10, 5));  // May spacing between components
       card.setBackground(Color.WHITE);
       
       // Double border - outer line tas may padding sa loob
       card.setBorder(BorderFactory.createCompoundBorder(
           BorderFactory.createLineBorder(new Color(200, 200, 200), 1),  // Light gray border
           BorderFactory.createEmptyBorder(15, 15, 15, 15)               // Inner padding
       ));

       // Title ng card
       JLabel titleLabel = new JLabel(title);
       titleLabel.setFont(new Font("Arial", Font.BOLD, 16));     // Malaking bold text
       card.add(titleLabel, BorderLayout.NORTH);

       // Description - naka-wrap yung text para hindi sobrang haba
       JLabel descLabel = new JLabel("<html><body style='width: 300px'>" + description + "</body></html>");
       descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
       descLabel.setForeground(new Color(100, 100, 100));       // Gray text para subtle
       card.add(descLabel, BorderLayout.CENTER);

       // Generate Report button sa right side
       JButton generateButton = new JButton("Generate Report");
       styleButton(generateButton);   // Apply consistent button style
       card.add(generateButton, BorderLayout.EAST);

       // Hover effect para sa buong card
       card.addMouseListener(new MouseAdapter() {
           @Override
           public void mouseEntered(MouseEvent e) {
               card.setBackground(new Color(245, 245, 245));  // Light gray pag hover
           }

           @Override
           public void mouseExited(MouseEvent e) {
               card.setBackground(Color.WHITE);              // Back to white pag wala na
           }
       });

       // Click handler para sa button
       generateButton.addActionListener(e -> handleReportGeneration(title));

       return card;
    }

    // Para consistent yung style ng buttons
    private void styleButton(JButton button) {
       button.setBackground(new Color(52, 152, 219));    // Blue background
       button.setForeground(Color.WHITE);                // White text
       button.setFocusPainted(false);                    // No focus border
       button.setBorderPainted(false);                   // No border
       button.setFont(new Font("Arial", Font.BOLD, 12)); // Bold text
       button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Hand cursor para clickable

       // Hover effect para sa button
       button.addMouseListener(new MouseAdapter() {
           @Override
           public void mouseEntered(MouseEvent e) {
               button.setBackground(new Color(41, 128, 185));  // Darker blue pag hover
           }

           @Override
           public void mouseExited(MouseEvent e) {
               button.setBackground(new Color(52, 152, 219)); // Back to normal blue
           }
       });
    }

    // Para sa pag-handle ng report generation
    private void handleReportGeneration(String reportCategory) {
       // Dito yung logic para mag-generate ng report based sa category
       ReportGenerator generator = new ReportGenerator();
       generator.generateReport(reportCategory);
    }
}
