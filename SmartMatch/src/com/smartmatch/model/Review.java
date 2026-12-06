package com.smartmatch.model;

import com.smartmatch.exception.ValidationException;
import java.io.Serializable;

public class Review implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int rating;
    private final String comment;

    public Review(int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new ValidationException("Rating harus bernilai 1 sampai 5.");
        }
        this.rating = rating;
        this.comment = comment == null ? "" : comment.trim();
    }

    public int getRating() { return rating; }
    public String getComment() { return comment; }
}
