package com.example.integradora.datastructures;

import com.example.integradora.model.Pedido;
import java.util.ArrayList;
import java.util.List;

public class SinglyLinkedList {

    private Node head;
    private int size;

    private static class Node {
        Pedido data;
        Node next;
        Node(Pedido data) {
            this.data = data; }
    }

    // Agregar al final
    public void add(Pedido p) {
        Node node = new Node(p);
        if (head == null) {
            head = node;
        } else {
            Node aux = head;
            while (aux.next != null) {
                aux = aux.next;
            }
            aux.next = node;
        }
        size++;
    }

    // Buscar por ID
    public Pedido findById(int id) {
        Node aux = head;
        while (aux != null) {
            if (aux.data.getId() == id) return aux.data;
            aux = aux.next;
        }
        return null;
    }

    // Eliminar por ID (necesario para rollback de crear)
    public boolean removeById(int id) {
        if (head == null) return false;
        if (head.data.getId() == id) {
            head = head.next;
            size--;
            return true;
        }
        Node aux = head;
        while (aux.next != null) {
            if (aux.next.data.getId() == id) {
                aux.next = aux.next.next;
                size--;
                return true;
            }
            aux = aux.next;
        }
        return false;
    }

    // RECURSIVIDAD: Calcular total
    public double calcularTotalRecursivo() {
        return calcularRecursivoInterno(head);
    }

    private double calcularRecursivoInterno(Node nodo) {
        if (nodo == null) return 0;
        return nodo.data.getMonto() + calcularRecursivoInterno(nodo.next);
    }

    // Convertir a Lista Java para devolver JSON en el controller
    public List<Pedido> getAll() {
        List<Pedido> lista = new ArrayList<>();
        Node aux = head;
        while (aux != null) {
            lista.add(aux.data);
            aux = aux.next;
        }
        return lista;
    }

    public int size() { return size; }  //tamaño actual a la estructura
}