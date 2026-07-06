package com.globb.backend.entity;

public enum TransactionType {
    BUY,
    SELL;


    public String toWireValue() {
        return name().toLowerCase();
    }
}
