Proyecto Integrador – Versión Avanzada
API “FastFood-Service” (Servicio de Gestión de Pedidos de Comida)
------------------------------------------------------------------

1. DESCRIPCIÓN GENERAL DEL PROYECTO
-----------------------------------
Desarrollar un servicio REST con Spring Boot llamado “FastFood-Service” que permita gestionar pedidos de comida rápida.

El servicio NO debe usar base de datos. Toda la información se manejará en memoria usando ESTRUCTURAS DE DATOS PROPIAS:

- Una lista simplemente enlazada (SinglyLinkedList) para almacenar los pedidos.
- Una cola (Queue) para manejar la atención de pedidos en orden de llegada.
- Una pila (Stack) para llevar un historial de operaciones y permitir un “rollback” (deshacer la última acción).
- Un método recursivo para calcular el monto total acumulado de los pedidos.

El proyecto debe estar estructurado al menos en:
- package controller (o controllers)
- package service (o services)
- package model (o entities / dto)
- package datastructures (para las estructuras propias: lista, cola, pila)

NO se permite usar las colecciones de Java (ArrayList, LinkedList, Stack, Queue, etc.) como estructura PRINCIPAL para almacenar pedidos. Solo se pueden usar arreglos simples como apoyo interno para implementar sus propias estructuras.


2. MODELO DE DATOS DEL PEDIDO
-----------------------------
Definir una clase Pedido con al menos los siguientes atributos:

- int id
- String nombreCliente
- String descripcion
- double monto
- String estado

El campo “estado” puede tomar valores como:
- "REGISTRADO"
- "EN_PREPARACION"
- "DESPACHADO"
- "CANCELADO"

Se sugiere usar un DTO para las peticiones (por ejemplo, PedidoRequest) y otro para las respuestas (PedidoResponse), o reutilizar la misma clase cuidando no exponer datos internos de más.


3. ESTRUCTURAS DE DATOS PROPIAS
-------------------------------

3.1. Lista simplemente enlazada (SinglyLinkedList)
- Debe ser una implementación propia para almacenar TODOS los pedidos existentes en el sistema.
- Operaciones mínimas:
  - void add(Pedido pedido)             // Agregar al final
  - Pedido findById(int id)             // Buscar por id
  - boolean removeById(int id)          // Eliminar por id
  - int size()                          // Número de elementos
  - método para recorrer los pedidos

3.2. Cola (Queue) de pedidos por despachar
- Implementación propia, por ejemplo con arreglo circular o con nodos.
- Contendrá solo los pedidos que estén en estado "REGISTRADO" o "EN_PREPARACION" y que estén pendientes de despachar.
- Operaciones mínimas:
  - void enqueue(Pedido pedido)
  - Pedido dequeue()
  - boolean isEmpty()

3.3. Pila (Stack) para historial (Rollback)
- Implementación propia.
- Se usará para guardar las operaciones realizadas, de forma que sea posible “deshacer” la última.
- Cada elemento de la pila puede ser una clase HistorialOperacion que contenga:
  - String tipoOperacion (por ejemplo: "CREAR", "CANCELAR", "DESPACHAR")
  - Pedido pedidoAntes
  - Pedido pedidoDespues
- Operaciones mínimas:
  - void push(HistorialOperacion op)
  - HistorialOperacion pop()
  - boolean isEmpty()


4. FUNCIONALIDADES OBLIGATORIAS
-------------------------------

4.1. Registrar un nuevo pedido
--------------------------------
Método HTTP: POST
Endpoint: /api/pedidos

Descripción:
- Registra un nuevo pedido en el sistema.
- El pedido se agrega a:
  - La lista simplemente enlazada de pedidos.
  - La cola de pedidos por despachar.
- Por defecto, el estado del pedido debe ser "REGISTRADO".
- Se debe generar un id único (por ejemplo, incremental).

Request (JSON de ejemplo):
{
  "nombreCliente": "Juan Pérez",
  "descripcion": "Hamburguesa doble con papas",
  "monto": 150.0
}

Response (JSON de ejemplo):
{
  "id": 1,
  "nombreCliente": "Juan Pérez",
  "descripcion": "Hamburguesa doble con papas",
  "monto": 150.0,
  "estado": "REGISTRADO"
}

Validaciones:
- nombreCliente no debe ser nulo ni vacío.
- descripcion no debe ser nula ni vacía.
- monto debe ser mayor a 0.
- En caso de error de validación, regresar código 400 (Bad Request) con un mensaje claro.

Operaciones internas:
- Crear un nuevo Pedido.
- Insertarlo en la lista.
- Encolarlo en la cola de pendientes.
- Registrar la operación en la pila de historial como tipo "CREAR".


4.2. Listar todos los pedidos
-----------------------------
Método HTTP: GET
Endpoint: /api/pedidos

Descripción:
- Devuelve la lista completa de pedidos registrados en el sistema.
- Debe leer todos los elementos de la lista simplemente enlazada.

Response (JSON de ejemplo):
[
  {
    "id": 1,
    "nombreCliente": "Juan Pérez",
    "descripcion": "Hamburguesa doble con papas",
    "monto": 150.0,
    "estado": "REGISTRADO"
  },
  {
    "id": 2,
    "nombreCliente": "María López",
    "descripcion": "Pizza grande",
    "monto": 220.0,
    "estado": "DESPACHADO"
  }
]

En caso de no haber pedidos, puede devolver lista vacía [] con código 200.


4.3. Consultar un pedido por id
-------------------------------
Método HTTP: GET
Endpoint: /api/pedidos/{id}

Descripción:
- Busca y devuelve un pedido específico por su id.

Response (JSON de ejemplo, éxito):
{
  "id": 1,
  "nombreCliente": "Juan Pérez",
  "descripcion": "Hamburguesa doble con papas",
  "monto": 150.0,
  "estado": "REGISTRADO"
}

Casos de error:
- Si el pedido no existe, devolver código 404 (Not Found) y un mensaje indicando que no se encontró el pedido.


4.4. Cancelar un pedido por id
------------------------------
Método HTTP: DELETE
Endpoint: /api/pedidos/{id}

Descripción:
- Cambia el estado del pedido a "CANCELADO".
- Debe eliminarlo de la cola de pendientes si se encontraba ahí.
- No necesariamente se borra de la lista principal (eso queda a decisión de diseño, pero se recomienda que siga apareciendo en la lista con estado "CANCELADO").

Response (JSON de ejemplo, éxito):
{
  "mensaje": "Pedido cancelado correctamente",
  "pedido": {
    "id": 1,
    "nombreCliente": "Juan Pérez",
    "descripcion": "Hamburguesa doble con papas",
    "monto": 150.0,
    "estado": "CANCELADO"
  }
}

Casos de error:
- Si el pedido no existe, devolver 404.
- Registrar la operación en la pila de historial como tipo "CANCELAR", guardando el estado antes y después.


4.5. Despachar el siguiente pedido (uso de Queue)
-------------------------------------------------
Método HTTP: POST
Endpoint: /api/pedidos/despachar

Descripción:
- Toma el siguiente pedido en la cola (dequeue).
- Cambia su estado a "DESPACHADO".
- Actualiza la información del pedido en la lista principal.

Response (JSON de ejemplo, éxito):
{
  "mensaje": "Pedido despachado correctamente",
  "pedido": {
    "id": 1,
    "nombreCliente": "Juan Pérez",
    "descripcion": "Hamburguesa doble con papas",
    "monto": 150.0,
    "estado": "DESPACHADO"
  }
}

Casos de error:
- Si la cola está vacía, devolver 400 o 409 con un mensaje indicando que no hay pedidos por despachar.
- Registrar la operación en la pila de historial como tipo "DESPACHAR".


4.6. Obtener estadísticas de pedidos
------------------------------------
Método HTTP: GET
Endpoint: /api/pedidos/estadisticas

Descripción:
Regresa estadísticas básicas sobre los pedidos, como:
- totalPedidos: número total de pedidos en la lista
- totalMonto: suma de montos de todos los pedidos (puede usar el método recursivo)
- totalRegistrados
- totalDespachados
- totalCancelados

Response (JSON de ejemplo):
{
  "totalPedidos": 5,
  "totalMonto": 850.0,
  "totalRegistrados": 2,
  "totalDespachados": 2,
  "totalCancelados": 1
}


4.7. Cálculo recursivo del monto total
--------------------------------------
Método HTTP: GET
Endpoint: /api/pedidos/total-recursivo

Descripción:
- Debe invocar un método recursivo que recorra la estructura de la lista y calcule el monto total de todos los pedidos.
- No se permite usar ciclos for/while en el método principal de cálculo; el recorrido debe ser recursivo.

Response (JSON de ejemplo):
{
  "totalMontoRecursivo": 850.0
}


4.8. Rollback de la última operación (uso de Stack)
---------------------------------------------------
Método HTTP: POST
Endpoint: /api/pedidos/rollback

Descripción:
- Debe deshacer la última operación registrada en la pila de historial.
- Casos posibles según el tipoOperacion del elemento en el tope de la pila:
  - "CREAR": eliminar el pedido creado (como si nunca hubiera existido).
  - "CANCELAR": regresar el pedido a su estado anterior (por ejemplo, de "CANCELADO" a "REGISTRADO").
  - "DESPACHAR": regresar el pedido a su estado anterior y volver a agregarlo a la cola de pendientes si es necesario.
- Se debe actualizar tanto la lista principal como la estructura correspondiente (cola).

Response (JSON de ejemplo, éxito):
{
  "mensaje": "Rollback realizado correctamente",
  "operacionRevertida": "DESPACHAR",
  "pedido": {
    "id": 1,
    "nombreCliente": "Juan Pérez",
    "descripcion": "Hamburguesa doble con papas",
    "monto": 150.0,
    "estado": "REGISTRADO"
  }
}

Casos de error:
- Si la pila de historial está vacía, devolver 400 o 409 con un mensaje indicando que no hay operaciones para revertir.
