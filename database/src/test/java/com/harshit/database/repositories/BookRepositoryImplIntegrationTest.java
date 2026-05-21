package com.harshit.database.repositories;

import com.harshit.database.TestDataUtil;
import com.harshit.database.domain.entities.AuthorEntity;
import com.harshit.database.domain.entities.BookEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class BookRepositoryImplIntegrationTest {

    public final BookRepository underTest;

    @Autowired
    public BookRepositoryImplIntegrationTest(BookRepository underTest){
        this.underTest = underTest;
    }

    @Test
    public void TestBookCanBeCreatedAndRecalled(){
        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();

        BookEntity book = TestDataUtil.CreateBookEntityTest(authorEntity);
        underTest.save(book);

        Optional<BookEntity> result = underTest.findById(book.getIsbn());

        assertThat(result).isPresent();
//        assertThat(result.get()).isEqualTo(book);
    }

    @Test
    public void TestMultipleBooksCanBeCreatedAndRecalled(){
        AuthorEntity authorEntityA = TestDataUtil.createTestAuthorA();


        BookEntity bookA = TestDataUtil.CreateBookEntityTest(authorEntityA);
        underTest.save(bookA);

        BookEntity bookB = TestDataUtil.CreateBookTestB(authorEntityA);
        underTest.save(bookB);

        BookEntity bookC = TestDataUtil.CreateBookTestC(authorEntityA);
        underTest.save(bookC);

        Iterable<BookEntity> results = underTest.findAll();

        assertThat(results).hasSize(3);

    }

    @Test
    public void BookCanBeUpdated(){
        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();

        BookEntity bookA = TestDataUtil.CreateBookEntityTest(authorEntity);
        underTest.save(bookA);

        bookA.setTitle("UPDATED");

       underTest.save(bookA);
       Optional<BookEntity> result = underTest.findById(bookA.getIsbn());

       assertThat(result).isPresent();
//       assertThat(result.get()).isEqualTo(bookA);
    }
    @Test
    public void BookCanBeDeleted(){
        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();


        BookEntity bookA = TestDataUtil.CreateBookEntityTest(authorEntity);
        underTest.save(bookA);

        underTest.deleteById(bookA.getIsbn());

        Optional<BookEntity> book = underTest.findById(bookA.getIsbn());
        assertThat(book).isEmpty();
    }
}
