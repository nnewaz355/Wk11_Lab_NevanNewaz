package com.nn.week11.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BankTransaction {
	private final long transactionId;
	private final String transactionType;
	private final BigDecimal amount;
	private final BigDecimal balanceAfter;
	private final LocalDateTime transactionTime;
	
	public BankTransaction(long transactionId, String transactionType, BigDecimal amount, BigDecimal balanceAfter, LocalDateTime time) {
		this.transactionId = transactionId;
		this.transactionType = transactionType;
		this.amount = amount;
		this.balanceAfter = balanceAfter;
		this.transactionTime = time;
	}

	public long getTransactionId() {
		return this.transactionId;
	}

	public String getTransactionType() {
		return this.transactionType;
	}

	public BigDecimal getAmount() {
		return this.amount;
	}

	public BigDecimal getBalanceAfter() {
		return this.balanceAfter;
	}

	public LocalDateTime getTransactionTime() {
		return transactionTime;
	}
	
	
	
}
