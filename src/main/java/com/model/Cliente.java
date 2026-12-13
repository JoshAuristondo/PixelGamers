package com.model;

public class Cliente
{
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String telefono, String correo) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut)
    {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        // Limpiar espacios, puntos y pasar la 'k' a mayúscula
        String rutLimpio = rut.trim().replace(".", "").toUpperCase();

        // Validar formato básico: 7 u 8 dígitos, guion y dígito verificador (0-9 o K)
        if (!rutLimpio.matches("^\\d{7,8}-[0-9K]$")) {
            throw new IllegalArgumentException("Formato de RUT inválido. Use el formato 12345678-9 o 12.345.678-K.");
        }

        String[] partes = rutLimpio.split("-");
        int cuerpo = Integer.parseInt(partes[0]);
        char dvIngresado = partes[1].charAt(0);

        if (dvIngresado != calcularDigitoVerificador(cuerpo)) {
            throw new IllegalArgumentException("El dígito verificador del RUT no es válido.");
        }

        this.rut = rutLimpio;
    }

    private char calcularDigitoVerificador(int rut) {
        int suma = 0;
        int multiplicador = 2;

        while (rut > 0) {
            suma += (rut % 10) * multiplicador;
            rut /= 10;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);
        if (resto == 11) return '0';
        if (resto == 10) return 'K';
        return (char) ('0' + resto);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto)
    {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El Nombre no puede estar vacío.");
        }

        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono)
    {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo electrónico no puede estar vacío.");
        }

        String correoLimpio = correo.trim();
        String regexCorreo = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (!correoLimpio.matches(regexCorreo)) {
            throw new IllegalArgumentException("Correo inválido. Debe tener un formato como ejemplo@dominio.cl.");
        }

        this.correo = correoLimpio;
    }
}
