package cuatrovientos.dam2.psp.hilos.Tamagochi;

import java.util.*;

public class Cuidador {

    private static Scanner sc = new Scanner(System.in); // Scanner único para todos
    private static List<Tamagochi> tamagotchis = new ArrayList<>();

    public static void main(String[] args) {

        System.out.println("Bienvenido al Cuidador de Tamagotchis");
        System.out.print("¿Cuántos Tamagotchis quieres crear? ");
        int cantidad = leerEntero();

        for (int i = 1; i <= cantidad; i++) {
            System.out.print("Nombre del Tamagochi #" + i + ": ");
            String nombre = sc.nextLine();
            Tamagochi t = new Tamagochi(nombre);
            tamagotchis.add(t);
            new Thread(t).start();
        }

        System.out.println("\n✅ Tamagotchis creados y lanzados al mundo.");
        mostrarMenu();
    }

    private static void mostrarMenu() {
        boolean salir = false;

        while (!salir) {
            System.out.println("\n-------------------------------");
            System.out.println("🐾 MENÚ DEL CUIDADOR");
            System.out.println("1. Ver estado de todos los Tamagotchis");
            System.out.println("2. Alimentar a un Tamagochi");
            System.out.println("3. Limpiar a un Tamagochi");
            System.out.println("4. Jugar con un Tamagochi");
            System.out.println("5. Matar a un Tamagochi");
            System.out.println("6. Salir del programa");
            System.out.println("-------------------------------");
            System.out.print("Elige una opción: ");

            int opcion = leerEntero();

            switch (opcion) {
                case 1:
                    verEstados();
                    break;
                case 2:
                    ejecutarAccion("comer");
                    break;
                case 3:
                    ejecutarAccion("limpiar");
                    break;
                case 4:
                    ejecutarAccion("jugar");
                    break;
                case 5:
                    ejecutarAccion("matar");
                    break;
                case 6:
                    salir = true;
                    System.out.println("👋 Cerrando el cuidador... Adiós!");
                    break;
                default:
                    System.out.println("❌ Opción no válida. Intenta de nuevo.");
                    break;
            }
        }

        sc.close();
    }

    private static void verEstados() {
        System.out.println("\n📋 Estado de todos los Tamagotchis:");
        for (Tamagochi t : tamagotchis) {
            System.out.printf("- %s | Estado: %s | Suciedad: %d | Vivo: %b%n",
                    t.getNombre(), t.getEstado(), t.getSuciedad(), t.isVivo());
        }
    }

    private static void ejecutarAccion(String accion) {
        Tamagochi t = seleccionarTamagochi();
        if (t == null) return;

        if (!t.isVivo()) {
            System.out.println("💀 Ese Tamagochi ya está muerto...");
            return;
        }

        try {
            switch (accion) {
                case "comer":
                    System.out.println("🍎 Alimentando a " + t.getNombre() + "...");
                    t.comer();
                    break;
                case "limpiar":
                    System.out.println("🛁 Limpiando a " + t.getNombre() + "...");
                    t.limpiar();
                    break;
                case "jugar":
                    System.out.println("🎲 Jugando con " + t.getNombre() + "...");
                    t.jugar();
                    break;
                case "matar":
                    t.matar();
                    break;
            }
        } catch (Exception e) {
            System.out.println("Error al realizar la acción: " + e.getMessage());
        }
    }

    private static Tamagochi seleccionarTamagochi() {
        System.out.println("\nElige el Tamagochi:");
        for (int i = 0; i < tamagotchis.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, tamagotchis.get(i).getNombre());
        }
        System.out.print("Número: ");
        int index = leerEntero() - 1;

        if (index < 0 || index >= tamagotchis.size()) {
            System.out.println("Opción inválida.");
            return null;
        }
        return tamagotchis.get(index);
    }

    private static int leerEntero() {
        while (true) {
            try {
                int valor = sc.nextInt();
                sc.nextLine(); // limpiar buffer
                return valor;
            } catch (InputMismatchException e) {
                System.out.print("Introduce un número válido: ");
                sc.nextLine(); // limpiar entrada inválida
            }
        }
    }
}
