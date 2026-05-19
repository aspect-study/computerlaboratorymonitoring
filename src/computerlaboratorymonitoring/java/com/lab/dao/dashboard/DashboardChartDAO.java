package computerlaboratorymonitoring.java.com.lab.dao.dashboard;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import computerlaboratorymonitoring.java.com.lab.model.LabUsageData;
import computerlaboratorymonitoring.java.com.lab.model.MaintenanceData;
import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

public class DashboardChartDAO {

	/**
	 * Pre, eto yung method para makuha yung usage ng labs
	 * Returns total hours per lab for the past 7 days
	 */
	public static List<LabUsageData> getLaboratoryUsage() {
	    List<LabUsageData> usageData = new ArrayList<>();

	    // Medyo complex query to pero basically:
	    // - Kunin total hours ng each lab
	    // - May LEFT JOIN kasi need din yung labs na walang usage
	    // - Past 7 days lang yung data na need
	    String query = """
	    SELECT 
	        l.lab_name,
	        COALESCE(SUM(
	            TIMESTAMPDIFF(HOUR, ul.login_time, 
	            COALESCE(ul.logout_time, NOW()))
	        ), 0) as total_hours
	    FROM laboratories l
	    LEFT JOIN computers c ON l.lab_id = c.lab_id 
	    LEFT JOIN usage_logs ul ON c.computer_id = ul.computer_id
	    WHERE ul.login_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) 
	    GROUP BY l.lab_name, l.lab_id
	    ORDER BY total_hours DESC
	    """;

	    // Try-with-resources para auto-close
	    try (Connection conn = DatabaseConnection.getConnection();
	         Statement stmt = conn.createStatement();
	         ResultSet rs = stmt.executeQuery(query)) {

	        while (rs.next()) {
	            usageData.add(new LabUsageData(
	                rs.getString("lab_name"),
	                rs.getInt("total_hours")
	            ));
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();// Pag may error, print stack trace muna
	    }

	    return usageData;
	}

	/**
	 * Eto naman yung maintenance history
	 * Pinapalabas yung count ng preventive at corrective maintenance per day
	 * for the past month
	 */
	public static List<MaintenanceData> getMaintenanceHistory() {
	    List<MaintenanceData> maintenanceData = new ArrayList<>();

	    // Ginawa kong daily view instead of monthly
	    // Para mas detailed yung reporting
	    String query = """
	    SELECT
	        DATE_FORMAT(MIN(maintenance_date), '%d %b') as month,
	        SUM(CASE WHEN maintenance_type = 'Preventive' THEN 1 ELSE 0 END) as preventive_count,
	        SUM(CASE WHEN maintenance_type = 'Corrective' THEN 1 ELSE 0 END) as corrective_count
	    FROM (
	        SELECT 
	            maintenance_date,
	            maintenance_type,
	            DATE(maintenance_date) as day_group
	        FROM maintenance_records
	        WHERE maintenance_date >= DATE_SUB(NOW(), INTERVAL 1 MONTH)
	    ) AS subquery
	    GROUP BY day_group
	    ORDER BY day_group ASC
	    """;

	    // Same lang din dito, try-with-resources para walang leak
	    try (Connection conn = DatabaseConnection.getConnection();
	         Statement stmt = conn.createStatement();
	         ResultSet rs = stmt.executeQuery(query)) {

	        while (rs.next()) {
	            maintenanceData.add(new MaintenanceData(
	                rs.getString("month"),
	                rs.getInt("preventive_count"),
	                rs.getInt("corrective_count")
	            ));
	        }

	    } catch (SQLException e) {
	        e.printStackTrace(); // Pag may error, print stack trace muna
	    }

	    return maintenanceData;
	}
}