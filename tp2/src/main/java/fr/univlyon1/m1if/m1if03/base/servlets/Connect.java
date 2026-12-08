package fr.univlyon1.m1if.m1if03.base.servlets;

import fr.univlyon1.m1if.m1if03.base.classses.reservation.Customer;
import fr.univlyon1.m1if.m1if03.base.daos.CustomerDao;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.NameAlreadyBoundException;
import java.io.IOException;

/**
 * Gère la connexion et la déconnexion des clients (paramètre <code>operation</code>).
 */
@WebServlet(name = "Connect", value = "/resas")
public class Connect extends HttpServlet {
    private CustomerDao customers;

    @Override
    public void init(ServletConfig config) throws ServletException {
        // Cette instruction doit toujours être au début de la méthode init() pour pouvoir accéder à l'objet config.
        super.init(config);
        customers = (CustomerDao) config.getServletContext().getAttribute("customers");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (request.getParameter("operation") == null) {
            // Ceci est une redirection HTTP ; le client est informé qu'il doit requêter une autre ressource
            response.sendRedirect("index.html");
            return;
        }
        processRequest(request, response);
    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String operation = request.getParameter("operation");
        if (operation == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Opération non spécifiée.");
            return;
        }
        switch (operation) {
            case "connexion" -> connect(request, response);
            case "deconnexion" -> disconnect(request, response);
            default -> response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Opération non prise en charge : " + operation);
        }
    }

    private void connect(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String login = request.getParameter("login");
        if (login == null || login.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Le login est obligatoire.");
            return;
        }
        Customer customer = new Customer(login, request.getParameter("name"));
        try {
            customers.add(customer);
        } catch (NameAlreadyBoundException e) {
            response.sendError(HttpServletResponse.SC_CONFLICT);
            return;
        }
        request.getSession().setAttribute("login", login);
        request.setAttribute("nbCustomers", customers.findAll().size());
        response.setContentType("text/html;charset=UTF-8");
        request.getRequestDispatcher("/WEB-INF/components/interface.jsp").include(request, response);
    }

    private void disconnect(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Code repris de l'ancienne servlet Deco
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().println("<html>" +
                "<head>" +
                "<title>Disconnected</title>" +
                "</head>" +
                "<body>" +
                "<h2>Vous avez été déconnecté.e</h2>" +
                "<p>Vous allez être redirigé.e vers la page d'accueil.</p>" +
                "</body>" +
                "<script>" +
                "setTimeout(function() {\n" +
                "    window.top.location.href = \"index.html\";\n" +
                "}, 5000);" +
                "</script>" +
                "<html>");
    }
}
