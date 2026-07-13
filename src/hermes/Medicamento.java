package hermes;

public class Medicamento implements Comparable<Medicamento> {

    private final String codigo;
    private final String nombre;
    private int          stock;
    private final Nodo   nodoUbicacion;
    private final String proveedor;

    public Medicamento(String codigo, String nombre, int stock, Nodo nodoUbicacion, String proveedor) {
        this.codigo        = codigo;
        this.nombre        = nombre;
        this.stock         = stock;
        this.nodoUbicacion = nodoUbicacion;
        this.proveedor     = proveedor;
    }

    public String getCodigo()        { return codigo; }
    public String getNombre()        { return nombre; }
    public int    getStock()         { return stock; }
    public Nodo   getNodoUbicacion() { return nodoUbicacion; }
    public String getProveedor() { return proveedor; }

    public void setStock(int stock) { this.stock = stock; }

    @Override
    public int compareTo(Medicamento otro) {
        return this.codigo.compareTo(otro.codigo);
    }

    @Override
    public String toString() {
        String ubicacion = (nodoUbicacion != null) ? nodoUbicacion.nombre : "sin ubicación";
        return "[" + codigo + "] " + nombre + " (stock: " + stock + ", prov: " + proveedor + ") — " + ubicacion;
    }
}