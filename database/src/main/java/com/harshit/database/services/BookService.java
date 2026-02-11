package com.harshit.database.services;

import com.harshit.database.domain.entities.BooksEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BookService {
    BooksEntity createUpdateBook(String isbn, BooksEntity book);

    List<BooksEntity> findAll();

    Page<BooksEntity> findAll(Pageable pageable);

    Optional<BooksEntity> findOne(String isbn);

    boolean bookExists(String isbn);

    BooksEntity partialUpdate(String isbn, BooksEntity booksEntity);

    void delete(String isbn);
}
