//package com.harshit.database.controllers;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.harshit.database.TestDataUtil;
//import com.harshit.database.domain.dto.AuthorDto;
//import com.harshit.database.domain.entities.AuthorEntity;
//import com.harshit.database.services.AuthorService;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.http.MediaType;
//import org.springframework.test.annotation.DirtiesContext;
//import org.springframework.test.context.junit.jupiter.SpringExtension;
//
////import org.springframework.web.servlet.MockMvc;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
//import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
//
//
//@SpringBootTest
//@ExtendWith(SpringExtension.class)
//@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
//@AutoConfigureMockMvc
//
//
//public class AuthorControllerIntegrationTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//    @Autowired
//    private AuthorService authorService;
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Test
//    public void testThatListAuthorsReturnHttpStatus200() throws Exception {
//        mockMvc.perform(
//                MockMvcRequestBuilders.get("/authors").contentType(MediaType.APPLICATION_JSON)
//        ).andExpect(
//                MockMvcResultMatchers.status().isOk()
//        );
//    }
//
//    @Test
//    public void testThatListAuthorsReturnsListOfAuthors() throws Exception {
//        AuthorEntity testAuthor = TestDataUtil.createTestAuthorA();
//        authorService.save(testAuthor);
//
//        mockMvc.perform(
//                MockMvcRequestBuilders.get("/authors")
//        ).andExpect(
//                MockMvcResultMatchers.jsonPath("$[0].id").isNumber()
//        ).andExpect(
//                MockMvcResultMatchers.jsonPath("$[0].name").value("Randhir Maan")
//        ).andExpect(
//                MockMvcResultMatchers.jsonPath("$[0].age").value(40)
//        );
//    }
//
//    @Test
//    public void testThatGetAuthorsReturnHttpStatus200() throws Exception {
//        AuthorEntity testAuthor = TestDataUtil.createTestAuthorA();
//        authorService.save(testAuthor);
//
//        mockMvc.perform(
//                MockMvcRequestBuilders.get("/authors/1")
//                        .contentType(MediaType.APPLICATION_JSON)
//        ).andExpect(
//                MockMvcResultMatchers.status().isOk()
//        );
//    }
//    @Test
//    public void testThatGetAuthorsReturnHttpStatus404NotFound() throws Exception {
//        AuthorEntity testAuthor = TestDataUtil.createTestAuthorA();
//        authorService.save(testAuthor);
//
//        mockMvc.perform(
//                MockMvcRequestBuilders.get("/authors/9")
//                        .contentType(MediaType.APPLICATION_JSON)
//        ).andExpect(
//                MockMvcResultMatchers.status().isNotFound()
//        );
//    }
//
//    @Test
//    public void testThatAuthorsReturnsOneAuthorOfAuthors() throws Exception {
//        AuthorEntity testAuthor = TestDataUtil.createTestAuthorA();
//        authorService.save(testAuthor);
//
//        mockMvc.perform(
//                MockMvcRequestBuilders.get("/authors/1")
//        ).andExpect(
//                MockMvcResultMatchers.jsonPath("$.id").value(1)
//        ).andExpect(
//                MockMvcResultMatchers.jsonPath("$.name").value("Randhir Maan")
//        ).andExpect(
//                MockMvcResultMatchers.jsonPath("$.age").value(40)
//        );
//    }
//
//    @Test
//    public void testThatAuthorFullUpdateReturns400NotFound() throws Exception {
//        AuthorDto authorDto = TestDataUtil.createTestAuthorDto();
//        String authorDtoJson = objectMapper.writeValueAsString(authorDto);
//
//        mockMvc.perform(
//                MockMvcRequestBuilders.put("/authors/1")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(authorDtoJson)
//        ).andExpect(
//                MockMvcResultMatchers.status().isNotFound()
//        );
//    }
//
//    @Test
//    public void testThatAuthorFullUpdateReturns200Found() throws Exception {
//
//        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();
//        AuthorEntity savedAuthorEntity = authorService.save(authorEntity);
//
//        AuthorDto authorDto = TestDataUtil.createTestAuthorDto();
//        String authorDtoJson = objectMapper.writeValueAsString(authorDto);
//
//        mockMvc.perform(
//                MockMvcRequestBuilders.put("/authors/" + savedAuthorEntity.getId())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(authorDtoJson)
//        ).andExpect(
//                MockMvcResultMatchers.status().isOk()
//        );
//    }
//
//    @Test
//    public void testThatAuthorFullUpdateReturnsUpdatedAuthor() throws Exception {
//
//        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();
//        AuthorEntity savedAuthorEntity = authorService.save(authorEntity);
//
//        AuthorEntity authorDto = TestDataUtil.createTestAuthorB();
//        authorDto.setId(savedAuthorEntity.getId());
//        String authorDtoJson = objectMapper.writeValueAsString(authorDto);
//
//        mockMvc.perform(
//                MockMvcRequestBuilders.put("/authors/" + savedAuthorEntity.getId())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(authorDtoJson)
//        ).andExpect(
//                MockMvcResultMatchers.jsonPath("$.id").value(savedAuthorEntity.getId())
//        ).andExpect(
//                MockMvcResultMatchers.jsonPath("$.name").value(authorDto.getName())
//        ).andExpect(
//                MockMvcResultMatchers.jsonPath("$.age").value(authorDto.getAge())
//        );
//    }
//
//    @Test
//    public void testThatAuthorDeleteReturns204NoContent() throws Exception {
//
//        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();
//        AuthorEntity savedAuthorEntity = authorService.save(authorEntity);
//
//        mockMvc.perform(
//                MockMvcRequestBuilders.delete("/authors/" + savedAuthorEntity.getId())
//                        .contentType(MediaType.APPLICATION_JSON)
//        ).andExpect(
//                MockMvcResultMatchers.status().isNoContent()
//        );
//    }
//}
