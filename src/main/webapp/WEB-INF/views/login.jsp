<%@ page pageEncoding="UTF-8" %>
<%@ page import="medical.util.Html" %>
<%
    String ctx = request.getContextPath();
    Object erreur = request.getAttribute("erreur");
    Object login = request.getAttribute("login");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion · Medical</title>
    <style>
        :root {
            --nuit: #0b1220;
            --texte: #0b1220;
            --muet: #61708a;
            --bordure: #e5e9f0;
            --accent: #0d9488;
            --accent-doux: #e7f6f3;
            --danger: #c0392b;
            --danger-doux: #fdecea;
        }

        * { box-sizing: border-box; }

        body {
            margin: 0;
            min-height: 100vh;
            font-family: "Inter", "Segoe UI", system-ui, -apple-system, sans-serif;
            color: var(--texte);
            background: #fff;
            -webkit-font-smoothing: antialiased;
        }

        .auth { min-height: 100vh; display: grid; grid-template-columns: 1.05fr .95fr; }

        .brand-panel {
            position: relative;
            overflow: hidden;
            padding: 48px;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            background:
                radial-gradient(900px 420px at 8% -10%, rgba(20, 184, 166, .24), transparent 60%),
                radial-gradient(700px 360px at 100% 110%, rgba(37, 99, 235, .22), transparent 55%),
                var(--nuit);
            color: #e6edf6;
        }
        .brand-panel::after {
            content: "";
            position: absolute;
            inset: 0;
            background-image:
                linear-gradient(rgba(255, 255, 255, .04) 1px, transparent 1px),
                linear-gradient(90deg, rgba(255, 255, 255, .04) 1px, transparent 1px);
            background-size: 46px 46px;
            mask-image: radial-gradient(circle at 30% 40%, #000, transparent 72%);
            pointer-events: none;
        }
        .brand {
            position: relative;
            z-index: 1;
            display: inline-flex;
            align-items: center;
            gap: 12px;
            font-size: 1.16rem;
            font-weight: 750;
            letter-spacing: -.02em;
            color: #f8fafc;
        }
        .logo {
            width: 38px;
            height: 38px;
            display: grid;
            place-items: center;
            border-radius: 12px;
            background: linear-gradient(140deg, #14b8a6, #0d9488);
            color: #04211e;
            box-shadow: 0 10px 24px -10px rgba(20, 184, 166, .95);
        }
        .logo svg { width: 20px; height: 20px; }

        .pitch { position: relative; z-index: 1; max-width: 420px; }
        .pitch .marque {
            display: block;
            font-size: clamp(3rem, 7vw, 5.2rem);
            font-weight: 800;
            line-height: 1;
            letter-spacing: -.045em;
            color: #f8fafc;
        }
        .pitch .line {
            display: inline-block;
            width: 64px;
            height: 4px;
            border-radius: 4px;
            margin-top: 22px;
            background: linear-gradient(90deg, #14b8a6, rgba(20, 184, 166, 0));
        }

        .auth-main {
            display: grid;
            place-items: center;
            padding: 40px;
            background: #fff;
        }
        .auth-card { width: 100%; max-width: 372px; }
        .auth-card h2 { margin: 0 0 26px; font-size: 1.5rem; letter-spacing: -.02em; }

        label { display: block; margin-bottom: 7px; font-size: .8rem; font-weight: 650; color: #43506a; }
        .champ { margin-bottom: 16px; }
        input {
            width: 100%;
            height: 46px;
            padding: 0 14px;
            border: 1px solid var(--bordure);
            border-radius: 11px;
            background: #fff;
            color: var(--texte);
            font: inherit;
            font-size: .94rem;
            outline: none;
            transition: border-color .15s ease, box-shadow .15s ease;
        }
        input:focus { border-color: var(--accent); box-shadow: 0 0 0 4px rgba(13, 148, 136, .13); }

        .btn {
            width: 100%;
            height: 46px;
            margin-top: 6px;
            border: 0;
            border-radius: 11px;
            background: linear-gradient(140deg, #10b3a3, var(--accent));
            color: #fff;
            font: inherit;
            font-size: .94rem;
            font-weight: 700;
            cursor: pointer;
            box-shadow: 0 14px 26px -14px rgba(13, 148, 136, .95);
            transition: transform .14s ease, box-shadow .14s ease;
        }
        .btn:hover { transform: translateY(-1px); box-shadow: 0 18px 30px -14px rgba(13, 148, 136, .95); }

        .alert {
            padding: 11px 14px;
            border-radius: 10px;
            margin-bottom: 18px;
            font-size: .86rem;
            background: var(--danger-doux);
            color: var(--danger);
            border: 1px solid #f6cfca;
        }

        @media (max-width: 860px) {
            .auth { grid-template-columns: 1fr; }
            .brand-panel { padding: 30px; min-height: 210px; }
            .pitch h1 { font-size: 1.8rem; }
            .pitch p { display: none; }
            .auth-main { padding: 34px 22px 54px; }
        }
    </style>
</head>
<body>
<div class="auth">
    <section class="brand-panel">
        <a class="brand" href="<%= ctx %>/" aria-label="Medical">
            <span class="logo" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round">
                    <path d="M12 5v14M5 12h14"/>
                </svg>
            </span>
        </a>

        <div class="pitch">
            <span class="marque">Medical</span>
            <span class="line"></span>
        </div>
    </section>

    <section class="auth-main">
        <div class="auth-card">
            <h2>Connexion</h2>

            <% if (erreur != null) { %>
                <div class="alert"><%= Html.escape(erreur) %></div>
            <% } %>

            <form action="<%= ctx %>/login" method="post">
                <div class="champ">
                    <label for="login">Identifiant</label>
                    <input id="login" name="login" type="text" value="<%= Html.escape(login) %>"
                           autocomplete="username" required autofocus>
                </div>
                <div class="champ">
                    <label for="password">Mot de passe</label>
                    <input id="password" name="password" type="password" autocomplete="current-password" required>
                </div>
                <button class="btn" type="submit">Se connecter</button>
            </form>
        </div>
    </section>
</div>
</body>
</html>
