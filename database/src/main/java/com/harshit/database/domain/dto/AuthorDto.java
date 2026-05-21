package com.harshit.database.domain.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthorDto {

    private Long id;

    @NotBlank(message = "Author name is required and cannot be blank")
    private String name;

    @Min(value = 1, message = "Author age must be a valid number greater than 0")
    private Integer age;
}
