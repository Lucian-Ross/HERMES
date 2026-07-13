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
public class GrafoPesado<T extends Comparable<T>> extends GrafoBase<T> {
   
    protected List<List<AdyacenteConPeso>> listaAristasConPeso;
    
    public GrafoPesado(Iterable<T> vertices){
        super(vertices);
    }
    public GrafoPesado(){
        super();
        listaAristasConPeso = new ArrayList<>();
    }
    
    @Override
    public void insertarVertice(T unVertice){
        super.insertarVertice(unVertice);
        List<AdyacenteConPeso> listaDeAdyacentes = new ArrayList<>();
        listaAristasConPeso.add(listaDeAdyacentes);
    }
    @Override
    public Iterable<T> adyacentesDelVertice(T unVertice) {
        validarVertice(unVertice);
        int indiceVertice = getNroVertices(unVertice);
        List<T> listaDeVerticesAdyacentes = new LinkedList<>();

        for (AdyacenteConPeso adyacente : listaAristasConPeso.get(indiceVertice)) {
            T datoRealDelVecino = listaAdyacencia.get(adyacente.getIndiceVertice());
            listaDeVerticesAdyacentes.add(datoRealDelVecino);
        }

        return listaDeVerticesAdyacentes;
    }
    /*public void insertarArista(T verticeOrigen, T verticeDestino, double peso){
        super.validarVertice(verticeOrigen);
        super.validarVertice(verticeDestino);
        int nroVerticeOrigen  = super.getNroVertices(verticeOrigen);
        int nroVerticeDestino = super.getNroVertices(verticeDestino);
        AdyacenteConPeso nuevoAdyacente = new AdyacenteConPeso(nroVerticeDestino, peso);
        listaAristasConPeso.get(nroVerticeOrigen).add(nuevoAdyacente);    
    }*/

   public void insertarArista(T verticeOrigen, T verticeDestino, double peso){
        insertarArista(verticeOrigen, verticeDestino, peso, false, false);
    }

    public void insertarArista(T verticeOrigen, T verticeDestino, double peso,
                                boolean esAscensor, boolean esPuente){
        super.validarVertice(verticeOrigen);
        super.validarVertice(verticeDestino);
        int nroVerticeOrigen  = super.getNroVertices(verticeOrigen);
        int nroVerticeDestino = super.getNroVertices(verticeDestino);
        AdyacenteConPeso nuevoAdyacente = new AdyacenteConPeso(nroVerticeDestino, peso);
        nuevoAdyacente.setEsAscensor(esAscensor);
        nuevoAdyacente.setEsPuente(esPuente);
        listaAristasConPeso.get(nroVerticeOrigen).add(nuevoAdyacente);
    }

    public List<AdyacenteConPeso> getAdyacentesConPeso(T unVertice){
        validarVertice(unVertice);
        int indiceVertice = getNroVertices(unVertice);
        return listaAristasConPeso.get(indiceVertice);
    }
    
    @Override
    public void eliminarArista(T verticeOrigen, T verticeDestino){
        super.validarVertice(verticeOrigen);
        super.validarVertice(verticeDestino);
        int nroVerticeOrigen  = super.getNroVertices(verticeOrigen);
        int nroVerticeDestino = super.getNroVertices(verticeDestino);
        AdyacenteConPeso aEliminar = new AdyacenteConPeso(nroVerticeDestino);
        listaAristasConPeso.get(nroVerticeOrigen).remove(aEliminar);        
    }
    
    public double getPeso(T verticeOrigen, T verticeDestino){
        super.validarVertice(verticeOrigen);
        super.validarVertice(verticeDestino);
        int nroVerticeOrigen  = super.getNroVertices(verticeOrigen);
        int nroVerticeDestino = super.getNroVertices(verticeDestino);
        
        // 1. Buscar el adyacente
        for (AdyacenteConPeso adyacente : listaAristasConPeso.get(nroVerticeOrigen)) {
            if (adyacente.getIndiceVertice() == nroVerticeDestino){
                return adyacente.getPeso();
            }
        }
        
        // 2. No existe la arista
        return -1; //NO EXISTE LA ARISTA
    }
    
    @Override
    public int cantidadDeAristas(){
        int total = 0;
        for (List<AdyacenteConPeso> lista : listaAristasConPeso) {
            total += lista.size();
        }
        
        return total;    
    }

    public int verticeGradoDeEntrada(T unVertice){
        super.validarVertice(unVertice);
        int indiceVertice   = super.getNroVertices(unVertice);
        int gradoEntrada = 0;
        for (List<AdyacenteConPeso> lista : listaAristasConPeso){
            for ( AdyacenteConPeso ady : lista) {
                if (ady.getIndiceVertice() == indiceVertice){
                    gradoEntrada++;
                }
            }
        }
        
        return gradoEntrada;
    }
    
    public int verticeGradoDeSalida(T unVertice){
        super.validarVertice(unVertice);
        int nroVertice = super.getNroVertices(unVertice);
        return listaAristasConPeso.get(nroVertice).size();
    }
    
   
    
        @Override
    public boolean existeAdyacencia(T verticeOrigen, T verticeDestino){
        validarVertice(verticeOrigen);
        validarVertice(verticeDestino);
        int nroVerticeOrigen = getNroVertices(verticeOrigen);
        int nroVerticeDestino = getNroVertices(verticeDestino);

        for (AdyacenteConPeso adyacente : listaAristasConPeso.get(nroVerticeOrigen)) {
            if (adyacente.getIndiceVertice() == nroVerticeDestino){
                return true;
            }
        }
        return false;
    }
}

