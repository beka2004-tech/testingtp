<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
  <meta charset="UTF-8">
  <title>Add travel</title>
  <link rel="stylesheet" href="css/style.css">
</head>
<body>
<h2>Ajouter un trajet<sup>*</sup></h2>

<form action="reservation" method="post">
  <table>
    <tr>
      <td><strong>Départ</strong></td>
      <td>
        <label for="departureStation">Gare</label> :
        <select name="departureStation" id="departureStation">
          <option value="Paris-Gare-de-Lyon" selected>Paris-Gare-de-Lyon</option><!-- to ease testing - remove afterward -->
          <c:forEach var="stationName" items="${requestScope.stationNames}">
            <option value="${stationName}">${stationName}</option>
          </c:forEach>
        </select>
      </td>
      <td><label for="departureDate">Date</label> :
        <input type="date" name="departureDate" id="departureDate">
      </td>
      <td>
        <label for="departureTime">Heure</label> :
        <input type="time" name="departureTime" id="departureTime" value="07:12">
      </td>
    </tr>
    <tr>
      <td><strong>Arrivée</strong></td>
      <td><label for="arrivalStation">Gare</label> :
        <select name="arrivalStation" id="arrivalStation">
          <option value="Marseille-Saint-Charles" selected>Marseille-Saint-Charles</option>
          <c:forEach var="stationName" items="${requestScope.stationNames}">
            <option value="${stationName}">${stationName}</option>
          </c:forEach>
        </select>
      </td>
      <td>
        <label for="arrivalDate">Date</label> :
        <input type="date" name="arrivalDate" id="arrivalDate">
      </td>
      <td>
        <label for="arrivalTime">Heure</label> :
        <input type="time" name="arrivalTime" id="arrivalTime" value="10:48">
      </td>
    </tr>
    <tr>
      <td><strong>Placement</strong></td>
      <td>
        <label for="trainNumber">Numéro de train</label> :
        <input type="text" name="trainNumber" id="trainNumber" value="TGV-5401">
      </td>
      <td>
        <label for="wagonNumber">Numéro de voiture</label> :<br>
        <input type="number" min="1" max="8" name="wagonNumber" id="wagonNumber" value="1">
      </td>
      <td>
        <label for="seatNumber">Numéro de siège</label> :<br>
        <input type="number" min="1" name="seatNumber" id="seatNumber" value="1">
      </td>
    </tr>
  </table>
  <input type="hidden" name="id" value="${requestScope.resaId}">
  <input type="submit" name="operation" value="Ajouter ce trajet">
</form>
<p>* <em>Aide : utilisez la date d'hier pour créer un trajet valide dans ce formulaire.</em></p>

</body>
</html>
