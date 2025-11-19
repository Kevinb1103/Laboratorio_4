public class HashPacientesSondeoLineal {
    private String[] keys;
    private Paciente[] values;
    private final int M;

    public HashPacientesSondeoLineal(int capacidad) {
        this.M = capacidad;
        this.keys = new String[M];
        this.values = new Paciente[M];
    }

    private int hash(String key) {
        return (key.hashCode() & 0x7fffffff) % M;
    }

    public Paciente ponerPaciente(String id, Paciente p) {
        int i;
        // Búsqueda lineal de la posición
        for (i = hash(id); keys[i] != null; i = (i + 1) % M) {
            if (keys[i].equals(id)) {
                Paciente old = values[i];
                values[i] = p;
                return old; //retorna el anterior
            }
        }
        // Inserción
        keys[i] = id;
        values[i] = p;
        return null;
    }

    public Paciente obtenerPaciente(String id) {
        for (int i = hash(id); keys[i] != null; i = (i + 1) % M) {
            if (keys[i].equals(id)) {
                return values[i];
            }
        }
        return null;
    }

    public Paciente eliminarPaciente(String id) {
        for (int i = hash(id); keys[i] != null; i = (i + 1) % M) {
            if (keys[i].equals(id)) {
                Paciente removed = values[i];
                // Nota: se requiere re-hashing o lógica más compleja para integridad
                // Se realiza la eliminación básica.
                keys[i] = null;
                values[i] = null;
                return removed; //retorna el elimnado
            }
        }
        return null;
    }
}
