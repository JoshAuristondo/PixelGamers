package com.model;

import java.util.List;

public class Videojuego extends ProductoPedido implements Embalable
{

    private String formato;
    private char clasificacionEdad;

    /**
     * <P> Constructor parametrizado </P>
     * Recibe los parametros para construir el producto, sin incluir el id
     *
     * @param nombre     recibe el nombre como texto del producto (lo verifica usando el setter)
     * @param precioBase     recibe el precio como entero (lo verifica usando el setter)
     * @param plataforma recibe el tipo de plataforma como texto (lo verifica usando el setter)
     *                   Pamametros exclusivos a la clase Videojuego
     * @param formato recibe el formato como texto (lo verifica usando el setter)
     * @param clasificacionEdad recibe la clasificacion como un caracter (lo verifica usando el setter)
     */

    protected Videojuego(String nombre, int precioBase, String plataforma, Cliente cliente, String formato, char clasificacionEdad)
    {
        super(nombre, precioBase, plataforma, cliente);

        setFormato(formato);
        setClasificacionEdad(clasificacionEdad);
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato)
    {
        List<String> FORMATOS_PERIMITIDOS = List.of("Físico", "Digital");
        String check = formato.strip();

        if(!FORMATOS_PERIMITIDOS.contains(check))
        {
            throw new IllegalArgumentException("Formato no valido.");
        }

        this.formato = check;
    }

    public char getClasificacionEdad()
    {
        return clasificacionEdad;
    }

    public void setClasificacionEdad(char clasificacionEdad)
    {
        List<Character> CLASIFICACIONES = List.of('E','T','M');

        if(!CLASIFICACIONES.contains(clasificacionEdad))
        {
            throw new IllegalArgumentException("Categoria no valida.");
        }

        this.clasificacionEdad = clasificacionEdad;
    }

    @Override
    public String getPrefijoId() {
        return "JUE";
    }

    @Override
    public String getTipo() {
        return "Videojuego";
    }

    /**
     * Calcular Costo Producto:
     * <p> </p>
     * Físico : se le añade 6000 al precio base
     * <p> </p>
     * Digital : se le descuenta un 10% al precio base
     *
     * @return costo definido por el formato
     * */
    @Override
    public double calcularCostoProducto() {
        double costo = getPrecioBase();
        String formato = getFormato();

        costo = formato.equals("Físico") ? costo + 6000 : costo * .9;
        return costo;
    }


    @Override
    public String generarEtiquetaDespacho() {

        String tipoDespacho = formato.equals("Físico") ? "Sobre burbuja" : "Correo";

        return "Tipo de envio del producto de tipo " + getTipo() + "\n" + tipoDespacho;
    }
}
