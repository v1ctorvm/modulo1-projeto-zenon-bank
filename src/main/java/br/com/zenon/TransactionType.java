package br.com.zenon;

import java.util.Arrays;

public enum TransactionType {
        CASH_IN,
        CASH_OUT,
        DEBIT,
        PAYMENT,
        TRANSFER;

        public static boolean isValid(String value){
                return Arrays.stream(values())
                        .anyMatch(type -> type.name().equals(value));
        }
}
