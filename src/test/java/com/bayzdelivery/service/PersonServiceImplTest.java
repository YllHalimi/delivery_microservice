package com.bayzdelivery.service;

import com.bayzdelivery.exceptions.PersonException;
import com.bayzdelivery.model.Person;
import com.bayzdelivery.model.enums.PersonType;
import com.bayzdelivery.repositories.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PersonServiceImplTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonServiceImpl personService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetAll_ShouldReturnAllPersons() {
        Person person1 = new Person();
        person1.setId(1L);

        Person person2 = new Person();
        person2.setId(2L);

        when(personRepository.findAll()).thenReturn(Arrays.asList(person1, person2));

        List<Person> result = personService.getAll();
        assertEquals(2, result.size());
        verify(personRepository, times(1)).findAll();
    }

    @Test
    public void testSave_ValidPerson_ShouldSave() {
        Person person = new Person();
        person.setEmail("test@example.com");
        person.setPersonType(PersonType.DELIVERY_MAN);
        person.setRegistrationNumber("REG123");

        when(personRepository.existsByEmailAndRegistrationNumber(anyString(), anyString())).thenReturn(false);
        when(personRepository.save(any(Person.class))).thenReturn(person);

        Person saved = personService.save(person);
        assertNotNull(saved);
        verify(personRepository).save(person);
    }

    @Test
    public void testSave_MissingEmail_ShouldThrowException() {
        Person person = new Person();
        person.setPersonType(PersonType.DELIVERY_MAN);
        person.setRegistrationNumber("REG123");

        PersonException exception = assertThrows(PersonException.class, () -> {
            personService.save(person);
        });

        assertEquals("Email, type, and registration number are required", exception.getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    public void testSave_InvalidPersonType_ShouldThrowException() {
        Person person = new Person();
        person.setEmail("test@example.com");
        person.setPersonType(null);
        person.setRegistrationNumber("REG123");

        PersonException exception = assertThrows(PersonException.class, () -> {
            personService.save(person);
        });

        assertEquals("Email, type, and registration number are required", exception.getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    public void testSave_DuplicateEmailAndRegNumber_ShouldThrowConflict() {
        Person person = new Person();
        person.setEmail("test@example.com");
        person.setPersonType(PersonType.CUSTOMER);
        person.setRegistrationNumber("REG123");

        when(personRepository.existsByEmailAndRegistrationNumber("test@example.com", "REG123"))
                .thenReturn(true);

        PersonException exception = assertThrows(PersonException.class, () -> {
            personService.save(person);
        });

        assertEquals("A person with this email and registration number already exists", exception.getMessage());
        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
    }

    @Test
    public void testFindById_WhenExists_ShouldReturnPerson() {
        Person person = new Person();
        person.setId(1L);

        when(personRepository.findById(1L)).thenReturn(Optional.of(person));

        Person result = personService.findById(1L);
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    public void testFindById_WhenNotExists_ShouldReturnNull() {
        when(personRepository.findById(1L)).thenReturn(Optional.empty());

        Person result = personService.findById(1L);
        assertNull(result);
    }
}
