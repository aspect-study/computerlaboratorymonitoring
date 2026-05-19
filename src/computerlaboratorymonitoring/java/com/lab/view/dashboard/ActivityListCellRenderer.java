package computerlaboratorymonitoring.java.com.lab.view.dashboard;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

/**
 * Pre, eto yung renderer para sa activity list natin
 * Para madali makita ng user yung mga nangyayari sa system
 * Check mo pre, naka-color coding kada activity type!
 */
public class ActivityListCellRenderer extends DefaultListCellRenderer {
    
	private static final long serialVersionUID = 7452159466808405616L;
	// Color coding for different user activities
    private static final Color LOGIN_COLOR = new Color(46, 204, 113);        // Green for success
    private static final Color MAINTENANCE_COLOR = new Color(52, 152, 219);  // Blue for routine tasks
    private static final Color ISSUE_COLOR = new Color(231, 76, 60);         // Red for alerts
    private static final Color UPDATE_COLOR = new Color(155, 89, 182);       // Purple for changes
    private static final Color DEFAULT_COLOR = new Color(52, 73, 94);        // Dark gray for others

    public ActivityListCellRenderer() {
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        setFont(new Font("Arial", Font.PLAIN, 12));
    }

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, 
            int index, boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        
        String text = value.toString();
        setText(text);

        // Determine background color based on activity type
        Color backgroundColor = getActivityColor(text.toLowerCase());
        Color textColor = Color.WHITE;

        // Darken background when selected
        if (isSelected) {
            backgroundColor = backgroundColor.darker();
        }

        setBackground(backgroundColor);
        setForeground(textColor);

        return this;
    }

    private Color getActivityColor(String activity) {
        if (activity.contains("login") || activity.contains("logout")) {
            return LOGIN_COLOR;
        }
        else if (activity.contains("maintenance")) {
            return MAINTENANCE_COLOR;
        }
        else if (activity.contains("issue") || activity.contains("problem")) {
            return ISSUE_COLOR;
        }
        else if (activity.contains("update") || activity.contains("modified")) {
            return UPDATE_COLOR;
        }
        return DEFAULT_COLOR;
    }
}