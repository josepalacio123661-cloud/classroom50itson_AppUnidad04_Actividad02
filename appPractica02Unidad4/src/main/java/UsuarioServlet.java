import com.datos.UsuarioDAO;
import com.modelo.Usuario;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(name = "UsuarioServlet", urlPatterns = {"/UsuarioServlet"})
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // ---------------------------------------------------------------------
        // PASO CRÍTICO DE SEGURIDAD: Control de Sesión
        // getSession(false) NO crea una nueva sesión si el usuario no tiene una.
        // ---------------------------------------------------------------------
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect("index.jsp");
            return; // ¡Detiene inmediatamente la ejecución!
        }

        // Leer qué acción quiere realizar el usuario
        String accion = request.getParameter("accion");
        if (accion == null || accion.isEmpty()) {
            accion = "listar";
        }

        try {
            switch (accion) {
                case "listar":
                    listarUsuarios(request, response);
                    break;
                case "insertar":
                    insertarUsuario(request, response);
                    break;
                case "actualizar":
                    actualizarUsuario(request, response);
                    break;
                case "eliminar":
                    eliminarUsuario(request, response);
                    break;
                case "desbloquear":
                    desbloquearUsuario(request, response);
                    break;
                default:
                    listarUsuarios(request, response);
                    break;
            }
        } catch (SQLException e) {
            // Enviar mensaje de error a la sesión para mostrar alerta en pantalla
            request.getSession().setAttribute("mensajeError", "Error en BD: " + e.getMessage());
            response.sendRedirect("UsuarioServlet?accion=listar");
        }
    }

    // Consulta la BD y reenvía (FORWARD) la lista a usuarios.jsp
    private void listarUsuarios(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        List<Usuario> lista = usuarioDAO.listar();
        request.setAttribute("listaUsuarios", lista);
        request.getRequestDispatcher("usuarios.jsp").forward(request, response);
    }

    // Procesa el formulario del modal de nuevo usuario
    private void insertarUsuario(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String user = request.getParameter("usuario");
        String pass = request.getParameter("password");

        if (user != null && !user.trim().isEmpty() && pass != null && !pass.trim().isEmpty()) {
            usuarioDAO.insertar(user.trim(), pass.trim());
            request.getSession().setAttribute("mensajeExito", "Usuario '" + user + "' registrado con éxito.");
        } else {
            request.getSession().setAttribute("mensajeError", "Todos los campos son obligatorios.");
        }
        response.sendRedirect("UsuarioServlet?accion=listar");
    }

    // Procesa el formulario del modal de edición
    private void actualizarUsuario(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        String user = request.getParameter("usuario");
        boolean bloqueado = "1".equals(request.getParameter("bloqueado"));
        String nuevaPass = request.getParameter("password");

        usuarioDAO.actualizar(id, user.trim(), bloqueado, nuevaPass);
        request.getSession().setAttribute("mensajeExito", "Usuario actualizado satisfactoriamente.");
        response.sendRedirect("UsuarioServlet?accion=listar");
    }

    // Elimina un usuario por su ID
    private void eliminarUsuario(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        usuarioDAO.eliminar(id);
        request.getSession().setAttribute("mensajeExito", "Usuario eliminado correctamente.");
        response.sendRedirect("UsuarioServlet?accion=listar");
    }

    // Reactiva una cuenta bloqueada por intentos fallidos
    private void desbloquearUsuario(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        usuarioDAO.desbloquear(id);
        request.getSession().setAttribute("mensajeExito", "Cuenta desbloqueada. Intentos reiniciados a cero.");
        response.sendRedirect("UsuarioServlet?accion=listar");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}
