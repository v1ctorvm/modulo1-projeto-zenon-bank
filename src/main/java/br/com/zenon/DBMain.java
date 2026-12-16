package br.com.zenon;

import java.util.List;

public class DBMain {
    static void main() {

        ConnectionFactory.getConnection();
        IO.println("Conexão com o BD criada!");

        TransactionSQLRepository repository = new TransactionSQLRepository();

        var ingestor = new TransactionIngestor();
        long startTimeSQL = System.nanoTime();

        List<Transaction> transactions = ingestor.read("data/PS_20174392719_1491204439457_log.csv");
        IO.println(transactions.size());

        IO.println("Iniciando adição das transações no BD...");
        transactions.forEach(repository::save);
        long endTimeSQL = System.nanoTime();

        IO.println("Tempo de incarcerate - SQL(ms): " + (startTimeSQL - endTimeSQL) / 1_000_000.0);

        repository.findByOriginName("C1231006815")
                .ifPresentOrElse(System.out::println, () -> IO.println("Transacao nao encontrada para o cliente de origigem " + "C1231006815"));

        repository.findByOriginName("C12345")
                .ifPresentOrElse(System.out::println, () -> IO.println("Transacao nao encontrada para o cliente de origigem " + "C12345"));



    }
}
