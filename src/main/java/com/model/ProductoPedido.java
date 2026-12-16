package com.model;

import java.util.List;

/**
 *  Datos comunes: Código de ítem (identificador único), nombre del producto (texto obligatorio),
 *  precio base en CLP (rango: $5.000 a $1.500.000) y plataforma compatible (lista cerrada: PlayStation, Xbox, Nintendo, PC).
 * */
public abstract class ProductoPedido
{

    private String id;
    private String nombre;
    private int precioBase;
    private String plataforma;

    private Estado estadoActual;

    private Cliente cliente;

    private static final List<String> PLATAFORMAS_PERMITIDAS = List.of("PlayStation", "Xbox", "Nintendo", "PC");

    /**
     * <P> Constructor parametrizado </P>
     * Recibe los parametros para construir el producto, sin incluir el id
     *
     * @param nombre recibe el nombre como texto del producto (lo verifica usando el setter)
     * @param precioBase recibe el precio como entero (lo verifica usando el setter)
     * @param plataforma recibe el tipo de plataforma como texto (lo verifica usando el setter)
     *
     * */
    protected ProductoPedido(String nombre, int precioBase, String plataforma, Cliente cliente)
    {
        setNombre(nombre);
        setPrecioBase(precioBase);
        setPlataforma(plataforma);
        setCliente(cliente);
        estadoActual = Estado.REGISTRADO;
    }


    /** @return identificador unico (valor defecto 0, si no ha sido almacenado)*/
    public String getId() {
        return id;
    }

    /** @param id recibe por parametro un string
     * @throws IllegalArgumentException si el parametro es nulo o vacio*/
    public void setId(String id)
    {
        if (this.id != null) {
            throw new IllegalStateException("El identificador no puede modificarse una vez registrado.");
        }
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador no puede estar vacío.");
        }

        String idLimpio = id.trim().toUpperCase();
        String prefijo = getPrefijoId();
        String regex = "^" + prefijo + "-\\d{4}$";

        if (!idLimpio.matches(regex)) {
            throw new IllegalArgumentException(
                    "Formato de código inválido para " + getTipo() + ". Debe ser " + prefijo + "-0000 (ej: " + prefijo + "-2045)."
            );
        }

        this.id = idLimpio;
    }

    public abstract String getPrefijoId();

    public String getNombre() {
        return nombre;
    }

    /** @param nombre recibe por parametro un string que no puede ser vacio ni nulo
     * @throws IllegalArgumentException si el parametro esta vacio o nulo*/
    public void setNombre(String nombre)
    {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre no puede estar vacio.");
        this.nombre = nombre;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    /** @param precioBase recibe por parametro un numero entero que debe estar entre 5000 y 1500000
     * @throws IllegalArgumentException si el parametro no esta dentro del rango*/
    public void setPrecioBase(int precioBase)
    {
        if(precioBase < 5000 || precioBase > 1500000) throw new IllegalArgumentException("Precio fuera de rango.");
        this.precioBase = precioBase;
    }


    public String getPlataforma() {
        return plataforma;
    }

    /** @param plataforma recibe por parametro un string
     * @throws IllegalArgumentException si el parametro no esta dentro de la lista de plataformas permitidas*/
    public void setPlataforma(String plataforma)
    {
        if (plataforma == null || plataforma.isBlank() || !PLATAFORMAS_PERMITIDAS.contains(plataforma)) throw new IllegalArgumentException("Tipo de plataforma no valido.");
        this.plataforma = plataforma;
    }

    /** @return tipo del registro: "Videojuego", "Consola", "Periferico". */
    public abstract String getTipo();

    /** @return un double con el precio calculado por tipo*/
    public abstract double calcularCostoProducto();


    public Cliente getCliente()
    {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El producto debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    public Estado getEstadoActual()
    {
        return estadoActual;
    }

    public void cargarEstadoDesdeBD(Estado estado) {
        if (estado == null) throw new IllegalArgumentException("Estado no valido.");
        this.estadoActual = estado;
    }

    public boolean estaEntregado()
    {
        return estadoActual.esUltimoEstado();
    }

    public void siguienteEstado() {
        if (estadoActual.esUltimoEstado()) {
            throw new IllegalStateException("El producto ya se encuentra en su estado final (" + estadoActual + ").");
        }
        estadoActual = estadoActual.siguienteEstado();
    }

}
