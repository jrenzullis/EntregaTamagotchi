package cuatrovientos.dam2.psp.hilos.Tamagochi;

import java.util.*;

public class Cuidador {

    // Scanner unico para leer del usuario en toda la aplicacion
    private static Scanner sc = new Scanner(System.in);
    // Lista de todos los tamagotchis creados
    private static List<Tamagochi> tamagotchis = new ArrayList<>();

    public static void main(String[] args) {

        // Mensaje de bienvenida
        System.out.println("Bienvenido al cuidador de Tamagotchis");
        System.out.print("Cuantos Tamagotchis quieres crear? ");
        int cantidad = leerEntero(); // leemos un entero para saber cuantas mascotas crear

        // Bucle para crear cada Tamagochi
        for (int i = 1; i <= cantidad; i++) {
            System.out.print("Nombre del Tamagochi #" + i + ": ");
            String nombre = sc.nextLine(); // leemos el nombre del usuario
            Tamagotchis t = new Tamagotchis(nombre); // creamos el objeto Tamagochi
            tamagotchis.add(t); // agregamos a la lista
            new Thread(t).start(); // iniciamos su hilo para que empiece a vivir
        }

        System.out.println("\nSe han creado todos los Tamagotchis y han empezado a vivir.");
        mostrarMenu(); // llamamos al menu principal
    }

    // Metodo que muestra el menu principal y espera acciones del usuario
    private static void mostrarMenu() {
        boolean salir = false; // control del bucle

        while (!salir) {
            // Mostramos el menu
            System.out.println("\n-------------------------------");
            System.out.println("MENU DEL CUIDADOR");
            System.out.println("1. Ver estado de todos los Tamagotchis");
            System.out.println("2. Alimentar a un Tamagochi");
            System.out.println("3. Limpiar a un Tamagochi");
            System.out.println("4. Jugar con un Tamagochi");
            System.out.println("5. Matar a un Tamagochi");
            System.out.println("6. Salir del programa");
            System.out.println("-------------------------------");
            System.out.print("Elige una opcion: ");

            int opcion = leerEntero(); // leemos la opcion del usuario

            // Ejecutamos la accion correspondiente segun la opcion elegida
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
                    System.out.println("Cerrando el cuidador... Adios!");
                    break;
                default:
                    System.out.println("Opcion no valida. Intenta de nuevo.");
                    break;
            }
        }

        sc.close(); // cerramos el scanner al salir
    }

    // Metodo para mostrar el estado de todos los Tamagotchis
    private static void verEstados() {
        System.out.println("\nEstado de todos los Tamagotchis:");
        for (Tamagochi t : tamagotchis) {
            System.out.printf("- %s | Estado: %s | Suciedad: %d | Vivo: %b%n",
                    t.getNombre(), t.getEstado(), t.getSuciedad(), t.isVivo());
        }
    }

    // Metodo para ejecutar la accion seleccionada sobre un Tamagochi
    private static void ejecutarAccion(String accion) {
        Tamagochi t = seleccionarTamagochi(); // primero seleccionamos el Tamagochi
        if (t == null) return; // si no existe, salimos

        if (!t.isVivo()) { // si esta muerto, mostramos mensaje
            System.out.println("Ese Tamagochi ya esta muerto...");
            return;
        }

        try {
            switch (accion) {
                case "comer":
                    System.out.println("Alimentando a " + t.getNombre() + "...");
                    t.comer();
                    break;
                case "limpiar":
                    System.out.println("Limpiando a " + t.getNombre() + "...");
                    t.limpiar();
                    break;
                case "jugar":
                    System.out.println("Jugando con " + t.getNombre() + "...");
                    t.jugar();
                    break;
                case "matar":
                    t.matar();
                    break;
            }
        } catch (Exception e) {
            System.out.println("Error al realizar la accion: " + e.getMessage());
        }
    }

    // Metodo para seleccionar un Tamagochi de la lista
    private static Tamagochi seleccionarTamagochi() {
        System.out.println("\nElige el Tamagochi:");
        for (int i = 0; i < tamagotchis.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, tamagotchis.get(i).getNombre());
        }
        System.out.print("Numero: ");
        int index = leerEntero() - 1; // ajustamos a indice 0-based

        if (index < 0 || index >= tamagotchis.size()) { // validamos
            System.out.println("Opcion invalida.");
            return null;
        }
        return tamagotchis.get(index);
    }

    // Metodo seguro para leer un numero entero
    private static int leerEntero() {
        while (true) {
            try {
                int valor = sc.nextInt();
                sc.nextLine(); // limpiar buffer
                return valor;
            } catch (InputMismatchException e) {
                System.out.print("Introduce un numero valido: ");
                sc.nextLine(); // limpiar entrada invalida
            }
        }
    }
}
