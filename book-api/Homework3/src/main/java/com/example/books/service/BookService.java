package com.example.books.service;

import com.example.books.model.Book;
import java.util.List;

/** طبقة المنطق: قواعد العمل والتحقق. */
public interface BookService {
    List<Book> getAllBooks();

    Book addBook(Book book);

    void deleteBook(Long id);
}
