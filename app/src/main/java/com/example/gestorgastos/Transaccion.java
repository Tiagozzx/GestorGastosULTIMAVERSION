package com.example.gestorgastos;

public class Transaccion {
    private String id;
    private String concepto;
    private double monto;
    private String tipo;

    public Transaccion() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }

    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}