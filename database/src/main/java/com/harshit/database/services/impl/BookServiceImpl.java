package com.harshit.database.services.impl;

import com.harshit.database.domain.entities.BooksEntity;
import com.harshit.database.repositories.BookRepository;
import com.harshit.database.services.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class BookServiceImpl implements BookService {

    private BookRepository bookRepository;


    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public BooksEntity createUpdateBook(String isbn, BooksEntity book) {
        book.setIsbn(isbn);
        return bookRepository.save(book);
    }

    @Override
    public List<BooksEntity> findAll() {
        return StreamSupport.stream(bookRepository
                .findAll()
                .spliterator(),
                false)
                .collect(Collectors.toList());
    }

    @Override
    public Page<BooksEntity> findAll(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }


    @Override
    public Optional<BooksEntity> findOne(String isbn) {
        return bookRepository.findById(isbn);
    }

    @Override
    public boolean bookExists(String isbn) {
        return bookRepository.existsById(isbn);
    }

    @Override
    public BooksEntity partialUpdate(String isbn, BooksEntity booksEntity) {
        booksEntity.setIsbn(isbn);

        return bookRepository.findById(isbn).map(existingBook -> {
            Optional.ofNullable(booksEntity.getTitle()).ifPresent(existingBook::setTitle);


            return bookRepository.save(existingBook);
        }).orElseThrow(()-> new RuntimeException("not found"));
    }

    @Override
    public void delete(String isbn) {
        bookRepository.deleteById(isbn);
    }
}
