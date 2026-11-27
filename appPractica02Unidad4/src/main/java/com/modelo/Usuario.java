package com.modelo;

import java.sql.Timestamp;

/**
 * Clase Entidad que modela un registro de la tabla 'usuarios'.
 * Implementa el estándar JavaBean con encapsulamiento estricto.
 */
public class Usuario {

    // 1. Atributos privados coincidentes con las columnas de SQL Server
    private int id;
    private String usuario;
    private String passwordHash;
    private int intentosFallidos;
    private boolean bloqueado;
    private Timestamp fechaBloqueo;

    // 2. Constructor Vacío: Indispensable para frameworks y la instanciación flexible
    public Usuario() {
    }

    // 3. Constructor sobrecargado para inicializar objetos al consultar la BD
    public Usuario(int id, String usuario, int intentosFallidos, boolean bloqueado, Timestamp fechaBloqueo) {
        this.id = id;
        this.usuario = usuario;
        this.intentosFallidos = intentosFallidos;
        this.bloqueado = bloqueado;
        this.fechaBloqueo = fechaBloqueo;
    }

    // 4. Métodos Getters y Setters: Permiten leer y modificar los datos de forma controlada
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public int getIntentosFallidos() { return intentosFallidos; }
    public void setIntentosFallidos(int intentosFallidos) { this.intentosFallidos = intentosFallidos; }

    public boolean isBloqueado() { return bloqueado; }
    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }

    public Timestamp getFechaBloqueo() { return fechaBloqueo; }
    public void setFechaBloqueo(Timestamp fechaBloqueo) { this.fechaBloqueo = fechaBloqueo; }
}
