package com.smartmatch.exception;

/** Dilempar saat data yang dicari tidak ditemukan (checked). */
public class DataNotFoundException extends Exception {
    public DataNotFoundException(String message) {
        super(message);
    }
}
