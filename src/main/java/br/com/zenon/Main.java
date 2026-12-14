package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class Main {

    static void main() {

//        Transaction transaction1 = new Transaction(
//                1,
//                TransactionType.PAYMENT,
//                new BigDecimal("9839.64"),
//                new TransactionCustomer(
//                        "C1231006815",
//                        new BigDecimal("170136.0"),
//                        new BigDecimal("160296.36")
//                ),
//                new TransactionCustomer(
//                        "M1979787155",
//                        new BigDecimal("0.0"),
//                        new BigDecimal("0.0")
//                ),
//                false,
//                false
//        );
//
//        Transaction transaction2 = new Transaction(
//                743,
//                TransactionType.CASH_OUT,
//                new BigDecimal("850002.52"),
//                new TransactionCustomer(
//                        "C1280323807",
//                        new BigDecimal("850002.52"),
//                        new BigDecimal("0.0")
//                ),
//                new TransactionCustomer(
//                        "C873221189",
//                        new BigDecimal("6510099.11"),
//                        new BigDecimal("7360101.63")
//                ),
//                false,
//                false
//        );
//
//        IO.println(transaction1);
//        IO.println(transaction2);


        // 3
        TransactionIngestor ingestor = new TransactionIngestor();
//
////        List<Transaction> transactions = ingestor.read("data/PS_20174392719_1491204439457_log.csv");
//        List<Transaction> transactions = ingestor.read("data/paysim_with_bad_data.csv");
//        IO.println(transactions.size());
//        transactions.stream().limit(10).forEach(System.out::println);

        // 4
        List<Transaction> transactions = ingestor.read("data/PS_20174392719_1491204439457_log.csv");
        var analyzer = new FraudAnalyzer(transactions);

        long countFrauds = analyzer.countFrauds();
        IO.println("1. Total de Fraudes: " + countFrauds);

        IO.println("2. Top 3 Fraudes de Maior Valor:");
        List<BigDecimal> highestFraudAmounts = analyzer.findHighestValueFraudsAmounts(3);
        highestFraudAmounts.forEach(a -> System.out.printf("%.2f\n",a));

        IO.println("3. Clientes Suspeitos:");
        List<String> suspiciousClients = analyzer.findTopSuspiciousClients(5);
        suspiciousClients.forEach(IO::println);

        BigDecimal totalFraudLoss = analyzer.calculateTotalFraudLoss();
        IO.println("4. Prejuízo Total: " + totalFraudLoss);

        Map<TransactionType, Long> fraudsByType = analyzer.countFraudsByType();
        IO.println("5. Fraudes por Tipo:");
        fraudsByType.forEach((type,count) -> IO.println(" - %s: %d".formatted(type,count)));





    }
}