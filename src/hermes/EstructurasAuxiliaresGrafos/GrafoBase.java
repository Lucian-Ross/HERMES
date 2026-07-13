/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hermes.EstructurasAuxiliaresGrafos;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 *
 * @author lenovo
 */
public class GrafoBase<T extends Comparable<T>> {

    protected List<T> listaAdyacencia;
    protected List<List<Integer>> listaArista;
    protected static final int NRO_VERTICE_INVALIDO = -1;

    public GrafoBase() {
        listaAdyacencia = new ArrayList<>();  //Lista de vertices
        listaArista     = new ArrayList<>();  //lidta de listas de adyacencia (índice)
    }

    public GrafoBase(Iterable<T> vertices) {
        this();
        for (T unVertice : vertices) {
            insertarVertice(unVertice);
        }
    }

    public void validarVertice(T unVertice) {
        if (unVertice == null) {
            throw new NullPointerException("Se recibió un vértice null");
        }
        if (getNroVertices(unVertice) == NRO_VERTICE_INVALIDO) {
            throw new IllegalArgumentException("El vértice no existe: " + unVertice);
        }
    }

    public boolean existeVertice(T unVertice) {
        if (unVertice == null) {
            return false;
        }
        return getNroVertices(unVertice) != NRO_VERTICE_INVALIDO;
    }

    public int getNroVertices(T unVertice) {
        for (int posicion = 0; posicion < listaAdyacencia.size(); posicion++) {
            T verticeEnTurno = listaAdyacencia.get(posicion);
            if (verticeEnTurno.compareTo(unVertice) == 0) {
                return posicion;
            }
        }

        return NRO_VERTICE_INVALIDO;
    }

    public void insertarVertice(T unVertice) {
        if (unVertice == null) {
            throw new NullPointerException("El vértice no puede ser null");
        }
        if (getNroVertices(unVertice) != NRO_VERTICE_INVALIDO) {
            throw new IllegalArgumentException("El vértice ya existe: " + unVertice);
        }
        listaAdyacencia.add(unVertice);
        List<Integer> listaDeAdyacencia = new ArrayList<>();
        listaArista.add(listaDeAdyacencia);
    }

    public void insertarArista(T verticeOrigen, T verticeDestino) {
        validarVertice(verticeOrigen);
        validarVertice(verticeDestino);
        if (existeAdyacencia(verticeOrigen, verticeDestino)) {
            throw new IllegalArgumentException("La arista ya existe");
        }
        int nroVerticeOrigen  = getNroVertices(verticeOrigen);
        int nroVerticeDestino = getNroVertices(verticeDestino);
        
        List<Integer> adyacentesDelOrigen = listaArista.get(nroVerticeOrigen);
        adyacentesDelOrigen.add(nroVerticeDestino);
    }

    public boolean existeAdyacencia(T verticeOrigen, T verticeDestino) {
        validarVertice(verticeOrigen);
        validarVertice(verticeDestino);
        int nroVerticeOrigen  = getNroVertices(verticeOrigen);
        int nroVerticeDestino = getNroVertices(verticeDestino);
        
        List<Integer> adyacentesDelOrigen = listaArista.get(nroVerticeOrigen);
        return adyacentesDelOrigen.contains(nroVerticeDestino);
    }

    public void eliminarVertice(T unVertice) {
        validarVertice(unVertice);
        int nroVerticeAEliminar = getNroVertices(unVertice);
       
        // 1. Eliminar vértice
        listaAdyacencia.remove(nroVerticeAEliminar);
        listaArista.remove(nroVerticeAEliminar);
        
        // 2. Actualizar conexiones
        for (List<Integer> listaDeConexiones : listaArista) {
            listaDeConexiones.remove(Integer.valueOf(nroVerticeAEliminar));
            for (int posicion = 0; posicion < listaDeConexiones.size(); posicion++) {
                if (listaDeConexiones.get(posicion) > nroVerticeAEliminar ){
                    int verticeDestino = listaDeConexiones.get(posicion);
                    listaDeConexiones.set(posicion, verticeDestino -1);
                }
            }        
        }
    }

    public void eliminarArista(T verticeOrigen, T verticeDestino) {
        validarVertice(verticeOrigen);
        validarVertice(verticeDestino);
        if (!existeAdyacencia(verticeOrigen, verticeDestino)) {
            throw new IllegalArgumentException("La arista no existe");
        }
        int nroVerticeOrigen  = getNroVertices(verticeOrigen);
        int nroVerticeDestino = getNroVertices(verticeDestino);
        listaArista.get(nroVerticeOrigen).remove(Integer.valueOf(nroVerticeDestino));
    }

    public int cantidadDeVertices() {
        return listaAdyacencia.size();
    }

    public int cantidadDeAristas() {
        int total = 0;
        for (List<Integer> listaDeAristas : listaArista) {
            total += listaDeAristas.size();
        }
        return total;
    }
    
    public Iterable<T> getVertices(){
        List<T> copiaVertice = new ArrayList<>();
        for (T unVertice : listaAdyacencia) {
            copiaVertice.add(unVertice);
        }
        return copiaVertice;
    }
    
    public Iterable<T> adyacentesDelVertice(T unVertice){
        validarVertice(unVertice);
        int indiceVertice = getNroVertices(unVertice);
        List<T> listaDeVerticesAdyacentes = new LinkedList<>();
        List<Integer> listaDeIndicesVecinos = listaArista.get(indiceVertice);
    
        for (Integer indiceDeVecino : listaDeIndicesVecinos) {
            T datoRealDelVecino = listaAdyacencia.get(indiceDeVecino);
            listaDeVerticesAdyacentes.add(datoRealDelVecino);
        }
    
        return listaDeVerticesAdyacentes;
    }
    
    public int gradoDelVertice(T unVertice){
        validarVertice(unVertice);
        int nroDeVertice = getNroVertices(unVertice);
        List<Integer> adyacentesDelVertice = listaArista.get(nroDeVertice);
        
        return adyacentesDelVertice.size();
    }
    
    public T getVerticePorNro(int nroVertice){
        if (nroVertice < 0 || nroVertice >= listaAdyacencia.size()) {
             throw new IndexOutOfBoundsException("Número de vértice inválido: " + nroVertice);
        }
        return listaAdyacencia.get(nroVertice);
    }
    
    
    //PRACTICANDO PARA EXAMEN
      
        //
    
    public boolean sePuedeLLegar(GrafoBase<T> elGrafo,T verticeOrigen, T verticeDestino){
        elGrafo.validarVertice(verticeOrigen);
        elGrafo.validarVertice(verticeDestino);
        int n = elGrafo.cantidadDeVertices();
        ControlMarcados marcados = new ControlMarcados(n);
        recorrido(elGrafo, verticeOrigen, verticeDestino, marcados); 
        
        int posDestino = elGrafo.getNroVertices(verticeDestino);
        return marcados.getValorXPos(posDestino);
    }
    private void recorrido (GrafoBase<T> elGrafo,T verticeOrigen, T verticeDestino,
                            ControlMarcados marcados){
        
        Iterable<T> adyacentes = elGrafo.adyacentesDelVertice(verticeOrigen);
        int posDestino = getNroVertices(verticeDestino);
        int posOrigen  = getNroVertices(verticeOrigen);
        marcados.marcarVertice(posOrigen);
        for (T vecino : adyacentes) {
            int posVecino = elGrafo.getNroVertices(vecino);
            
            if (!marcados.estaVerticeMarcado(posVecino) && !marcados.estaVerticeMarcado(posDestino)){
                recorrido(elGrafo, vecino, verticeDestino, marcados);
            }
        }     
    }    
    
    
}
