package com.harshit.database.controllers;

import com.harshit.database.domain.dto.BookDto;
import com.harshit.database.domain.entities.BookEntity;
import com.harshit.database.mappers.Mapper;
import com.harshit.database.services.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
public class BookController {

    private Mapper<BookEntity,BookDto> bookMapper;
    private BookService bookService;

    public BookController(Mapper<BookEntity, BookDto> bookMapper, BookService bookService) {
        this.bookMapper = bookMapper;
        this.bookService = bookService;
    }

    @PutMapping("/books/{isbn}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<BookDto> createBook(@Valid @PathVariable("isbn") String isbn, @Valid @RequestBody BookDto bookDto){
        BookEntity bookEntity = bookMapper.mapFrom(bookDto);
        boolean bookExists = bookService.bookExists(isbn);
        BookEntity savedBookEntity =  bookService.createUpdateBook(isbn, bookEntity);
        BookDto savedBookDto = bookMapper.mapTo(savedBookEntity);

        if(bookExists){
            return new ResponseEntity<>(savedBookDto, HttpStatus.OK);
        }else {
            return new ResponseEntity<>(savedBookDto, HttpStatus.CREATED);
        }
    }

    @PatchMapping("/books/{isbn}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<BookDto> partialUpdateBook(@Valid @PathVariable("isbn") String isbn,@Valid @RequestBody BookDto bookDto){
        if(!bookService.bookExists(isbn)){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        BookEntity bookEntity = bookMapper.mapFrom(bookDto);
        BookEntity updatedBookEntity = bookService.partialUpdate(isbn, bookEntity);
        return new ResponseEntity<>(bookMapper.mapTo(updatedBookEntity), HttpStatus.OK);
    }

    @GetMapping("/books")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public Page<BookDto> getAllBooks(Pageable pageable){
        Page<BookEntity> books = bookService.findAll(pageable);
        return books.map(bookMapper::mapTo);
    }

    @GetMapping("/books/{isbn}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<BookDto> getOneBook(@Valid @PathVariable("isbn") String isbn){
        Optional<BookEntity> foundBook = bookService.findOne(isbn);
        return foundBook.map(booksEntity -> {
            BookDto bookDto = bookMapper.mapTo(booksEntity);
            return new ResponseEntity<>(bookDto,HttpStatus.OK);
        }).orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/books/{isbn}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity deleteBook(@Valid @PathVariable("isbn") String isbn){

        bookService.delete(isbn);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);

    }

}
