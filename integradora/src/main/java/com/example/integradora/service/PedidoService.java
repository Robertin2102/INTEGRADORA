package com.example.integradora.service;

import com.example.integradora.dto.RequestPedido;
import com.example.integradora.model.Historial;
import com.example.integradora.model.Pedido;
import com.example.integradora.datastructures.SinglyLinkedList;
import com.example.integradora.datastructures.QueuePedidos;
import com.example.integradora.datastructures.StackHistorial;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Service
public class PedidoService {

    private final SinglyLinkedList listaPedidos = new SinglyLinkedList();
    private final QueuePedidos colaDespacho = new QueuePedidos();
    private final StackHistorial pilaHistorial = new StackHistorial();

    private int contadorId = 1;

    // 1. REGISTRAR
    public Pedido registrarPedido(RequestPedido req) {
        Pedido p = new Pedido(
                contadorId++,
                req.getNombreCliente(),
                req.getDescripcion(),
                req.getMonto(),
                "REGISTRADO"
        );

        listaPedidos.add(p);
        colaDespacho.enqueue(p);

        // Guardar en historial para rollback (Tipo CREAR)
        pilaHistorial.push(new Historial("CREAR", new Pedido(p)));

        return p;
    }

    // 2. LISTAR
    public List<Pedido> listarPedidos() {
        return listaPedidos.getAll();
    }

    // 3. BUSCAR
    public Pedido buscarPedido(int id) {
        return listaPedidos.findById(id);
    }

    // 4. CANCELAR
    public Pedido cancelarPedido(int id) {
        Pedido p = listaPedidos.findById(id);
        if (p != null) {
            pilaHistorial.push(new Historial("CANCELAR", new Pedido(p)));

            p.setEstado("CANCELADO");

            colaDespacho.removeById(id);
        }
        return p;
    }

    // 5. DESPACHAR
    public Pedido despacharPedido() {
        if (colaDespacho.isEmpty()) return null;

        Pedido pCola = colaDespacho.dequeue();
        // Buscar la referencia en la lista principal para actualizar estado
        Pedido pLista = listaPedidos.findById(pCola.getId());

        if (pLista != null) {
            // Guardar snapshot para rollback
            pilaHistorial.push(new Historial("DESPACHAR", new Pedido(pLista)));
            pLista.setEstado("DESPACHADO");
            return pLista;
        }
        return pCola;
    }

    // 6. ESTADISTICAS
    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> stats = new HashMap<>();
        List<Pedido> todos = listaPedidos.getAll();

        stats.put("totalPedidos", todos.size());
        stats.put("totalRegistrados", todos.stream().filter(p -> p.getEstado().equals("REGISTRADO")).count());
        stats.put("totalDespachados", todos.stream().filter(p -> p.getEstado().equals("DESPACHADO")).count());
        stats.put("totalCancelados", todos.stream().filter(p -> p.getEstado().equals("CANCELADO")).count());
        stats.put("colaPendientes", colaDespacho.getAll().size());

        return stats;
    }

    // 7. TOTAL RECURSIVO
    public double calcularTotalRecursivo() {
        return listaPedidos.calcularTotalRecursivo();
    }

    // 8. ROLLBACK
    public String rollback() {
        if (pilaHistorial.isEmpty()) return null;

        Historial h = pilaHistorial.pop();
        String tipo = h.getTipoOperacion();
        Pedido snapshot = h.getPedidoSnapshot();

        if (tipo.equals("CREAR")) {
            // Si creamos, el rollback es eliminar
            listaPedidos.removeById(snapshot.getId());
            return "Rollback CREAR: Pedido " + snapshot.getId() + " eliminado.";
        }
        else if (tipo.equals("CANCELAR") || tipo.equals("DESPACHAR")) {
            // Revertir estado
            Pedido actual = listaPedidos.findById(snapshot.getId());
            if (actual != null) {
                actual.setEstado(snapshot.getEstado());
                // Si fue despachado y hacemos rollback debería volver a la cola
                // aquí simplemente se restaura el estado.
            }
            return "Rollback " + tipo + ": Pedido " + snapshot.getId() + " restaurado a " + snapshot.getEstado();
        }

        return "Operación desconocida";
    }
}