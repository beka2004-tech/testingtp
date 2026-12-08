
package fr.univlyon1.m1if.m1if03.trains_customers.controllers;

 

import fr.univlyon1.m1if.m1if03.trains_customers.daos.CustomerDao;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

 

@Controller

@RequestMapping("/admin")

public class AdminController {

 

    @Autowired

    private CustomerDao customerDao;

 

    @GetMapping("/listAllCustomers")

    public String listAllCustomers(Model model) {

        model.addAttribute("customers", customerDao.findAll());

        return "customers"; // template customers.html

    }

}

