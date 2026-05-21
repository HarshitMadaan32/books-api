package com.harshit.database.domain.entities;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "books")
public class BookEntity {

   @Id
   private String isbn;

   private String title;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "author_id")
   private AuthorEntity authorEntity;

}
