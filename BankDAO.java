package com.wipro.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import com.wipro.bank.bean.TransferBean;
import com.wipro.bank.util.DBUtil;

public class BankDAO {

    public int generateSequenceNumber() {
        int seq = 0;
        try (Connection con = DBUtil.getDBConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT transactionId_seq.NEXTVAL FROM DUAL")) {
            if (rs.next()) seq = rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return seq;
    }

    public boolean validateAccount(String accountNumber) {
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM ACCOUNT_TBL WHERE ACCOUNT_NUMBER=?")) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            return false;
        }
    }

    public float findBalance(String accountNumber) {
        float balance = -1;
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement("SELECT BALANCE FROM ACCOUNT_TBL WHERE ACCOUNT_NUMBER=?")) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) balance = rs.getFloat(1);
            }
        } catch (Exception e) {
            balance = -1;
        }
        return balance;
    }

    public boolean updateBalance(String accountNumber, float newBalance) {
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE ACCOUNT_TBL SET BALANCE=? WHERE ACCOUNT_NUMBER=?")) {
            ps.setFloat(1, newBalance);
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean transferMoney(TransferBean tb) {
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(
                "INSERT INTO TRANSFER_TBL VALUES(?,?,?,?,?)")) {
            ps.setInt(1, tb.getTransactionID());
            ps.setString(2, tb.getFromAccountNumber());
            ps.setString(3, tb.getToAccountNumber());
            ps.setDate(4, new java.sql.Date(tb.getDateOfTransaction().getTime()));
            ps.setFloat(5, tb.getAmount());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
        	e.printStackTrace();
            return false;
        }
    }
}
