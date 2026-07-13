package hermes;

import hermes.EstructurasAuxiliaresArboles.ArbolB;

public class IndiceSalas {

    private static final int ORDEN_ARBOL = 4;

    private final ArbolB<Nodo> arbol;

    public IndiceSalas() {
        arbol = new ArbolB<>(ORDEN_ARBOL);
    }

    public void indexarTodos(Iterable<Nodo> nodos) {
        for (Nodo nodo : nodos) {
            if (!existeId(nodo.id)) {
                arbol.insertar(nodo);
            }
        }
    }

    public Nodo buscarPorId(int id) {
        return arbol.buscar(crearClaveDeBusqueda(id));
    }

    public boolean existeId(int id) {
        return arbol.contiene(crearClaveDeBusqueda(id));
    }

    public int cantidadDeSalas() {
        return arbol.size();
    }

    private Nodo crearClaveDeBusqueda(int id) {
        return new Nodo(id, "", 0, 0f, 0f, 0f, Nodo.TipoZona.PASILLO);
    }
}