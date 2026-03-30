package com.wipro.bank.service;

import java.util.Date;
import com.wipro.bank.bean.TransferBean;
import com.wipro.bank.dao.BankDAO;
import com.wipro.bank.util.InsufficientFundsException;

public class BankMain {

    public String checkBalance(String accountNumber) {
        BankDAO dao = new BankDAO();
        if (!dao.validateAccount(accountNumber))
            return "ACCOUNT NUMBER INVALID";

        float balance = dao.findBalance(accountNumber);
        return "BALANCE IS:" + balance;
    }

    public String transfer(TransferBean tb) {
        if (tb == null) return "INVALID";

        BankDAO dao = new BankDAO();
        if (!dao.validateAccount(tb.getFromAccountNumber()) ||
            !dao.validateAccount(tb.getToAccountNumber())) {
            return "INVALID ACCOUNT";
        }

        float balance = dao.findBalance(tb.getFromAccountNumber());
        if (balance < tb.getAmount()) {
            try {
                throw new InsufficientFundsException();
            } catch (InsufficientFundsException e) {
                return e.toString();
            }
        }

        // update balances
        boolean debit = dao.updateBalance(tb.getFromAccountNumber(), balance - tb.getAmount());
        boolean credit = dao.updateBalance(tb.getToAccountNumber(), dao.findBalance(tb.getToAccountNumber()) + tb.getAmount());

        if (debit && credit) {
            tb.setTransactionID(dao.generateSequenceNumber());
            tb.setDateOfTransaction(new Date());
            boolean saved = dao.transferMoney(tb);
            if (saved) return "SUCCESS";
        }

        return "FAIL";
    }

    public static void main(String[] args) {
        BankMain bankMain = new BankMain();

        System.out.println(bankMain.checkBalance("1234567898"));

        TransferBean tb = new TransferBean();
        tb.setFromAccountNumber("1234567890");
        tb.setToAccountNumber("1234567891");
        tb.setAmount(1000);
        tb.setDateOfTransaction(new Date());

        System.out.println(bankMain.transfer(tb));
    }
}
 