/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hermes.EstructurasAuxiliaresArboles;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author lenovo
 */
public abstract class ArbolMViasBase<T> {
    //NODO INTERNO
    protected static class NodoMVias<T>{
        List<T> datos;
        List<NodoMVias<T>> hijos;
        NodoMVias(int orden){
            datos = new ArrayList<>();
            hijos = new ArrayList<>();
            for (int i = 0; i < orden - 1; i++) {
                datos.add((T) DATO_VACIO);
                hijos.add(NODO_VACIO);
            }
            hijos.add(NODO_VACIO); // Un hijo mas que datos
        }

        NodoMVias(int orden, T primerDato) {
            this(orden);
            datos.set(0,primerDato);
        }    
    }
    
    // atributos
    public NodoMVias<T> raiz;
    protected int orden;
    
    protected static final NodoMVias NODO_VACIO        = null;
    protected static final Object    DATO_VACIO        = null;
    protected static final int       POSICION_INVALIDA = -1;
    protected static final int       ORDEN_MINIMO      = 3;

    protected NodoMVias<T> crearNodo(T dato){
        return new NodoMVias<>(this.orden,dato);                
    }
    
    protected boolean esNodoVacio(NodoMVias<T> nodo){
        return nodo == NODO_VACIO;
    }
    
    protected boolean esDatoVacio(T elDato){
        return elDato == DATO_VACIO;
    }
    
    protected boolean esHoja(NodoMVias<T> nodo){
        for (int i = 0; i <= nroDatosNoVacios(nodo); i++) {
            if (!esNodoVacio(nodo.hijos.get(i))){
                return false;
            }
        }
        return true;
    }
    
    protected int nroDatosNoVacios(NodoMVias<T> nodo){
        int cantidadDePosicion = 0;
        while (cantidadDePosicion < nodo.datos.size() &&
               !esDatoVacio(nodo.datos.get(cantidadDePosicion))){
            cantidadDePosicion++;
        }
        return cantidadDePosicion;
    }
    protected boolean esArbolVacio(){
        return esNodoVacio(raiz);
    }
    
    public int nroDeHojas(){
        return nroDeHojas(raiz);
    }
    
    
    private int nroDeHojas(NodoMVias<T> nodo){
        if (esArbolVacio()) return 0;
        if (esHoja(nodo))   return 1;
        int total = 0;
        for (int i = 0; i < nodo.hijos.size(); i++) {
            total += nroDeHojas(nodo.hijos.get(i));
        }
        return total;
    } 
    public int cantidadDatosVacios(){
        return  cantidadDatosVacios(raiz);
    }
    private int cantidadDatosVacios(NodoMVias<T>nodo){
        if (esNodoVacio(nodo)) return 0;
        int total = (orden - 1) - nroDatosNoVacios(nodo);
        for (int i = 0; i < nodo.hijos.size(); i++) {
            total += cantidadDatosVacios(nodo.hijos.get(i));
        }
        return total;
    }
    
    public int nodosLlenosDesdeNivel(int nivelObjetivo){
        return nodosLlenosDesdeNivel(raiz, 0, nivelObjetivo);
    }
    private int nodosLlenosDesdeNivel(NodoMVias<T> nodo, int nivelActual, int nivelObjetivo){
        if (esNodoVacio(nodo)) return 0;
        int total = 0;
        if (nivelActual >= nivelObjetivo){
            if (nroDatosNoVacios(nodo) == orden - 1){
                total += 1;
            }
        }
        for (int i = 0; i < nodo.hijos.size(); i++) {
            total += nodosLlenosDesdeNivel(nodo.hijos.get(i), nivelActual + 1, nivelObjetivo);
        }
        return total;
    }
}
