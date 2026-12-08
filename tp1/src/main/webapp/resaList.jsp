<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="fr.univlyon1.m1if.m1if03.base.classses.geography.Stop" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Liste de vos réservations</title>
    <link rel="stylesheet" href="css/style.css">
    <script src="js/sorter.js"></script>
</head>
<body>
<h1>Menu</h1>

<h2>Liste de vos réservations</h2>
<p>(cliquez sur les titres de colonnes pour trier)</p>
<br>
<table id="resaTable">
    <tr>
        <th onclick="sortTable('resaTable', 0)">Numéro</th>
        <th onclick="sortTable('resaTable', 1)">Passager</th>
        <th onclick="sortTable('resaTable', 2)">Gare de départ</th>
        <th onclick="sortTable('resaTable', 3)">Gare d'arrivée</th>
        <th onclick="sortTable('resaTable', 4)">Date de départ</th>

    </tr>

    <c:forEach var="resa" items="${applicationScope['reservations'].values()}">
        <tr>
            <form action="reservation" method="post">
                <td><em><a href="reservation?id=${resa.id}">${resa.id}</a></em></td>
                <td>${resa.passenger.firstName} ${resa.passenger.lastName}</td>
                <td>${resa.travels.isEmpty()?"":resa.travels.getFirst().getDeparture().station().name()}</td>
                <td>${resa.travels.isEmpty()?"":resa.travels.getLast().getDeparture().station().name()}</td>
                <td>${resa.travels.isEmpty()?"":resa.travels.getFirst().getDeparture().dateTime().format(Stop.FORMATTER)}</td>
            </form>
            <%-- TODO Rajouter les boutons pour modifier un trajet, supprimer une réservation... --%>
        </tr>
    </c:forEach>
</table>

<h2>Création d'une réservation</h2>
<p>Pour créer une nouvelle réservation, identifiez d'abord la passagère ou le passager !</p>
<form action="reservation" method="post">
<ul>
    <li><label>Prénom : <input type="text" name="passengerFirstName"></label></li>
    <li><label>Nom : <input type="text" name="passengerLastName"></label></li>
    <li><label>Email : <input type="text" name="passengerContact"></label></li>
</ul>
<input type="submit" name="operation" value="Créer">
</form>
</body>
</html>
