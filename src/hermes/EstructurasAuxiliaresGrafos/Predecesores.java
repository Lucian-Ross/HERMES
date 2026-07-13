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
public class Predecesores {
    private List<Integer> predecesores;
    public static final int SIN_PREDECESOR = -1;

    public Predecesores(int nroDeVertices){
        predecesores = new ArrayList<>();
        for (int i = 0; i < nroDeVertices; i++) {
            predecesores.add(SIN_PREDECESOR);
        }
    }

    public int getPredecesor(int posicionDeVertice){
        return predecesores.get(posicionDeVertice);
    }

    public void setPredecesor(int posicionDeVertice, int valor){
        predecesores.set(posicionDeVertice, valor);
    }
}