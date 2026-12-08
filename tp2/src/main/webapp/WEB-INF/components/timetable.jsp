<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Horaire</title>
    <link rel="stylesheet" href="css/style.css">
    <script src="js/sorter.js"></script>
</head>
<body>
<h2>Horaires</h2>

<form action="timetable" method="get">
    <p>
        <strong>Consulter l'horaire des trains dans une gare.</strong><br>
        <label for="stationName">Gare</label> :
        <select name="stationName" id="stationName">
            <c:forEach var="stationName" items="${requestScope.stationNames}">
                <option value="${stationName}" ${stationName == param.stationName ? 'selected' : ''}>${stationName}</option>
            </c:forEach>
        </select>
        <input type="submit" value="Voir les trains dans cette gare">
    </p>
</form>
<form action="timetable" method="get">
    <p>
        <strong>Rechercher l'horaire d'un train.</strong><br>
        <label for="trainNb">Numéro</label> :
        <select name="trainNb" id="trainNb">
            <c:forEach var="trainNb" items="${requestScope.trainNumbers}">
                <option value="${trainNb}" ${trainNb == param.trainNb ? 'selected' : ''}>${trainNb}</option>
            </c:forEach>
        </select>
        <input type="submit" value="Consulter l'horaire du train">
    </p>
</form>

<c:if test="${not empty requestScope.station}">
    <hr>
    <h2>Arrêts en gare de ${requestScope.station}</h2>
    <table id="stationTable">
        <tr>
            <th onclick="sortTable('stationTable', 0)">Date / heure</th>
            <th onclick="sortTable('stationTable', 1)">Train</th>
            <th onclick="sortTable('stationTable', 2)">Destination</th>
        </tr>
        <c:forEach var="t" items="${requestScope.stationStops}">
            <tr>
                <td>${t.departure.dateTime().format(applicationScope.formatter)}</td>
                <td><strong><a href="timetable?trainNb=${t.trainNb}" title="Cliquez pour voir l'horaire du train">${t.trainNb}</a></strong></td>
                <td><em>&rarr; ${t.arrival.station().name()}</em></td>
            </tr>
        </c:forEach>
    </table>
</c:if>

<c:if test="${not empty requestScope.train}">
    <hr>
    <h2>Horaire du train ${requestScope.train.trainNb}</h2>
    <table id="trainTable">
        <tr>
            <th onclick="sortTable('trainTable', 0)">Date / heure</th>
            <th onclick="sortTable('trainTable', 1)">Gare</th>
            <th></th>
        </tr>
        <c:forEach var="stop" items="${requestScope.trainStops}" varStatus="status">
            <tr>
                <td><em>${stop.dateTime().format(applicationScope.formatter)}</em></td>
                <td>
                    <c:url var="stationUrl" value="timetable">
                        <c:param name="stationName" value="${stop.station().name()}"/>
                    </c:url>
                    <strong><a href="${stationUrl}" title="Cliquez pour voir les trains dans cette gare">${stop.station()}</a></strong>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${requestScope.departureIndex == -1 && !status.last}">
                            <form action="timetable" method="get">
                                <input type="hidden" name="trainNb" value="${requestScope.train.trainNb}">
                                <input type="hidden" name="departureStation" value="${stop.station().name()}">
                                <input type="hidden" name="departureDateTime" value="${stop.dateTime().format(requestScope.isoFormatter)}">
                                <input type="submit" value="Partir de cette gare">
                            </form>
                        </c:when>
                        <c:when test="${requestScope.departureIndex >= 0 && status.index > requestScope.departureIndex}">
                            <form action="timetable" method="get">
                                <input type="hidden" name="trainNb" value="${requestScope.train.trainNb}">
                                <input type="hidden" name="arrivalStation" value="${stop.station().name()}">
                                <input type="hidden" name="arrivalDateTime" value="${stop.dateTime().format(requestScope.isoFormatter)}">
                                <input type="submit" value="Aller jusqu'à cette gare">
                            </form>
                        </c:when>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
    </table>
    <p><strong>TODO:</strong> rajouter les numéros de voiture et de siège avant de valider le trajet.</p>
</c:if>
</body>
</html>
