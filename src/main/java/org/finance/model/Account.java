package org.finance.model;

import java.util.ArrayList;
import java.util.List;

public class Account {

    private final List<Transaction> transactionsList = new ArrayList<>();

    public  void addTransaction(Transaction transaction){
        transactionsList.add(transaction);
    }

    public List<Transaction> getRecentTransactionsList() {
        return transactionsList;
    }
}
