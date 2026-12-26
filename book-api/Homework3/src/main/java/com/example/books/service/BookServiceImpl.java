package com.example.books.service;

import com.example.books.exception.BookNotFoundException;
import com.example.books.exception.InvalidBookException;
import com.example.books.model.Book;
import com.example.books.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository; // يعتمد على الـ Interface

    // Constructor Injection
    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public Book addBook(Book book) {
        if (isBlank(book.getTitle())) {
            throw new InvalidBookException("عنوان الكتاب مطلوب ولا يمكن أن يكون فارغًا (title is required)");
        }
        if (isBlank(book.getAuthor())) {
            throw new InvalidBookException("اسم المؤلف مطلوب ولا يمكن أن يكون فارغًا (author is required)");
        }
        return bookRepository.save(book);
    }

    @Override
    public void deleteBook(Long id) {
        if (!bookRepository.deleteById(id)) {
            throw new BookNotFoundException("لا يوجد كتاب بالمعرّف " + id);
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
