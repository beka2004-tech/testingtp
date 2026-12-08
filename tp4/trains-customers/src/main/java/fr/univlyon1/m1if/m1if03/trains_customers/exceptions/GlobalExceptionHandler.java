
package fr.univlyon1.m1if.m1if03.trains_customers.exceptions;

 

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MissingServletRequestParameterException;

import org.springframework.web.bind.annotation.ControllerAdvice;

import org.springframework.web.bind.annotation.ExceptionHandler;

 

import javax.naming.AuthenticationException;

import javax.naming.NameNotFoundException;

 

/**

* Gestion centralisée des exceptions levées par les contrôleurs.

* Chaque exception est traduite en un code HTTP et une explication.

*/

@ControllerAdvice

public class GlobalExceptionHandler {

 

    // Client introuvable dans le DAO

    @ExceptionHandler(NameNotFoundException.class)

    public ResponseEntity<String> handleNotFound(NameNotFoundException e) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ce client n'existe pas.");

    }

 

    // Informations de connexion incorrectes

    @ExceptionHandler(AuthenticationException.class)

    public ResponseEntity<String> handleAuthentication(AuthenticationException e) {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Informations de connexion incorrectes.");

    }

 

    // Levée par le ConnectionManager quand le client n'est pas connecté

    @ExceptionHandler(IllegalStateException.class)

    public ResponseEntity<String> handleNotConnected(IllegalStateException e) {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Vous devez être connecté.");

    }

 

    // Paramètre obligatoire absent de la requête (ex : /customers/update sans name)

    @ExceptionHandler(MissingServletRequestParameterException.class)

    public ResponseEntity<String> handleMissingParam(MissingServletRequestParameterException e) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Paramètre manquant : " + e.getParameterName());

    }

}

