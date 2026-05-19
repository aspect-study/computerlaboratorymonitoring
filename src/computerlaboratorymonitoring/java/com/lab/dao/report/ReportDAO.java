package computerlaboratorymonitoring.java.com.lab.dao.report;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;

/**
 * Hey team! This is our main report generator for the lab monitoring system.
 * Super useful for admin stuff like checking computer status, usage stats, etc.
 * 
 * Pls make sure to handle exceptions properly when using this ha.
 * Check mo muna if may connection before fetching data.
 * 
 * Pro tip: Most methods dito may options parameter for customization
 * Para hindi na kailangan gumawa ng separate methods for each variation
 */
public class ReportDAO {

	/**
	 * Main method to get report data. Medyo complex pero don't worry!
	 * 
	 * @param category - Type of report (check ReportConstants for choices)
	 * @param startDate - Start date ng period na gusto mo
	 * @param endDate - End date ng period
	 * @param options - Mga additional settings para sa report
	 * @throws SQLException - Pag may problem sa DB connection or query
	 */
	public ResultSet fetchReportData(String category, Date startDate, Date endDate, Map<String, Boolean> options) throws SQLException {
		// Pre-game setup muna tayo
		StringBuilder sql = new StringBuilder();
		List<Object> parameters = new ArrayList<>();

		// Dito napupunta yung different types ng report
		// Para organized at hindi magulo
		switch (category) {
		case ReportConstants.COMPUTER_HEALTH:
			buildComputerHealthQuery(sql, options, startDate, endDate, parameters);
			break;
		case ReportConstants.LAB_USAGE:
			buildLabUsageQuery(sql, options, startDate, endDate, parameters);
			break;
		case ReportConstants.MAINTENANCE:
			buildMaintenanceQuery(sql, options, startDate, endDate, parameters);
			break;
		case ReportConstants.SOFTWARE:
			buildSoftwareQuery(sql, options, startDate, endDate, parameters);
			break;
		case ReportConstants.USER_ACTIVITY:
			buildUserActivityQuery(sql, options, startDate, endDate, parameters);
			break;
		case ReportConstants.RESOURCE_PLANNING:
			buildResourcePlanningQuery(sql, options, startDate, endDate, parameters);
			break;
		case ReportConstants.FINANCIAL:
			buildFinancialQuery(sql, options, startDate, endDate, parameters);
			break;
		case ReportConstants.SECURITY:
			buildSecurityQuery(sql, options, startDate, endDate, parameters);
			break;
		case ReportConstants.EQUIPMENT:
			buildEquipmentQuery(sql, options, startDate, endDate, parameters);
			break;
		case ReportConstants.CUSTOM:
			buildCustomQuery(sql, options, startDate, endDate, parameters);
			break;
		default:
			throw new IllegalArgumentException("Pre, mali ata yung category: " + category);
		}

		// DB connection stuff
		Connection conn = DatabaseConnection.getConnection();
		PreparedStatement stmt = conn.prepareStatement(sql.toString());

		// Set parameters - need to convert Date to sql.Date
		for (int i = 0; i < parameters.size(); i++) {
			if (parameters.get(i) instanceof Date) {
				stmt.setDate(i + 1, new java.sql.Date(((Date) parameters.get(i)).getTime()));
			} else {
				stmt.setObject(i + 1, parameters.get(i));
			}
		}

		return stmt.executeQuery();
	}

	/**
	 * Para sa computer health monitoring to par
	 * Checks kung ok pa ba yung PC or need na ng maintenance
	 * 
	 * Tip: Pwede mo i-join sa issues table kung gusto mo makita history
	 * Mostly ginagamit to ng IT staff para sa inventory at maintenance tracking
	 */
	private void buildComputerHealthQuery(StringBuilder sql, Map<String, Boolean> options, 
			Date startDate, Date endDate, List<Object> parameters) {
		// Basic info muna
		sql.append("SELECT DISTINCT c.hostname");

		// Kung gusto mo makita status ng hardware
		if (options.getOrDefault("Include Hardware Status", true)) {
			sql.append(", c.status, c.specifications");
		}

		// Para malaman kung expired na ba warranty
		if (options.getOrDefault("Include Warranty Information", true)) {
			sql.append(", c.purchase_date, c.warranty_expiry");
		}

		// Add mo kung may history ng sira
		if (options.getOrDefault("Show Issue History", true)) {
			sql.append(", (SELECT COUNT(*) FROM issues i2 WHERE i2.computer_id = c.computer_id) as issue_count");
		}

		// Maintenance history para alam kung ilang beses na naayos
		if (options.getOrDefault("Show Maintenance Records", true)) {
			sql.append(", (SELECT COUNT(*) FROM maintenance_records m2 WHERE m2.computer_id = c.computer_id) as maintenance_count");
		}

		// List ng installed software, useful to pag checking ng licenses
		if (options.getOrDefault("Include Software Status", true)) {
			sql.append(", GROUP_CONCAT(DISTINCT s.software_name) as installed_software");
		}

		sql.append(" FROM computers c");

		// Optional join sa software table
		if (options.getOrDefault("Include Software Status", true)) {
			sql.append(" LEFT JOIN computer_software cs ON c.computer_id = cs.computer_id");
			sql.append(" LEFT JOIN software_inventory s ON cs.software_id = s.software_id");
		}

		sql.append(" WHERE 1=1");
		if (startDate != null && endDate != null) {
			sql.append(" AND c.created_at BETWEEN ? AND ?");
			parameters.add(startDate);
			parameters.add(endDate);
		}

		sql.append(" GROUP BY c.computer_id, c.hostname");
	}

	/**
	 * Lab usage monitoring to pare
	 * Para malaman kung gaano ka-utilized yung lab
	 * 
	 * Useful to for scheduling classes at planning ng resources
	 */
	private void buildLabUsageQuery(StringBuilder sql, Map<String, Boolean> options, 
			Date startDate, Date endDate, List<Object> parameters) {
		sql.append("SELECT l.lab_name");

		// Basic session info
		if (options.getOrDefault("Include Session Details", true)) {
			sql.append(", COUNT(DISTINCT ul.log_id) as total_sessions");
		}

		// Para malaman kung ilan gumagamit
		if (options.getOrDefault("Show User Statistics", true)) {
			sql.append(", COUNT(DISTINCT ul.user_id) as unique_users");
		}

		// Average time spent sa lab
		if (options.getOrDefault("Include Time-based Analysis", true)) {
			sql.append(", CONCAT(FLOOR(AVG(TIMESTAMPDIFF(MINUTE, ul.login_time, ul.logout_time)) / 60), 'h ', ");
			sql.append("MOD(ROUND(AVG(TIMESTAMPDIFF(MINUTE, ul.login_time, ul.logout_time))), 60), 'm') as avg_session_duration");
		}

		// Para saan ginagamit yung lab
		if (options.getOrDefault("Include Purpose Analysis", true)) {
			sql.append(", GROUP_CONCAT(DISTINCT ul.purpose) as purposes");
		}

		// Gaano ka-utilized yung lab
		if (options.getOrDefault("Show Utilization Rates", true)) {
			sql.append(", ROUND((COUNT(DISTINCT ul.log_id) * 100.0 / l.capacity), 2) as utilization_rate");
		}

		// Basic capacity info
		if (options.getOrDefault("Show Capacity Statistics", true)) {
			sql.append(", l.capacity");
		}

		// Needed tables
		sql.append(" FROM laboratories l");
		sql.append(" LEFT JOIN computers c ON l.lab_id = c.lab_id");
		sql.append(" LEFT JOIN usage_logs ul ON c.computer_id = ul.computer_id");

		sql.append(" WHERE 1=1");
		if (startDate != null && endDate != null) {
			sql.append(" AND ul.login_time BETWEEN ? AND ?");
			parameters.add(startDate);
			parameters.add(endDate);
		}

		sql.append(" GROUP BY l.lab_id, l.lab_name");
	}

	/**
	 * Maintenance records query to
	 * Para sa tracking ng repairs at scheduled maintenance
	 * 
	 * Warning: Make sure updated lagi to para accurate ang planning
	 */
	private void buildMaintenanceQuery(StringBuilder sql, Map<String, Boolean> options, 
			Date startDate, Date endDate, List<Object> parameters) {
		sql.append("SELECT m.record_id, c.hostname, m.maintenance_date");

		// Magkano nagastos
		if (options.getOrDefault("Show Cost Analysis", true)) {
			sql.append(", m.cost");
		}

		// Connected issues para may context
		if (options.getOrDefault("Include Related Issues", true)) {
			sql.append(", (SELECT GROUP_CONCAT(issue_type) FROM issues WHERE computer_id = c.computer_id) as related_issues");
		}

		// Sino nag-ayos
		if (options.getOrDefault("Show Technician Details", true)) {
			sql.append(", u.full_name as technician_name");
		}

		// Anong klaseng maintenance
		if (options.getOrDefault("Include Maintenance Types", true)) {
			sql.append(", m.maintenance_type");
		}

		// Sa anong lab nangyari
		if (options.getOrDefault("Show Lab Distribution", true)) {
			sql.append(", l.lab_name");
		}

		// Current status
		if (options.getOrDefault("Include Status Updates", true)) {
			sql.append(", m.status");
		}

		sql.append(" FROM maintenance_records m");
		sql.append(" JOIN computers c ON m.computer_id = c.computer_id");
		sql.append(" JOIN laboratories l ON c.lab_id = l.lab_id");
		sql.append(" LEFT JOIN users u ON m.technician_id = u.user_id");

		sql.append(" WHERE 1=1");
		if (startDate != null && endDate != null) {
			sql.append(" AND m.maintenance_date BETWEEN ? AND ?");
			parameters.add(startDate);
			parameters.add(endDate);
		}

		sql.append(" ORDER BY m.maintenance_date DESC");
	}

	/**
	 * Software inventory query to pare
	 * Para ma-track yung licenses at installations
	 * 
	 * Heads up: Check mo palagi yung expiry dates ha
	 */
	private void buildSoftwareQuery(StringBuilder sql, Map<String, Boolean> options, 
			Date startDate, Date endDate, List<Object> parameters) {
		sql.append("SELECT s.software_name");

		// License details - importante to!
		if (options.getOrDefault("Show License Details", true)) {
			sql.append(", s.license_key, s.license_expiry");
		}

		// Ilan PCs may install
		if (options.getOrDefault("Include Installation Statistics", true)) {
			sql.append(", COUNT(cs.computer_id) as installation_count");
		}

		// Distribution per lab
		if (options.getOrDefault("Show Lab Distribution", true)) {
			sql.append(", GROUP_CONCAT(DISTINCT l.lab_name) as installed_labs");
		}

		// Version checking
		if (options.getOrDefault("Include Version Information", true)) {
			sql.append(", s.version");
		}

		// Expiry dates ulit, redundant pero minsan needed
		if (options.getOrDefault("Show Expiry Dates", true)) {
			sql.append(", s.license_expiry");
		}

		sql.append(" FROM software_inventory s");
		sql.append(" LEFT JOIN computer_software cs ON s.software_id = cs.software_id");
		sql.append(" LEFT JOIN computers c ON cs.computer_id = c.computer_id");
		sql.append(" LEFT JOIN laboratories l ON c.lab_id = l.lab_id");

		sql.append(" GROUP BY s.software_id, s.software_name");
	}

	/**
	 * User activity monitoring
	 * Para malaman sino at paano ginagamit yung labs
	 * 
	 * Tip: Useful to for identifying peak hours at scheduling
	 */
	private void buildUserActivityQuery(StringBuilder sql, Map<String, Boolean> options, 
			Date startDate, Date endDate, List<Object> parameters) {
		sql.append("SELECT u.full_name");

		// Average time per session
		if (options.getOrDefault("Include Session Duration", true)) {
			sql.append(", CONCAT(FLOOR(AVG(TIMESTAMPDIFF(MINUTE, ul.login_time, ul.logout_time)) / 60), 'h ', ");
			sql.append("MOD(ROUND(AVG(TIMESTAMPDIFF(MINUTE, ul.login_time, ul.logout_time))), 60), 'm') as avg_session_duration");
		}

		// Anong labs ginagamit
		if (options.getOrDefault("Show Lab Access Patterns", true)) {
			sql.append(", GROUP_CONCAT(DISTINCT l.lab_name) as labs_accessed");
		}

		// Para saan ginagamit
		if (options.getOrDefault("Include Purpose Analysis", true)) {
			sql.append(", GROUP_CONCAT(DISTINCT ul.purpose) as purposes");
		}

		// Ilang computers na nagamit
		if (options.getOrDefault("Show Computer Usage", true)) {
			sql.append(", COUNT(DISTINCT ul.computer_id) as computers_used");
		}

		// Role-based stats
		if (options.getOrDefault("Include Role-based Analytics", true)) {
			sql.append(", u.role");
		}

		sql.append(" FROM users u");
		sql.append(" LEFT JOIN usage_logs ul ON u.user_id = ul.user_id");
		sql.append(" LEFT JOIN computers c ON ul.computer_id = c.computer_id");
		sql.append(" LEFT JOIN laboratories l ON c.lab_id = l.lab_id");

		sql.append(" WHERE 1=1");
		if (startDate != null && endDate != null) {
			sql.append(" AND ul.login_time BETWEEN ? AND ?");
			parameters.add(startDate);
			parameters.add(endDate);
		}

		sql.append(" GROUP BY u.user_id, u.full_name");
	}

	/**
	 * Resource planning query
	 * Para sa long-term planning ng lab resources
	 * 
	 * Pro tip: Use this for budget proposals at equipment requests
	 */
	private void buildResourcePlanningQuery(StringBuilder sql, Map<String, Boolean> options, 
			Date startDate, Date endDate, List<Object> parameters) {
		sql.append("SELECT l.lab_name");

		// Basic capacity info
		if (options.getOrDefault("Show Capacity Analysis", true)) {
			sql.append(", l.capacity as total_capacity");
			sql.append(", COUNT(c.computer_id) as available_computers");
		}

		// Status breakdown ng equipment
		if (options.getOrDefault("Include Equipment Status", true)) {
			sql.append(", COUNT(CASE WHEN c.status = 'Working' THEN 1 END) as working_computers");
			sql.append(", COUNT(CASE WHEN c.status = 'Under Maintenance' THEN 1 END) as maintenance_computers");
			sql.append(", COUNT(CASE WHEN c.status = 'Out of Order' THEN 1 END) as out_of_order_computers");
		}

		// Software distribution check
		if (options.getOrDefault("Show Software Distribution", true)) {
			sql.append(", COUNT(DISTINCT cs.software_id) as installed_software_count");
		}

		// User load data
		if (options.getOrDefault("Include User Load Statistics", true)) {
			sql.append(", COUNT(DISTINCT ul.user_id) as unique_users");
		}

		sql.append(" FROM laboratories l");
		sql.append(" LEFT JOIN computers c ON l.lab_id = c.lab_id");
		sql.append(" LEFT JOIN computer_software cs ON c.computer_id = cs.computer_id");
		sql.append(" LEFT JOIN usage_logs ul ON c.computer_id = ul.computer_id");

		if (startDate != null && endDate != null) {
			sql.append(" AND (ul.login_time BETWEEN ? AND ? OR ul.login_time IS NULL)");
			parameters.add(startDate);
			parameters.add(endDate);
		}

		sql.append(" GROUP BY l.lab_id, l.lab_name");
	}

	/**
	 * Financial tracking query to par
	 * Para sa budget monitoring at forecasting
	 * 
	 * Important: Dapat accurate lahat ng costs dito kasi
	 * ginagamit to sa reporting sa admin
	 */
	private void buildFinancialQuery(StringBuilder sql, Map<String, Boolean> options, 
			Date startDate, Date endDate, List<Object> parameters) {
		sql.append("SELECT l.lab_name");

		// Maintenance costs tracking
		if (options.getOrDefault("Show Maintenance Costs", true)) {
			sql.append(", SUM(m.cost) as total_maintenance_cost");
		}

		// Software license costs
		if (options.getOrDefault("Show Software Licensing Costs", true)) {
			sql.append(", COUNT(DISTINCT cs.software_id) as licensed_software_count");
		}

		// Cost breakdown by maintenance type
		if (options.getOrDefault("Show Preventive vs Corrective Costs", true)) {
			sql.append(", SUM(CASE WHEN m.maintenance_type = 'Preventive' THEN m.cost ELSE 0 END) as preventive_cost");
			sql.append(", SUM(CASE WHEN m.maintenance_type = 'Corrective' THEN m.cost ELSE 0 END) as corrective_cost");
		}

		sql.append(" FROM laboratories l");
		sql.append(" LEFT JOIN computers c ON l.lab_id = c.lab_id");
		sql.append(" LEFT JOIN maintenance_records m ON c.computer_id = m.computer_id");
		sql.append(" LEFT JOIN computer_software cs ON c.computer_id = cs.computer_id");

		sql.append(" WHERE 1=1");
		if (startDate != null && endDate != null) {
			sql.append(" AND (m.maintenance_date BETWEEN ? AND ? OR m.maintenance_date IS NULL)");
			parameters.add(startDate);
			parameters.add(endDate);
		}

		sql.append(" GROUP BY l.lab_id, l.lab_name");
	}

	/**
	 * Security monitoring query
	 * Para sa tracking ng lab access at suspicious activities
	 * 
	 * Heads up: I-check mo regularly to for unusual patterns ha
	 * Report agad kung may nakita kang suspicious
	 */
	private void buildSecurityQuery(StringBuilder sql, Map<String, Boolean> options, 
			Date startDate, Date endDate, List<Object> parameters) {
		sql.append("SELECT DATE(ul.login_time) as access_date");

		// Login pattern analysis
		if (options.getOrDefault("Include Login Patterns", true)) {
			sql.append(", COUNT(ul.log_id) as login_count");
		}

		// Lab access distribution
		if (options.getOrDefault("Show Access Distribution", true)) {
			sql.append(", COUNT(DISTINCT l.lab_id) as labs_accessed");
		}

		// Role-based security analysis
		if (options.getOrDefault("Include Role-based Analysis", true)) {
			sql.append(", u.role");
			sql.append(", COUNT(DISTINCT u.user_id) as users_per_role");
		}

		// Purpose analysis
		if (options.getOrDefault("Show Purpose Analysis", true)) {
			sql.append(", GROUP_CONCAT(DISTINCT ul.purpose) as access_purposes");
		}

		sql.append(" FROM usage_logs ul");
		sql.append(" JOIN users u ON ul.user_id = u.user_id");
		sql.append(" JOIN computers c ON ul.computer_id = c.computer_id");
		sql.append(" JOIN laboratories l ON c.lab_id = l.lab_id");

		sql.append(" WHERE 1=1");
		if (startDate != null && endDate != null) {
			sql.append(" AND ul.login_time BETWEEN ? AND ?");
			parameters.add(startDate);
			parameters.add(endDate);
		}

		// Group by role kung kailangan
		if (options.getOrDefault("Include Role-based Analysis", true)) {
			sql.append(" GROUP BY DATE(ul.login_time), u.role");
		} else {
			sql.append(" GROUP BY DATE(ul.login_time)");
		}
		sql.append(" ORDER BY access_date DESC");
	}

	/**
	 * Equipment status at history
	 * Para sa detailed tracking ng bawat PC/equipment
	 * 
	 * Pro tip: Use this pag mag-audit ka ng inventory
	 * Or pag planning ng replacements/upgrades
	 */
	private void buildEquipmentQuery(StringBuilder sql, Map<String, Boolean> options, 
			Date startDate, Date endDate, List<Object> parameters) {
		sql.append("SELECT c.hostname");

		// Age analysis ng equipment
		if (options.getOrDefault("Show Age Analysis", true)) {
			sql.append(", TIMESTAMPDIFF(MONTH, c.purchase_date, CURRENT_DATE) as age_months");
		}

		// Maintenance history tracking
		if (options.getOrDefault("Include Maintenance History", true)) {
			sql.append(", COUNT(m.record_id) as maintenance_count");
			sql.append(", MAX(m.maintenance_date) as last_maintenance");
		}

		// Cost history tracking
		if (options.getOrDefault("Show Cost History", true)) {
			sql.append(", SUM(m.cost) as total_maintenance_cost");
		}

		// Warranty info
		if (options.getOrDefault("Include Warranty Status", true)) {
			sql.append(", c.warranty_expiry");
			sql.append(", CASE WHEN c.warranty_expiry > CURRENT_DATE THEN 'Valid' ELSE 'Expired' END as warranty_status");
		}

		// Performance metrics
		if (options.getOrDefault("Show Performance Metrics", true)) {
			sql.append(", COUNT(DISTINCT ul.log_id) as usage_count");
		}

		// Issue tracking
		if (options.getOrDefault("Include Issue History", true)) {
			sql.append(", COUNT(DISTINCT i.issue_id) as issue_count");
			sql.append(", (SELECT COUNT(*) FROM issues i2 WHERE i2.computer_id = c.computer_id AND i2.status = 'Open') as open_issues");
		}

		sql.append(" FROM computers c");
		sql.append(" LEFT JOIN maintenance_records m ON c.computer_id = m.computer_id");
		sql.append(" LEFT JOIN issues i ON c.computer_id = i.computer_id");
		sql.append(" LEFT JOIN usage_logs ul ON c.computer_id = ul.computer_id");

		sql.append(" WHERE 1=1");
		if (startDate != null && endDate != null) {
			sql.append(" AND (m.maintenance_date BETWEEN ? AND ? OR m.maintenance_date IS NULL)");
			parameters.add(startDate);
			parameters.add(endDate);
		}

		sql.append(" GROUP BY c.computer_id, c.hostname");
		sql.append(" ORDER BY c.hostname");
	}

	/**
	 * Custom query builder
	 * Para sa mga special reports na hindi covered ng ibang queries
	 * 
	 * Warning: Medyo mabigat to sa DB kasi maraming joins
	 * Iwasan mag-run during peak hours
	 */
	private void buildCustomQuery(StringBuilder sql, Map<String, Boolean> options, 
			Date startDate, Date endDate, List<Object> parameters) {
		sql.append("SELECT l.lab_name");

		// Basic stats muna
		if (options.getOrDefault("Include Basic Statistics", true)) {
			sql.append(", COUNT(DISTINCT c.computer_id) as total_computers");
			sql.append(", COUNT(DISTINCT ul.user_id) as total_users");
			sql.append(", COUNT(DISTINCT ul.log_id) as total_sessions");
		}

		// Detailed analysis ng equipment status
		if (options.getOrDefault("Show Detailed Analysis", true)) {
			sql.append(", COUNT(DISTINCT CASE WHEN c.status = 'Working' THEN c.computer_id END) as working_computers");
			sql.append(", COUNT(DISTINCT CASE WHEN c.status = 'Under Maintenance' THEN c.computer_id END) as maintenance_computers");
			sql.append(", COUNT(DISTINCT CASE WHEN c.status = 'Out of Order' THEN c.computer_id END) as broken_computers");
		}

		// Historical data analysis
		if (options.getOrDefault("Include Historical Data", true)) {
			sql.append(", COUNT(DISTINCT m.record_id) as maintenance_records");
			sql.append(", COUNT(DISTINCT i.issue_id) as total_issues");
		}

		// Trend analysis
		if (options.getOrDefault("Show Trends", true)) {
			sql.append(", COUNT(DISTINCT cs.software_id) as installed_software");
			sql.append(", ROUND(AVG(TIMESTAMPDIFF(MINUTE, ul.login_time, ul.logout_time)), 2) as avg_session_minutes");
		}

		// Cross-sectional analysis for deeper insights
		if (options.getOrDefault("Include Cross-sectional Analysis", true)) {
			sql.append(", GROUP_CONCAT(DISTINCT ul.purpose) as usage_purposes");
			sql.append(", COUNT(DISTINCT CASE WHEN u.role = 'Student' THEN u.user_id END) as student_users");
			sql.append(", COUNT(DISTINCT CASE WHEN u.role = 'Instructor' THEN u.user_id END) as instructor_users");
		}

		// Needed tables
		sql.append(" FROM laboratories l");
		sql.append(" LEFT JOIN computers c ON l.lab_id = c.lab_id");
		sql.append(" LEFT JOIN usage_logs ul ON c.computer_id = ul.computer_id");
		sql.append(" LEFT JOIN users u ON ul.user_id = u.user_id");
		sql.append(" LEFT JOIN maintenance_records m ON c.computer_id = m.computer_id");
		sql.append(" LEFT JOIN issues i ON c.computer_id = i.computer_id");
		sql.append(" LEFT JOIN computer_software cs ON c.computer_id = cs.computer_id");

		sql.append(" WHERE 1=1");
		if (startDate != null && endDate != null) {
			sql.append(" AND (ul.login_time BETWEEN ? AND ? OR ul.login_time IS NULL)");
			parameters.add(startDate);
			parameters.add(endDate);
		}

		sql.append(" GROUP BY l.lab_id, l.lab_name");
		sql.append(" ORDER BY l.lab_name");
	}
}