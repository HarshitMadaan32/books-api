package com.harshit.database.domain.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "authors")

public class AuthorEntity {

    @Id
    @SequenceGenerator(name = "author_id_seq_gen", sequenceName = "author_id_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "author_id_seq_gen")
    private Long id;

    private String name;

    private Integer age;


// Optional: If you want to see an Author's books, you would add this.
    // Notice the cascade is here, so deleting an author deletes their books.
    @OneToMany(mappedBy = "authorEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookEntity> books;

}
