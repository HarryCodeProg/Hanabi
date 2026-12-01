package Vista;

import Controlador.Controlador;
import Modelo.Carta;
import Modelo.Color;
import Modelo.Evento;
import Modelo.Jugador;
import Modelo.Partida;
import Observer.IObserver;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VistaJuego extends JFrame implements IObserver {
    private final Partida modelo;
    private final Controlador controlador;
    private final int indicePropio;

    private JLabel lblEstadoSuperior;
    private JLabel lblEvento;
    private JPanel panelOtrosJugadores;
    private JPanel panelMesa;
    private JPanel panelManoPropia;
    private JPanel panelPistas;
    private JComboBox<String> comboDestinatarios;
    private final List<Integer> indicesOtrosJugadores;
    private boolean cartelFinMostrado = false;

    public VistaJuego(Partida modelo, Controlador controlador, int indicePropio) {
        this.modelo = modelo;
        this.controlador = controlador;
        this.indicePropio = indicePropio;
        this.indicesOtrosJugadores = new ArrayList<>();
        this.modelo.agregarObserver(this);
        configurarVentana();
        inicializarComponentes();
        actualizar();
    }

    private void configurarVentana() {
        String nombre= modelo.getJugadores().get(indicePropio).getNombre();
        setTitle("Hanabi - Vista de " + nombre);
        setSize(880, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(100 + (indicePropio * 60), 50 + (indicePropio * 40));
        setLayout(new BorderLayout(10, 10));
    }

    private void inicializarComponentes() {
        add(crearPanelNorte(), BorderLayout.NORTH);
        add(crearPanelCentro(), BorderLayout.CENTER);
        add(crearPanelSur(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelNorte() {
        JPanel panelNorte = new JPanel(new GridLayout(2, 1));
        panelNorte.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        lblEstadoSuperior = new JLabel("", SwingConstants.CENTER);
        lblEstadoSuperior.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblEvento = new JLabel("", SwingConstants.CENTER);
        lblEvento.setForeground(new java.awt.Color(20, 80, 140));
        panelNorte.add(lblEstadoSuperior);
        panelNorte.add(lblEvento);
        return panelNorte;
    }

    private JPanel crearPanelCentro() {
        JPanel panelCentro = new JPanel(new GridLayout(3, 1, 8, 8));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        panelOtrosJugadores = new JPanel(new GridLayout(1, 0, 10, 0));
        panelMesa = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelMesa.setBorder(new TitledBorder("mesa"));
        panelManoPropia = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelCentro.add(panelOtrosJugadores);
        panelCentro.add(panelMesa);
        panelCentro.add(panelManoPropia);
        return panelCentro;
    }

    private JPanel crearPanelSur() {
        panelPistas = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 10));
        panelPistas.setBorder(new TitledBorder("dar Pista (-1 ficha pista)"));
        comboDestinatarios = new JComboBox<>();
        List<Jugador> todos = modelo.getJugadores();
        for (int i = 0; i < todos.size(); i++) {
            if (i != indicePropio) {
                indicesOtrosJugadores.add(i);
                comboDestinatarios.addItem(todos.get(i).getNombre());
            }
        }
        panelPistas.add(new JLabel("Para:"));
        panelPistas.add(comboDestinatarios);
        for (Color c : Color.values()) {
            JButton btnColor = new JButton(c.name());
            btnColor.setBackground(mapearColorAWT(c));
            btnColor.setForeground(c == Color.AZUL || c == Color.ROJO ? java.awt.Color.WHITE : java.awt.Color.BLACK);
            btnColor.addActionListener(e -> {
                int idxDestino = indicesOtrosJugadores.get(comboDestinatarios.getSelectedIndex());
                controlador.darPistaColor(idxDestino, c);
            });
            panelPistas.add(btnColor);
        }
        for (int n = 1; n <= 5; n++) {
            final int num = n;
            JButton btnNum = new JButton("N° " + num);
            btnNum.addActionListener(e -> {
                int idxDestino = indicesOtrosJugadores.get(comboDestinatarios.getSelectedIndex());
                controlador.darPistaNumero(idxDestino, num);
            });
            panelPistas.add(btnNum);
        }

        return panelPistas;
    }

    @Override
    public void actualizar() {
        Jugador yo = modelo.getJugadores().get(indicePropio);
        boolean termino = modelo.verificarFinDeJuego();
        boolean esMiTurno = !termino && (modelo.getTurnoActual() == yo);

        dibujarPanelNorte(esMiTurno, termino);
        dibujarPanelOtrosJugadores();
        dibujarPanelMesa();
        dibujarPanelManoPropia(esMiTurno);
        actualizarPanelSur(esMiTurno);

        revalidate();
        repaint();

        if (termino && !cartelFinMostrado) {
            cartelFinMostrado = true;
            int puntaje = modelo.calcularPuntaje();
            String valoracion = obtenerMensajePuntaje(puntaje);
            String motivo = traducirEvento(modelo.getEvento());

            JOptionPane.showMessageDialog(
                    this,
                    motivo + "\n\nPuntaje final: " + puntaje + "/25\n\"" + valoracion + "\"",
                    "Fin de la Partida",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void dibujarPanelNorte(boolean esMiTurno, boolean termino) {
        int puntaje = modelo.calcularPuntaje();
        String estadoTurno;
        if (termino) {
            estadoTurno = "FIN DE LA PARTIDA";
        } else {
            estadoTurno = esMiTurno
                    ? ">>> es tu turno <<<"
                    : "esperando a " + modelo.getTurnoActual().getNombre() + "...";
        }
        lblEstadoSuperior.setText(String.format(
                "%s  |  pistas: %d/%d  |  pifias: %d/%d  |  mazo: %d  |  puntaje: %d/25",
                estadoTurno,
                modelo.getPistasActuales(), modelo.getMaximoPistas(),
                modelo.getPifiaActual(), modelo.getMaximoPifia(),
                modelo.getCartasRestantesEnMazo(),
                puntaje
        ));
        lblEstadoSuperior.setForeground(esMiTurno ? new java.awt.Color(0, 130, 0) : java.awt.Color.DARK_GRAY);
        if (termino) {
            lblEvento.setText(traducirEvento(modelo.getEvento()) + " — " + obtenerMensajePuntaje(puntaje));
        } else {
            lblEvento.setText(traducirEvento(modelo.getEvento()));
        }
    }

    private String traducirEvento(Evento ev) {
        if (ev == null) {
            return "partida iniciada";
        }
        switch (ev) {
            case CARTA_JUGADA: return "Se jugo una carta correctamente en la mesa.";
            case CARTA_DESCARTADA: return "se descarto una carta y se recupero 1 ficha de pista";
            case PISTA_COLOR: return "se dio una pista de color.";
            case PISTA_NUMERO: return "se dio una pista de numero.";
            case PIFIA: return "la carta no correspondia";
            case NO_TIENE_COLOR: return "ese jugador no tiene cartas de ese color.";
            case NO_TIENE_NUMERO: return "ese jugador no tiene cartas con ese numero.";
            case FINAL_ESPETACULAR: return "final espectacular";
            case FINAL_PRECOZ: return "final precoz";
            case FINAL_EXPLOSIVO: return "final explosivo";
            default: return "";
        }
    }

    private String obtenerMensajePuntaje(int puntaje) {
        if (puntaje <= 5) {
            return "Horrible, la muchedumbre os abuchea";
        } else if (puntaje <= 10) {
            return "Mediocre, algunos aplausos...";
        } else if (puntaje <= 15) {
            return "Digno, pero nadie lo recordara";
        } else if (puntaje <= 20) {
            return "Excelente, acaban encantados";
        } else if (puntaje <= 24) {
            return "Extraordinario, quedara grabado en su memoria";
        } else {
            return "Legendario, el publico enmudece con lagrimas en los ojos";
        }
    }

    private void dibujarPanelOtrosJugadores() {
        List<Jugador> jugadores = modelo.getJugadores();
        panelOtrosJugadores.removeAll();
        for (int i = 0; i < jugadores.size(); i++) {
            if (i == indicePropio) continue;
            Jugador comp = jugadores.get(i);
            JPanel subPanelComp = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
            subPanelComp.setBorder(new TitledBorder("mano de " + comp.getNombre() + " (visible)"));
            for (Carta c : comp.getMano()) {
                String pistas = (c.esColorConocido() ? "[color]" : "") + (c.esNumeroConocido() ? "[n°]" : "");
                subPanelComp.add(crearTarjetaCarta(
                        c.getColor().name(),
                        String.valueOf(c.getNumero()),
                        mapearColorAWT(c.getColor()),
                        pistas,
                        jugadores.size() > 2 ? 75 : 105
                ));
            }
            panelOtrosJugadores.add(subPanelComp);
        }
    }

    private void dibujarPanelMesa() {
        panelMesa.removeAll();
        for (Map.Entry<Color, Integer> entry : modelo.getMesa().entrySet()) {
            Color color = entry.getKey();
            int numero = entry.getValue();
            panelMesa.add(crearTarjetaCarta(
                    color.name(),
                    numero == 0 ? "-" : String.valueOf(numero),
                    mapearColorAWT(color),
                    "Tope",
                    105
            ));
        }
        panelMesa.add(Box.createHorizontalStrut(20));
        panelMesa.add(crearTarjetaCarta(
                "MAZO",
                String.valueOf(modelo.getCartasRestantesEnMazo()),
                new java.awt.Color(45, 45, 48),
                "Restantes",
                95
        ));
        int cantDescarte = modelo.getDescarte().size();
        JButton btnDescarte = new JButton("<html><center>Descarte<br>(" + cantDescarte + ")</center></html>");
        btnDescarte.setPreferredSize(new Dimension(95, 100));
        btnDescarte.addActionListener(e -> mostrarDescarte());
        panelMesa.add(btnDescarte);
    }

    private void mostrarDescarte() {
        ArrayList<Carta> descarte = modelo.getDescarte();
        JPanel panelLista = new JPanel();
        panelLista.setLayout(new BoxLayout(panelLista, BoxLayout.Y_AXIS));
        panelLista.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        if (descarte.isEmpty()) {
            panelLista.add(new JLabel("todavia no hay cartas en el descarte"));
        } else {
            for (Color color : Color.values()) {
                for (int num = 1; num <= 5; num++) {
                    for (Carta c : descarte) {
                        if (c.getColor() == color && c.getNumero() == num) {
                            JLabel lbl = new JLabel("  " + c.getColor().name() + " - " + c.getNumero() + "  ");
                            lbl.setOpaque(true);
                            lbl.setBackground(mapearColorAWT(c.getColor()));
                            boolean oscuro = (c.getColor() == Color.AZUL || c.getColor() == Color.ROJO);
                            lbl.setForeground(oscuro ? java.awt.Color.WHITE : java.awt.Color.BLACK);
                            lbl.setBorder(BorderFactory.createLineBorder(java.awt.Color.DARK_GRAY));
                            lbl.setMaximumSize(new Dimension(180, 28));
                            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

                            panelLista.add(lbl);
                            panelLista.add(Box.createVerticalStrut(4));
                        }
                    }
                }
            }
        }
        JScrollPane scroll = new JScrollPane(panelLista);
        scroll.setPreferredSize(new Dimension(230, 300));
        JOptionPane.showMessageDialog(
                this,
                scroll,
                "Pila de Descartes (" + descarte.size() + ")",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void dibujarPanelManoPropia(boolean esMiTurno) {
        Jugador jugador = modelo.getJugadores().get(indicePropio);
        panelManoPropia.removeAll();
        panelManoPropia.setBorder(new TitledBorder("tu Mano: " + jugador.getNombre() + " (oculta)"));
        ArrayList<Carta> mano = jugador.getMano();
        for (int i = 0; i < mano.size(); i++) {
            final int indiceCarta = i;
            Carta c = mano.get(i);
            String textoColor;
            String textoNum;
            java.awt.Color bg;

            if (!c.esColorConocido()) {
                textoColor = "???";
                bg = java.awt.Color.LIGHT_GRAY;
            }else{
                textoColor = c.getColor().name();
                bg = mapearColorAWT(c.getColor());
            }

            if (!c.esNumeroConocido()) {
                textoNum = "?";
            } else {
                textoNum = String.valueOf(c.getNumero());
            }

            JPanel contenedorCarta = new JPanel(new BorderLayout(2, 2));
            contenedorCarta.add(crearTarjetaCarta(textoColor, textoNum, bg, "Carta #" + (i + 1), 110), BorderLayout.CENTER);
            JPanel botonesCarta = new JPanel(new GridLayout(1, 2, 2, 0));
            JButton btnJugar = new JButton("Jugar");
            JButton btnDescartar = new JButton("Desc.");
            btnJugar.setEnabled(esMiTurno);
            btnDescartar.setEnabled(esMiTurno);
            btnJugar.addActionListener(e -> controlador.jugarCarta(indiceCarta));
            btnDescartar.addActionListener(e -> controlador.descartarCarta(indiceCarta));
            botonesCarta.add(btnJugar);
            botonesCarta.add(btnDescartar);
            contenedorCarta.add(botonesCarta, BorderLayout.SOUTH);
            panelManoPropia.add(contenedorCarta);
        }
    }

    private void actualizarPanelSur(boolean esMiTurno) {
        boolean puedeDarPista = esMiTurno && modelo.getPistasActuales() > 0;
        comboDestinatarios.setEnabled(puedeDarPista);
        for (Component comp : panelPistas.getComponents()) {
            if (comp instanceof JButton) {
                comp.setEnabled(puedeDarPista);
            }
        }
    }

    private JPanel crearTarjetaCarta(String titulo, String numero, java.awt.Color fondo, String pie, int ancho) {
        JPanel p = new JPanel(new BorderLayout());
        p.setPreferredSize(new Dimension(ancho, 100));
        p.setBackground(fondo);
        p.setBorder(BorderFactory.createLineBorder(java.awt.Color.DARK_GRAY, 2));
        boolean fondoOscuro = (fondo.equals(java.awt.Color.BLUE) || fondo.equals(java.awt.Color.RED));
        java.awt.Color colorTexto = fondoOscuro ? java.awt.Color.WHITE : java.awt.Color.BLACK;
        JLabel lblTop = new JLabel(titulo, SwingConstants.CENTER);
        lblTop.setForeground(colorTexto);
        lblTop.setFont(new Font("SansSerif", Font.BOLD, 11));
        JLabel lblCenter = new JLabel(numero, SwingConstants.CENTER);
        lblCenter.setForeground(colorTexto);
        lblCenter.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel lblBottom = new JLabel(pie, SwingConstants.CENTER);
        lblBottom.setForeground(colorTexto);
        lblBottom.setFont(new Font("SansSerif", Font.PLAIN, 10));
        p.add(lblTop, BorderLayout.NORTH);
        p.add(lblCenter, BorderLayout.CENTER);
        p.add(lblBottom, BorderLayout.SOUTH);
        return p;
    }

    private java.awt.Color mapearColorAWT(Color c) {
        switch (c) {
            case ROJO: return java.awt.Color.RED;
            case AMARILLO: return java.awt.Color.YELLOW;
            case VERDE: return java.awt.Color.GREEN;
            case AZUL: return java.awt.Color.BLUE;
            case BLANCO: return java.awt.Color.WHITE;
            default: return java.awt.Color.GRAY;
        }
    }
}