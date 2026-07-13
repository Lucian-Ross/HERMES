/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hermes.EstructurasAuxiliaresGrafos;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author HP
 */
public class Dijkstra<T extends Comparable<T>> extends ControlMarcados {
    private GrafoPesado<T> elGrafo;
    private Costos costos;
    private Predecesores predecesores;
    private int origen;
    private int destino;
    private boolean yaEjecutado;    
    private boolean exito;

    public Dijkstra(GrafoPesado<T> elGrafo, int origen, int destino){
        super(elGrafo.cantidadDeVertices());
        this.elGrafo = elGrafo;
        this.origen = origen;
        this.destino = destino;
        this.costos = new Costos(elGrafo.cantidadDeVertices(), origen);
        this.predecesores = new Predecesores(elGrafo.cantidadDeVertices());
    }

    public void ejecutarRecorrido(){
        int n = elGrafo.cantidadDeVertices();
        while (true) {
            int elegido = obtenerNoMarcadoDeMenorCosto(n);
            if (elegido == -1 || costos.getCosto(elegido) == Costos.INFINITO) {
                exito = false;
                break;
            }
            marcarVertice(elegido);
            if (elegido == destino) {
                exito = true;
                break;
            }
            T verticeElegido = elGrafo.getVerticePorNro(elegido);
            Iterable<T> vecinos = elGrafo.adyacentesDelVertice(verticeElegido);
            for (T vecino : vecinos) {
                int posVecino = elGrafo.getNroVertices(vecino);
                if (estaVerticeMarcado(posVecino)) {
                    continue;
                }
                double peso = elGrafo.getPeso(verticeElegido, vecino);
                double costoNuevo = costos.getCosto(elegido) + peso;
                if (costos.getCosto(posVecino) > costoNuevo) {
                    costos.setCosto(posVecino, costoNuevo);
                    predecesores.setPredecesor(posVecino, elegido);
                }
            }
        }
        yaEjecutado = true;
    }

    private int obtenerNoMarcadoDeMenorCosto(int n){
        int elegido = -1;
        double minimo = Costos.INFINITO;
        for (int i = 0; i < n; i++) {
            if (!estaVerticeMarcado(i) && costos.getCosto(i) < minimo) {
                minimo = costos.getCosto(i);
                elegido = i;
            }
        }
        return elegido;
    }

    public double getCostoMinimo(){
        if (!yaEjecutado) {
            throw new IllegalStateException("Todavía no se ejecutó el recorrido");
        }
        if (!exito) {
            throw new IllegalStateException("No existe camino entre el origen y el destino");
        }
        return costos.getCosto(destino);
    }

    public List<T> getCaminoMinimo(){
        if (!yaEjecutado) {
            throw new IllegalStateException("Todavía no se ejecutó el recorrido");
        }
        if (!exito) {
            throw new IllegalStateException("No existe camino entre el origen y el destino");
        }
        List<T> camino = new ArrayList<>();
        int actual = destino;
        while (actual != Predecesores.SIN_PREDECESOR) {
            camino.add(0, elGrafo.getVerticePorNro(actual));
            actual = predecesores.getPredecesor(actual);
        }
        return camino;
    }
}
