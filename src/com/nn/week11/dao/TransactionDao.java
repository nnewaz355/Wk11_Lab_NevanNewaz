package com.nn.week11.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.nn.week11.model.BankTransaction;

public class TransactionDao {
    public List<BankTransaction> findRecentByAccountId(int accountId) throws SQLException{
    	String sql = "SELECT transaction_id, transaction_type, amount, balance_after, transaction_time WHERE account_id = ?";
    	List<BankTransaction> list = new ArrayList<>();
    	try(Connection c=DatabaseConnection.getDBConnection(); PreparedStatement p = c.prepareStatement(sql);){
    		p.setInt(1, accountId);
    		try(ResultSet r=p.executeQuery()){
    			while(r.next()) list.add(new BankTransaction(r.getLong("transaction_id"), r.getInt("account_id"), r.getString("transaction_type"), r.getBigDecimal("amount"), r.getBigDecimal("balance_after"), r.getObject("transaction_time", LocalDateTime.class)));
    		}
    	}
    	return list;
    }
}
