package computerlaboratorymonitoring.java.com.lab.main;


import java.sql.Connection;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import computerlaboratorymonitoring.java.com.lab.util.DatabaseConnection;
import computerlaboratorymonitoring.java.com.lab.view.LoginFrame;

public class Main {
	   public static void main(String[] args) {
	       // Check muna connection sa DB bago mag-start
	       if (testDatabaseConnection()) {
	           // Launch sa Event Dispatch Thread para iwas UI freeze
	           SwingUtilities.invokeLater(() -> {
	               // Show login window
	               LoginFrame loginFrame = new LoginFrame();
	               loginFrame.setVisible(true);
	           });
	       } else {
	           // Pag walang connection, show error nalang
	           showDatabaseError();
	       }
	   }

	   /**
	    * Test kung connected ba sa database
	    * Using try-with-resources para auto-close yung connection
	    *
	    * @return true kung connected, false kung hindi
	    */
	   private static boolean testDatabaseConnection() {
	       try (Connection conn = DatabaseConnection.getConnection()) {
	           return conn != null; // Return true kung may connection
	       } catch (Exception e) {
	           e.printStackTrace(); // I-log muna yung error
	           return false;
	       }
	   }

	   /**
	    * Show error message pag di maconnect sa DB
	    * Auto-exit na din kasi critical error to
	    */
	   private static void showDatabaseError() {
	       SwingUtilities.invokeLater(() -> {
	           JOptionPane.showMessageDialog(null,
	               "Unable to connect to the database.\nPlease check your database configuration.",
	               "Database Error",
	               JOptionPane.ERROR_MESSAGE);
	           System.exit(1); // Exit na kasi di naman magwowork kung walang DB
	       });
	   }
	}