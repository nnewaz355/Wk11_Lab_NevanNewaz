package com.nn.week11.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import com.nn.week11.model.Account;
import com.nn.week11.service.PinHasher;

public class AccountDao {
	
	public Account findByCredentials(String number, String pin) throws SQLException {
		String sql = "SELECT account_id, account_number, customer_name, balance FROM accounts WHERE account_number=? AND pin_hash = ?";
		try (Connection c = DatabaseConnection.getDBConnection(); PreparedStatement p = c.prepareStatement(sql)){
			p.setString(1, number);
			p.setString(2, PinHasher.sha256(pin));
			try (ResultSet r = p.executeQuery()){
				if (r.next()) {
					return new Account(r.getInt("account_id"), r.getString("account_number"), r.getString("customer_name"), r.getBigDecimal("balance"));
				}
			}
		}
		return null;
	}
	
	public Account findById(int id) throws SQLException {
		String sql = "SELECT account_id, account_number, customer_name, balance FROM accounts WHERE account_id=?";
		try (Connection c = DatabaseConnection.getDBConnection(); PreparedStatement p = c.prepareStatement(sql)){
			p.setInt(1, id);
			try (ResultSet r = p.executeQuery()){
				if (r.next()) {
					return new Account(r.getInt("account_id"), r.getString("account_number"), r.getString("customer_name"), r.getBigDecimal("balance"));
				}
			}
		}
		return null;
	}
	
	
	public int createAccount(Account account) throws SQLException {
		Connection connection = null;
		PreparedStatement statement = null;
		ResultSet resultSet = null;
		try {
			connection = DatabaseConnection.getDBConnection();
			connection.setAutoCommit(false);
			String query = "INSERT INTO accounts(account_number, customer_name, pin_hash, balance)  VALUES(?, ?, ?, ?)";
			statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
			int counter = 1;
			statement.setString(counter++, account.getAccountNumber());
			statement.setString(counter++, account.getCustomerName());
			statement.setString(counter++, account.getPinHash());
			statement.setBigDecimal(counter++, account.getBalance());

			statement.executeUpdate();
			connection.commit();
			resultSet = statement.getGeneratedKeys();
			if (resultSet.next()) {
				return resultSet.getInt(1);
			}
		} catch (SQLException exception) {
		//	logger.log(Level.SEVERE, exception.getMessage());
			if (null != connection) {
				connection.rollback();
			}
		} finally {
			if (null != resultSet) {
				resultSet.close();
			}

			if (null != statement) {
				statement.close();
			}

			if (null != connection) {
				connection.close();
			}
		}

		return 0;
	}
}
