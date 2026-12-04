<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ajouter un utilisateur</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css">
</head>
<body class="bg-light">
    <nav class="navbar navbar-dark bg-primary mb-4">
        <div class="container">
            <span class="navbar-brand mb-0 h1">Projet Patient</span>
        </div>
    </nav>

    <main class="container">
        <div class="row justify-content-center">
            <div class="col-lg-8">
                <div class="card shadow-sm">
                    <div class="card-header bg-white">
                        <h1 class="h4 mb-0">Ajouter un nouvel utilisateur</h1>
                    </div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/users/inserer">
                            <div class="row g-3">
                                <div class="col-md-6">
                                    <label for="nom" class="form-label">Nom</label>
                                    <input type="text" class="form-control" id="nom" name="nom" maxlength="100" required>
                                </div>

                                <div class="col-md-6">
                                    <label for="dateNaissance" class="form-label">Date de naissance</label>
                                    <input type="date" class="form-control" id="dateNaissance" name="dateNaissance" required>
                                </div>

                                <div class="col-md-8">
                                    <label for="adresse" class="form-label">Adresse</label>
                                    <input type="text" class="form-control" id="adresse" name="adresse" maxlength="255" required>
                                </div>

                                <div class="col-md-4">
                                    <label for="roleId" class="form-label">Rôle</label>
                                    <select class="form-select" id="roleId" name="roleId" required>
                                        <option value="" selected disabled>Choisir un rôle</option>
                                        <c:forEach var="role" items="${roles}">
                                            <option value="${role.id}">${role.libelle}</option>
                                        </c:forEach>
                                    </select>
                                </div>

                                <div class="col-md-6">
                                    <label for="cin" class="form-label">CIN</label>
                                    <input type="text" class="form-control" id="cin" name="cin" maxlength="50" required>
                                </div>

                                <div class="col-md-6">
                                    <label for="telephone" class="form-label">Téléphone</label>
                                    <input type="tel" class="form-control" id="telephone" name="telephone" maxlength="20" required>
                                </div>

                                <div class="col-md-6">
                                    <label for="mdp" class="form-label">Mot de passe</label>
                                    <input type="password" class="form-control" id="mdp" name="mdp" maxlength="50" required>
                                </div>
                            </div>

                            <div class="d-flex justify-content-end gap-2 mt-4">
                                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/patients">Annuler</a>
                                <button type="submit" class="btn btn-primary">Enregistrer</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </main>

    <script src="${pageContext.request.contextPath}/bootstrap/js/bootstrap.bundle.min.js"></script>
</body>
</html>
