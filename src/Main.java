import Controlador.Controlador;
import Modelo.Partida;
import Vista.VistaJuego;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String[] opciones = {"2 Jugadores", "3 Jugadores", "4 Jugadores", "5 Jugadores"};
            int seleccion = JOptionPane.showOptionDialog(
                    null,
                    "selecciona la cantidad de jugadores:",
                    "configuración de Hanabi",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opciones,
                    opciones[0]
            );

            if (seleccion == -1) return;

            int cantidadJugadores = seleccion + 2;
            List<String> nombres = new ArrayList<>();
            for (int i = 1; i <= cantidadJugadores; i++) {
                String nombre = JOptionPane.showInputDialog(null, "nombre del Jugador " + i + ":", "Jugador " + i);
                if (nombre == null || nombre.trim().isEmpty()) {
                    nombre = "Jugador " + i;
                }
                nombres.add(nombre.trim());
            }

            Partida modelo = new Partida(nombres);
            modelo.repartir();

            for (int i = 0; i < cantidadJugadores; i++) {
                Controlador controlador = new Controlador(modelo, i);
                VistaJuego vista = new VistaJuego(modelo, controlador, i);
                vista.setVisible(true);
            }
        });
    }
}