package hermes;

import hermes.EstructurasAuxiliaresArboles.ArbolBinarioBusqueda;
import java.util.ArrayList;
import java.util.List;

public class IndiceSalasPorNombre {

    private final ArbolBinarioBusqueda<EntradaPorNombre> arbol;

    public IndiceSalasPorNombre() {
        arbol = new ArbolBinarioBusqueda<>();
    }

    public void indexarTodos(Iterable<Nodo> nodos) {
        for (Nodo nodo : nodos) {
            indexarUno(nodo);
        }
    }

    public void indexarUno(Nodo nodo) {
        EntradaPorNombre existente = arbol.buscar(crearClaveDeBusqueda(nodo.nombre));
        if (existente != null) {
            existente.agregarNodo(nodo);
        } else {
            EntradaPorNombre nueva = new EntradaPorNombre(nodo.nombre);
            nueva.agregarNodo(nodo);
            arbol.insertarRecursivo(nueva);
        }
    }

    public List<Nodo> buscarPorNombre(String nombre) {
        EntradaPorNombre entrada = arbol.buscar(crearClaveDeBusqueda(nombre));
        if (entrada == null) {
            return new ArrayList<>();
        }
        return entrada.getNodos();
    }

    public boolean existeNombre(String nombre) {
        return arbol.buscar(crearClaveDeBusqueda(nombre)) != null;
    }

    public int cantidadDeNombresUnicos() {
        return arbol.size();
    }

    private EntradaPorNombre crearClaveDeBusqueda(String nombre) {
        return new EntradaPorNombre(nombre);
    }
}