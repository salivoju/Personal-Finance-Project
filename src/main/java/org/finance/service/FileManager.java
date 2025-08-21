package org.finance.service;

import org.finance.model.Transaction;
import org.finance.model.TransactionType;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    private static final String FILE_NAME = "transaction.csv";

    public void appendTransaction(Transaction transaction){
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))){
            String csvLine = String.join(",",
                    transaction.getDate().toString(),
                    transaction.getType().toString(),
                    String.valueOf(transaction.getAmount()),
                    transaction.getDescription(),
                    transaction.getCategory());

            writer.write(csvLine);
            writer.newLine();
        }catch (IOException e){
            System.out.println("Error appending transaction: "+e.getMessage());
        }
    }

    public List<Transaction> getAllTransactionsFromFile() {
        List<Transaction> transactions = new ArrayList<>();
        File file = new File(FILE_NAME);
        if(!file.exists()){
            return transactions;
        }
        try(BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))){
            String line;
            while((line = reader.readLine())!=null){
                String[] words = line.split(",");
                LocalDate date = LocalDate.parse(words[0]);
                TransactionType type = TransactionType.valueOf(words[1].toUpperCase());
                double amount = Double.parseDouble(words[2]);
                String description = words[3];
                String category = words[4];
                transactions.add(new Transaction(date, description, amount, type, category));

            }
        }catch(IOException e){
            System.out.println("Error: Could not load data from file. "+e.getMessage());
        }
        return transactions;
    }
}
