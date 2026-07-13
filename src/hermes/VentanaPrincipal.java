package hermes;

import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLJPanel;
import com.jogamp.opengl.util.FPSAnimator;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;


import hermes.EstructurasAuxiliaresArboles.*;

public class VentanaPrincipal extends JFrame {

    private Grafo          grafo;
    private Hospital3D     hospital3D;
    private PanelGrafo2D   panelGrafo2D;
    private CamaraControl  camara;
    private GLJPanel       canvas;

    private IndiceSalas          indiceSalas;
    private IndiceSalasPorNombre indiceSalasPorNombre;
    private CatalogoFarmacia     catalogoFarmacia;
    private HistorialEntregas    historialEntregas;
    private JButton              btnHistorial;
    private JButton              btnBuscarSala;

    // Modo de entrega
    private static final int MODO_OPTIMIZADO  = 0; // TSP greedy
    private static final int MODO_SECUENCIAL  = 1; // orden exacto del usuario
    private int modoActual = MODO_OPTIMIZADO;

    // Lista de destinos acumulados
    private List<Integer>        listaDestinos  = new ArrayList<>();
    private DefaultListModel<String> modeloDestinos = new DefaultListModel<>();

    private JComboBox<String> cbOrigen;
    private JComboBox<String> cbNuevoDestino;
    private JList<String>     lstDestinos;
    private JTextArea         txtResultado;
    private JLabel            lblCosto;
    private JLabel            lblModo;
    private JButton           btnEjecutar;
    private JButton           btnLimpiar;
    private JButton           btnAgregarDestino;
    private JButton           btnQuitarDestino;
    private JToggleButton     btnModo;
    private JButton           btnFarmacia;

    public VentanaPrincipal() {
        super("HERMES — Hospital 3D con Dijkstra");
        grafo  = Grafo.crearHospital();

        indiceSalas           = new IndiceSalas();
        indiceSalasPorNombre  = new IndiceSalasPorNombre();
        catalogoFarmacia      = new CatalogoFarmacia();
        historialEntregas     = new HistorialEntregas();

        indiceSalas.indexarTodos(grafo.getNodos());
        indiceSalasPorNombre.indexarTodos(grafo.getNodos());
        DatosFarmacia.crearFarmacia(grafo, catalogoFarmacia);

        camara = new CamaraControl();
        inicializarUI();
    }

    private void inicializarUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(new Color(0x080000));

        panelGrafo2D = new PanelGrafo2D(grafo);

        GLCapabilities caps = new GLCapabilities(GLProfile.get(GLProfile.GL2));
        caps.setDoubleBuffered(true);
        caps.setRedBits(8); caps.setGreenBits(8);
        caps.setBlueBits(8); caps.setAlphaBits(8);
        caps.setDepthBits(24); caps.setStencilBits(0);
        caps.setSampleBuffers(false);
        caps.setHardwareAccelerated(true);

        hospital3D = new Hospital3D(grafo, camara);
        canvas     = new GLJPanel(caps);
        canvas.addGLEventListener(hospital3D);
        canvas.addMouseListener(camara);
        canvas.addMouseMotionListener(camara);
        canvas.addMouseWheelListener(camara);
        canvas.setPreferredSize(new Dimension(760, 600));
        canvas.setOpaque(true);

        FPSAnimator animator = new FPSAnimator(canvas, 60);
        animator.start();

        JPanel panelControles = crearPanelControles();
        panelControles.setPreferredSize(new Dimension(240, 600));

        add(panelGrafo2D,   BorderLayout.WEST);
        add(canvas,         BorderLayout.CENTER);
        add(panelControles, BorderLayout.EAST);
        add(crearBarraInferior(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel crearPanelControles() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(0x0D0000));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));

        Font courier      = new Font("Courier New", Font.PLAIN,  11);
        Font courierBold  = new Font("Courier New", Font.BOLD,   13);
        Font courierTitle = new Font("Courier New", Font.BOLD,   20);
        Font courierSub   = new Font("Courier New", Font.PLAIN,   9);

        // ── Título ────────────────────────────────────────────────────────────
        JLabel titulo = new JLabel("HERMES");
        titulo.setFont(courierTitle);
        titulo.setForeground(new Color(0xFF2222));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel("_ entrega inteligente de medicamentos");
        subtitulo.setFont(courierSub);
        subtitulo.setForeground(new Color(0x664444));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Línea divisoria roja
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x440000));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // ── Origen ────────────────────────────────────────────────────────────
        JLabel lblOrigen = label("// origen:", courier);
        cbOrigen = comboNodos(courier);

        // ── Modo ──────────────────────────────────────────────────────────────
        lblModo = new JLabel("> modo: OPTIMO");
        lblModo.setFont(courier);
        lblModo.setForeground(new Color(0xFF4444));
        lblModo.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnModo = new JToggleButton("[ cambiar modo ]");
        btnModo.setFont(courier);
        btnModo.setBackground(new Color(0x0D0000));
        btnModo.setForeground(new Color(0x884444));
        btnModo.setFocusPainted(false);
        btnModo.setBorderPainted(false);
        btnModo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnModo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        btnModo.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnModo.addActionListener(e -> toggleModo());

        // ── Destinos ──────────────────────────────────────────────────────────
        JLabel lblDestinos = label("// destinos:", courier);
        cbNuevoDestino = comboNodos(courier);
        cbNuevoDestino.setSelectedIndex(Math.min(5, grafo.size() - 1));

        btnAgregarDestino = new JButton("[ + agregar ]");
        btnAgregarDestino.setFont(courier);
        btnAgregarDestino.setBackground(new Color(0x0D0000));
        btnAgregarDestino.setForeground(new Color(0xFF4444));
        btnAgregarDestino.setFocusPainted(false);
        btnAgregarDestino.setBorderPainted(true);
        btnAgregarDestino.setBorder(BorderFactory.createLineBorder(new Color(0x440000)));
        btnAgregarDestino.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAgregarDestino.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        btnAgregarDestino.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAgregarDestino.addActionListener(e -> agregarDestino());

        btnQuitarDestino = new JButton("[ - quitar ]");
        btnQuitarDestino.setFont(courier);
        btnQuitarDestino.setBackground(new Color(0x0D0000));
        btnQuitarDestino.setForeground(new Color(0x884444));
        btnQuitarDestino.setFocusPainted(false);
        btnQuitarDestino.setBorderPainted(true);
        btnQuitarDestino.setBorder(BorderFactory.createLineBorder(new Color(0x2A0000)));
        btnQuitarDestino.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnQuitarDestino.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        btnQuitarDestino.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnQuitarDestino.addActionListener(e -> quitarDestino());

        // Lista de destinos
        lstDestinos = new JList<>(modeloDestinos);
        lstDestinos.setBackground(new Color(0x080000));
        lstDestinos.setForeground(new Color(0xCC8888));
        lstDestinos.setFont(courier);
        lstDestinos.setSelectionBackground(new Color(0x330000));
        lstDestinos.setSelectionForeground(new Color(0xFF4444));
        lstDestinos.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        JScrollPane scrollDestinos = new JScrollPane(lstDestinos);
        scrollDestinos.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollDestinos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        scrollDestinos.setBorder(BorderFactory.createLineBorder(new Color(0x330000)));
        scrollDestinos.getViewport().setBackground(new Color(0x080000));

        // ── Botones principales ───────────────────────────────────────────────
        btnEjecutar = new JButton("  iniciar entrega");
        btnEjecutar.setFont(courierBold);
        btnEjecutar.setBackground(new Color(0xAA0000));
        btnEjecutar.setForeground(Color.WHITE);
        btnEjecutar.setFocusPainted(false);
        btnEjecutar.setBorderPainted(false);
        btnEjecutar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEjecutar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnEjecutar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEjecutar.addActionListener(e -> ejecutarRutaMultiple());

        btnLimpiar = new JButton("limpiar");
        btnLimpiar.setFont(courier);
        btnLimpiar.setBackground(new Color(0x0D0000));
        btnLimpiar.setForeground(new Color(0x664444));
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setBorderPainted(true);
        btnLimpiar.setBorder(BorderFactory.createLineBorder(new Color(0x2A0000)));
        btnLimpiar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLimpiar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        btnLimpiar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLimpiar.addActionListener(e -> limpiarTodo());

        btnFarmacia = new JButton("ver farmacia");
        btnFarmacia.setFont(courier);
        btnFarmacia.setBackground(new Color(0x0D0000));
        btnFarmacia.setForeground(new Color(0x664444));
        btnFarmacia.setFocusPainted(false);
        btnFarmacia.setBorderPainted(true);
        btnFarmacia.setBorder(BorderFactory.createLineBorder(new Color(0x2A0000)));
        btnFarmacia.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnFarmacia.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        btnFarmacia.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnFarmacia.addActionListener(e -> mostrarVentanaFarmacia());

        btnHistorial = new JButton("ver historial");
        btnHistorial.setFont(courier);
        btnHistorial.setBackground(new Color(0x0D0000));
        btnHistorial.setForeground(new Color(0x664444));
        btnHistorial.setFocusPainted(false);
        btnHistorial.setBorderPainted(true);
        btnHistorial.setBorder(BorderFactory.createLineBorder(new Color(0x2A0000)));
        btnHistorial.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnHistorial.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        btnHistorial.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnHistorial.addActionListener(e -> mostrarVentanaHistorial());

        btnBuscarSala = new JButton("buscar sala");
        btnBuscarSala.setFont(courier);
        btnBuscarSala.setBackground(new Color(0x0D0000));
        btnBuscarSala.setForeground(new Color(0x664444));
        btnBuscarSala.setFocusPainted(false);
        btnBuscarSala.setBorderPainted(true);
        btnBuscarSala.setBorder(BorderFactory.createLineBorder(new Color(0x2A0000)));
        btnBuscarSala.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBuscarSala.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        btnBuscarSala.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBuscarSala.addActionListener(e -> mostrarVentanaBuscarSala());
        // ── Costo ─────────────────────────────────────────────────────────────
        lblCosto = new JLabel("$ costo: —");
        lblCosto.setFont(courierBold);
        lblCosto.setForeground(new Color(0xFF4444));
        lblCosto.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Resultado ─────────────────────────────────────────────────────────
        txtResultado = new JTextArea(5, 1);
        txtResultado.setFont(new Font("Courier New", Font.PLAIN, 9));
        txtResultado.setBackground(new Color(0x080000));
        txtResultado.setForeground(new Color(0x996666));
        txtResultado.setCaretColor(new Color(0xFF2222));
        txtResultado.setEditable(false);
        txtResultado.setBorder(BorderFactory.createEmptyBorder(5, 6, 5, 6));
        JScrollPane scroll = new JScrollPane(txtResultado);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0x330000)));
        scroll.getViewport().setBackground(new Color(0x080000));

        // ── Separador ─────────────────────────────────────────────────────────
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(new Color(0x2A0000));
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // ── Cámara ────────────────────────────────────────────────────────────
        JLabel lblCam = label("// camara:", courier);
        JTextArea instrCam = new JTextArea(
            "click izq + drag = rotar\n" +
            "click der + drag = mover\n" +
            "scroll           = zoom");
        instrCam.setFont(new Font("Courier New", Font.PLAIN, 9));
        instrCam.setBackground(new Color(0x0D0000));
        instrCam.setForeground(new Color(0x553333));
        instrCam.setEditable(false);
        instrCam.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Leyenda ───────────────────────────────────────────────────────────
        JLabel lblLey = label("// leyenda:", courier);
        JPanel leyenda = crearLeyenda(null);
        leyenda.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ── Ensamblar ─────────────────────────────────────────────────────────
        panel.add(titulo);
        panel.add(Box.createVerticalStrut(3));
        panel.add(subtitulo);
        panel.add(Box.createVerticalStrut(10));
        panel.add(sep);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblOrigen);
        panel.add(Box.createVerticalStrut(3));
        panel.add(cbOrigen);
        panel.add(Box.createVerticalStrut(8));
        panel.add(lblModo);
        panel.add(Box.createVerticalStrut(2));
        panel.add(btnModo);
        panel.add(Box.createVerticalStrut(10));
        panel.add(sep2);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblDestinos);
        panel.add(Box.createVerticalStrut(3));
        panel.add(cbNuevoDestino);
        panel.add(Box.createVerticalStrut(4));
        panel.add(btnAgregarDestino);
        panel.add(Box.createVerticalStrut(3));
        panel.add(btnQuitarDestino);
        panel.add(Box.createVerticalStrut(5));
        panel.add(scrollDestinos);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnEjecutar);
        panel.add(Box.createVerticalStrut(4));
        panel.add(btnLimpiar);
        panel.add(Box.createVerticalStrut(4));
        panel.add(btnFarmacia);
        panel.add(Box.createVerticalStrut(4));
        panel.add(btnHistorial);
        panel.add(Box.createVerticalStrut(4));
        panel.add(btnBuscarSala);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnBuscarSala);
        panel.add(Box.createVerticalStrut(8));
        panel.add(lblCosto);
        panel.add(Box.createVerticalStrut(5));
        panel.add(scroll);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblLey);
        panel.add(Box.createVerticalStrut(4));
        panel.add(leyenda);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblCam);
        panel.add(Box.createVerticalStrut(3));
        panel.add(instrCam);
        panel.add(Box.createVerticalGlue());

        return panel;
    }
    // ── Toggle modo ───────────────────────────────────────────────────────────
    private void toggleModo() {
    modoActual = (modoActual == MODO_OPTIMIZADO) ? MODO_SECUENCIAL : MODO_OPTIMIZADO;
    if (modoActual == MODO_OPTIMIZADO) {
        lblModo.setText("> modo: OPTIMO");
        lblModo.setForeground(new Color(0xFF4444));
    } else {
        lblModo.setText("> modo: SECUENCIAL");
        lblModo.setForeground(new Color(0x378ADD));
    }
    }

    // ── Agregar destino a la lista ────────────────────────────────────────────
    private void agregarDestino() {
        int destino = cbNuevoDestino.getSelectedIndex();
        int origen  = cbOrigen.getSelectedIndex();

        if (destino == origen) {
            JOptionPane.showMessageDialog(this,
                "El destino no puede ser igual al origen.",
                "Destino inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (listaDestinos.contains(destino)) {
            JOptionPane.showMessageDialog(this,
                "Ese destino ya está en la lista.",
                "Destino duplicado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (listaDestinos.size() >= 6) {
            JOptionPane.showMessageDialog(this,
                "Máximo 6 destinos por entrega.",
                "Lista llena", JOptionPane.WARNING_MESSAGE);
            return;
        }

        listaDestinos.add(destino);
        Nodo nd = grafo.getNodo(destino);
        modeloDestinos.addElement((listaDestinos.size()) + ". [P" +
            nd.piso + "] " + nd.nombre);
    }

    // ── Quitar destino seleccionado ───────────────────────────────────────────
    private void quitarDestino() {
        int sel = lstDestinos.getSelectedIndex();
        if (sel >= 0) {
            listaDestinos.remove(sel);
            modeloDestinos.remove(sel);
            // Renumerar
            for (int i = 0; i < modeloDestinos.size(); i++) {
                Nodo nd = grafo.getNodo(listaDestinos.get(i));
                modeloDestinos.set(i, (i+1) + ". [P" + nd.piso + "] " + nd.nombre);
            }
        }
    }

    // ── Ejecutar ruta múltiple ────────────────────────────────────────────────
    private void ejecutarRutaMultiple() {
        if (listaDestinos.isEmpty()) {
            JOptionPane.showMessageDialog(this,     
                "Agrega al menos un destino.",
                "Sin destinos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int origen = cbOrigen.getSelectedIndex();
        List<Integer> ordenDestinos;

        if (modoActual == MODO_OPTIMIZADO) {
            ordenDestinos = ordenarDestinosOptimo(origen, new ArrayList<>(listaDestinos));
        } else {
            ordenDestinos = new ArrayList<>(listaDestinos);
        }

        // Construir ruta completa concatenando tramos de Dijkstra
        List<Integer> rutaCompleta = new ArrayList<>();
        List<Integer> puntosVisitados = new ArrayList<>();
        puntosVisitados.add(origen);

        int actual = origen;
        double costoTotal = 0;
        StringBuilder sb = new StringBuilder();
        sb.append("Ruta de entrega:\n");
        sb.append("──────────────\n");
        int parada = 1;

        for (int destino : ordenDestinos) {
            Grafo.ResultadoDijkstra res = grafo.dijkstra(actual, destino);
            if (res.ruta.isEmpty()) {
                sb.append("✗ Sin camino a ").append(grafo.getNodo(destino).nombre).append("\n");
                continue;
            }

            // Agregar tramo (sin repetir nodo de unión)
            List<Integer> tramo = res.ruta;
            if (!rutaCompleta.isEmpty()) tramo = tramo.subList(1, tramo.size());
            rutaCompleta.addAll(tramo);
            costoTotal += res.costoTotal;
            puntosVisitados.add(destino);

            Nodo nd = grafo.getNodo(destino);
            sb.append(String.format("Parada %d: [P%d] %s\n", parada++, nd.piso, nd.nombre));
            sb.append(String.format("   └─ %.1f m\n", res.costoTotal));
            actual = destino;
        }

        sb.append("──────────────\n");
        sb.append(String.format("Total: %.1f m  |  %d paradas", costoTotal, ordenDestinos.size()));

        lblCosto.setText(String.format("Total: %.1f m", costoTotal));
        txtResultado.setText(sb.toString());
        txtResultado.setCaretPosition(0);

        int origenFinal = cbOrigen.getSelectedIndex();
        int destinoFinal = ordenDestinos.get(ordenDestinos.size() - 1);

        if (puntosVisitados.size() > 1) {
            Nodo nodoOrigenEntrega  = grafo.getNodo(origen);
            Nodo nodoDestinoEntrega = grafo.getNodo(destinoFinal);
            historialEntregas.registrarEntrega(nodoOrigenEntrega, nodoDestinoEntrega, costoTotal);
        }
        // Enviar a la visualización
        //->

        hospital3D.setRutaMultiple(rutaCompleta, origenFinal, destinoFinal, puntosVisitados);
        panelGrafo2D.setRuta(rutaCompleta, origenFinal, destinoFinal);

        canvas.repaint();
        panelGrafo2D.repaint();
    }

    // ── TSP greedy: ordenar destinos por cercanía ─────────────────────────────
    private List<Integer> ordenarDestinosOptimo(int origen, List<Integer> destinos) {
        List<Integer> ordenado  = new ArrayList<>();
        List<Integer> pendientes = new ArrayList<>(destinos);
        int actual = origen;

        while (!pendientes.isEmpty()) {
            int    mejorNodo = -1;
            double mejorCost = Double.MAX_VALUE;

            for (int candidato : pendientes) {
                Grafo.ResultadoDijkstra res = grafo.dijkstra(actual, candidato);
                if (!res.ruta.isEmpty() && res.costoTotal < mejorCost) {
                    mejorCost = res.costoTotal;
                    mejorNodo = candidato;
                }
            }

            if (mejorNodo == -1) break;
            ordenado.add(mejorNodo);
            pendientes.remove(Integer.valueOf(mejorNodo));
            actual = mejorNodo;
        }
        return ordenado;
    }

    // ── Limpiar ───────────────────────────────────────────────────────────────
    private void limpiarTodo() {
        listaDestinos.clear();
        modeloDestinos.clear();
        hospital3D.setRuta(null, -1, -1);
        panelGrafo2D.setRuta(null, -1, -1);
        lblCosto.setText("Costo total: —");
        txtResultado.setText("");
        canvas.repaint();
        panelGrafo2D.repaint();
    }

    private void mostrarVentanaFarmacia() {
        JDialog dialogo = new JDialog(this, "Catálogo de Farmacia", true);
        dialogo.setSize(650, 550);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout(8, 8));

        JTextArea texto = new JTextArea();
        texto.setEditable(false);
        texto.setFont(new Font("Courier New", Font.PLAIN, 12));
        texto.setBackground(new Color(0x080000));
        texto.setForeground(new Color(0xCC8888));
        JScrollPane scrollTexto = new JScrollPane(texto);

        Runnable refrescar = () -> {
            StringBuilder sb = new StringBuilder();
            sb.append("CATÁLOGO DE FARMACIA\n");
            sb.append("─────────────────────\n");
            sb.append("Total de medicamentos: ").append(catalogoFarmacia.cantidadDeMedicamentos()).append("\n\n");
            for (Medicamento m : catalogoFarmacia.listarTodos()) {
                sb.append(m.toString()).append("\n");
            }
            texto.setText(sb.toString());
        };
        refrescar.run();

        // ── Formulario ───────────────────────────────────────────────────────
        JPanel panelFormulario = new JPanel(new GridLayout(0, 2, 4, 4));
        panelFormulario.setBackground(new Color(0x0D0000));

        JTextField campoCodigo           = new JTextField();
        JTextField campoNombre           = new JTextField();
        JTextField campoStock            = new JTextField();
        JTextField campoProveedor        = new JTextField();
        JComboBox<String> comboUbicacion = comboNodos();
        JTextField campoCantidadDespacho = new JTextField();

        panelFormulario.add(new JLabel("Código:"));               panelFormulario.add(campoCodigo);
        panelFormulario.add(new JLabel("Nombre:"));                panelFormulario.add(campoNombre);
        panelFormulario.add(new JLabel("Stock inicial:"));         panelFormulario.add(campoStock);
        panelFormulario.add(new JLabel("Proveedor:"));             panelFormulario.add(campoProveedor);
        panelFormulario.add(new JLabel("Ubicación:"));             panelFormulario.add(comboUbicacion);
        panelFormulario.add(new JLabel("Cantidad a despachar:"));  panelFormulario.add(campoCantidadDespacho);

        // ── Botones ──────────────────────────────────────────────────────────
        JButton btnAgregar = new JButton("+ agregar");
        btnAgregar.addActionListener(e -> {
            String codigo    = campoCodigo.getText().trim();
            String nombre    = campoNombre.getText().trim();
            String proveedor = campoProveedor.getText().trim();

            if (codigo.isEmpty() || nombre.isEmpty()) {
                JOptionPane.showMessageDialog(dialogo,
                    "Código y nombre son obligatorios.", "Datos incompletos", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (catalogoFarmacia.existeCodigo(codigo)) {
                JOptionPane.showMessageDialog(dialogo,
                    "Ya existe un medicamento con ese código.", "Código duplicado", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int stock = Integer.parseInt(campoStock.getText().trim());
                Nodo ubicacion = grafo.getNodo(comboUbicacion.getSelectedIndex());
                catalogoFarmacia.agregarMedicamento(new Medicamento(codigo, nombre, stock, ubicacion, proveedor));
                refrescar.run();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo,
                    "El stock debe ser un número entero.", "Dato inválido", JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton btnEliminar = new JButton("- eliminar");
        btnEliminar.addActionListener(e -> {
            String codigo = campoCodigo.getText().trim();
            if (catalogoFarmacia.eliminarMedicamento(codigo)) {
                refrescar.run();
            } else {
                JOptionPane.showMessageDialog(dialogo,
                    "No existe un medicamento con ese código.", "No encontrado", JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton btnDespachar = new JButton("↓ despachar");
        btnDespachar.addActionListener(e -> {
            String codigo = campoCodigo.getText().trim();
            try {
                int cantidad = Integer.parseInt(campoCantidadDespacho.getText().trim());
                if (catalogoFarmacia.descontarStock(codigo, cantidad)) {
                    refrescar.run();
                } else {
                    JOptionPane.showMessageDialog(dialogo,
                        "No existe el medicamento o no hay stock suficiente.", "No se pudo despachar", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo,
                    "La cantidad debe ser un número entero.", "Dato inválido", JOptionPane.WARNING_MESSAGE);
            }
        });

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotones.add(btnAgregar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnDespachar);

        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.add(panelFormulario, BorderLayout.CENTER);
        panelSur.add(panelBotones,    BorderLayout.SOUTH);

        dialogo.add(scrollTexto, BorderLayout.CENTER);
        dialogo.add(panelSur,    BorderLayout.SOUTH);
        dialogo.setVisible(true);
    }
    
    private void mostrarVentanaHistorial() {
        JDialog dialogo = new JDialog(this, "Historial de Entregas", true);
        dialogo.setSize(650, 550);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout(8, 8));

        JTextArea texto = new JTextArea();
        texto.setEditable(false);
        texto.setFont(new Font("Courier New", Font.PLAIN, 12));
        texto.setBackground(new Color(0x080000));
        texto.setForeground(new Color(0xCC8888));
        JScrollPane scrollTexto = new JScrollPane(texto);

        StringBuilder sb = new StringBuilder();
        sb.append("HISTORIAL DE ENTREGAS\n");
        sb.append("─────────────────────\n");
        sb.append("Total de entregas: ").append(historialEntregas.cantidadDeEntregas()).append("\n\n");

        if (historialEntregas.cantidadDeEntregas() > 0) {
            sb.append("── Ranking ──\n");
            sb.append("Más barata: ").append(historialEntregas.entregaMasBarata()).append("\n");
            sb.append("Más cara:   ").append(historialEntregas.entregaMasCara()).append("\n\n");

            sb.append("── Top 3 más caras ──\n");
            for (Entrega e : historialEntregas.tresEntregasMasCaras()) {
                sb.append(e).append("\n");
            }
            sb.append("\n");

            sb.append("── Todas las entregas ──\n");
            for (Entrega e : historialEntregas.listarTodas()) {
                sb.append(e).append("\n");
            }
        } else {
            sb.append("Todavía no se ejecutó ninguna entrega.\n");
        }

        texto.setText(sb.toString());

        // ── Búsqueda por rango ──────────────────────────────────────────────
        JPanel panelRango = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelRango.setBackground(new Color(0x0D0000));

        JTextField campoMin = new JTextField(6);
        JTextField campoMax = new JTextField(6);
        JButton btnBuscarRango = new JButton("buscar rango");
        JLabel lblResultadoRango = new JLabel(" ");

        btnBuscarRango.addActionListener(e -> {
            try {
                double min = Double.parseDouble(campoMin.getText().trim());
                double max = Double.parseDouble(campoMax.getText().trim());
                int cantidad = historialEntregas.entregasEntreCosto(min, max);
                lblResultadoRango.setText(cantidad + " entrega(s) en ese rango");
            } catch (NumberFormatException ex) {
                lblResultadoRango.setText("Ingresá números válidos");
            }
        });

        panelRango.add(new JLabel("Costo entre:"));
        panelRango.add(campoMin);
        panelRango.add(new JLabel("y"));
        panelRango.add(campoMax);
        panelRango.add(btnBuscarRango);
        panelRango.add(lblResultadoRango);

        dialogo.add(scrollTexto, BorderLayout.CENTER);
        dialogo.add(panelRango,  BorderLayout.SOUTH);
        dialogo.setVisible(true);
    }

    private void mostrarVentanaBuscarSala() {
        JDialog dialogo = new JDialog(this, "Buscar Sala", true);
        dialogo.setSize(450, 350);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout(8, 8));

        JTextArea texto = new JTextArea();
        texto.setEditable(false);
        texto.setFont(new Font("Courier New", Font.PLAIN, 12));
        texto.setBackground(new Color(0x080000));
        texto.setForeground(new Color(0xCC8888));
        JScrollPane scrollTexto = new JScrollPane(texto);
        texto.setText("Salas indexadas por id: " + indiceSalas.cantidadDeSalas() +
                    "\nNombres únicos indexados: " + indiceSalasPorNombre.cantidadDeNombresUnicos() +
                    "\n\nBuscá por id (número) o por nombre (texto) abajo.");

        // ── Búsqueda por id ──────────────────────────────────────────────────
        JPanel panelId = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelId.setBackground(new Color(0x0D0000));
        JTextField campoId = new JTextField(6);
        JButton btnBuscarId = new JButton("buscar por id");
        btnBuscarId.addActionListener(e -> {
            try {
                int id = Integer.parseInt(campoId.getText().trim());
                Nodo nodo = indiceSalas.buscarPorId(id);
                texto.setText(nodo != null ? "Encontrado:\n" + nodo.toString() : "No existe una sala con id " + id);
            } catch (NumberFormatException ex) {
                texto.setText("Ingresá un id numérico válido.");
            }
        });
        panelId.add(new JLabel("Id:"));
        panelId.add(campoId);
        panelId.add(btnBuscarId);

        // ── Búsqueda por nombre ──────────────────────────────────────────────
        JPanel panelNombre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelNombre.setBackground(new Color(0x0D0000));
        JTextField campoNombre = new JTextField(14);
        JButton btnBuscarNombre = new JButton("buscar por nombre");
        btnBuscarNombre.addActionListener(e -> {
            String nombre = campoNombre.getText().trim();
            List<Nodo> encontrados = indiceSalasPorNombre.buscarPorNombre(nombre);
            if (encontrados.isEmpty()) {
                texto.setText("No existe ninguna sala con el nombre \"" + nombre + "\"");
            } else {
                StringBuilder sb = new StringBuilder("Encontrado(s): " + encontrados.size() + "\n\n");
                for (Nodo nodo : encontrados) sb.append(nodo.toString()).append("\n");
                texto.setText(sb.toString());
            }
        });
        panelNombre.add(new JLabel("Nombre:"));
        panelNombre.add(campoNombre);
        panelNombre.add(btnBuscarNombre);

        JPanel panelSur = new JPanel();
        panelSur.setLayout(new BoxLayout(panelSur, BoxLayout.Y_AXIS));
        panelSur.add(panelId);
        panelSur.add(panelNombre);

        dialogo.add(scrollTexto, BorderLayout.CENTER);
        dialogo.add(panelSur,    BorderLayout.SOUTH);
        dialogo.setVisible(true);
    }

    private JPanel crearBarraInferior() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        barra.setBackground(new Color(0x080000));
        barra.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x440000)));
        JLabel info = new JLabel("HERMES  ·  Estructura de Datos 2  ·  Grafos ponderados + Dijkstra  ·  Entregas múltiples");
        info.setFont(new Font("SansSerif", Font.PLAIN, 10));
        info.setForeground(new Color(0x444466));
        barra.add(info);
        return barra;
    }

    private JPanel crearLeyenda(Font fuente) {
    JPanel p = new JPanel();
    p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
    p.setBackground(new Color(0x0D0000));
    String[][] items = {
        {"#00FF80", "origen"},
        {"#FF2222", "destino final"},
        {"#FF88FF", "parada intermedia"},
        {"#EF9F27", "ruta optima"},
        {"#7755DD", "ascensor"},
        {"#DDAA11", "puente"},
    };
    for (String[] it : items) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 1));
        fila.setBackground(new Color(0x0D0000));
        JLabel dot = new JLabel("■");
        dot.setFont(new Font("Courier New", Font.PLAIN, 10));
        dot.setForeground(Color.decode(it[0]));
        JLabel txt = new JLabel(it[1]);
        txt.setFont(fuente != null ? fuente : new Font("Courier New", Font.PLAIN, 10));
        txt.setForeground(new Color(0x664444));
        fila.add(dot); fila.add(txt);
        p.add(fila);
    }
    return p;
}

    private JLabel label(String txt, Font fuente) {
    JLabel l = new JLabel(txt);
    l.setFont(fuente != null ? fuente : new Font("Courier New", Font.PLAIN, 11));
    l.setForeground(new Color(0x664444));
    l.setAlignmentX(Component.LEFT_ALIGNMENT);
    return l;
}

private JComboBox<String> comboNodos(Font fuente) {
    String[] nombres = new String[grafo.size()];
    for (int i = 0; i < grafo.size(); i++)
        nombres[i] = i + " - " + grafo.getNodo(i).toString();
    JComboBox<String> cb = new JComboBox<>(nombres);
    cb.setFont(fuente != null ? fuente : new Font("Courier New", Font.PLAIN, 10));
    cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
    cb.setAlignmentX(Component.LEFT_ALIGNMENT);
    cb.setBackground(new Color(0x1A0000));
    cb.setForeground(new Color(0xCC8888));
    return cb;
}

    private JComboBox<String> comboNodos() {
        String[] nombres = new String[grafo.size()];
        for (int i = 0; i < grafo.size(); i++)
            nombres[i] = i + " — " + grafo.getNodo(i).toString();
        JComboBox<String> cb = new JComboBox<>(nombres);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 10));
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
        cb.setBackground(new Color(0x1A0000));
        cb.setForeground(new Color(0xB4B2A9));
        return cb;
    }
}