package es.mariaanasanz.psep.ut2.cargajuego;

/** Una tarea de carga con datos y resultados propios. No representa código real de GTA VI. */
public class CargaRecurso implements Runnable {
    private final String codigo;
    private final String nombre;
    private final long[] duracionesMs;
    private final String[] etapas = {"Lectura", "Descompresión", "Preparación"};
    private int progreso;
    private boolean completada;
    private long tiempoRealMs;

    public CargaRecurso(String codigo, String nombre, long lecturaMs,
                        long descompresionMs, long preparacionMs) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.duracionesMs = new long[] {lecturaMs, descompresionMs, preparacionMs};
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getProgreso() { return progreso; }
    public boolean isCompletada() { return completada; }
    public long getTiempoRealMs() { return tiempoRealMs; }

    public long getTiempoTeoricoMs() {
        // TODO 1: devolver la suma de las duraciones de las etapas.
        long n = 0;
        for (long duracionesM : duracionesMs) {
            n += duracionesM;
        }
        return n;
    }

    @Override
    public void run() {
        long inicio = System.nanoTime();
        progreso = 0;
        completada = false;
        registrar("INICIO");
        try {
            // TODO 2: recorrer etapas y duraciones con el mismo índice.
            // Simular cada etapa con sleep, actualizar progreso y registrar su fin.
            // Al acabar TODAS, marcar completada y registrar FIN.
            // Sustituir la pausa provisional que mantiene compilable la base.
            for (int i = 0; i < etapas.length; i++) {
                Thread.sleep(duracionesMs[i]);
                progreso = (i + 1) * 100 / etapas.length;
                registrar(etapas[i] + "( " + progreso + ") %");
            }
            completada = true;
            registrar("FIN");
        } catch (InterruptedException e) {
            // Tratamiento proporcionado: se estudiará más adelante.
            Thread.currentThread().interrupt();
            registrar("INTERRUMPIDA");
        } finally {
            tiempoRealMs = (System.nanoTime() - inicio) / 1_000_000L;
        }
    }

    /** Un único mensaje identifica hilo, recurso y avance local. */
    private void registrar(String mensaje) {
        System.out.printf("[%s] %s %s - %s%n",
                Thread.currentThread().getName(), codigo, nombre, mensaje);
    }
}
