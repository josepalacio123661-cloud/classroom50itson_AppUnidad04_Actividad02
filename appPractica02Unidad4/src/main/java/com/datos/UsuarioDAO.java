package com.datos;

import com.modelo.Usuario;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    // =========================================================================
    // UTILIDAD CRIPTOGRÁFICA: Cifrado SHA-512 en MAYÚSCULAS
    // =========================================================================
    public static String cifrarSHA512(String passwordPlana) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(passwordPlana.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            // ¡CRÍTICO! Convertir a mayúsculas para compatibilidad con LoginServlet
            return sb.toString().toUpperCase();
        } catch (UnsupportedEncodingException | NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al calcular hash SHA-512: " + e.getMessage());
        }
    }

    // =========================================================================
    // 1. READ (Consultar todos los usuarios para la tabla)
    // =========================================================================
    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, usuario, intentos_fallidos, bloqueado, fecha_bloqueo FROM usuarios ORDER BY id DESC";

        // try-with-resources cierra automáticamente la conexión, PreparedStatement y ResultSet
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setUsuario(rs.getString("usuario"));
                u.setIntentosFallidos(rs.getInt("intentos_fallidos"));
                u.setBloqueado(rs.getBoolean("bloqueado"));
                u.setFechaBloqueo(rs.getTimestamp("fecha_bloqueo"));
                lista.add(u);
            }
        }
        return lista;
    }

    // =========================================================================
    // 2. CREATE (Insertar nuevo usuario con contraseña cifrada)
    // =========================================================================
    public boolean insertar(String nombreUsuario, String passwordPlana) throws SQLException {
        String sql = "INSERT INTO usuarios (usuario, password_hash, intentos_fallidos, bloqueado, fecha_bloqueo) "
                   + "VALUES (?, ?, 0, 0, NULL)";

        // Ciframos la contraseña antes de mandarla a SQL Server
        String hashCifrado = cifrarSHA512(passwordPlana);

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombreUsuario);
            ps.setString(2, hashCifrado);
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // 3. UPDATE (Actualizar nombre, estado y opcionalmente nueva contraseña)
    // =========================================================================
    public boolean actualizar(int id, String nombreUsuario, boolean bloqueado, String nuevaPassPlana) throws SQLException {
        boolean actualizaPass = (nuevaPassPlana != null && !nuevaPassPlana.trim().isEmpty());
        String sql;

        if (actualizaPass) {
            sql = "UPDATE usuarios SET usuario = ?, bloqueado = ?, password_hash = ? WHERE id = ?";
        } else {
            sql = "UPDATE usuarios SET usuario = ?, bloqueado = ? WHERE id = ?";
        }

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombreUsuario);
            ps.setBoolean(2, bloqueado);

            if (actualizaPass) {
                ps.setString(3, cifrarSHA512(nuevaPassPlana));
                ps.setInt(4, id);
            } else {
                ps.setInt(3, id);
            }
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // 4. UPDATE (Desbloquear cuenta bloqueada por intentos fallidos)
    // =========================================================================
    public boolean desbloquear(int id) throws SQLException {
        String sql = "UPDATE usuarios SET intentos_fallidos = 0, bloqueado = 0, fecha_bloqueo = NULL WHERE id = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // 5. DELETE (Eliminar un usuario por su ID)
    // =========================================================================
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
