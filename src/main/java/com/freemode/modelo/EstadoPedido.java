package com.freemode.modelo;

/** Estados por los que pasa un pedido desde que el cliente lo confirma. */
public enum EstadoPedido {
    PENDIENTE,   // en la lista de cocina, nadie lo ha abierto
    EN_CURSO,    // el cocinero lo ha abierto
    LISTO        // terminado y entregado
}
