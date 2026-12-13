package com.model;

import java.util.List;

public class Periferico extends ProductoPedido implements Embalable
{
    private String tipoConexion;
    private int mesesGarantiaExtendida;

    /**
     * <P> Constructor parametrizado </P>
     * Recibe los parametros para construir el producto, sin incluir el id
     *
     * @param nombre     recibe el nombre como texto del producto (lo verifica usando el setter)
     * @param precioBase recibe el precio como entero (lo verifica usando el setter)
     * @param plataforma recibe el tipo de plataforma como texto (lo verifica usando el setter)
     * @param tipoConexion recibe el tipo de conexion como texto (lo verifica usando el setter)
     * @param mesesGarantiaExtendida recibe los meses de garantia extendida (lo verifica usando el setter)
     *
     */
    protected Periferico(String nombre, int precioBase, String plataforma, Cliente cliente, String tipoConexion, int mesesGarantiaExtendida) {
        super(nombre, precioBase, plataforma, cliente);

        setTipoConexion(tipoConexion);
        setMesesGarantiaExtendida(mesesGarantiaExtendida);
    }

    public String getTipoConexion() {
        return tipoConexion;
    }

    public void setTipoConexion(String tipoConexion)
    {
        List<String> CONEXIONES = List.of("Cableado", "Inalámbrico", "Bluetooth");

        if (!CONEXIONES.contains(tipoConexion)) throw new IllegalArgumentException("Tipo de conexion no valido.");

        this.tipoConexion = tipoConexion;
    }

    public int getMesesGarantiaExtendida() {
        return mesesGarantiaExtendida;
    }

    public void setMesesGarantiaExtendida(int mesesGarantiaExtendida)
    {
        if(mesesGarantiaExtendida < 0 || mesesGarantiaExtendida > 24) throw new IllegalArgumentException("Garantia fuera de rango.");

        this.mesesGarantiaExtendida = mesesGarantiaExtendida;
    }

    @Override
    public String getPrefijoId() {
        return "PER";
    }

    @Override
    public String getTipo() {
        return "Periferico";
    }

    @Override
    public double calcularCostoProducto()
    {
        double costo = getPrecioBase();

        int costoAñadido = 0;

        if(!getTipoConexion().equals("Cableado")) costo += 4000;

        for (int i = 0; i < mesesGarantiaExtendida; i++)
        {
            costoAñadido += 1500;
        }

        costo += costoAñadido;

        return costo;
    }


    @Override
    public String generarEtiquetaDespacho() {
        return "Tipo de envio del producto de tipo "+ getTipo() + ": \n Caja Acolchada";
    }
}
