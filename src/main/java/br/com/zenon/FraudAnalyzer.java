package br.com.zenon;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FraudAnalyzer {

    private final List<Transaction> transactions;

    public FraudAnalyzer(List<Transaction> transactions) {
        Objects.requireNonNull(transactions);
        this.transactions = transactions;
    }

    public long countFrauds(){
        return fraudStream()
                .count();
    }

    public List<BigDecimal> findHighestValueFraudsAmounts(int limit){
        return transactions.stream()
                .sorted(Comparator.comparing(Transaction::amount).reversed())
                .filter(Transaction::isFraud)
                .map(Transaction::amount)
                .limit(limit)
                .toList();
    }


    public List<String> findTopSuspiciousClients(int limit) {
        return highestValueFraudStream()
                .filter(Transaction::isFraud)
                .map(t -> t.origin().name())
                .distinct()
                .limit(limit)
                .toList();
    }

    public BigDecimal calculateTotalFraudLoss() {
        return fraudStream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO,BigDecimal::add);

    }

    public Map<TransactionType, Long> countFraudsByType() {
        return fraudStream()
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
    }

    private Stream<Transaction> fraudStream() {
        return transactions.stream()
                .filter(Transaction::isFraud);
    }

    private Stream<Transaction> highestValueFraudStream() {
        return transactions.stream()
                .sorted(Comparator.comparing(Transaction::amount).reversed());
    }
    
}
