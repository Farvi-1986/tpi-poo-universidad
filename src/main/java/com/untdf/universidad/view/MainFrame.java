package com.untdf.universidad.view;

import com.untdf.universidad.controller.UniversidadController;
import com.untdf.universidad.model.Alumno;
import com.untdf.universidad.model.Carrera;
import com.untdf.universidad.model.Materia;
import com.untdf.universidad.model.PlanDeEstudios;
import com.untdf.universidad.model.condicion.CondicionInscripcion;
import com.untdf.universidad.model.condicion.impl.*;
import com.untdf.universidad.model.cursada.Cursada;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {
    private final UniversidadController controller;

    // Desplegables
    private DefaultComboBoxModel<Alumno> cbAlumnosModel1;
    private DefaultComboBoxModel<Alumno> cbAlumnosModel2;
    private DefaultComboBoxModel<Alumno> cbAlumnosModel3;
    private DefaultComboBoxModel<Alumno> cbAlumnosModel4;
    
    private DefaultComboBoxModel<Carrera> cbCarrerasModel1;
    private DefaultComboBoxModel<Carrera> cbCarrerasModel2;
    private JLabel lblSinCarrerasSIU;
    private JSpinner spnAnioLectivo;

    // Gestión de cursadas
    private final List<Cursada> cursadasMostradas = new ArrayList<>();
    private JCheckBox chkSoloPendientes;
    private JLabel lblResumenCursada;
    private JRadioButton rbRegulariza;
    private JRadioButton rbPromociona;
    private JRadioButton rbDesaprueba;
    private JLabel lblPromoInfo;
    private JLabel lblFinalPrevio;
    private JLabel lblTerminalMsg;
    private DefaultTableModel tblCarrerasAlumnoModel;
    private JLabel lblSinCarrerasDisponibles;

    // Estados que muestra la autogestión de inscripción a materias
    private static final String EST_APROBADA = "Aprobada";
    private static final String EST_REGULAR = "Regular (falta final)";
    private static final String EST_CURSANDO = "Cursando";
    private static final String EST_DISPONIBLE = "Disponible";
    private static final String EST_RECURSA = "Disponible (recursa)";
    private static final String EST_NO_HABILITADA = "No habilitada";
    private DefaultComboBoxModel<Carrera> cbCarrerasModel3;
    private DefaultComboBoxModel<Carrera> cbCarrerasModel4;

    private DefaultComboBoxModel<Materia> cbMateriasModel;

    // Tablas
    private JTable tblAlumnos;
    private JTable tblCarreras;
    private JTable tblCursadas;
    private JTable tblHistorialAcademico;
    private JTable tblMateriasSIU;
    private DefaultTableModel tblMateriasSIUModel;
    
    // Selectores de la pestaña Inscripciones
    private JComboBox<Alumno> cbAlumnos2;
    private JComboBox<Carrera> cbCarreras2;
    private JRadioButton rbCuat1;
    private JRadioButton rbCuat2;
    private JRadioButton rbCuatTodas;
    
    // Listas y etiquetas
    private DefaultTableModel tblHabilitadasModel;
    private DefaultTableModel tblPendientesModel;
    private JLabel lblPendientesResumen;
    private JLabel lblSinCarrerasEstado;
    
    // Barra de avance
    private JProgressBar prgProgresoCarrera;
    private JLabel lblStatsObligatorias;
    private JLabel lblGraduadoEstado;

    // Borrador del plan (para armar la carrera nueva)
    private static class MateriaBorrador {
        String codigo;
        String nombre;
        int anio;
        int cuatrimestre;
        boolean esOptativa;
        boolean promocionable;
        List<String> codigosCorrelativas = new ArrayList<>();

        MateriaBorrador(String codigo, String nombre, int anio, int cuatrimestre, boolean esOptativa) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.anio = anio;
            this.cuatrimestre = cuatrimestre;
            this.esOptativa = esOptativa;
        }
        @Override
        public String toString() {
            return nombre + " (" + codigo + ")";
        }
    }
    private final List<MateriaBorrador> materiasBorrador = new ArrayList<>();
    private DefaultTableModel tblBorradorModel;
    private DefaultComboBoxModel<MateriaBorrador> cbBorradorCorrelativasModel;
    private List<String> correlativasSeleccionadasParaMateriaActual = new ArrayList<>();
    private JLabel lblCorrelativasSeleccionadasList;

    // Paneles de acciones de la pestaña Cursadas
    private JPanel pnlAccionesContenedor;
    private CardLayout cardLayoutAcciones;
    private JLabel lblCursadaSeleccionadaInfo;

    // Pestaña Planes de Estudio
    private JComboBox<Carrera> cbCarreras5;
    private DefaultComboBoxModel<Carrera> cbCarrerasModel5;
    private JLabel lblAniosValor;
    private JLabel lblTotalMateriasValor;
    private JLabel lblPromocionablesValor;
    private JLabel lblMinOptativasValor;
    private JTable tblVisualizarPlan;
    private JLabel lblCondicionPlan;
    private final List<Materia> materiasPlanMostradas = new ArrayList<>();
    private DefaultTableModel tblVisualizarPlanModel;

    // Modo oscuro y tamaño de letra
    private JTabbedPane tabbedPane;
    private JButton btnToggleTheme;
    private JButton btnAgrandarLetra;
    private boolean isDarkMode = false;
    // Tamaño de letra: escalas disponibles y la elegida (100% por defecto)
    private static final double[] ESCALAS_LETRA = {0.9, 1.0, 1.1, 1.2, 1.3};
    private int indiceEscala = 1;
    private JButton btnAchicarLetra;
    private JLabel lblTamanioLetra;
    // Anchos originales de las columnas, para escalarlos junto con la letra
    private final Map<javax.swing.table.TableColumn, int[]> anchosBaseColumnas = new java.util.WeakHashMap<>();
    // Valores originales del UIManager (diálogos), para restaurarlos en modo claro / 100%
    private final Map<String, Object> uiOriginal = new HashMap<>();

    // Colores de la interfaz
    private static final Color COLOR_BG = new Color(248, 250, 252); // fondo gris claro
    private static final Color COLOR_PANEL_BG = Color.WHITE;
    private static final Color COLOR_PRIMARY = new Color(79, 70, 229); // índigo
    private static final Color COLOR_TEXT_PRIMARY = new Color(15, 23, 42); // texto
    private static final Color COLOR_SUCCESS = new Color(16, 185, 129); // verde (éxito)
    private static final Color COLOR_ERROR = new Color(239, 68, 68); // rojo (error)
    private static final Color COLOR_WARNING = new Color(245, 158, 11); // ámbar (aviso)
    private static final Color COLOR_BORDER = new Color(226, 232, 240); // bordes

    public MainFrame(UniversidadController controller) {
        this.controller = controller;
        setTitle("Sistema de Gestión Académica UNTDF - Trabajo Integrador 2025");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Estilo general (Look & Feel)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("TabbedPane.selected", COLOR_PRIMARY);
            UIManager.put("TabbedPane.contentAreaColor", COLOR_BG);
            UIManager.put("TabbedPane.font", new Font("Tahoma", Font.BOLD, 12));
            UIManager.put("ComboBox.font", new Font("Tahoma", Font.PLAIN, 12));
            UIManager.put("Spinner.font", new Font("Tahoma", Font.PLAIN, 12));
            UIManager.put("TextField.font", new Font("Tahoma", Font.PLAIN, 12));
            UIManager.put("Label.font", new Font("Tahoma", Font.PLAIN, 12));
            // Botones y desplegables "planos": respetan los colores de la paleta en ambos temas
            UIManager.put("ButtonUI", "javax.swing.plaf.basic.BasicButtonUI");
            UIManager.put("ComboBoxUI", "javax.swing.plaf.basic.BasicComboBoxUI");
            UIManager.put("ProgressBarUI", "javax.swing.plaf.basic.BasicProgressBarUI");
            UIManager.put("ProgressBar.selectionForeground", Color.WHITE);
            UIManager.put("ProgressBar.selectionBackground", new Color(100, 116, 139));
            UIManager.put("ProgressBar.border", BorderFactory.createEmptyBorder());
            UIManager.put("Button.font", new Font("Tahoma", Font.BOLD, 12));
            UIManager.put("Button.background", new Color(241, 245, 249));
            UIManager.put("Button.foreground", COLOR_TEXT_PRIMARY);
            UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
                    BorderFactory.createEmptyBorder(5, 14, 5, 14)));
            UIManager.put("ComboBox.background", Color.WHITE);
            UIManager.put("ComboBox.selectionBackground", new Color(224, 231, 255));
            UIManager.put("ComboBox.selectionForeground", COLOR_TEXT_PRIMARY);
        } catch (Exception ignored) {}
        guardarUIOriginal();

        initModels();
        initComponents();
        refreshAll();
    }

    private void initModels() {
        cbAlumnosModel1 = new DefaultComboBoxModel<>();
        cbAlumnosModel2 = new DefaultComboBoxModel<>();
        cbAlumnosModel3 = new DefaultComboBoxModel<>();
        cbAlumnosModel4 = new DefaultComboBoxModel<>();

        cbCarrerasModel1 = new DefaultComboBoxModel<>();
        cbCarrerasModel2 = new DefaultComboBoxModel<>();
        cbCarrerasModel3 = new DefaultComboBoxModel<>();
        cbCarrerasModel4 = new DefaultComboBoxModel<>();
        cbCarrerasModel5 = new DefaultComboBoxModel<>();

        cbMateriasModel = new DefaultComboBoxModel<>();

        cbBorradorCorrelativasModel = new DefaultComboBoxModel<>();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setUI(new PestaniasUI());
        tabbedPane.setOpaque(true);
        tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT); // nunca en dos filas
        tabbedPane.setBackground(COLOR_BG);
        tabbedPane.setFont(new Font("Tahoma", Font.BOLD, 13));

        tabbedPane.addTab("  Alta y Registro  ", createAltaPanel());
        tabbedPane.addTab("  Inscripciones  ", createInscripcionesPanel());
        tabbedPane.addTab("  Gestión de Cursadas  ", createGestionCursadasPanel());
        tabbedPane.addTab("  Estado & Avance  ", createEstadoAvancePanel());
        tabbedPane.addTab("  Planes de Estudio  ", createVisualizarPlanesPanel());

        getContentPane().setBackground(COLOR_BG);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(tabbedPane, BorderLayout.CENTER);

        // Pie: modo oscuro y tamaño de letra
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlFooter.setBackground(COLOR_BG);

        btnToggleTheme = new JButton("Modo oscuro");
        styleButton(btnToggleTheme, new Color(241, 245, 249), Color.BLACK);
        btnToggleTheme.setToolTipText("Cambiar entre modo claro y oscuro");

        JLabel lblLetra = new JLabel("Letra:");
        btnAchicarLetra = new JButton("A-");
        btnAgrandarLetra = new JButton("A+");
        styleButton(btnAchicarLetra, new Color(241, 245, 249), Color.BLACK);
        styleButton(btnAgrandarLetra, new Color(241, 245, 249), Color.BLACK);
        btnAchicarLetra.setToolTipText("Achicar letra (Ctrl -)");
        btnAgrandarLetra.setToolTipText("Agrandar letra (Ctrl +)");
        lblTamanioLetra = new JLabel("100%");
        lblTamanioLetra.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblTamanioLetra.setHorizontalAlignment(SwingConstants.CENTER);

        pnlFooter.add(lblLetra);
        pnlFooter.add(btnAchicarLetra);
        pnlFooter.add(lblTamanioLetra);
        pnlFooter.add(btnAgrandarLetra);
        pnlFooter.add(Box.createHorizontalStrut(10));
        pnlFooter.add(btnToggleTheme);

        getContentPane().add(pnlFooter, BorderLayout.SOUTH);

        btnToggleTheme.addActionListener((ActionEvent e) -> toggleTheme());
        btnAgrandarLetra.addActionListener((ActionEvent e) -> increaseFontSize());
        btnAchicarLetra.addActionListener((ActionEvent e) -> decreaseFontSize());

        // Atajos de teclado: Ctrl + / Ctrl -
        JRootPane raiz = getRootPane();
        InputMap im = raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        int ctrl = java.awt.event.InputEvent.CTRL_DOWN_MASK;
        for (int tecla : new int[]{java.awt.event.KeyEvent.VK_PLUS, java.awt.event.KeyEvent.VK_ADD, java.awt.event.KeyEvent.VK_EQUALS}) {
            im.put(KeyStroke.getKeyStroke(tecla, ctrl), "agrandarLetra");
        }
        for (int tecla : new int[]{java.awt.event.KeyEvent.VK_MINUS, java.awt.event.KeyEvent.VK_SUBTRACT}) {
            im.put(KeyStroke.getKeyStroke(tecla, ctrl), "achicarLetra");
        }
        raiz.getActionMap().put("agrandarLetra", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { increaseFontSize(); }
        });
        raiz.getActionMap().put("achicarLetra", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { decreaseFontSize(); }
        });
    }

    // --- PESTAÑA 1: ALTA Y REGISTRO ---
    private JPanel createAltaPanel() {
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 12, 12));
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // --- PANEL IZQUIERDO CONTENEDOR (ALUMNOS + CARRERAS REGISTRADAS) ---
        // Alumnos ocupa más alto que Carreras registradas (60% / 40%)
        JPanel pnlIzquierdoContenedor = new JPanel(new GridBagLayout());
        pnlIzquierdoContenedor.setBackground(COLOR_BG);
        GridBagConstraints izq = new GridBagConstraints();
        izq.gridx = 0;
        izq.fill = GridBagConstraints.BOTH;
        izq.weightx = 1.0;

        // --- SUBPANEL 1: ALUMNOS ---
        JPanel pnlAlumnos = new JPanel(new BorderLayout(5, 5));
        stylePanelCard(pnlAlumnos, "REGISTRO DE ALUMNOS");

        JPanel pnlAlumnosForm = new JPanel(new GridBagLayout());
        pnlAlumnosForm.setBackground(COLOR_PANEL_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        pnlAlumnosForm.add(new JLabel("Legajo:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField txtLegajo = new JTextField();
        pnlAlumnosForm.add(txtLegajo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        pnlAlumnosForm.add(new JLabel("Nombre Completo:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField txtNombreAlumno = new JTextField();
        pnlAlumnosForm.add(txtNombreAlumno, gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.0;
        JButton btnRegistrarAlumno = new JButton("Registrar Alumno");
        styleButton(btnRegistrarAlumno, COLOR_PRIMARY, Color.WHITE);
        pnlAlumnosForm.add(btnRegistrarAlumno, gbc);

        tblAlumnos = new JTable(modeloSoloLectura(new Object[]{"Legajo", "Nombre", "Carreras Activas"}));
        tblAlumnos.setFillsViewportHeight(true);
        styleTable(tblAlumnos);
        JScrollPane spAlumnos = new JScrollPane(tblAlumnos);

        JPanel pnlAlumnosContenedor = new JPanel(new BorderLayout(5, 5));
        pnlAlumnosContenedor.setBackground(COLOR_PANEL_BG);
        pnlAlumnosContenedor.add(pnlAlumnosForm, BorderLayout.NORTH);
        pnlAlumnosContenedor.add(spAlumnos, BorderLayout.CENTER);
        pnlAlumnos.add(pnlAlumnosContenedor, BorderLayout.CENTER);
        izq.gridy = 0; izq.weighty = 0.6; izq.insets = new Insets(0, 0, 6, 0);
        pnlIzquierdoContenedor.add(pnlAlumnos, izq);

        // --- SUBPANEL 2: CARRERAS REGISTRADAS ---
        JPanel pnlCarrerasReg = new JPanel(new BorderLayout(5, 5));
        stylePanelCard(pnlCarrerasReg, "CARRERAS REGISTRADAS");

        tblCarreras = new JTable(modeloSoloLectura(new Object[]{"Código", "Nombre", "Materias", "Mín. Opt.", "Condición"})) {
            // Tooltip con la explicación de la condición de inscripción
            @Override
            public String getToolTipText(java.awt.event.MouseEvent ev) {
                int fila = rowAtPoint(ev.getPoint());
                int col = columnAtPoint(ev.getPoint());
                if (fila < 0) return null;
                if (col == 1) return (String) getModel().getValueAt(convertRowIndexToModel(fila), 1);
                if (col != 4) return null;
                Carrera c = controller.buscarCarreraPorCodigo((String) getModel().getValueAt(convertRowIndexToModel(fila), 0));
                return c == null ? null : DESCRIPCIONES_CONDICION[indiceCondicion(c.getPlanDeEstudios().getCondicionInscripcion())];
            }
        };
        tblCarreras.setFillsViewportHeight(true);
        styleTable(tblCarreras);
        anchosDeColumna(tblCarreras, 55, 300, 64, 70, 88);
        // Columnas cortas con ancho mínimo para que no se corten los encabezados; Nombre usa el resto
        int[] minimos = {55, 0, 64, 70, 88};
        for (int i = 0; i < minimos.length; i++) {
            if (minimos[i] > 0) tblCarreras.getColumnModel().getColumn(i).setMinWidth(minimos[i]);
        }
        JScrollPane spCarrerasReg = new JScrollPane(tblCarreras);
        pnlCarrerasReg.add(spCarrerasReg, BorderLayout.CENTER);

        izq.gridy = 1; izq.weighty = 0.4; izq.insets = new Insets(6, 0, 0, 0);
        pnlIzquierdoContenedor.add(pnlCarrerasReg, izq);

        // --- PANEL DERECHO: PLANES DE ESTUDIO (DINÁMICO) ---
        JPanel pnlCarreras = new JPanel(new BorderLayout(5, 5));
        stylePanelCard(pnlCarreras, "REGISTRO DE CARRERAS Y PLAN DE ESTUDIOS");

        // Formulario Superior de la Carrera
        JPanel pnlCarrerasForm = new JPanel(new GridBagLayout());
        pnlCarrerasForm.setBackground(COLOR_PANEL_BG);
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        pnlCarrerasForm.add(new JLabel("Código Carrera:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField txtCodCarrera = new JTextField();
        pnlCarrerasForm.add(txtCodCarrera, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        pnlCarrerasForm.add(new JLabel("Nombre Carrera:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField txtNombreCarrera = new JTextField();
        pnlCarrerasForm.add(txtNombreCarrera, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        pnlCarrerasForm.add(new JLabel("Mín. Optativas:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST;
        JSpinner spnMinOptativas = spinnerAngosto(new SpinnerNumberModel(0, 0, 10, 1));
        pnlCarrerasForm.add(spnMinOptativas, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // La condición de inscripción es del Plan de Estudios (Strategy), aplica a todas sus materias
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        pnlCarrerasForm.add(new JLabel("Condición Insc.:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<String> cbCondicionesStr = new JComboBox<>(OPCIONES_CONDICION);
        cbCondicionesStr.setToolTipText(DESCRIPCIONES_CONDICION[0]);
        cbCondicionesStr.addActionListener(e ->
                cbCondicionesStr.setToolTipText(DESCRIPCIONES_CONDICION[cbCondicionesStr.getSelectedIndex()]));
        pnlCarrerasForm.add(cbCondicionesStr, gbc);

        // Subformulario para Agregar Materias al Plan en Borrador
        JPanel pnlMateriaBorrador = new JPanel(new GridBagLayout());
        stylePanelCard(pnlMateriaBorrador, "AGREGAR MATERIA AL BORRADOR DEL PLAN");
        
        GridBagConstraints sgbc = new GridBagConstraints();
        sgbc.insets = new Insets(3, 3, 3, 3);
        sgbc.fill = GridBagConstraints.HORIZONTAL;

        sgbc.gridx = 0; sgbc.gridy = 0;
        pnlMateriaBorrador.add(new JLabel("Código Materia:"), sgbc);
        sgbc.gridx = 1; sgbc.weightx = 0.0;
        JTextField txtMatCod = new JTextField(8);
        txtMatCod.setMinimumSize(txtMatCod.getPreferredSize());
        pnlMateriaBorrador.add(txtMatCod, sgbc);

        sgbc.gridx = 2; sgbc.gridy = 0; sgbc.weightx = 0.0;
        pnlMateriaBorrador.add(new JLabel("Nombre Materia:"), sgbc);
        sgbc.gridx = 3; sgbc.weightx = 1.0;
        JTextField txtMatNombre = new JTextField();
        pnlMateriaBorrador.add(txtMatNombre, sgbc);

        sgbc.gridx = 0; sgbc.gridy = 1; sgbc.weightx = 0.0;
        pnlMateriaBorrador.add(new JLabel("Año:"), sgbc);
        sgbc.gridx = 1; sgbc.gridwidth = 3; sgbc.weightx = 1.0;
        JPanel pnlAnioCuatOpt = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlAnioCuatOpt.setOpaque(false);
        JSpinner spnMatAnio = spinnerAngosto(new SpinnerNumberModel(1, 1, 6, 1));
        JSpinner spnMatCuat = spinnerAngosto(new SpinnerNumberModel(1, 1, 2, 1)); // 1 o 2
        JCheckBox chkMatOptativa = new JCheckBox("Es optativa", false);
        chkMatOptativa.setOpaque(false);
        JCheckBox chkMatPromocionable = new JCheckBox("Es promocionable", false);
        chkMatPromocionable.setOpaque(false);
        pnlAnioCuatOpt.add(spnMatAnio);
        pnlAnioCuatOpt.add(Box.createHorizontalStrut(12));
        pnlAnioCuatOpt.add(new JLabel("Cuatrimestre (1 o 2):"));
        pnlAnioCuatOpt.add(spnMatCuat);
        pnlMateriaBorrador.add(pnlAnioCuatOpt, sgbc);
        sgbc.gridwidth = 1;

        sgbc.gridx = 0; sgbc.gridy = 2; sgbc.weightx = 0.0;
        pnlMateriaBorrador.add(new JLabel("Tipo:"), sgbc);
        sgbc.gridx = 1; sgbc.gridwidth = 3; sgbc.weightx = 1.0;
        JPanel pnlTipoMateria = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlTipoMateria.setOpaque(false);
        pnlTipoMateria.add(chkMatOptativa);
        pnlTipoMateria.add(Box.createHorizontalStrut(12));
        pnlTipoMateria.add(chkMatPromocionable);
        pnlMateriaBorrador.add(pnlTipoMateria, sgbc);
        sgbc.gridwidth = 1;

        sgbc.gridx = 0; sgbc.gridy = 3; sgbc.weightx = 0.0;
        pnlMateriaBorrador.add(new JLabel("Correlativas:"), sgbc);
        sgbc.gridx = 1; sgbc.gridwidth = 3; sgbc.weightx = 1.0;
        JPanel pnlCorrelativasSelector = new JPanel(new BorderLayout(5, 0));
        pnlCorrelativasSelector.setOpaque(false);
        JComboBox<MateriaBorrador> cbBorradorCorrelativas = new JComboBox<>(cbBorradorCorrelativasModel);
        cbBorradorCorrelativas.setPrototypeDisplayValue(
                new MateriaBorrador("XXXXXX", "Nombre de materia", 1, 1, false));
        JButton btnAgregarCorrelativaTemp = new JButton("Agregar correlativa");
        JButton btnLimpiarCorrelativasTemp = new JButton("Limpiar");
        styleButton(btnAgregarCorrelativaTemp, new Color(100, 116, 139), Color.WHITE);
        styleButton(btnLimpiarCorrelativasTemp, new Color(100, 116, 139), Color.WHITE);
        JPanel pnlBotonesCorrelativas = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlBotonesCorrelativas.setOpaque(false);
        pnlBotonesCorrelativas.add(btnAgregarCorrelativaTemp);
        pnlBotonesCorrelativas.add(btnLimpiarCorrelativasTemp);
        pnlCorrelativasSelector.add(cbBorradorCorrelativas, BorderLayout.CENTER);
        pnlMateriaBorrador.add(pnlCorrelativasSelector, sgbc);

        // Fila de abajo: botones y correlativas agregadas a la materia en edición
        sgbc.gridx = 1; sgbc.gridy = 4; sgbc.gridwidth = 3;
        lblCorrelativasSeleccionadasList = new JLabel("Ninguna seleccionada");
        lblCorrelativasSeleccionadasList.setFont(new Font("Tahoma", Font.ITALIC, 11));
        pnlBotonesCorrelativas.add(Box.createHorizontalStrut(8));
        pnlBotonesCorrelativas.add(lblCorrelativasSeleccionadasList);
        pnlMateriaBorrador.add(pnlBotonesCorrelativas, sgbc);

        sgbc.gridx = 1; sgbc.gridy = 5; sgbc.gridwidth = 3; sgbc.fill = GridBagConstraints.NONE;
        sgbc.anchor = GridBagConstraints.EAST;
        JButton btnAgregarMateriaAlBorrador = new JButton("Agregar Materia al Borrador");
        styleButton(btnAgregarMateriaAlBorrador, COLOR_PRIMARY, Color.WHITE);
        pnlMateriaBorrador.add(btnAgregarMateriaAlBorrador, sgbc);

        // Tabla de Borrador del Plan
        tblBorradorModel = modeloSoloLectura(new Object[]{"Código", "Nombre", "Año", "Cuat.", "Opt.", "Promo.", "Correlativas"});
        JTable tblBorrador = new JTable(tblBorradorModel);
        styleTable(tblBorrador);
        tblBorrador.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spBorrador = new JScrollPane(tblBorrador);
        spBorrador.setPreferredSize(new Dimension(300, 150));

        JButton btnQuitarMateriaBorrador = new JButton("Quitar materia seleccionada");
        styleButton(btnQuitarMateriaBorrador, new Color(100, 116, 139), Color.WHITE);

        // Botón de creación final de Carrera
        JButton btnRegistrarCarreraFinal = new JButton("Crear Carrera con Plan Borrador");
        styleButton(btnRegistrarCarreraFinal, new Color(100, 116, 139), Color.WHITE);

        JPanel pnlCarrerasContenedor = new JPanel(new BorderLayout(5, 5));
        pnlCarrerasContenedor.setBackground(COLOR_PANEL_BG);
        
        JPanel pnlCarrerasFormContainer = new JPanel(new BorderLayout(5, 5));
        pnlCarrerasFormContainer.setBackground(COLOR_PANEL_BG);
        pnlCarrerasFormContainer.add(pnlCarrerasForm, BorderLayout.NORTH);
        pnlCarrerasFormContainer.add(pnlMateriaBorrador, BorderLayout.CENTER);

        pnlCarrerasContenedor.add(pnlCarrerasFormContainer, BorderLayout.NORTH);
        pnlCarrerasContenedor.add(spBorrador, BorderLayout.CENTER);

        JPanel pnlBotonesBorrador = new JPanel(new BorderLayout(5, 5));
        pnlBotonesBorrador.setOpaque(false);
        JPanel pnlQuitar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlQuitar.setOpaque(false);
        pnlQuitar.add(btnQuitarMateriaBorrador);
        pnlBotonesBorrador.add(pnlQuitar, BorderLayout.NORTH);
        pnlBotonesBorrador.add(btnRegistrarCarreraFinal, BorderLayout.SOUTH);
        pnlCarrerasContenedor.add(pnlBotonesBorrador, BorderLayout.SOUTH);

        pnlCarreras.add(pnlCarrerasContenedor, BorderLayout.CENTER);

        mainPanel.add(pnlIzquierdoContenedor);
        mainPanel.add(pnlCarreras);

        // --- EVENTOS ALTA Y REGISTRO ---
        btnRegistrarAlumno.addActionListener((ActionEvent e) -> {
            String legajo = txtLegajo.getText().trim();
            String nombre = txtNombreAlumno.getText().trim();
            if (legajo.isEmpty() || nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos del Alumno.", "Falta Información", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                controller.registrarAlumno(legajo, nombre);
                txtLegajo.setText("");
                txtNombreAlumno.setText("");
                refreshAll();
                JOptionPane.showMessageDialog(this, "Alumno registrado con éxito.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnAgregarCorrelativaTemp.addActionListener((ActionEvent e) -> {
            MateriaBorrador mb = (MateriaBorrador) cbBorradorCorrelativas.getSelectedItem();
            if (mb != null) {
                if (!correlativasSeleccionadasParaMateriaActual.contains(mb.codigo)) {
                    correlativasSeleccionadasParaMateriaActual.add(mb.codigo);
                    lblCorrelativasSeleccionadasList.setText(String.join(", ", correlativasSeleccionadasParaMateriaActual));
                }
                // Dejar el desplegable sin selección para detectar elecciones pendientes
                cbBorradorCorrelativas.setSelectedItem(null);
            }
        });

        btnQuitarMateriaBorrador.addActionListener((ActionEvent e) -> {
            int fila = tblBorrador.getSelectedRow();
            if (fila < 0) {
                JOptionPane.showMessageDialog(this, "Seleccione una materia del borrador.", "Sin selección", JOptionPane.WARNING_MESSAGE);
                return;
            }
            MateriaBorrador quitar = materiasBorrador.get(tblBorrador.convertRowIndexToModel(fila));
            List<String> dependientes = new ArrayList<>();
            for (MateriaBorrador otra : materiasBorrador) {
                if (otra.codigosCorrelativas.contains(quitar.codigo)) dependientes.add(otra.nombre);
            }
            String msg = "¿Quitar " + quitar + " del borrador?";
            if (!dependientes.isEmpty()) {
                msg += "\nTambién se quitará como correlativa de: " + String.join(", ", dependientes) + ".";
            }
            if (JOptionPane.showConfirmDialog(this, msg, "Quitar materia", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            materiasBorrador.remove(quitar);
            for (MateriaBorrador otra : materiasBorrador) {
                otra.codigosCorrelativas.remove(quitar.codigo);
            }
            correlativasSeleccionadasParaMateriaActual.remove(quitar.codigo);
            lblCorrelativasSeleccionadasList.setText(correlativasSeleccionadasParaMateriaActual.isEmpty()
                    ? "Ninguna seleccionada" : String.join(", ", correlativasSeleccionadasParaMateriaActual));
            cbBorradorCorrelativasModel.removeElement(quitar);
            cbBorradorCorrelativas.setSelectedItem(null);
            refrescarTablaBorrador();
        });

        btnLimpiarCorrelativasTemp.addActionListener((ActionEvent e) -> {
            correlativasSeleccionadasParaMateriaActual.clear();
            lblCorrelativasSeleccionadasList.setText("Ninguna seleccionada");
        });

        btnAgregarMateriaAlBorrador.addActionListener((ActionEvent e) -> {
            String code = txtMatCod.getText().trim();
            String name = txtMatNombre.getText().trim();
            int anioVal = (int) spnMatAnio.getValue();
            int cuatVal = (int) spnMatCuat.getValue();
            boolean opt = chkMatOptativa.isSelected();
            if (code.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete el código y nombre de la materia.", "Falta Información", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validar que no se duplique en el borrador
            for (MateriaBorrador mb : materiasBorrador) {
                if (mb.codigo.equals(code)) {
                    JOptionPane.showMessageDialog(this, "Ya existe una materia con ese código en el borrador.", "Código Duplicado", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            // Si eligió una correlativa en el desplegable pero no la agregó, preguntar
            MateriaBorrador pendiente = (MateriaBorrador) cbBorradorCorrelativas.getSelectedItem();
            if (pendiente != null && !correlativasSeleccionadasParaMateriaActual.contains(pendiente.codigo)) {
                int resp = JOptionPane.showConfirmDialog(this,
                        "Elegiste " + pendiente + " en Correlativas pero no la agregaste.\n¿Querés agregarla como correlativa de " + name + "?",
                        "Correlativa sin agregar", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (resp == JOptionPane.CANCEL_OPTION || resp == JOptionPane.CLOSED_OPTION) {
                    return;
                }
                if (resp == JOptionPane.YES_OPTION) {
                    correlativasSeleccionadasParaMateriaActual.add(pendiente.codigo);
                }
            }

            int posicion = Materia.cuatrimestreAbsoluto(anioVal, cuatVal);
            for (MateriaBorrador corr : materiasBorrador) {
                if (correlativasSeleccionadasParaMateriaActual.contains(corr.codigo)
                        && Materia.cuatrimestreAbsoluto(corr.anio, corr.cuatrimestre) >= posicion) {
                    JOptionPane.showMessageDialog(this, "La correlativa " + corr + " debe dictarse en un cuatrimestre anterior a "
                            + anioVal + "º año, " + cuatVal + "º cuat.", "Correlativa inválida", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            MateriaBorrador mb = new MateriaBorrador(code, name, anioVal, cuatVal, opt);
            mb.promocionable = chkMatPromocionable.isSelected();
            mb.codigosCorrelativas.addAll(correlativasSeleccionadasParaMateriaActual);

            materiasBorrador.add(mb);

            // Agregar al combo de correlativas disponibles (sin dejarla seleccionada)
            cbBorradorCorrelativasModel.addElement(mb);
            cbBorradorCorrelativas.setSelectedItem(null);

            // Agregar a la tabla
            refrescarTablaBorrador();

            // Limpiar campos individuales de la materia
            txtMatCod.setText("");
            txtMatNombre.setText("");
            spnMatAnio.setValue(1);
            spnMatCuat.setValue(1);
            chkMatOptativa.setSelected(false);
            chkMatPromocionable.setSelected(false);
            correlativasSeleccionadasParaMateriaActual = new ArrayList<>();
            lblCorrelativasSeleccionadasList.setText("Ninguna seleccionada");
        });

        btnRegistrarCarreraFinal.addActionListener((ActionEvent e) -> {
            String cod = txtCodCarrera.getText().trim();
            String name = txtNombreCarrera.getText().trim();
            int minOpt = (int) spnMinOptativas.getValue();

            if (cod.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete el código y nombre de la carrera.", "Falta Información", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (materiasBorrador.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El plan de estudios debe tener al menos una materia.", "Plan Vacío", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // Instanciar el Plan mediante el Builder
                PlanDeEstudios.Builder builder = new PlanDeEstudios.Builder()
                        .cantMinimaOptativas(minOpt)
                        .condicionInscripcion(crearCondicion(cbCondicionesStr.getSelectedIndex()));

                // 1. Registrar materias primero
                for (MateriaBorrador mb : materiasBorrador) {
                    if (mb.esOptativa) {
                        builder.agregarMateriaOptativa(mb.codigo, mb.nombre, mb.anio, mb.cuatrimestre);
                    } else {
                        builder.agregarMateriaObligatoria(mb.codigo, mb.nombre, mb.anio, mb.cuatrimestre);
                    }
                }

                // Régimen de promoción
                for (MateriaBorrador mb : materiasBorrador) {
                    if (mb.promocionable) {
                        builder.marcarPromocionable(mb.codigo);
                    }
                }

                // 2. Configurar correlativas
                for (MateriaBorrador mb : materiasBorrador) {
                    for (String corrCod : mb.codigosCorrelativas) {
                        builder.agregarCorrelativa(mb.codigo, corrCod);
                    }
                }

                PlanDeEstudios plan = builder.build();
                Carrera carrera = new Carrera(cod, name, plan);
                controller.registrarCarrera(carrera);

                // Limpiar
                txtCodCarrera.setText("");
                txtNombreCarrera.setText("");
                spnMinOptativas.setValue(0);
                cbCondicionesStr.setSelectedIndex(0);
                materiasBorrador.clear();
                tblBorradorModel.setRowCount(0);
                cbBorradorCorrelativasModel.removeAllElements();
                
                refreshAll();
                JOptionPane.showMessageDialog(this, "Carrera y Plan de Estudios creados con éxito.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Registrar Carrera", JOptionPane.ERROR_MESSAGE);
            }
        });

        return mainPanel;
    }

    // --- PESTAÑA 2: INSCRIPCIONES ---
    private JPanel createInscripcionesPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 12));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Panel Izquierdo: Inscripción Carrera
        JPanel pnlInsCarrera = new JPanel(new GridBagLayout());
        stylePanelCard(pnlInsCarrera, "INSCRIPCIÓN A CARRERA");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; gbc.gridwidth = 1;
        pnlInsCarrera.add(new JLabel("Seleccione Alumno:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<Alumno> cbAlumnos1 = new JComboBox<>(cbAlumnosModel1);
        pnlInsCarrera.add(cbAlumnos1, gbc);

        gbc.gridy = 2; gbc.gridx = 0; gbc.weightx = 0.0;
        pnlInsCarrera.add(new JLabel("Seleccione Carrera:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<Carrera> cbCarreras1 = new JComboBox<>(cbCarrerasModel1);
        pnlInsCarrera.add(cbCarreras1, gbc);

        gbc.gridy = 3; gbc.gridx = 1; gbc.weightx = 0.0;
        lblSinCarrerasDisponibles = new JLabel("El alumno ya está inscripto en todas las carreras.");
        lblSinCarrerasDisponibles.setFont(new Font("Tahoma", Font.ITALIC, 11));
        lblSinCarrerasDisponibles.setForeground(new Color(100, 116, 139));
        lblSinCarrerasDisponibles.setVisible(false);
        pnlInsCarrera.add(lblSinCarrerasDisponibles, gbc);

        gbc.gridy = 4; gbc.gridx = 1; gbc.weightx = 0.0;
        JButton btnInscribirCarrera = new JButton("Inscribir a Carrera");
        styleButton(btnInscribirCarrera, COLOR_PRIMARY, Color.WHITE);
        pnlInsCarrera.add(btnInscribirCarrera, gbc);

        // Carreras en las que el alumno ya está inscripto
        gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2; gbc.insets = new Insets(18, 10, 4, 10);
        JLabel lblCarrerasAlumno = new JLabel("Carreras del alumno");
        lblCarrerasAlumno.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblCarrerasAlumno.setForeground(COLOR_PRIMARY);
        pnlInsCarrera.add(lblCarrerasAlumno, gbc);

        gbc.gridy = 6; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH; gbc.insets = new Insets(4, 10, 10, 10);
        tblCarrerasAlumnoModel = modeloSoloLectura(new Object[]{"Código", "Carrera", "Materias aprobadas"});
        JTable tblCarrerasAlumno = new JTable(tblCarrerasAlumnoModel);
        styleTable(tblCarrerasAlumno);
        anchosDeColumna(tblCarrerasAlumno, 60, 260, 120);
        tblCarrerasAlumno.setFillsViewportHeight(true);
        pnlInsCarrera.add(new JScrollPane(tblCarrerasAlumno), gbc);

        // Panel Derecho: Inscripción Materia (Estilo SIU-Guaraní)
        JPanel pnlInsMateria = new JPanel(new BorderLayout(5, 5));
        stylePanelCard(pnlInsMateria, "AUTOGESTIÓN DE INSCRIPCIÓN A MATERIAS");

        // Encabezado del SIU con Selectores y Filtro
        JPanel pnlSIUHeader = new JPanel(new GridBagLayout());
        pnlSIUHeader.setBackground(COLOR_PANEL_BG);
        GridBagConstraints hgbc = new GridBagConstraints();
        hgbc.insets = new Insets(4, 4, 4, 4);
        hgbc.fill = GridBagConstraints.HORIZONTAL;

        hgbc.gridy = 1; hgbc.gridx = 0; hgbc.weightx = 0.0; hgbc.gridwidth = 1;
        pnlSIUHeader.add(new JLabel("Alumno:"), hgbc);
        hgbc.gridx = 1; hgbc.weightx = 1.0;
        cbAlumnos2 = new JComboBox<>(cbAlumnosModel2);
        pnlSIUHeader.add(cbAlumnos2, hgbc);

        hgbc.gridy = 2; hgbc.gridx = 0; hgbc.weightx = 0.0;
        pnlSIUHeader.add(new JLabel("Carrera:"), hgbc);
        hgbc.gridx = 1; hgbc.weightx = 1.0;
        cbCarreras2 = new JComboBox<>(cbCarrerasModel2);
        pnlSIUHeader.add(cbCarreras2, hgbc);

        hgbc.gridy = 4; hgbc.gridx = 1;
        lblSinCarrerasSIU = new JLabel("El alumno no está inscripto en ninguna carrera. Inscribalo en el panel de la izquierda.");
        lblSinCarrerasSIU.setFont(new Font("Tahoma", Font.ITALIC, 11));
        lblSinCarrerasSIU.setForeground(new Color(220, 38, 38));
        lblSinCarrerasSIU.setVisible(false);
        pnlSIUHeader.add(lblSinCarrerasSIU, hgbc);

        hgbc.gridy = 5; hgbc.gridx = 0; hgbc.weightx = 0.0;
        pnlSIUHeader.add(new JLabel("Año lectivo:"), hgbc);
        hgbc.gridx = 1; hgbc.weightx = 1.0; hgbc.fill = GridBagConstraints.NONE; hgbc.anchor = GridBagConstraints.WEST;
        spnAnioLectivo = new JSpinner(new SpinnerNumberModel(java.time.Year.now().getValue(), 2000, 2100, 1));
        spnAnioLectivo.setEditor(new JSpinner.NumberEditor(spnAnioLectivo, "#"));
        ((JSpinner.DefaultEditor) spnAnioLectivo.getEditor()).getTextField().setColumns(4);
        pnlSIUHeader.add(spnAnioLectivo, hgbc);
        hgbc.fill = GridBagConstraints.HORIZONTAL;

        // Filtro de Cuatrimestres
        hgbc.gridy = 3; hgbc.gridx = 0; hgbc.weightx = 0.0;
        pnlSIUHeader.add(new JLabel("Período:"), hgbc);
        hgbc.gridx = 1; hgbc.weightx = 1.0;
        JPanel pnlFiltroCuat = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlFiltroCuat.setBackground(COLOR_PANEL_BG);
        
        rbCuat1 = new JRadioButton("1º Cuatrimestre", false);
        rbCuat2 = new JRadioButton("2º Cuatrimestre", false);
        rbCuatTodas = new JRadioButton("Ver Todas", true);
        rbCuat1.setBackground(COLOR_PANEL_BG);
        rbCuat2.setBackground(COLOR_PANEL_BG);
        rbCuatTodas.setBackground(COLOR_PANEL_BG);

        ButtonGroup bgCuat = new ButtonGroup();
        bgCuat.add(rbCuat1);
        bgCuat.add(rbCuat2);
        bgCuat.add(rbCuatTodas);

        pnlFiltroCuat.add(rbCuat1);
        pnlFiltroCuat.add(rbCuat2);
        pnlFiltroCuat.add(rbCuatTodas);
        pnlSIUHeader.add(pnlFiltroCuat, hgbc);

        pnlInsMateria.add(pnlSIUHeader, BorderLayout.NORTH);

        // Tabla SIU
        tblMateriasSIUModel = modeloSoloLectura(new Object[]{"Código", "Materia", "Año", "Cuat.", "Tipo", "Estado"});
        tblMateriasSIU = new JTable(tblMateriasSIUModel) {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent ev) {
                int fila = rowAtPoint(ev.getPoint());
                return fila < 0 ? null : (String) getModel().getValueAt(fila, 1);
            }
        };
        tblMateriasSIU.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleTable(tblMateriasSIU);
        anchosDeColumna(tblMateriasSIU, 54, 260, 36, 46, 76, 130);
        int[] minimosSIU = {54, 0, 36, 46, 76, 130};
        for (int i = 0; i < minimosSIU.length; i++) {
            if (minimosSIU[i] > 0) tblMateriasSIU.getColumnModel().getColumn(i).setMinWidth(minimosSIU[i]);
        }
        tblMateriasSIU.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
                Component c = super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground(tono(colorDeEstado(String.valueOf(valor))));
                return c;
            }
        });
        JScrollPane spSIUMaterias = new JScrollPane(tblMateriasSIU);
        pnlInsMateria.add(spSIUMaterias, BorderLayout.CENTER);

        // Botón de Acción
        JButton btnInscribirMateriaSIU = new JButton("Inscribirse a la Materia Seleccionada");
        styleButton(btnInscribirMateriaSIU, new Color(100, 116, 139), Color.WHITE);
        pnlInsMateria.add(btnInscribirMateriaSIU, BorderLayout.SOUTH);

        panel.add(pnlInsCarrera);
        panel.add(pnlInsMateria);

        // Listeners del SIU
        cbAlumnos1.addActionListener((ActionEvent e) ->
                cargarCarrerasDisponiblesParaInscripcion((Carrera) cbCarrerasModel1.getSelectedItem()));
        cbAlumnos2.addActionListener((ActionEvent e) -> {
            cargarCarrerasDelAlumnoSIU((Carrera) cbCarrerasModel2.getSelectedItem());
            updateMateriasSIUTable();
        });
        cbCarreras2.addActionListener((ActionEvent e) -> updateMateriasSIUTable());
        rbCuat1.addActionListener((ActionEvent e) -> updateMateriasSIUTable());
        rbCuat2.addActionListener((ActionEvent e) -> updateMateriasSIUTable());
        rbCuatTodas.addActionListener((ActionEvent e) -> updateMateriasSIUTable());

        // Dinámica del botón
        tblMateriasSIU.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                int selected = tblMateriasSIU.getSelectedRow();
                if (selected >= 0) {
                    String estado = (String) tblMateriasSIUModel.getValueAt(selected, 5);
                    String nombreMat = (String) tblMateriasSIUModel.getValueAt(selected, 1);
                    switch (estado) {
                        case EST_APROBADA:
                            btnInscribirMateriaSIU.setEnabled(false);
                            btnInscribirMateriaSIU.setText("Materia ya aprobada");
                            break;
                        case EST_REGULAR:
                            btnInscribirMateriaSIU.setEnabled(false);
                            btnInscribirMateriaSIU.setText("Ya regularizada: falta rendir el final");
                            break;
                        case EST_CURSANDO:
                            btnInscribirMateriaSIU.setEnabled(false);
                            btnInscribirMateriaSIU.setText("Ya está cursando esta materia");
                            break;
                        case EST_NO_HABILITADA:
                            btnInscribirMateriaSIU.setEnabled(true);
                            btnInscribirMateriaSIU.setText("Ver por qué no está habilitada " + nombreMat);
                            break;
                        default:
                            btnInscribirMateriaSIU.setEnabled(true);
                            btnInscribirMateriaSIU.setText("Inscribirse a " + nombreMat);
                    }
                } else {
                    btnInscribirMateriaSIU.setEnabled(false);
                    btnInscribirMateriaSIU.setText("Inscribirse a la Materia Seleccionada");
                }
            }
        });

        btnInscribirCarrera.addActionListener((ActionEvent e) -> {
            Alumno al = (Alumno) cbAlumnos1.getSelectedItem();
            Carrera ca = (Carrera) cbCarreras1.getSelectedItem();
            if (al == null || ca == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un Alumno y una Carrera.", "Falta Selección", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                controller.inscribirAlumnoEnCarrera(al.getLegajo(), ca.getCodigo());
                refreshAll();
                cbAlumnos2.setSelectedItem(al);
                cbCarreras2.setSelectedItem(ca);
                JOptionPane.showMessageDialog(this, "Alumno " + al.getNombre() + " inscripto a carrera " + ca.getNombre() + ".");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnInscribirMateriaSIU.addActionListener((ActionEvent e) -> {
            Alumno al = (Alumno) cbAlumnos2.getSelectedItem();
            Carrera ca = (Carrera) cbCarreras2.getSelectedItem();
            int selectedRow = tblMateriasSIU.getSelectedRow();

            if (al == null || ca == null || selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Seleccione un Alumno, Carrera y una Materia de la tabla.", "Falta Selección", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String matCodigo = (String) tblMateriasSIUModel.getValueAt(selectedRow, 0);
            Materia ma = ca.getPlanDeEstudios().buscarMateriaPorCodigo(matCodigo);
            String estado = (String) tblMateriasSIUModel.getValueAt(selectedRow, 5);

            if (ma != null) {
                if (EST_NO_HABILITADA.equals(estado)) {
                    // La propia condición de inscripción (Strategy) informa qué le falta al alumno
                    CondicionInscripcion condPlan = ca.getPlanDeEstudios().getCondicionInscripcion();
                    List<String> pendientes = controller.getRequisitosPendientes(al, ma, ca);
                    StringBuilder report = new StringBuilder();
                    for (String pend : pendientes) {
                        report.append("- ").append(pend).append("\n");
                    }
                    JOptionPane.showMessageDialog(this,
                            "No se puede realizar la inscripción en: " + ma.getNombre() + "\n\n" +
                            "Motivo: no cumple la " + condPlan.getNombre() + ".\n\n" +
                            "Requisitos pendientes:\n" + report,
                            "Inscripción rechazada",
                            JOptionPane.WARNING_MESSAGE);
                } else {
                    // Inscripción válida
                    try {
                        // La cursada se registra en el año lectivo elegido y en el cuatrimestre de la materia
                        int anioLectivo = (int) spnAnioLectivo.getValue();
                        int cuatCursada = ma.getCuatrimestre();
                        controller.inscribirAlumnoEnMateria(al, ma, ca, anioLectivo, cuatCursada);
                        refreshAll();
                        JOptionPane.showMessageDialog(this, "¡Inscripción exitosa a " + ma.getNombre() + "!\n"
                                + "Período: " + textoPeriodo(ma) + " (año lectivo " + anioLectivo + ").");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al inscribir", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        return panel;
    }

    // --- PESTAÑA 3: GESTIÓN DE CURSADAS (paneles según el estado) ---
    private JPanel createGestionCursadasPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Panel Norte: selección de alumno y filtro
        JPanel pnlSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        stylePanelCard(pnlSelector, "");
        pnlSelector.add(new JLabel("Alumno:"));
        JComboBox<Alumno> cbAlumnos3 = new JComboBox<>(cbAlumnosModel3);
        pnlSelector.add(cbAlumnos3);
        pnlSelector.add(Box.createHorizontalStrut(20));
        chkSoloPendientes = new JCheckBox("Solo cursadas con acciones pendientes", false);
        chkSoloPendientes.setOpaque(false);
        pnlSelector.add(chkSoloPendientes);
        panel.add(pnlSelector, BorderLayout.NORTH);

        // Panel Central: tabla de cursadas
        tblCursadas = new JTable(modeloSoloLectura(
                new Object[]{"Código", "Materia", "Período", "Estado", "Parcial", "Final"}));
        tblCursadas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleTable(tblCursadas);
        anchosDeColumna(tblCursadas, 56, 200, 172, 135, 52, 78);
        int[] minimosCur = {56, 130, 165, 130, 48, 70};
        for (int i = 0; i < minimosCur.length; i++) {
            if (minimosCur[i] > 0) tblCursadas.getColumnModel().getColumn(i).setMinWidth(minimosCur[i]);
        }
        tblCursadas.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
                Component c = super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground(tono(colorDeEstadoCursada(String.valueOf(valor))));
                return c;
            }
        });
        JScrollPane spCursadas = new JScrollPane(tblCursadas);
        panel.add(spCursadas, BorderLayout.CENTER);

        // Panel Derecho: resumen y acciones según el estado de la cursada
        JPanel pnlControlesDerecho = new JPanel(new BorderLayout(8, 8));
        pnlControlesDerecho.setPreferredSize(new Dimension(440, 400));
        stylePanelCard(pnlControlesDerecho, "CICLO DE VIDA DE LA CURSADA");

        lblCursadaSeleccionadaInfo = new JLabel("Ninguna cursada seleccionada");
        lblCursadaSeleccionadaInfo.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblCursadaSeleccionadaInfo.setForeground(COLOR_TEXT_PRIMARY);
        lblResumenCursada = new JLabel(" ");
        lblResumenCursada.setFont(new Font("Tahoma", Font.PLAIN, 13));
        JPanel pnlResumen = new JPanel(new BorderLayout(4, 4));
        pnlResumen.setOpaque(false);
        pnlResumen.add(lblCursadaSeleccionadaInfo, BorderLayout.NORTH);
        pnlResumen.add(lblResumenCursada, BorderLayout.CENTER);
        pnlControlesDerecho.add(pnlResumen, BorderLayout.NORTH);

        // CardLayout: las acciones disponibles dependen del estado de la cursada
        cardLayoutAcciones = new CardLayout();
        pnlAccionesContenedor = new JPanel(cardLayoutAcciones);
        pnlAccionesContenedor.setBackground(COLOR_PANEL_BG);
        pnlAccionesContenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        // Sin selección
        JPanel cardNinguno = new JPanel(new GridBagLayout());
        cardNinguno.setBackground(COLOR_PANEL_BG);
        JLabel lblNinguno = new JLabel("<html><center>Seleccione una cursada de la tabla<br>para ver las acciones de su estado.</center></html>");
        lblNinguno.setFont(new Font("Tahoma", Font.ITALIC, 12));
        cardNinguno.add(lblNinguno);
        pnlAccionesContenedor.add(cardNinguno, "NINGUNO");

        // Inscripto: registrar la nota del parcial
        JPanel cardInscripto = nuevaTarjetaAccion("Siguiente paso: rendir el parcial");
        GridBagConstraints cgbc = restriccionesTarjeta();
        cgbc.gridy = 1; cgbc.gridwidth = 1;
        cardInscripto.add(new JLabel("Nota del parcial (1 a 10):"), cgbc);
        cgbc.gridx = 1; cgbc.fill = GridBagConstraints.NONE;
        JSpinner spnNotaParcial = spinnerAngosto(new SpinnerNumberModel(7, 1, 10, 1));
        cardInscripto.add(spnNotaParcial, cgbc);
        cgbc.fill = GridBagConstraints.HORIZONTAL;
        cgbc.gridx = 0; cgbc.gridy = 2; cgbc.gridwidth = 2;
        cardInscripto.add(notaAyuda("Con 4 o más el parcial queda aprobado."), cgbc);
        cgbc.gridy = 3;
        JButton btnRegistrarNotaParcial = new JButton("Registrar nota del parcial");
        styleButton(btnRegistrarNotaParcial, COLOR_PRIMARY, Color.WHITE);
        cardInscripto.add(btnRegistrarNotaParcial, cgbc);
        pnlAccionesContenedor.add(cardInscripto, "Inscripto");

        // Parcial aprobado: cerrar la cursada (regulariza, promociona o desaprueba)
        JPanel cardParcialAprobado = nuevaTarjetaAccion("Siguiente paso: cerrar la cursada");
        cgbc = restriccionesTarjeta();
        rbRegulariza = new JRadioButton("Regulariza (queda pendiente el final)", true);
        rbPromociona = new JRadioButton("Promociona (aprueba sin final)");
        rbDesaprueba = new JRadioButton("Desaprueba la cursada (debe recursar)");
        ButtonGroup bgCierre = new ButtonGroup();
        for (JRadioButton rb : new JRadioButton[]{rbRegulariza, rbPromociona, rbDesaprueba}) {
            bgCierre.add(rb);
            chkParcialAprobadoTheme(rb);
        }
        cgbc.gridy = 1; cardParcialAprobado.add(rbRegulariza, cgbc);
        cgbc.gridy = 2; cardParcialAprobado.add(rbPromociona, cgbc);
        cgbc.gridy = 3;
        lblPromoInfo = notaAyuda(" ");
        cardParcialAprobado.add(lblPromoInfo, cgbc);
        cgbc.gridy = 4; cardParcialAprobado.add(rbDesaprueba, cgbc);
        cgbc.gridy = 5;
        JButton btnFinalizarCur = new JButton("Cerrar cursada");
        styleButton(btnFinalizarCur, COLOR_PRIMARY, Color.WHITE);
        cardParcialAprobado.add(btnFinalizarCur, cgbc);
        pnlAccionesContenedor.add(cardParcialAprobado, "ParcialAprobado");

        // Cursada aprobada (regular): registrar el final
        JPanel cardCursadaAprobada = nuevaTarjetaAccion("Siguiente paso: rendir el examen final");
        cgbc = restriccionesTarjeta();
        cgbc.gridy = 1; cgbc.gridwidth = 1;
        cardCursadaAprobada.add(new JLabel("Nota del final (1 a 10):"), cgbc);
        cgbc.gridx = 1; cgbc.fill = GridBagConstraints.NONE;
        JSpinner spnNotaFinal = spinnerAngosto(new SpinnerNumberModel(7, 1, 10, 1));
        cardCursadaAprobada.add(spnNotaFinal, cgbc);
        cgbc.fill = GridBagConstraints.HORIZONTAL;
        cgbc.gridx = 0; cgbc.gridy = 2; cgbc.gridwidth = 2;
        cardCursadaAprobada.add(notaAyuda("Con 4 o más el final queda aprobado."), cgbc);
        cgbc.gridy = 3;
        lblFinalPrevio = notaAyuda(" ");
        lblFinalPrevio.setForeground(COLOR_ERROR);
        cardCursadaAprobada.add(lblFinalPrevio, cgbc);
        cgbc.gridy = 4;
        JButton btnRegistrarFinal = new JButton("Registrar nota del final");
        styleButton(btnRegistrarFinal, new Color(100, 116, 139), Color.WHITE);
        cardCursadaAprobada.add(btnRegistrarFinal, cgbc);
        pnlAccionesContenedor.add(cardCursadaAprobada, "CursadaAprobada");

        // Parcial desaprobado: la cursada solo puede cerrarse como desaprobada
        JPanel cardParcialDesaprobado = nuevaTarjetaAccion("El parcial fue desaprobado");
        cgbc = restriccionesTarjeta();
        cgbc.gridy = 1;
        cardParcialDesaprobado.add(notaAyuda("La cursada queda desaprobada y el alumno debe recursar."), cgbc);
        cgbc.gridy = 2;
        JButton btnFinalizarDesaprobada = new JButton("Cerrar cursada como desaprobada");
        styleButton(btnFinalizarDesaprobada, COLOR_ERROR, Color.WHITE);
        cardParcialDesaprobado.add(btnFinalizarDesaprobada, cgbc);
        pnlAccionesContenedor.add(cardParcialDesaprobado, "ParcialDesaprobado");

        // Estados sin acciones (aprobada, promocionada, desaprobada)
        JPanel cardTerminal = new JPanel(new GridBagLayout());
        cardTerminal.setBackground(COLOR_PANEL_BG);
        lblTerminalMsg = new JLabel(" ");
        lblTerminalMsg.setFont(new Font("Tahoma", Font.BOLD, 12));
        cardTerminal.add(lblTerminalMsg);
        pnlAccionesContenedor.add(cardTerminal, "TERMINAL");

        pnlControlesDerecho.add(pnlAccionesContenedor, BorderLayout.CENTER);

        panel.add(pnlControlesDerecho, BorderLayout.EAST);

        // --- Eventos ---
        cbAlumnos3.addActionListener((ActionEvent e) -> {
            updateCursadasTable();
            updateContextualActionPanel();
        });
        chkSoloPendientes.addActionListener((ActionEvent e) -> {
            updateCursadasTable();
            updateContextualActionPanel();
        });
        tblCursadas.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                updateContextualActionPanel();
            }
        });

        btnRegistrarNotaParcial.addActionListener((ActionEvent e) -> {
            Cursada cur = getSelectedCursada();
            if (cur == null) return;
            int nota = (int) spnNotaParcial.getValue();
            ejecutarAccionCursada(cur, () -> controller.registrarNotaParcial(cur, nota),
                    nota >= 4 ? "Parcial aprobado con " + nota + "." : "Parcial desaprobado (" + nota + ").");
        });

        btnFinalizarCur.addActionListener((ActionEvent e) -> {
            Cursada cur = getSelectedCursada();
            if (cur == null) return;
            boolean promo = rbPromociona.isSelected();
            boolean aprueba = !rbDesaprueba.isSelected();
            ejecutarAccionCursada(cur, () -> controller.finalizarCursada(cur, aprueba, promo),
                    promo ? "¡Materia promocionada!" : (aprueba ? "Cursada regularizada. Queda pendiente el final."
                            : "Cursada desaprobada. Debe recursar."));
        });

        btnFinalizarDesaprobada.addActionListener((ActionEvent e) -> {
            Cursada cur = getSelectedCursada();
            if (cur == null) return;
            ejecutarAccionCursada(cur, () -> controller.finalizarCursada(cur, false, false),
                    "Cursada cerrada como desaprobada. Debe recursar.");
        });

        btnRegistrarFinal.addActionListener((ActionEvent e) -> {
            Cursada cur = getSelectedCursada();
            if (cur == null) return;
            int nota = (int) spnNotaFinal.getValue();
            ejecutarAccionCursada(cur, () -> controller.registrarNotaFinal(cur, nota),
                    nota >= 4 ? "¡Final aprobado con " + nota + "!" : "Final desaprobado (" + nota + "). Puede volver a rendirlo.");
        });

        return panel;
    }

    private JPanel nuevaTarjetaAccion(String titulo) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(COLOR_PANEL_BG);
        GridBagConstraints c = restriccionesTarjeta();
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 12));
        lbl.setForeground(COLOR_PRIMARY);
        card.add(lbl, c);
        return card;
    }

    private GridBagConstraints restriccionesTarjeta() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.weightx = 1.0;
        return c;
    }

    private JLabel notaAyuda(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Tahoma", Font.ITALIC, 11));
        lbl.setForeground(new Color(100, 116, 139));
        return lbl;
    }

    /** Ejecuta una acción del ciclo de vida, refresca la pantalla y mantiene seleccionada la cursada. */
    private void ejecutarAccionCursada(Cursada cur, Runnable accion, String mensajeExito) {
        try {
            accion.run();
            refreshAll();
            int fila = cursadasMostradas.indexOf(cur);
            if (fila >= 0) {
                tblCursadas.setRowSelectionInterval(fila, fila);
            }
            updateContextualActionPanel();
            JOptionPane.showMessageDialog(this, mensajeExito);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chkParcialAprobadoTheme(AbstractButton c) {
        c.setBackground(COLOR_PANEL_BG);
        c.setFont(new Font("Tahoma", Font.PLAIN, 12));
    }

    private Cursada getSelectedCursada() {
        int fila = tblCursadas.getSelectedRow();
        if (fila >= 0 && fila < cursadasMostradas.size()) {
            return cursadasMostradas.get(fila);
        }
        return null;
    }

    private static String ordinal(int n) {
        switch (n) {
            case 1: return "1er";
            case 2: return "2do";
            case 3: return "3er";
            case 4: return "4to";
            case 5: return "5to";
            case 6: return "6to";
            default: return n + "º";
        }
    }

    /** Período de la materia dentro del plan, por ejemplo "1er año - 2do cuatrimestre". */
    private static String textoPeriodo(Materia m) {
        return ordinal(m.getAnio()) + " año - " + ordinal(m.getCuatrimestre()) + " cuatrimestre";
    }

    /** Nombre del estado de la cursada para mostrar al usuario. */
    private static String nombreEstadoCursada(Cursada c) {
        switch (c.getEstado().getNombre()) {
            case "Inscripto": return "Inscripto";
            case "ParcialAprobado": return "Parcial aprobado";
            case "ParcialDesaprobado": return "Parcial desaprobado";
            case "CursadaAprobada": return c.isFinalAprobado() ? "Aprobada con final" : "Regular";
            case "Promocionada": return "Promocionada";
            case "CursadaDesaprobada": return "Cursada desaprobada";
            default: return c.getEstado().getNombre();
        }
    }

    private static Color colorDeEstadoCursada(String estado) {
        switch (estado) {
            case "Aprobada con final":
            case "Promocionada": return new Color(22, 163, 74);
            case "Regular": return new Color(217, 119, 6);
            case "Inscripto":
            case "Parcial aprobado": return new Color(37, 99, 235);
            default: return new Color(220, 38, 38);
        }
    }

    /** Una cursada tiene acciones pendientes si todavía no llegó a un estado final. */
    private static boolean tieneAccionesPendientes(Cursada c) {
        String est = c.getEstado().getNombre();
        return "Inscripto".equals(est) || "ParcialAprobado".equals(est) || "ParcialDesaprobado".equals(est)
                || ("CursadaAprobada".equals(est) && !c.isFinalAprobado());
    }

    private static String textoNotaFinal(Cursada c) {
        if ("Promocionada".equals(c.getEstado().getNombre())) return "Promoción";
        if (c.getNotaFinal() < 0) return "-";
        return c.getNotaFinal() >= 4 ? String.valueOf(c.getNotaFinal()) : c.getNotaFinal() + " (desap.)";
    }

    private void updateContextualActionPanel() {
        Cursada cur = getSelectedCursada();
        if (cur == null) {
            lblCursadaSeleccionadaInfo.setText("Ninguna cursada seleccionada");
            lblResumenCursada.setText(" ");
            cardLayoutAcciones.show(pnlAccionesContenedor, "NINGUNO");
            return;
        }

        Materia m = cur.getMateria();
        Alumno al = (Alumno) cbAlumnosModel3.getSelectedItem();
        Carrera carrera = al == null ? null : controller.buscarCarreraDeMateria(al, m);
        String estado = nombreEstadoCursada(cur);
        lblCursadaSeleccionadaInfo.setText(m.getNombre() + " (" + m.getCodigo() + ")");
        lblResumenCursada.setText("<html>"
                + "Carrera: " + (carrera == null ? "-" : carrera.getNombre()) + "<br>"
                + "Período: " + textoPeriodo(m) + "<br>"
                + "Año lectivo: " + cur.getAnio() + "<br>"
                + "Estado: <b>" + estado + "</b><br>"
                + "Parcial: " + (cur.getNotaParcial() >= 0 ? cur.getNotaParcial() : "-")
                + " &nbsp;&nbsp; Final: " + textoNotaFinal(cur) + "<br>"
                + "Régimen de promoción: " + (m.esPromocionable() ? "Sí" : "No")
                + "</html>");

        String est = cur.getEstado().getNombre();
        if ("Inscripto".equals(est) || "ParcialDesaprobado".equals(est)) {
            cardLayoutAcciones.show(pnlAccionesContenedor, est);
        } else if ("ParcialAprobado".equals(est)) {
            rbPromociona.setEnabled(m.esPromocionable());
            lblPromoInfo.setText(m.esPromocionable() ? "Esta materia tiene régimen de promoción."
                    : "Esta materia no tiene régimen de promoción.");
            if (!m.esPromocionable() && rbPromociona.isSelected()) rbRegulariza.setSelected(true);
            cardLayoutAcciones.show(pnlAccionesContenedor, est);
        } else if ("CursadaAprobada".equals(est) && !cur.isFinalAprobado()) {
            lblFinalPrevio.setText(cur.getNotaFinal() >= 1
                    ? "Último final: " + cur.getNotaFinal() + " (desaprobado). Puede volver a rendirlo." : " ");
            cardLayoutAcciones.show(pnlAccionesContenedor, "CursadaAprobada");
        } else {
            String msg;
            if ("Promocionada".equals(est)) {
                msg = "<font color='#16a34a'>Materia aprobada por promoción.</font>";
            } else if (cur.isFinalAprobado()) {
                msg = "<font color='#16a34a'>Materia aprobada con final " + cur.getNotaFinal() + ".</font>";
            } else {
                msg = "<font color='#dc2626'>Cursada desaprobada.</font><br>"
                        + "<font color='gray'>Para recursar, inscribirse de nuevo en Inscripciones.</font>";
            }
            lblTerminalMsg.setText("<html><center>" + msg + "<br><font color='gray'>No hay más acciones para esta cursada.</font></center></html>");
            cardLayoutAcciones.show(pnlAccionesContenedor, "TERMINAL");
        }
    }

    // --- PESTAÑA 4: ESTADO & AVANCE (con barra de avance) ---
    private JPanel createEstadoAvancePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Selector superior: alumno y una de sus carreras
        JPanel pnlSelectores = new JPanel(new GridBagLayout());
        stylePanelCard(pnlSelectores, "");
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        pnlSelectores.add(new JLabel("Alumno:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<Alumno> cbAlumnos4 = new JComboBox<>(cbAlumnosModel4);
        pnlSelectores.add(cbAlumnos4, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        pnlSelectores.add(new JLabel("Carrera:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0;
        JComboBox<Carrera> cbCarreras4 = new JComboBox<>(cbCarrerasModel4);
        pnlSelectores.add(cbCarreras4, gbc);

        gbc.gridx = 3; gbc.gridy = 1;
        lblSinCarrerasEstado = new JLabel("El alumno no está inscripto en ninguna carrera.");
        lblSinCarrerasEstado.setFont(new Font("Tahoma", Font.ITALIC, 11));
        lblSinCarrerasEstado.setForeground(new Color(220, 38, 38));
        lblSinCarrerasEstado.setVisible(false);
        pnlSelectores.add(lblSinCarrerasEstado, gbc);

        panel.add(pnlSelectores, BorderLayout.NORTH);

        // Centro: historial académico y materias habilitadas
        JPanel pnlCentro = new JPanel(new GridBagLayout());
        GridBagConstraints cgc = new GridBagConstraints();
        cgc.fill = GridBagConstraints.BOTH;
        cgc.weighty = 1.0;
        pnlCentro.setBackground(COLOR_BG);

        JPanel pnlHistorial = new JPanel(new BorderLayout(5, 5));
        stylePanelCard(pnlHistorial, "HISTORIAL ACADÉMICO");
        tblHistorialAcademico = new JTable(modeloSoloLectura(
                new Object[]{"Código", "Materia", "Período", "Estado", "Parcial", "Final"}));
        styleTable(tblHistorialAcademico);
        anchosDeColumna(tblHistorialAcademico, 54, 120, 170, 125, 52, 70);
        int[] minimosHist = {54, 120, 165, 122, 50, 66};
        for (int i = 0; i < minimosHist.length; i++) {
            if (minimosHist[i] > 0) tblHistorialAcademico.getColumnModel().getColumn(i).setMinWidth(minimosHist[i]);
        }
        tblHistorialAcademico.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
                Component c = super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground(tono(colorDeEstadoCursada(String.valueOf(valor))));
                return c;
            }
        });
        tblHistorialAcademico.setFillsViewportHeight(true);
        pnlHistorial.add(new JScrollPane(tblHistorialAcademico), BorderLayout.CENTER);

        JPanel pnlHabilitadas = new JPanel(new BorderLayout(5, 5));
        stylePanelCard(pnlHabilitadas, "MATERIAS HABILITADAS PARA CURSAR");
        tblHabilitadasModel = modeloSoloLectura(new Object[]{"Código", "Materia", "Tipo"});
        JTable tblHabilitadas = new JTable(tblHabilitadasModel);
        styleTable(tblHabilitadas);
        anchosDeColumna(tblHabilitadas, 60, 240, 85);
        tblHabilitadas.getColumnModel().getColumn(0).setMinWidth(60);
        tblHabilitadas.getColumnModel().getColumn(2).setMinWidth(80);
        tblHabilitadas.setFillsViewportHeight(true);
        pnlHabilitadas.add(new JScrollPane(tblHabilitadas), BorderLayout.CENTER);

        // Materias que le faltan para graduarse, con su situación actual
        JPanel pnlPendientes = new JPanel(new BorderLayout(5, 5));
        stylePanelCard(pnlPendientes, "MATERIAS PENDIENTES PARA GRADUARSE");
        lblPendientesResumen = new JLabel(" ");
        lblPendientesResumen.setFont(new Font("Tahoma", Font.BOLD, 12));
        pnlPendientes.add(lblPendientesResumen, BorderLayout.NORTH);
        tblPendientesModel = modeloSoloLectura(new Object[]{"Código", "Materia", "Tipo", "Situación"});
        JTable tblPendientes = new JTable(tblPendientesModel) {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent ev) {
                int fila = rowAtPoint(ev.getPoint());
                return fila < 0 ? null : (String) getModel().getValueAt(fila, 1);
            }
        };
        styleTable(tblPendientes);
        anchosDeColumna(tblPendientes, 60, 180, 80, 140);
        int[] minimosPend = {60, 0, 78, 135};
        for (int i = 0; i < minimosPend.length; i++) {
            if (minimosPend[i] > 0) tblPendientes.getColumnModel().getColumn(i).setMinWidth(minimosPend[i]);
        }
        tblPendientes.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
                Component c = super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground(tono(colorDeEstado(String.valueOf(valor))));
                return c;
            }
        });
        pnlPendientes.add(new JScrollPane(tblPendientes), BorderLayout.CENTER);

        JPanel pnlDerecha = new JPanel(new GridLayout(2, 1, 0, 10));
        pnlDerecha.setBackground(COLOR_BG);
        pnlDerecha.add(pnlHabilitadas);
        pnlDerecha.add(pnlPendientes);

        // ancho preferido mínimo: así el reparto lo deciden los pesos (60% / 40%)
        pnlHistorial.setPreferredSize(new Dimension(1, 200));
        pnlDerecha.setPreferredSize(new Dimension(1, 200));
        cgc.gridx = 0; cgc.weightx = 0.6; cgc.insets = new Insets(0, 0, 0, 5);
        pnlCentro.add(pnlHistorial, cgc);
        cgc.gridx = 1; cgc.weightx = 0.4; cgc.insets = new Insets(0, 5, 0, 0);
        pnlCentro.add(pnlDerecha, cgc);
        panel.add(pnlCentro, BorderLayout.CENTER);

        // Inferior: avance y verificación de graduación
        JPanel pnlProgreso = new JPanel(new GridBagLayout());
        stylePanelCard(pnlProgreso, "AVANCE Y GRADUACIÓN");
        GridBagConstraints pgbc = new GridBagConstraints();
        pgbc.insets = new Insets(4, 4, 4, 4);
        pgbc.fill = GridBagConstraints.HORIZONTAL;

        pgbc.gridx = 0; pgbc.gridy = 0; pgbc.weightx = 0.0;
        JLabel lblProgresoTitulo = new JLabel("Progreso:");
        lblProgresoTitulo.setFont(new Font("Tahoma", Font.BOLD, 12));
        pnlProgreso.add(lblProgresoTitulo, pgbc);

        pgbc.gridx = 1; pgbc.weightx = 1.0;
        prgProgresoCarrera = new JProgressBar(0, 100);
        prgProgresoCarrera.putClientProperty("temaDinamico", Boolean.TRUE);
        prgProgresoCarrera.setBackground(new Color(226, 232, 240));
        prgProgresoCarrera.setPreferredSize(new Dimension(100, 20));
        prgProgresoCarrera.setStringPainted(true);
        prgProgresoCarrera.setFont(new Font("Tahoma", Font.BOLD, 11));
        prgProgresoCarrera.setForeground(tono(COLOR_PRIMARY));
        pnlProgreso.add(prgProgresoCarrera, pgbc);

        pgbc.gridx = 1; pgbc.gridy = 1;
        lblStatsObligatorias = new JLabel(" ");
        lblStatsObligatorias.setFont(new Font("Tahoma", Font.PLAIN, 12));
        pnlProgreso.add(lblStatsObligatorias, pgbc);


        pgbc.gridx = 0; pgbc.gridy = 3; pgbc.gridwidth = 2; pgbc.insets = new Insets(8, 0, 0, 0);
        JPanel pnlGraduacionBadge = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlGraduacionBadge.setBackground(COLOR_PANEL_BG);
        pnlGraduacionBadge.add(new JLabel("Estado académico: "));
        lblGraduadoEstado = new JLabel("Seleccione un alumno");
        lblGraduadoEstado.putClientProperty("temaDinamico", Boolean.TRUE);
        lblGraduadoEstado.setFont(new Font("Tahoma", Font.BOLD, 15));
        pnlGraduacionBadge.add(lblGraduadoEstado);
        pnlProgreso.add(pnlGraduacionBadge, pgbc);

        panel.add(pnlProgreso, BorderLayout.SOUTH);

        // Listeners
        cbAlumnos4.addActionListener((ActionEvent e) -> {
            cargarCarrerasDelAlumnoEstado((Carrera) cbCarrerasModel4.getSelectedItem());
            updateEstadoAvanceTab();
        });
        cbCarreras4.addActionListener((ActionEvent e) -> updateEstadoAvanceTab());

        return panel;
    }

    /** Llena el combo de carreras de Estado & Avance solo con las carreras del alumno elegido. */
    private void cargarCarrerasDelAlumnoEstado(Carrera anterior) {
        Alumno al = (Alumno) cbAlumnosModel4.getSelectedItem();
        cbCarrerasModel4.removeAllElements();
        List<Carrera> delAlumno = al == null ? new ArrayList<>() : al.getCarrerasInscriptas();
        for (Carrera c : delAlumno) {
            cbCarrerasModel4.addElement(c);
        }
        if (anterior != null && delAlumno.contains(anterior)) {
            cbCarrerasModel4.setSelectedItem(anterior);
        }
        if (lblSinCarrerasEstado != null) {
            lblSinCarrerasEstado.setVisible(al != null && delAlumno.isEmpty());
        }
    }

    private void updateEstadoAvanceTab() {
        if (tblHistorialAcademico == null) return;
        Alumno al = (Alumno) cbAlumnosModel4.getSelectedItem();
        Carrera ca = (Carrera) cbCarrerasModel4.getSelectedItem();

        DefaultTableModel histModel = (DefaultTableModel) tblHistorialAcademico.getModel();
        histModel.setRowCount(0);
        tblHabilitadasModel.setRowCount(0);
        prgProgresoCarrera.setValue(0);
        prgProgresoCarrera.setString("0%");
        prgProgresoCarrera.setForeground(tono(COLOR_PRIMARY));
        lblStatsObligatorias.setText(" ");
        tblPendientesModel.setRowCount(0);
        lblPendientesResumen.setText(" ");

        if (al == null || ca == null || !al.getCarrerasInscriptas().contains(ca)) {
            lblGraduadoEstado.setText(al == null ? "Seleccione un alumno" : "Sin carrera seleccionada");
            lblGraduadoEstado.setForeground(tono(Color.GRAY));
            return;
        }
        PlanDeEstudios plan = ca.getPlanDeEstudios();

        // 1. Historial académico (cursadas de materias de este plan)
        for (Cursada c : al.getCursadas()) {
            if (plan.getMaterias().contains(c.getMateria())) {
                histModel.addRow(new Object[]{
                        c.getMateria().getCodigo(),
                        c.getMateria().getNombre(),
                        textoPeriodo(c.getMateria()),
                        nombreEstadoCursada(c),
                        c.getNotaParcial() >= 0 ? c.getNotaParcial() : "-",
                        textoNotaFinal(c)
                });
            }
        }

        // 2. Materias que está en condiciones de cursar
        for (Materia m : controller.getMateriasHabilitadasParaCursar(al, ca)) {
            tblHabilitadasModel.addRow(new Object[]{
                    m.getCodigo(), m.getNombre(), m.esOptativa() ? "Optativa" : "Obligatoria"
            });
        }

        // 3. Avance: mismo criterio que la verificación de graduación (modelo)
        int totalObligatorias = plan.getMateriasObligatorias().size();
        List<Materia> obligPendientes = al.obligatoriasPendientes(ca);
        int obligAprobadas = totalObligatorias - obligPendientes.size();
        int minOptativas = plan.getCantMinimaOptativas();
        int optAprobadas = al.optativasAprobadas(ca);
        int optFaltantes = Math.max(0, minOptativas - optAprobadas);

        int totalRequisitos = totalObligatorias + minOptativas;
        int cumplidos = obligAprobadas + Math.min(optAprobadas, minOptativas);
        int porcentaje = totalRequisitos > 0 ? cumplidos * 100 / totalRequisitos : 100;
        prgProgresoCarrera.setValue(porcentaje);
        prgProgresoCarrera.setString(porcentaje + "%");

        lblStatsObligatorias.setText("Obligatorias: " + obligAprobadas + " de " + totalObligatorias
                + "   ·   Optativas: " + optAprobadas + " de " + minOptativas
                + (minOptativas == 1 ? " requerida" : " requeridas"));

        // Recuadro de pendientes: obligatorias que faltan y, si faltan optativas, las que puede elegir
        for (Materia m : obligPendientes) {
            tblPendientesModel.addRow(new Object[]{m.getCodigo(), m.getNombre(), "Obligatoria", estadoParaInscripcion(al, m, ca)});
        }
        if (optFaltantes > 0) {
            for (Materia m : plan.getMateriasOptativas()) {
                if (!al.haAprobadoFinal(m)) {
                    tblPendientesModel.addRow(new Object[]{m.getCodigo(), m.getNombre(), "Optativa", estadoParaInscripcion(al, m, ca)});
                }
            }
        }
        if (obligPendientes.isEmpty() && optFaltantes == 0) {
            lblPendientesResumen.setText("No le quedan materias pendientes.");
        } else {
            List<String> partes = new ArrayList<>();
            if (!obligPendientes.isEmpty()) {
                partes.add(obligPendientes.size() + (obligPendientes.size() == 1 ? " obligatoria" : " obligatorias"));
            }
            if (optFaltantes > 0) {
                partes.add(optFaltantes + (optFaltantes == 1 ? " optativa" : " optativas") + " (a elegir)");
            }
            int total = obligPendientes.size() + optFaltantes;
            lblPendientesResumen.setText((total == 1 ? "Le falta " : "Le faltan ") + String.join(" y ", partes) + ".");
        }

        // 4. Verificación de graduación (consigna)
        if (controller.verificarGraduacion(al, ca)) {
            prgProgresoCarrera.setForeground(tono(COLOR_SUCCESS));
            lblGraduadoEstado.setText("Graduado/a de la carrera");
            lblGraduadoEstado.setForeground(tono(COLOR_SUCCESS));
        } else {
            List<String> partes = new ArrayList<>();
            if (!obligPendientes.isEmpty()) {
                partes.add(obligPendientes.size() + (obligPendientes.size() == 1 ? " obligatoria" : " obligatorias"));
            }
            if (optFaltantes > 0) {
                partes.add(optFaltantes + (optFaltantes == 1 ? " optativa" : " optativas"));
            }
            int totalFaltan = obligPendientes.size() + optFaltantes;
            lblGraduadoEstado.setText("En curso: " + (totalFaltan == 1 ? "falta " : "faltan ") + String.join(" y ", partes));
            lblGraduadoEstado.setForeground(tono(COLOR_PRIMARY));
        }
    }

    // --- REFRESCAR PANTALLAS ---
    public void refreshAll() {
        Alumno selectedAl1 = (Alumno) cbAlumnosModel1.getSelectedItem();
        Alumno selectedAl2 = (Alumno) cbAlumnosModel2.getSelectedItem();
        Alumno selectedAl3 = (Alumno) cbAlumnosModel3.getSelectedItem();
        Alumno selectedAl4 = (Alumno) cbAlumnosModel4.getSelectedItem();

        Carrera selectedCa1 = (Carrera) cbCarrerasModel1.getSelectedItem();
        Carrera selectedCa2 = (Carrera) cbCarrerasModel2.getSelectedItem();
        Carrera selectedCa4 = (Carrera) cbCarrerasModel4.getSelectedItem();
        Carrera selectedCa5 = (Carrera) cbCarrerasModel5.getSelectedItem();

        // Limpiar Combos
        cbAlumnosModel1.removeAllElements();
        cbAlumnosModel2.removeAllElements();
        cbAlumnosModel3.removeAllElements();
        cbAlumnosModel4.removeAllElements();

        cbCarrerasModel1.removeAllElements();
        cbCarrerasModel2.removeAllElements();
        cbCarrerasModel3.removeAllElements();
        cbCarrerasModel4.removeAllElements();
        cbCarrerasModel5.removeAllElements();

        // Cargar Alumnos
        for (Alumno a : controller.getAlumnos()) {
            cbAlumnosModel1.addElement(a);
            cbAlumnosModel2.addElement(a);
            cbAlumnosModel3.addElement(a);
            cbAlumnosModel4.addElement(a);
        }

        // Cargar Carreras
        for (Carrera c : controller.getCarreras()) {
            cbCarrerasModel3.addElement(c);
            cbCarrerasModel5.addElement(c);
        }

        // Restaurar Selecciones
        if (selectedAl1 != null) cbAlumnosModel1.setSelectedItem(selectedAl1);
        if (selectedAl2 != null) cbAlumnosModel2.setSelectedItem(selectedAl2);
        if (selectedAl3 != null) cbAlumnosModel3.setSelectedItem(selectedAl3);
        if (selectedAl4 != null) cbAlumnosModel4.setSelectedItem(selectedAl4);

        cargarCarrerasDisponiblesParaInscripcion(selectedCa1);
        cargarCarrerasDelAlumnoSIU(selectedCa2);
        cargarCarrerasDelAlumnoEstado(selectedCa4);
        if (selectedCa5 != null) cbCarrerasModel5.setSelectedItem(selectedCa5);

        // Refrescar Tablas y Listas
        updateAlumnosTable();
        updateCarrerasTable();
        updateMateriasSIUTable();
        updateCursadasTable();
        updateEstadoAvanceTab();
        updatePlanesEstudioTab();
    }

    private void updateAlumnosTable() {
        DefaultTableModel model = (DefaultTableModel) tblAlumnos.getModel();
        model.setRowCount(0);
        for (Alumno a : controller.getAlumnos()) {
            List<String> codigosCarreras = new ArrayList<>();
            for (Carrera c : a.getCarrerasInscriptas()) {
                codigosCarreras.add(c.getCodigo());
            }
            model.addRow(new Object[]{
                    a.getLegajo(),
                    a.getNombre(),
                    String.join(", ", codigosCarreras)
            });
        }
    }

    // Explicación de cada condición (mismo índice que OPCIONES_CONDICION)
    private static final String[] DESCRIPCIONES_CONDICION = {
            "A: para cursar se necesita la cursada aprobada de las correlativas.",
            "B: para cursar se necesita el final aprobado de las correlativas.",
            "C: cursada aprobada de las correlativas + finales de todas las materias de 5 o más cuatrimestres atrás.",
            "D: cursada aprobada de las correlativas + finales de todas las materias de 3 o más cuatrimestres atrás.",
            "E: final aprobado de las correlativas + finales de todas las materias de 3 o más cuatrimestres atrás."
    };

    /** Modelo de tabla que no permite editar las celdas a mano. */
    private static DefaultTableModel modeloSoloLectura(Object[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static void anchosDeColumna(JTable tabla, int... anchos) {
        for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    /** Spinner numérico angosto (para valores de uno o dos dígitos). */
    private static JSpinner spinnerAngosto(SpinnerNumberModel modelo) {
        JSpinner spn = new JSpinner(modelo);
        ((JSpinner.DefaultEditor) spn.getEditor()).getTextField().setColumns(3);
        return spn;
    }

    private void refrescarTablaBorrador() {
        tblBorradorModel.setRowCount(0);
        for (MateriaBorrador mb : materiasBorrador) {
            tblBorradorModel.addRow(new Object[]{
                    mb.codigo, mb.nombre, mb.anio, mb.cuatrimestre,
                    mb.esOptativa ? "Sí" : "No",
                    mb.promocionable ? "Sí" : "No",
                    String.join(", ", mb.codigosCorrelativas)
            });
        }
    }

    // Opciones del combo de condición; el índice coincide con crearCondicion(int)
    private static final String[] OPCIONES_CONDICION = {
            "Condición A (Cursadas correlativas)",
            "Condición B (Finales correlativas)",
            "Condición C (Cursadas + Finales 5 C. previos)",
            "Condición D (Cursadas + Finales 3 C. previos)",
            "Condición E (Finales + Finales 3 C. previos)"
    };

    /** Índice en OPCIONES_CONDICION de la condición dada (0 si no se reconoce). */
    private int indiceCondicion(CondicionInscripcion condicion) {
        for (int i = 0; i < OPCIONES_CONDICION.length; i++) {
            if (crearCondicion(i).getClass() == condicion.getClass()) {
                return i;
            }
        }
        return 0;
    }

    /** Diálogo de edición de una carrera: datos generales y materias de su plan. */
    private void abrirEdicionCarrera(Carrera carrera) {
        PlanDeEstudios plan = carrera.getPlanDeEstudios();

        JDialog dlg = new JDialog(this, "Editar carrera " + carrera.getCodigo(), true);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // --- Datos generales de la carrera ---
        JTextField txtNombre = new JTextField(carrera.getNombre(), 25);
        JSpinner spnMinOpt = new JSpinner(new SpinnerNumberModel(plan.getCantMinimaOptativas(), 0, 10, 1));
        JComboBox<String> cbCondicion = new JComboBox<>(OPCIONES_CONDICION);
        cbCondicion.setSelectedIndex(indiceCondicion(plan.getCondicionInscripcion()));
        JLabel lblMinOpt = new JLabel();

        JPanel pnlCampos = new JPanel(new GridLayout(0, 2, 6, 6));
        pnlCampos.setBorder(BorderFactory.createTitledBorder("Datos generales"));
        pnlCampos.add(new JLabel("Código:"));
        pnlCampos.add(new JLabel(carrera.getCodigo()));
        pnlCampos.add(new JLabel("Nombre:"));
        pnlCampos.add(txtNombre);
        pnlCampos.add(lblMinOpt);
        pnlCampos.add(spnMinOpt);
        pnlCampos.add(new JLabel("Condición Insc.:"));
        pnlCampos.add(cbCondicion);
        pnlCampos.add(new JLabel(""));
        JButton btnGuardarGenerales = new JButton("Guardar datos generales");
        styleButton(btnGuardarGenerales, COLOR_PRIMARY, Color.WHITE);
        pnlCampos.add(btnGuardarGenerales);

        // --- Materias del plan ---
        DefaultTableModel modeloMaterias = new DefaultTableModel(
                new Object[]{"Código", "Nombre", "Año", "Cuat.", "Optativa?", "Promoción", "Correlativas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblMaterias = new JTable(modeloMaterias);
        styleTable(tblMaterias);
        tblMaterias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spMaterias = new JScrollPane(tblMaterias);
        spMaterias.setPreferredSize(new Dimension(660, 240));

        Runnable recargar = () -> {
            cargarTablaMateriasPlan(modeloMaterias, plan);
            lblMinOpt.setText("Mín. Optativas (el plan tiene " + plan.getCantidadOptativas() + "):");
            refreshAll();
        };
        recargar.run();

        JButton btnAgregarMat = new JButton("Agregar materia");
        JButton btnEditarMat = new JButton("Editar materia");
        JButton btnEliminarMat = new JButton("Eliminar materia");
        styleButton(btnAgregarMat, COLOR_SUCCESS, Color.WHITE);
        styleButton(btnEditarMat, COLOR_PRIMARY, Color.WHITE);
        styleButton(btnEliminarMat, new Color(220, 38, 38), Color.WHITE);
        JPanel pnlBotonesMat = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlBotonesMat.add(btnAgregarMat);
        pnlBotonesMat.add(btnEditarMat);
        pnlBotonesMat.add(btnEliminarMat);

        JPanel pnlMaterias = new JPanel(new BorderLayout(5, 5));
        pnlMaterias.setBorder(BorderFactory.createTitledBorder("Materias del plan"));
        pnlMaterias.add(spMaterias, BorderLayout.CENTER);
        pnlMaterias.add(pnlBotonesMat, BorderLayout.SOUTH);

        JButton btnCerrar = new JButton("Cerrar");
        JPanel pnlCerrar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlCerrar.add(btnCerrar);

        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.setBorder(new EmptyBorder(10, 10, 10, 10));
        contenido.add(pnlCampos, BorderLayout.NORTH);
        contenido.add(pnlMaterias, BorderLayout.CENTER);
        contenido.add(pnlCerrar, BorderLayout.SOUTH);
        dlg.setContentPane(contenido);

        // --- Eventos ---
        btnGuardarGenerales.addActionListener(e -> {
            try {
                controller.editarCarrera(carrera.getCodigo(), txtNombre.getText().trim(),
                        (int) spnMinOpt.getValue(), crearCondicion(cbCondicion.getSelectedIndex()));
                dlg.setTitle("Editar carrera " + carrera.getCodigo());
                recargar.run();
                JOptionPane.showMessageDialog(dlg, "Datos generales guardados.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnAgregarMat.addActionListener(e -> {
            if (mostrarDialogoMateria(dlg, carrera, null)) recargar.run();
        });

        Runnable editarSeleccionada = () -> {
            Materia m = materiaSeleccionada(dlg, tblMaterias, plan);
            if (m != null && mostrarDialogoMateria(dlg, carrera, m)) recargar.run();
        };
        btnEditarMat.addActionListener(e -> editarSeleccionada.run());
        tblMaterias.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent ev) {
                if (ev.getClickCount() == 2) editarSeleccionada.run();
            }
        });

        btnEliminarMat.addActionListener(e -> {
            Materia m = materiaSeleccionada(dlg, tblMaterias, plan);
            if (m != null && eliminarMateriaConConfirmacion(dlg, carrera, m)) recargar.run();
        });

        btnCerrar.addActionListener(e -> dlg.dispose());

        aplicarAparienciaA(dlg.getContentPane());
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void cargarTablaMateriasPlan(DefaultTableModel modelo, PlanDeEstudios plan) {
        modelo.setRowCount(0);
        for (Materia m : plan.getMaterias()) {
            List<String> codigosCorr = new ArrayList<>();
            for (Materia corr : m.getCorrelativas()) {
                codigosCorr.add(corr.getCodigo());
            }
            modelo.addRow(new Object[]{
                    m.getCodigo(), m.getNombre(), m.getAnio(), m.getCuatrimestre(),
                    m.esOptativa() ? "Sí" : "No",
                    m.esPromocionable() ? "Sí" : "No",
                    codigosCorr.isEmpty() ? "-" : String.join(", ", codigosCorr)
            });
        }
    }

    private Materia materiaSeleccionada(Component padre, JTable tabla, PlanDeEstudios plan) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(padre, "Seleccione una materia de la tabla.", "Sin selección", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String codigo = (String) tabla.getModel().getValueAt(tabla.convertRowIndexToModel(fila), 0);
        return plan.buscarMateriaPorCodigo(codigo);
    }

    /**
     * Diálogo para agregar (materia == null) o editar una materia del plan.
     * Si el controlador rechaza los datos, muestra el motivo y vuelve a abrir el formulario.
     * Devuelve true si se guardó algún cambio.
     */
    private boolean mostrarDialogoMateria(Component padre, Carrera carrera, Materia materia) {
        PlanDeEstudios plan = carrera.getPlanDeEstudios();
        boolean esNueva = materia == null;

        JTextField txtCod = new JTextField(esNueva ? "" : materia.getCodigo(), 10);
        JTextField txtNom = new JTextField(esNueva ? "" : materia.getNombre(), 25);
        JSpinner spnAnio = new JSpinner(new SpinnerNumberModel(esNueva ? 1 : materia.getAnio(), 1, 10, 1));
        JSpinner spnCuat = new JSpinner(new SpinnerNumberModel(esNueva ? 1 : materia.getCuatrimestre(), 1, 2, 1));
        JCheckBox chkOpt = new JCheckBox("Es optativa", !esNueva && materia.esOptativa());
        JCheckBox chkPromo = new JCheckBox("Es promocionable", !esNueva && materia.esPromocionable());

        // Correlativas: una casilla por cada otra materia del plan
        JPanel pnlCorr = new JPanel(new GridLayout(0, 1));
        Map<JCheckBox, Materia> casillas = new java.util.LinkedHashMap<>();
        for (Materia otra : plan.getMaterias()) {
            if (otra == materia) continue;
            JCheckBox chk = new JCheckBox(otra.getCodigo() + " - " + otra.getNombre()
                    + " (" + otra.getAnio() + "º año, " + otra.getCuatrimestre() + "º cuat.)");
            chk.setSelected(!esNueva && materia.getCorrelativas().contains(otra));
            casillas.put(chk, otra);
            pnlCorr.add(chk);
        }
        if (casillas.isEmpty()) {
            pnlCorr.add(new JLabel("No hay otras materias en el plan."));
        }
        // Solo se habilitan las materias de cuatrimestres anteriores al elegido
        Runnable actualizarHabilitadas = () -> {
            int posicion = Materia.cuatrimestreAbsoluto((int) spnAnio.getValue(), (int) spnCuat.getValue());
            for (Map.Entry<JCheckBox, Materia> en : casillas.entrySet()) {
                boolean valida = en.getValue().getCuatrimestreAbsoluto() < posicion;
                en.getKey().setEnabled(valida);
                if (!valida) en.getKey().setSelected(false);
            }
        };
        actualizarHabilitadas.run();
        spnAnio.addChangeListener(e -> actualizarHabilitadas.run());
        spnCuat.addChangeListener(e -> actualizarHabilitadas.run());
        JScrollPane spCorr = new JScrollPane(pnlCorr);
        spCorr.setPreferredSize(new Dimension(420, 150));
        spCorr.setBorder(BorderFactory.createTitledBorder("Correlativas (solo materias de cuatrimestres anteriores)"));

        JPanel pnlCampos = new JPanel(new GridLayout(0, 2, 6, 6));
        pnlCampos.add(new JLabel("Código:"));
        pnlCampos.add(txtCod);
        pnlCampos.add(new JLabel("Nombre:"));
        pnlCampos.add(txtNom);
        pnlCampos.add(new JLabel("Año:"));
        pnlCampos.add(spnAnio);
        pnlCampos.add(new JLabel("Cuatrimestre:"));
        pnlCampos.add(spnCuat);
        JPanel pnlChecks = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlChecks.add(chkOpt);
        pnlChecks.add(Box.createHorizontalStrut(10));
        pnlChecks.add(chkPromo);
        pnlCampos.add(new JLabel(""));
        pnlCampos.add(pnlChecks);

        JPanel pnl = new JPanel(new BorderLayout(6, 6));
        pnl.add(pnlCampos, BorderLayout.NORTH);
        pnl.add(spCorr, BorderLayout.CENTER);

        aplicarAparienciaA(pnl);
        String titulo = esNueva ? "Agregar materia a " + carrera.getCodigo() : "Editar materia " + materia.getCodigo();
        while (true) {
            int resp = JOptionPane.showConfirmDialog(padre, pnl, titulo,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (resp != JOptionPane.OK_OPTION) return false;

            List<String> correlativas = new ArrayList<>();
            for (Map.Entry<JCheckBox, Materia> en : casillas.entrySet()) {
                if (en.getKey().isSelected()) correlativas.add(en.getValue().getCodigo());
            }
            try {
                if (esNueva) {
                    controller.agregarMateria(carrera.getCodigo(), txtCod.getText().trim(), txtNom.getText().trim(),
                            (int) spnAnio.getValue(), (int) spnCuat.getValue(), chkOpt.isSelected(),
                            chkPromo.isSelected(), correlativas);
                } else {
                    controller.editarMateria(carrera.getCodigo(), materia.getCodigo(), txtCod.getText().trim(),
                            txtNom.getText().trim(), (int) spnAnio.getValue(), (int) spnCuat.getValue(),
                            chkOpt.isSelected(), chkPromo.isSelected(), correlativas);
                }
                return true;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(padre, ex.getMessage(), "No se pudo guardar la materia", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean eliminarMateriaConConfirmacion(Component padre, Carrera carrera, Materia materia) {
        int cursadas = controller.contarCursadas(materia);
        List<String> dependientes = new ArrayList<>();
        for (Materia m : carrera.getPlanDeEstudios().getMateriasQueRequieren(materia)) {
            dependientes.add(m.getNombre());
        }
        StringBuilder msg = new StringBuilder("¿Eliminar la materia " + materia.getNombre() + " (" + materia.getCodigo() + ")?");
        if (!dependientes.isEmpty()) {
            msg.append("\nSe quitará como correlativa de: ").append(String.join(", ", dependientes)).append(".");
        }
        if (cursadas > 0) {
            msg.append("\n\nATENCIÓN: tiene ").append(cursadas).append(" cursada(s) de alumnos que también se borrarán.");
        }
        msg.append("\nEsta acción no se puede deshacer.");
        int resp = JOptionPane.showConfirmDialog(padre, msg.toString(), "Eliminar materia",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resp != JOptionPane.YES_OPTION) return false;
        if (cursadas > 0 && !confirmarEscribiendoCodigo(padre, materia.getCodigo(), "la materia")) return false;
        try {
            controller.eliminarMateria(carrera.getCodigo(), materia.getCodigo());
            return true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(padre, ex.getMessage(), "No se puede eliminar", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Segunda confirmación: el usuario debe escribir el código exacto. */
    private boolean confirmarEscribiendoCodigo(Component padre, String codigo, String que) {
        String escrito = JOptionPane.showInputDialog(padre,
                "Segunda confirmación: escriba el código de " + que + " (" + codigo + ") para borrarla definitivamente.",
                "Confirmar eliminación", JOptionPane.WARNING_MESSAGE);
        if (escrito == null) return false;
        if (!escrito.trim().equals(codigo)) {
            JOptionPane.showMessageDialog(padre, "El código no coincide. No se eliminó nada.", "Cancelado", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return true;
    }

    /** Elimina la carrera; con alumnos inscriptos pide doble confirmación. Devuelve true si se eliminó. */
    private boolean eliminarCarreraConConfirmacion(Carrera carrera) {
        int inscriptos = controller.contarAlumnosInscriptos(carrera);
        int cursadas = controller.contarCursadas(carrera);
        StringBuilder msg = new StringBuilder("¿Eliminar la carrera " + carrera + " y su plan de estudios?");
        if (inscriptos > 0) {
            msg.append("\n\nATENCIÓN: tiene ").append(inscriptos).append(" alumno(s) inscripto(s) y ")
               .append(cursadas).append(" cursada(s).")
               .append("\nLos alumnos quedarán dados de baja de esta carrera y se borrarán esas cursadas.")
               .append("\n(Los alumnos no se eliminan.)");
        }
        msg.append("\nEsta acción no se puede deshacer.");
        int resp = JOptionPane.showConfirmDialog(this, msg.toString(), "Eliminar carrera",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resp != JOptionPane.YES_OPTION) return false;
        if (inscriptos > 0 && !confirmarEscribiendoCodigo(this, carrera.getCodigo(), "la carrera")) return false;
        try {
            controller.eliminarCarrera(carrera.getCodigo());
            refreshAll();
            JOptionPane.showMessageDialog(this, "Carrera eliminada.");
            return true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se puede eliminar", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private CondicionInscripcion crearCondicion(int indice) {
        switch (indice) {
            case 1: return new CondicionInscripcionB();
            case 2: return new CondicionInscripcionC();
            case 3: return new CondicionInscripcionD();
            case 4: return new CondicionInscripcionE();
            default: return new CondicionInscripcionA();
        }
    }

    private void updateCarrerasTable() {
        DefaultTableModel model = (DefaultTableModel) tblCarreras.getModel();
        model.setRowCount(0);
        for (Carrera c : controller.getCarreras()) {
            model.addRow(new Object[]{
                    c.getCodigo(),
                    c.getNombre(),
                    c.getPlanDeEstudios().getMaterias().size(),
                    c.getPlanDeEstudios().getCantMinimaOptativas(),
                    c.getPlanDeEstudios().getCondicionInscripcion().getNombre().split(" \\(")[0]
            });
        }
    }

    private void updateCursadasTable() {
        DefaultTableModel model = (DefaultTableModel) tblCursadas.getModel();
        model.setRowCount(0);
        cursadasMostradas.clear();
        Alumno al = (Alumno) cbAlumnosModel3.getSelectedItem();
        if (al == null) return;
        boolean soloPendientes = chkSoloPendientes != null && chkSoloPendientes.isSelected();
        for (Cursada c : al.getCursadas()) {
            if (soloPendientes && !tieneAccionesPendientes(c)) continue;
            cursadasMostradas.add(c);
            model.addRow(new Object[]{
                    c.getMateria().getCodigo(),
                    c.getMateria().getNombre(),
                    textoPeriodo(c.getMateria()),
                    nombreEstadoCursada(c),
                    c.getNotaParcial() >= 0 ? c.getNotaParcial() : "-",
                    textoNotaFinal(c)
            });
        }
    }

    /**
     * Llena el combo de carreras de la autogestión solo con las carreras del alumno elegido.
     * Mantiene la carrera anterior si el alumno sigue inscripto en ella.
     */
    private void cargarCarrerasDelAlumnoSIU(Carrera anterior) {
        Alumno al = (Alumno) cbAlumnosModel2.getSelectedItem();
        cbCarrerasModel2.removeAllElements();
        List<Carrera> delAlumno = al == null ? new ArrayList<>() : al.getCarrerasInscriptas();
        for (Carrera c : delAlumno) {
            cbCarrerasModel2.addElement(c);
        }
        if (anterior != null && delAlumno.contains(anterior)) {
            cbCarrerasModel2.setSelectedItem(anterior);
        }
        if (lblSinCarrerasSIU != null) {
            lblSinCarrerasSIU.setVisible(al != null && delAlumno.isEmpty());
        }
    }

    /** Estado de la materia para el alumno, tal como se muestra en la autogestión. */
    private String estadoParaInscripcion(Alumno al, Materia m, Carrera ca) {
        if (al.haAprobadoFinal(m)) {
            return EST_APROBADA;
        }
        Cursada ultima = al.buscarCursada(m);
        if (ultima != null && !ultima.permiteReinscripcion()) {
            return ultima.isCursadaAprobada() ? EST_REGULAR : EST_CURSANDO;
        }
        if (controller.puedeCursarMateria(al, m, ca)) {
            return ultima != null ? EST_RECURSA : EST_DISPONIBLE;
        }
        return EST_NO_HABILITADA;
    }

    private static Color colorDeEstado(String estado) {
        switch (estado) {
            case EST_APROBADA: return new Color(22, 163, 74);
            case EST_REGULAR: return new Color(217, 119, 6);
            case EST_CURSANDO: return new Color(37, 99, 235);
            case EST_DISPONIBLE:
            case EST_RECURSA: return new Color(15, 118, 110);
            default: return new Color(148, 163, 184);
        }
    }

    /**
     * Llena el combo de carreras de la inscripción a carrera solo con las carreras en las que
     * el alumno todavía no está, y la tabla con las carreras en las que ya está inscripto.
     */
    private void cargarCarrerasDisponiblesParaInscripcion(Carrera anterior) {
        Alumno al = (Alumno) cbAlumnosModel1.getSelectedItem();
        cbCarrerasModel1.removeAllElements();
        if (tblCarrerasAlumnoModel != null) tblCarrerasAlumnoModel.setRowCount(0);
        if (al == null) return;
        for (Carrera c : controller.getCarreras()) {
            if (!al.getCarrerasInscriptas().contains(c)) {
                cbCarrerasModel1.addElement(c);
            }
        }
        if (anterior != null && cbCarrerasModel1.getIndexOf(anterior) >= 0) {
            cbCarrerasModel1.setSelectedItem(anterior);
        }
        if (lblSinCarrerasDisponibles != null) {
            lblSinCarrerasDisponibles.setVisible(cbCarrerasModel1.getSize() == 0);
        }
        if (tblCarrerasAlumnoModel != null) {
            for (Carrera c : al.getCarrerasInscriptas()) {
                List<Materia> materias = c.getPlanDeEstudios().getMaterias();
                int aprobadas = 0;
                for (Materia m : materias) {
                    if (al.haAprobadoFinal(m)) aprobadas++;
                }
                tblCarrerasAlumnoModel.addRow(new Object[]{c.getCodigo(), c.getNombre(), aprobadas + " de " + materias.size()});
            }
        }
    }

    private void updateMateriasSIUTable() {
        if (tblMateriasSIUModel == null) return;
        tblMateriasSIUModel.setRowCount(0);
        Alumno al = (Alumno) cbAlumnosModel2.getSelectedItem();
        Carrera ca = (Carrera) cbCarrerasModel2.getSelectedItem();
        if (al == null || ca == null) return;

        boolean isCuat1Selected = rbCuat1.isSelected();
        boolean isCuat2Selected = rbCuat2.isSelected();

        PlanDeEstudios plan = ca.getPlanDeEstudios();
        for (Materia m : plan.getMaterias()) {
            int cuat = m.getCuatrimestre();
            // Filtrar cuatrimestre (estrictamente 1 o 2)
            if (isCuat1Selected && cuat != 1) continue;
            if (isCuat2Selected && cuat != 2) continue;

            String estadoStr = estadoParaInscripcion(al, m, ca);

            tblMateriasSIUModel.addRow(new Object[]{
                    m.getCodigo(),
                    m.getNombre(),
                    m.getAnio(),
                    m.getCuatrimestre(),
                    m.esOptativa() ? "Optativa" : "Obligatoria",
                    estadoStr
            });
        }
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setSelectionForeground(new Color(30, 41, 59));
        table.setBackground(Color.WHITE);
        table.setFocusable(false);

        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(new Color(71, 85, 105));
        table.setFillsViewportHeight(true);
        table.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, valor, false, false, fila, col);
                javax.swing.table.JTableHeader h = t.getTableHeader();
                setBackground(h.getBackground());
                setForeground(h.getForeground());
                setFont(h.getFont());
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, tonoFondo(COLOR_BORDER)),
                        BorderFactory.createEmptyBorder(4, 4, 4, 4)));
                return this;
            }
        });
    }

    private void styleButton(JButton button, Color bg, Color fg) {
        // Versión clara de cada color de botón
        Color lightBg;
        if (bg.equals(COLOR_PRIMARY)) {
            lightBg = new Color(224, 231, 255); // índigo claro
        } else if (bg.equals(COLOR_SUCCESS)) {
            lightBg = new Color(209, 250, 229); // verde claro
        } else if (bg.equals(COLOR_ERROR) || bg.equals(new Color(220, 38, 38))) {
            lightBg = new Color(254, 226, 226); // rojo claro
        } else if (bg.equals(new Color(100, 116, 139))) {
            lightBg = new Color(241, 245, 249); // gris claro
        } else {
            lightBg = bg;
        }

        button.setBackground(lightBg);
        button.setForeground(Color.BLACK); // texto negro
        button.setOpaque(true);
        button.setFont(new Font("Tahoma", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        Color borderCol = lightBg.darker();
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderCol, 1, true),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!button.isEnabled()) return;
                Color actual = button.getBackground();
                button.putClientProperty("colorSinHover", actual);
                button.setBackground(isDarkMode ? mezclar(actual, Color.WHITE, 0.15) : mezclar(actual, COLOR_PRIMARY, 0.12));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                Object previo = button.getClientProperty("colorSinHover");
                if (previo instanceof Color) button.setBackground((Color) previo);
                button.putClientProperty("colorSinHover", null);
            }
        });
    }

    private void stylePanelCard(JPanel panel, String title) {
        panel.setBackground(COLOR_PANEL_BG);
        if (title != null && !title.isEmpty()) {
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                    BorderFactory.createTitledBorder(
                            BorderFactory.createEmptyBorder(10, 10, 10, 10),
                            title,
                            TitledBorder.LEFT,
                            TitledBorder.TOP,
                            new Font("Tahoma", Font.BOLD, 13),
                            COLOR_PRIMARY
                    )
            ));
        } else {
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
            ));
        }
    }

    // --- PESTAÑA 5: VISUALIZAR PLANES DE ESTUDIO ---
    private JPanel createVisualizarPlanesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Selector superior + condición de inscripción del plan
        JPanel pnlSelector = new JPanel(new BorderLayout(6, 6));
        stylePanelCard(pnlSelector, "");
        JPanel pnlFilaSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlFilaSelector.setOpaque(false);
        pnlFilaSelector.add(new JLabel("Carrera:"));
        cbCarreras5 = new JComboBox<>(cbCarrerasModel5);
        pnlFilaSelector.add(cbCarreras5);
        JButton btnEditarPlan = new JButton("Editar este plan");
        styleButton(btnEditarPlan, COLOR_PRIMARY, Color.WHITE);
        pnlFilaSelector.add(btnEditarPlan);
        JButton btnEliminarPlan = new JButton("Eliminar esta carrera");
        styleButton(btnEliminarPlan, new Color(220, 38, 38), Color.WHITE);
        pnlFilaSelector.add(btnEliminarPlan);
        pnlSelector.add(pnlFilaSelector, BorderLayout.NORTH);
        lblCondicionPlan = new JLabel(" ");
        lblCondicionPlan.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblCondicionPlan.setBorder(new EmptyBorder(0, 10, 0, 10));
        pnlSelector.add(lblCondicionPlan, BorderLayout.CENTER);
        panel.add(pnlSelector, BorderLayout.NORTH);

        JPanel pnlContenido = new JPanel(new BorderLayout(10, 10));
        pnlContenido.setBackground(COLOR_BG);

        // Tarjetas de resumen
        JPanel pnlStatsGrid = new JPanel(new GridLayout(1, 4, 10, 10));
        pnlStatsGrid.setBackground(COLOR_BG);
        lblAniosValor = tarjetaResumen(pnlStatsGrid, "AÑOS DE CURSADA", COLOR_PRIMARY);
        lblTotalMateriasValor = tarjetaResumen(pnlStatsGrid, "OBLIGATORIAS", COLOR_PRIMARY);
        lblMinOptativasValor = tarjetaResumen(pnlStatsGrid, "OPTATIVAS", COLOR_WARNING);
        lblPromocionablesValor = tarjetaResumen(pnlStatsGrid, "PROMOCIONABLES", COLOR_SUCCESS);
        pnlContenido.add(pnlStatsGrid, BorderLayout.NORTH);

        // Tabla de materias del plan
        JPanel pnlTablaContainer = new JPanel(new BorderLayout(5, 5));
        stylePanelCard(pnlTablaContainer, "MATERIAS DEL PLAN DE ESTUDIOS");
        tblVisualizarPlanModel = modeloSoloLectura(
                new Object[]{"Período", "Código", "Materia", "Tipo", "Promoción", "Correlativas"});
        tblVisualizarPlan = new JTable(tblVisualizarPlanModel) {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent ev) {
                int fila = rowAtPoint(ev.getPoint());
                int col = columnAtPoint(ev.getPoint());
                if (fila < 0 || fila >= materiasPlanMostradas.size()) return null;
                Materia m = materiasPlanMostradas.get(fila);
                if (col == 5 && !m.getCorrelativas().isEmpty()) {
                    List<String> nombres = new ArrayList<>();
                    for (Materia corr : m.getCorrelativas()) nombres.add(corr.getNombre());
                    return "Correlativas: " + String.join(", ", nombres);
                }
                return col == 2 ? m.getNombre() : null;
            }
        };
        styleTable(tblVisualizarPlan);
        anchosDeColumna(tblVisualizarPlan, 185, 60, 290, 90, 80, 110);
        // Tipo en color y una línea marcada cada vez que cambia el año
        javax.swing.table.DefaultTableCellRenderer rendererPlan = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
                boolean optativa = fila < materiasPlanMostradas.size() && materiasPlanMostradas.get(fila).esOptativa();
                c.setForeground(col == 3 && optativa ? tono(new Color(217, 119, 6)) : t.getForeground());
                c.setFont(col == 3 && optativa ? c.getFont().deriveFont(Font.BOLD) : c.getFont());
                boolean cambiaAnio = fila > 0 && fila < materiasPlanMostradas.size()
                        && materiasPlanMostradas.get(fila).getAnio() != materiasPlanMostradas.get(fila - 1).getAnio();
                c.setBorder(cambiaAnio
                        ? BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(148, 163, 184)),
                                                             BorderFactory.createEmptyBorder(0, 2, 0, 2))
                        : BorderFactory.createEmptyBorder(0, 2, 0, 2));
                return c;
            }
        };
        for (int i = 0; i < tblVisualizarPlan.getColumnCount(); i++) {
            tblVisualizarPlan.getColumnModel().getColumn(i).setCellRenderer(rendererPlan);
        }
        tblVisualizarPlan.setFillsViewportHeight(true);
        pnlTablaContainer.add(new JScrollPane(tblVisualizarPlan), BorderLayout.CENTER);

        pnlContenido.add(pnlTablaContainer, BorderLayout.CENTER);
        panel.add(pnlContenido, BorderLayout.CENTER);

        cbCarreras5.addActionListener((ActionEvent e) -> updatePlanesEstudioTab());
        btnEditarPlan.addActionListener((ActionEvent e) -> {
            Carrera c = (Carrera) cbCarrerasModel5.getSelectedItem();
            if (c == null) {
                JOptionPane.showMessageDialog(this, "No hay carreras registradas.", "Sin carrera", JOptionPane.WARNING_MESSAGE);
                return;
            }
            abrirEdicionCarrera(c);
            refreshAll();
        });
        btnEliminarPlan.addActionListener((ActionEvent e) -> {
            Carrera c = (Carrera) cbCarrerasModel5.getSelectedItem();
            if (c == null) {
                JOptionPane.showMessageDialog(this, "No hay carreras registradas.", "Sin carrera", JOptionPane.WARNING_MESSAGE);
                return;
            }
            eliminarCarreraConConfirmacion(c);
        });

        return panel;
    }

    /** Agrega una tarjeta de resumen con título y devuelve la etiqueta del valor. */
    private JLabel tarjetaResumen(JPanel contenedor, String titulo, Color color) {
        JPanel card = new JPanel(new GridBagLayout());
        stylePanelCard(card, titulo);
        JLabel valor = new JLabel("0");
        valor.setFont(new Font("Tahoma", Font.BOLD, 26));
        valor.setForeground(color);
        card.add(valor);
        contenedor.add(card);
        return valor;
    }

    private void updatePlanesEstudioTab() {
        Carrera c = (Carrera) cbCarrerasModel5.getSelectedItem();
        tblVisualizarPlanModel.setRowCount(0);
        materiasPlanMostradas.clear();
        if (c == null) {
            lblAniosValor.setText("0");
            lblTotalMateriasValor.setText("0");
            lblPromocionablesValor.setText("0");
            lblMinOptativasValor.setText("0");
            lblCondicionPlan.setText(" ");
            return;
        }

        PlanDeEstudios plan = c.getPlanDeEstudios();
        List<Materia> materias = plan.getMaterias();

        int maxAnio = 0;
        int promocionables = 0;
        for (Materia m : materias) {
            maxAnio = Math.max(maxAnio, m.getAnio());
            if (m.esPromocionable()) promocionables++;
        }
        lblAniosValor.setText(String.valueOf(maxAnio));
        lblTotalMateriasValor.setText(String.valueOf(plan.getMateriasObligatorias().size()));
        lblMinOptativasValor.setText("<html>" + plan.getMateriasOptativas().size()
                + " <span style='font-size:11px'>(mín. " + plan.getCantMinimaOptativas() + ")</span></html>");
        lblPromocionablesValor.setText(String.valueOf(promocionables));

        // Estrategia de inscripción del plan (consigna)
        CondicionInscripcion cond = plan.getCondicionInscripcion();
        lblCondicionPlan.setText("<html><b>Condición de inscripción:</b> "
                + DESCRIPCIONES_CONDICION[indiceCondicion(cond)].replaceFirst("^([A-E]):", "Condición $1 –") + "</html>");

        for (Materia m : materias) {
            List<String> codigosCorr = new ArrayList<>();
            for (Materia corr : m.getCorrelativas()) codigosCorr.add(corr.getCodigo());
            materiasPlanMostradas.add(m);
            tblVisualizarPlanModel.addRow(new Object[]{
                    textoPeriodo(m),
                    m.getCodigo(),
                    m.getNombre(),
                    m.esOptativa() ? "Optativa" : "Obligatoria",
                    m.esPromocionable() ? "Sí" : "No",
                    codigosCorr.isEmpty() ? "-" : String.join(", ", codigosCorr)
            });
        }
    }

    // --- MODO OSCURO Y TAMAÑO DE LETRA ---
    // Cada componente guarda sus colores, borde y letra originales (modo claro, 100%).
    // aplicarApariencia() los vuelve a calcular a partir de esos originales según el tema
    // y la escala elegidos, así el cambio es reversible y no se pierden los colores de estado.

    private static final Color OSC_FONDO = new Color(15, 23, 42);
    private static final Color OSC_TARJETA = new Color(30, 41, 59);
    private static final Color OSC_BORDE = new Color(51, 65, 85);
    private static final Color OSC_TEXTO = new Color(226, 232, 240);
    // Fondos y textos se traducen con tablas distintas: así un color que ya es oscuro
    // (por ejemplo, el de un diálogo creado en modo oscuro) no se vuelve a convertir.
    private static final Map<Integer, Color> MAPA_FONDO = new HashMap<>();
    private static final Map<Integer, Color> MAPA_TEXTO = new HashMap<>();
    static {
        fondo(new Color(248, 250, 252), OSC_FONDO);               // fondo general
        fondo(Color.WHITE, OSC_TARJETA);                           // tarjetas, tablas, campos
        fondo(new Color(241, 245, 249), OSC_BORDE);                // botón gris claro / grilla
        fondo(new Color(226, 232, 240), OSC_BORDE);                // bordes
        fondo(new Color(203, 213, 225), new Color(71, 85, 105));
        fondo(new Color(239, 246, 255), new Color(49, 46, 129));   // selección de tabla
        fondo(new Color(224, 231, 255), new Color(55, 48, 163));   // botón índigo
        fondo(new Color(209, 250, 229), new Color(6, 95, 70));     // botón verde
        fondo(new Color(254, 226, 226), new Color(127, 29, 29));   // botón rojo

        texto(new Color(15, 23, 42), OSC_TEXTO);                   // texto principal
        texto(new Color(30, 41, 59), OSC_TEXTO);
        texto(Color.BLACK, OSC_TEXTO);
        texto(new Color(71, 85, 105), new Color(203, 213, 225));   // encabezados
        texto(new Color(100, 116, 139), new Color(148, 163, 184)); // textos de ayuda
        texto(new Color(79, 70, 229), new Color(129, 140, 248));   // primario (índigo)
        texto(new Color(220, 38, 38), new Color(248, 113, 113));   // rojo
        texto(new Color(239, 68, 68), new Color(248, 113, 113));
        texto(new Color(16, 185, 129), new Color(52, 211, 153));   // verde éxito
        texto(new Color(22, 163, 74), new Color(74, 222, 128));
        texto(new Color(37, 99, 235), new Color(96, 165, 250));    // azul
        texto(new Color(217, 119, 6), new Color(251, 191, 36));    // ámbar
        texto(new Color(15, 118, 110), new Color(45, 212, 191));   // verde azulado
        texto(Color.GRAY, new Color(148, 163, 184));
    }

    private static void fondo(Color claro, Color oscuro) {
        MAPA_FONDO.put(claro.getRGB(), oscuro);
    }

    private static void texto(Color claro, Color oscuro) {
        MAPA_TEXTO.put(claro.getRGB(), oscuro);
    }

    private static Color mezclar(Color a, Color b, double t) {
        return new Color((int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                         (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                         (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private static double luminancia(Color c) {
        return (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255.0;
    }

    /** Color para el tema actual (texto o acento). En modo claro devuelve el mismo color. */
    private Color tono(Color c) {
        if (!isDarkMode || c == null) return c;
        Color m = MAPA_TEXTO.get(c.getRGB());
        if (m != null) return m;
        double lum = luminancia(c);
        if (lum < 0.35) return OSC_TEXTO;
        if (lum < 0.6) return mezclar(c, Color.WHITE, 0.35);
        return c;
    }

    /** Color de fondo para el tema actual. */
    private Color tonoFondo(Color c) {
        if (!isDarkMode || c == null) return c;
        Color m = MAPA_FONDO.get(c.getRGB());
        if (m != null) return m;
        double lum = luminancia(c);
        if (lum > 0.85) return OSC_TARJETA;
        if (lum > 0.6) return OSC_BORDE;
        return c;
    }

    private double escalaLetra() {
        return ESCALAS_LETRA[indiceEscala];
    }

    private Font escalar(Font base) {
        if (base == null) return null;
        return base.deriveFont((float) Math.round(base.getSize2D() * escalaLetra()));
    }

    private void toggleTheme() {
        isDarkMode = !isDarkMode;
        aplicarApariencia();
    }

    private void increaseFontSize() {
        if (indiceEscala < ESCALAS_LETRA.length - 1) {
            indiceEscala++;
            aplicarApariencia();
        }
    }

    private void decreaseFontSize() {
        if (indiceEscala > 0) {
            indiceEscala--;
            aplicarApariencia();
        }
    }

    private void aplicarApariencia() {
        actualizarUIManager();
        getContentPane().setBackground(tonoFondo(COLOR_BG));
        aplicarAparienciaA(getContentPane());
        btnToggleTheme.setText(isDarkMode ? "Modo claro" : "Modo oscuro");
        lblTamanioLetra.setText(Math.round(escalaLetra() * 100) + "%");
        btnAchicarLetra.setEnabled(indiceEscala > 0);
        btnAgrandarLetra.setEnabled(indiceEscala < ESCALAS_LETRA.length - 1);
        refreshAll(); // vuelve a pintar los datos con los colores del tema (estados, avance)
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    private static final String[] CLAVES_COLOR_UI = {
            "Panel.background", "OptionPane.background", "OptionPane.messageForeground", "Label.foreground",
            "CheckBox.background", "CheckBox.foreground", "RadioButton.background", "RadioButton.foreground",
            "TextField.background", "TextField.foreground", "TextField.caretForeground",
            "FormattedTextField.background", "FormattedTextField.foreground",
            "ComboBox.background", "ComboBox.foreground", "List.background", "List.foreground",
            "Table.background", "Table.foreground", "TableHeader.background", "TableHeader.foreground",
            "Viewport.background", "ScrollPane.background", "Button.background", "Button.foreground",
            "TitledBorder.titleColor", "ToolTip.background", "ToolTip.foreground", "Spinner.background"};
    private static final String[] CLAVES_FUENTE_UI = {
            "OptionPane.messageFont", "OptionPane.buttonFont", "Label.font", "Button.font", "TextField.font",
            "FormattedTextField.font", "ComboBox.font", "Spinner.font", "Table.font", "TableHeader.font",
            "CheckBox.font", "RadioButton.font", "List.font", "ToolTip.font", "TitledBorder.font"};

    private void guardarUIOriginal() {
        for (String k : CLAVES_COLOR_UI) uiOriginal.put(k, UIManager.get(k));
        for (String k : CLAVES_FUENTE_UI) uiOriginal.put(k, UIManager.get(k));
    }

    /** Colores y letras de los diálogos estándar (JOptionPane) según el tema y la escala. */
    private void actualizarUIManager() {
        for (String k : CLAVES_COLOR_UI) {
            Object orig = uiOriginal.get(k);
            if (!(orig instanceof Color)) continue;
            Color c = (Color) orig;
            boolean esFondo = k.endsWith("background");
            UIManager.put(k, esFondo ? tonoFondo(c) : tono(c));
        }
        for (String k : CLAVES_FUENTE_UI) {
            Object orig = uiOriginal.get(k);
            if (orig instanceof Font) UIManager.put(k, escalar((Font) orig));
        }
    }

    /**
     * Aplica tema y escala a un componente y a todo lo que contiene. Primero guarda los
     * originales de todo el árbol (algunos componentes de Swing copian el color de su padre
     * al cambiarlo, y no queremos guardar ese color ya convertido como "original").
     */
    private void aplicarAparienciaA(Component comp) {
        guardarOriginales(comp);
        aplicarAparienciaRec(comp);
    }

    private void guardarOriginales(Component comp) {
        if (comp instanceof JComponent) {
            JComponent jc = (JComponent) comp;
            if (jc.getClientProperty("temaGuardado") == null) {
                jc.putClientProperty("temaGuardado", Boolean.TRUE);
                jc.putClientProperty("temaFondo", jc.getBackground());
                jc.putClientProperty("temaTexto", jc.getForeground());
                jc.putClientProperty("temaBorde", jc.getBorder());
                jc.putClientProperty("temaFuente", jc.getFont());
            }
        }
        if (comp instanceof Container) {
            for (Component hijo : ((Container) comp).getComponents()) {
                guardarOriginales(hijo);
            }
        }
    }

    private void aplicarAparienciaRec(Component comp) {
        if (comp instanceof JComponent) {
            JComponent jc = (JComponent) comp;
            // los "dinámicos" reciben el color de texto al actualizarse los datos (ya con tono())
            Color fondo = (Color) jc.getClientProperty("temaFondo");
            if (fondo != null) jc.setBackground(tonoFondo(fondo));
            if (jc.getClientProperty("temaDinamico") == null) {
                Color texto = (Color) jc.getClientProperty("temaTexto");
                if (texto != null) jc.setForeground(tono(texto));
            }
            javax.swing.border.Border borde = (javax.swing.border.Border) jc.getClientProperty("temaBorde");
            if (borde != null) jc.setBorder(transformarBorde(borde));
            Font fuente = (Font) jc.getClientProperty("temaFuente");
            if (fuente != null) jc.setFont(escalar(fuente));
            if (comp instanceof javax.swing.text.JTextComponent) {
                ((javax.swing.text.JTextComponent) comp).setCaretColor(isDarkMode ? OSC_TEXTO : COLOR_TEXT_PRIMARY);
            }
        }

        if (comp instanceof JTable) {
            aplicarAparienciaTabla((JTable) comp);
        }
        if (comp instanceof JSpinner && ((JSpinner) comp).getEditor() instanceof JSpinner.DefaultEditor) {
            // Windows pinta el número con su propio estilo (blanco): se fuerza el color del tema
            JFormattedTextField tf = ((JSpinner.DefaultEditor) ((JSpinner) comp).getEditor()).getTextField();
            tf.setOpaque(true);
            tf.setBackground(tonoFondo(Color.WHITE));
            tf.setForeground(tono(COLOR_TEXT_PRIMARY));
            tf.setBorder(BorderFactory.createEmptyBorder(1, 3, 1, 3));
            ((JSpinner) comp).setBorder(BorderFactory.createLineBorder(isDarkMode ? OSC_BORDE : new Color(203, 213, 225)));
        }

        if (comp instanceof Container) {
            for (Component hijo : ((Container) comp).getComponents()) {
                aplicarAparienciaRec(hijo);
            }
        }
    }

    private void aplicarAparienciaTabla(JTable t) {
        double esc = escalaLetra();
        t.setGridColor(tonoFondo(new Color(241, 245, 249)));
        t.setSelectionBackground(tonoFondo(new Color(239, 246, 255)));
        t.setSelectionForeground(tono(new Color(30, 41, 59)));
        t.setRowHeight((int) Math.round(28 * esc));
        javax.swing.table.JTableHeader h = t.getTableHeader();
        if (h != null) {
            if (h.getClientProperty("temaGuardado") == null) {
                h.putClientProperty("temaGuardado", Boolean.TRUE);
                h.putClientProperty("temaFondo", h.getBackground());
                h.putClientProperty("temaTexto", h.getForeground());
                h.putClientProperty("temaFuente", h.getFont());
            }
            h.setBackground(tonoFondo((Color) h.getClientProperty("temaFondo")));
            h.setForeground(tono((Color) h.getClientProperty("temaTexto")));
            h.setFont(escalar((Font) h.getClientProperty("temaFuente")));
        }
        for (int i = 0; i < t.getColumnModel().getColumnCount(); i++) {
            javax.swing.table.TableColumn col = t.getColumnModel().getColumn(i);
            int[] base = anchosBaseColumnas.computeIfAbsent(col, k -> new int[]{k.getPreferredWidth(), k.getMinWidth()});
            // el mínimo no se escala (si no, la tabla no entra a letras grandes); la columna flexible
            // (nombre) conserva al menos un tercio de su ancho
            col.setMinWidth(base[1] > 15 ? base[1] : (int) Math.round(base[0] * 0.35));
            col.setPreferredWidth((int) Math.round(base[0] * esc));
        }
        if (t.getParent() instanceof JViewport) {
            t.getParent().setBackground(tonoFondo(Color.WHITE));
        }
    }

    /** Recalcula un borde con los colores del tema y la letra escalada (títulos de las tarjetas). */
    private javax.swing.border.Border transformarBorde(javax.swing.border.Border b) {
        if (b instanceof javax.swing.border.CompoundBorder) {
            javax.swing.border.CompoundBorder cb = (javax.swing.border.CompoundBorder) b;
            return BorderFactory.createCompoundBorder(transformarBorde(cb.getOutsideBorder()), transformarBorde(cb.getInsideBorder()));
        }
        if (b instanceof TitledBorder) {
            TitledBorder tb = (TitledBorder) b;
            Font f = tb.getTitleFont() != null ? tb.getTitleFont() : (Font) uiOriginal.get("TitledBorder.font");
            Color c = tb.getTitleColor() != null ? tb.getTitleColor() : COLOR_PRIMARY;
            return new TitledBorder(transformarBorde(tb.getBorder()), tb.getTitle(), tb.getTitleJustification(),
                    tb.getTitlePosition(), escalar(f), tono(c));
        }
        if (b instanceof javax.swing.border.MatteBorder) {
            javax.swing.border.MatteBorder mb = (javax.swing.border.MatteBorder) b;
            if (mb.getMatteColor() == null) return b;
            Insets in = mb.getBorderInsets();
            return BorderFactory.createMatteBorder(in.top, in.left, in.bottom, in.right, tonoFondo(mb.getMatteColor()));
        }
        if (b instanceof LineBorder) {
            LineBorder lb = (LineBorder) b;
            return new LineBorder(isDarkMode ? OSC_BORDE : lb.getLineColor(), lb.getThickness(), lb.getRoundedCorners());
        }
        return b;
    }

    /** Pestañas planas: respetan la paleta en ambos temas (las de Windows ignoran los colores). */
    private class PestaniasUI extends javax.swing.plaf.basic.BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(7, 16, 7, 16);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(6, 10, 0, 10);
            contentBorderInsets = new Insets(1, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics g, int placement, int idx, int x, int y, int w, int h, boolean sel) {
            g.setColor(sel ? tonoFondo(Color.WHITE) : tonoFondo(new Color(241, 245, 249)));
            g.fillRect(x, y, w, h);
        }

        @Override
        protected void paintTabBorder(Graphics g, int placement, int idx, int x, int y, int w, int h, boolean sel) {
            g.setColor(tonoFondo(COLOR_BORDER));
            g.drawLine(x, y, x + w - 1, y);
            g.drawLine(x, y, x, y + h - 1);
            g.drawLine(x + w - 1, y, x + w - 1, y + h - 1);
            if (sel) {
                g.setColor(tono(COLOR_PRIMARY));
                g.fillRect(x + 1, y + h - 3, w - 2, 3);
            }
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int placement, Rectangle[] rects, int idx,
                                           Rectangle iconRect, Rectangle textRect, boolean sel) {
            // sin recuadro punteado de foco
        }

        @Override
        protected void paintContentBorder(Graphics g, int placement, int selIdx) {
            int y = calculateTabAreaHeight(placement, runCount, maxTabHeight);
            g.setColor(tonoFondo(COLOR_BORDER));
            g.drawLine(0, y, tabPane.getWidth(), y);
        }

        @Override
        protected void paintText(Graphics g, int placement, Font font, FontMetrics metrics, int idx,
                                 String title, Rectangle textRect, boolean sel) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(font);
            g2.setColor(sel ? tono(COLOR_PRIMARY) : tono(new Color(71, 85, 105)));
            g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
        }
    }
}
