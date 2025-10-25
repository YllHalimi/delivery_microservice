package com.bayzdelivery;

import com.bayzdelivery.model.Users;
import com.bayzdelivery.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

@SpringBootApplication
@EnableAsync
public class BayzDeliveryApplication {

    Logger log = LoggerFactory.getLogger(BayzDeliveryApplication.class);
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    public static void main(String[] args) {
        SpringApplication.run(BayzDeliveryApplication.class, args);

    }

    @EventListener(ApplicationReadyEvent.class)
    void init() {
        List<Users> users = userRepository.findAll();
        if (users.isEmpty()) {
            Users user = new Users();
            user.setUsername("yll");
            user.setPassword(bCryptPasswordEncoder.encode("123456"));
            user.setRole("ADMIN");
            userRepository.save(user);
            log.info("user has been created");
        }else if(users.size() ==1){
            Users user = new Users();
            user.setUsername("klienti");
            user.setPassword(bCryptPasswordEncoder.encode("123456"));
            user.setRole("USER");
            userRepository.save(user);
            log.info("user has been created");
        }
    }

}
