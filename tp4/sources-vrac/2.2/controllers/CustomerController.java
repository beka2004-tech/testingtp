package fr.univlyon1.m1if.m1if03.trains-customers.controllers;

import fr.univlyon1.m1if.m1if03.trains-customers.classes.Customer;
import fr.univlyon1.m1if.m1if03.trains-customers.services.ConnectionManager;
import fr.univlyon1.m1if.m1if03.trains-customers.daos.CustomerDao;
import fr.univlyon1.m1if.m1if03.trains-customers.services.HttpSessionConnectionManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

import javax.naming.AuthenticationException;
import javax.naming.NameNotFoundException;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    // Injection des dépendances

    //TODO remplacer ce qui suit par une injection de dépendances via Spring
    CustomerDao customerDao = new CustomerDao();
    ConnectionManager connectionManager = new HttpSessionConnectionManager();

    //TODO supprimer le constructeur une fois l'injection de dépendances mise en place
    public CustomerController() {
        // Injection manuelle des dépendances
        ((HttpSessionConnectionManager) connectionManager).setCustomerDao(customerDao);
    }

    // Méthodes de service

    @GetMapping("/hello")
    public String greeting(@RequestParam(name = "name", required = false, defaultValue = "inconnu") String name, Model model) {
        Customer customer = null;
        try {
            customer = customerDao.findByName(name);
            model.addAttribute("customer", customer);
            return "hello"; // nom du template Thymeleaf
        } catch (NameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ce client n'existe pas.");
        }
    }

    @PostMapping("/connect")
    public ModelAndView greeting(@RequestParam(name = "login", required = false, defaultValue = "anonymous") String login, @RequestParam(name = "name", required = false, defaultValue = "inconnu") String name, ModelMap model, HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        Customer customer = new Customer(login, name);
        connectionManager.connect(request, response, customer);
        model.put("customer", customer);
        return new ModelAndView("hello", model);
    }

    @GetMapping("/reload")
    public String reload(HttpServletRequest request, Model model) {
        String customerId = connectionManager.getCustomerId(request);
        try {
            model.addAttribute("customer", customerDao.findOne(customerId));
        } catch (NameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ce client n'existe pas.");
        }
        return "hello";
    }

    @RequestMapping("/update")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void update(@RequestParam("name") String name, HttpServletRequest request, HttpServletResponse response) {
        try {
            connectionManager.updateCustomer(request, response, name);
        } catch (NameNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ce client n'existe pas.");
        } catch (IllegalStateException e) {
            // TODO renvoyer la bonne erreur HTTP
        }
    }

    @RequestMapping("/deco")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void deco(HttpServletRequest request) {
        connectionManager.disconnect(request);
    }
}
