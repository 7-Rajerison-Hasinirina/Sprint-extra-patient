<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Fiche patient</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css">
</head>
<body class="bg-light">
    <nav class="navbar navbar-dark bg-primary mb-4">
        <div class="container">
            <span class="navbar-brand mb-0 h1">Projet Patient</span>
            <a class="btn btn-outline-light" href="${pageContext.request.contextPath}/logout">Déconnexion</a>
        </div>
    </nav>

    <main class="container">
        <c:if test="${not empty error}">
            <div class="alert alert-warning" role="alert">${error}</div>
        </c:if>

        <c:if test="${not empty patient}">
            <div class="row g-4">
                <div class="col-lg-7">
                    <div class="card shadow-sm">
                        <div class="card-header bg-white">
                            <h1 class="h4 mb-0">Fiche de ${patient.nom}</h1>
                        </div>
                        <div class="card-body">
                            <dl class="row mb-0">
                                <dt class="col-sm-4">Date de naissance</dt>
                                <dd class="col-sm-8">${patient.dateNaissance}</dd>
                                <dt class="col-sm-4">Adresse</dt>
                                <dd class="col-sm-8">${patient.adresse}</dd>
                                <dt class="col-sm-4">CIN</dt>
                                <dd class="col-sm-8">${patient.cin}</dd>
                                <dt class="col-sm-4">Téléphone</dt>
                                <dd class="col-sm-8">${patient.telephone}</dd>
                            </dl>
                        </div>
                    </div>
                </div>
                <div class="col-lg-5">
                    <div class="card shadow-sm text-center">
                        <div class="card-header bg-white">
                            <h2 class="h5 mb-0">QR code</h2>
                        </div>
                        <div class="card-body">
                            <img class="img-fluid" style="max-width: 320px"
                                 src="${pageContext.request.contextPath}${qrCodePath}"
                                 alt="QR code de ${patient.nom}">
                        </div>
                    </div>
                </div>
            </div>
        </c:if>

        <c:if test="${not empty param.id}">
            <a class="btn btn-outline-secondary mt-3" href="${pageContext.request.contextPath}/patients">
                Retour à la liste
            </a>
        </c:if>
    </main>
</body>
</html>
