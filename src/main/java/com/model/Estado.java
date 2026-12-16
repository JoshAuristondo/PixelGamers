package com.model;

public enum Estado
{
    REGISTRADO(1, "Registrado"),
    EN_PREPARACION(2, "En preparacion"),
    LISTO_PARA_ENTREGA(3, "Listo para entrega"),
    ENTREGADO(4, "Entregado");

    public final int id;
    public final String texto;

    Estado(int id, String texto)
    {
        this.id = id;
        this.texto = texto;
    }

    public int getId()
    {
        return id;
    }

    public boolean esUltimoEstado()
    {
        return this == ENTREGADO;
    }

    public Estado siguienteEstado()
    {
        Estado[] valores = values();
        int siguienteIndice = this.ordinal() + 1;

        if (siguienteIndice < valores.length) {
            return valores[siguienteIndice];
        }
        return this; // Si ya está en ENTREGADO, se mantiene ahí
    }

    @Override
    public String toString() {
        return this.texto;
    }
}
