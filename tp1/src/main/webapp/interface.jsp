<%@ page import="java.util.Map" %>
<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Fast Train</title>
  <link rel="stylesheet" href="css/style.css">
</head>
<body>
<header>
  <h1 class="header-titre">Fast Train</h1>
  <% // TODO : ajouter la taille de la Map "customers" %>
  <div class="header-titre">Déjà <%= "XX" %> clients inscrits sur ce site !</div>

  <% // TODO : remplacer par le nom de l'utilisateur, en utilisant un Javabean %>
  <p class="header-user">Bonjour <strong>${sessionScope.customer.login}</strong>.</p>
</header>

<div class="wrapper">
  <aside class="menu">
    <h2>Sommaire</h2>
    <div>
      <a href="resaList.jsp" target="content">Mes réservations</a>
      <br>
      <!-- TODO -->
      <a href="deco" target="content">D&eacute;connexion</a>
    </div>
  </aside>

  <article class="contenu">
    <iframe src="resaList.jsp" name="content" style="border: none; width: 100%; height: 500px;"></iframe>
  </article>
</div>

<footer>
  <div>Licence : <a rel="license" href="https://creativecommons.org/licenses/by-nc-sa/3.0/fr/"><img
          alt="Licence Creative Commons" style="border-width:0; vertical-align:middle;"
          src="https://i.creativecommons.org/l/by-nc-sa/3.0/fr/88x31.png"/></a></div>
</footer>
</body>
</html>