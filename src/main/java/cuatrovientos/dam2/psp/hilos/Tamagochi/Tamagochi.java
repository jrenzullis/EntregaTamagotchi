package cuatrovientos.dam2.psp.hilos.Tamagochi;

import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;

public class Tamagochi implements Runnable {

    public enum Estado { NADA, COMIENDO, JUGANDO, LIMPIANDO, MUERTO }

    private String nombre;
    private Estado estado;
    private boolean vivo;
    private int suciedad;
    private final Random random = new Random();
    private long inicioVida;
    private static final int TIEMPO_VIDA = 5 * 60 * 1000; // 5 minutos
    private CountDownLatch latch;
    private Scanner sc = new Scanner(System.in);

    public Tamagochi(String nombre) {
        this.nombre = nombre;
        this.estado = Estado.NADA;
        this.vivo = true;
        this.suciedad = 0;
    }

    @Override
    public void run() {
        inicioVida = System.currentTimeMillis();
        long ultimoEnsuciamiento = System.currentTimeMillis();

        System.out.println(nombre + " ha nacido 🐣");

        while (vivo) {
            try {
                Thread.sleep(1000);

                // Comprobar tiempo de vida
                if (System.currentTimeMillis() - inicioVida >= TIEMPO_VIDA) {
                    System.out.println(nombre + " ha vivido 5 minutos y muere 💀");
                    morir();
                    break;
                }

                // Incrementar suciedad cada 20 segundos
                if (System.currentTimeMillis() - ultimoEnsuciamiento >= 20000) {
                    suciedad++;
                    ultimoEnsuciamiento = System.currentTimeMillis();

                    if (suciedad == 5)
                        System.out.println(nombre + ": Estoy empezando a estar sucio 😕");

                    if (suciedad >= 10) {
                        System.out.println(nombre + ": Estoy demasiado sucio y muero 💀");
                        morir();
                        break;
                    }
                }

                // Ejecutar acciones según el estado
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
                        // Ocioso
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
    // Acciones
    // -----------------------------

    private void accionComer() throws InterruptedException {
        System.out.println(nombre + " está comiendo 🍎");
        Thread.sleep(1000 + random.nextInt(4000));
        System.out.println(nombre + " ha terminado de comer 😋");
        estado = Estado.NADA;
        latch.countDown();
    }

    private void accionLimpiar() throws InterruptedException {
        System.out.println(nombre + " se está bañando 🛁");
        Thread.sleep(5000);
        suciedad = 0;
        System.out.println(nombre + " ha quedado limpio ✨");
        estado = Estado.NADA;
        latch.countDown();
    }

    private void accionJugar() throws InterruptedException {
        int a, b, respuesta;
        boolean jugando = true;

        while (jugando && vivo) {
            do {
                a = random.nextInt(10);
                b = random.nextInt(10);
            } while ((a + b) >= 10);

            System.out.print(nombre + ": ¿Cuánto es " + a + " + " + b + "? ");

            try {
                respuesta = Integer.parseInt(sc.nextLine());
                if (respuesta == (a + b)) {
                    System.out.println(nombre + ": ¡Correcto! 😄");
                    jugando = false;
                } else {
                    System.out.println(nombre + ": Incorrecto, intenta otra vez...");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor, introduce un número válido.");
            }
        }

        estado = Estado.NADA;
        latch.countDown();
    }

    // -----------------------------
    // Métodos del cuidador
    // -----------------------------

    public synchronized void comer() {
        if (estado == Estado.NADA && vivo) {
            latch = new CountDownLatch(1);
            estado = Estado.COMIENDO;
            try { latch.await(); } catch (InterruptedException e) { e.printStackTrace(); }
        } else {
            System.out.println(nombre + " está ocupado y no puede comer.");
        }
    }

    public synchronized void limpiar() {
        if (estado == Estado.NADA && vivo) {
            latch = new CountDownLatch(1);
            estado = Estado.LIMPIANDO;
            try { latch.await(); } catch (InterruptedException e) { e.printStackTrace(); }
        } else {
            System.out.println(nombre + " está ocupado y no puede bañarse.");
        }
    }

    public synchronized void jugar() {
        if (estado == Estado.NADA && vivo) {
            latch = new CountDownLatch(1);
            estado = Estado.JUGANDO;
            try { latch.await(); } catch (InterruptedException e) { e.printStackTrace(); }
        } else {
            System.out.println(nombre + " está ocupado y no puede jugar.");
        }
    }

    public synchronized void matar() {
        if (estado == Estado.NADA && vivo) {
            System.out.println(nombre + " ha sido destruido 💀");
            morir();
        } else if (vivo) {
            System.out.println(nombre + " está ocupado y no puede morir ahora...");
        }
    }

    private void morir() {
        vivo = false;
        estado = Estado.MUERTO;
    }

    // -----------------------------
    // Getters
    // -----------------------------
    public String getNombre() { return nombre; }
    public boolean isVivo() { return vivo; }
    public String getEstado() { return estado.name(); }
    public int getSuciedad() { return suciedad; }
}
