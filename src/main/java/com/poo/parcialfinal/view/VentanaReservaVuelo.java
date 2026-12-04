package com.poo.parcialfinal.view;

import com.poo.parcialfinal.model.Avion;
import com.poo.parcialfinal.model.EstadoVuelo;
import com.poo.parcialfinal.model.Pasajero;
import com.poo.parcialfinal.model.ReservaException;
import com.poo.parcialfinal.model.Silla;
import com.poo.parcialfinal.model.Vuelo;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.List;

/**
 * Interfaz gráfica en Java Swing para la aplicación de Reserva de Vuelo en Avión Privado.
 * Conecta todas las operaciones del modelo POO ({@link Vuelo}, {@link Avion}, {@link Silla},
 * {@link Pasajero}) con una vista interactiva de las 10 sillas y el control del vuelo.
 */
public class VentanaReservaVuelo extends JFrame {

    private static final long serialVersionUID = 1L;

    // Paleta de colores coherente con el diagrama del enunciado (VIP Verde, General Amarillo)
    private static final Color COLOR_HEADER = new Color(24, 42, 74);
    private static final Color COLOR_FONDO = new Color(244, 246, 250);
    private static final Color COLOR_VIP_DISPONIBLE = new Color(146, 208, 80);
    private static final Color COLOR_VIP_OCUPADA = new Color(92, 155, 48);
    private static final Color COLOR_GENERAL_DISPONIBLE = new Color(255, 242, 0);
    private static final Color COLOR_GENERAL_OCUPADA = new Color(230, 178, 25);
    private static final Color COLOR_SELECCION = new Color(20, 72, 160);
    private static final Color COLOR_ALERTA = new Color(198, 40, 40);
    private static final Color COLOR_EXITO = new Color(34, 139, 34);
    private static final Color COLOR_INFO = new Color(25, 118, 210);
    private static final Color COLOR_TEAL = new Color(0, 121, 107);

    private final Vuelo vuelo;
    private int sillaSeleccionada = 1;

    // Componentes del encabezado
    private JLabel lblEstadoVuelo;
    private JLabel lblOcupacion;
    private JLabel lblTopeAlerta;

    // Campos de datos del vuelo
    private JTextField txtOrigen;
    private JTextField txtDestino;
    private JTextField txtHoraPartida;
    private JTextField txtHoraLlegada;
    private JButton btnActualizarVuelo;

    // Botones de operaciones del vuelo
    private JButton btnDespegar;
    private JButton btnAterrizar;
    private JButton btnCancelarVuelo;
    private JButton btnReiniciarVuelo;

    // Mapa de las 10 sillas
    private final JButton[] botonesSillas = new JButton[Avion.CAPACIDAD_MAXIMA];

    // Panel de detalle de silla seleccionada
    private JLabel lblDetNumero;
    private JLabel lblDetSeccion;
    private JLabel lblDetCojineria;
    private JLabel lblDetEntretenimiento;
    private JLabel lblDetReclinable;
    private JLabel lblDetEstado;
    private JLabel lblDetPasajero;

    // Formulario de reserva / cancelación
    private JComboBox<Integer> cboNumeroSilla;
    private JTextField txtNombrePasajero;
    private JTextField txtNacionalidad;
    private JTextField txtDocumento;
    private JButton btnReservar;
    private JButton btnCancelarReserva;

    // Tabla y bitácora
    private DefaultTableModel modeloTabla;
    private JTable tablaSillas;
    private JTextArea txtBitacora;

    private boolean actualizandoSeleccion = false;

    public VentanaReservaVuelo(Vuelo vuelo) {
        this.vuelo = vuelo;
        configurarVentana();
        construirInterfaz();
        refrescarVistaCompleta();
    }

    private void configurarVentana() {
        setTitle("Parcial Final POO - Reserva de Vuelo (Avión Privado 10 Asientos)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 820);
        setMinimumSize(new Dimension(1100, 740));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_FONDO);
        setLayout(new BorderLayout(10, 10));
    }

    private void construirInterfaz() {
        add(crearPanelEncabezado(), BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new BorderLayout(10, 10));
        panelCentral.setBackground(COLOR_FONDO);
        panelCentral.setBorder(new EmptyBorder(6, 12, 12, 12));

        // Parte superior del centro: Datos del vuelo + Mapa de sillas
        JPanel panelSuperiorCentro = new JPanel();
        panelSuperiorCentro.setLayout(new BoxLayout(panelSuperiorCentro, BoxLayout.Y_AXIS));
        panelSuperiorCentro.setBackground(COLOR_FONDO);
        panelSuperiorCentro.add(crearPanelDatosYOperacionesVuelo());
        panelSuperiorCentro.add(Box.createVerticalStrut(8));
        panelSuperiorCentro.add(crearPanelMapaAvion());

        panelCentral.add(panelSuperiorCentro, BorderLayout.NORTH);

        // Parte inferior del centro: Split entre Gestión de Silla y Tabla/Bitácora
        JSplitPane splitInferior = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                crearPanelIzquierdoGestion(),
                crearPanelDerechoTablaYBitacora()
        );
        splitInferior.setResizeWeight(0.40);
        splitInferior.setDividerLocation(460);
        splitInferior.setBorder(null);
        splitInferior.setOpaque(false);

        panelCentral.add(splitInferior, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);
    }

    private JPanel crearPanelEncabezado() {
        JPanel header = new JPanel(new BorderLayout(12, 4));
        header.setBackground(COLOR_HEADER);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel panelTitulos = new JPanel();
        panelTitulos.setLayout(new BoxLayout(panelTitulos, BoxLayout.Y_AXIS));
        panelTitulos.setOpaque(false);

        JLabel lblTitulo = new JLabel("RESERVA DE VUELO — AVIÓN PRIVADO (10 ASIENTOS)");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel lblSubtitulo = new JLabel(
                "Aeronave: " + vuelo.getAvion().getModelo()
                        + "  |  Matrícula: " + vuelo.getAvion().getMatricula()
                        + "  |  Vuelo: " + vuelo.getCodigoVuelo()
        );
        lblSubtitulo.setForeground(new Color(205, 220, 245));
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        panelTitulos.add(lblTitulo);
        panelTitulos.add(Box.createVerticalStrut(3));
        panelTitulos.add(lblSubtitulo);

        JPanel panelBadges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        panelBadges.setOpaque(false);

        lblOcupacion = crearBadge("Ocupadas: 1 / 10", new Color(55, 71, 79));
        lblEstadoVuelo = crearBadge("ESTADO: PROGRAMADO", COLOR_INFO);
        lblTopeAlerta = crearBadge("TOPE ALCANZADO - SIN CUPOS", COLOR_ALERTA);
        lblTopeAlerta.setVisible(false);

        panelBadges.add(lblTopeAlerta);
        panelBadges.add(lblOcupacion);
        panelBadges.add(lblEstadoVuelo);

        header.add(panelTitulos, BorderLayout.WEST);
        header.add(panelBadges, BorderLayout.EAST);
        return header;
    }

    private JLabel crearBadge(String texto, Color fondo) {
        JLabel badge = new JLabel(texto);
        badge.setOpaque(true);
        badge.setBackground(fondo);
        badge.setForeground(Color.WHITE);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        badge.setBorder(new EmptyBorder(6, 12, 6, 12));
        return badge;
    }

    private JPanel crearPanelDatosYOperacionesVuelo() {
        JPanel contenedor = new JPanel(new BorderLayout(10, 6));
        contenedor.setBackground(Color.WHITE);
        contenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        new LineBorder(new Color(200, 210, 225)),
                        "Información y Control del Vuelo (Origen, Destino, Horarios y Operaciones)",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13), COLOR_HEADER
                ),
                new EmptyBorder(6, 10, 8, 10)
        ));

        // Fila 1: Origen, Destino, Hora Partida, Hora Llegada
        JPanel panelCampos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        panelCampos.setOpaque(false);

        txtOrigen = new JTextField(vuelo.getOrigen(), 14);
        txtDestino = new JTextField(vuelo.getDestino(), 14);
        txtHoraPartida = new JTextField(vuelo.getHoraPartida(), 7);
        txtHoraLlegada = new JTextField(vuelo.getHoraLlegada(), 7);

        btnActualizarVuelo = crearBotonAccion("Actualizar Datos", new Color(69, 90, 100));
        btnActualizarVuelo.addActionListener(e -> onActualizarDatosVuelo());

        panelCampos.add(crearEtiquetaCampo("Origen:"));
        panelCampos.add(txtOrigen);
        panelCampos.add(crearEtiquetaCampo("Destino:"));
        panelCampos.add(txtDestino);
        panelCampos.add(crearEtiquetaCampo("Hora Partida:"));
        panelCampos.add(txtHoraPartida);
        panelCampos.add(crearEtiquetaCampo("Hora Llegada:"));
        panelCampos.add(txtHoraLlegada);
        panelCampos.add(btnActualizarVuelo);

        // Fila 2: Métodos del vuelo (Despegar, Aterrizar, Cancelar, Reiniciar)
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        panelBotones.setOpaque(false);

        btnDespegar = crearBotonAccion("Despegar Vuelo", COLOR_EXITO);
        btnAterrizar = crearBotonAccion("Aterrizar Vuelo", COLOR_TEAL);
        btnCancelarVuelo = crearBotonAccion("Cancelar Vuelo", COLOR_ALERTA);
        btnReiniciarVuelo = crearBotonAccion("Reiniciar Vuelo", new Color(94, 53, 177));

        btnDespegar.addActionListener(e -> onDespegarVuelo());
        btnAterrizar.addActionListener(e -> onAterrizarVuelo());
        btnCancelarVuelo.addActionListener(e -> onCancelarVuelo());
        btnReiniciarVuelo.addActionListener(e -> onReiniciarVuelo());

        panelBotones.add(crearEtiquetaCampo("Operaciones:"));
        panelBotones.add(btnDespegar);
        panelBotones.add(btnAterrizar);
        panelBotones.add(btnCancelarVuelo);
        panelBotones.add(Box.createHorizontalStrut(12));
        panelBotones.add(btnReiniciarVuelo);

        contenedor.add(panelCampos, BorderLayout.NORTH);
        contenedor.add(panelBotones, BorderLayout.SOUTH);
        return contenedor;
    }

    private JPanel crearPanelMapaAvion() {
        JPanel contenedor = new JPanel(new BorderLayout(8, 8));
        contenedor.setBackground(Color.WHITE);
        contenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        new LineBorder(new Color(200, 210, 225)),
                        "Mapa de Cabina del Avión Privado — VIP (Sillas 1 a 3) | GENERAL (Sillas 4 a 10)",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13), COLOR_HEADER
                ),
                new EmptyBorder(6, 10, 8, 10)
        ));

        JPanel grillaSillas = new JPanel(new GridLayout(1, Avion.CAPACIDAD_MAXIMA, 6, 0));
        grillaSillas.setOpaque(false);

        for (int i = 0; i < Avion.CAPACIDAD_MAXIMA; i++) {
            final int numeroSilla = i + 1;
            JButton btn = new BotonColoreado();
            btn.setPreferredSize(new Dimension(105, 84));
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setHorizontalAlignment(SwingConstants.CENTER);
            btn.setVerticalAlignment(SwingConstants.CENTER);
            btn.addActionListener(e -> seleccionarSilla(numeroSilla));
            botonesSillas[i] = btn;
            grillaSillas.add(btn);
        }

        // Leyenda visual
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 2));
        leyenda.setOpaque(false);
        leyenda.add(crearItemLeyenda(COLOR_VIP_DISPONIBLE, "VIP Disponible (1-3)"));
        leyenda.add(crearItemLeyenda(COLOR_VIP_OCUPADA, "VIP Reservada"));
        leyenda.add(crearItemLeyenda(COLOR_GENERAL_DISPONIBLE, "General Disponible (4-10)"));
        leyenda.add(crearItemLeyenda(COLOR_GENERAL_OCUPADA, "General Reservada"));

        JLabel lblTip = new JLabel("  |  Haga clic en cualquier silla para ver sus características o gestionar su reserva.");
        lblTip.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblTip.setForeground(new Color(90, 100, 115));
        leyenda.add(lblTip);

        contenedor.add(grillaSillas, BorderLayout.CENTER);
        contenedor.add(leyenda, BorderLayout.SOUTH);
        return contenedor;
    }

    private JPanel crearItemLeyenda(Color color, String texto) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setOpaque(false);
        JLabel cuadro = new JLabel("   ");
        cuadro.setOpaque(true);
        cuadro.setBackground(color);
        cuadro.setBorder(new LineBorder(Color.DARK_GRAY, 1));
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        item.add(cuadro);
        item.add(lbl);
        return item;
    }

    private JPanel crearPanelIzquierdoGestion() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(COLOR_FONDO);

        panel.add(crearPanelDetalleSilla());
        panel.add(Box.createVerticalStrut(10));
        panel.add(crearPanelFormularioReserva());
        return panel;
    }

    private JPanel crearPanelDetalleSilla() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        new LineBorder(new Color(200, 210, 225)),
                        "Características de la Silla Seleccionada (Polimorfismo)",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13), COLOR_HEADER
                ),
                new EmptyBorder(6, 12, 8, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblDetNumero = new JLabel();
        lblDetSeccion = new JLabel();
        lblDetCojineria = new JLabel();
        lblDetEntretenimiento = new JLabel();
        lblDetReclinable = new JLabel();
        lblDetEstado = new JLabel();
        lblDetPasajero = new JLabel();

        agregarFilaDetalle(panel, gbc, 0, "Silla #:", lblDetNumero);
        agregarFilaDetalle(panel, gbc, 1, "Sección / Categoría:", lblDetSeccion);
        agregarFilaDetalle(panel, gbc, 2, "Cojinería:", lblDetCojineria);
        agregarFilaDetalle(panel, gbc, 3, "Centro de Entretenimiento:", lblDetEntretenimiento);
        agregarFilaDetalle(panel, gbc, 4, "Tipo de Silla:", lblDetReclinable);
        agregarFilaDetalle(panel, gbc, 5, "Estado:", lblDetEstado);
        agregarFilaDetalle(panel, gbc, 6, "Pasajero:", lblDetPasajero);

        return panel;
    }

    private void agregarFilaDetalle(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, JLabel valor) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(60, 70, 85));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        valor.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(valor, gbc);
    }

    private JPanel crearPanelFormularioReserva() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        new LineBorder(new Color(200, 210, 225)),
                        "Gestión de Reservas (Reservar / Cancelar Silla)",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13), COLOR_HEADER
                ),
                new EmptyBorder(8, 12, 10, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cboNumeroSilla = new JComboBox<>();
        for (int i = 1; i <= Avion.CAPACIDAD_MAXIMA; i++) {
            cboNumeroSilla.addItem(i);
        }
        cboNumeroSilla.addActionListener(e -> {
            if (!actualizandoSeleccion && cboNumeroSilla.getSelectedItem() != null) {
                seleccionarSilla((Integer) cboNumeroSilla.getSelectedItem());
            }
        });

        txtNombrePasajero = new JTextField(18);
        txtNacionalidad = new JTextField(18);
        txtDocumento = new JTextField(18);

        agregarFilaFormulario(panel, gbc, 0, "Número de Silla:", cboNumeroSilla);
        agregarFilaFormulario(panel, gbc, 1, "Nombre Pasajero:", txtNombrePasajero);
        agregarFilaFormulario(panel, gbc, 2, "Nacionalidad:", txtNacionalidad);
        agregarFilaFormulario(panel, gbc, 3, "Documento (opcional):", txtDocumento);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        panelBotones.setOpaque(false);

        btnReservar = crearBotonAccion("Reservar Silla", COLOR_INFO);
        btnCancelarReserva = crearBotonAccion("Cancelar Reserva", new Color(216, 67, 21));

        btnReservar.addActionListener(e -> onReservarSilla());
        btnCancelarReserva.addActionListener(e -> onCancelarReservaSilla());

        panelBotones.add(btnReservar);
        panelBotones.add(btnCancelarReserva);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        panel.add(panelBotones, gbc);

        return panel;
    }

    private void agregarFilaFormulario(JPanel panel, GridBagConstraints gbc, int fila,
                                       String etiqueta, java.awt.Component campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        panel.add(crearEtiquetaCampo(etiqueta), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(campo, gbc);
    }

    private JPanel crearPanelDerechoTablaYBitacora() {
        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.setBackground(COLOR_FONDO);

        // Tabla de estado de las 10 sillas
        String[] columnas = {"#", "Sección", "Estado", "Pasajero", "Nacionalidad", "Características"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaSillas = new JTable(modeloTabla);
        tablaSillas.setRowHeight(24);
        tablaSillas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaSillas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaSillas.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaSillas.getColumnModel().getColumn(0).setPreferredWidth(30);
        tablaSillas.getColumnModel().getColumn(1).setPreferredWidth(70);
        tablaSillas.getColumnModel().getColumn(2).setPreferredWidth(85);
        tablaSillas.getColumnModel().getColumn(3).setPreferredWidth(145);
        tablaSillas.getColumnModel().getColumn(4).setPreferredWidth(100);
        tablaSillas.getColumnModel().getColumn(5).setPreferredWidth(250);

        tablaSillas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !actualizandoSeleccion) {
                int fila = tablaSillas.getSelectedRow();
                if (fila >= 0) {
                    seleccionarSilla(fila + 1);
                }
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaSillas);
        scrollTabla.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(new Color(200, 210, 225)),
                "Listado de Sillas y Pasajeros",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13), COLOR_HEADER
        ));
        scrollTabla.setBackground(Color.WHITE);

        // Bitácora de eventos del vuelo
        txtBitacora = new JTextArea(7, 40);
        txtBitacora.setEditable(false);
        txtBitacora.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtBitacora.setBackground(new Color(250, 251, 253));
        txtBitacora.setLineWrap(true);
        txtBitacora.setWrapStyleWord(true);

        JScrollPane scrollBitacora = new JScrollPane(txtBitacora);
        scrollBitacora.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(new Color(200, 210, 225)),
                "Bitácora de Eventos del Vuelo",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13), COLOR_HEADER
        ));
        scrollBitacora.setBackground(Color.WHITE);

        JSplitPane splitDerecho = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollTabla, scrollBitacora);
        splitDerecho.setResizeWeight(0.62);
        splitDerecho.setBorder(null);
        splitDerecho.setOpaque(false);

        panel.add(splitDerecho, BorderLayout.CENTER);
        return panel;
    }

    private JLabel crearEtiquetaCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(45, 55, 72));
        return lbl;
    }

    private JButton crearBotonAccion(String texto, Color fondo) {
        JButton btn = new BotonColoreado(texto);
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        return btn;
    }

    /**
     * Botón personalizado que garantiza el pintado exacto del color de fondo en Windows Look & Feel.
     */
    private static class BotonColoreado extends JButton {

        private static final long serialVersionUID = 1L;

        BotonColoreado() {
            super();
            setContentAreaFilled(false);
            setOpaque(false);
        }

        BotonColoreado(String texto) {
            super(texto);
            setContentAreaFilled(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = getBackground();
            if (!isEnabled()) {
                g2.setColor(new Color(185, 192, 200));
            } else if (getModel().isPressed()) {
                g2.setColor(base.darker());
            } else if (getModel().isRollover()) {
                g2.setColor(base.brighter());
            } else {
                g2.setColor(base);
            }
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================== MANEJADORES DE EVENTOS ====================

    private void seleccionarSilla(int numeroSilla) {
        this.sillaSeleccionada = numeroSilla;
        actualizandoSeleccion = true;
        try {
            cboNumeroSilla.setSelectedItem(numeroSilla);
            if (tablaSillas.getRowCount() >= numeroSilla) {
                tablaSillas.setRowSelectionInterval(numeroSilla - 1, numeroSilla - 1);
            }
        } finally {
            actualizandoSeleccion = false;
        }
        refrescarMapaSillas();
        refrescarDetalleSilla();
    }

    private void onActualizarDatosVuelo() {
        try {
            vuelo.actualizarDatosVuelo(
                    txtOrigen.getText(),
                    txtDestino.getText(),
                    txtHoraPartida.getText(),
                    txtHoraLlegada.getText()
            );
            refrescarBitacora();
            JOptionPane.showMessageDialog(
                    this,
                    "Datos del vuelo actualizados correctamente:\n"
                            + vuelo.getOrigen() + " -> " + vuelo.getDestino()
                            + "\nPartida: " + vuelo.getHoraPartida()
                            + " | Llegada: " + vuelo.getHoraLlegada(),
                    "Datos Actualizados",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (ReservaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void onReservarSilla() {
        // Funcionalidad #6: Verificar tope de reservas explícitamente antes de pedir datos
        if (vuelo.getAvion().estaLleno()) {
            mostrarError("Las reservas han llegado al tope ("
                    + Avion.CAPACIDAD_MAXIMA + "/" + Avion.CAPACIDAD_MAXIMA
                    + "). No se pueden reservar más sillas.");
            return;
        }

        String nombre = txtNombrePasajero.getText().trim();
        String nacionalidad = txtNacionalidad.getText().trim();
        String documento = txtDocumento.getText().trim();

        if (nombre.isEmpty() || nacionalidad.isEmpty()) {
            mostrarError("Por favor ingrese el Nombre y la Nacionalidad del pasajero.");
            return;
        }

        try {
            Pasajero nuevoPasajero = new Pasajero(nombre, nacionalidad, documento);
            vuelo.reservarSilla(sillaSeleccionada, nuevoPasajero);

            txtNombrePasajero.setText("");
            txtNacionalidad.setText("");
            txtDocumento.setText("");
            refrescarVistaCompleta();

            String msgExtra = vuelo.getAvion().estaLleno()
                    ? "\n\nAVISO: El avión ha llegado al tope máximo (10/10 sillas ocupadas)."
                    : "";

            JOptionPane.showMessageDialog(
                    this,
                    "Reserva realizada exitosamente en la Silla #" + sillaSeleccionada
                            + " para " + nuevoPasajero + "." + msgExtra,
                    "Reserva Confirmada",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (ReservaException | IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void onCancelarReservaSilla() {
        try {
            Silla silla = vuelo.getAvion().getSilla(sillaSeleccionada);
            if (!silla.estaOcupada()) {
                mostrarError("La Silla #" + sillaSeleccionada + " ya se encuentra disponible.");
                return;
            }

            String mensajeConfirmacion;
            if (sillaSeleccionada == 1) {
                mensajeConfirmacion = "La Silla #1 está asignada al pasajero titular "
                        + silla.getPasajero() + ".\n¿Desea cancelar esta reserva de todas formas?";
            } else {
                mensajeConfirmacion = "¿Está seguro de cancelar la reserva de la Silla #"
                        + sillaSeleccionada + " (" + silla.getPasajero() + ")?";
            }

            int opcion = JOptionPane.showConfirmDialog(
                    this,
                    mensajeConfirmacion,
                    "Confirmar Cancelación de Silla",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (opcion == JOptionPane.YES_OPTION) {
                Pasajero liberado = vuelo.cancelarReservaSilla(sillaSeleccionada);
                refrescarVistaCompleta();
                JOptionPane.showMessageDialog(
                        this,
                        "Reserva cancelada. La Silla #" + sillaSeleccionada
                                + " (antes de " + liberado.getNombre() + ") ahora está disponible.",
                        "Reserva Cancelada",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (ReservaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void onDespegarVuelo() {
        try {
            String resultado = vuelo.despegarVuelo();
            refrescarVistaCompleta();
            JOptionPane.showMessageDialog(this, resultado, "Despegar Vuelo", JOptionPane.INFORMATION_MESSAGE);
        } catch (ReservaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void onAterrizarVuelo() {
        try {
            String resultado = vuelo.aterrizarVuelo();
            refrescarVistaCompleta();
            JOptionPane.showMessageDialog(this, resultado, "Aterrizar Vuelo", JOptionPane.INFORMATION_MESSAGE);
        } catch (ReservaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void onCancelarVuelo() {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de cancelar el vuelo " + vuelo.getCodigoVuelo()
                        + " (" + vuelo.getOrigen() + " -> " + vuelo.getDestino() + ")?",
                "Confirmar Cancelación de Vuelo",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            String resultado = vuelo.cancelarVuelo();
            refrescarVistaCompleta();
            JOptionPane.showMessageDialog(this, resultado, "Cancelar Vuelo", JOptionPane.WARNING_MESSAGE);
        } catch (ReservaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void onReiniciarVuelo() {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea reiniciar el vuelo a estado PROGRAMADO con la Silla #1 asignada a Antonio Hernández?",
                "Reiniciar Vuelo",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (opcion == JOptionPane.YES_OPTION) {
            vuelo.reiniciarVuelo();
            sillaSeleccionada = 1;
            refrescarVistaCompleta();
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso del Sistema", JOptionPane.WARNING_MESSAGE);
    }

    // ==================== ACTUALIZACIÓN VISUAL ====================

    private void refrescarVistaCompleta() {
        refrescarEncabezado();
        refrescarControlesEstado();
        refrescarMapaSillas();
        refrescarDetalleSilla();
        refrescarTabla();
        refrescarBitacora();
    }

    private void refrescarEncabezado() {
        int ocupadas = vuelo.getAvion().contarOcupadas();
        boolean lleno = vuelo.getAvion().estaLleno();

        lblOcupacion.setText("Ocupadas: " + ocupadas + " / " + Avion.CAPACIDAD_MAXIMA);
        lblOcupacion.setBackground(lleno ? COLOR_ALERTA : new Color(55, 71, 79));
        lblTopeAlerta.setVisible(lleno);

        EstadoVuelo estado = vuelo.getEstado();
        lblEstadoVuelo.setText("ESTADO: " + estado.getDescripcion().toUpperCase());
        switch (estado) {
            case PROGRAMADO -> lblEstadoVuelo.setBackground(COLOR_INFO);
            case EN_VUELO -> lblEstadoVuelo.setBackground(COLOR_EXITO);
            case ATERRIZADO -> lblEstadoVuelo.setBackground(COLOR_TEAL);
            case CANCELADO -> lblEstadoVuelo.setBackground(COLOR_ALERTA);
        }
    }

    private void refrescarControlesEstado() {
        boolean programado = vuelo.getEstado() == EstadoVuelo.PROGRAMADO;
        boolean enVuelo = vuelo.getEstado() == EstadoVuelo.EN_VUELO;

        txtOrigen.setEditable(programado);
        txtDestino.setEditable(programado);
        txtHoraPartida.setEditable(programado);
        txtHoraLlegada.setEditable(programado);
        btnActualizarVuelo.setEnabled(programado);

        btnDespegar.setEnabled(programado);
        btnAterrizar.setEnabled(enVuelo);
        btnCancelarVuelo.setEnabled(programado);

        btnReservar.setEnabled(programado);
        btnCancelarReserva.setEnabled(programado);
    }

    private void refrescarMapaSillas() {
        List<Silla> sillas = vuelo.getAvion().getSillas();
        for (int i = 0; i < sillas.size(); i++) {
            Silla silla = sillas.get(i);
            JButton btn = botonesSillas[i];
            boolean esVip = "VIP".equals(silla.getTipoSeccion());
            boolean ocupada = silla.estaOcupada();

            Color fondo;
            if (esVip) {
                fondo = ocupada ? COLOR_VIP_OCUPADA : COLOR_VIP_DISPONIBLE;
            } else {
                fondo = ocupada ? COLOR_GENERAL_OCUPADA : COLOR_GENERAL_DISPONIBLE;
            }
            btn.setBackground(fondo);
            btn.setForeground(esVip && ocupada ? Color.WHITE : new Color(25, 30, 35));

            String etiquetaEstado;
            if (ocupada) {
                String primerNombre = obtenerNombreCorto(silla.getPasajero().getNombre());
                etiquetaEstado = "<span style='color:" + (esVip ? "#FFEB3B" : "#B71C1C")
                        + ";'><b>OCUPADA</b></span><br>" + escaparHtml(primerNombre);
            } else {
                etiquetaEstado = "<span>Libre</span>";
            }

            btn.setText("<html><center>"
                    + "<span style='font-size:13px;'><b>" + silla.getNumero() + "</b></span><br>"
                    + "<span style='font-size:9px;'>" + silla.getTipoSeccion() + "</span><br>"
                    + "<span style='font-size:9px;'>" + etiquetaEstado + "</span>"
                    + "</center></html>");

            btn.setToolTipText(silla.getCaracteristicas() + " — " + silla.getEstadoTexto());

            if (silla.getNumero() == sillaSeleccionada) {
                btn.setBorder(new LineBorder(COLOR_SELECCION, 3));
            } else {
                btn.setBorder(new LineBorder(new Color(90, 95, 105), 1));
            }
        }
    }

    private void refrescarDetalleSilla() {
        try {
            Silla silla = vuelo.getAvion().getSilla(sillaSeleccionada);
            lblDetNumero.setText("Silla #" + silla.getNumero());
            lblDetSeccion.setText(silla.getTipoSeccion() + " — " + silla.getCategoria());
            lblDetCojineria.setText(silla.getCojineria());
            lblDetEntretenimiento.setText(silla.tieneCentroEntretenimiento()
                    ? "Sí (Pantalla y audio privado)" : "No");
            lblDetReclinable.setText(silla.esReclinable() ? "Reclinable" : "Fija");

            if (silla.estaOcupada()) {
                lblDetEstado.setText("RESERVADA");
                lblDetEstado.setForeground(COLOR_ALERTA);
                lblDetEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lblDetPasajero.setText(silla.getPasajero().getNombre()
                        + " | Nacionalidad: " + silla.getPasajero().getNacionalidad()
                        + " | Doc: " + silla.getPasajero().getDocumento());
            } else {
                lblDetEstado.setText("DISPONIBLE");
                lblDetEstado.setForeground(COLOR_EXITO);
                lblDetEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lblDetPasajero.setText("Sin pasajero asignado");
            }
        } catch (ReservaException ignored) {
            // La selección siempre está entre 1 y 10.
        }
    }

    private void refrescarTabla() {
        actualizandoSeleccion = true;
        try {
            modeloTabla.setRowCount(0);
            for (Silla silla : vuelo.getAvion().getSillas()) {
                String nombre = silla.estaOcupada() ? silla.getPasajero().getNombre() : "—";
                String nacionalidad = silla.estaOcupada() ? silla.getPasajero().getNacionalidad() : "—";
                modeloTabla.addRow(new Object[]{
                        silla.getNumero(),
                        silla.getTipoSeccion(),
                        silla.getEstadoTexto(),
                        nombre,
                        nacionalidad,
                        silla.getCaracteristicas()
                });
            }
            if (tablaSillas.getRowCount() >= sillaSeleccionada) {
                tablaSillas.setRowSelectionInterval(sillaSeleccionada - 1, sillaSeleccionada - 1);
            }
            cboNumeroSilla.setSelectedItem(sillaSeleccionada);
        } finally {
            actualizandoSeleccion = false;
        }
    }

    private void refrescarBitacora() {
        StringBuilder sb = new StringBuilder();
        for (String evento : vuelo.getBitacora()) {
            sb.append(evento).append('\n');
        }
        txtBitacora.setText(sb.toString());
        txtBitacora.setCaretPosition(txtBitacora.getDocument().getLength());
    }

    private String obtenerNombreCorto(String nombreCompleto) {
        String[] partes = nombreCompleto.trim().split("\\s+");
        String corto = partes[0];
        if (corto.length() > 11) {
            corto = corto.substring(0, 10) + ".";
        }
        return corto;
    }

    private String escaparHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
