package hermes;

public class Nodo implements Comparable<Nodo> {
    public final int id;
    public final String nombre;
    public final int piso;
    public final float x, y, z;
    public final TipoZona tipo;
    public final String edificio;

    public enum TipoZona {
        ENTRADA,
        EMERGENCIAS,
        CIRUGIA,
        UCI,
        FARMACIA,
        RADIOLOGIA,
        PEDIATRIA,
        CARDIOLOGIA,
        LABORATORIO,
        ADMINISTRACION,
        ASCENSOR,
        PASILLO,
        PUENTE,
        HELIPUERTO,
        JARDIN,
        CAFETERIA
    }

    public Nodo(int id, String nombre, int piso, float x, float y, float z,
                TipoZona tipo, String edificio) {
        this.id       = id;
        this.nombre   = nombre;
        this.piso     = piso;
        this.x        = x;
        this.y        = y;
        this.z        = z;
        this.tipo     = tipo;
        this.edificio = edificio;
    }

    public Nodo(int id, String nombre, int piso, float x, float y, float z, TipoZona tipo) {
        this(id, nombre, piso, x, y, z, tipo, "PRINCIPAL");
    }

    @Override
    public int compareTo(Nodo otro) {
        return Integer.compare(this.id, otro.id);
    }

    
    @Override
    public String toString() {
        return "[" + edificio.charAt(0) + "|P" + piso + "] " + nombre;
    }
}