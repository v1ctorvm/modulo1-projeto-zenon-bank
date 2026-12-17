package br.com.zenon;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

//    private static final int LINES_LIMIT = 10_000;
    public static final int LINE_BATCH_SIZE = 2_500;

    private final Semaphore dbPermits = new Semaphore(10);


    public void readAsBatch(String arquivo, Consumer<List<Transaction>> batchConsumer) {
        Path path = Path.of(arquivo);

        try (Stream<String> lines = Files.lines(path).skip(1);//.limit(LINES_LIMIT);
             ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()
        ) {

            var iterator = lines.iterator();

            List<String> lineBatch = new ArrayList<>();
            while (iterator.hasNext()){

                String line = iterator.next();
                lineBatch.add(line);

                if (lineBatch.size() >= LINE_BATCH_SIZE){
                    IO.println("Executando Ingestor batch...");
                    final List<String> currentLineBatch = List.copyOf(lineBatch);
                    executor.submit(() -> {

                        try {
                            executeBatch(currentLineBatch, batchConsumer);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    });
                    lineBatch.clear();
                }
            }

            if (!lineBatch.isEmpty()) {
                IO.println("Executando Ingestor batch final...");
                final List<String> currentLineBatch = List.copyOf(lineBatch);
                executor.submit(() -> {

                    try {
                        executeBatch(currentLineBatch, batchConsumer);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                });
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + arquivo);
        }
    }

    private void executeBatch(List<String> lineBatch, Consumer<List<Transaction>> batchConsumer) {

        List<Transaction> transactionBatch = lineBatch.stream()
                .map(this::parseTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        try {
            dbPermits.acquire();

            try {
                batchConsumer.accept(transactionBatch);
            } finally {
                dbPermits.release();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }


    public void readAsStream(String arquivo, Consumer<Transaction> consumer) {
        Path path = Path.of(arquivo);

        try (Stream<String> lines = Files.lines(path)) {
            lines
                    .skip(1)
                    .map(this::parseTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .forEach(consumer);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + arquivo);
        }
    }

    private Optional<Transaction> parseTransaction(String linha) {
        try {
            String[] campos = linha.split(",");
            int step = Integer.parseInt(campos[0]);
            TransactionType type = TransactionType.valueOf(campos[1]);

            if (campos[2] == null || campos[2].trim().isEmpty())
                throw new IllegalArgumentException("O valor de amount nao pode ser nulo nem vazio");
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
