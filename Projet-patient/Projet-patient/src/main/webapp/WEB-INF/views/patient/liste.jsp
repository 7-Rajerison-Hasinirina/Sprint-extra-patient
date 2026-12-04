<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Liste des patients</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css">
</head>
<body class="bg-light">
    <nav class="navbar navbar-dark bg-primary mb-4">
        <div class="container">
            <span class="navbar-brand mb-0 h1">Projet Patient</span>
        </div>
    </nav>

    <main class="container">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h1 class="h3 mb-0">Liste des patients</h1>
            <div class="d-flex gap-2">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/users/nouveau">
                    Ajouter un utilisateur
                </a>
                <a class="btn btn-outline-light" href="${pageContext.request.contextPath}/logout">Déconnexion</a>
            </div>
        </div>

        <c:if test="${not empty success}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                ${success}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Fermer"></button>
            </div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                ${error}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Fermer"></button>
            </div>
        </c:if>

        <div class="card shadow-sm">
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-striped table-hover mb-0">
                        <thead class="table-dark">
                            <tr>
                                <th>ID</th>
                                <th>Nom</th>
                                <th>Date de naissance</th>
                                <th>Adresse</th>
                                <th>CIN</th>
                                <th>Téléphone</th>
                                <th class="text-end">Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="patient" items="${patients}">
                                <tr>
                                    <td>${patient.id}</td>
                                    <td>${patient.nom}</td>
                                    <td>${patient.dateNaissance}</td>
                                    <td>${patient.adresse}</td>
                                    <td>${patient.cin}</td>
                                    <td>${patient.telephone}</td>
                                    <td class="text-end">
                                        <a class="btn btn-sm btn-outline-primary"
                                           href="${pageContext.request.contextPath}/patients/fiche-medecin?id=${patient.id}">
                                            Voir la fiche
                                        </a>
                                        <a class="btn btn-sm btn-outline-warning"
                                           href="${pageContext.request.contextPath}/patients/modifier?id=${patient.id}">
                                            Modifier
                                        </a>
                                        <form method="post" action="${pageContext.request.contextPath}/patients/supprimer" class="d-inline">
                                            <input type="hidden" name="id" value="${patient.id}">
                                            <button type="submit" class="btn btn-sm btn-outline-danger">Supprimer</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>

    <script src="${pageContext.request.contextPath}/bootstrap/js/bootstrap.bundle.min.js"></script>
</body>
</html>
