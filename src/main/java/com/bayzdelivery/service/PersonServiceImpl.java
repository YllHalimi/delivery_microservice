package com.bayzdelivery.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.bayzdelivery.exceptions.PersonException;
import com.bayzdelivery.model.enums.PersonType;
import com.bayzdelivery.repositories.PersonRepository;
import com.bayzdelivery.model.Person;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class PersonServiceImpl implements PersonService {

    private static final Logger LOG = LoggerFactory.getLogger(PersonServiceImpl.class);

    @Autowired
    PersonRepository personRepository;

    @Override
    public List<Person> getAll() {
        List<Person> personList = new ArrayList<>();
        personRepository.findAll().forEach(personList::add);
        return personList;
    }

    public Person save(Person p) {
        if (p.getEmail() == null || p.getEmail().isBlank() ||
                p.getPersonType() == null || !isValidRole(p.getPersonType()) ||
                p.getRegistrationNumber() == null || p.getRegistrationNumber().isBlank()) {
            throw new PersonException("Email, type, and registration number are required", HttpStatus.BAD_REQUEST);
        }
        if (personRepository.existsByEmailAndRegistrationNumber(p.getEmail(), p.getRegistrationNumber())) {
            throw new PersonException("A person with this email and registration number already exists", HttpStatus.CONFLICT);
        }

        LOG.info("person with registration number: {} is created", p.getRegistrationNumber());
        return personRepository.save(p);
    }

    private boolean isValidRole(PersonType role) {
        for (PersonType validRole : PersonType.values()) {
            if (validRole == role) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Person findById(Long personId) {
        Optional<Person> dbPerson = personRepository.findById(personId);
        return dbPerson.orElse(null);
    }
}
