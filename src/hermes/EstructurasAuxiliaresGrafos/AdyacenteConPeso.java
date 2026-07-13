/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hermes.EstructurasAuxiliaresGrafos;

/**
 *
 * @author lenovo
 */
public class AdyacenteConPeso implements Comparable<AdyacenteConPeso> {
    
    private int indiceVertice;
    private double peso;

    // ESTOS DE ACA SON ATRIBUTOS ADICIONALES QUE SE AGREGO A LA CLASE PARA QUE FUNCIONE CON HERMES
    private boolean esAscensor;
    private boolean esPuente;

    public AdyacenteConPeso(int vertice) {
        this.indiceVertice = vertice;
    }

    public AdyacenteConPeso(int vertice, double peso) {
        this.indiceVertice = vertice;
        this.peso = peso;
    }

    public int getIndiceVertice() {
        return indiceVertice;
    }

    public void setIndiceVertice(int vertice) {
        this.indiceVertice = vertice;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }
    
    public boolean esAscensor() {
        return esAscensor;
    }

    public void setEsAscensor(boolean esAscensor) {
        this.esAscensor = esAscensor;
    }

    public boolean esPuente() {
        return esPuente;
    }

    public void setEsPuente(boolean esPuente) {
        this.esPuente = esPuente;
    }

    @Override
    public int compareTo(AdyacenteConPeso otroAdyacente) {
        Integer esteVertice = this.indiceVertice;
        Integer otroVertice = otroAdyacente.indiceVertice;
        return esteVertice.compareTo(otroVertice);
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 67 * hash + this.indiceVertice;
        return hash;
    }

    @Override
    public boolean equals(Object otro) {
        if (otro == null) return false;
        if (getClass() != otro.getClass()) return false;
        AdyacenteConPeso other = (AdyacenteConPeso) otro;
        return this.indiceVertice == other.indiceVertice;
    }
}
