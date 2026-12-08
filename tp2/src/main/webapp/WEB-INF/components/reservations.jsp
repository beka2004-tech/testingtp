<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html; charset=UTF-8" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Liste de vos réservations</title>
    <link rel="stylesheet" href="css/style.css">
    <script src="js/sorter.js"></script>
</head>
<body>
<h2>Liste des réservations</h2>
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

    <c:forEach var="resa" items="${requestScope.reservationList}">
        <c:set var="passenger" value="${requestScope.passengerMap[resa.passengerContact]}"/>
        <tr>
            <td><em><a href="reservation?id=${resa.id}">${resa.id}</a></em></td>
            <td>${passenger.firstName} ${passenger.lastName}</td>
            <c:choose>
                <c:when test="${empty resa.travels}">
                    <td></td><td></td><td></td>
                </c:when>
                <c:otherwise>
                    <td>${resa.travels.getFirst().departure.station().name()}</td>
                    <td>${resa.travels.getLast().arrival.station().name()}</td>
                    <td>${resa.travels.getFirst().departure.dateTime().format(applicationScope.formatter)}</td>
                </c:otherwise>
            </c:choose>
        </tr>
    </c:forEach>
</table>
</body>
</html>
