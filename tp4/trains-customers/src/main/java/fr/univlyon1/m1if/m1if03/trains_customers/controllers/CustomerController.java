
package fr.univlyon1.m1if.m1if03.trains_customers.controllers;

 

import fr.univlyon1.m1if.m1if03.trains_customers.classes.Customer;

import fr.univlyon1.m1if.m1if03.trains_customers.daos.CustomerDao;

import fr.univlyon1.m1if.m1if03.trains_customers.services.ConnectionManager;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.ui.ModelMap;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.ModelAndView;

 

import javax.naming.AuthenticationException;

import javax.naming.NameNotFoundException;

 

@Controller

@RequestMapping("/customers")

public class CustomerController {

 

    // Injection des dépendances par Spring

    @Autowired

    private CustomerDao customerDao;

 

    @Autowired

    private ConnectionManager connectionManager;

 

    // Méthodes de service

    // Les exceptions sont traitées par GlobalExceptionHandler

 

    @GetMapping("/hello")

    public String greeting(@RequestParam(name = "name", required = false, defaultValue = "inconnu") String name, Model model) throws NameNotFoundException {

        model.addAttribute("customer", customerDao.findByName(name));

        return "hello"; // nom du template Thymeleaf

    }

 

    @PostMapping("/connect")

    public ModelAndView greeting(@RequestParam(name = "login", required = false, defaultValue = "anonymous") String login, @RequestParam(name = "name", required = false, defaultValue = "inconnu") String name, ModelMap model, HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {

        Customer customer = new Customer(login, name);

        connectionManager.connect(request, response, customer);

        model.put("customer", customer);

        return new ModelAndView("hello", model);

    }

 

    @GetMapping("/reload")

    public String reload(HttpServletRequest request, Model model) throws NameNotFoundException {

        String customerId = connectionManager.getCustomerId(request);

        model.addAttribute("customer", customerDao.findOne(customerId));

        return "hello";

    }

 

    @RequestMapping("/update")

    @ResponseStatus(code = HttpStatus.NO_CONTENT)

    public void update(@RequestParam("name") String name, HttpServletRequest request, HttpServletResponse response) throws NameNotFoundException {

        connectionManager.updateCustomer(request, response, name);

    }

 

    @RequestMapping("/deco")

    @ResponseStatus(code = HttpStatus.NO_CONTENT)

    public void deco(HttpServletRequest request) {

        connectionManager.disconnect(request);

    }

}

