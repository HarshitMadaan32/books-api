package com.harshit.database;

import com.harshit.database.domain.dto.AuthorDto;
import com.harshit.database.domain.dto.BookDto;
import com.harshit.database.domain.entities.AuthorEntity;
import com.harshit.database.domain.entities.BooksEntity;


public final class TestDataUtil {
    private TestDataUtil(){

    }

    public static AuthorEntity createTestAuthorA() {
        return AuthorEntity.builder()
//                .id(1L)
                .name("Randhir Maan")
                .age(40)
                .build();
    }

    public static  AuthorEntity createTestAuthorB() {
        return AuthorEntity.builder()
                .name("Babbu Maan")
                .age(42)
                .build();
    }

    public static AuthorEntity createTestAuthorC() {
        return AuthorEntity.builder()
                .name("Sherry Maan")
                .age(43)
                .build();
    }
    public static AuthorDto createTestAuthorDto() {
        return AuthorDto.builder()
                .name("Randhir Maan")
                .age(40)
                .build();
    }

    public static BooksEntity CreateBookEntityTest(AuthorEntity authorEntity) {
        return BooksEntity.builder()
                .isbn("101")
                .title("Olive")
                .authorEntity(authorEntity)
                .build();
    }

    public static BookDto CreateBookDtoTest(final AuthorDto author) {
        return BookDto.builder()
                .isbn("101")
                .title("Olive")
                .author(author)
                .build();
    }

    public static BooksEntity CreateBookTestB(AuthorEntity authorEntity) {
        return BooksEntity.builder()
                .isbn("102")
                .title("Jopp")
                .authorEntity(authorEntity)
                .build();

    }

    public static BooksEntity CreateBookTestC(AuthorEntity authorEntity) {
        return BooksEntity.builder()
                .isbn("103")
                .title("Peace")
                .authorEntity(authorEntity)
                .build();
    }
}
