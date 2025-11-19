import java.util.NoSuchElementException;

public class ColaPrioridadPacientes {
    private Paciente[] arreglo;
    private int tamano;
    private int capacidad;
    private static final int CAPACIDAD_INICIAL = 100;

    private void redimensionar(int nuevaCapacidad) {
        Paciente[] nuevoArreglo = new Paciente[nuevaCapacidad];
        for (int i = 0; i < tamano; i++){
            nuevoArreglo[i] = arreglo[i];
        }
        this.arreglo = nuevoArreglo;
        this.capacidad = nuevaCapacidad;
    }

    public ColaPrioridadPacientes() {
        this.capacidad = CAPACIDAD_INICIAL;
        this.arreglo = new Paciente[capacidad];
        this.tamano = 0;
    }

    private void sube(int k) { // Sift-up
        while (k > 0 && arreglo[k].compareTo(arreglo[(k - 1) / 2]) < 0) {
            intercambiar(k, (k - 1) / 2);
            k = (k - 1) / 2;
        }
    }

    private void baja(int k) { // Sift-down
        while (2 * k + 1 < tamano) {
            int j = 2 * k + 1;
            if (j + 1 < tamano && arreglo[j + 1].compareTo(arreglo[j]) < 0) {
                j++;
            }
            if (arreglo[k].compareTo(arreglo[j]) <= 0) break;

            intercambiar(k, j);
            k = j;
        }
    }

    private void intercambiar(int i, int j) {
        Paciente temp = arreglo[i];
        arreglo[i] = arreglo[j];
        arreglo[j] = temp;
    }

    public void insertar(Paciente p) {
        if (tamano == capacidad) {
            redimensionar(capacidad * 2);
        }
        arreglo[tamano] = p;
        sube(tamano);
        tamano++;
    }

    public Paciente extraerMin() {
        if (estavacia()) {
            throw new NoSuchElementException("El montón está vacío.");
        }
        Paciente min = arreglo[0];
        intercambiar(0, tamano - 1);
        arreglo[tamano - 1] = null;
        tamano--;
        baja(0);
        return min;
    }

    public Paciente obtenerMin() {
        if (estavacia()) {
            //una excepción estándar si la cola está vacía.
            throw new NoSuchElementException("El montón está vacío.");
        }
        return arreglo[0];
    }

    public boolean estavacia() {
        return tamano == 0;
    }

    public int getTamano() {
        return tamano;
    }
}
