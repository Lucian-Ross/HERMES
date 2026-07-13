package hermes;

import java.time.LocalDateTime;

public class Entrega implements Comparable<Entrega> {

    private static int contadorId = 0;

    private final int            id;
    private final Nodo           nodoOrigen;
    private final Nodo           nodoDestino;
    private final double         costoTotal;
    private final LocalDateTime  momento;

    public Entrega(Nodo nodoOrigen, Nodo nodoDestino, double costoTotal) {
        this.id          = contadorId++;
        this.nodoOrigen  = nodoOrigen;
        this.nodoDestino = nodoDestino;
        this.costoTotal  = costoTotal;
        this.momento     = LocalDateTime.now();
    }

    public int           getId()          { return id; }
    public Nodo          getNodoOrigen()  { return nodoOrigen; }
    public Nodo          getNodoDestino() { return nodoDestino; }
    public double        getCostoTotal()  { return costoTotal; }
    public LocalDateTime getMomento()     { return momento; }

    @Override
    public int compareTo(Entrega otra) {
        int comparacionCosto = Double.compare(this.costoTotal, otra.costoTotal);
        if (comparacionCosto != 0) {
            return comparacionCosto;
        }
        return Integer.compare(this.id, otra.id);
    }

    @Override
    public String toString() {
        return nodoOrigen.nombre + " → " + nodoDestino.nombre +
               " (" + String.format("%.1f", costoTotal) + "m)";
    }
}