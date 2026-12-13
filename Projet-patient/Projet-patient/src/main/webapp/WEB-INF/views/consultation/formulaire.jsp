<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Nouvelle consultation</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/bootstrap/css/bootstrap.min.css">
</head>
<body class="bg-light">
    <nav class="navbar navbar-dark bg-primary mb-4">
        <div class="container">
            <span class="navbar-brand mb-0 h1">Projet Patient</span>
            <a class="btn btn-outline-light" href="${pageContext.request.contextPath}/logout">Déconnexion</a>
        </div>
    </nav>

    <main class="container pb-4">
        <h1 class="h3 mb-3">Nouvelle consultation et ordonnance</h1>

        <c:if test="${not empty error}">
            <div class="alert alert-danger" role="alert">${error}</div>
        </c:if>

        <form id="consultationForm" method="post" action="${pageContext.request.contextPath}/consultations/creer">
            <input id="patientId" name="patientId" type="hidden"
                   value="${form.patientId != null ? form.patientId : patientSelectionne.id}">
            <input id="prescriptionsJson" name="prescriptionsJson" type="hidden">

            <section class="card shadow-sm mb-4">
                <div class="card-header bg-white"><h2 class="h5 mb-0">Patient et mesures</h2></div>
                <div class="card-body">
                    <div class="row g-2 align-items-end mb-3">
                        <div class="col-md-5">
                            <label class="form-label" for="patientLookup">Rechercher un patient (ex. PAT:1)</label>
                            <input class="form-control" id="patientLookup" value="${fn:escapeXml(form.patientLookup)}"
                                   placeholder="PAT:1" autocomplete="off">
                        </div>
                        <div class="col-md-2">
                            <button class="btn btn-outline-primary w-100" id="searchPatient" type="button">Rechercher</button>
                        </div>
                        <div class="col-md-5">
                            <label class="form-label" for="patientSelect">Ou choisir dans la liste</label>
                            <select class="form-select" id="patientSelect">
                                <option value="">Choisir un patient</option>
                                <c:forEach var="patient" items="${patients}">
                                    <option value="${patient.id}"
                                        <c:if test="${patient.id == form.patientId || patient.id == patientSelectionne.id}">selected</c:if>>
                                        PAT:${patient.id} — <c:out value="${patient.nom}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    <div id="patientResult" class="form-text mb-3" aria-live="polite">
                        <c:if test="${not empty patientSelectionne}">
                            Patient sélectionné : PAT:${patientSelectionne.id} — <c:out value="${patientSelectionne.nom}"/>
                        </c:if>
                    </div>
                    <div class="row g-3">
                        <div class="col-md-3">
                            <label class="form-label" for="tension">Tension</label>
                            <input class="form-control" id="tension" name="tension" maxlength="30"
                                   value="${fn:escapeXml(form.tension)}" placeholder="120/80" required>
                        </div>
                        <div class="col-md-3">
                            <label class="form-label" for="poids">Poids (kg)</label>
                            <input class="form-control" id="poids" name="poids" type="number" min="0.01"
                                   max="999.99" step="0.01" value="${form.poids}" required>
                        </div>
                        <div class="col-md-3">
                            <label class="form-label" for="temperature">Température (°C)</label>
                            <input class="form-control" id="temperature" name="temperature" type="number"
                                   min="0.1" max="999.9" step="0.1" value="${form.temperature}" required>
                        </div>
                        <div class="col-md-3">
                            <label class="form-label" for="bpm">BPM</label>
                            <input class="form-control" id="bpm" name="bpm" type="number" min="1"
                                   value="${form.bpm}" required>
                        </div>
                    </div>
                </div>
            </section>

            <section class="card shadow-sm mb-4">
                <div class="card-header bg-white">
                    <h2 class="h5 mb-0">Ordonnance</h2>
                    <small class="text-muted">Choisissez un médicament du catalogue, ou recherchez-le par son identifiant MED:id. Ajoutez autant de lignes que nécessaire.</small>
                </div>
                <div class="card-body">
                    <div id="medicationRows">
                        <div class="medication-row border rounded p-3 mb-3">
                            <div class="row g-2 align-items-end">
                                <div class="col-md-4">
                                    <label class="form-label medication-label">Médicament</label>
                                    <select class="form-select medication-select">
                                        <option value="">Choisir un médicament</option>
                                        <c:forEach var="medicament" items="${medicaments}">
                                            <option value="${medicament.id}">MED:${medicament.id} — <c:out value="${medicament.nom}"/></option>
                                        </c:forEach>
                                    </select>
                                    <div class="selected-medication form-text" aria-live="polite"></div>
                                </div>
                                <div class="col-md-2">
                                    <label class="form-label medication-code-label">Recherche MED:id</label>
                                    <div class="input-group">
                                        <input class="form-control medication-code" placeholder="MED:1" autocomplete="off">
                                        <button class="btn btn-outline-secondary medication-search" type="button">OK</button>
                                    </div>
                                </div>
                                <div class="col-md-1">
                                    <label class="form-label">Matin</label>
                                    <input class="form-control dose-matin" type="number" min="0" max="999.99" step="0.01" required>
                                </div>
                                <div class="col-md-1">
                                    <label class="form-label">Midi</label>
                                    <input class="form-control dose-midi" type="number" min="0" max="999.99" step="0.01" required>
                                </div>
                                <div class="col-md-1">
                                    <label class="form-label">Soir</label>
                                    <input class="form-control dose-soir" type="number" min="0" max="999.99" step="0.01" required>
                                </div>
                                <div class="col-md-2">
                                    <label class="form-label">Durée (jours)</label>
                                    <input class="form-control dose-duration" type="number" min="1" max="365" required>
                                </div>
                                <div class="col-md-1">
                                    <button class="btn btn-outline-danger remove-medication w-100" type="button" aria-label="Retirer ce médicament" disabled>&times;</button>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="d-flex flex-wrap gap-2">
                        <button class="btn btn-outline-primary" id="addMedication" type="button">Ajouter un médicament à l'ordonnance</button>
                    </div>
                    <hr>
                    <div class="row g-2 align-items-end">
                        <div class="col-md-6">
                            <label class="form-label" for="newMedicationName">Ajouter un médicament au catalogue</label>
                            <input class="form-control" id="newMedicationName" maxlength="120" placeholder="Nom du médicament">
                        </div>
                        <div class="col-md-3">
                            <button class="btn btn-outline-success" id="createMedication" type="button">Ajouter au catalogue</button>
                        </div>
                        <div class="col-12"><div id="medicationMessage" class="form-text" aria-live="polite"></div></div>
                    </div>
                </div>
            </section>

            <div id="formMessage" class="alert alert-danger d-none" role="alert"></div>
            <button type="submit" class="btn btn-primary">Enregistrer la consultation</button>
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/patients">Annuler</a>
        </form>
    </main>

    <script>
        (() => {
            const contextPath = '${pageContext.request.contextPath}';
            const patientId = document.getElementById('patientId');
            const patientLookup = document.getElementById('patientLookup');
            const patientSelect = document.getElementById('patientSelect');
            const patientResult = document.getElementById('patientResult');
            const rows = document.getElementById('medicationRows');
            const medicationMessage = document.getElementById('medicationMessage');
            const formMessage = document.getElementById('formMessage');

            const parsePrefixedId = (value, prefix) => {
                const match = new RegExp('^(?:' + prefix + ':)?\\s*(\\d+)$', 'i').exec(value.trim());
                return match ? Number(match[1]) : null;
            };

            async function searchPatient() {
                const id = parsePrefixedId(patientLookup.value, 'PAT');
                if (!id || id < 1) {
                    patientResult.textContent = 'Saisissez un identifiant valide, par exemple PAT:1.';
                    patientId.value = '';
                    return;
                }
                try {
                    const response = await fetch(contextPath + '/api/patients/rechercher?id=' + encodeURIComponent(id));
                    const patient = await response.json();
                    if (patient.error) {
                        patientResult.textContent = patient.error;
                        patientId.value = '';
                        patientSelect.value = '';
                        return;
                    }
                    patientId.value = patient.id;
                    patientLookup.value = 'PAT:' + patient.id;
                    patientResult.textContent = 'Patient sélectionné : PAT:' + patient.id + ' — ' + patient.nom;
                    patientSelect.value = String(patient.id);
                } catch (error) {
                    patientResult.textContent = 'La recherche du patient a échoué. Réessayez.';
                    patientId.value = '';
                }
            }

            document.getElementById('searchPatient').addEventListener('click', searchPatient);
            patientLookup.addEventListener('keydown', event => {
                if (event.key === 'Enter') {
                    event.preventDefault();
                    searchPatient();
                }
            });
            patientSelect.addEventListener('change', () => {
                patientId.value = patientSelect.value;
                if (patientSelect.value) {
                    patientLookup.value = 'PAT:' + patientSelect.value;
                    const option = patientSelect.options[patientSelect.selectedIndex];
                    patientResult.textContent = 'Patient sélectionné : ' + option.textContent.trim();
                } else {
                    patientLookup.value = '';
                    patientResult.textContent = '';
                }
            });

            function updateRowLabels() {
                [...rows.querySelectorAll('.medication-row')].forEach((row, index) => {
                    row.querySelector('.medication-label').textContent = 'Médicament ' + (index + 1);
                    row.querySelector('.medication-code-label').textContent = 'Recherche MED:id';
                    row.querySelector('.remove-medication').disabled = rows.children.length === 1;
                });
            }

            function createMedicationOption(medicament) {
                const option = document.createElement('option');
                option.value = medicament.id;
                option.textContent = 'MED:' + medicament.id + ' — ' + medicament.nom;
                return option;
            }

            function addMedicationToAllSelects(medicament) {
                rows.querySelectorAll('.medication-select').forEach(select => {
                    if (![...select.options].some(option => option.value === String(medicament.id))) {
                        select.append(createMedicationOption(medicament));
                    }
                });
            }

            async function lookupMedication(row) {
                const input = row.querySelector('.medication-code');
                const id = parsePrefixedId(input.value, 'MED');
                const result = row.querySelector('.selected-medication');
                if (!id || id < 1) {
                    result.textContent = 'Saisissez un identifiant valide, par exemple MED:1.';
                    return;
                }
                try {
                    const response = await fetch(contextPath + '/api/medicaments/rechercher?id=' + encodeURIComponent(id));
                    const medicament = await response.json();
                    if (medicament.error) {
                        result.textContent = medicament.error;
                        row.querySelector('.medication-select').value = '';
                        return;
                    }
                    addMedicationToAllSelects(medicament);
                    row.querySelector('.medication-select').value = String(medicament.id);
                    input.value = 'MED:' + medicament.id;
                    result.textContent = 'Sélectionné : MED:' + medicament.id + ' — ' + medicament.nom;
                } catch (error) {
                    result.textContent = 'La recherche du médicament a échoué. Réessayez.';
                }
            }

            function bindMedicationRow(row) {
                row.querySelector('.medication-search').addEventListener('click', () => lookupMedication(row));
                row.querySelector('.medication-code').addEventListener('keydown', event => {
                    if (event.key === 'Enter') {
                        event.preventDefault();
                        lookupMedication(row);
                    }
                });
                row.querySelector('.medication-select').addEventListener('change', event => {
                    const select = event.currentTarget;
                    const result = row.querySelector('.selected-medication');
                    if (!select.value) {
                        row.querySelector('.medication-code').value = '';
                        result.textContent = '';
                        return;
                    }
                    const option = select.options[select.selectedIndex];
                    const selectedId = select.value;
                    row.querySelector('.medication-code').value = 'MED:' + selectedId;
                    result.textContent = 'Sélectionné : ' + option.textContent.trim();
                });
                row.querySelector('.remove-medication').addEventListener('click', () => {
                    row.remove();
                    updateRowLabels();
                });
            }

            const firstRow = rows.querySelector('.medication-row');
            bindMedicationRow(firstRow);
            updateRowLabels();

            document.getElementById('addMedication').addEventListener('click', () => {
                const row = firstRow.cloneNode(true);
                row.querySelector('.medication-select').value = '';
                row.querySelector('.medication-code').value = '';
                row.querySelector('.selected-medication').textContent = '';
                row.querySelector('.dose-matin').value = '';
                row.querySelector('.dose-midi').value = '';
                row.querySelector('.dose-soir').value = '';
                row.querySelector('.dose-duration').value = '';
                rows.append(row);
                bindMedicationRow(row);
                updateRowLabels();
            });

            document.getElementById('createMedication').addEventListener('click', async () => {
                const name = document.getElementById('newMedicationName').value.trim();
                if (!name) {
                    medicationMessage.textContent = 'Saisissez le nom du médicament.';
                    return;
                }
                try {
                    const response = await fetch(contextPath + '/api/medicaments/creer', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
                        body: new URLSearchParams({ nom: name })
                    });
                    const medicament = await response.json();
                    if (medicament.error) {
                        medicationMessage.textContent = medicament.error;
                        return;
                    }
                    addMedicationToAllSelects(medicament);
                    medicationMessage.textContent = 'Ajouté au catalogue : MED:' + medicament.id + ' — ' + medicament.nom;
                    document.getElementById('newMedicationName').value = '';
                } catch (error) {
                    medicationMessage.textContent = 'Impossible d’ajouter le médicament au catalogue.';
                }
            });

            document.getElementById('consultationForm').addEventListener('submit', event => {
                formMessage.classList.add('d-none');
                if (!patientId.value) {
                    event.preventDefault();
                    formMessage.textContent = 'Recherchez ou sélectionnez un patient avant de continuer.';
                    formMessage.classList.remove('d-none');
                    return;
                }
                const prescriptions = [];
                for (const row of rows.querySelectorAll('.medication-row')) {
                    const medication = row.querySelector('.medication-select').value;
                    if (!medication) {
                        continue;
                    }
                    prescriptions.push({
                        medicamentId: Number(medication),
                        matin: Number(row.querySelector('.dose-matin').value),
                        midi: Number(row.querySelector('.dose-midi').value),
                        soir: Number(row.querySelector('.dose-soir').value),
                        dureeJours: Number(row.querySelector('.dose-duration').value)
                    });
                }
                if (prescriptions.length === 0) {
                    event.preventDefault();
                    formMessage.textContent = 'Ajoutez au moins un médicament valide à l’ordonnance.';
                    formMessage.classList.remove('d-none');
                    return;
                }
                document.getElementById('prescriptionsJson').value = JSON.stringify(prescriptions);
            });
        })();
    </script>
</body>
</html>
