package com.coditas.dm.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.coditas.dm.exceptions.DatabaseConnectionException;

public class DBConnection {
	
	private static final String url = "jdbc:mysql://localhost:3306/studentdb";
	private static final String user = "root";
	private static final String password = "root";
	
	public DBConnection() {
	}
	
	public static Connection getConnection() throws DatabaseConnectionException {
		try {
			Connection con = DriverManager.getConnection(url, user, password);
			System.out.println("Connected to database");
			return con;
		}
		catch(SQLException e) {
			throw new DatabaseConnectionException("Connection failure: " + e.getMessage());
		}
		
	}
}
