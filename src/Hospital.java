import java.util.Map;

public class Hospital {
    private final HashPacientesEncadenado salaEsperaEncadenado;
    private final HashPacientesSondeoLineal salaEsperaSondeoLineal;
    private final ArbolPacientes historicoPacientes;
    private final ColaPrioridadPacientes colaAtencion;

    private final boolean usarEncadenado;

    //constructor para usar la versión encadenada
    public Hospital(HashPacientesEncadenado salaEspera) {
        this.salaEsperaEncadenado = salaEspera;
        this.salaEsperaSondeoLineal = null;
        this.usarEncadenado = true;
        this.historicoPacientes = new ArbolPacientes();
        this.colaAtencion = new ColaPrioridadPacientes();
    }

    //constructor para usar la versión sondeo lineal
    public Hospital(HashPacientesSondeoLineal salaEspera) {
        this.salaEsperaEncadenado = null;
        this.salaEsperaSondeoLineal = salaEspera;
        this.usarEncadenado = false;
        this.historicoPacientes = new ArbolPacientes();
        this.colaAtencion = new ColaPrioridadPacientes();
    }

    //el paciente entra a la fila de espera (Montón) y al directorio de activos (Hash Table).
    public void registrarPaciente(Paciente p) {
        colaAtencion.insertar(p);

        if (usarEncadenado) {
            salaEsperaEncadenado.ponerPaciente(p.getId(), p);
        } else {
            salaEsperaSondeoLineal.ponerPaciente(p.getId(), p);
        }
        p.registrarCambio("Ingreso a Urgencia");
    }

    //atiende al paciente de mayor prioridad, lo remueve de la cola y del directorio activo, y lo mueve al archivo histórico (BST)
    public Paciente atenderSiguiente() {
        if (colaAtencion.estavacia()) {
            return null;
        }

        Paciente p = colaAtencion.extraerMin();
        if (usarEncadenado) {
            salaEsperaEncadenado.eliminarPaciente(p.getId());
        } else {
            salaEsperaSondeoLineal.eliminarPaciente(p.getId());
        }
        historicoPacientes.insertar(p);
        p.registrarCambio("Alta/Atendido");

        return p;
    }

    public Paciente buscarPacienteActivo(String id) {
        if (usarEncadenado) {
            return salaEsperaEncadenado.obtenerPaciente(id);
        } else {
            return salaEsperaSondeoLineal.obtenerPaciente(id);
        }
    }

    public Paciente buscarPacienteHistorico(String id) {
        return historicoPacientes.buscar(id);
    }
    //Metodo para Reevaluar pripridad del paciente ( Metodo para el bonus)
    public void reevaluarPrioridad(String id, int nuevaCategoria) {
        // Busca al paciente activo en la sala de espera
        Paciente p = buscarPacienteActivo(id);

        if (p != null) {
            //Solo actualiza si la nueva categoria es mejor
            if (nuevaCategoria < p.getCategoria()) {
                //Actualiza la categoria
                p.setCategoria(nuevaCategoria);
                //Registra el cambio
                p.registrarCambio("Prioridad reevaluada a C" + nuevaCategoria);
            }
        }
    }

    //getters
    public ColaPrioridadPacientes getColaAtencion() {
        return colaAtencion;
    }
    public ArbolPacientes getHistoricoPacientes() {
        return historicoPacientes;
    }
    public  Object getSalaEspera() {
        if (usarEncadenado) {
            return salaEsperaEncadenado;
        } else {
            return salaEsperaSondeoLineal;
        }
    }
}