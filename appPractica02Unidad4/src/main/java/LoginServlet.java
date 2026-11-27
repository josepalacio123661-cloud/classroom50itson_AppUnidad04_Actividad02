/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.datos.ConexionBD;
import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;
import jakarta.servlet.http.HttpSession;
/**
 *
 * @author JLPC
 */
public class LoginServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    
     // Credenciales de prueba quemadas (hardcoded) para la práctica
 private static final int MAX_INTENTOS = 3;

    
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
       
       String txtUsuario = request.getParameter("usuario");
        String txtContrasena = request.getParameter("password");
        String recordar = request.getParameter("recordar");

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.getConexion();

            // PASO 1: Verificar si el usuario existe y si ya está bloqueado
            String sqlCheck = "SELECT id, password_hash, intentos_fallidos, bloqueado FROM usuarios WHERE usuario = ?";
            ps = conn.prepareStatement(sqlCheck);
            ps.setString(1, txtUsuario);
            rs = ps.executeQuery();

            if (rs.next()) {
                int idUsuario = rs.getInt("id");
                String passBD = rs.getString("password_hash");
                int intentos = rs.getInt("intentos_fallidos");
                boolean bloqueado = rs.getBoolean("bloqueado");

             // PASO 1: Verificar bloqueo (En SQL Server el tipo BIT se lee con getBoolean igualmente)


                if (bloqueado) {
                    redireccionarConError(request, response, "Esta cuenta se encuentra bloqueada por seguridad.");
                    return;
                }

                // PASO 2: Validar credenciales
               String passCifradoUsuario = convertirSHA512(txtContrasena).toUpperCase();

                if (passCifradoUsuario.equals(passBD)) {
                    // ÉXITO: Se limpia el estado (En SQL Server usamos 0 para FALSE en el BIT)
                    String sqlReset = "UPDATE usuarios SET intentos_fallidos = 0, bloqueado = 0, fecha_bloqueo = NULL WHERE id = ?";
                    ps = conn.prepareStatement(sqlReset);
                    ps.setInt(1, idUsuario);
                    ps.executeUpdate();

                    manejarCookies(response, txtUsuario, txtContrasena, recordar);
                    
                    // 2. Obtener o crear la sesión activa en el servidor
                    HttpSession sesion = request.getSession();
                    // 3. Asociar el identificador del usuario autenticado a la sesión
                    sesion.setAttribute("usuario" , txtUsuario);
                    // 4. Redirigir al recurso protegido principal.jsp
                    response.sendRedirect("principal.jsp");
                    return;

                  
                } else {
                    // FALLO: Incrementar intentos
                    intentos++;
                    if (intentos >= MAX_INTENTOS) {
                        // BLOQUEO: Se usa 1 para TRUE y GETDATE() para la fecha del servidor SQL
                        String sqlBlock = "UPDATE usuarios SET intentos_fallidos = ?, bloqueado = 1, fecha_bloqueo = GETDATE() WHERE id = ?";
                        ps = conn.prepareStatement(sqlBlock);
                        ps.setInt(1, intentos);
                        ps.setInt(2, idUsuario);
                        ps.executeUpdate();
                        redireccionarConError(request, response, "Contraseña incorrecta. Tu cuenta ha sido bloqueada.");
                    } else {
                        String sqlUpdateIntentos = "UPDATE usuarios SET intentos_fallidos = ? WHERE id = ?";
                        ps = conn.prepareStatement(sqlUpdateIntentos);
                        ps.setInt(1, intentos);
                        ps.setInt(2, idUsuario);
                        ps.executeUpdate();
                        int intentosRestantes = MAX_INTENTOS - intentos;
                        redireccionarConError(request, response, "Contraseña incorrecta. Te quedan " + intentosRestantes + " intentos.");
                    }
                }
            } else {
                // El usuario ni siquiera existe en la BD
                redireccionarConError(request, response, "El usuario ingresado no existe.");
            }

        } catch (SQLException e) {
            // Error técnico de Base de Datos
            redireccionarConError(request, response, "Error de comunicación con el sistema: " + e.getMessage());
        } finally {
            // Buenas prácticas: Cerrar siempre los flujos de BD
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (ps != null) ps.close(); } catch (SQLException e) {}
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
    }

private String convertirSHA512(String passwordTextoPlano) {
    try {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-512");
        byte[] bytes = md.digest(passwordTextoPlano.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b)); // Convierte a formato Hexadecimal en minúsculas
        }
        return sb.toString();
    } catch (UnsupportedEncodingException | NoSuchAlgorithmException e) {
        throw new RuntimeException("Error al cifrar la contraseña: " + e.getMessage());
    }
}
  private void manejarCookies(HttpServletResponse response, String user, String pass, String recordar) {
        if (recordar != null && recordar.equals("on")) {
            Cookie userCookie = new Cookie("cookie_user", user);
            Cookie passCookie = new Cookie("cookie_pass", pass);
            userCookie.setMaxAge(86400); // 1 día de vigencia
            passCookie.setMaxAge(86400);
            response.addCookie(userCookie);
            response.addCookie(passCookie);
        } else {
            // Destruir cookies si desmarcan la casilla
            Cookie userCookie = new Cookie("cookie_user", "");
            Cookie passCookie = new Cookie("cookie_pass", "");
            userCookie.setMaxAge(0);
            passCookie.setMaxAge(0);
            response.addCookie(userCookie);
            response.addCookie(passCookie);
        }
    }

    // Método auxiliar para reenviar errores al index.jsp
    private void redireccionarConError(HttpServletRequest request, HttpServletResponse response, String msg) 
            throws ServletException, IOException {
        request.setAttribute("error", msg);
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }


    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
