package com.nn.week11.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.nn.week11.dao.AccountDao;
import com.nn.week11.dao.DatabaseConnection;
import com.nn.week11.dao.TransactionDao;
import com.nn.week11.model.Account;
import com.nn.week11.model.BankTransaction;

public class AtmService {
	private final AccountDao accounts = new AccountDao();
	private final TransactionDao transactions = new TransactionDao();
	
	public Account login(String number, String pin) throws SQLException {
		return accounts.findByCredentials(number, pin);
	}
	
	public Account getAccount(int id) throws SQLException {
		Account a = accounts.findById(id);
		if (a == null)
			throw new SQLException("Account not found.");
		return a;
	}
	
	public List<BankTransaction> getRecentTransactions(int id) throws SQLException{
		return transactions.findRecentByAccountId(id);
	}
	
	public Account deposit(int id, BigDecimal amount) throws SQLException {
		validate(amount);
		return process(id, amount, "DEPOSIT");
	}
	
	public Account withdraw(int id, BigDecimal amount) throws SQLException {
		validate(amount);
		return process(id, amount, "WITHDRAWAL");
	}
	
	public Account process(int id, BigDecimal amount, String type) throws SQLException {
		String lockSql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
		String updateSql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
		String insertSql = "INSERT INTO transactions(account_id, transaction_type, amount, balance_after) VALUES (?, ?, ?, ?)";
		
		try(Connection c = DatabaseConnection.getDBConnection()){
			c.setAutoCommit(false);
			try {
				BigDecimal current;
				try (PreparedStatement p = c.prepareStatement(lockSql)){
					p.setInt(1, id);
					try(ResultSet r = p.executeQuery()){
						if (!r.next()) {
							throw new SQLException("Account not found.");
						}
						current = r.getBigDecimal("balance");
					}
				}
				BigDecimal updated;
				if (type.equals("WITHDRAWAL")) {
					if(current.compareTo(amount) < 0) {
						throw new SQLException("Insufficient funds. Available balance: $" + current);
					}
					updated = current.subtract(amount);
				} else {
					updated = current.add(amount);
				}try (PreparedStatement p = c.prepareStatement(updateSql)) {
	                p.setBigDecimal(1, updated);
	                p.setInt(2, id);
	                p.executeUpdate();
	            }

	            try (PreparedStatement p = c.prepareStatement(insertSql)) {
	                p.setInt(1, id);
	                p.setString(2, type);
	                p.setBigDecimal(3, amount);
	                p.setBigDecimal(4, updated);
	                p.executeUpdate();
	            }

	            c.commit();

	            return getAccount(id);

	        } catch (SQLException e) {
	            c.rollback();
	            throw e;
	        } finally {
	            c.setAutoCommit(true);
	        }
	    }
	}
	
	private void validate(BigDecimal amount) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Amount must be greater than zero.");
		}
		if (amount.scale() > 2) {
			throw new IllegalArgumentException("Use no more than two decimal places.");
		}
		if (amount.precision() > 12) {
			throw new IllegalArgumentException("Amount is too large.");
		}
	}
	
}
