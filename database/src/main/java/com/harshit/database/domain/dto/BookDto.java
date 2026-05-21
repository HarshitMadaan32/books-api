package com.harshit.database.domain.dto;

import com.harshit.database.services.AuthorService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookDto {

    @NotBlank(message = "ISBN is required")
    @Size(min = 1, max = 13, message = "ISBN must be between 1 and 13 characters")
    private String isbn;

    @NotBlank(message = "Book Title is required")
    private String title;

    private AuthorDto author;
}
