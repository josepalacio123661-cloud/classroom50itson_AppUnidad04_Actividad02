<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <% //=========================================================================
    // CONTROL DE SESIÓN Y SEGURIDAD (LADO SERVIDOR) //=========================================================================
// 1. Evitar que el  navegador guarde esta página en caché (seguridad al usar botón 'Atrás' )
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate" ); // HTTP 1.1
        response.setHeader("Pragma", "no-cache" ); // HTTP 1.0 response.setDateHeader("Expires", 0); // Servidores Proxy
        // 2. Obtener la sesión existente sin crear una nueva (false) 
        HttpSession sesion=request.getSession(false); 
        // 3. Validar: si no hay sesión o no existe el atributo 'usuario' , expulsar a index.jsp 
        if (sesion==null ||  sesion.getAttribute("usuario")==null) 
        { 
           response.sendRedirect("index.jsp"); 
           return;
    }
        // Detiene la ejecución del JSP para no mostrar contenido no autorizado } 
       // 4. Recuperar el nombre de usuario autenticado guardado en sesión 
        String usuarioLogueado=(String) sesion.getAttribute("usuario"); %>
        <!DOCTYPE html>
        <html lang="es">

        <head>
            <meta charset="UTF-8">
            <!-- El viewport es OBLIGATORIO para que el diseño responsivo funcione en móviles y tablets -->
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Página Principal - Sistema Web</title>

            <!-- BOOTSTRAP 5 (CSS vía CDN) -->
            <!-- Proporciona los estilos predefinidos para la barra de navegación, botones, tarjetas, etc. -->
            <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        </head>

        <body class="bg-light">

            <!-- =====================================================================
         MENÚ RESPONSIVO BÁSICO CON BOOTSTRAP 5
         - navbar: Define el contenedor de navegación.
         - navbar-expand-lg: En pantallas grandes (>=992px) muestra el menú completo horizontal.
                             En pantallas pequeñas (<992px) lo colapsa en botón hamburguesa.
         - navbar-dark bg-dark: Fondo oscuro con textos y enlaces claros.
         ===================================================================== -->
            <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
                <div class="container-fluid">
                    <!-- Marca o Nombre del Sistema -->
                    <a class="navbar-brand fw-bold" href="principal.jsp">MiAplicacionWeb</a>

                    <!-- Botón Hamburguesa (se muestra solo en pantallas pequeñas / móviles) -->
                    <!-- Nota: 'data-bs-target="#menuNavegacion"' debe coincidir con el 'id' del div colapsable -->
                    <button class="navbar-toggler" type="button" data-bs-toggle="collapse"
                        data-bs-target="#menuNavegacion" aria-controls="menuNavegacion" aria-expanded="false"
                        aria-label="Alternar navegación">
                        <span class="navbar-toggler-icon"></span>
                    </button>

                    <!-- Contenido del Menú que se oculta/muestra en móviles -->
                    <div class="collapse navbar-collapse" id="menuNavegacion">
                        <!-- Enlaces del lado izquierdo (me-auto empuja lo demás a la derecha) -->
                        <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                            <li class="nav-item">
                                <a class="nav-link active" aria-current="page" href="principal.jsp">Inicio</a>
                            </li>

                            <!-- MENÚ DESPLEGABLE (DROPDOWN): Catálogos -> Usuarios -->
                            <li class="nav-item dropdown">
                                <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown"
                                    aria-expanded="false">
                                    Catálogos
                                </a>
                                 <ul class="dropdown-menu">
                                    <li>
                                        <!-- ¡ENLACE CRÍTICO!: Llama al Servlet con accion=listar -->
                                        <a class="dropdown-item" href="UsuarioServlet?accion=listar">
                                            Usuarios
                                        </a>
                                    </li>
                                </ul>

                             
                            </li>
                        </ul>

                        <!-- Sección del lado derecho: Usuario autenticado y botón de Cerrar Sesión -->
                        <div class="d-flex align-items-center">
                            <span class="navbar-text text-white me-3">
                                Bienvenido: <span class="badge bg-primary fs-6">
                                    <%= usuarioLogueado %>
                                </span>
                            </span>
                            <a href="LogoutServlet" class="btn btn-outline-danger btn-sm">
                                Cerrar Sesión
                            </a>
                        </div>
                    </div>
                </div>
            </nav>

            <!-- =====================================================================
         CONTENIDO PRINCIPAL DE LA PÁGINA
         ===================================================================== -->
            <main class="container my-5">
                <div class="row justify-content-center">
                    <div class="col-md-8">
                        <div class="card shadow-sm border-0">
                            <div class="card-header bg-primary text-white py-3">
                                <h4 class="mb-0">Panel de Control</h4>
                            </div>
                            <div class="card-body p-4">
                                <h5 class="card-title text-secondary">
                                    ¡Hola, <%= usuarioLogueado %>!
                                </h5>
                                <p class="card-text text-muted">
                                    Tu sesión se encuentra activa y validada en el servidor mediante
                                    <code>HttpSession</code>.
                                </p>
                                <hr>
                                <div class="alert alert-info mb-0" role="alert">
                                    <strong>Navegación:</strong> Utiliza el menú superior responsivo para acceder a
                                    <strong>Catálogos &rarr; Usuarios</strong>. En dispositivos móviles o si reduces
                                    el ancho de tu navegador, verás cómo el menú se adapta automáticamente al botón
                                    hamburguesa.
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </main>

            <!-- =====================================================================
         SCRIPTS DE BOOTSTRAP 5 (JavaScript Bundle con Popper incluido)
         IMPORTANTE: Es OBLIGATORIO para que funcionen el botón hamburguesa 
         y el menú desplegable (dropdown) al hacer clic.
         ===================================================================== -->
            <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        </body>

        </html>