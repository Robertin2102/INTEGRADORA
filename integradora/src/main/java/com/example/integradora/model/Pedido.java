package com.example.integradora.model;

public class Pedido {

    private int id;
    private String nombreCliente;
    private String descripcion;
    private double monto;
    private String estado;

    public Pedido(int id, String nombreCliente, String descripcion, double monto, String estado) {
        this.id = id;
        this.nombreCliente = nombreCliente;
        this.descripcion = descripcion;
        this.monto = monto;
        this.estado = estado;
    }

    // Constructor para clonar
    public Pedido(Pedido otro) {
        this.id = otro.id;
        this.nombreCliente = otro.nombreCliente;
        this.descripcion = otro.descripcion;
        this.monto = otro.monto;
        this.estado = otro.estado;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) {
        this.id = id; }

    public String getNombreCliente() {
        return nombreCliente; }
    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente; }

    public String getDescripcion() {
        return descripcion; }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion; }

    public double getMonto() {
        return monto; }

    public void setMonto(double monto) {
        this.monto = monto; }

    public String getEstado() {
        return estado; }

    public void setEstado(String estado) {
        this.estado = estado; }
}