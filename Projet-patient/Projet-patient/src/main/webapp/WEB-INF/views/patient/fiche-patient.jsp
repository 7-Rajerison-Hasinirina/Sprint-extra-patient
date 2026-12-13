<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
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
        <c:if test="${not empty success}">
            <div class="alert alert-success" role="alert">${success}</div>
        </c:if>

        <c:if test="${not empty patient}">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <span></span>
                <c:if test="${medecinView}">
                    <a class="btn btn-primary"
                       href="${pageContext.request.contextPath}/consultations/nouvelle?id=${patient.id}">
                        Nouvelle consultation
                    </a>
                </c:if>
            </div>
            <div class="row g-4">
                <div class="col-lg-7">
                    <div class="card shadow-sm">
                        <div class="card-header bg-white">
                            <h1 class="h4 mb-0">Fiche de <c:out value="${patient.nom}"/></h1>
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
                                 alt="QR code de ${fn:escapeXml(patient.nom)}">
                        </div>
                    </div>
                </div>
            </div>

            <section class="card shadow-sm mt-4">
                <div class="card-header bg-white"><h2 class="h5 mb-0">Médecins associés</h2></div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${not empty medecins}">
                            <ul class="mb-0">
                                <c:forEach var="relation" items="${medecins}">
                                    <li><c:out value="${relation.medecin.nom}"/></li>
                                </c:forEach>
                            </ul>
                        </c:when>
                        <c:otherwise><p class="text-muted mb-0">Aucun médecin associé pour le moment.</p></c:otherwise>
                    </c:choose>
                </div>
            </section>

            <section class="card shadow-sm mt-4 mb-4">
                <div class="card-header bg-white"><h2 class="h5 mb-0">Historique des consultations</h2></div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${not empty consultations}">
                            <c:forEach var="consultation" items="${consultations}">
                                <article class="border rounded p-3 mb-3">
                                    <h3 class="h6">
                                        Consultation du ${consultation.dateConsultation}
                                        — Dr <c:out value="${consultation.medecin.nom}"/>
                                    </h3>
                                    <dl class="row mb-3">
                                        <dt class="col-sm-3">Tension</dt>
                                        <dd class="col-sm-3"><c:out value="${consultation.tension}"/></dd>
                                        <dt class="col-sm-3">Poids</dt>
                                        <dd class="col-sm-3">${consultation.poids} kg</dd>
                                        <dt class="col-sm-3">Température</dt>
                                        <dd class="col-sm-3">${consultation.temperature} °C</dd>
                                        <dt class="col-sm-3">BPM</dt>
                                        <dd class="col-sm-3">${consultation.bpm}</dd>
                                    </dl>
                                    <h4 class="h6">Ordonnance</h4>
                                    <c:if test="${not empty consultation.ordonnance}">
                                        <ul class="mb-0">
                                            <c:forEach var="ligne" items="${consultation.ordonnance.lignes}">
                                                <li>
                                                    <c:out value="${ligne.medicament.nom}"/> —
                                                    matin : ${ligne.matin}, midi : ${ligne.midi}, soir : ${ligne.soir}
                                                    — pendant ${ligne.dureeJours} jour(s)
                                                </li>
                                            </c:forEach>
                                        </ul>
                                    </c:if>
                                </article>
                            </c:forEach>
                        </c:when>
                        <c:otherwise><p class="text-muted mb-0">Aucune consultation enregistrée.</p></c:otherwise>
                    </c:choose>
                </div>
            </section>
        </c:if>

        <c:if test="${not empty param.id}">
            <a class="btn btn-outline-secondary mt-3" href="${pageContext.request.contextPath}/patients">
                Retour à la liste
            </a>
        </c:if>
    </main>
</body>
</html>
