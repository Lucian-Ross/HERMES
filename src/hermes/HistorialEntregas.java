package hermes;

import hermes.EstructurasAuxiliaresArboles.ArbolBinarioBusqueda;
import java.util.List;

public class HistorialEntregas {

    private final ArbolBinarioBusqueda<Entrega> arbol;

    public HistorialEntregas() {
        arbol = new ArbolBinarioBusqueda<>();
    }

    public void registrarEntrega(Nodo origen, Nodo destino, double costoTotal) {
        Entrega entrega = new Entrega(origen, destino, costoTotal);
        arbol.insertarRecursivo(entrega);
    }

    public int cantidadDeEntregas() {
        return arbol.size();
    }

    public List<Entrega> listarTodas() {
        return arbol.recorridoInOrdenRecursivo();
    }

    public Iterable<Entrega> tresEntregasMasCaras() {
        return arbol.tresMayores();
    }

    public Entrega entregaMasBarata() {
        if (arbol.esArbolVacio()) {
            throw new IllegalStateException("Todavía no hay entregas registradas");
        }
        return arbol.encontrarMenor();
    }

    public Entrega entregaMasCara() {
        if (arbol.esArbolVacio()) {
            throw new IllegalStateException("Todavía no hay entregas registradas");
        }
        return arbol.encontrarMayor();
    }

    public int entregasEntreCosto(double costoMinimo, double costoMaximo) {
        int contador = 0;
        for (Entrega entrega : arbol.recorridoInOrdenRecursivo()) {
            if (entrega.getCostoTotal() >= costoMinimo && entrega.getCostoTotal() <= costoMaximo) {
                contador++;
            }
        }
        return contador;
    }

    public Entrega kEsimaMasBarata(int k) {
        int total = cantidadDeEntregas();
        if (k < 1 || k > total) {
            throw new IllegalArgumentException(
                "No existe la entrega " + k + "° más barata; solo hay " + total + " entregas registradas");
        }
        return arbol.K_esimoMenor(k);
    }
}