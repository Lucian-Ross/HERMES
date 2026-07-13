package hermes;

import hermes.EstructurasAuxiliaresGrafos.*;
import java.util.*;

public class Grafo {

    public static class Arista {
        public final int     destino;
        public final double  peso;
        public final boolean esAscensor;
        public final boolean esPuente;
        public Arista(int destino, double peso, boolean esAscensor, boolean esPuente) {
            this.destino    = destino;
            this.peso       = peso;
            this.esAscensor = esAscensor;
            this.esPuente   = esPuente;
        }
    }

    public static class ResultadoDijkstra {
        public final double[]      distancias;
        public final int[]         predecesores;
        public final List<Integer> ruta;
        public final double        costoTotal;
        public ResultadoDijkstra(double[] d, int[] p, List<Integer> r, double c) {
            distancias = d; predecesores = p; ruta = r; costoTotal = c;
        }
    }

    private final GrafoPesadoNoDirigido<Nodo> grafoInterno;

    public Grafo() {
        grafoInterno = new GrafoPesadoNoDirigido<>();
    }

    public int agregarNodo(Nodo n) {
        grafoInterno.insertarVertice(n);
        return grafoInterno.getNroVertices(n);
    }

    public void agregarArista(int o, int d, double p, boolean asc, boolean puente) {
        Nodo origen  = grafoInterno.getVerticePorNro(o);
        Nodo destino = grafoInterno.getVerticePorNro(d);
        grafoInterno.insertarArista(origen, destino, p, asc, puente);
    }
    public void agregarArista(int o, int d, double p, boolean asc) { agregarArista(o, d, p, asc, false); }
    public void agregarArista(int o, int d, double p)               { agregarArista(o, d, p, false, false); }

    public List<Nodo> getNodos() {
        List<Nodo> copia = new ArrayList<>();
        for (Nodo n : grafoInterno.getVertices()) copia.add(n);
        return copia;
    }
    public Nodo getNodo(int i)    { return grafoInterno.getVerticePorNro(i); }
    public int  size()            { return grafoInterno.cantidadDeVertices(); }

    public List<Arista> getVecinos(int i) {
        Nodo nodo = grafoInterno.getVerticePorNro(i);
        List<Arista> resultado = new ArrayList<>();
        for (AdyacenteConPeso ady : grafoInterno.getAdyacentesConPeso(nodo)) {
            resultado.add(new Arista(ady.getIndiceVertice(), ady.getPeso(),
                                      ady.esAscensor(), ady.esPuente()));
        }
        return resultado;
    }

    public ResultadoDijkstra dijkstra(int origen, int destino) {
        Dijkstra<Nodo> motor = new Dijkstra<>(grafoInterno, origen, destino);
        motor.ejecutarRecorrido();

        List<Integer> ruta = new ArrayList<>();
        double costoTotal;
        try {
            costoTotal = motor.getCostoMinimo();
            for (Nodo nodo : motor.getCaminoMinimo()) {
                ruta.add(grafoInterno.getNroVertices(nodo));
            }
        } catch (IllegalStateException sinCamino) {
            costoTotal = Double.MAX_VALUE;
        }

        double[] distancias   = new double[size()];
        int[]    predecesores = new int[size()];
        Arrays.fill(predecesores, -1);

        return new ResultadoDijkstra(distancias, predecesores, ruta, costoTotal);
    }
    // ═══════════════════════════════════════════════════════════════════════
    //  CAMPUS HERMES — 3 edificios + jardín + cafetería
    //
    //  Coordenadas X:
    //    Ala Urgencias   : x = -10 .. -1
    //    Jardín/Exterior : x = -1  ..  0  y  11 .. 14
    //    Edificio Princ. : x =  0  .. 11
    //    Torre Labs      : x = 14  .. 22
    //    Cafetería       : x =  3  ..  8  (z = 8..11, delante del jardín)
    //
    //  Y = piso * 4  (cada piso 4 m de altura)
    // ═══════════════════════════════════════════════════════════════════════
    public static Grafo crearHospital() {
        Grafo g = new Grafo();

        // ── EDIFICIO PRINCIPAL ───────────────────────────────────────────────

        // PISO 0 — Planta baja principal
        int ep0_entrada  = g.agregarNodo(new Nodo(0,  "Entrada Ppal",   0,  5.0f,  0f, 0.5f, Nodo.TipoZona.ENTRADA,       "PRINCIPAL"));
        int ep0_farmacia = g.agregarNodo(new Nodo(1,  "Farmacia",        0,  9.0f,  0f, 1.0f, Nodo.TipoZona.FARMACIA,       "PRINCIPAL"));
        int ep0_admis    = g.agregarNodo(new Nodo(2,  "Admisiones",      0,  1.8f,  0f, 4.0f, Nodo.TipoZona.ADMINISTRACION, "PRINCIPAL"));
        int ep0_ascen    = g.agregarNodo(new Nodo(3,  "Ascensor P0",     0,  5.5f,  0f, 2.8f, Nodo.TipoZona.ASCENSOR,       "PRINCIPAL"));
        int ep0_jardin   = g.agregarNodo(new Nodo(4,  "Acceso Jardín",   0,  5.5f,  0f, 5.5f, Nodo.TipoZona.JARDIN,         "EXTERIOR"));

        // PISO 1 — Cirugía
        int ep1_cirugia  = g.agregarNodo(new Nodo(5,  "Cirugía Gral",   1,  1.5f,  4f, 1.0f, Nodo.TipoZona.CIRUGIA,        "PRINCIPAL"));
        int ep1_quirof   = g.agregarNodo(new Nodo(6,  "Quirófano",       1,  4.0f,  4f, 3.5f, Nodo.TipoZona.CIRUGIA,        "PRINCIPAL"));
        int ep1_recup    = g.agregarNodo(new Nodo(7,  "Recuperación",    1,  8.5f,  4f, 3.8f, Nodo.TipoZona.CIRUGIA,        "PRINCIPAL"));
        int ep1_ascen    = g.agregarNodo(new Nodo(8,  "Ascensor P1",     1,  5.5f,  4f, 2.8f, Nodo.TipoZona.ASCENSOR,       "PRINCIPAL"));
        int ep1_puente_l = g.agregarNodo(new Nodo(9,  "Puente Urg P1",   1,  0.0f,  4f, 2.5f, Nodo.TipoZona.PUENTE,         "PRINCIPAL"));

        // PISO 2 — UCI + Radiología
        int ep2_uci      = g.agregarNodo(new Nodo(10, "UCI",             2,  1.5f,  8f, 4.0f, Nodo.TipoZona.UCI,            "PRINCIPAL"));
        int ep2_radio    = g.agregarNodo(new Nodo(11, "Radiología",      2,  4.0f,  8f, 1.0f, Nodo.TipoZona.RADIOLOGIA,     "PRINCIPAL"));
        int ep2_tomo     = g.agregarNodo(new Nodo(12, "Tomografía",      2,  8.5f,  8f, 1.2f, Nodo.TipoZona.RADIOLOGIA,     "PRINCIPAL"));
        int ep2_ascen    = g.agregarNodo(new Nodo(13, "Ascensor P2",     2,  5.5f,  8f, 2.8f, Nodo.TipoZona.ASCENSOR,       "PRINCIPAL"));
        int ep2_puente_r = g.agregarNodo(new Nodo(14, "Puente Labs P2",  2, 11.0f,  8f, 2.5f, Nodo.TipoZona.PUENTE,         "PRINCIPAL"));

        // PISO 3 — Pediatría + Cardiología
        int ep3_pediatr  = g.agregarNodo(new Nodo(15, "Pediatría",       3,  1.5f, 12f, 1.0f, Nodo.TipoZona.PEDIATRIA,      "PRINCIPAL"));
        int ep3_cardio   = g.agregarNodo(new Nodo(16, "Cardiología",     3,  8.5f, 12f, 1.0f, Nodo.TipoZona.CARDIOLOGIA,    "PRINCIPAL"));
        int ep3_espera   = g.agregarNodo(new Nodo(17, "Sala Espera",     3,  4.0f, 12f, 4.0f, Nodo.TipoZona.PASILLO,        "PRINCIPAL"));
        int ep3_ascen    = g.agregarNodo(new Nodo(18, "Ascensor P3",     3,  5.5f, 12f, 2.8f, Nodo.TipoZona.ASCENSOR,       "PRINCIPAL"));

        // PISO 4 — Dirección + Archivo
        int ep4_lab      = g.agregarNodo(new Nodo(19, "Lab Clínico",     4,  1.5f, 16f, 4.0f, Nodo.TipoZona.LABORATORIO,    "PRINCIPAL"));
        int ep4_dir      = g.agregarNodo(new Nodo(20, "Dirección",       4,  4.0f, 16f, 1.0f, Nodo.TipoZona.ADMINISTRACION, "PRINCIPAL"));
        int ep4_archivo  = g.agregarNodo(new Nodo(21, "Archivo",         4,  8.5f, 16f, 3.8f, Nodo.TipoZona.ADMINISTRACION, "PRINCIPAL"));
        int ep4_ascen    = g.agregarNodo(new Nodo(22, "Ascensor P4",     4,  5.5f, 16f, 2.8f, Nodo.TipoZona.ASCENSOR,       "PRINCIPAL"));

        // AZOTEA — Helipuerto
        int ep5_heli     = g.agregarNodo(new Nodo(23, "Helipuerto",      5,  5.5f, 20f, 2.8f, Nodo.TipoZona.HELIPUERTO,     "PRINCIPAL"));

        // ── ALA DE URGENCIAS (edificio separado, izquierda) ─────────────────
        // PISO 0
        int urg0_entr    = g.agregarNodo(new Nodo(24, "Entrada Urgenc.", 0, -7.0f,  0f, 2.5f, Nodo.TipoZona.EMERGENCIAS,    "URGENCIAS"));
        int urg0_triaje  = g.agregarNodo(new Nodo(25, "Triaje",          0, -4.5f,  0f, 1.0f, Nodo.TipoZona.EMERGENCIAS,    "URGENCIAS"));
        int urg0_trauma  = g.agregarNodo(new Nodo(26, "Trauma",          0, -4.5f,  0f, 4.0f, Nodo.TipoZona.EMERGENCIAS,    "URGENCIAS"));
        int urg0_ascen   = g.agregarNodo(new Nodo(27, "Ascensor Urg P0", 0, -2.0f,  0f, 2.5f, Nodo.TipoZona.ASCENSOR,       "URGENCIAS"));

        // PISO 1
        int urg1_uci     = g.agregarNodo(new Nodo(28, "UCI Urgencias",   1, -5.5f,  4f, 1.5f, Nodo.TipoZona.UCI,            "URGENCIAS"));
        int urg1_obs     = g.agregarNodo(new Nodo(29, "Observación",     1, -5.5f,  4f, 3.5f, Nodo.TipoZona.EMERGENCIAS,    "URGENCIAS"));
        int urg1_ascen   = g.agregarNodo(new Nodo(30, "Ascensor Urg P1", 1, -2.0f,  4f, 2.5f, Nodo.TipoZona.ASCENSOR,       "URGENCIAS"));
        int urg1_puente  = g.agregarNodo(new Nodo(31, "Puente → Ppal",   1,  0.0f,  4f, 2.5f, Nodo.TipoZona.PUENTE,         "URGENCIAS"));

        // ── TORRE DE LABORATORIOS (edificio derecho) ─────────────────────────
        // PISO 0 — acceso exterior
        int lab0_recep   = g.agregarNodo(new Nodo(32, "Recep. Labs",     0, 17.5f,  0f, 2.5f, Nodo.TipoZona.LABORATORIO,    "LABORATORIOS"));
        int lab0_ascen   = g.agregarNodo(new Nodo(33, "Ascensor Lab P0", 0, 15.5f,  0f, 2.5f, Nodo.TipoZona.ASCENSOR,       "LABORATORIOS"));

        // PISO 1
        int lab1_bioquim = g.agregarNodo(new Nodo(34, "Bioquímica",      1, 18.0f,  4f, 1.0f, Nodo.TipoZona.LABORATORIO,    "LABORATORIOS"));
        int lab1_micro   = g.agregarNodo(new Nodo(35, "Microbiología",   1, 18.0f,  4f, 4.0f, Nodo.TipoZona.LABORATORIO,    "LABORATORIOS"));
        int lab1_ascen   = g.agregarNodo(new Nodo(36, "Ascensor Lab P1", 1, 15.5f,  4f, 2.5f, Nodo.TipoZona.ASCENSOR,       "LABORATORIOS"));
        int lab1_puente  = g.agregarNodo(new Nodo(37, "Puente → Ppal",   1, 14.0f,  4f, 2.5f, Nodo.TipoZona.PUENTE,         "LABORATORIOS"));

        // PISO 2
        int lab2_patol   = g.agregarNodo(new Nodo(38, "Patología",       2, 18.0f,  8f, 1.0f, Nodo.TipoZona.LABORATORIO,    "LABORATORIOS"));
        int lab2_banco   = g.agregarNodo(new Nodo(39, "Banco de Sangre", 2, 18.0f,  8f, 4.0f, Nodo.TipoZona.LABORATORIO,    "LABORATORIOS"));
        int lab2_ascen   = g.agregarNodo(new Nodo(40, "Ascensor Lab P2", 2, 15.5f,  8f, 2.5f, Nodo.TipoZona.ASCENSOR,       "LABORATORIOS"));
        int lab2_puente  = g.agregarNodo(new Nodo(41, "Puente → Ppal",   2, 14.0f,  8f, 2.5f, Nodo.TipoZona.PUENTE,         "LABORATORIOS"));

        // ── EXTERIOR ─────────────────────────────────────────────────────────
        int ext_jardin   = g.agregarNodo(new Nodo(42, "Jardín Terap.",   0,  5.5f,  0f, 8.0f, Nodo.TipoZona.JARDIN,         "EXTERIOR"));
        int ext_cafe     = g.agregarNodo(new Nodo(43, "Cafetería",       0,  5.5f,  0f,11.0f, Nodo.TipoZona.CAFETERIA,      "EXTERIOR"));

        // ════════════════════════════════════════════════════════════════════
        //  ARISTAS — EDIFICIO PRINCIPAL
        // ════════════════════════════════════════════════════════════════════

        // Piso 0
        g.agregarArista(ep0_entrada,  ep0_farmacia, 4.2);
        g.agregarArista(ep0_entrada,  ep0_admis,    3.8);
        g.agregarArista(ep0_entrada,  ep0_ascen,    2.5);
        g.agregarArista(ep0_farmacia, ep0_ascen,    4.0);
        g.agregarArista(ep0_admis,    ep0_ascen,    4.5);
        g.agregarArista(ep0_ascen,    ep0_jardin,   3.0);

        // Piso 1
        g.agregarArista(ep1_cirugia,  ep1_quirof,   4.2);
        g.agregarArista(ep1_quirof,   ep1_recup,    5.0);
        g.agregarArista(ep1_cirugia,  ep1_ascen,    4.5);
        g.agregarArista(ep1_quirof,   ep1_ascen,    2.0);
        g.agregarArista(ep1_recup,    ep1_ascen,    4.0);
        g.agregarArista(ep1_ascen,    ep1_puente_l, 5.5);

        // Piso 2
        g.agregarArista(ep2_uci,      ep2_radio,    4.5);
        g.agregarArista(ep2_radio,    ep2_tomo,     5.0);
        g.agregarArista(ep2_uci,      ep2_ascen,    4.5);
        g.agregarArista(ep2_radio,    ep2_ascen,    2.0);
        g.agregarArista(ep2_tomo,     ep2_ascen,    3.5);
        g.agregarArista(ep2_ascen,    ep2_puente_r, 5.5);

        // Piso 3
        g.agregarArista(ep3_pediatr,  ep3_cardio,   7.5);
        g.agregarArista(ep3_pediatr,  ep3_ascen,    4.5);
        g.agregarArista(ep3_cardio,   ep3_ascen,    4.0);
        g.agregarArista(ep3_espera,   ep3_ascen,    2.5);
        g.agregarArista(ep3_pediatr,  ep3_espera,   4.0);
        g.agregarArista(ep3_cardio,   ep3_espera,   5.0);

        // Piso 4
        g.agregarArista(ep4_lab,      ep4_dir,      4.5);
        g.agregarArista(ep4_dir,      ep4_archivo,  5.0);
        g.agregarArista(ep4_lab,      ep4_ascen,    4.5);
        g.agregarArista(ep4_dir,      ep4_ascen,    2.0);
        g.agregarArista(ep4_archivo,  ep4_ascen,    3.8);

        // Ascensores verticales — Edificio Principal
        g.agregarArista(ep0_ascen, ep1_ascen, 6.0, true);
        g.agregarArista(ep1_ascen, ep2_ascen, 6.0, true);
        g.agregarArista(ep2_ascen, ep3_ascen, 6.0, true);
        g.agregarArista(ep3_ascen, ep4_ascen, 6.0, true);
        g.agregarArista(ep4_ascen, ep5_heli,  6.0, true);

        // ════════════════════════════════════════════════════════════════════
        //  ARISTAS — ALA URGENCIAS
        // ════════════════════════════════════════════════════════════════════

        // Piso 0
        g.agregarArista(urg0_entr,   urg0_triaje,  3.0);
        g.agregarArista(urg0_entr,   urg0_trauma,  3.5);
        g.agregarArista(urg0_triaje, urg0_trauma,  3.0);
        g.agregarArista(urg0_triaje, urg0_ascen,   3.5);
        g.agregarArista(urg0_trauma, urg0_ascen,   3.0);

        // Piso 1
        g.agregarArista(urg1_uci,    urg1_obs,     3.0);
        g.agregarArista(urg1_uci,    urg1_ascen,   4.0);
        g.agregarArista(urg1_obs,    urg1_ascen,   4.0);
        g.agregarArista(urg1_ascen,  urg1_puente,  2.5);

        // Ascensor vertical Urgencias
        g.agregarArista(urg0_ascen, urg1_ascen, 6.0, true);

        // ════════════════════════════════════════════════════════════════════
        //  ARISTAS — TORRE LABORATORIOS
        // ════════════════════════════════════════════════════════════════════

        // Piso 0
        g.agregarArista(lab0_recep,  lab0_ascen,   2.5);

        // Piso 1
        g.agregarArista(lab1_bioquim, lab1_micro,  3.5);
        g.agregarArista(lab1_bioquim, lab1_ascen,  3.0);
        g.agregarArista(lab1_micro,   lab1_ascen,  3.0);
        g.agregarArista(lab1_ascen,   lab1_puente, 2.0);

        // Piso 2
        g.agregarArista(lab2_patol,  lab2_banco,   3.5);
        g.agregarArista(lab2_patol,  lab2_ascen,   3.0);
        g.agregarArista(lab2_banco,  lab2_ascen,   3.0);
        g.agregarArista(lab2_ascen,  lab2_puente,  2.0);

        // Ascensores verticales — Torre Labs
        g.agregarArista(lab0_ascen, lab1_ascen, 6.0, true);
        g.agregarArista(lab1_ascen, lab2_ascen, 6.0, true);

        // ════════════════════════════════════════════════════════════════════
        //  PUENTES INTER-EDIFICIO
        // ════════════════════════════════════════════════════════════════════

        // Puente Urgencias ↔ Edificio Principal (Piso 1)
        g.agregarArista(urg1_puente, ep1_puente_l, 4.0, false, true);

        // Puente Edificio Principal ↔ Torre Labs (Piso 1)
        g.agregarArista(ep2_puente_r, lab2_puente, 4.0, false, true);

        // Puente Edificio Principal ↔ Torre Labs (Piso 2) — segundo puente
        // reutilizamos lab1_puente con arista al ascensor P2 del principal
        g.agregarArista(ep1_puente_l, lab1_puente, 18.0, false, true); // paso largo nivel 1

        // ════════════════════════════════════════════════════════════════════
        //  EXTERIOR — Jardín y Cafetería
        // ════════════════════════════════════════════════════════════════════

        g.agregarArista(ep0_jardin,  ext_jardin,   3.0);
        g.agregarArista(ext_jardin,  ext_cafe,     3.5);
        // Cafetería también accesible desde entrada urgencias exterior
        g.agregarArista(urg0_entr,   ext_jardin,   9.0);
        // Acceso a Labs desde jardín (a pie por exterior)
        g.agregarArista(ext_jardin,  lab0_recep,  12.0);

        return g;
    }
}