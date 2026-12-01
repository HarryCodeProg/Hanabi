package Modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Mazo {
    private final List<Carta> cartas;

    public Mazo() {
        this.cartas = new ArrayList<>();
        inicializarMazo();
        mezclar();
    }

    public void inicializarMazo() {
        int[] cantidades = {3, 2, 2, 2, 1};
        for (Color color : Color.values()) {
            for (int i = 1; i <= cantidades.length; i++) {
                for (int j = 1; j <= cantidades[i - 1]; j++) {
                    cartas.add(new Carta(i, color));
                }
            }
        }
    }

    public void mezclar() {
        Collections.shuffle(cartas);
    }

    /*public void mezclar(){
        Random rand = new Random();
        for (int i = cartas.size() - 1; i > 0; i--){
            int j = rand.nextInt(i + 1);
            Carta actual = cartas.get(i);
            Carta aleatoria = cartas.get(j);
            cartas.set(i, aleatoria);
            cartas.set(j, actual);
        }
       }
    }*/

    public Carta obtenerCartaTope(){
        return cartas.get(cartas.size() - 1);
    }

    public void eliminarCarta(Carta carta){
        cartas.remove(carta);
    }

    public Carta robar() {
        return cartas.remove(cartas.size() - 1);
    }
    
    public boolean estaVacio() {
        return cartas.isEmpty();
    }

    public int cartasRestantes() {
        return cartas.size();
    }
}