import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TaskTableModel extends AbstractTableModel {
    private static final String[] COLUMN = { "Titulo", "Descriptcion", "Fecha", "Hora", "Estado" };

    private static final int DESC_MAX = 60;

    private final List<Task> tasks;

    private final DateTimeFormatter fDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final DateTimeFormatter fTime = DateTimeFormatter.ofPattern("HH:mm");

    public TaskTableModel(List<Task> tasks) {
        this.tasks = tasks;
    }

    public Task getTaskAt(int row) {
        return tasks.get(row);
    }

    @Override
    public int getRowCount() {
        return tasks.size();
    }
    @Override
    public int getColumnCount() {
        return COLUMN.length;
    }

    @Override
    public String getColumnName(int col) {
        return COLUMN[col];
    }

    @Override
    public Object getValueAt(int row, int col) {
        Task t = tasks.get(row);
        switch (col) {
            case 0:
                return t.getTitulo();
            case 1:
                return ellipsis(t.getDescripcion(), DESC_MAX);
            case 2:
                return t.getFecha().format(fDate);
            case 3:
                return  t.getHora().format(fTime);
            case 4:
                return t.getStatus().name();
            default:
                return "";
        }
    }

    private String ellipsis(String s, int max) {
        if (s == null || s.length() <= max)
            return s == null ? "" : s;

        return s.substring(0, max - 3) + "...";
    }

}
