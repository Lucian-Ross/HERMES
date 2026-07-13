package hermes.EstructurasAuxiliaresArboles;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

public class ArbolB<T extends Comparable<T>> extends ArbolMViasBase<T>
        implements IArbolBase<T> {

    public ArbolB() {
        super.orden = ORDEN_MINIMO;
    }

    public ArbolB(int orden) {
        if (orden < ORDEN_MINIMO) {
            throw new IllegalArgumentException(
                    "Orden del arbol debe de ser al menos " + ORDEN_MINIMO
            );
        }
        super.orden = orden;
    }

    // Métodos de capacidad del nodo (privados, para uso interno)
    protected int getNroMaximoDeHijo() {
        return orden;
    }

    protected int getNroMaximoDeDatos() {
        return orden - 1;
    }

    private int getNroMinimoDeDatos() {
        return getNroMaximoDeDatos() / 2;
    }

    private int getNroMinimoDeHijo() {
        return getNroMaximoDeDatos() + 1;
    }

    @Override
    public void insertar(T datoAInsertar) {
        if (datoAInsertar == null) {
            throw new IllegalArgumentException("El árbol no acepta datos nulos");
        }
        if (esArbolVacio()) {
            raiz = crearNodo(datoAInsertar);
        } else {
            NodoMVias<T> nodoActual = raiz;
            Stack<NodoMVias<T>> pilaDeNodos = new Stack<>(); // para recordar
            // los nodos por donde fuimos bajando hasta llegar a una hoja
            do {
                int posDelDatoEnNodo = obtenerPosicionDeDatoEnNodo(nodoActual, datoAInsertar);
                if (posDelDatoEnNodo != POSICION_INVALIDA) {
                    throw new IllegalStateException("Dato ya existe en el árbol");
                }
                if (esHoja(nodoActual)) {
                    if (!estanLosDatosLlenos(nodoActual)) {
                        insertarDatoOrdenadoEnElNodo(nodoActual, datoAInsertar);
                    } else {
                        dividirYEmpujar(nodoActual, pilaDeNodos, datoAInsertar, NODO_VACIO);
                    }
                    nodoActual = NODO_VACIO;
                } else {
                    int posPorDondeBajar = obtenerPosicionPorDondeBajar(
                            nodoActual, datoAInsertar
                    );
                    pilaDeNodos.push(nodoActual);
                    nodoActual = nodoActual.hijos.get(posPorDondeBajar);
                }
            } while (!esNodoVacio(nodoActual));
        }
    }

    @Override
    public void eliminar(T datoAEliminar) {
        if (datoAEliminar == null) {
            throw new IllegalArgumentException("El árbol no permite datos nulos");
        }
        NodoMVias<T> nodoActual = raiz;
        Stack<NodoMVias<T>> pilaDeNodos = new Stack<>();
        NodoMVias<T> nodoDelDatoAEliminar = NODO_VACIO;
        int posDelDatoAEliminar = POSICION_INVALIDA;

        while (!esNodoVacio(nodoActual)) {
            int posDelDatoEnNodo = obtenerPosicionDeDatoEnNodo(nodoActual, datoAEliminar);
            if (posDelDatoEnNodo != POSICION_INVALIDA) {
                nodoDelDatoAEliminar = nodoActual;
                posDelDatoAEliminar = posDelDatoEnNodo;
                nodoActual = NODO_VACIO;
            } else {
                int posPorDondeBajar = obtenerPosicionPorDondeBajar(
                        nodoActual, datoAEliminar
                );
                pilaDeNodos.push(nodoActual);
                nodoActual = nodoActual.hijos.get(posPorDondeBajar);
            }
        }

        if (esNodoVacio(nodoDelDatoAEliminar)) {
            throw new IllegalStateException("Dato no está en el árbol");
        }

        if (esHoja(nodoDelDatoAEliminar)) {
            eliminarDatoDePosicion(nodoDelDatoAEliminar, posDelDatoAEliminar); // to do
            if (nroDatosNoVacios(nodoDelDatoAEliminar) < getNroMinimoDeDatos()) {
                prestarseOFusionarse(nodoDelDatoAEliminar, pilaDeNodos); // to do
            }
        } else { // no es hoja el nodo del dato a eliminar
            pilaDeNodos.push(nodoDelDatoAEliminar);
            NodoMVias<T> nodoDelPredecesor = obtenerNodoDelPredecesor(
                    nodoDelDatoAEliminar.hijos.get(posDelDatoAEliminar), pilaDeNodos // to do
            );
            T datoPredecesor = nodoDelPredecesor.datos.get(
                    nroDatosNoVacios(nodoDelPredecesor) - 1
            );
            nodoDelPredecesor.datos.set(nroDatosNoVacios(nodoDelPredecesor) - 1,
                    (T) DATO_VACIO);
            nodoDelDatoAEliminar.datos.set(posDelDatoAEliminar, datoPredecesor);
            if (nroDatosNoVacios(nodoDelPredecesor) < getNroMinimoDeDatos()) {
                prestarseOFusionarse(nodoDelPredecesor, pilaDeNodos); // to do
            }
        }
    }

    @Override
    public T buscar(T datoABuscar) {
        if (datoABuscar == null) {
            throw new IllegalArgumentException("En el árbol no hay datos nulos");
        }
        NodoMVias<T> nodoActual = raiz;
        while (!esNodoVacio(nodoActual)) {
            int posDelDatoEnNodo = obtenerPosicionDeDatoEnNodo(nodoActual, datoABuscar);
            if (posDelDatoEnNodo != POSICION_INVALIDA) {
                return nodoActual.datos.get(posDelDatoEnNodo);
            }
            if (esHoja(nodoActual)) {
                nodoActual = NODO_VACIO;
            } else {
                int posPorDondeBajar = obtenerPosicionPorDondeBajar(
                        nodoActual, datoABuscar
                );
                nodoActual = nodoActual.hijos.get(posPorDondeBajar);
            }
        }
        return null;
    }

    protected int obtenerPosicionDeDatoEnNodo(NodoMVias<T> nodo, T elDato) {
        for (int i = 0; i < nroDatosNoVacios(nodo); i++) {
            if (nodo.datos.get(i).compareTo(elDato) == 0) {
                return i;
            }
        }
         return POSICION_INVALIDA;
    }

    @Override
    public boolean contiene(T dato) {
        return buscar(dato) != null;
    }

    @Override
    public int size() {
        return recorridoEnInOrden().size();
    }

    private int size2(NodoMVias<T> nodoActual) {
        if (esNodoVacio(nodoActual)) {
            return 0;
        }
        int cantNodos = 0;
        for (int i = 0; i < orden; i++) {
            int cantNodosDelHijo = size2(nodoActual.hijos.get(i));
            cantNodos += cantNodosDelHijo;
        }
        return cantNodos + 1;
    }

    @Override
    public int altura() {
        return altura(raiz);
    }

    private int altura(NodoMVias<T> nodoActual) {
        if (esNodoVacio(nodoActual)) {
            return 0;
        }
        int alturaMayor = 0;
        for (int i = 0; i <= nroDatosNoVacios(nodoActual); i++) {
            int alturaDeUnHijo = altura(nodoActual.hijos.get(i));
            if (alturaDeUnHijo > alturaMayor) {
                alturaMayor = alturaDeUnHijo;
            }
        }
        return alturaMayor + 1;
    }

    @Override
    public void vaciar() {
        raiz = ArbolMViasBase.NODO_VACIO;
    }

    @Override
    public boolean esArbolVacio() {
        return esNodoVacio(raiz);
    }

    @Override
    public int nivel() {
        return 0;
    }

    @Override
    public List<T> recorridoEnInOrden() {
        List<T> recorrido = new ArrayList<>();
        recorridoEnInOrden(this.raiz, recorrido);
        return recorrido;
    }

    private void recorridoEnInOrden(ArbolMViasBase.NodoMVias<T> nodoActual,
            List<T> recorrido) {
        if (esNodoVacio(nodoActual)) {
            return;
        }
        for (int i = 0; i < nroDatosNoVacios(nodoActual); i++) {
            recorridoEnInOrden(nodoActual.hijos.get(i), recorrido);
            T datoActual = nodoActual.datos.get(i);
            recorrido.add(datoActual);
        }
        recorridoEnInOrden(nodoActual.hijos.get(nroDatosNoVacios(nodoActual)), recorrido);
    }

    private void recorridoEnInOrden2(ArbolMViasBase.NodoMVias<T> nodoActual,
            List<T> recorrido) {
        if (esNodoVacio(nodoActual)) {
            return;
        }
        for (int i = 0; i < orden - 1; i++) {
            recorridoEnInOrden2(nodoActual.hijos.get(i), recorrido);
            T datoActual = nodoActual.datos.get(i);
            if (!esDatoVacio(datoActual)) {
                recorrido.add(datoActual);
            }
        }
        recorridoEnInOrden2(nodoActual.hijos.get(orden - 1), recorrido);
    }

    @Override
    public List<T> recorridoEnPreOrden() {
        List<T> recorrido = new ArrayList<>();
        recorridoEnPreOrden(this.raiz, recorrido);
        return recorrido;
    }

    private void recorridoEnPreOrden(ArbolMViasBase.NodoMVias<T> nodoActual,
            List<T> recorrido) {
        if (esNodoVacio(nodoActual)) {
            return;
        }
        for (int i = 0; i < nroDatosNoVacios(nodoActual); i++) {
            T datoActual = nodoActual.datos.get(i);
            recorrido.add(datoActual);
            recorridoEnPreOrden(nodoActual.hijos.get(i), recorrido);
        }
        recorridoEnPreOrden(nodoActual.hijos.get(nroDatosNoVacios(nodoActual)), recorrido);
    }

    @Override
    public List<T> recorridoEnPostOrden() {
        List<T> recorrido = new ArrayList<>();
        recorridoEnPostOrden(this.raiz, recorrido);
        return recorrido;
    }

    private void recorridoEnPostOrden(ArbolMViasBase.NodoMVias<T> nodoActual,
            List<T> recorrido) {
        if (esNodoVacio(nodoActual)) {
            return;
        }
        recorridoEnPostOrden(nodoActual.hijos.get(0), recorrido);
        for (int i = 0; i < nroDatosNoVacios(nodoActual); i++) {
            recorridoEnPostOrden(nodoActual.hijos.get(i + 1), recorrido);
            T datoActual = nodoActual.datos.get(i);
            recorrido.add(datoActual);
        }
    }

    @Override
    public List<T> recorridoPorNiveles() {
        List<T> recorrido = new ArrayList<>();
        if (!this.esArbolVacio()) {
            Queue<ArbolMViasBase.NodoMVias<T>> colaDeNodos = new LinkedList<>();
            colaDeNodos.offer(raiz);
            do {
                ArbolMViasBase.NodoMVias<T> nodoEnTurno = colaDeNodos.poll(); // retiro de la cola
                for (int i = 0; i < super.nroDatosNoVacios(nodoEnTurno); i++) {
                    recorrido.add(nodoEnTurno.datos.get(i)); // visito
                    if (!this.esNodoVacio(nodoEnTurno.hijos.get(i))) {
                        colaDeNodos.offer(nodoEnTurno.hijos.get(i));
                    }
                }
                if (!this.esNodoVacio(nodoEnTurno.hijos.get(nroDatosNoVacios(nodoEnTurno)))) {
                    colaDeNodos.offer(nodoEnTurno.hijos.get(nroDatosNoVacios(nodoEnTurno)));
                }
            } while (!colaDeNodos.isEmpty());
        }
        return recorrido;
    }

    private boolean estanLosDatosLlenos(NodoMVias<T> nodo) {
        return nroDatosNoVacios(nodo) == getNroMaximoDeDatos();
    }

    protected int obtenerPosicionPorDondeBajar(NodoMVias<T> nodo, T elDato) {
        int posicion = 0;
        while (posicion < nroDatosNoVacios(nodo)
                && elDato.compareTo(nodo.datos.get(posicion)) > 0) {
            posicion++;
        }
        return posicion;
    }

    private void insertarDatoOrdenadoEnElNodo(NodoMVias<T> nodo, T datoAInsertar) {
        int posicion = nroDatosNoVacios(nodo) - 1;
        while (posicion >= 0
                && datoAInsertar.compareTo(nodo.datos.get(posicion)) < 0) {
            nodo.datos.set(posicion + 1, nodo.datos.get(posicion));
            posicion--;
        }
        nodo.datos.set(posicion + 1, datoAInsertar);
    }

    private void dividirYEmpujar(NodoMVias<T> nodoLleno, Stack<NodoMVias<T>> pilaDeNodos,
            T datoAInsertar, NodoMVias<T> hijoDerecho) {
        // Crear lista temporal con todos los datos + el nuevo, ordenados
        List<T> datosTemp = new ArrayList<>();
        List<NodoMVias<T>> hijosTemp = new ArrayList<>();

        hijosTemp.add(nodoLleno.hijos.get(0));
        boolean insertado = false;
        for (int i = 0; i < nroDatosNoVacios(nodoLleno); i++) {
            if (!insertado && datoAInsertar.compareTo(nodoLleno.datos.get(i)) < 0) {
                datosTemp.add(datoAInsertar);
                hijosTemp.add(hijoDerecho);
                insertado = true;
            }
            datosTemp.add(nodoLleno.datos.get(i));
            hijosTemp.add(nodoLleno.hijos.get(i + 1));
        }
        if (!insertado) {
            datosTemp.add(datoAInsertar);
            hijosTemp.add(hijoDerecho);
        }

        // El dato del medio sube
        int posMedio = datosTemp.size() / 2;
        T datoQueSube = datosTemp.get(posMedio);

        // Nodo izquierdo (el mismo nodoLleno, se limpia y se rellena)
        for (int i = 0; i < nodoLleno.datos.size(); i++) {
            nodoLleno.datos.set(i, (T) DATO_VACIO);
            nodoLleno.hijos.set(i, NODO_VACIO);
        }
        nodoLleno.hijos.set(nodoLleno.hijos.size() - 1, NODO_VACIO);

        for (int i = 0; i < posMedio; i++) {
            nodoLleno.datos.set(i, datosTemp.get(i));
            nodoLleno.hijos.set(i, hijosTemp.get(i));
        }
        nodoLleno.hijos.set(posMedio, hijosTemp.get(posMedio));

        // Nodo derecho (nuevo)
        NodoMVias<T> nodoDerecho = crearNodo(datosTemp.get(posMedio + 1));
        nodoDerecho.hijos.set(0, hijosTemp.get(posMedio + 1));
        for (int i = posMedio + 1; i < datosTemp.size(); i++) {
            nodoDerecho.datos.set(i - posMedio - 1, datosTemp.get(i));
            nodoDerecho.hijos.set(i - posMedio, hijosTemp.get(i + 1));
        }

        // El datoQueSube sube al padre
        if (pilaDeNodos.isEmpty()) {
            // Era la raiz, nueva raiz
            NodoMVias<T> nuevaRaiz = crearNodo(datoQueSube);
            nuevaRaiz.hijos.set(0, nodoLleno);
            nuevaRaiz.hijos.set(1, nodoDerecho);
            raiz = nuevaRaiz;
        } else {
            //por si el bug aparece dentro del examen para otros compañeros 
            
            NodoMVias<T> nodoPadre = pilaDeNodos.pop();
            if (!estanLosDatosLlenos(nodoPadre)) {
                insertarDatoOrdenadoEnElNodo(nodoPadre, datoQueSube);
                int pos = obtenerPosicionDeDatoEnNodo(nodoPadre, datoQueSube);

                // Correr los hijos desde el final hasta pos+2, un lugar a la derecha,
                // para no pisar al hijo que ya estaba en esa posición
                for (int i = nroDatosNoVacios(nodoPadre); i > pos + 1; i--) {
                    nodoPadre.hijos.set(i, nodoPadre.hijos.get(i - 1));
                }
                nodoPadre.hijos.set(pos + 1, nodoDerecho);
            } else {
                dividirYEmpujar(nodoPadre, pilaDeNodos, datoQueSube, nodoDerecho);
            }
        }
    }

    private void eliminarDatoDePosicion(NodoMVias<T> nodo, int posicion) {
        for (int i = posicion; i < nroDatosNoVacios(nodo) - 1; i++) {
            nodo.datos.set(i, nodo.datos.get(i + 1));
        }
        nodo.datos.set(nroDatosNoVacios(nodo) - 1, (T) DATO_VACIO);
    }

    private NodoMVias<T> obtenerNodoDelPredecesor(NodoMVias<T> nodoActual,
            Stack<NodoMVias<T>> pilaDeNodos) {
        while (!esHoja(nodoActual)) {
            pilaDeNodos.push(nodoActual);
            nodoActual = nodoActual.hijos.get(nroDatosNoVacios(nodoActual));
        }
        return nodoActual;
    }

    private void prestarseOFusionarse(NodoMVias<T> nodoDeficiente,
            Stack<NodoMVias<T>> pilaDeNodos) {
        if (pilaDeNodos.isEmpty()) {
            return;
        }

        NodoMVias<T> nodoPadre = pilaDeNodos.pop();

        // Encontrar posicion del nodoDeficiente en el padre
        int posEnPadre = 0;
        while (posEnPadre <= nroDatosNoVacios(nodoPadre)
                && nodoPadre.hijos.get(posEnPadre) != nodoDeficiente) {
            posEnPadre++;
        }

        // Intentar prestarse del hermano derecho
        if (posEnPadre < nroDatosNoVacios(nodoPadre)) {
            NodoMVias<T> hermanoDerecho = nodoPadre.hijos.get(posEnPadre + 1);
            if (nroDatosNoVacios(hermanoDerecho) > getNroMinimoDeDatos()) {
                // Rotar izquierda
                T datoDelPadre = nodoPadre.datos.get(posEnPadre);
                nodoDeficiente.datos.set(nroDatosNoVacios(nodoDeficiente), datoDelPadre);
                nodoPadre.datos.set(posEnPadre, hermanoDerecho.datos.get(0));
                nodoDeficiente.hijos.set(nroDatosNoVacios(nodoDeficiente),
                        hermanoDerecho.hijos.get(0));
                eliminarDatoDePosicion(hermanoDerecho, 0);
                hermanoDerecho.hijos.remove(0);
                hermanoDerecho.hijos.add(NODO_VACIO);
                return;
            }
        }

        // Intentar prestarse del hermano izquierdo
        if (posEnPadre > 0) {
            NodoMVias<T> hermanoIzquierdo = nodoPadre.hijos.get(posEnPadre - 1);
            if (nroDatosNoVacios(hermanoIzquierdo) > getNroMinimoDeDatos()) {
                // Rotar derecha
                T datoDelPadre = nodoPadre.datos.get(posEnPadre - 1);
                // Hacer espacio en nodoDeficiente
                for (int i = nroDatosNoVacios(nodoDeficiente); i > 0; i--) {
                    nodoDeficiente.datos.set(i, nodoDeficiente.datos.get(i - 1));
                }
                nodoDeficiente.datos.set(0, datoDelPadre);
                int ultHermano = nroDatosNoVacios(hermanoIzquierdo);
                nodoPadre.datos.set(posEnPadre - 1, hermanoIzquierdo.datos.get(ultHermano - 1));
                nodoDeficiente.hijos.set(0, hermanoIzquierdo.hijos.get(ultHermano));
                eliminarDatoDePosicion(hermanoIzquierdo, ultHermano - 1);
                return;
            }
        }

        // Fusionarse
        NodoMVias<T> hermano;
        int posDatoFusion;
        if (posEnPadre < nroDatosNoVacios(nodoPadre)) {
            hermano = nodoPadre.hijos.get(posEnPadre + 1);
            posDatoFusion = posEnPadre;
        } else {
            hermano = nodoDeficiente;
            nodoDeficiente = nodoPadre.hijos.get(posEnPadre - 1);
            posDatoFusion = posEnPadre - 1;
        }

        // Bajar dato del padre al nodoDeficiente
        nodoDeficiente.datos.set(nroDatosNoVacios(nodoDeficiente),
                nodoPadre.datos.get(posDatoFusion));
        // Copiar datos del hermano al nodoDeficiente
        int base = nroDatosNoVacios(nodoDeficiente) + 1;
        for (int i = 0; i < nroDatosNoVacios(hermano); i++) {
            nodoDeficiente.datos.set(base + i, hermano.datos.get(i));
            nodoDeficiente.hijos.set(base + i, hermano.hijos.get(i));
        }
        nodoDeficiente.hijos.set(base + nroDatosNoVacios(hermano),
                hermano.hijos.get(nroDatosNoVacios(hermano)));

        // Eliminar dato del padre y el puntero al hermano
        eliminarDatoDePosicion(nodoPadre, posDatoFusion);
        nodoPadre.hijos.set(posDatoFusion + 1, NODO_VACIO);

        if (nodoPadre == raiz && nroDatosNoVacios(nodoPadre) == 0) {
            raiz = nodoDeficiente;
        } else if (nroDatosNoVacios(nodoPadre) < getNroMinimoDeDatos()) {
            prestarseOFusionarse(nodoPadre, pilaDeNodos);
        }
    }
    
    
}
