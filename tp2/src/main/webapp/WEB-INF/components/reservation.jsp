<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<c:set var="resa" value="${requestScope.reservation}"/>
<c:set var="passenger" value="${requestScope.passenger}"/>
<html>
<head>
    <meta charset="UTF-8">
    <title>Réservation ${resa.id}</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<h2>Réservation</h2>
<table>
    <tr>
        <td>Numéro :</td> <td>${resa.id}</td>
    </tr>
    <tr>
        <td>Créateur :</td>
        <td>${resa.creatorLogin}</td>
    </tr>
    <tr>
        <td>Passager :</td>
        <td>${passenger.firstName} ${passenger.lastName} (${passenger.contact})</td>
        <td>
            <form action="passenger" method="get">
                <input type="hidden" name="resaId" value="${resa.id}">
                <input type="hidden" name="passengerId" value="${passenger.contact}">
                <input type="submit" value="Modifier">
            </form>
        </td>
    </tr>
    <tr>
        <td>Prix :</td> <td>${requestScope.price}€</td>
    </tr>
    <tr>
        <td>Itinéraire :</td>
        <td>
            <ol>
                <c:forEach var="travel" items="${requestScope.travels}">
                    <li>${travel}</li>
                </c:forEach>
            </ol>
        </td>
        <td><button onclick="location = 'add-travel?resaId=${resa.id}';">Ajouter un trajet</button></td>
    </tr>
</table>

</body>
</html>
