package com.coditas.dm.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.Random;

import com.coditas.dm.exceptions.DatabaseOperationException;

public class StudentDAO {

	public StudentDAO() {
	}
	
	Random random = new Random();
	
	public void insertData(Connection con) throws DatabaseOperationException, SQLException {
		
		if(con == null) {
	        throw new DatabaseOperationException("Connection is null");
	    }
		
		String query = "insert into student_source (rollNo,name,age,email) values (?,?,?,?)";
		PreparedStatement ps = null;
		Savepoint savepoint = null;
		
		
		try {
			con.setAutoCommit(false);

			ps = con.prepareStatement(query);
			
			for(int i = 1; i<=10000; i++) {
				int age = 18 + random.nextInt(23);
				ps.setInt(1, i);
				ps.setString(2, "Student " + i);
				ps.setInt(3, age);
				ps.setString(4, "student" + i + "@gmail.com");
				
				ps.addBatch();
				
				if(i%1000 ==0) {
					ps.executeBatch();
					con.commit();
					savepoint = con.setSavepoint();
					System.out.println("Batch committed till: " + i);
				}
			}
			ps.executeBatch();
			con.commit();
			
			System.out.println("Records inserted successfully");
		}
		catch(SQLException e) {
			if(con!= null) {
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
				if(ps != null) ps.close();			
		}
	}

}
