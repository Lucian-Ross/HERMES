/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hermes.EstructurasAuxiliaresGrafos;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author HP
 */


public class Costos {
private List<Double> costos;
    public static final double INFINITO = Double.POSITIVE_INFINITY;

    public Costos(int nroDeVertices, int verticeOrigen){
        costos = new ArrayList<>();
        for (int i = 0; i < nroDeVertices; i++) {
            costos.add(INFINITO);
        }
        costos.set(verticeOrigen, 0.0);
    }

    public double getCosto(int posicionDeVertice){
        return costos.get(posicionDeVertice);
    }

    public void setCosto(int posicionDeVertice, double valor){
        costos.set(posicionDeVertice, valor);
    }
}
