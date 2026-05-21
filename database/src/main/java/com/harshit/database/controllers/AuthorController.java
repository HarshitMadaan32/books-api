package com.harshit.database.controllers;

import com.harshit.database.domain.dto.AuthorDto;
import com.harshit.database.domain.entities.AuthorEntity;
import com.harshit.database.mappers.Mapper;
import com.harshit.database.services.AuthorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
public class AuthorController {

    private final AuthorService authorService;

    private final Mapper<AuthorEntity, AuthorDto> authorMapper;

    public AuthorController(AuthorService authorService, Mapper<AuthorEntity, AuthorDto> authorMapper){
        this.authorService = authorService;
        this.authorMapper = authorMapper;
    }

    @PostMapping(path = "/authors")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthorDto> createAuthor(@Valid @RequestBody  AuthorDto author){
        AuthorEntity authorEntity = authorMapper.mapFrom(author);
        AuthorEntity savedAuthorEntity =  authorService.save(authorEntity);
        return new ResponseEntity<>(authorMapper.mapTo(savedAuthorEntity), HttpStatus.CREATED);
    }

    @GetMapping(path = "/authors")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<AuthorDto> listAuthors(){
        List<AuthorEntity> authors = authorService.findAll();
        return authors.stream()
                .map(authorMapper::mapTo)
                .collect(Collectors.toList());
    }

//    @GetMapping(path = "/authors/{id}")
//    public ResponseEntity<AuthorDto> getOneAuthor(@PathVariable("id") Long id){
//        Optional<AuthorEntity> foundAuthor = authorService.findOne(id);
//        return foundAuthor.map(authorEntity -> {
//            AuthorDto authorDto = authorMapper.mapTo(authorEntity);
//            return new ResponseEntity<>(authorDto,HttpStatus.OK);
//        }).orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//
//    }

    //BETTER
    @GetMapping("/authors/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<AuthorDto> getOneAuthor(@PathVariable("id") Long id) {
        return authorService.findOne(id)
                .map(authorMapper::mapTo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @PutMapping(path = "/authors/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthorDto> fullUpdateAuthor(@PathVariable("id") Long id, @Valid @RequestBody AuthorDto authorDto){
        if(!authorService.exists(id)){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        authorDto.setId(id);
        AuthorEntity authorEntity = authorMapper.mapFrom(authorDto);
        AuthorEntity savedAuthorEntity = authorService.save(authorEntity);
        authorMapper.mapTo(savedAuthorEntity);
        return new ResponseEntity<>(
                authorMapper.mapTo(savedAuthorEntity),
                HttpStatus.OK);
    }

    @PatchMapping(path =  "/authors/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthorDto> partialUpdate(@PathVariable("id") Long id, @Valid @RequestBody AuthorDto authorDto){
        if(!authorService.exists(id)){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        AuthorEntity authorEntity = authorMapper.mapFrom(authorDto);
        AuthorEntity savedAuthorEntity = authorService.update(id,authorEntity);
        authorMapper.mapTo(savedAuthorEntity);
        return new ResponseEntity<>(
                authorMapper.mapTo(savedAuthorEntity),
                HttpStatus.OK);
    }

    @DeleteMapping(path = "/authors/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity deleteAuthor(@PathVariable("id") Long id){
        authorService.delete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

