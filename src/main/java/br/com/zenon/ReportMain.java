package br.com.zenon;

public class ReportMain {
    static void main() {

        var report = new TransactionReport();

        TransactionReport.Statistics statistics = report.generateReport("data/PS_20174392719_1491204439457_log.csv");

        IO.println("Total de Linhas: " + statistics.totalTransactions());
        IO.println("Total de Fraudes: " + statistics.totalFrauds());
        IO.println("Valor total transacionado " + statistics.totalAmount());



    }
}
