<%-- 
    Document   : usuarios
    Created on : Nov 27, 2026, 12:36:43 PM
    Author     : JLPC
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.modelo.Usuario"%>
<%
    // 1. Deshabilitar almacenamiento en caché del navegador
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    // 2. Validar sesión: solo usuarios logueados pueden ver esta vista
    HttpSession sesion = request.getSession(false);
    if (sesion == null || sesion.getAttribute("usuario") == null) {
        response.sendRedirect("index.jsp");
        return;
    }
    String usuarioLogueado = (String) sesion.getAttribute("usuario");

    // 3. Si alguien abre usuarios.jsp directamente sin pasar por el Servlet, forzar el ruteo
    List<Usuario> listaUsuarios = (List<Usuario>) request.getAttribute("listaUsuarios");
    if (listaUsuarios == null) {
        response.sendRedirect("UsuarioServlet?accion=listar");
        return;
    }

    // 4. Notificaciones Flash enviadas desde el Servlet
    String msgExito = (String) session.getAttribute("mensajeExito");
    String msgError = (String) session.getAttribute("mensajeError");
    session.removeAttribute("mensajeExito");
    session.removeAttribute("mensajeError");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Catálogo de Usuarios - Sistema Web</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

    <!-- BARRA DE NAVEGACIÓN RESPONSIVA -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
        <div class="container-fluid">
            <a class="navbar-brand fw-bold" href="principal.jsp">MiAplicacionWeb</a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#menuNavegacion">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="menuNavegacion">
                <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                    <li class="nav-item">
                        <a class="nav-link" href="principal.jsp">Inicio</a>
                    </li>
                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle active" href="#" role="button" data-bs-toggle="dropdown">
                            Catálogos
                        </a>
                        <ul class="dropdown-menu">
                            <li><a class="dropdown-item active" href="UsuarioServlet?accion=listar">Usuarios</a></li>
                        </ul>
                    </li>
                </ul>
                <div class="d-flex align-items-center">
                    <span class="navbar-text text-white me-3">
                        Usuario: <span class="badge bg-primary fs-6"><%= usuarioLogueado %></span>
                    </span>
                    <a href="LogoutServlet" class="btn btn-outline-danger btn-sm">Cerrar Sesión</a>
                </div>
            </div>
        </div>
    </nav>

    <!-- CONTENIDO PRINCIPAL -->
    <main class="container my-4">

        <!-- MENSAJES DE ALERTA DINÁMICOS -->
        <% if (msgExito != null) { %>
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <strong>¡Operación Exitosa!</strong> <%= msgExito %>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>
        <% if (msgError != null) { %>
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <strong>Aviso:</strong> <%= msgError %>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        <% } %>

        <!-- TARJETA DEL CATÁLOGO -->
        <div class="card shadow-sm border-0">
            <div class="card-header bg-primary text-white d-flex justify-content-between align-items-center py-3">
                <h4 class="mb-0">Catálogo de Usuarios Registrados</h4>
                <button type="button" class="btn btn-light btn-sm fw-bold" data-bs-toggle="modal" data-bs-target="#modalNuevoUsuario">
                    + Nuevo Usuario
                </button>
            </div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-striped table-hover align-middle mb-0">
                        <thead class="table-dark">
                            <tr>
                                <th style="width: 70px;">ID</th>
                                <th>Nombre de Usuario</th>
                                <th style="width: 140px;" class="text-center">Intentos Fallidos</th>
                                <th style="width: 120px;" class="text-center">Estado</th>
                                <th style="width: 170px;">Fecha Bloqueo</th>
                                <th style="width: 220px;" class="text-center">Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (listaUsuarios.isEmpty()) { %>
                                <tr><td colspan="6" class="text-center py-4 text-muted">No existen usuarios registrados.</td></tr>
                            <% } else { 
                                for (Usuario u : listaUsuarios) { %>
                                <tr>
                                    <td><strong>#<%= u.getId() %></strong></td>
                                    <td><strong><%= u.getUsuario() %></strong></td>
                                    <td class="text-center">
                                        <span class="badge bg-secondary"><%= u.getIntentosFallidos() %> / 3</span>
                                    </td>
                                    <td class="text-center">
                                        <% if (u.isBloqueado()) { %>
                                            <span class="badge bg-danger">Bloqueado</span>
                                        <% } else { %>
                                            <span class="badge bg-success">Activo</span>
                                        <% } %>
                                    </td>
                                    <td><%= (u.getFechaBloqueo() != null) ? u.getFechaBloqueo() : "<span class='text-muted'>--</span>" %></td>
                                    <td class="text-center">
                                        <!-- Botón Editar: Pasa los datos a la función JavaScript -->
                                        <button class="btn btn-warning btn-sm" 
                                                onclick="abrirModalEditar('<%= u.getId() %>', '<%= u.getUsuario() %>', '<%= u.isBloqueado() ? "1" : "0" %>')">
                                            Editar
                                        </button>
                                        
                                        <!-- Botón Desbloquear (Solo visible si el usuario está bloqueado) -->
                                        <% if (u.isBloqueado()) { %>
                                            <a href="UsuarioServlet?accion=desbloquear&id=<%= u.getId() %>" 
                                               class="btn btn-info btn-sm text-white"
                                               onclick="return confirm('¿Deseas reactivar y desbloquear este usuario?');">
                                                Desbloquear
                                            </a>
                                        <% } %>

                                        <!-- Botón Eliminar con confirmación nativa JS -->
                                        <a href="UsuarioServlet?accion=eliminar&id=<%= u.getId() %>" 
                                           class="btn btn-danger btn-sm" 
                                           onclick="return confirm('¿Confirmas que deseas eliminar permanentemente a <%= u.getUsuario() %>?');">
                                            Eliminar
                                        </a>
                                    </td>
                                </tr>
                            <%  } 
                               } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>

    <!-- MODAL 1: REGISTRAR NUEVO USUARIO -->
    <div class="modal fade" id="modalNuevoUsuario" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <form action="UsuarioServlet" method="POST">
                    <input type="hidden" name="accion" value="insertar">
                    <div class="modal-header bg-primary text-white">
                        <h5 class="modal-title">Registrar Nuevo Usuario</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label fw-bold">Nombre de Usuario:</label>
                            <input type="text" class="form-control" name="usuario" required placeholder="Ej. jperez">
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Contraseña Inicial:</label>
                            <input type="password" class="form-control" name="password" required placeholder="Contraseña segura">
                            <div class="form-text">El sistema la cifrará automáticamente con SHA-512 en el servidor.</div>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                        <button type="submit" class="btn btn-primary fw-bold">Guardar Usuario</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- MODAL 2: MODIFICAR USUARIO -->
    <div class="modal fade" id="modalEditarUsuario" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <form action="UsuarioServlet" method="POST">
                    <input type="hidden" name="accion" value="actualizar">
                    <input type="hidden" id="edit_id" name="id">
                    <div class="modal-header bg-warning text-dark">
                        <h5 class="modal-title fw-bold">Modificar Usuario</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div class="mb-3">
                            <label class="form-label fw-bold">Nombre de Usuario:</label>
                            <input type="text" class="form-control" id="edit_usuario" name="usuario" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Estado de Acceso:</label>
                            <select class="form-select" id="edit_bloqueado" name="bloqueado">
                                <option value="0">Activo (Permitir Acceso)</option>
                                <option value="1">Bloqueado (Impedir Acceso)</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-bold">Nueva Contraseña (Opcional):</label>
                            <input type="password" class="form-control" name="password" placeholder="Dejar en blanco para conservar la actual">
                            <div class="form-text">Si escribes una clave, se actualizará cifrándose con SHA-512.</div>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                        <button type="submit" class="btn btn-warning fw-bold">Actualizar Cambios</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Bootstrap 5 JavaScript Bundle (Obligatorio para que los modales y el menú abran al clic) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <!-- Script Didáctico para precargar datos en el Modal de Edición -->
    <script>
        function abrirModalEditar(id, usuario, bloqueado) {
            // Asignar los valores recibidos de la fila a los inputs del formulario modal
            document.getElementById('edit_id').value = id;
            document.getElementById('edit_usuario').value = usuario;
            document.getElementById('edit_bloqueado').value = bloqueado;

            // Abrir el modal usando la API de Bootstrap 5
            const modal = new bootstrap.Modal(document.getElementById('modalEditarUsuario'));
            modal.show();
        }
    </script>
</body>
</html>
