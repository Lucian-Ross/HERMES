package hermes;

import java.util.ArrayList;
import java.util.List;

public class EntradaPorNombre implements Comparable<EntradaPorNombre> {

    private final String    nombre;
    private final List<Nodo> nodos;

    public EntradaPorNombre(String nombre) {
        this.nombre = nombre;
        this.nodos  = new ArrayList<>();
    }

    public String    getNombre() { return nombre; }
    public List<Nodo> getNodos() { return nodos; }

    public void agregarNodo(Nodo nodo) {
        nodos.add(nodo);
    }

    @Override
    public int compareTo(EntradaPorNombre otra) {
        return this.nombre.compareTo(otra.nombre);
    }
}