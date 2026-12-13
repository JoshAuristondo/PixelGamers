package com.model;

public class Consola extends ProductoPedido implements Embalable
{

    private int capacidad;
    private boolean controlAdicional;

    /**
     * <P> Constructor parametrizado </P>
     * Recibe los parametros para construir el producto, sin incluir el id
     *
     * @param nombre     recibe el nombre como texto del producto (lo verifica usando el setter)
     * @param precioBase recibe el precio como entero (lo verifica usando el setter)
     * @param plataforma recibe el tipo de plataforma como texto (lo verifica usando el setter)
     * @param capacidad recibe el tipo de plataforma como int (lo verifica usando el setter)
     * @param controlAdicional recibe el indicador de control adicional como booleano
     *
     */
    protected Consola(String nombre, int precioBase, String plataforma, int capacidad, boolean controlAdicional)
    {
        super(nombre, precioBase, plataforma);

        setCapacidad(capacidad);
        setControlAdicional(controlAdicional);
    }


    public int getCapacidad() {
        return capacidad;
    }

    /**
     * Verifica si el input está entre [64-4096] GB de almacenamiento, y guarda.
     * */
    public void setCapacidad(int capacidad)
    {
        if (capacidad < 64 || capacidad > 4096) throw new IllegalArgumentException("Capacidad fuera de rango");
        this.capacidad = capacidad;
    }

    public boolean isControlAdicional() {
        return controlAdicional;
    }

    public void setControlAdicional(boolean controlAdicional) {
        this.controlAdicional = controlAdicional;
    }

    @Override
    public String getTipo() {
        return "Consola";
    }

    /**
     * Calcular Costo Producto:
     * <p> </p>
     * Si hay control adicional se añaden 35000 al precio base
     * <p> </p>
     * Si la capacidad excede 1000 GB se le añaden 15000 al precio base
     *
     * @return costo como double
     * */
    @Override
    public double calcularCostoProducto() {
        double costo = getPrecioBase();

        if(isControlAdicional()) costo += 35000;
        if(getCapacidad() > 1000) costo *= 15000;

        return costo;
    }

    /*
     * ue retorna un texto con las instrucciones de embalaje y entrega según el tipo de producto
     * (envío digital por correo, caja acolchada para consolas y periféricos, o sobre burbuja para juegos físicos),
     * implementado por Videojuego, Consola y Periferico.
     * */


    @Override
    public String generarEtiquetaDespacho() {
        return "Tipo de envio del producto de tipo "+ getTipo() + ": \n Caja Acolchada";
    }
}
