package cuatrovientos.dam2.psp.hilos.Tamagochi;

import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;

public class Tamagochi implements Runnable {

    // Enumeracion de los posibles estados del Tamagochi
    public enum Estado { NADA, COMIENDO, JUGANDO, LIMPIANDO, MUERTO }

    private String nombre; // nombre del Tamagochi
    private Estado estado; // estado actual
    private boolean vivo;  // si esta vivo o no
    private int suciedad;  // nivel de suciedad
    private final Random random = new Random(); // generador de numeros aleatorios
    private long inicioVida; // tiempo en el que nacio
    private static final int TIEMPO_VIDA = 5 * 60 * 1000; // tiempo de vida en milisegundos (5 minutos)
    private CountDownLatch latch; // control de sincronizacion para acciones
    private Scanner sc = new Scanner(System.in); // scanner para leer del usuario

    public Tamagochi(String nombre) {
        this.nombre = nombre;
        this.estado = Estado.NADA; // empieza ocioso
        this.vivo = true;
        this.suciedad = 0;
    }

    @Override
    public void run() {
        inicioVida = System.currentTimeMillis(); // registramos el inicio de vida
        long ultimoEnsuciamiento = System.currentTimeMillis(); // control de ensuciamiento

        System.out.println(nombre + " ha nacido");

        while (vivo) {
            try {
                Thread.sleep(1000); // "pulso" de vida cada segundo

                // Comprobar si ha superado su tiempo de vida
                if (System.currentTimeMillis() - inicioVida >= TIEMPO_VIDA) {
                    System.out.println(nombre + " ha vivido 5 minutos y muere");
                    morir();
                    break;
                }

                // Incrementar suciedad cada 20 segundos
                if (System.currentTimeMillis() - ultimoEnsuciamiento >= 20000) {
                    suciedad++;
                    ultimoEnsuciamiento = System.currentTimeMillis();

                    if (suciedad == 5)
                        System.out.println(nombre + ": estoy empezando a estar sucio");

                    if (suciedad >= 10) {
                        System.out.println(nombre + ": estoy demasiado sucio y muero");
                        morir();
                        break;
                    }
                }

                // Ejecutar acciones segun el estado actual
                switch (estado) {
                    case COMIENDO:
                        accionComer();
                        break;
                    case LIMPIANDO:
                        accionLimpiar();
                        break;
                    case JUGANDO:
                        accionJugar();
                        break;
                    case NADA:
                        // ocioso, no hace nada
                        break;
                    case MUERTO:
                        vivo = false;
                        break;
                }

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    // -----------------------------
    // Acciones que realiza el Tamagochi
    // -----------------------------

    // Accion de comer
    private void accionComer() throws InterruptedException {
        System.out.println(nombre + " esta comiendo");
        Thread.sleep(1000 + random.nextInt(4000)); // tiempo aleatorio de comida
        System.out.println(nombre + " ha terminado de comer");
        estado = Estado.NADA; // vuelve a ocioso
        latch.countDown(); // liberamos al cuidador que estaba esperando
    }

    // Accion de limpiarse
    private void accionLimpiar() throws InterruptedException {
        System.out.println(nombre + " se esta limpiando");
        Thread.sleep(5000); // tiempo de limpieza
        suciedad = 0; // queda limpio
        System.out.println(nombre + " ha quedado limpio");
        estado = Estado.NADA; // vuelve a ocioso
        latch.countDown(); // liberamos al cuidador
    }

    // Accion de jugar
    private void accionJugar() throws InterruptedException {
        int a, b, respuesta;
        boolean jugando = true;

        while (jugando && vivo) {
            // generamos dos numeros aleatorios cuya suma sea menor que 10
            do {
                a = random.nextInt(10);
                b = random.nextInt(10);
            } while ((a + b) >= 10);

            System.out.print(nombre + ": cuanto es " + a + " + " + b + "? ");

            try {
                respuesta = Integer.parseInt(sc.nextLine());
                if (respuesta == (a + b)) {
                    System.out.println(nombre + ": correcto");
                    jugando = false; // termina el juego
                } else {
                    System.out.println(nombre + ": incorrecto, intenta otra vez");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor introduce un numero valido");
            }
        }

        estado = Estado.NADA; // vuelve a ocioso
        latch.countDown(); // liberamos al cuidador
    }

    // -----------------------------
    // Metodos que puede usar el cuidador
    // -----------------------------

    public synchronized void comer() {
        if (estado == Estado.NADA && vivo) {
            latch = new CountDownLatch(1); // inicializamos contador
            estado = Estado.COMIENDO; // cambiamos el estado
            try { latch.await(); } catch (InterruptedException e) { e.printStackTrace(); }
        } else {
            System.out.println(nombre + " esta ocupado y no puede comer");
        }
    }

    public synchronized void limpiar() {
        if (estado == Estado.NADA && vivo) {
            latch = new CountDownLatch(1);
            estado = Estado.LIMPIANDO;
            try { latch.await(); } catch (InterruptedException e) { e.printStackTrace(); }
        } else {
            System.out.println(nombre + " esta ocupado y no puede limpiarse");
        }
    }

    public synchronized void jugar() {
        if (estado == Estado.NADA && vivo) {
            latch = new CountDownLatch(1);
            estado = Estado.JUGANDO;
            try { latch.await(); } catch (InterruptedException e) { e.printStackTrace(); }
        } else {
            System.out.println(nombre + " esta ocupado y no puede jugar");
        }
    }

    public synchronized void matar() {
        if (estado == Estado.NADA && vivo) {
            System.out.println(nombre + " ha sido destruido");
            morir();
        } else if (vivo) {
            System.out.println(nombre + " esta ocupado y no puede morir ahora");
        }
    }

    // Metodo privado para morir
    private void morir() {
        vivo = false;
        estado = Estado.MUERTO;
    }

    // -----------------------------
    // Getters para que el cuidador pueda acceder
    // -----------------------------
    public String getNombre() { return nombre; }
    public boolean isVivo() { return vivo; }
    public String getEstado() { return estado.name(); }
    public int getSuciedad() { return suciedad; }
}
