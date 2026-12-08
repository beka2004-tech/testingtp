package fr.univlyon1.m1if.m1if03.base.servlets;

import fr.univlyon1.m1if.m1if03.base.classses.reservation.Customer;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Passenger;
import fr.univlyon1.m1if.m1if03.base.model.Geography;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Cette servlet initialise les objets communs à toute l'application,
 * récupère les infos de l'utilisateur pour les placer dans sa session
 * et affiche l'interface du chat (sans modifier l'URL).
 * &Agrave; noter le fait que l'URL à laquelle elle répond ("/resas") n'est pas le nom de la servlet.
 */
@WebServlet(name = "Connect", value = "/resas")
public class Connect extends HttpServlet {
    // Variables communes pour toute l'application (remplacent la BD).
    // Elles seront stockées dans le contexte applicatif pour pouvoir être accédées par tous les objets de l'application :

    // Map d'objets Customer
    private final Map<String, Customer> customers = new HashMap<>();

    @Override
    public void init(ServletConfig config) throws ServletException {
        // Cette instruction doit toujours être au début de la méthode init() pour pouvoir accéder à l'objet config.
        super.init(config);
        // Récupère le contexte applicatif et y place les variables globales
        ServletContext context = config.getServletContext();
        context.setAttribute("customers", customers);
        // Comme c'est la première servlet à être utilisée, elle met dans le contexte les autres maps dont on va avoir besoin...
        context.setAttribute("passengers", new HashMap<String, Passenger>());
        context.setAttribute("geography", new Geography());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Récupère le client dans l'attribut de session et le place dans la map (qui est un attribut de contexte)
        HttpSession session = request.getSession();
        Customer customer = (Customer) session.getAttribute("customer");
        if(customers.containsKey(customer.getLogin())) {
            response.sendError(HttpServletResponse.SC_CONFLICT);
            return;
        }
        customers.put(customer.getLogin(), customer);
        // Utilise un RequestDispatcher pour "transférer" la requête à un autre objet, en interne du serveur.
        // Ceci n'est pas une redirection HTTP ; le client n'est pas informé de cette redirection.
        // Note :
        //     il existe deux méthodes pour transférer une requête (et une réponse) à l'aide d'un RequestDispatcher : include et forward
        //     voir les différences ici : https://docs.oracle.com/javaee/6/tutorial/doc/bnagi.html
        request.getRequestDispatcher("interface.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Ceci est une redirection HTTP ; le client est informé qu'il doit requêter une autre ressource
        response.sendRedirect("index.html");
    }
}
