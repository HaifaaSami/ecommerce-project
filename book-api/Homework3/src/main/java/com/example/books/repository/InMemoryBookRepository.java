package com.example.books.repository;

import com.example.books.model.Book;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBookRepository implements BookRepository {

    private final List<Book> books = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public synchronized List<Book> findAll() {
        return new ArrayList<>(books);
    }

    @Override
    public synchronized Book save(Book book) {
        book.setId(nextId.getAndIncrement());
        books.add(book);
        return book;
    }

    @Override
    public synchronized boolean deleteById(Long id) {
        return books.removeIf(b -> b.getId().equals(id));
    }
}
