import java.util.Stack;

public class Paciente implements Comparable<Paciente> {
    private final String id;
    private String nombre;
    private int categoria;
    private final long tiempoLlegada;
    private final Stack<String> historialCambios;

    public Paciente(String id, String nombre, int categoria, long tiempoLlegada) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.tiempoLlegada = tiempoLlegada;
        this.historialCambios = new Stack<>();
    }

    public int compareTo(Paciente otro) {
        //1-prioridad: Categoria
        if (this.categoria != otro.categoria) {
            return Integer.compare(this.categoria, otro.categoria);
        }
        //2-desempate: Tiempo de Llegada (FIFO)
        return Long.compare(this.tiempoLlegada, otro.tiempoLlegada);
    }

    public void registrarCambio(String descripcion) {
        this.historialCambios.push(descripcion);
    }

    // Getters y Setters
    public String getId() {
        return id;
    }
    public int getCategoria() {
        return categoria;
    }
    public long getTiempoLlegada() {
        return tiempoLlegada;
    }
    public String getNombre() {
        return nombre;
    }
    public Stack<String> getHistorialCambios() {
        return historialCambios;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public void setCategoria(int categoria) {
        this.categoria = categoria;
    }

    public String toString() {
        return String.format("[ID:%s, Cat:%d, Llegada:%d]", id, categoria, tiempoLlegada);
    }
}
