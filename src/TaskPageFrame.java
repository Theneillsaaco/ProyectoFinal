import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TaskPageFrame extends JFrame {
    private final AuthService auth;

    private final TaskServices taskService;

    private final JTextField  txtTitulo = new JTextField();

    private final JTextArea   txtDesc   = new JTextArea(4, 20);

    private final JTextField  txtFecha  = new JTextField();

    private final JTextField  txtHora   = new JTextField();

    private final JButton btnGuardar = new JButton("Guardar");

    private final JButton btnLimpiar = new JButton("Limpiar");

    private final JButton btnLogout  = new JButton("Salir");

    private final TaskTableModel tableModel;

    private final JTable table;

    private Task editingTask = null;

    private final DateTimeFormatter fDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final DateTimeFormatter fTime = DateTimeFormatter.ofPattern("HH:mm");

    public TaskPageFrame(AuthService auth, TaskServices taskService) {
        this.auth = auth;
        this.taskService = taskService;

        if (!auth.isLogged()) {
            dispose();
            new LoginFrame().setVisible(true);
            this.tableModel = new TaskTableModel(new ArrayList<>());
            this.table = new JTable(tableModel);
            return;
        }

        this.tableModel = new TaskTableModel(taskService.getAll());
        this.table = new JTable(tableModel);
        this.table.setRowHeight(28);
        this.table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        setTitle("Task Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 560);
        setLocationRelativeTo(null);

        buildUI();
        wireEvents();
        resetForm();
        refreshTable();
    }


    // UI
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        root.add(buildHeader(),                BorderLayout.NORTH);
        root.add(buildMain(),                  BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel title = new JLabel("Task Manager");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        JLabel sub = new JLabel("Formulario");
        sub.setForeground(new Color(90, 90, 90));

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        left.add(title);
        left.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        btnLogout.setFocusPainted(false);
        right.add(btnLogout);

        p.add(left,  BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private JPanel buildMain() {
        JPanel main = new JPanel(new GridLayout(1, 2, 12, 12));
        main.add(buildFormPanel());
        main.add(buildTablePanel());
        return main;
    }

    private JPanel buildFormPanel() {
        JPanel card = createCard();

        JLabel h = new JLabel("Crear / Editar tarea");
        h.setFont(new Font("Arial", Font.BOLD, 16));
        card.add(h, BorderLayout.NORTH);

        // Grid del formulario
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets  = new Insets(6, 6, 6, 6);
        c.fill    = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        addFormRow(form, c, 0, "Título:",              txtTitulo);
        addFormRow(form, c, 1, "Fecha (yyyy-MM-dd):",  txtFecha);
        addFormRow(form, c, 2, "Hora (HH:mm):",        txtHora);

        // Descripción (ocupa más espacio vertical)
        c.gridx = 0; c.gridy = 3; c.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Descripción:"), c);
        c.gridx = 1; c.fill = GridBagConstraints.BOTH; c.weighty = 1;
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setFont(new Font("Arial", Font.PLAIN, 14));
        form.add(new JScrollPane(txtDesc), c);

        card.add(form, BorderLayout.CENTER);

        // Botones
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGuardar.setFont(new Font("Arial", Font.BOLD, 13));
        btnLimpiar.setFont(new Font("Arial", Font.PLAIN, 13));
        actions.add(btnLimpiar);
        actions.add(btnGuardar);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildTablePanel() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(10, 10));
        card.add(buildTableHeader(), BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(buildActionsPanel(),    BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildTableHeader() {
        JPanel p = new JPanel(new BorderLayout());

        JLabel h = new JLabel("Listado de tareas");
        h.setFont(new Font("Arial", Font.BOLD, 16));
        JLabel hint = new JLabel("Tip: doble click para cargar en el formulario");
        hint.setForeground(new Color(90, 90, 90));

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        left.add(h);
        left.add(hint);
        p.add(left, BorderLayout.WEST);
        return p;
    }

    private JPanel buildActionsPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        JButton btnEditar     = new JButton("Editar");
        JButton btnEliminar   = new JButton("Eliminar");
        JButton btnRealizada  = new JButton("Realizada");
        JButton btnDesestimar = new JButton("Desestimar");
        JButton btnReabrir    = new JButton("Reabrir");

        btnEditar.addActionListener(e -> {
            Task t = getSelectedTask();
            if (t != null) loadToForm(t);
        });

        btnEliminar.addActionListener(e -> {
            Task t = getSelectedTask();
            if (t == null) return;
            if (!AlertService.confirm(this, "¿Eliminar la tarea seleccionada?")) return;
            taskService.delete(t);
            AlertService.success(this, "Tarea eliminada.");
            resetForm();
            refreshTable();
        });

        btnRealizada.addActionListener(e -> changeStatus(TaskStatus.REALIZADA, "REALIZADA"));
        btnDesestimar.addActionListener(e -> changeStatus(TaskStatus.DESESTIMADA, "DESESTIMADA"));
        btnReabrir.addActionListener(e -> changeStatus(TaskStatus.ACTIVA, "ACTIVA"));

        p.add(btnEditar);
        p.add(btnEliminar);
        p.add(btnRealizada);
        p.add(btnDesestimar);
        p.add(btnReabrir);
        return p;
    }

    // Logica de eventos
    private void wireEvents() {
        btnGuardar.addActionListener(e -> onSave());
        btnLimpiar.addActionListener(e -> resetForm());
        btnLogout.addActionListener(e -> onLogout());

        table.getSelectionModel().addListSelectionListener(this::onRowSelected);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Task t = getSelectedTask();
                    if (t != null) loadToForm(t);
                }
            }
        });
    }

    private void onRowSelected(ListSelectionEvent e) {
        // aqui tengo que hacer algo xd
    }

    private void onSave() {
        String titulo = txtTitulo.getText().trim();
        String desc   = txtDesc.getText().trim();
        String sFecha = txtFecha.getText().trim();
        String sHora  = txtHora.getText().trim();

        if (titulo.isEmpty()) {
            AlertService.warning(this, "El título es obligatorio.");
            txtTitulo.requestFocus();
            return;
        }
        if (desc.isEmpty()) {
            AlertService.warning(this, "La descripción es obligatoria.");
            txtDesc.requestFocus();
            return;
        }

        LocalDate fecha;
        LocalTime hora;
        try { fecha = LocalDate.parse(sFecha, fDate); }
        catch (Exception ex) {
            AlertService.error(this, "Fecha inválida. Formato requerido: yyyy-MM-dd");
            txtFecha.requestFocus();
            return;
        }
        try { hora = LocalTime.parse(sHora, fTime); }
        catch (Exception ex) {
            AlertService.error(this, "Hora inválida. Formato requerido: HH:mm (ej: 09:30)");
            txtHora.requestFocus();
            return;
        }

        if (editingTask == null) {
            taskService.add(new Task(titulo, desc, fecha, hora));
            AlertService.success(this, "Tarea creada.");
        } else {
            if (!AlertService.confirm(this, "¿Guardar cambios de la tarea?")) return;
            editingTask.setTitulo(titulo);
            editingTask.setDescripcion(desc);
            editingTask.setFecha(fecha);
            editingTask.setHora(hora);
            taskService.update(editingTask);
            AlertService.success(this, "Tarea actualizada.");
        }

        resetForm();
        refreshTable();
    }

    private void onLogout() {
        if (!AlertService.confirm(this, "¿Deseas salir (logout)?")) return;
        auth.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }


    private void loadToForm(Task t) {
        txtTitulo.setText(t.getTitulo());
        txtDesc.setText(t.getDescripcion());
        txtFecha.setText(t.getFecha().format(fDate));
        txtHora.setText(t.getHora().format(fTime));
        btnGuardar.setText("Actualizar");
        editingTask = t;
        txtTitulo.requestFocus();
    }

    private void resetForm() {
        editingTask = null;
        txtTitulo.setText("");
        txtDesc.setText("");
        txtFecha.setText(LocalDate.now().format(fDate));
        txtHora.setText(LocalTime.now().withSecond(0).withNano(0).format(fTime));
        btnGuardar.setText("Guardar");
        txtTitulo.requestFocus();
    }

    // Helpers
    private void changeStatus(TaskStatus newStatus, String label) {
        Task t = getSelectedTask();
        if (t == null) return;
        if (t.getStatus() == newStatus) {
            AlertService.warning(this, "Esta tarea ya tiene el estado " + label + ".");
            return;
        }
        if (!AlertService.confirm(this, "¿Cambiar estado a " + label + "?")) return;
        taskService.setStatus(t, newStatus);
        AlertService.success(this, "Estado cambiado a " + label + ".");
        refreshTable();
    }

    private Task getSelectedTask() {
        int row = table.getSelectedRow();
        if (row < 0) {
            AlertService.warning(this, "Selecciona una tarea en la tabla.");
            return null;
        }
        return tableModel.getTaskAt(table.convertRowIndexToModel(row));
    }

    private void refreshTable() {
        tableModel.fireTableDataChanged();
    }

    private JPanel createCard() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(12, 12, 12, 12)));
        return card;
    }

    private void addFormRow(JPanel form, GridBagConstraints c, int row, String label, JTextField field) {
        c.gridx = 0; c.gridy = row; c.anchor = GridBagConstraints.CENTER;
        c.fill  = GridBagConstraints.HORIZONTAL; c.weighty = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        form.add(field, c);
    }
}
