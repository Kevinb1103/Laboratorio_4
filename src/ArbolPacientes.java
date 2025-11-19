import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

public class ArbolPacientes {

    // Clase interna o anidada para representar los nodos del árbol
    private static class NodoArbol {
        Paciente paciente;
        NodoArbol izquierda;
        NodoArbol derecha;

        public NodoArbol(Paciente paciente) {
            this.paciente = paciente;
            this.izquierda = null;
            this.derecha = null;
        }
    }

    private NodoArbol raiz;

    public ArbolPacientes() {
        this.raiz = null;
    }

    public void insertar(Paciente p) {
        if (raiz == null) {
            raiz = new NodoArbol(p);
            return;
        }

        NodoArbol actual = raiz;
        NodoArbol padre = null;

        // Recorrer el árbol iterativamente hasta encontrar la posición de inserción
        while (actual != null) {
            padre = actual;
           // La llave de ordenamiento del árbol es el id (String) del paciente
            int comparacion = p.getId().compareTo(actual.paciente.getId());

            if (comparacion < 0) {
                actual = actual.izquierda;
            } else if (comparacion > 0) {
                actual = actual.derecha;
            } else {
                // El ID ya existe (no se inserta duplicado)
                return;
            }
        }

        // Una vez que actual es null, padre apunta al nodo donde debemos insertar
        if (p.getId().compareTo(padre.paciente.getId()) < 0) {
            padre.izquierda = new NodoArbol(p);
        } else {
            padre.derecha = new NodoArbol(p);
        }
    }


    public Paciente buscar(String id) {
        NodoArbol actual = raiz;

        while (actual != null) {
            int comparacion = id.compareTo(actual.paciente.getId());

            if (comparacion == 0) {
                return actual.paciente; // Encontrado
            } else if (comparacion < 0) {
                actual = actual.izquierda; // Ir a la izquierda
            } else {
                actual = actual.derecha; // Ir a la derecha
            }
        }
        return null;
    }

    public List<Paciente> obtenerPacientesEnOrden() {
        List<Paciente> lista = new ArrayList<>();
        inOrderRecorrer(raiz, lista);
        return lista;
    }

    private void inOrderRecorrer(NodoArbol nodo, List<Paciente> lista) {
        if (nodo != null) {
            inOrderRecorrer(nodo.izquierda, lista);
            lista.add(nodo.paciente);
            inOrderRecorrer(nodo.derecha, lista);
        }
    }
}