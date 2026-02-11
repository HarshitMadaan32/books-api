package com.harshit.database.controllers;

import com.harshit.database.domain.dto.BookDto;
import com.harshit.database.domain.entities.BooksEntity;
import com.harshit.database.mappers.Mapper;
import com.harshit.database.services.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
public class BookController {

    private Mapper<BooksEntity,BookDto> bookMapper;
    private BookService bookService;

    public BookController(Mapper<BooksEntity, BookDto> bookMapper, BookService bookService) {
        this.bookMapper = bookMapper;
        this.bookService = bookService;
    }

    @PutMapping("/books/{isbn}")
    public ResponseEntity<BookDto> createBook(@PathVariable("isbn") String isbn, @RequestBody BookDto bookDto){
        BooksEntity booksEntity = bookMapper.mapFrom(bookDto);
        boolean bookExists = bookService.bookExists(isbn);
        BooksEntity savedBookEntity =  bookService.createUpdateBook(isbn,booksEntity);
        BookDto savedBookDto = bookMapper.mapTo(savedBookEntity);

        if(bookExists){
            return new ResponseEntity<>(savedBookDto, HttpStatus.OK);
        }else {
            return new ResponseEntity<>(savedBookDto, HttpStatus.CREATED);
        }
    }

    @PatchMapping("/books/{isbn}")
    public ResponseEntity<BookDto> partialUpdateBook(@PathVariable("isbn") String isbn, @RequestBody BookDto bookDto){
        if(!bookService.bookExists(isbn)){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        BooksEntity booksEntity = bookMapper.mapFrom(bookDto);
        BooksEntity updatedBookEntity = bookService.partialUpdate(isbn, booksEntity);
        return new ResponseEntity<>(bookMapper.mapTo(updatedBookEntity), HttpStatus.OK);
    }

    @GetMapping("/books")
    public Page<BookDto> getAllBooks(Pageable pageable){
        Page<BooksEntity> books = bookService.findAll(pageable);
        return books.map(bookMapper::mapTo);
    }

    @GetMapping("/books/{isbn}")
    public ResponseEntity<BookDto> getOneBook(@PathVariable("isbn") String isbn){
        Optional<BooksEntity> foundBook = bookService.findOne(isbn);
        return foundBook.map(booksEntity -> {
            BookDto bookDto = bookMapper.mapTo(booksEntity);
            return new ResponseEntity<>(bookDto,HttpStatus.OK);
        }).orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/books/{isbn}")
    public ResponseEntity deleteBook(@PathVariable("isbn") String isbn){

        bookService.delete(isbn);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);

    }

}
