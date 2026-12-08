<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
  <meta charset="UTF-8">
  <title>Rechercher un itinéraire</title>
  <link rel="stylesheet" href="css/style.css">
</head>
<body>
<h2>Rechercher un itinéraire en train</h2>

<form action="itinerary" method="post">
  <table>
    <tr>
      <td><strong>Départ</strong></td>
      <td>
        <label for="departureStationName">Gare</label> :
        <select name="departureStationName" id="departureStationName">
          <c:forEach var="stationName" items="${requestScope.stationNames}">
            <option value="${stationName}" ${stationName == param.departureStationName ? 'selected' : ''}>${stationName}</option>
          </c:forEach>
        </select>
      </td>
    </tr>
    <tr>
      <td><strong>Destination</strong></td>
      <td><label for="arrivalStationName">Gare</label> :
        <select name="arrivalStationName" id="arrivalStationName">
          <c:forEach var="stationName" items="${requestScope.stationNames}">
            <option value="${stationName}" ${stationName == param.arrivalStationName ? 'selected' : ''}>${stationName}</option>
          </c:forEach>
        </select>
      </td>
    </tr>
    <tr>
      <td><label for="earliestDate">Date</label> :
        <input type="date" name="earliestDate" id="earliestDate" value="${param.earliestDate}">
      </td>
      <td>
        <label for="earliestTime">Heure</label> :
        <input type="time" name="earliestTime" id="earliestTime" value="${param.earliestTime}">
      </td>
    </tr>
  </table>
  <input type="submit" name="operation" value="Rechercher">
</form>

<c:if test="${not empty requestScope.errorMessage}">
  <p><strong>${requestScope.errorMessage}</strong></p>
</c:if>

<c:if test="${not empty requestScope.itinerary}">
  <form action="itinerary" method="post">
    <table>
      <c:forEach var="t" items="${requestScope.itinerary}">
        <tr>
          <td>${t}</td>
          <td>
            Numéro de voiture :<br>
            <input type="number" min="1" max="8" name="${t.departure.station().name()}_wagonNumber" value="1">
          </td>
          <td>
            Numéro de siège :<br>
            <input type="number" min="1" name="${t.departure.station().name()}_seatNumber" value="1">
          </td>
        </tr>
      </c:forEach>
    </table>
    <input type="submit" name="operation" value="Réserver ce trajet">
  </form>
</c:if>
<hr>
<p>* <em>Aide : les trains partent entre hier et dans 3 jours, par exemple "Paris-Gare-du-Nord" &rarr; "London St Pancras International" demain à partir de 06:00.</em></p>

</body>
</html>
