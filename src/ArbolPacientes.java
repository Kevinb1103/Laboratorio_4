import java.util.ArrayList;
import java.util.List;

public class ArbolPacientes {
    private static class NodoArbol {
        Paciente paciente;
        NodoArbol izquierda;
        NodoArbol derecha;

        public NodoArbol(Paciente p) {
            this.paciente = p;
            this.izquierda = null;
            this.derecha = null;
        }
    }

    private NodoArbol raiz;

    public ArbolPacientes() {
        this.raiz = null;
    }

    public void insertar(Paciente p) {
        raiz = insertarRecursivo(raiz, p);
    }

    private NodoArbol insertarRecursivo(NodoArbol actual, Paciente p) {
        if (actual == null) {
            return new NodoArbol(p);
        }

        int comparacion = p.getId().compareTo(actual.paciente.getId());

        if (comparacion < 0) {
            actual.izquierda = insertarRecursivo(actual.izquierda, p);
        } else if (comparacion > 0) {
            actual.derecha = insertarRecursivo(actual.derecha, p);
        }
        return actual;
    }

    public Paciente buscar(String id) {
        return buscarRecursivo(raiz, id);
    }

    private Paciente buscarRecursivo(NodoArbol actual, String id) {
        if (actual == null) {
            return null;
        }

        int comparacion = id.compareTo(actual.paciente.getId());

        if (comparacion == 0) {
            return actual.paciente;
        } else if (comparacion < 0) {
            return buscarRecursivo(actual.izquierda, id);
        } else {
            return buscarRecursivo(actual.derecha, id);
        }
    }

    public List<Paciente> obtenerPacientesEnOrden() {
        List<Paciente> lista = new ArrayList<>();
        inOrder(raiz, lista);
        return lista;
    }

    //recorrido In-Order: produce la lista ordenada por ID
    private void inOrder(NodoArbol nodo, List<Paciente> lista) {
        if (nodo != null) {
            inOrder(nodo.izquierda, lista);
            lista.add(nodo.paciente);
            inOrder(nodo.derecha, lista);
        }
    }
}

