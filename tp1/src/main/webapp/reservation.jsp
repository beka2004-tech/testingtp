<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="fr.univlyon1.m1if.m1if03.base.classses.reservation.Reservation" %>
<%@ page import="fr.univlyon1.m1if.m1if03.base.classses.reservation.Travel" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:useBean id="reservations" scope="application" beanName="reservations" type="java.util.Map"/>
<html>
<head>
    <meta charset="UTF-8">
    <title>Réservation ${requestScope.reservationId}</title>
    <link rel="stylesheet" href="css/style.css">
    <script src="js/sorter.js"></script>
</head>
<body>
<h1>Réservation  ${requestScope.reservationId}</h1>
<% Long resaId = (Long) request.getAttribute("reservationId"); %>
<% Reservation resa = (Reservation) reservations.get(resaId); %>
<table>
    <tr>
        <td>ID:</td> <td><%= resaId %></td>
    </tr>
    <tr>
        <td>Créateur:</td> <td><%= resa.getCreator().getLogin() %></td>
    </tr>
    <tr>
        <td>Passager :</td> <td><%= resa.getPassenger().getFirstName()%> <%=resa.getPassenger().getLastName()%></td>
    </tr>
    <tr>
        <td>Prix :</td> <td><%= resa.getPrice()%></td>
    </tr>
    <tr>
        <td>Itinéraire :</td>
        <ol>
            <c:forEach items="<%=resa.getTravels()%>" var="travel">
                <li>${travel.toString()}</li>
            </c:forEach>
        </ol>
    </tr>
</table>

<hr>

<h2>Ajouter un trajet</h2>

<form action="reservation" method="post">
    <table>
        <tr>
            <td><strong>Départ</strong></td>
            <td>Gare :
                <select name="departureStation" value="Paris-Gare-de-Lyon">
                    <option value="Paris-Gare-de-Lyon" selected>Paris-Gare-de-Lyon</option><!-- to ease testing - remove afterward -->
                    <c:forEach var="stationName" items="${applicationScope.geography.stationNames}">
                        <option value="${stationName}">${stationName}</option>
                    </c:forEach>
                </select>
            </td>
            <td>
                Date :
                <input type="date" name="departureDate">
            </td>
            <td>
                Heure :
                <input type="time" name="departureTime" value="07:12">
            </td>
        </tr>
        <tr>
            <td><strong>Arrivée</strong></td>
            <td>Gare :
                <select name="arrivalStation">
                    <option value="Marseille-Saint-Charles" selected>Marseille-Saint-Charles</option>
                    <c:forEach var="stationName" items="${applicationScope.geography.stationNames}">
                        <option value="${stationName}">${stationName}</option>
                    </c:forEach>
                </select>
            </td>
            <td>
                Date :
                <input type="date" name="arrivalDate">
            </td>
            <td>
                Heure :
                <input type="time" name="arrivalTime" value="10:48">
            </td>
        </tr>
        <tr>
            <td><strong>Placement</strong></td>
            <%-- TODO: récupérer les infos du train en fonction du trajet proposé par la classe Geography
                 et renseigner le numéro de train, les numéros de voitures du train, et les numéros de sièges --%>
            <td>
                Numéro de train :<br>
                <input type="text" name="trainNumber" value="TGV-5401">
            </td>
            <td>
                Numéro de voiture :<br>
                <input type="number" min="1" max="8" name="wagonNumber" value="1">
            </td>
            <td>
                Numéro de siège :<br>
                <input type="number" min="1" name="seatNumber" value="1">
            </td>
        </tr>
    </table>
    <input type="hidden" name="id" value="<%= resaId %>">
    <input type="submit" name="operation" value="Ajouter ce trajet">
</form>
TODO...
<hr>

<h2>Modifier le passager</h2>

<form action="reservation" method="post">
    <ul>
        <li><label>Prénom : <input type="text" name="passengerFirstName"></label></li>
        <li><label>Nom : <input type="text" name="passengerLastName"></label></li>
        <li>Email : <%= resa.getPassenger().getContact() %></li>
    </ul>
    <input type="hidden" name="id" value="<%= resaId %>">
    <input type="submit" name="operation" value="Modifier le passager">
</form>

</body>
</html>
