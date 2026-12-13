<%@ page pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="medical.transfert.PatientForm" %>
<% request.setAttribute("pageTitle", "Patient"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%
    PatientForm form = (PatientForm) request.getAttribute("form");
    String id = (String) request.getAttribute("id");
    if (id == null) id = "";
    List<String> erreurs = (List<String>) request.getAttribute("erreurs");
    String titre = (String) request.getAttribute("titre");
    if (titre == null) titre = "Patient";
    boolean modification = !id.isBlank();
%>

<div class="page-head">
    <div class="page-title">
        <h1><%= Html.escape(titre) %></h1>
        <% if (modification) { %>
            <span class="id-chip"><%= Html.escape(id) %></span>
        <% } %>
    </div>
    <a class="btn btn-ghost" href="<%= ctx %>/patients">Retour</a>
</div>

<% if (erreurs != null && !erreurs.isEmpty()) { %>
    <div class="alert erreur">
        <ul>
            <% for (String erreur : erreurs) { %>
                <li><%= Html.escape(erreur) %></li>
            <% } %>
        </ul>
    </div>
<% } %>

<div class="panel form-card">
    <form method="post" action="<%= ctx %>/patients/enregistrer">
        <% if (modification) { %>
            <input type="hidden" name="id" value="<%= Html.escape(id) %>">
        <% } %>

        <div class="form-grid">
            <div class="field">
                <label for="nom">Nom</label>
                <input id="nom" name="nom" type="text" value="<%= Html.escape(form.getNom()) %>" required>
            </div>
            <div class="field">
                <label for="prenom">Prénom</label>
                <input id="prenom" name="prenom" type="text" value="<%= Html.escape(form.getPrenom()) %>" required>
            </div>
            <div class="field">
                <label for="dateNaissance">Date de naissance</label>
                <input id="dateNaissance" name="dateNaissance" type="date"
                       value="<%= Html.escape(form.getDateNaissance()) %>">
            </div>
            <div class="field">
                <label for="sexe">Sexe</label>
                <select id="sexe" name="sexe">
                    <option value="">—</option>
                    <option value="M" <%= "M".equals(form.getSexe()) ? "selected" : "" %>>Masculin</option>
                    <option value="F" <%= "F".equals(form.getSexe()) ? "selected" : "" %>>Féminin</option>
                </select>
            </div>
            <div class="field">
                <label for="etatCivil">État civil</label>
                <input id="etatCivil" name="etatCivil" type="text" list="etatsCivils"
                       value="<%= Html.escape(form.getEtatCivil()) %>">
                <datalist id="etatsCivils">
                    <option value="Célibataire"></option>
                    <option value="Marié(e)"></option>
                    <option value="Divorcé(e)"></option>
                    <option value="Veuf(ve)"></option>
                </datalist>
            </div>
            <div class="field">
                <label for="adresse">Adresse</label>
                <input id="adresse" name="adresse" type="text" value="<%= Html.escape(form.getAdresse()) %>">
            </div>
        </div>

        <div class="form-actions">
            <button class="btn btn-primary" type="submit">Enregistrer</button>
            <a class="btn btn-ghost" href="<%= ctx %>/patients">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
