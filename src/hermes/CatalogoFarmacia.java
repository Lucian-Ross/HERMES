package hermes;

import hermes.EstructurasAuxiliaresArboles.ArbolB;
import java.util.List;

public class CatalogoFarmacia {

    private static final int ORDEN_ARBOL = 4;

    private final ArbolB<Medicamento> arbol;

    public CatalogoFarmacia() {
        arbol = new ArbolB<>(ORDEN_ARBOL);
    }

    public void agregarMedicamento(Medicamento medicamento) {
        if (!existeMedicamento(medicamento)) {
            arbol.insertar(medicamento);
        }
    }

    public Medicamento buscarPorCodigo(String codigo) {
        return arbol.buscar(crearClaveDeBusqueda(codigo));
    }

    public boolean existeCodigo(String codigo) {
        return arbol.contiene(crearClaveDeBusqueda(codigo));
    }

    public boolean existeMedicamento(Medicamento medicamento) {
        return existeCodigo(medicamento.getCodigo());
    }

    public int cantidadDeMedicamentos() {
        return arbol.size();
    }
    
    public List<Medicamento> listarTodos() {
        return arbol.recorridoEnInOrden();
    }

    private Medicamento crearClaveDeBusqueda(String codigo) {
        return new Medicamento(codigo, "", 0, null, "");
    }
    public boolean descontarStock(String codigo, int cantidad) {
        Medicamento medicamento = buscarPorCodigo(codigo);
        if (medicamento == null || medicamento.getStock() < cantidad) {
            return false;
        }
        medicamento.setStock(medicamento.getStock() - cantidad);
        return true;
    }  
    public boolean eliminarMedicamento(String codigo) {
        if (!existeCodigo(codigo)) {
            return false;
        }
        arbol.eliminar(crearClaveDeBusqueda(codigo));
        return true;
    } 
}