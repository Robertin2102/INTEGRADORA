package com.example.integradora.controller;

import com.example.integradora.dto.ErrorResponse;
import com.example.integradora.dto.RequestPedido;
import com.example.integradora.model.Pedido;
import com.example.integradora.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService service;

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody RequestPedido request) {
        try {
            if (request == null || request.getNombreCliente() == null || request.getNombreCliente().isBlank()
                    || request.getDescripcion() == null || request.getDescripcion().isBlank()
                    || request.getMonto() <= 0) {

                ErrorResponse error = new ErrorResponse();
                error.setCodigo("Solicitud inválida");
                error.setDetalle("Datos faltantes o invalidos");
                return ResponseEntity.badRequest().body(error);
            }

            Pedido creado = service.registrarPedido(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setCodigo("Error interno");
            error.setDetalle(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping
    public ResponseEntity<?> listarTodos() {
        try {
            return ResponseEntity.ok(service.listarPedidos());
        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setCodigo("Error interno");
            error.setDetalle(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable int id) {
        try {
            Pedido pedido = service.buscarPedido(id);
            if (pedido == null) {
                ErrorResponse error = new ErrorResponse();
                error.setCodigo("No encontrado");
                error.setDetalle("No existe un pedido con id " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            return ResponseEntity.ok(pedido);
        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setCodigo("Error interno");
            error.setDetalle(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelarPorId(@PathVariable int id) {
        try {
            Pedido pedido = service.cancelarPedido(id);
            if (pedido == null) {
                ErrorResponse error = new ErrorResponse();
                error.setCodigo("No encontrado");
                error.setDetalle("No existe un pedido con id " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            Map<String, Object> resp = new HashMap<>();
            resp.put("mensaje", "Pedido cancelado correctamente");
            resp.put("pedido", pedido);
            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setCodigo("Error interno");
            error.setDetalle(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/despachar")
    public ResponseEntity<?> despachar() {
        try {
            Pedido pedido = service.despacharPedido();
            if (pedido == null) {
                ErrorResponse error = new ErrorResponse();
                error.setCodigo("Cola vacía");
                error.setDetalle("No hay pedidos pendientes de despacho");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            Map<String, Object> resp = new HashMap<>();
            resp.put("mensaje", "Pedido despachado");
            resp.put("pedido", pedido);
            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setCodigo("Error interno");
            error.setDetalle(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/estadisticas")
    public ResponseEntity<?> estadisticas() {
        try {
            return ResponseEntity.ok(service.obtenerEstadisticas());
        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setCodigo("Error interno");
            error.setDetalle(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/total-recursivo")
    public ResponseEntity<?> totalRecursivo() {
        try {
            double total = service.calcularTotalRecursivo();
            Map<String, Object> resp = new HashMap<>();
            resp.put("total", total);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setCodigo("Error interno");
            error.setDetalle(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/rollback")
    public ResponseEntity<?> obtenerRollback() {
        try {
            Object resultado = service.rollback();
            if (resultado == null) {
                ErrorResponse error = new ErrorResponse();
                error.setCodigo("Sin historial");
                error.setDetalle("No hay operaciones para deshacer");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            Map<String, Object> resp = new HashMap<>();
            resp.put("mensaje", "Rollback ejecutado");
            resp.put("resultado", resultado);
            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setCodigo("Error interno");
            error.setDetalle(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

}
