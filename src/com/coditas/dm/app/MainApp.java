package com.coditas.dm.app;

import java.sql.Connection;
import java.sql.SQLException;

import com.coditas.dm.config.DBConnection;
import com.coditas.dm.exceptions.DatabaseConnectionException;
import com.coditas.dm.exceptions.DatabaseOperationException;
import com.coditas.dm.repository.StudentDAO;
import com.coditas.dm.service.MigrationService;

public class MainApp {

	public MainApp() {
	}

	public static void main(String[] args) throws SQLException{
		Connection con = null;
		
		try {
			con = DBConnection.getConnection();
			
			StudentDAO dao = new StudentDAO();
			MigrationService service = new MigrationService();
			
			try {
	            dao.insertData(con);
	        } catch (DatabaseOperationException e) {
	            System.out.println(e.getMessage());
	        }

	        try {
	            service.migrateData(con); 
	        } catch (DatabaseOperationException e) {
	            System.out.println(e.getMessage());
	        }
			
		} catch (DatabaseConnectionException e) {
			System.out.println(e.getMessage());
		} 
		catch (Exception e) {
		    System.out.println("Unexpected error: " + e.getMessage());
		} 
		finally {
			if(con!=null) {
				con.close();
			}
		}
	}

}
