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
public class ArbolBinarioBusqueda<T extends Comparable<T>> extends ArbolBase<T> {

    public void insertarRecursivo(T dato){
        this.raiz = insertarRecursivo(this.raiz, dato);
    }
    private NodoBinario<T> insertarRecursivo(NodoBinario<T> nodo, T dato){
        //CASO BASE
        if (nodo == NODO_VACIO){
            return (new NodoBinario<>(dato));
        } 
        //CASO GENERAL
        if (dato.compareTo(nodo.dato) < 0){
            nodo.hijoIzquierdo = insertarRecursivo(nodo.hijoIzquierdo, dato);
            return nodo;
        }else{
            nodo.hijoDerecho = insertarRecursivo(nodo.hijoDerecho, dato);
            return nodo;
        }
    }
    
    public void eliminar(T dato){
        this.raiz = eliminar(this.raiz, dato);
    }
    
    private NodoBinario<T> eliminar(NodoBinario<T> nodo, T dato){
        if (esNodoVacio(nodo)) return null;
        
        if (dato.compareTo(nodo.dato) < 0){
            nodo.hijoIzquierdo = eliminar(nodo.hijoIzquierdo, dato);
            return nodo;
        }
        if (dato.compareTo(nodo.dato) > 0){
            nodo.hijoDerecho = eliminar(nodo.hijoDerecho, dato);
            return nodo;
        }
       if (esHoja(nodo)) return null;
       if (esNodoVacio(nodo.hijoIzquierdo)) return nodo.hijoDerecho;
       if (esNodoVacio(nodo.hijoDerecho)) return nodo.hijoIzquierdo;
       
       T datoRemplazo = buscarMenor(nodo.hijoDerecho);
       nodo.hijoDerecho = eliminar(nodo.hijoDerecho, datoRemplazo);
       nodo.dato = datoRemplazo;
       return nodo;
    }
    
    public T buscarMenor(NodoBinario<T> nodo){
        if (esNodoVacio(nodo.hijoIzquierdo)){
            return nodo.dato;
        }
        return buscarMenor(nodo.hijoIzquierdo);
    }
    
    public T buscar(T dato){
        return buscar(raiz, dato);
    }
    private T buscar(NodoBinario<T> nodo, T dato){
        if (esNodoVacio(nodo)){
            return null;
        }
         
        if (dato.compareTo(nodo.dato) == 0){
            return nodo.dato;
        }
        if (dato.compareTo(nodo.dato) < 0){
            return buscar(nodo.hijoIzquierdo, dato);
        }
        
        // > 0
        return buscar(nodo.hijoDerecho, dato);
    }
    
    public T encontrarMayor(){
        return encontrarMayor(raiz);
    }
    private T encontrarMayor(NodoBinario<T> nodo){
        if (esNodoVacio(nodo.hijoDerecho)){
            return nodo.dato;
        }
       return encontrarMayor(nodo.hijoDerecho);
    }
    public T encontrarMenor(){
        return encontrarMenor(raiz);
    }
    private T encontrarMenor(NodoBinario<T> nodo){
        if (esNodoVacio(nodo.hijoIzquierdo)){
            return nodo.dato;
        }
       return encontrarMenor(nodo.hijoIzquierdo);
    }
    
    public int contarHojas(){
        return contarHojas(raiz);
    }
    private int contarHojas(NodoBinario<T> nodo){
        if (esNodoVacio(nodo)){
            return 0;
        }
        if (esHoja(nodo)){
            return 1;
        }
        int totalHojasIzquierda = contarHojas(nodo.hijoIzquierdo);
        int totalHojasDerecha = contarHojas(nodo.hijoDerecho);
        return totalHojasDerecha + totalHojasIzquierda;
    }
    
    public boolean sonIguales(ArbolBase<T> otroArbol){
        return sonIguales(raiz, otroArbol.raiz);
    }
    private boolean sonIguales( NodoBinario<T> nodoArbol, NodoBinario<T> nodoOtroArbol){
        if (esNodoVacio(nodoArbol) && !esNodoVacio(nodoOtroArbol)) return false;
        if (!esNodoVacio(nodoArbol) && esNodoVacio(nodoOtroArbol)) return false;
        if (esNodoVacio(nodoArbol) && esNodoVacio(nodoOtroArbol)) return true;
        
        return nodoArbol.dato.compareTo(nodoOtroArbol.dato) == 0
            && sonIguales(nodoArbol.hijoDerecho, nodoOtroArbol.hijoDerecho)
            && sonIguales(nodoArbol.hijoIzquierdo, nodoOtroArbol.hijoIzquierdo);
    }  
    
    //EJERCICIOS 
    
    public int contarNodosConUnHijo(){
        return contarNodosConUnHijo(raiz);
    }
    
    private int contarNodosConUnHijo(NodoBinario<T> nodo){
        if(esNodoVacio(nodo)) return 0;
        
        int yoAporto = 0;
        if (!esNodoVacio(nodo.hijoIzquierdo) && esNodoVacio(nodo.hijoDerecho)) 
            yoAporto = 1;
        if (esNodoVacio(nodo.hijoIzquierdo) && !esNodoVacio(nodo.hijoDerecho))
            yoAporto = 1;
        
        return yoAporto +
                contarNodosConUnHijo(nodo.hijoIzquierdo) +
                contarNodosConUnHijo(nodo.hijoDerecho);
        
    }
    
    public int cantidadNodosPorNivel(int elNivelBuscado){
        int nivelActual = 0;
        return cantidadNodosPorNivel(raiz, nivelActual, elNivelBuscado);
    }
    private int cantidadNodosPorNivel(NodoBinario<T> nodo, int nivelActual,
                                     int alNivelBuscado){
        if(esNodoVacio(nodo)) return 0;
        if(nivelActual == alNivelBuscado) return 1;
        
        int porIzq = cantidadNodosPorNivel(nodo.hijoIzquierdo, nivelActual + 1, alNivelBuscado);
        int porDer = cantidadNodosPorNivel(nodo.hijoDerecho, nivelActual + 1, alNivelBuscado);
        return porIzq + porDer;
    }
    
    public int nivelDelDato(T dato){
        int nivelActual = 0;
        return nivelDelDato(raiz, nivelActual, dato);
    }
    
    private int nivelDelDato(NodoBinario<T> nodo, int nivelActual , T dato){
        if (esNodoVacio(nodo)) return -1;        
        if (dato.compareTo(nodo.dato) == 0) return nivelActual;
        if (dato.compareTo(nodo.dato) > 0 ){
           return nivelDelDato(nodo.hijoDerecho, nivelActual + 1, dato);
        }
        return nivelDelDato(nodo.hijoIzquierdo, nivelActual + 1, dato);            
    }
    
    public int contarMayoresQue(T dato){
        return contarMayoresQue(raiz, dato);
    }
    
    private int contarMayoresQue(NodoBinario<T> nodo, T dato){
        if (esNodoVacio(nodo)) return 0;
        
        int yoAporto = 0; 
        if (nodo.dato.compareTo(dato) > 0){
           yoAporto = 1;
        }
        
        if (nodo.dato.compareTo(dato) <= 0){
            return  yoAporto + contarMayoresQue(nodo.hijoDerecho, dato);
        }
        return yoAporto +
               contarMayoresQue(nodo.hijoIzquierdo, dato) +
               contarMayoresQue(nodo.hijoDerecho, dato);
    }
    public int contarMenoresQue(T dato){
        return contarMenoresQue(raiz, dato);
    }
    
    private int contarMenoresQue(NodoBinario<T> nodo, T dato){
        if (esNodoVacio(nodo)) return 0;
        
        int yoAporto = 0; 
        if (nodo.dato.compareTo(dato) < 0){
           yoAporto = 1;
        }
        
        if (nodo.dato.compareTo(dato) >= 0){
            return contarMenoresQue(nodo.hijoIzquierdo, dato) + yoAporto ;
        }
        return yoAporto +
               contarMenoresQue(nodo.hijoIzquierdo, dato) +
               contarMenoresQue(nodo.hijoDerecho, dato);
    }
    
    private boolean esMayor(T dato1, T dato2){
        return dato1.compareTo(dato2) < 0;
    }
    
    public int contarEntreRango(T min, T max){
        return contarEntreRango(raiz, min, max);
    }
    
    private int contarEntreRango(NodoBinario<T> nodo, T min, T max){
        if (esNodoVacio(nodo)) return 0;
        int yoAporto = 0;
        
        if (nodo.dato.compareTo(min) >= 0 && nodo.dato.compareTo(max) <= 0){
            yoAporto = 1;
        }
        if(nodo.dato.compareTo(min) < 0){
            return  contarEntreRango(nodo.hijoDerecho, min, max);
        }
        if(nodo.dato.compareTo(max) > 0){
            return  contarEntreRango(nodo.hijoIzquierdo, min, max);
        }
        return yoAporto + contarEntreRango(nodo.hijoDerecho, min, max) 
                        + contarEntreRango(nodo.hijoIzquierdo, min, max);
    }
    
    public boolean existeRango(T min, T max){
        return existeRango(raiz, min, max);
    }
    
    private boolean existeRango(NodoBinario<T> nodo, T min, T max){
        if (esNodoVacio(nodo)) return false;
        
        
        if (nodo.dato.compareTo(min) >= 0 && nodo.dato.compareTo(max) <= 0){
            return true;
        }
        if(nodo.dato.compareTo(min) < 0){
            return  existeRango(nodo.hijoDerecho, min, max);
        }
        if(nodo.dato.compareTo(max) > 0){
            return  existeRango(nodo.hijoIzquierdo, min, max);
        }
        return existeRango(nodo.hijoDerecho, min, max) || 
               existeRango(nodo.hijoIzquierdo, min, max);
    }
    public T encontrarSucesor(T dato){
        return encontrarSucesor(raiz, dato);
    }
    private T encontrarSucesor(NodoBinario<T> nodo, T dato){
        if(esNodoVacio(nodo)) return null;
        if(nodo.dato.compareTo(dato) > 0){
            return nodo.dato;
        }
        
        if (nodo.hijoIzquierdo.dato.compareTo(dato) < 0 ){
            return encontrarSucesor(nodo.hijoDerecho, dato);
        }
        return encontrarSucesor(nodo.hijoIzquierdo, dato);
    }
    
    public T encontrarPredecesor(T dato){
        return encontrarPredecesor(raiz,dato,null);
    }
    public T encontrarPredecesor(NodoBinario<T>nodo, T dato, T candidato){
        if (esNodoVacio(nodo)) return candidato;
             
        if (nodo.dato.compareTo(dato) >= 0){
           return encontrarPredecesor(nodo.hijoIzquierdo, dato, candidato);
        }
        candidato = nodo.dato; 
        return encontrarPredecesor(nodo.hijoDerecho, dato, candidato);
    }
    
    public int sumarTodos(){
        return sumarTodos(raiz);
    }
    
    public int sumarTodos(NodoBinario<T> nodo){
        if (esNodoVacio(nodo)) return 0;
       
        return (Integer)nodo.dato + sumarTodos(nodo.hijoIzquierdo)
                                  + sumarTodos(nodo.hijoDerecho);
    }
    
    public boolean existeDato(T dato){
        return existeDato(raiz, dato);
    }
    
    public boolean existeDato(NodoBinario<T> nodo, T dato){
        if (esNodoVacio(nodo)) return false;
        
        if (nodo.dato.compareTo(dato) == 0) return true;
        if (dato.compareTo(nodo.dato) < 0){
            return existeDato(nodo.hijoIzquierdo,dato);
        }
        return existeDato(nodo.hijoDerecho,dato);
    }
    
    public int alturaDelArbol(){
        return alturaDelArbol(raiz); 
    }
    
    private int alturaDelArbol(NodoBinario<T> nodo){
        if (esNodoVacio(nodo)) return 0;
        int alturaPorIzquierda = 1 + alturaDelArbol(nodo.hijoIzquierdo);
        int alturaPorDerecha   = 1 + alturaDelArbol(nodo.hijoDerecho);
        
        if (alturaPorIzquierda > alturaPorDerecha){
            return alturaPorIzquierda;
        }
        return alturaPorDerecha;
    } 
    
    public boolean esEspejo(ArbolBase<T> otroArbol){
        return esEspejo(raiz, otroArbol.raiz);
    }
    private boolean esEspejo(NodoBinario<T> nodo1, NodoBinario<T> nodo2){
        //> se acorta si esNodoVacio(nodo1) || esNodoVacio(nodo2)
        if (esNodoVacio(nodo1) && !esNodoVacio(nodo2) ||
           !esNodoVacio(nodo1) && esNodoVacio(nodo2)){
            return false;
        }
        if (esNodoVacio(nodo1) && esNodoVacio(nodo2))
            return true;
        if (nodo1.dato.compareTo(nodo2.dato) != 0){
            return false;
        }
        return esEspejo(nodo1.hijoIzquierdo, nodo2.hijoDerecho) &&
                   esEspejo(nodo1.hijoDerecho, nodo2.hijoIzquierdo);
    } 
    
    public T K_esimoMenor(int K){
        List<T> lista= new ArrayList<>();
        lista = recorridoInOrdenRecursivo(); 
        return lista.get(K - 1);
    }
    
    public Iterable<T> tresMayores(){
        List<T> listaResultado = new ArrayList<>();
        tresMayores(raiz, listaResultado, 3);
        return listaResultado;
    }
    private void tresMayores(NodoBinario<T> nodo, List<T>listaDeResultado,
                              int capMax){
        if (esNodoVacio(nodo)) return; 
        if (listaDeResultado.size() >= capMax) return;
        
        tresMayores(nodo.hijoDerecho, listaDeResultado, capMax);
        if (listaDeResultado.size() < capMax) listaDeResultado.add(nodo.dato);
        tresMayores(nodo.hijoIzquierdo, listaDeResultado, capMax);
    }
    
    
    
}
