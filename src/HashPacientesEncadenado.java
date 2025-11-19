import java.util.LinkedList;

public class HashPacientesEncadenado {
// Clase auxiliar para los nodos en el encadenamiento
    private static class NodoHash {
         String id;
         Paciente paciente;

        public NodoHash(String id, Paciente p) {
            this.id = id;
            this.paciente = p;
        }
    }


    private LinkedList[] tabla;
    private final int M; // Tamaño fijo

    public HashPacientesEncadenado(int capacidad) {
        this.M = capacidad;
        this.tabla = (LinkedList<NodoHash>[]) new LinkedList[M];
        //Inicializa cada posición con una nueva lista enlazada
        for (int i = 0; i < M; i++) {
            this.tabla[i] = new LinkedList<NodoHash>();
        }
    }

    // Función de Hash propia
    private int hash(String key) {
        return (key.hashCode() & 0x7fffffff) % M;
    }

    public Paciente ponerPaciente(String id, Paciente p) {
        int i = hash(id);
        // es necesario hacer un "cast" (conversión) al obtener la lista
        LinkedList<NodoHash> lista = tabla[i];

        for (NodoHash nodo : lista) {
            if (nodo.id.equals(id)) {
                Paciente old = nodo.paciente;
                nodo.paciente = p; // actualiza
                return old;
            }
        }
        lista.add(new NodoHash(id, p)); // Inserta nuevo nodo
        return null;
    }

    public Paciente obtenerPaciente(String id) {
        int i = hash(id);

        LinkedList<NodoHash> lista = tabla[i];

        for (NodoHash nodo : lista) {
            if (nodo.id.equals(id)) {
                return nodo.paciente;
            }
        }
        return null;
    }

    public Paciente eliminarPaciente(String id) {
        int i = hash(id);
        LinkedList<NodoHash> lista = tabla[i];

        for (int j = 0; j < lista.size(); j++) {
            if (lista.get(j).id.equals(id)) {
                Paciente removed = lista.get(j).paciente;
                lista.remove(j);
                return removed; //retorna el eliminado
            }
        }
        return null;
    }
}
