package br.com.zenon;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TransactionIngestor {

    private static final int LINES_LIMIT = 100_000;


    public List<Transaction> read(String arquivo) {
        Path path = Path.of(arquivo);

        try {
            List<String> lines = Files.readAllLines(path);

            return lines.stream()
                    .skip(1)
                    .limit(LINES_LIMIT)
                    .map(this::parseTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + arquivo);
        }
    }

    private Optional<Transaction> parseTransaction(String linha) {
        try {
            String[] campos = linha.split(",");
            int step = Integer.parseInt(campos[0]);
            TransactionType type = TransactionType.valueOf(campos[1]);

            if (campos[2] == null || campos[2].trim().isEmpty()) throw new IllegalArgumentException("O valor de amount nao pode ser nulo nem vazio");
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

            return Optional.of(new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud));

        } catch (Exception e) {
            System.err.println("Erro ao fazer parse: " + linha + " | " + e.getMessage());
            return Optional.empty();
        }
    }


}
