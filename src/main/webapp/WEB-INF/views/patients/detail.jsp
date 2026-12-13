<%@ page pageEncoding="UTF-8" %>
<%@ page import="medical.model.Patient" %>
<% request.setAttribute("pageTitle", "Fiche patient"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%
    Patient patient = (Patient) request.getAttribute("patient");
    boolean medecin = "MEDECIN".equals(String.valueOf(request.getAttribute("role")));
    String sexe = patient.getSexe() == null ? "" : patient.getSexe();
    String libelleSexe = sexe.equals("M") ? "Masculin" : (sexe.equals("F") ? "Féminin" : "—");
%>

<div class="panel profile">
    <span class="profile-avatar"><%= Html.escape(Html.initiales(patient.getPrenom(), patient.getNom())) %></span>
    <div>
        <div class="profile-name"><%= Html.escape(patient.getNomComplet()) %></div>
        <div class="profile-id"><span class="id-chip"><%= Html.escape(patient.getIdPatient()) %></span></div>
    </div>
    <div class="profile-actions">
        <% if (medecin) { %>
            <a class="btn btn-primary" href="<%= ctx %>/patients/modifier?id=<%= Html.escape(patient.getIdPatient()) %>">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M12 20h9"/>
                    <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/>
                </svg>
                Modifier
            </a>
        <% } %>
        <a class="btn btn-ghost" href="<%= ctx %>/patients">Retour</a>
    </div>
</div>

<div class="info-grid">
    <div class="panel info">
        <dt>Nom</dt>
        <dd><%= Html.escape(patient.getNom()) %></dd>
    </div>
    <div class="panel info">
        <dt>Prénom</dt>
        <dd><%= Html.escape(patient.getPrenom()) %></dd>
    </div>
    <div class="panel info">
        <dt>Date de naissance</dt>
        <dd><%= Html.escape(patient.getDateNaissance()) %></dd>
    </div>
    <div class="panel info">
        <dt>Sexe</dt>
        <dd><%= libelleSexe %></dd>
    </div>
    <div class="panel info">
        <dt>État civil</dt>
        <dd><%= Html.escape(patient.getEtatCivil()) %></dd>
    </div>
    <div class="panel info">
        <dt>Créé le</dt>
        <dd><%= Html.escape(patient.getCreeLe()) %></dd>
    </div>
    <div class="panel info wide">
        <dt>Adresse</dt>
        <dd><%= Html.escape(patient.getAdresse()) %></dd>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
