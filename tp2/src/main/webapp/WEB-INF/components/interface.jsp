<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <title>Fast Train</title>
  <link rel="stylesheet" href="css/style.css">
</head>
<body>
<header>
  <h1 class="header-titre">Fast Train</h1>
  <div class="header-titre">Déjà ${requestScope.nbCustomers} clients inscrits sur ce site !</div>
  <p class="header-user">Bonjour <strong>${sessionScope.login}</strong>.</p>
</header>

<div class="wrapper">
  <aside class="menu">
    <h2>Sommaire</h2>
    <div>
      <a href="itinerary" target="content">Rechercher un itinéraire</a>
      <br>
      <a href="timetable" target="content">Consulter un horaire</a>
      <br>
      <a href="passenger?create=true" target="content">Créer une nouvelle réservation</a>
      <br>
      <a href="mesreservations" target="content">Mes réservations</a>
      <br>
      <c:if test="${sessionScope.login == 'admin'}">
        <a href="reservations" target="content">Toutes les réservations</a>
        <br>
      </c:if>
      <a href="resas?operation=deconnexion" target="content">D&eacute;connexion</a>
    </div>
  </aside>

  <article class="contenu">
    <iframe src="mesreservations" name="content" style="border: none; width: 100%; height: 500px;"></iframe>
  </article>
</div>

<footer>
  <div>Licence : <a rel="license" href="https://creativecommons.org/licenses/by-nc-sa/3.0/fr/"><img
          alt="Licence Creative Commons" style="border-width:0; vertical-align:middle;"
          src="https://i.creativecommons.org/l/by-nc-sa/3.0/fr/88x31.png"/></a></div>
</footer>
</body>
</html>
