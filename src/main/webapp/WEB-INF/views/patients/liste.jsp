<%@ page pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="medical.model.Patient" %>
<% request.setAttribute("pageTitle", "Patients"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%
    List<Patient> patients = (List<Patient>) request.getAttribute("patients");
    String q = (String) request.getAttribute("q");
    if (q == null) q = "";
    Object message = request.getAttribute("message");
    Object erreur = request.getAttribute("erreur");
    boolean medecin = "MEDECIN".equals(String.valueOf(request.getAttribute("role")));
%>

<div class="page-head">
    <div class="page-title">
        <h1>Patients</h1>
        <span class="count"><%= patients == null ? 0 : patients.size() %></span>
    </div>
    <% if (medecin) { %>
        <a class="btn btn-primary" href="<%= ctx %>/patients/nouveau">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round">
                <path d="M12 5v14M5 12h14"/>
            </svg>
            Nouveau patient
        </a>
    <% } %>
</div>

<% if (message != null) { %>
    <div class="alert succes"><%= Html.escape(message) %></div>
<% } %>
<% if (erreur != null) { %>
    <div class="alert erreur"><%= Html.escape(erreur) %></div>
<% } %>

<form class="toolbar" method="get" action="<%= ctx %>/patients">
    <div class="search">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round">
            <circle cx="11" cy="11" r="7"/><path d="M21 21l-4.3-4.3"/>
        </svg>
        <input name="q" type="text" value="<%= Html.escape(q) %>" placeholder="Rechercher un patient">
    </div>
    <% if (!q.isEmpty()) { %>
        <a class="btn btn-ghost" href="<%= ctx %>/patients">Réinitialiser</a>
    <% } %>
</form>

<div class="panel">
    <table class="table">
        <thead>
        <tr>
            <th>Identifiant</th>
            <th>Patient</th>
            <th class="col-cache">Naissance</th>
            <th>Sexe</th>
            <th class="col-cache">État civil</th>
            <th style="text-align: right;">Actions</th>
        </tr>
        </thead>
        <tbody>
        <% if (patients == null || patients.isEmpty()) { %>
            <tr>
                <td colspan="6">
                    <div class="empty">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/>
                            <circle cx="9" cy="7" r="4"/>
                            <path d="M22 21v-2a4 4 0 0 0-3-3.87"/>
                        </svg>
                        <strong>Aucun patient</strong>
                        Aucun résultat pour cette recherche.
                    </div>
                </td>
            </tr>
        <% } else {
            for (Patient patient : patients) {
                String identifiant = patient.getIdPatient();
                String sexe = patient.getSexe() == null ? "" : patient.getSexe();
                String sousTitre = patient.getAdresse() == null || patient.getAdresse().isBlank()
                        ? "—" : patient.getAdresse();
                String classeSexe = sexe.equals("M") ? "m" : (sexe.equals("F") ? "f" : "vide");
                String libelleSexe = sexe.equals("M") ? "Masculin" : (sexe.equals("F") ? "Féminin" : "—");
        %>
            <tr>
                <td><span class="id-chip"><%= Html.escape(identifiant) %></span></td>
                <td>
                    <div class="person">
                        <span class="mini-avatar"><%= Html.escape(Html.initiales(patient.getPrenom(), patient.getNom())) %></span>
                        <span>
                            <span class="person-name"><%= Html.escape(patient.getNomComplet()) %></span>
                            <span class="person-sub"><%= Html.escape(sousTitre) %></span>
                        </span>
                    </div>
                </td>
                <td class="col-cache"><%= Html.escape(patient.getDateNaissance()) %></td>
                <td><span class="pill <%= classeSexe %>"><%= libelleSexe %></span></td>
                <td class="col-cache"><%= Html.escape(patient.getEtatCivil()) %></td>
                <td>
                    <div class="row-actions" style="justify-content: flex-end;">
                        <a class="btn btn-icon" href="<%= ctx %>/patients/detail?id=<%= Html.escape(identifiant) %>"
                           title="Voir la fiche" aria-label="Voir la fiche">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z"/>
                                <circle cx="12" cy="12" r="3"/>
                            </svg>
                        </a>
                        <% if (medecin) { %>
                            <a class="btn btn-icon" href="<%= ctx %>/patients/modifier?id=<%= Html.escape(identifiant) %>"
                               title="Modifier" aria-label="Modifier">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M12 20h9"/>
                                    <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/>
                                </svg>
                            </a>
                            <form method="post" action="<%= ctx %>/patients/supprimer"
                                  onsubmit="return confirm('Supprimer ce patient ?');">
                                <input type="hidden" name="id" value="<%= Html.escape(identifiant) %>">
                                <button class="btn btn-icon danger" type="submit" title="Supprimer" aria-label="Supprimer">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                        <path d="M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6M10 11v6M14 11v6"/>
                                    </svg>
                                </button>
                            </form>
                        <% } %>
                    </div>
                </td>
            </tr>
        <% } } %>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
