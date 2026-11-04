package farmville;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * Clase principal del simulador FarmVille.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Método principal del programa.
     *
     * @param args argumentos de ejecución
     */
    public static void main(String[] args) {

        limpiarConsola();
        mostrarTitulo();

        Jugador jugador = iniciarPartida();

        int opcion;

        do {
            limpiarConsola();
            mostrarMenu(jugador);

            opcion = leerEntero("Seleccione una opción: ");

            /*
             * Borra el menú principal inmediatamente
             * después de seleccionar una opción.
             */
            limpiarConsola();

            switch (opcion) {
                case 1:
                    mostrarEstadoGranja(jugador);
                    break;

                case 2:
                    comprarParcela(jugador);
                    break;

                case 3:
                    sembrarCultivo(jugador);
                    break;

                case 4:
                    cosecharCultivo(jugador);
                    break;

                case 5:
                    comprarAnimal(jugador);
                    break;

                case 6:
                    alimentarAnimal(jugador);
                    break;

                case 7:
                    recolectarProducto(jugador);
                    break;

                case 8:
                    mostrarSaldo(jugador);
                    break;

                case 9:
                    simularAvanceTiempo(jugador);
                    break;

                case 10:
                    guardarPartida(jugador);

                    System.out.println();
                    System.out.println("Gracias por jugar.");
                    System.out.println(
                            "Saliendo de FARMVILLE - CONSOLA..."
                    );
                    break;

                default:
                    System.out.println("OPCIÓN INVÁLIDA");
                    System.out.println("==============================");
                    System.out.println(
                            "Debe seleccionar una opción del 1 al 10."
                    );
            }

            if (opcion != 10) {
                pausar();
            }

        } while (opcion != 10);

        scanner.close();
    }

    /**
     * Muestra el título del programa.
     */
    private static void mostrarTitulo() {

        System.out.println("====================================");
        System.out.println("        FARMVILLE - CONSOLA");
        System.out.println("====================================");
    }

    /**
     * Muestra el título de una sección.
     *
     * @param titulo nombre de la sección
     */
    private static void mostrarTituloSeccion(
            String titulo) {

        System.out.println("====================================");
        System.out.println("        " + titulo);
        System.out.println("====================================");
    }

    /**
     * Inicia una partida nueva o carga una guardada.
     *
     * @return jugador de la partida
     */
    private static Jugador iniciarPartida() {

        if (Persistencia.existePartida()) {

            System.out.println();
            System.out.print(
                    "Se encontró una partida guardada. "
                            + "¿Desea cargarla? (S/N): "
            );

            String respuesta =
                    scanner.nextLine().trim();

            limpiarConsola();

            if (respuesta.equalsIgnoreCase("S")) {

                try {
                    Jugador jugador =
                            Persistencia.cargar();

                    if (jugador != null) {

                        System.out.println(
                                "PARTIDA CARGADA"
                        );
                        System.out.println(
                                "=============================="
                        );
                        System.out.println(
                                "La partida fue cargada correctamente."
                        );

                        pausar();

                        return jugador;
                    }

                } catch (IOException
                         | IllegalArgumentException e) {

                    System.out.println(
                            "ERROR AL CARGAR"
                    );
                    System.out.println(
                            "=============================="
                    );
                    System.out.println(
                            "No fue posible cargar la partida."
                    );
                    System.out.println(
                            "Motivo: " + e.getMessage()
                    );

                    pausar();
                    limpiarConsola();
                }
            }
        }

        String nombreJugador =
                leerNombreJugador();

        limpiarConsola();

        return new Jugador(nombreJugador);
    }

    /**
     * Guarda la partida.
     *
     * @param jugador jugador actual
     */
    private static void guardarPartida(
            Jugador jugador) {

        try {
            Persistencia.guardar(jugador);

            System.out.println(
                    "Partida guardada correctamente."
            );

        } catch (IOException e) {

            System.out.println(
                    "No fue posible guardar la partida."
            );
            System.out.println(
                    "Motivo: " + e.getMessage()
            );
        }
    }

    /**
     * Solicita el nombre del jugador.
     *
     * @return nombre válido
     */
    private static String leerNombreJugador() {

        String nombre;

        do {
            mostrarTitulo();

            System.out.print(
                    "Ingrese el nombre del jugador: "
            );

            nombre =
                    scanner.nextLine().trim();

            if (nombre.isEmpty()) {

                limpiarConsola();

                System.out.println(
                        "ERROR"
                );
                System.out.println(
                        "=============================="
                );
                System.out.println(
                        "El nombre no puede estar vacío."
                );

                pausar();
                limpiarConsola();
            }

        } while (nombre.isEmpty());

        return nombre;
    }

    /**
     * Muestra el menú principal.
     *
     * @param jugador jugador actual
     */
    private static void mostrarMenu(
            Jugador jugador) {

        System.out.println("====================================");
        System.out.println("        FARMVILLE - CONSOLA");
        System.out.println("====================================");
        System.out.println(
                "Jugador: " + jugador.getNombre()
        );
        System.out.println(
                "Monedas: " + jugador.verSaldo()
        );
        System.out.println("------------------------------------");
        System.out.println("1. Ver estado de la granja");
        System.out.println("2. Comprar parcela");
        System.out.println("3. Sembrar cultivo");
        System.out.println("4. Cosechar cultivo");
        System.out.println("5. Comprar animal");
        System.out.println("6. Alimentar animal");
        System.out.println("7. Recolectar productos");
        System.out.println("8. Ver saldo");
        System.out.println("9. Simular avance de tiempo");
        System.out.println("10. Salir");
        System.out.println("====================================");
    }

    /**
     * Muestra el estado de la granja.
     *
     * @param jugador jugador actual
     */
    private static void mostrarEstadoGranja(
            Jugador jugador) {

        mostrarTituloSeccion(
                "ESTADO DE LA GRANJA"
        );

        System.out.println();
        System.out.println("PARCELAS");

        for (Parcela parcela
                : jugador.getGranja()
                .getParcelas()) {

            if (parcela.estaVacia()) {

                System.out.println(
                        parcela.getNumero()
                                + ". Vacía"
                );

            } else {

                Cultivo cultivo =
                        parcela.getCultivo();

                String estado;

                if (cultivo.estaListo()) {
                    estado =
                            "Listo para cosechar";
                } else {
                    estado =
                            "En crecimiento";
                }

                System.out.println(
                        parcela.getNumero()
                                + ". "
                                + cultivo.getNombre()
                                + " - "
                                + estado
                );
            }
        }

        System.out.println();
        System.out.println("ANIMALES");

        List<Animal> animales =
                jugador.getGranja()
                        .getAnimales();

        if (animales.isEmpty()) {

            System.out.println(
                    "No hay animales en la granja."
            );

        } else {

            for (int i = 0;
                 i < animales.size();
                 i++) {

                Animal animal =
                        animales.get(i);

                String estado;

                if (animal.estaAlimentado()) {
                    estado = "Alimentado";
                } else {
                    estado = "Sin alimentar";
                }

                System.out.println(
                        (i + 1)
                                + ". "
                                + animal.getNombre()
                                + " - "
                                + estado
                );
            }
        }
    }

    /**
     * Compra una parcela.
     *
     * @param jugador jugador actual
     */
    private static void comprarParcela(
            Jugador jugador) {

        mostrarTituloSeccion(
                "COMPRAR PARCELA"
        );

        System.out.println();
        System.out.println(
                "Costo de la parcela: 20 monedas."
        );
        System.out.println(
                "Saldo disponible: "
                        + jugador.verSaldo()
                        + " monedas."
        );

        boolean comprada =
                jugador.comprarParcela();

        System.out.println();

        if (comprada) {

            int numero =
                    jugador.getGranja()
                            .getParcelas().size();

            System.out.println(
                    "Parcela número "
                            + numero
                            + " comprada correctamente."
            );

            System.out.println(
                    "Saldo restante: "
                            + jugador.verSaldo()
                            + " monedas."
            );

        } else {

            System.out.println(
                    "Error: saldo insuficiente."
            );
        }
    }

    /**
     * Permite sembrar un cultivo.
     *
     * @param jugador jugador actual
     */
    private static void sembrarCultivo(
            Jugador jugador) {

        mostrarTituloSeccion(
                "SELECCIONAR PARCELA"
        );

        mostrarParcelas(jugador);

        int numeroParcela =
                leerEntero(
                        "Seleccione el número de la parcela: "
                );

        /*
         * Borra la lista de parcelas después
         * de seleccionar una.
         */
        limpiarConsola();

        Parcela parcela =
                buscarParcela(
                        jugador,
                        numeroParcela
                );

        if (parcela == null) {

            mostrarTituloSeccion(
                    "ERROR"
            );

            System.out.println();
            System.out.println(
                    "La parcela seleccionada no existe."
            );

            return;
        }

        if (!parcela.estaVacia()) {

            mostrarTituloSeccion(
                    "ERROR"
            );

            System.out.println();
            System.out.println(
                    "La parcela ya tiene un cultivo sembrado."
            );

            return;
        }

        Cultivo cultivo =
                seleccionarCultivo();

        if (cultivo == null) {
            return;
        }

        boolean saldoSuficiente =
                jugador.descontarMonedas(
                        cultivo.getCosto()
                );

        mostrarTituloSeccion(
                "RESULTADO DE LA SIEMBRA"
        );

        System.out.println();

        if (!saldoSuficiente) {

            System.out.println(
                    "Error: saldo insuficiente."
            );
            System.out.println(
                    "Cultivo: "
                            + cultivo.getNombre()
            );
            System.out.println(
                    "Costo: "
                            + cultivo.getCosto()
                            + " monedas."
            );
            System.out.println(
                    "Saldo disponible: "
                            + jugador.verSaldo()
                            + " monedas."
            );

            return;
        }

        boolean sembrado =
                parcela.sembrar(cultivo);

        if (sembrado) {

            System.out.println(
                    cultivo.getNombre()
                            + " sembrado correctamente."
            );
            System.out.println(
                    "Parcela: "
                            + parcela.getNumero()
            );
            System.out.println(
                    "Saldo restante: "
                            + jugador.verSaldo()
                            + " monedas."
            );

        } else {

            jugador.agregarMonedas(
                    cultivo.getCosto()
            );

            System.out.println(
                    "No fue posible sembrar el cultivo."
            );
        }
    }

    /**
     * Permite seleccionar un cultivo.
     *
     * @return cultivo seleccionado
     */
    private static Cultivo seleccionarCultivo() {

        mostrarTituloSeccion(
                "SELECCIONAR CULTIVO"
        );

        System.out.println();
        System.out.println(
                "1. Trigo - Costo: 5 - Ganancia: 15"
        );
        System.out.println(
                "2. Maíz - Costo: 8 - Ganancia: 20"
        );
        System.out.println(
                "3. Papa - Costo: 10 - Ganancia: 25"
        );
        System.out.println(
                "4. Zanahoria - Costo: 12 - Ganancia: 30"
        );
        System.out.println(
                "5. Lechuga - Costo: 14 - Ganancia: 35"
        );
        System.out.println(
                "6. Tomate - Costo: 16 - Ganancia: 40"
        );
        System.out.println(
                "7. Calabaza - Costo: 18 - Ganancia: 45"
        );
        System.out.println();

        int opcion =
                leerEntero(
                        "Seleccione un cultivo: "
                );

        /*
         * Borra el menú de cultivos después
         * de seleccionar una opción.
         */
        limpiarConsola();

        switch (opcion) {
            case 1:
                return new Trigo();

            case 2:
                return new Maiz();

            case 3:
                return new Papa();

            case 4:
                return new Zanahoria();

            case 5:
                return new Lechuga();

            case 6:
                return new Tomate();

            case 7:
                return new Calabaza();

            default:
                mostrarTituloSeccion(
                        "ERROR"
                );

                System.out.println();
                System.out.println(
                        "El cultivo seleccionado no existe."
                );

                return null;
        }
    }

    /**
     * Permite cosechar un cultivo.
     *
     * @param jugador jugador actual
     */
    private static void cosecharCultivo(
            Jugador jugador) {

        mostrarTituloSeccion(
                "SELECCIONAR PARCELA"
        );

        mostrarParcelas(jugador);

        int numeroParcela =
                leerEntero(
                        "Seleccione la parcela que desea cosechar: "
                );

        /*
         * Borra la lista de parcelas después
         * de seleccionar una.
         */
        limpiarConsola();

        mostrarTituloSeccion(
                "COSECHAR CULTIVO"
        );

        Parcela parcela =
                buscarParcela(
                        jugador,
                        numeroParcela
                );

        System.out.println();

        if (parcela == null) {

            System.out.println(
                    "Error: la parcela seleccionada no existe."
            );

            return;
        }

        if (parcela.estaVacia()) {

            System.out.println(
                    "Error: la parcela "
                            + parcela.getNumero()
                            + " está vacía."
            );

            return;
        }

        try {
            String nombreCultivo =
                    parcela.getCultivo()
                            .getNombre();

            int ganancia =
                    parcela.cosechar();

            jugador.agregarMonedas(
                    ganancia
            );

            System.out.println(
                    "Has cosechado "
                            + nombreCultivo + "."
            );
            System.out.println(
                    "Ganancia obtenida: "
                            + ganancia
                            + " monedas."
            );
            System.out.println(
                    "Saldo actual: "
                            + jugador.verSaldo()
                            + " monedas."
            );

        } catch (ParcelaVaciaException
                 | CultivoNoListoException e) {

            System.out.println(
                    "Error: " + e.getMessage()
            );
        }
    }

    /**
     * Compra uno o varios animales.
     *
     * @param jugador jugador actual
     */
    private static void comprarAnimal(
            Jugador jugador) {

        mostrarTituloSeccion(
                "SELECCIONAR ANIMAL"
        );

        System.out.println();
        System.out.println(
                "Saldo disponible: "
                        + jugador.verSaldo()
                        + " monedas."
        );
        System.out.println();
        System.out.println(
                "1. Gallina - Costo: 30 monedas"
        );
        System.out.println(
                "2. Oveja - Costo: 40 monedas"
        );
        System.out.println(
                "3. Vaca - Costo: 50 monedas"
        );
        System.out.println();

        int opcionAnimal =
                leerEntero(
                        "Seleccione un animal: "
                );

        /*
         * Borra el menú de animales después
         * de seleccionar el tipo.
         */
        limpiarConsola();

        Animal animalReferencia =
                crearAnimal(opcionAnimal);

        if (animalReferencia == null) {

            mostrarTituloSeccion(
                    "ERROR"
            );

            System.out.println();
            System.out.println(
                    "El animal seleccionado no existe."
            );

            return;
        }

        mostrarTituloSeccion(
                "CANTIDAD DE ANIMALES"
        );

        System.out.println();
        System.out.println(
                "Animal seleccionado: "
                        + animalReferencia.getNombre()
        );
        System.out.println(
                "Costo por unidad: "
                        + animalReferencia.getCosto()
                        + " monedas."
        );
        System.out.println(
                "Saldo disponible: "
                        + jugador.verSaldo()
                        + " monedas."
        );
        System.out.println();

        int cantidad =
                leerEntero(
                        "Ingrese la cantidad que desea comprar: "
                );

        /*
         * Borra la pantalla de cantidad después
         * de ingresar el número.
         */
        limpiarConsola();

        mostrarTituloSeccion(
                "RESULTADO DE LA COMPRA"
        );

        System.out.println();

        if (cantidad <= 0) {

            System.out.println(
                    "Error: la cantidad debe ser mayor que cero."
            );

            return;
        }

        long costoTotal =
                (long) animalReferencia.getCosto()
                        * cantidad;

        if (costoTotal > jugador.verSaldo()) {

            System.out.println(
                    "Error: saldo insuficiente."
            );
            System.out.println(
                    "Animal: "
                            + animalReferencia.getNombre()
            );
            System.out.println(
                    "Cantidad solicitada: "
                            + cantidad
            );
            System.out.println(
                    "Costo total: "
                            + costoTotal
                            + " monedas."
            );
            System.out.println(
                    "Saldo disponible: "
                            + jugador.verSaldo()
                            + " monedas."
            );

            return;
        }

        /*
         * Solo se realiza la compra después de
         * comprobar que se puede pagar todo.
         */
        for (int i = 0;
             i < cantidad;
             i++) {

            Animal nuevoAnimal =
                    crearAnimal(opcionAnimal);

            jugador.comprarAnimal(
                    nuevoAnimal
            );
        }

        System.out.println(
                "Compra realizada correctamente."
        );
        System.out.println(
                "Animal: "
                        + animalReferencia.getNombre()
        );
        System.out.println(
                "Cantidad comprada: "
                        + cantidad
        );
        System.out.println(
                "Costo total: "
                        + costoTotal
                        + " monedas."
        );
        System.out.println(
                "Saldo restante: "
                        + jugador.verSaldo()
                        + " monedas."
        );
    }

    /**
     * Crea un animal según la opción.
     *
     * @param opcion opción seleccionada
     * @return animal creado o null
     */
    private static Animal crearAnimal(
            int opcion) {

        switch (opcion) {
            case 1:
                return new Gallina();

            case 2:
                return new Oveja();

            case 3:
                return new Vaca();

            default:
                return null;
        }
    }

    /**
     * Alimenta un animal.
     *
     * @param jugador jugador actual
     */
    private static void alimentarAnimal(
            Jugador jugador) {

        List<Animal> animales =
                jugador.getGranja()
                        .getAnimales();

        if (animales.isEmpty()) {

            mostrarTituloSeccion(
                    "ALIMENTAR ANIMAL"
            );

            System.out.println();
            System.out.println(
                    "No tienes animales en la granja."
            );

            return;
        }

        mostrarTituloSeccion(
                "SELECCIONAR ANIMAL"
        );

        mostrarAnimales(jugador);

        int posicion =
                leerEntero(
                        "Seleccione el animal que desea alimentar: "
                );

        /*
         * Borra la lista después de seleccionar
         * el animal.
         */
        limpiarConsola();

        mostrarTituloSeccion(
                "ALIMENTAR ANIMAL"
        );

        System.out.println();

        if (posicion < 1
                || posicion > animales.size()) {

            System.out.println(
                    "Error: el animal seleccionado no existe."
            );

            return;
        }

        Animal animal =
                animales.get(posicion - 1);

        if (animal.estaAlimentado()) {

            System.out.println(
                    animal.getNombre()
                            + " ya se encuentra alimentado."
            );

            return;
        }

        animal.alimentar();

        System.out.println(
                animal.getNombre()
                        + " alimentado correctamente."
        );
    }

    /**
     * Recolecta el producto de un animal.
     *
     * @param jugador jugador actual
     */
    private static void recolectarProducto(
            Jugador jugador) {

        List<Animal> animales =
                jugador.getGranja()
                        .getAnimales();

        if (animales.isEmpty()) {

            mostrarTituloSeccion(
                    "RECOLECTAR PRODUCTO"
            );

            System.out.println();
            System.out.println(
                    "No tienes animales en la granja."
            );

            return;
        }

        mostrarTituloSeccion(
                "SELECCIONAR ANIMAL"
        );

        mostrarAnimales(jugador);

        int posicion =
                leerEntero(
                        "Seleccione el animal: "
                );

        /*
         * Borra la lista después de seleccionar
         * el animal.
         */
        limpiarConsola();

        mostrarTituloSeccion(
                "RECOLECTAR PRODUCTO"
        );

        System.out.println();

        if (posicion < 1
                || posicion > animales.size()) {

            System.out.println(
                    "Error: el animal seleccionado no existe."
            );

            return;
        }

        Animal animal =
                animales.get(posicion - 1);

        try {
            Producto producto =
                    animal.producir();

            int precioVenta =
                    producto.vender();

            jugador.agregarMonedas(
                    precioVenta
            );

            System.out.println(
                    animal.getNombre()
                            + " produjo "
                            + producto.getNombre() + "."
            );
            System.out.println(
                    producto.getNombre()
                            + " vendido por "
                            + precioVenta
                            + " monedas."
            );
            System.out.println(
                    "Saldo actual: "
                            + jugador.verSaldo()
                            + " monedas."
            );

        } catch (AnimalNoAlimentadoException e) {

            System.out.println(
                    "Error: " + e.getMessage()
            );
        }
    }

    /**
     * Muestra el saldo.
     *
     * @param jugador jugador actual
     */
    private static void mostrarSaldo(
            Jugador jugador) {

        mostrarTituloSeccion(
                "SALDO DEL JUGADOR"
        );

        System.out.println();
        System.out.println(
                "Jugador: " + jugador.getNombre()
        );
        System.out.println(
                "Saldo actual: "
                        + jugador.verSaldo()
                        + " monedas."
        );
    }

    /**
     * Simula el avance del tiempo.
     *
     * @param jugador jugador actual
     */
    private static void simularAvanceTiempo(
            Jugador jugador) {

        mostrarTituloSeccion(
                "AVANCE DE TIEMPO"
        );

        int cultivosCrecidos = 0;

        for (Parcela parcela
                : jugador.getGranja()
                .getParcelas()) {

            if (!parcela.estaVacia()
                    && !parcela.getCultivo()
                    .estaListo()) {

                parcela.getCultivo().crecer();

                cultivosCrecidos++;
            }
        }

        System.out.println();

        if (cultivosCrecidos == 0) {

            System.out.println(
                    "No hay cultivos pendientes de crecimiento."
            );

        } else {

            System.out.println(
                    "El tiempo avanzó correctamente."
            );
            System.out.println(
                    cultivosCrecidos
                            + " cultivo(s) están listos "
                            + "para cosechar."
            );
        }
    }

    /**
     * Muestra las parcelas.
     *
     * @param jugador jugador actual
     */
    private static void mostrarParcelas(
            Jugador jugador) {

        System.out.println();
        System.out.println("PARCELAS");
        System.out.println("------------------------------");

        for (Parcela parcela
                : jugador.getGranja()
                .getParcelas()) {

            if (parcela.estaVacia()) {

                System.out.println(
                        parcela.getNumero()
                                + ". Vacía"
                );

            } else {

                Cultivo cultivo =
                        parcela.getCultivo();

                String estado;

                if (cultivo.estaListo()) {
                    estado =
                            "Listo para cosechar";
                } else {
                    estado =
                            "En crecimiento";
                }

                System.out.println(
                        parcela.getNumero()
                                + ". "
                                + cultivo.getNombre()
                                + " - "
                                + estado
                );
            }
        }

        System.out.println();
    }

    /**
     * Muestra los animales.
     *
     * @param jugador jugador actual
     */
    private static void mostrarAnimales(
            Jugador jugador) {

        System.out.println();
        System.out.println("ANIMALES");
        System.out.println("------------------------------");

        List<Animal> animales =
                jugador.getGranja()
                        .getAnimales();

        for (int i = 0;
             i < animales.size();
             i++) {

            Animal animal =
                    animales.get(i);

            String estado;

            if (animal.estaAlimentado()) {
                estado = "Alimentado";
            } else {
                estado = "Sin alimentar";
            }

            System.out.println(
                    (i + 1)
                            + ". "
                            + animal.getNombre()
                            + " - "
                            + estado
            );
        }

        System.out.println();
    }

    /**
     * Busca una parcela.
     *
     * @param jugador jugador actual
     * @param numero número de parcela
     * @return parcela encontrada o null
     */
    private static Parcela buscarParcela(
            Jugador jugador,
            int numero) {

        for (Parcela parcela
                : jugador.getGranja()
                .getParcelas()) {

            if (parcela.getNumero()
                    == numero) {

                return parcela;
            }
        }

        return null;
    }

    /**
     * Lee un número entero.
     *
     * @param mensaje mensaje mostrado
     * @return número válido
     */
    private static int leerEntero(
            String mensaje) {

        while (true) {

            try {
                System.out.print(mensaje);

                String entrada =
                        scanner.nextLine().trim();

                return Integer.parseInt(
                        entrada
                );

            } catch (NumberFormatException e) {

                System.out.println();
                System.out.println(
                        "Error: debe escribir un número entero."
                );
                System.out.println();
            }
        }
    }

    /**
     * Limpia la consola mediante códigos ANSI.
     */
    private static void limpiarConsola() {

        System.out.print(
                "\033[H\033[2J\033[3J"
        );

        System.out.flush();
    }

    /**
     * Pausa el programa.
     */
    private static void pausar() {

        System.out.println();
        System.out.print(
                "Presione Enter para continuar..."
        );

        scanner.nextLine();
    }
}