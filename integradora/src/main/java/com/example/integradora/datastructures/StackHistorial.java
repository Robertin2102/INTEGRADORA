package com.example.integradora.datastructures;

import com.example.integradora.model.Historial;

public class StackHistorial {
    private Node top;

    private static class Node {
        Historial data;
        Node next;
        Node(Historial data) {
            this.data = data; }
    }

    public void push(Historial h) { //inserta historial en la cima
        Node node = new Node(h);
        node.next = top;
        top = node;
    }

    public Historial pop() { //devuelve elemento a la cima
        if (top == null) return null;
        Historial h = top.data;
        top = top.next;
        return h;
    }

    public boolean isEmpty() { return top == null; }
}