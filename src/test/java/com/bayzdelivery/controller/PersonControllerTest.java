package com.bayzdelivery.controller;

import com.bayzdelivery.model.Person;
import com.bayzdelivery.model.enums.PersonType;
import com.bayzdelivery.service.PersonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PersonController.class)
public class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PersonService personService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testRegisterPerson() throws Exception {
        Person mockPerson = new Person();
        mockPerson.setId(1L);
        mockPerson.setName("John Doe");
        mockPerson.setEmail("john@example.com");
        mockPerson.setPersonType(PersonType.CUSTOMER);

        Mockito.when(personService.save(Mockito.any(Person.class))).thenReturn(mockPerson);

        mockMvc.perform(post("/persons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockPerson)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(mockPerson.getId()))
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    public void testGetAllPersons() throws Exception {
        Person person1 = new Person();
        person1.setId(1L);
        person1.setName("Alice");

        Person person2 = new Person();
        person2.setId(2L);
        person2.setName("Bob");

        Mockito.when(personService.getAll()).thenReturn(Arrays.asList(person1, person2));

        mockMvc.perform(get("/persons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("Alice"))
                .andExpect(jsonPath("$[1].name").value("Bob"));
    }

    @Test
    public void testGetPersonByIdFound() throws Exception {
        Person person = new Person();
        person.setId(1L);
        person.setName("Charlie");

        Mockito.when(personService.findById(1L)).thenReturn(person);

        mockMvc.perform(get("/persons/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Charlie"));
    }

    @Test
    public void testGetPersonByIdNotFound() throws Exception {
        Mockito.when(personService.findById(1L)).thenReturn(null);

        mockMvc.perform(get("/persons/1"))
                .andExpect(status().isNotFound());
    }
}
