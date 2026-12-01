package com.nn.week11.model;

import java.math.BigDecimal;

public class Account {
	private int accountId;
	private String accountNumber, customerName;
	private String pinHash;
	private BigDecimal balance;
	
	public Account(int accountId, String accountNumber, String customerName, BigDecimal balance) {
		this.accountId = accountId;
		this.accountNumber = accountNumber;
		this.customerName = customerName;
		//this.pinHash = pinHash;
		this.balance = balance;
	}

	public int getAccountId() {
		return accountId;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public String getCustomerName() {
		return customerName;
	}

	public String getPinHash() {
		return pinHash;
	}

	public BigDecimal getBalance() {
		return balance;
	}
	
	
}
