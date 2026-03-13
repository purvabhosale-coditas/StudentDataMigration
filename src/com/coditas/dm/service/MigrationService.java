package com.coditas.dm.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;

import com.coditas.dm.exceptions.DatabaseOperationException;

public class MigrationService {

	public MigrationService() {
	}
	
	public void migrateData(Connection con) throws DatabaseOperationException, SQLException{
		
		if(con == null) {
	        throw new DatabaseOperationException("Connection is null");
	    }
		
		String fetchQuery = "select * from student_source";
		String insertQuery = "insert into student_backup (rollNo,name,age,email) values (?,?,?,?)";
		
		PreparedStatement fetchstmt = null;
	    PreparedStatement insertstmt = null;
	    ResultSet rs = null;
	    Savepoint savepoint = null;
		
		try {
			con.setAutoCommit(false);

			fetchstmt = con.prepareStatement(fetchQuery);
			insertstmt = con.prepareStatement(insertQuery);
			
			System.out.println("Starting data migration...");
			
			rs = fetchstmt.executeQuery();
			
			int count = 0;
				
			while (rs.next()) {
				
					int rollNo = rs.getInt("rollNo");
					String name = rs.getString("name");
					int age = rs.getInt("age");
					String email = rs.getString("email");
					
					insertstmt.setInt(1, rollNo);
					insertstmt.setString(2, name);
					insertstmt.setInt(3, age);
					insertstmt.setString(4, email);
					
					insertstmt.addBatch();
					count++;
					
					 if(count % 1000 == 0) {
					        insertstmt.executeBatch();
					        con.commit();
					        savepoint = con.setSavepoint();
					 }
					 
				}
				if(count == 0) {
				    System.out.println("No Records found");
				} else {
					insertstmt.executeBatch();
					con.commit();
					System.out.println("Records copied successfully");
					System.out.println("Process completed");
				}
		}
		catch(SQLException e) {
			if (con != null) {
				 if(savepoint != null) {
		            con.rollback(savepoint);
		            System.out.println("Rolled back...");
				 } 
	         }
			throw new DatabaseOperationException("Error while executing operation: " + e.getMessage());	
		}
		catch (Exception e) {
			System.out.println("Unexpected error: " + e.getMessage());
		} 
		finally {
	            if (rs != null) rs.close();
	            if (fetchstmt != null) fetchstmt.close();
	            if (insertstmt != null) insertstmt.close();
	    }
	}

}
