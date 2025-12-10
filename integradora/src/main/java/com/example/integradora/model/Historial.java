package com.example.integradora.model;

public class Historial {
    private String tipoOperacion;
    private Pedido pedidoSnapshot;

    public Historial(String tipoOperacion, Pedido pedidoSnapshot) {
        this.tipoOperacion = tipoOperacion;
        this.pedidoSnapshot = pedidoSnapshot;
    }

    public String getTipoOperacion() {
        return tipoOperacion; }

    public Pedido getPedidoSnapshot() {
        return pedidoSnapshot; }
}