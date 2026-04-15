package view;

import model.domain.Vehiculo;
import model.service.VehiculoService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * CAPA VIEW (Vista) - Interfaz Gráfica con Swing
 * ------------------------------------------------
 * Esta clase se encarga exclusivamente de dibujar la ventana y recoger
 * las interacciones del usuario. No ataca a la base de datos directamente,
 * siempre delega las acciones en VehiculoService (Patrón MVC).
 */
public class VehiculoDesktopUI extends JFrame {

    // --- Paleta de colores corporativa (Dark Theme) ---
    private static final Color C_BG_DARK    = new Color(18,  20,  28);   
    private static final Color C_BG_PANEL   = new Color(28,  32,  44);   
    private static final Color C_BG_CARD    = new Color(36,  42,  58);   
    private static final Color C_ACCENT     = new Color(82, 140, 255);   // Azul
    private static final Color C_ACCENT2    = new Color(255, 107,  87);  // Rojo
    private static final Color C_ACCENT3    = new Color( 72, 199, 142);  // Verde
    private static final Color C_TEXT_PRI   = new Color(230, 235, 255);  
    private static final Color C_TEXT_SEC   = new Color(120, 132, 165);  
    private static final Color C_BORDER     = new Color( 50,  58,  82);  
    private static final Color C_ROW_SEL    = new Color( 55,  70, 110);  
    private static final Color C_ROW_ALT    = new Color( 32,  38,  52);  

    // --- Tipografía ---
    private static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD,  22);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_TABLE    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_HEADER   = new Font("Segoe UI", Font.BOLD,  12);

    // Instancia del servicio con la lógica de negocio
    private final VehiculoService service = new VehiculoService();

    // Componentes globales de la interfaz
    private DefaultTableModel tableModel;
    private JTable tabla;
    private JTextField txtFiltroId;
    private JTextField txtFiltroMarca;
    private JLabel lblEstado;

    public VehiculoDesktopUI() {
        configurarVentana();
        getContentPane().setBackground(C_BG_DARK);
        // Usamos BorderLayout para dividir la ventana en zonas claras
        getContentPane().setLayout(new BorderLayout(0, 0));

        getContentPane().add(crearPanelSuperior(), BorderLayout.NORTH);
        getContentPane().add(crearPanelCentral(), BorderLayout.CENTER);
        getContentPane().add(crearBarraEstado(), BorderLayout.SOUTH);

        // Cargamos los datos de la BD al abrir la aplicación
        cargarTabla(service.obtenerTodos());
    }

    private void configurarVentana() {
        setTitle("Catálogo de Vehículos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 640);
        setMinimumSize(new Dimension(820, 500));
        setLocationRelativeTo(null); // Centra la ventana en la pantalla
    }

    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(C_BG_PANEL);
        panel.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(16, 24, 16, 24)
        ));

        JPanel izquierda = new JPanel();
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));
        izquierda.setOpaque(false);

        JLabel lblTitulo = new JLabel("Catálogo de Vehículos");
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(C_TEXT_PRI);

        JLabel lblSub = new JLabel("Sistema de gestión JDBC · MySQL");
        lblSub.setFont(FONT_SMALL);
        lblSub.setForeground(C_TEXT_SEC);

        izquierda.add(lblTitulo);
        izquierda.add(Box.createVerticalStrut(2));
        izquierda.add(lblSub);

        JButton btnNuevo = crearBoton("Nuevo Vehículo", C_ACCENT3);
        btnNuevo.addActionListener(e -> abrirFormulario(null, ModoFormulario.ALTA));

        panel.add(izquierda, BorderLayout.WEST);
        panel.add(btnNuevo,  BorderLayout.EAST);
        return panel;
    }

    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(C_BG_DARK);
        panel.add(crearPanelFiltros(), BorderLayout.NORTH);
        panel.add(crearPanelTabla(),   BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelFiltros() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        panel.setBackground(C_BG_PANEL);
        panel.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(4, 12, 4, 12)
        ));

        JLabel lblFiltros = new JLabel("Filtros:");
        lblFiltros.setFont(FONT_SUBTITLE);
        lblFiltros.setForeground(C_TEXT_SEC);

        JLabel lblId = crearEtiqueta("ID exacto:");
        txtFiltroId = crearCampoTexto(80, "ej. 3");

        JLabel lblMarca = crearEtiqueta("Marca / Modelo:");
        txtFiltroMarca = crearCampoTexto(160, "ej. Toyota");

        JButton btnBuscar = crearBoton("Buscar", C_ACCENT);
        btnBuscar.addActionListener(e -> aplicarFiltros());

        JButton btnTodo = crearBoton("Ver todo", C_ACCENT3);
        btnTodo.addActionListener(e -> {
            txtFiltroId.setText("");
            txtFiltroMarca.setText("");
            cargarTabla(service.obtenerTodos());
        });

        // Eventos para buscar al pulsar Enter
        txtFiltroId.addActionListener(e -> aplicarFiltros());
        txtFiltroMarca.addActionListener(e -> aplicarFiltros());

        panel.add(lblFiltros);
        panel.add(Box.createHorizontalStrut(4));
        panel.add(lblId);
        panel.add(txtFiltroId);
        panel.add(lblMarca);
        panel.add(txtFiltroMarca);
        panel.add(btnBuscar);
        panel.add(btnTodo);
        return panel;
    }

    private JScrollPane crearPanelTabla() {
        String[] columnas = {"ID", "Marca", "Modelo", "Matrícula", "Consumo (L/100)", "Acciones"};

        // Sobrescribimos el modelo para que la tabla sea de solo lectura
        // excepto la columna 5 (Acciones) para que los botones funcionen.
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 5; 
            }
        };

        tabla = new JTable(tableModel);
        estilizarTabla();

        // Renderizador y Editor para dibujar botones dentro del JTable
        tabla.getColumnModel().getColumn(5).setCellRenderer(new AccionesRenderer());
        tabla.getColumnModel().getColumn(5).setCellEditor(new AccionesEditor());

        tabla.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabla.getColumnModel().getColumn(0).setMaxWidth(70);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(200);
        tabla.getColumnModel().getColumn(5).setMinWidth(200);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(C_BG_DARK);
        scroll.setBackground(C_BG_DARK);
        return scroll;
    }

    private void estilizarTabla() {
        tabla.setBackground(C_BG_DARK);
        tabla.setForeground(C_TEXT_PRI);
        tabla.setFont(FONT_TABLE);
        tabla.setRowHeight(44);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setSelectionBackground(C_ROW_SEL);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setFocusable(false);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(C_BG_PANEL);
        header.setForeground(C_TEXT_SEC);
        header.setFont(FONT_HEADER);
        header.setPreferredSize(new Dimension(0, 36));
        header.setBorder(new MatteBorder(0, 0, 1, 0, C_BORDER));
        header.setReorderingAllowed(false);

        // Renderizador para hacer el efecto cebra (filas de colores alternos)
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                label.setBorder(new EmptyBorder(0, 14, 0, 14));
                label.setFont(FONT_TABLE);

                if (sel) {
                    label.setBackground(C_ROW_SEL);
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(row % 2 == 0 ? C_BG_DARK : C_ROW_ALT);
                    label.setForeground(C_TEXT_PRI);
                }
                return label;
            }
        });
    }

    private JPanel crearBarraEstado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(C_BG_PANEL);
        panel.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, C_BORDER),
            new EmptyBorder(6, 20, 6, 20)
        ));

        lblEstado = new JLabel("Cargando...");
        lblEstado.setFont(FONT_SMALL);
        lblEstado.setForeground(C_TEXT_SEC);

        JLabel lblCopy = new JLabel("Gestión de Vehículos · JDBC + MySQL");
        lblCopy.setFont(FONT_SMALL);
        lblCopy.setForeground(new Color(60, 70, 100));

        panel.add(lblEstado, BorderLayout.WEST);
        panel.add(lblCopy,   BorderLayout.EAST);
        return panel;
    }

    /**
     * Vuelca la lista de vehículos en el modelo de la tabla.
     */
    private void cargarTabla(List<Vehiculo> lista) {
        tableModel.setRowCount(0); // Limpia la tabla actual

        for (Vehiculo v : lista) {
            tableModel.addRow(new Object[]{
                v.getId(),
                v.getMarca(),
                v.getModelo(),
                v.getMatricula(),
                String.format("%.2f", v.getConsumoHomologado()),
                v.getId() // Columna invisible usada para las acciones
            });
        }

        int n = lista.size();
        lblEstado.setText(n == 0 ? "No se encontraron registros." : n + " vehículos encontrados.");
    }

    /**
     * Controla la lógica de búsqueda delegando en el Service.
     */
    private void aplicarFiltros() {
        String textoId    = txtFiltroId.getText().trim();
        String textoMarca = txtFiltroMarca.getText().trim();

        if (!textoId.isEmpty()) {
            try {
                int id = Integer.parseInt(textoId);
                Vehiculo v = service.buscarPorId(id);
                if (v != null) {
                    cargarTabla(List.of(v));
                } else {
                    cargarTabla(List.of());
                    mostrarInfo("No se encontró ningún vehículo con ID " + id + ".");
                }
            } catch (NumberFormatException ex) {
                mostrarError("El ID debe ser un número entero válido.");
            }
        } else if (!textoMarca.isEmpty()) {
            cargarTabla(service.buscarPorMarcaOModelo(textoMarca));
        } else {
            cargarTabla(service.obtenerTodos());
        }
    }

    // --- ENUMERADO: Controla el estado del formulario ---
    enum ModoFormulario {
        ALTA, MODIFICAR, ELIMINAR
    }

    /**
     * FORMULARIO COMPARTIDO: Reutilizamos la misma ventana para Alta, Modificación y Baja.
     * Según el ModoFormulario, se adaptan los textos y permisos (ej. solo lectura).
     */
    private void abrirFormulario(Vehiculo vehiculo, ModoFormulario modo) {
        JDialog dialog = new JDialog(this, obtenerTituloDialogo(modo), true);
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.getContentPane().setBackground(C_BG_PANEL);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(C_BG_PANEL);
        contenido.setBorder(new EmptyBorder(24, 32, 16, 32));

        JLabel lblTitulo = new JLabel(obtenerTituloDialogo(modo));
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(obtenerColorModo(modo));
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(obtenerSubtituloDialogo(modo));
        lblSub.setFont(FONT_SMALL);
        lblSub.setForeground(C_TEXT_SEC);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        contenido.add(lblTitulo);
        contenido.add(Box.createVerticalStrut(4));
        contenido.add(lblSub);
        contenido.add(Box.createVerticalStrut(20));

        JSeparator sep = new JSeparator();
        sep.setForeground(C_BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        contenido.add(sep);
        contenido.add(Box.createVerticalStrut(16));

        // En modo eliminar, bloqueamos la edición de los JTextField
        boolean editable = (modo != ModoFormulario.ELIMINAR);

        JTextField tfMarca    = crearCampoFormulario(editable);
        JTextField tfModelo   = crearCampoFormulario(editable);
        JTextField tfMatri    = crearCampoFormulario(editable);
        JTextField tfConsumo  = crearCampoFormulario(editable);

        if (vehiculo != null) {
            tfMarca.setText(vehiculo.getMarca());
            tfModelo.setText(vehiculo.getModelo());
            tfMatri.setText(vehiculo.getMatricula());
            tfConsumo.setText(String.valueOf(vehiculo.getConsumoHomologado()));
        }

        contenido.add(crearFilaCampo("Marca", tfMarca));
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(crearFilaCampo("Modelo", tfModelo));
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(crearFilaCampo("Matrícula", tfMatri));
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(crearFilaCampo("Consumo (L/100 km)", tfConsumo));
        contenido.add(Box.createVerticalStrut(24));

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBotones.setOpaque(false);
        panelBotones.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnCancelar = crearBoton("Cancelar", new Color(100, 110, 125));
        btnCancelar.addActionListener(e -> dialog.dispose());

        JButton btnConfirmar = crearBoton(obtenerTextoBoton(modo), obtenerColorModo(modo));
        btnConfirmar.addActionListener(e -> {
            if (procesarFormulario(modo, vehiculo, tfMarca, tfModelo, tfMatri, tfConsumo)) {
                dialog.dispose();
                cargarTabla(service.obtenerTodos());
            }
        });

        panelBotones.add(btnCancelar);
        panelBotones.add(btnConfirmar);

        contenido.add(panelBotones);
        dialog.setContentPane(contenido);
        dialog.setVisible(true);
    }

    /**
     * Lógica que se ejecuta al pulsar el botón principal del formulario.
     */
    private boolean procesarFormulario(ModoFormulario modo, Vehiculo original, JTextField tfMarca, JTextField tfModelo, JTextField tfMatri, JTextField tfConsumo) {
        switch (modo) {
            case ALTA: {
                if (!validarCamposObligatorios(tfMarca, tfModelo, tfMatri, tfConsumo)) return false;
                double consumo = parsearConsumo(tfConsumo.getText().trim());
                if (consumo < 0) return false; 

                Vehiculo nuevo = new Vehiculo(0, tfMarca.getText().trim(), tfModelo.getText().trim(), tfMatri.getText().trim(), consumo);
                service.guardarVehiculo(nuevo);
                mostrarExito("Vehículo dado de alta correctamente.");
                return true;
            }
            case MODIFICAR: {
                if (!validarCamposObligatorios(tfMarca, tfModelo, tfMatri, tfConsumo)) return false;
                double consumo = parsearConsumo(tfConsumo.getText().trim());
                if (consumo < 0) return false;

                Vehiculo modificado = new Vehiculo(original.getId(), tfMarca.getText().trim(), tfModelo.getText().trim(), tfMatri.getText().trim(), consumo);
                service.actualizarVehiculo(modificado);
                mostrarExito("Vehículo actualizado correctamente.");
                return true;
            }
            case ELIMINAR: {
                int respuesta = JOptionPane.showConfirmDialog(this, "¿Estás seguro de que quieres eliminar este vehículo?\nEsta acción no se puede deshacer.", "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (respuesta == JOptionPane.YES_OPTION) {
                    service.borrarVehiculo(original.getId());
                    mostrarExito("Vehículo eliminado correctamente.");
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    private void accionModificar(int fila) {
        int id = (int) tableModel.getValueAt(fila, 0);
        Vehiculo v = service.buscarPorId(id);
        if (v != null) abrirFormulario(v, ModoFormulario.MODIFICAR);
        else mostrarError("No se pudo recuperar el vehículo con ID " + id + ".");
    }

    private void accionEliminar(int fila) {
        int id = (int) tableModel.getValueAt(fila, 0);
        Vehiculo v = service.buscarPorId(id);
        if (v != null) {
            abrirFormulario(v, ModoFormulario.ELIMINAR);
            cargarTabla(service.obtenerTodos()); 
        } else {
            mostrarError("No se pudo recuperar el vehículo con ID " + id + ".");
        }
    }

    // --- CLASES INTERNAS: Dibujan y gestionan los botones dentro de la tabla ---

    class AccionesRenderer extends JPanel implements TableCellRenderer {
        private final JButton btnMod = crearBotonTabla("Modificar", C_ACCENT);
        private final JButton btnDel = crearBotonTabla("Eliminar",  C_ACCENT2);

        public AccionesRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 6, 6));
            setOpaque(true);
            add(btnMod);
            add(btnDel);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
            setBackground(row % 2 == 0 ? C_BG_DARK : C_ROW_ALT);
            return this;
        }
    }

    class AccionesEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        private final JButton btnMod = crearBotonTabla("Modificar", C_ACCENT);
        private final JButton btnDel = crearBotonTabla("Eliminar",  C_ACCENT2);
        private int filaActual = -1;

        public AccionesEditor() {
            panel.setOpaque(true);
            panel.add(btnMod);
            panel.add(btnDel);

            btnMod.addActionListener(e -> {
                fireEditingStopped(); 
                if (filaActual >= 0) accionModificar(filaActual);
            });

            btnDel.addActionListener(e -> {
                fireEditingStopped();
                if (filaActual >= 0) accionEliminar(filaActual);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object val, boolean sel, int row, int col) {
            filaActual = row; 
            panel.setBackground(C_ROW_SEL);
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return null; 
        }
    }

    // --- MÉTODOS AUXILIARES DE DISEÑO (Helpers) ---

    private JTextField crearCampoFormulario(boolean editable) {
        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setBackground(editable ? C_BG_CARD : C_BG_PANEL);
        tf.setForeground(editable ? C_TEXT_PRI : C_TEXT_SEC);
        tf.setCaretColor(C_TEXT_PRI);
        tf.setBorder(new CompoundBorder(new LineBorder(C_BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
        tf.setEditable(editable);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return tf;
    }

    private JPanel crearFilaCampo(String etiqueta, JTextField campo) {
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(FONT_BODY);
        lbl.setForeground(C_TEXT_SEC);
        lbl.setPreferredSize(new Dimension(140, 30)); 

        fila.add(lbl, BorderLayout.WEST);
        fila.add(campo, BorderLayout.CENTER);
        return fila;
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(FONT_SUBTITLE);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(color.darker()); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(color); }
        });
        return btn;
    }

    private JButton crearBotonTabla(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(FONT_SMALL);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_BODY);
        lbl.setForeground(C_TEXT_SEC);
        return lbl;
    }

    private JTextField crearCampoTexto(int ancho, String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setBackground(C_BG_CARD);
        tf.setForeground(C_TEXT_PRI);
        tf.setCaretColor(C_TEXT_PRI);
        tf.setBorder(new CompoundBorder(new LineBorder(C_BORDER, 1, true), new EmptyBorder(5, 8, 5, 8)));
        tf.setPreferredSize(new Dimension(ancho, 32));
        tf.setToolTipText(placeholder);
        return tf;
    }

    private void mostrarError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void mostrarInfo(String msg) { JOptionPane.showMessageDialog(this, msg, "Información", JOptionPane.INFORMATION_MESSAGE); }
    private void mostrarExito(String msg) { JOptionPane.showMessageDialog(this, msg, "Operación correcta", JOptionPane.INFORMATION_MESSAGE); }

    private String obtenerTituloDialogo(ModoFormulario modo) {
        return switch (modo) {
            case ALTA      -> "Nuevo Vehículo";
            case MODIFICAR -> "Modificar Vehículo";
            case ELIMINAR  -> "Eliminar Vehículo";
        };
    }

    private String obtenerSubtituloDialogo(ModoFormulario modo) {
        return switch (modo) {
            case ALTA      -> "Rellena los datos del nuevo vehículo.";
            case MODIFICAR -> "Modifica los campos que desees actualizar.";
            case ELIMINAR  -> "Datos del vehículo a eliminar (solo lectura).";
        };
    }

    private String obtenerTextoBoton(ModoFormulario modo) {
        return switch (modo) {
            case ALTA      -> "Dar de Alta";
            case MODIFICAR -> "Guardar Cambios";
            case ELIMINAR  -> "Confirmar Baja";
        };
    }

    private Color obtenerColorModo(ModoFormulario modo) {
        return switch (modo) {
            case ALTA      -> C_ACCENT3;   
            case MODIFICAR -> C_ACCENT;    
            case ELIMINAR  -> C_ACCENT2;   
        };
    }

    private boolean validarCamposObligatorios(JTextField marca, JTextField modelo, JTextField matri, JTextField consumo) {
        if (marca.getText().trim().isEmpty() || modelo.getText().trim().isEmpty() || matri.getText().trim().isEmpty() || consumo.getText().trim().isEmpty()) {
            mostrarError("Todos los campos son obligatorios.");
            return false;
        }
        return true;
    }

    private double parsearConsumo(String texto) {
        try {
            return Double.parseDouble(texto.replace(",", "."));
        } catch (NumberFormatException e) {
            mostrarError("El consumo debe ser un número válido (ej. 6.5).");
            return -1;
        }
    }
}