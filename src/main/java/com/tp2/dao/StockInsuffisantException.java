package com.tp2.dao;

public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(String message) { super(message); }
}