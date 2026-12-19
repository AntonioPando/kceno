package com.kceno.compra;

import com.kceno.inventario.ExistenciaResponse;

import java.util.List;

/** La lista tal como queda y las existencias que se han creado en la despensa. */
public record PasarADespensaResponse(ListaCompraResponse lista, List<ExistenciaResponse> existencias) {
}
