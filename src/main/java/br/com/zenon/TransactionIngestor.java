package br.com.zenon;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TransactionIngestor {


    public List<Transaction> read(String arquivo) {
        Path path = Path.of(arquivo);

        try {
            List<String> lines = Files.readAllLines(path);

            return lines.stream()
                    .skip(1)
                    .limit(1000)
                    .map(this::parseTransaction)
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    private Transaction parseTransaction(String linha) {
        String[] campos = linha.split(",");
        int step = Integer.parseInt(campos[0]);
        TransactionType type = TransactionType.valueOf(campos[1]);
        BigDecimal amount = new BigDecimal(campos[2]);

        String nameOrig = campos[3];
        BigDecimal oldbalanceOrg = new BigDecimal(campos[4]);
        BigDecimal newbalanceOrig = new BigDecimal(campos[5]);

        String nameDest = campos[6];
        BigDecimal oldbalanceOrgDest = new BigDecimal(campos[7]);
        BigDecimal newbalanceOrigDest = new BigDecimal(campos[8]);

        boolean isFraud = campos[9].equals("1");
        boolean isFlaggedFraud = campos[10].equals("1");

        TransactionCustomer origin = new TransactionCustomer(nameOrig, oldbalanceOrg, newbalanceOrig);
        TransactionCustomer recipient = new TransactionCustomer(nameDest, oldbalanceOrgDest, newbalanceOrigDest);

        Transaction transaction = new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud);
        return transaction;
    }


}
