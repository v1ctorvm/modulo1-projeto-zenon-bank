package br.com.zenon;
import java.math.BigDecimal;
import java.util.Objects;

public record Transaction(int step,
                          TransactionType type,
                          BigDecimal amount,

                          TransactionCustomer origin,
                          TransactionCustomer recipient,

                          boolean isFraud,
                          boolean isFlaggedOut
) {

    public Transaction(int step,
                       TransactionType type,
                       BigDecimal amount,
                       TransactionCustomer origin,
                       TransactionCustomer recipient,
                       boolean isFraud,
                       boolean isFlaggedOut) {

        Objects.requireNonNull(type);
        Objects.requireNonNull(amount);
        Objects.requireNonNull(origin);
        Objects.requireNonNull(recipient);

        if (step <= 0) throw new IllegalArgumentException("step should be positive: " + step);

        if (amount.signum() < 0) throw new IllegalArgumentException("amount should be positive: " + amount);



        this.step = step;
        this.type = type;
        this.amount = amount;
        this.origin = origin;
        this.recipient = recipient;
        this.isFraud = isFraud;
        this.isFlaggedOut = isFlaggedOut;
    }
}



