<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    
    // Buscar si existen cookies previas para recordar al usuario
    String usuarioCookie = "";
    String passwordCookie = "";
    String recordarCheck = "";
    
    Cookie[] cookies = request.getCookies();
    if (cookies != null) {
        for (Cookie c : cookies) {
            if (c.getName().equals("cookie_user")) {
                usuarioCookie = c.getValue();
            }
            if (c.getName().equals("cookie_pass")) {
                passwordCookie = c.getValue();
            }
        }
    }
    
    // Si ambas cookies tienen valor, marcamos el checkbox por defecto
    if (!usuarioCookie.isEmpty() && !passwordCookie.isEmpty()) {
        recordarCheck = "checked";
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Inicio de Sesión</title>
    <!-- Vinculación del archivo CSS externo -->
    <link rel="stylesheet" href="css/estilos.css">
</head>
<body>

    <div class="login-container">
        <h2>Acceso al Sistema</h2>
        
        <!-- Mensaje de error enviado desde el Servlet -->
        <% if (request.getAttribute("error") != null) { %>
            <p class="error-msg"><%= request.getAttribute("error") %></p>
        <% } %>

        <form id="loginForm" action="LoginServlet" method="POST">
            <div class="form-group">
                <label for="usuario">Usuario:</label>
                <input type="text" id="usuario" name="usuario" value="<%= usuarioCookie %>">
            </div>

            <div class="form-group">
                <label for="password">Contraseña:</label>
                <input type="password" id="password" name="password" value="<%= passwordCookie %>">
            </div>

            <div class="form-remember">
                <input type="checkbox" id="recordar" name="recordar" <%= recordarCheck %>>
                <label for="recordar">Recordar mis credenciales</label>
            </div>

            <button type="submit">Ingresar</button>
        </form>
    </div>

    <!-- Vinculación del archivo JavaScript externo al final del body -->
    <script src="js/validacion.js"></script>
</body>
</html>