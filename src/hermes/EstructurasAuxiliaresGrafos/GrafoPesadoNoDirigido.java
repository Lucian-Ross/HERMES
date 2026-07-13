/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hermes.EstructurasAuxiliaresGrafos;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 *
 * @author lenovo
 */
public class GrafoPesadoNoDirigido<T extends Comparable<T>> extends GrafoPesado<T> {
    @Override
    public void insertarArista(T verticeOrigen, T verticeDestino, double peso){
        super.insertarArista(verticeOrigen, verticeDestino, peso);
        super.insertarArista(verticeDestino, verticeOrigen, peso);        
    }
    
    @Override
    public void insertarArista(T verticeOrigen, T verticeDestino, double peso,
                                boolean esAscensor, boolean esPuente){
        super.insertarArista(verticeOrigen, verticeDestino, peso, esAscensor, esPuente);
        super.insertarArista(verticeDestino, verticeOrigen, peso, esAscensor, esPuente);
    }

    @Override
    public void eliminarArista(T verticeOrigen, T verticeDestino){
        super.eliminarArista(verticeOrigen, verticeDestino);
        super.eliminarArista(verticeDestino, verticeOrigen);
    }   

}
