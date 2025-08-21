package org.finance;

import org.finance.model.Account;
import org.finance.model.Transaction;
import org.finance.model.TransactionType;
import org.finance.service.FileManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        Account account = new Account();
        FileManager fileManager = new FileManager();
        System.out.println("------Personal Finance Tracker------");
        boolean isRunning = true;
        while(isRunning){
            System.out.println("What would you like to do? \n1.Add Income\n2.Add Expense\n3.View Recent Transactions" +
                    "\n4.View Summary by Category\n5. View All Transactions\n6.Save and Exit\nEnter Your Choice:");
            int input = Integer.parseInt(reader.readLine());

            switch (input){
                case 1 ->{
                    readInputs(account, reader, TransactionType.INCOME, fileManager);
                }
                case 2-> {
                    readInputs(account, reader, TransactionType.EXPENSE, fileManager);
                }
                case 3 ->{
                    displayTransactions(account.getRecentTransactionsList(), "Recent Transactions");
                }
                case 4 -> {
                    displayExpenseSummary(fileManager.getAllTransactionsFromFile());
                }
                case 5 ->{
                    displayTransactions(fileManager.getAllTransactionsFromFile(), "All Transactions from file");
                }
                case 6 -> {
                    System.out.println("All transactions have been saved automatically!");
                    System.out.println("Goodbye!");
                    isRunning = false;
                }
                default -> {
                    System.out.println("Please Enter a Valid Choice");
                }
            }
        }
    }

    private static void displayTransactions(List<Transaction> transactions, String title) {
        System.out.println("---" + title + "---");
        if(transactions.isEmpty()){
            System.out.println("No Records Found.");
        } else {
            for(Transaction t : transactions){
                System.out.println(t.getAmount()+","+t.getDescription()+","+t.getDate()+","+t.getCategory()+","+t.getType());
            }
        }
    }

    private static void displayExpenseSummary(List<Transaction> transactions) {
        HashMap<String,Double> hm = new HashMap<>();
        if(transactions.isEmpty()){
            System.out.println("No Records Found.");
            return;
        }
        
        for(Transaction t: transactions){
            if(t.getType()==TransactionType.EXPENSE){
                String category = t.getCategory();
                double amount = t.getAmount();
                Double currentTotal = hm.getOrDefault(category,0.0);
                hm.put(category, currentTotal+Math.abs(amount));
            }
        }
        
        if(hm.isEmpty()){
            System.out.println("No Records Found.");
        } else {
            Double grandTotal = 0.0;
            for(Map.Entry<String,Double> entry: hm.entrySet()){
                System.out.printf("%-15s: $%.2f%n",entry.getKey(),entry.getValue());
                grandTotal+=entry.getValue();
            }
            System.out.println();
            System.out.printf("Total Expenses: $%.2f%n",grandTotal);
        }
    }

    private static void readInputs(Account account, BufferedReader reader, TransactionType type, FileManager fileManager) throws IOException {
        Transaction transaction = new Transaction();
        System.out.println("---Add New"+(type == TransactionType.EXPENSE?"Expense":"Income")+"---");
        System.out.println("Enter the Amount: ");

        int amount = Integer.parseInt(reader.readLine());
        System.out.println("Enter a Description: ");
        String description = reader.readLine();
        System.out.println("Enter the date(YYYY-MM-DD) or press enter for today");
        String dateCheck = reader.readLine();
        LocalDate date;
        if(dateCheck.isBlank()){
            date = LocalDate.now();
            System.out.println("No date entered. Using today's date: " + date);
        }else{
            date = LocalDate.parse(dateCheck);
        }
        System.out.println("Enter the category:");
        String category = reader.readLine();
        
        // Set amount correctly based on transaction type
        if(type == TransactionType.EXPENSE){
            transaction.setAmount((-amount));
        } else {
            transaction.setAmount(amount);
        }
        
        transaction.setDescription(description);
        transaction.setDate(date);
        transaction.setCategory(category);
        transaction.setType(type);
        account.addTransaction(transaction);
        
        // Save transaction immediately to prevent data loss
        fileManager.appendTransaction(transaction);
        
        System.out.println("Transaction successfully added and saved!");
    }


}