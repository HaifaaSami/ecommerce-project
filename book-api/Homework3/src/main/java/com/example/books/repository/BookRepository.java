package com.example.books.repository;

import com.example.books.model.Book;
import java.util.List;

/** طبقة البيانات: عقد التخزين فقط، بدون أي منطق عمل. */
public interface BookRepository {
    List<Book> findAll();

    Book save(Book book);

    /** @return true إذا وُجد الكتاب وتم حذفه، false إذا لم يوجد */
    boolean deleteById(Long id);
}
