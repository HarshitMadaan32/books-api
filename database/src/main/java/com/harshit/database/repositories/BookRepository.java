package com.harshit.database.repositories;

import com.harshit.database.domain.entities.BooksEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends CrudRepository<BooksEntity, String>,
        PagingAndSortingRepository<BooksEntity, String> {
}
