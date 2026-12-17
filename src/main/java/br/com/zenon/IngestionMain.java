package br.com.zenon;

import java.util.List;

public class IngestionMain {
    static void main() {

        var repository = new TransactionSQLRepository();
        var ingestor = new EfficientTransactionIngestor();

        long startTimeSQL = System.nanoTime();

        ingestor.readAsBatch("data/PS_  20174392719_1491204439457_log.csv", repository::saveAll);


        IO.println("Iniciando adição das transações no BD...");

        long endTimeSQL = System.nanoTime();
        IO.println("Tempo de ingestao no BD (ms): " + (endTimeSQL - startTimeSQL) / 1_000_000.0);


    }
}
