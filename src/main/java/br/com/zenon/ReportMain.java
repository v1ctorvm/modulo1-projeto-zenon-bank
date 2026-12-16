package br.com.zenon;

import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {
    static void main(String[] args) {
        String lang = (args.length > 0 ? args[0] : "pt");

        var locale = Locale.of(lang);

        var integerFormatter = NumberFormat.getIntegerInstance(locale);

        var report = new TransactionReport();
        TransactionReport.Statistics statistics = report.generateReport("data/PS_20174392719_1491204439457_log.csv");

        ResourceBundle resourceBundle = ResourceBundle.getBundle("report", locale);

        String fmtTotalTransactions = integerFormatter.format(statistics.totalTransactions());
        String fmtTotalFrauds = integerFormatter.format(statistics.totalFrauds());

        var currencyFormatter = NumberFormat.getCurrencyInstance(locale);
        currencyFormatter.setCurrency(Currency.getInstance("USD"));
        String fmtTotalAmount = currencyFormatter.format(statistics.totalAmount());

        String msgTotalTransactions = resourceBundle.getString("label.total.transactions");
        String msgTotalFrauds = resourceBundle.getString("label.total.frauds");
        String msgTotalAmount = resourceBundle.getString("label.total.transactions");

        IO.println("""
                %s: %s
                %s: %s
                %s: %s
                """.formatted(
                msgTotalTransactions,fmtTotalTransactions,
                msgTotalFrauds,fmtTotalFrauds,
                msgTotalAmount,fmtTotalAmount));



    }
}
