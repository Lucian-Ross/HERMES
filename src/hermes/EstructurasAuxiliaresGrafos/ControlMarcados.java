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
public class ControlMarcados {
    List<Boolean> marcados;
    public ControlMarcados(int nroDeVertices){
        marcados = new ArrayList<>();
        for (int i = 0; i < nroDeVertices ; i++) {
            marcados.add(false);
        }
    }
    
    public void marcarVertice(int posicionDeVertice){
        marcados.set(posicionDeVertice,true);
    }
    public boolean estaVerticeMarcado(int posicionDeVertice){
        return marcados.get(posicionDeVertice);
    }
    public boolean estaTodosMarcados(){
        int n = marcados.size();
        for (int i = 0; i < n; i++) {
            if (marcados.get(i) == false){
                return false;
            } 
        }
        return true;
    }
    public boolean getValorXPos(int posicionVertice){
        return marcados.get(posicionVertice);
    }
    
}
