package es.mariaanasanz.psep.ut2.cargajuego;

import java.util.Locale;

public class AppCargaJuego {
    public static void main(String[] args) throws InterruptedException {
        String modo = args.length == 0 ? "concurrente" : args[0];
        boolean informe = args.length == 2 && args[1].equals("--informe");
        if (args.length > 2 || (args.length == 2 && !informe)
                || (!modo.equals("secuencial") && !modo.equals("concurrente"))) {
            System.err.println("Uso: AppCargaJuego [secuencial|concurrente] [--informe]");
            return;
        }

        // Nueva ejecución, nuevos objetos: no reutilizamos resultados de otra carga.
        CargaRecurso[] recursos = crearRecursos();
        System.out.println("CARGA DE PARTIDA - " + modo);
        long inicio = System.nanoTime();
        if (modo.equals("secuencial")) {
            ejecutarSecuencial(recursos);
        } else {
            ejecutarConcurrente(recursos);
        }
        long tiempoTotalMs = (System.nanoTime() - inicio) / 1_000_000L;
        // TODO 5 (parte principal): mostrar CARGA FINALIZADA y el tiempo real en segundos.
        // El tiempo ya está medido en tiempoTotalMs. No imprimas aquí el informe ampliado.
        System.out.println("CARGA FINALIZADA");
        System.out.println("Tiempo real de carga: " + String.format("%.3f", tiempoTotalMs / 1000.0) + " s");

        // TODO 8 (ampliación): si informe es true, llamar a mostrarInforme(...).
        // Esta llamada es opcional y siempre va DESPUÉS de finalizar todas las cargas.
        if (informe){
            mostrarInforme(recursos, tiempoTotalMs);
        }

    }

    private static CargaRecurso[] crearRecursos() {
        return new CargaRecurso[] {
            new CargaRecurso("MAP", "Mapa de la ciudad", 1000, 1500, 500),
            new CargaRecurso("TEX", "Texturas", 1500, 2000, 500),
            new CargaRecurso("VEH", "Modelos de vehículos", 500, 1500, 500),
            new CargaRecurso("NPC", "Modelos de personajes", 1000, 1500, 1000),
            new CargaRecurso("AUD", "Audio y emisoras", 500, 1000, 500),
            new CargaRecurso("MIS", "Datos de misiones", 500, 1500, 500),
            new CargaRecurso("HUD", "Interfaz y minimapa", 500, 500, 500),
            new CargaRecurso("TRA", "Datos de tráfico", 1000, 1500, 500)
        };
    }

    private static void ejecutarSecuencial(CargaRecurso[] recursos) {
        // TODO 3: ejecutar los recursos de forma secuencial en main.
        // Recorrer el array sin crear nuevos hilos.
        for (int i = 0; i < recursos.length; i++) {
            recursos[i].run();
        }
    }

    private static void ejecutarConcurrente(CargaRecurso[] recursos) throws InterruptedException {
        Thread[] hilos = new Thread[recursos.length];
        // TODO 4: crear un Thread por recurso, llamado Carga- seguido de su código.
        // Guardarlos en hilos y mostrarEstados("ANTES", hilos).
        // Arrancar todos los hilos en un recorrido.
        // Esperar a todos en otro recorrido y mostrarEstados("DESPUÉS", hilos).
        // El método debe regresar cuando TODOS hayan terminado.
        for (int i = 0; i < hilos.length; i++) {
            hilos[i] = new Thread(recursos[i], "Carga-" + recursos[i].getCodigo());
        }
        mostrarEstados("ANTES", hilos);

        for (Thread hilo : hilos) {
            hilo.start();
        }

        for (Thread hilo : hilos) {
            hilo.join();
        }
        mostrarEstados("DESPUES", hilos);
    }

    /** Se proporciona. Consultar un estado no equivale a esperar. */
    private static void mostrarEstados(String momento, Thread[] hilos) {
        for (Thread hilo : hilos) {
            System.out.printf("%s: %s = %s%n", momento, hilo.getName(), hilo.getState());
        }
    }

    /** Ampliación. No es necesario completar este método para la parte de 7 puntos. */
    private static void mostrarInforme(CargaRecurso[] recursos, long tiempoTotalMs) {
        // TODO 7: imprimir filas, contar recursos completados y calcular suma y máximo.
        // Mostrar los tiempos y PARTIDA LISTA o CARGA INCOMPLETA según los resultados.
        int completadas = 0;
        long tiempoSecuencial = 0;
        long tiempoConcurrente = 0;
        System.out.println("--- INFORME FINAL ---");
        for (int i = 0; i < recursos.length; i++) {
            imprimirFila(recursos[i]);
            if (recursos[i].isCompletada()){
                completadas++;
            }
            long teorico = recursos[i].getTiempoTeoricoMs();
            tiempoSecuencial += teorico;
            tiempoConcurrente = Math.max(tiempoConcurrente, teorico);
        }
        System.out.println("-------------------------------------");
        System.out.println("--             INFORME             --");
        System.out.println("-------------------------------------");
        System.out.println("-- Recursos listos: " + completadas + "/" + recursos.length + "            --");
        System.out.println("-- Tiempo secuencial: " + String.format("%.3f", tiempoSecuencial / 1000.0) + " s     --");
        System.out.println("-- Tiempo concurrente: " + String.format("%.3f", tiempoConcurrente / 1000.0) + " s     --");
        System.out.println("-- Tiempo real de carga: " + String.format("%.3f", tiempoTotalMs / 1000.0) + " s   --");
        System.out.println("-------------------------------------");

        if (completadas == recursos.length){
            System.out.println("PARTIDA CARGADA");
        } else {
            System.out.println("CARGA FALLIDA");
        }
    }

    /** Ampliación. Consulta getters; no modifica ni vuelve a ejecutar la tarea. */
    private static void imprimirFila(CargaRecurso recurso) {
        // TODO 6: mostrar código, nombre, porcentaje, estado y tiempos teórico y real.
        String estado;
        if (recurso.isCompletada()){
            estado = "OK";
        } else {
            estado = "PENDIENTE";
        }
        System.out.println(
                recurso.getCodigo() + " | "
                + recurso.getNombre() + " | "
                + recurso.getProgreso() + "% | "
                + estado + " @ teorico "
                + String.format("%.3f", recurso.getTiempoTeoricoMs() / 1000.0) + " s | real "
                + String.format("%.3f", recurso.getTiempoRealMs() / 1000.0) + " s"
        );
    }
}
