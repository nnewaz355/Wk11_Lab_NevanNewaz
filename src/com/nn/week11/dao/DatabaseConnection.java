package com.nn.week11.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
	// private static final Logger logger =
	// Logger.getLogger(Database.class.getName());
	private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
	private static final String DB_CONNECTION = "jdbc:mysql://localhost/campus_atm_db";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = "class123";

	private DatabaseConnection() {
				
			}

	public static Connection getDBConnection() {
		Connection connection = null;

		try {
			Class.forName(DB_DRIVER);
		} catch (ClassNotFoundException exception) {
			// logger.log(Level.SEVERE, exception.getMessage());
		}

		try {
			connection = DriverManager.getConnection(DB_CONNECTION, DB_USER, DB_PASSWORD);
			return connection;
		} catch (SQLException exception) {
			// logger.log(Level.SEVERE, exception.getMessage());
		}

		return connection;
	}
}
