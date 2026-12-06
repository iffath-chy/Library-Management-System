package com.mycompany.projectfinal;

import java.util.List;
import java.util.stream.Collectors;

public class BookSearchService {
    private final List<Book> bookRepository;


    public BookSearchService(List<Book> bookRepository) {
        this.bookRepository = bookRepository;
    }


    public List<Book> searchByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of(); // Return empty list if keyword is empty
        }

        String lowerKeyword = keyword.toLowerCase();
        return bookRepository.stream()
                .filter(book -> book.getTitle().toLowerCase().contains(lowerKeyword) ||
                        book.getAuthor().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }


    public List<Book> searchByGenre(Book.BookGenre genre) {
        if (genre == null) return List.of();

        return bookRepository.stream()
                .filter(book -> book.getGenre() == genre)
                .collect(Collectors.toList());
    }

    /**
     * Combined filter used by the search bar in the GUI.
     * A blank keyword matches every book; otherwise ISBN, title or author must contain it.
     *
     * @param keyword       text to look for (may be null/blank)
     * @param genre         restrict to one genre, or null for all genres
     * @param availableOnly when true, only books with at least one free copy
     */
    public List<Book> filter(String keyword, Book.BookGenre genre, boolean availableOnly) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return bookRepository.stream()
                .filter(b -> k.isEmpty()
                        || contains(b.getIsbn(), k) || contains(b.getTitle(), k) || contains(b.getAuthor(), k))
                .filter(b -> genre == null || b.getGenre() == genre)
                .filter(b -> !availableOnly || b.getAvailableCopies() > 0)
                .collect(Collectors.toList());
    }

    private static boolean contains(String value, String lowerKeyword) {
        return value != null && value.toLowerCase().contains(lowerKeyword);
    }
}
