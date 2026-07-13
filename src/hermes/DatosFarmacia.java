package hermes;

public class DatosFarmacia {
    public static void crearFarmacia(Grafo grafo, CatalogoFarmacia catalogo) {
        Nodo farmacia   = grafo.getNodo(1);   // Farmacia, piso 0
        Nodo labClinico = grafo.getNodo(19);  // Lab Clínico, piso 4

        catalogo.agregarMedicamento(new Medicamento("MED-001", "Paracetamol 500mg",   120, farmacia,   "Bagó"));
        catalogo.agregarMedicamento(new Medicamento("MED-002", "Ibuprofeno 400mg",     85, farmacia,   "Bagó"));
        catalogo.agregarMedicamento(new Medicamento("MED-003", "Amoxicilina 500mg",    40, farmacia,   "Roemmers"));
        catalogo.agregarMedicamento(new Medicamento("MED-004", "Insulina NPH",         15, labClinico, "Novo Nordisk"));
        catalogo.agregarMedicamento(new Medicamento("MED-005", "Suero Fisiológico 1L", 60, labClinico, "Baxter"));
        catalogo.agregarMedicamento(new Medicamento("MED-006", "Morfina 10mg/ml",       8, farmacia,   "Roemmers"));
    }
}