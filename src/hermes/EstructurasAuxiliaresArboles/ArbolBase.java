/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hermes.EstructurasAuxiliaresArboles;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

/**
 *
 * @author lenovo
 */
public class ArbolBase<T> {
     
    protected static class NodoBinario <T>{
        T dato;
        NodoBinario<T> hijoIzquierdo;
        NodoBinario<T> hijoDerecho;
        
        public NodoBinario(T dato){
            this.dato = dato;
        }
    }
    
    protected NodoBinario<T> raiz = null;
    protected static NodoBinario NODO_VACIO = null;
   
    protected boolean esNodoVacio(NodoBinario<T> nodo) {
        return nodo == NODO_VACIO;
    }
    
    public boolean esArbolVacio(){
        return this.raiz == NODO_VACIO;
    }
    
    public void vaciarArbol (){
        this.raiz = NODO_VACIO;
    }
    // insertar con Recorrido por nivel
    public void insertar(T dato){
        NodoBinario<T> nodo = new NodoBinario<>(dato);
        Queue<NodoBinario<T>> colaDeNodo = new LinkedList<>();
        if (esArbolVacio()){
            this.raiz = nodo;
            return;
        }   
        colaDeNodo.add(this.raiz);
        while (!colaDeNodo.isEmpty()){
            NodoBinario<T> nodoEnTurno = colaDeNodo.poll();
            if ( esNodoVacio(nodoEnTurno.hijoIzquierdo)){
                nodoEnTurno.hijoIzquierdo = nodo;
                return;
            }else{
                colaDeNodo.add(nodoEnTurno.hijoIzquierdo);
            }
            if (esNodoVacio(nodoEnTurno.hijoDerecho)){
                nodoEnTurno.hijoDerecho = nodo;
                return;
            }else{
                colaDeNodo.add(nodoEnTurno.hijoDerecho);
            }
        }
    }
    
    public List<T> recorridoPorNivel(){
        if (esArbolVacio()){
            return new ArrayList<>();
        }
        Queue<NodoBinario<T>> cola = new  LinkedList<>();
        cola.offer(raiz);
        List<T> datosDelRecorrido  = new ArrayList<>();
        while (!cola.isEmpty()){
            NodoBinario<T> nodoActual = cola.poll();
            datosDelRecorrido.add(nodoActual.dato);
            if (!esNodoVacio(nodoActual.hijoIzquierdo)){
               cola.offer(nodoActual.hijoIzquierdo);
            }
            if (!esNodoVacio(nodoActual.hijoDerecho)){
               cola.offer(nodoActual.hijoDerecho);
            }
        }
        
        return datosDelRecorrido;
    }
   
    public List<T> recorridoPreOrden(){
        if (esArbolVacio()){
            return new ArrayList<>();
        }
        Stack<NodoBinario<T>> pila   = new Stack <>();
        pila.push(raiz);
        List<T> datosDelRecorrido = new ArrayList<>();
        while (!pila.isEmpty()){
            NodoBinario<T> nodo = pila.pop();
            datosDelRecorrido.add(nodo.dato);
            if (!esNodoVacio(nodo.hijoDerecho)){
                pila.push(nodo.hijoDerecho);
            }
            if (!esNodoVacio(nodo.hijoIzquierdo)){
                pila.push(nodo.hijoIzquierdo);
            }
        }
        
        return datosDelRecorrido;
    }
    public List<T> recorridoPreOrdenRecursivo(){
        List<T> recorrido = new ArrayList<>();
        recorridoPreOrdenRecursivo(raiz, recorrido);
        return recorrido;
    }
    private void recorridoPreOrdenRecursivo(NodoBinario<T> nodo, List<T> recorrido){
        if (esNodoVacio(nodo)){
            return;
        }
        recorrido.add(nodo.dato);
        recorridoPreOrdenRecursivo(nodo.hijoIzquierdo, recorrido);
        recorridoPreOrdenRecursivo(nodo.hijoDerecho, recorrido);    
    }
    
    public List<T> recorridoInOrdenRecursivo(){
        List<T> recorrido = new ArrayList<>();
        recorridoInOrdenRecursivo(raiz, recorrido);
        return recorrido;
    }
    private void recorridoInOrdenRecursivo(NodoBinario<T> nodo, List<T> recorrido){
        if (esNodoVacio(nodo)){
            return;
        }
        recorridoInOrdenRecursivo(nodo.hijoIzquierdo,recorrido);
        recorrido.add(nodo.dato);
        recorridoInOrdenRecursivo(nodo.hijoDerecho, recorrido); 
    }
    public List<T> recorridoPostOrdenRecursivo(){
        List<T> recorrido = new ArrayList<>();
        recorridoPostOrdenRecursivo(raiz, recorrido);
        return recorrido;
    }
    private void recorridoPostOrdenRecursivo(NodoBinario<T> nodo, List<T> recorrido){
        if (esNodoVacio(nodo)){
            return;
        }
        recorridoPostOrdenRecursivo(nodo.hijoIzquierdo,recorrido);
        recorridoPostOrdenRecursivo(nodo.hijoDerecho, recorrido); 
        recorrido.add(nodo.dato);
    }
    
    public int size (){
        return size(raiz);
    }
    private int size(NodoBinario<T> nodo){
        if (esNodoVacio(nodo)){
            return 0;
        }
        return size(nodo.hijoIzquierdo) + size(nodo.hijoDerecho) + 1;
    }
    
    public boolean esHoja(NodoBinario<T> nodo){
        return esNodoVacio(nodo.hijoIzquierdo) && esNodoVacio(nodo.hijoDerecho);
    }
    
    public int altura(){
        return altura(raiz);
    }

    private int altura(NodoBinario<T> nodo){
        if (esNodoVacio(nodo)){
            return 0;
        }
        int alturaPorIzq = altura(nodo.hijoIzquierdo);
        int alturaPorDer = altura(nodo.hijoDerecho);        
        return Math.max(alturaPorIzq, alturaPorDer) + 1;
    }
    public int nivel (){
        return altura() - 1;
    }
    public T buscar(T dato){
        return buscar(raiz, dato);
    }
    private T buscar(NodoBinario<T> nodo, T dato){
        if  (esNodoVacio(nodo)){
            return null;
        }
        if (nodo.dato.equals(dato)) return dato; 
        T resultado = buscar(nodo.hijoIzquierdo, dato);
        if (resultado != null) return resultado;
        return buscar(nodo.hijoDerecho, dato);
    }
    
    public int contarPares(){
        return contarPares(raiz);
    }
    
    private int contarPares(NodoBinario<T> nodo){
        if (esNodoVacio(nodo)) return 0;
        int yoAporto = ((Integer)nodo.dato % 2 == 0) ? 1 : 0;
        int izq = contarPares(nodo.hijoIzquierdo);
        int der = contarPares(nodo.hijoDerecho);
        return  yoAporto + izq + der;
    } 
    
    public int sumarHojas(){
        return sumarHojas(raiz);
    }
    
    private int sumarHojas(NodoBinario<T> nodo){
        if (esNodoVacio(nodo)) return 0;
        int yoAporto = (esHoja(nodo)) ? (Integer)nodo.dato : 0;
        int izq = sumarHojas(nodo.hijoIzquierdo);
        int der = sumarHojas(nodo.hijoDerecho);
        return yoAporto + izq + der;
    }
    
    public boolean esArbolLleno(){
        return esArbolLleno(raiz);
    }
    public boolean esArbolLleno(NodoBinario<T> nodo){
        if (esNodoVacio(nodo)) return true;
        
        boolean yoAporto = (esHoja(nodo) || 
                           (nodo.hijoIzquierdo != null && 
                            nodo.hijoDerecho   != null) )            
                            ? true : false;
        
        return yoAporto && esArbolLleno(nodo.hijoIzquierdo)
                        && esArbolLleno(nodo.hijoDerecho);
                        
    }
 
}

