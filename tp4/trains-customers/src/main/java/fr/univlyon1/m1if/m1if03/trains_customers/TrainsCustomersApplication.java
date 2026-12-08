
package fr.univlyon1.m1if.m1if03.trains_customers;

 

import fr.univlyon1.m1if.m1if03.trains_customers.daos.CustomerDao;

import org.springframework.boot.SpringApplication;

import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.context.annotation.Bean;

import org.springframework.web.context.annotation.ApplicationScope;

 

@SpringBootApplication

public class TrainsCustomersApplication {

 

    public static void main(String[] args) {

        SpringApplication.run(TrainsCustomersApplication.class, args);

    }

 

    @Bean

    @ApplicationScope

    public CustomerDao customerDao() {

        return new CustomerDao();

    }

}

