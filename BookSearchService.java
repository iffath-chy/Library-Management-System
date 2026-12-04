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
}
