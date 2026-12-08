<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Passager</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<c:choose>
    <c:when test="${requestScope.create}">
        <h2>Création d'un passager</h2>
        <p>Pour créer une nouvelle réservation, identifiez la passagère ou le passager !</p>
    </c:when>
    <c:otherwise>
        <h2>Mise à jour d'un passager</h2>
    </c:otherwise>
</c:choose>

<form action="reservation" method="post">
    <table>
        <tr>
            <td><label for="passengerFirstName">Prénom</label> :</td>
            <td><input type="text" name="passengerFirstName" id="passengerFirstName" value="${requestScope.passenger.firstName}"></td>
        </tr>
        <tr>
            <td><label for="passengerLastName">Nom</label> :</td>
            <td><input type="text" name="passengerLastName" id="passengerLastName" value="${requestScope.passenger.lastName}"></td>
        </tr>
        <tr>
            <td><label for="passengerContact">Email</label> :</td>
            <td><input type="text" name="passengerContact" id="passengerContact"
                       value="${requestScope.passenger.contact}" ${requestScope.create ? "" : "disabled"}></td>
        </tr>
    </table>
    <input type="hidden" name="id" value="${requestScope.resaId}">
    <input type="submit" name="operation" value='${requestScope.create ? "Créer" : "Modifier le passager"}'>
</form>

</body>
</html>
