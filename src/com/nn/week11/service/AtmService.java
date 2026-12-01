package com.nn.week11.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.nn.week11.dao.AccountDao;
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
		validate(amount);
		return process(id, amount, type);
	}
	
	private void validate(BigDecimal amount) {}
	
}
