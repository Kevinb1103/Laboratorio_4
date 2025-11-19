import java.util.*;
import java.io.*;
import java.util.concurrent.TimeUnit;

public class Experimentacion {

    private static final int TIEMPO_MAXIMO_SIMULACION = 1440; // 24 horas en minutos
    private static final int M_HASH_CAPACIDAD = 10007; // Número primo para Hash
    private static final long SEED_SIMULACION = 42; // Seed para la simulación


    // Genera un ID //
    private static String generarID(int indice) {
        return String.format("RUT-%07d", indice);
    }

    // Genera un Paciente con categoría aleatoria //
    private static Paciente generarPacienteAleatorio(int indice, long tiempoLlegada, Random random) {
        double prob = random.nextDouble();
        int categoria;

        // Distribución de Categorías: C1-10%, C2-15%, C3-18%, C4-27%, C5-30%
        if (prob < 0.10) { // C1
            categoria = 1;
        } else if (prob < 0.25) { // C2 (0.10 + 0.15)
            categoria = 2;
        } else if (prob < 0.43) { // C3 (0.25 + 0.18)
            categoria = 3;
        } else if (prob < 0.70) { // C4 (0.43 + 0.27)
            categoria = 4;
        } else { // C5 (0.70 + 0.30)
            categoria = 5;
        }

        return new Paciente(generarID(indice), "Paciente " + indice, categoria, tiempoLlegada);
    }

    public static void main(String[] args) {

        experimento1();
        //experimento2();
        experimento3();

        //experimento4();
    }


    //   EXPERIMENTO 1: Análisis del Montón


    public static void experimento1() {
        System.out.println("---  EXPERIMENTO 1: Análisis del Montón (O(log n)) ---");

        // Valores de N
        int[] N_valores = {10000, 50000, 100000, 250000, 500000, 750000, 1000000};

        System.out.println("N\tTiempo Inserción (ms)\tTiempo Extracción (ms)");

        Random rand = new Random();

        for (int N : N_valores) {
            // 1. Preparación: Generar N pacientes
            List<Paciente> pacientes = new ArrayList<>();
            for (int i = 0; i < N; i++) {
                // El tiempo de llegada y la categoría deben ser aleatorios
                pacientes.add(generarPacienteAleatorio(i, i, rand));
            }

            ColaPrioridadPacientes cola = new ColaPrioridadPacientes();

            // 2. Medición: Tiempo de Inserción de N pacientes
            long inicioInsercion = System.nanoTime();
            for (Paciente p : pacientes) {
                cola.insertar(p);
            }
            long finInsercion = System.nanoTime();
            double tiempoInsercionMs = (finInsercion - inicioInsercion) / 1e6;

            // 2. Medición: Tiempo de Extracción de N pacientes (hasta que esté vacía)
            long inicioExtraccion = System.nanoTime();
            while (!cola.estavacia()) {
                cola.extraerMin();
            }
            long finExtraccion = System.nanoTime();
            double tiempoExtraccionMs = (finExtraccion - inicioExtraccion) / 1e6;

            System.out.printf("%d\t%.2f\t\t\t%.2f\n", N, tiempoInsercionMs, tiempoExtraccionMs);
        }
    }

    //            EXPERIMENTO 2: Análisis de Tablas de Hash (Direccionamiento vs. Encadenamiento)//

    public static void experimento2() {
        System.out.println("\n---  EXPERIMENTO 2: Análisis de Tablas de Hash ---");
        final int M = M_HASH_CAPACIDAD; // 10007
        HashPacientesEncadenado hashEncadenado = new HashPacientesEncadenado(M);
        HashPacientesSondeoLineal hashSondeo = new HashPacientesSondeoLineal(M);

        // Rango de N y paso incremental para medir el Factor de Carga
        int N_inicial = 1000;
        int N_final = 9000;
        int N_paso = 1000;

        // Lista para guardar todos los IDs generados y buscarlos en cada paso.
        List<String> todosLosIDs = new ArrayList<>();
        Random random = new Random(SEED_SIMULACION);
        int pacienteIndex = 0;

        System.out.println("N\t\tLF (N/M)\tT_Ins_Enc(ms)\tT_Bus_Enc(ms)\tT_Ins_Son(ms)\tT_Bus_Son(ms)");

        // El bucle realiza el experimento en pasos (1k, 2k, 3k, ..., 9k)
        for (int N_actual = N_inicial; N_actual <= N_final; N_actual += N_paso) {

            // Determina cuántos pacientes generar en este paso (1000, excepto si es la primera vez)
            int pacientesAGenerar = (N_actual == N_inicial) ? N_inicial : N_paso;

            // --- 1. Generación de la nueva tanda de pacientes ---
            List<Paciente> nuevosPacientes = new ArrayList<>();
            for (int i = 0; i < pacientesAGenerar; i++) {
                Paciente p = generarPacienteAleatorio(pacienteIndex++, N_actual, random);
                nuevosPacientes.add(p);
                todosLosIDs.add(p.getId()); // Añadir ID al pool total
            }

            // --- 2. Medición de Inserción (solo de los nuevos 1000) ---

            long inicioInsEnc = System.nanoTime();
            for (Paciente p : nuevosPacientes) {
                hashEncadenado.ponerPaciente(p.getId(), p);
            }
            long finInsEnc = System.nanoTime();
            double tInsEnc = (finInsEnc - inicioInsEnc) / 1e6;

            long inicioInsSon = System.nanoTime();
            for (Paciente p : nuevosPacientes) {
                hashSondeo.ponerPaciente(p.getId(), p);
            }
            long finInsSon = System.nanoTime();
            double tInsSon = (finInsSon - inicioInsSon) / 1e6;

            // --- 3. Medición de Búsqueda (1000 IDs de todo el pool) ---

            List<String> idsABuscar = new ArrayList<>();
            int k = 1000; // Buscar 1000 IDs aleatorios del total insertado (todosLosIDs)
            for (int i = 0; i < k; i++) {
                int index = random.nextInt(todosLosIDs.size());
                idsABuscar.add(todosLosIDs.get(index));
            }

            // Encadenamiento: Búsqueda
            long inicioBusEnc = System.nanoTime();
            for (String id : idsABuscar) {
                hashEncadenado.obtenerPaciente(id);
            }
            long finBusEnc = System.nanoTime();
            double tBusEnc = (finBusEnc - inicioBusEnc) / 1e6;

            // Sondeo Lineal: Búsqueda
            long inicioBusSon = System.nanoTime();
            for (String id : idsABuscar) {
                hashSondeo.obtenerPaciente(id);
            }
            long finBusSon = System.nanoTime();
            double tBusSon = (finBusSon - inicioBusSon) / 1e6;

            // Cálculo del Factor de Carga (LF)
            double loadFactor = (double) todosLosIDs.size() / M;

            // 4. Registro de resultados (usando todosLosIDs.size() para N)
            System.out.printf("%d\t\t%.4f\t\t%.2f\t\t%.2f\t\t%.2f\t\t%.2f\n",
                    todosLosIDs.size(), loadFactor,
                    tInsEnc, tBusEnc,
                    tInsSon, tBusSon);
        }
    }


    //         EXPERIMENTO 3: Análisis de Búsqueda (Hash Table vs. BST) //

    // Genera un ID secuencial para el Peor Caso del BST
    private static String generarIDOrdenado(int indice) {
        return String.format("ORD-%07d", indice);
    }

    public static void experimento3() {
        System.out.println("\n---  EXPERIMENTO 3: Análisis de Búsqueda (Hash vs. BST) ---");
        // Valores de N a medir (10k, 50k, 100k, 500k, 1M)
        int[] N_valores = {10000, 50000, 100000, 500000, 1000000};

        System.out.println("N\tT_Bus_Hash(ms)\tT_Bus_BST_Prom(ms)\tT_Bus_BST_Peor(ms)");

        Random random = new Random(SEED_SIMULACION);
        int K_BUSQUEDAS = 1000; // Número de búsquedas a realizar en cada N

        for (int N : N_valores) {

            // Caso Promedio (IDs aleatorios para Hash y BST Promedio)
            HashPacientesEncadenado hash = new HashPacientesEncadenado(M_HASH_CAPACIDAD);
            ArbolPacientes bstPromedio = new ArbolPacientes();
            List<String> idsAleatorios = new ArrayList<>();

            // Caso Peor (IDs ordenados para BST Peor Caso)
            ArbolPacientes bstPeorCaso = new ArbolPacientes();

            for (int i = 0; i < N; i++) {
                // Generar paciente con ID aleatorio
                Paciente p_random = generarPacienteAleatorio(i, i, random);
                hash.ponerPaciente(p_random.getId(), p_random);
                bstPromedio.insertar(p_random);
                idsAleatorios.add(p_random.getId());

                // Generar paciente con ID ORDENADO para BST Peor Caso
                Paciente p_ordenado = new Paciente(generarIDOrdenado(i), "P_Ord" + i, 1, i);
                bstPeorCaso.insertar(p_ordenado);
            }

            // Lista de IDs a buscar (muestra de K_BUSQUEDAS IDs aleatorios)
            List<String> idsABuscar = new ArrayList<>();
            List<String> idsPeorCaso = new ArrayList<>();

            // Llenar las listas de búsqueda
            for (int i = 0; i < K_BUSQUEDAS; i++) {
                // IDs aleatorios para probar Hash y BST Promedio
                int index = random.nextInt(N);
                idsABuscar.add(idsAleatorios.get(index));

                // IDs ordenados para probar BST Peor Caso (buscamos un ID existente al azar)
                idsPeorCaso.add(generarIDOrdenado(index));
            }

            // Medición de Búsqueda ---

            // A. Hash Table (Encadenado)
            long inicioHash = System.nanoTime();
            for (String id : idsABuscar) {
                hash.obtenerPaciente(id);
            }
            long finHash = System.nanoTime();
            double tHash = (finHash - inicioHash) / 1e6;

            // B. BST Caso Promedio (IDs insertados aleatoriamente)
            long inicioBSTProm = System.nanoTime();
            for (String id : idsABuscar) {
                bstPromedio.buscar(id);
            }
            long finBSTProm = System.nanoTime();
            double tBSTProm = (finBSTProm - inicioBSTProm) / 1e6;

            // C. BST Peor Caso (IDs insertados ordenadamente)
            long inicioBSTPeor = System.nanoTime();
            for (String id : idsPeorCaso) { // Usamos los IDs ordenados para la búsqueda
                bstPeorCaso.buscar(id);
            }
            long finBSTPeor = System.nanoTime();
            double tBSTPeor = (finBSTPeor - inicioBSTPeor) / 1e6;

            // 3. Registro de resultados
            System.out.printf("%d\t%.2f\t\t\t%.2f\t\t\t%.2f\n",
                    N, tHash, tBSTProm, tBSTPeor);
        }
    }

    //      EXPERIMENTO 4: Simulación de un día del Hospital //


    public static void experimento4() {
        System.out.println("\n---  EXPERIMENTO 4: Simulación de un día del Hospital ---");

        // Escenario 1: Flujo Normal (1 llegada cada 10 min vs. 1 atención cada 15 min)
        simularEscenario(10, 15, 1);

        // Escenario 2: Alta Sobrecarga (1 llegada cada 8 min vs. 1 atención cada 15 min)
        simularEscenario(8, 15, 2);


    }

    // Ejecuta la simulación para un escenario dado//
    private static void simularEscenario(int llegadaFrecuencia, int atencionFrecuencia, int numEscenario) {
        System.out.println("\n--- SIMULACIÓN: Escenario " + numEscenario + " (Llegada: 1 cada " + llegadaFrecuencia + " min) ---");

        // 1. Preparación: Usar HashEncadenado y seed 42
        Hospital hospital = new Hospital(new HashPacientesEncadenado(M_HASH_CAPACIDAD));
        Random random = new Random(SEED_SIMULACION);

        //  Para almacenar resultados
        Map<Integer, Long> tiempoEsperaTotalPorCategoria = new HashMap<>();
        Map<Integer, Integer> atendidosPorCategoria = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            tiempoEsperaTotalPorCategoria.put(i, 0L);
            atendidosPorCategoria.put(i, 0);
        }

        int pacienteIndex = 0;
        int atendidosTotal = 0;

        // 1. Lógica de la Simulación (Reloj t=0 a t=1440)
        for (int t = 0; t <= TIEMPO_MAXIMO_SIMULACION; t++) {

            // Llegadas: Crea un nuevo paciente
            if (t % llegadaFrecuencia == 0) {
                Paciente p = generarPacienteAleatorio(pacienteIndex++, t, random);
                hospital.registrarPaciente(p);
            }

            // Atenciones: Atiende a 1 paciente
            if (t % atencionFrecuencia == 0) {
                Paciente pAtendido = hospital.atenderSiguiente();

                if (pAtendido != null) {
                    atendidosTotal++;

                    // Medición: Tiempo de espera = t - tiempoLlegada }
                    long espera = t - pAtendido.getTiempoLlegada();
                    int cat = pAtendido.getCategoria();

                    // Almacenar datos por categoría
                    tiempoEsperaTotalPorCategoria.put(cat, tiempoEsperaTotalPorCategoria.get(cat) + espera);
                    atendidosPorCategoria.put(cat, atendidosPorCategoria.get(cat) + 1);
                }
            }
        }

        // --- RESULTADOS FINALES ---

        // Pacientes en espera al final (t=1440) //
        int sinAtenderTotal = hospital.getColaAtencion().getTamano();

        System.out.println("\n--- RESULTADOS ESCENARIO " + numEscenario );
        System.out.println("Total de pacientes atendidos: " + atendidosTotal );
        System.out.println("Total de pacientes que quedaron en espera (t=1440): " + sinAtenderTotal );

        System.out.println("\nCategoría\tAtendidos\tTiempo Espera Promedio (min) ");
        for (int i = 1; i <= 5; i++) {
            int count = atendidosPorCategoria.get(i);
            long totalEspera = tiempoEsperaTotalPorCategoria.get(i);
            double promedio = count > 0 ? (double) totalEspera / count : 0.0;

            System.out.printf("C%d\t\t%d\t\t%.2f\n", i, count, promedio);
        }
    }

    // Método BONUS para implementar el aumento de prioridad //
    private static void simularEscenarioConBonus(int llegadaFrecuencia, int atencionFrecuencia) {
        System.out.println("\n--- 3.5. BONUS: Implementar lógica de aumento de prioridad ---");

    }
}
