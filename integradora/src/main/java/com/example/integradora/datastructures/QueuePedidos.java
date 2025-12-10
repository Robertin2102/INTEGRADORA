package com.example.integradora.datastructures;

import com.example.integradora.model.Pedido;
import java.util.ArrayList;
import java.util.List;

public class QueuePedidos {
    private Node front;
    private Node rear;

    private static class Node {
        Pedido data;
        Node next;
        Node(Pedido data) {
            this.data = data; }
    }

    public void enqueue(Pedido pedido) { //método público para encolar
        Node n = new Node(pedido);
        if (rear == null) {
            front = n;
            rear = n;
        } else {
            rear.next = n;
            rear = n;
        }
    }

    public Pedido dequeue() {
        if (front == null) return null;
        Pedido p = front.data;
        front = front.next;
        if (front == null) rear = null;
        return p;
    }

    public boolean isEmpty() { return front == null; } //auxiliar para ver si la cola esta vacia

    public List<Pedido> getAll() {
        List<Pedido> lista = new ArrayList<>();
        Node aux = front;
        while (aux != null) {
            lista.add(aux.data);
            aux = aux.next;
        }
        return lista;
    }

    public void removeById(int id) {
        if (front == null) return;

        if (front.data.getId() == id) {
            front = front.next;
            if (front == null) rear = null;
            return;
        }

        Node anterior = front;
        Node actual = front.next;

        while (actual != null) {
            if (actual.data.getId() == id) { // si encuentra el id buscado
                anterior.next = actual.next;
                if (actual == rear) {
                    rear = anterior;
                }
                return;
            }
            anterior = actual;
            actual = actual.next;
        }
    }
}