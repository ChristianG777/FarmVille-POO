package farmville;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.List;

/**
 * Inicia una interfaz gráfica con apariencia de consola.
 */
public class MainInterfaz {

    /**
     * Método principal de la consola gráfica.
     *
     * @param args argumentos de ejecución
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            VentanaConsola ventana =
                    new VentanaConsola();

            ventana.setVisible(true);
        });
    }
}

/**
 * Ventana que representa una consola gráfica.
 *
 * Cada vez que el usuario avanza, el contenido anterior
 * se elimina completamente y se muestra una nueva pantalla.
 */
class VentanaConsola extends JFrame {

    /**
     * Estados posibles de la consola.
     */
    private enum Estado {
        CARGAR_PARTIDA,
        INGRESAR_NOMBRE,
        MENU_PRINCIPAL,
        SELECCIONAR_PARCELA_SEMBRAR,
        SELECCIONAR_CULTIVO,
        SELECCIONAR_PARCELA_COSECHAR,
        SELECCIONAR_TIPO_ANIMAL,
        INGRESAR_CANTIDAD_ANIMALES,
        SELECCIONAR_ANIMAL_ALIMENTAR,
        SELECCIONAR_ANIMAL_RECOLECTAR,
        ESPERAR_MENU
    }

    private Jugador jugador;
    private Estado estadoActual;

    private Parcela parcelaSeleccionada;
    private int tipoAnimalSeleccionado;
    private Animal animalReferencia;

    private JTextArea areaTexto;
    private JTextField campoEntrada;
    private JLabel etiquetaEntrada;
    private JButton botonAceptar;

    private String pantallaActual;

    /**
     * Construye y configura la ventana.
     */
    public VentanaConsola() {

        configurarVentana();
        crearComponentes();
        iniciarJuego();
    }

    /**
     * Configura la ventana principal.
     */
    private void configurarVentana() {

        setTitle("FarmVille - Consola");
        setSize(850, 620);
        setLocationRelativeTo(null);
        setResizable(false);

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE
        );

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                int respuesta =
                        JOptionPane.showConfirmDialog(
                                VentanaConsola.this,
                                "¿Desea guardar la partida y salir?",
                                "Salir",
                                JOptionPane.YES_NO_OPTION
                        );

                if (respuesta == JOptionPane.YES_OPTION) {
                    guardarYSalir();
                }
            }
        });
    }

    /**
     * Crea los elementos visuales.
     */
    private void crearComponentes() {

        JPanel panelPrincipal =
                new JPanel(new BorderLayout(10, 10));

        panelPrincipal.setBackground(
                new Color(18, 18, 18)
        );

        panelPrincipal.setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        areaTexto = new JTextArea();

        areaTexto.setEditable(false);
        areaTexto.setBackground(
                new Color(18, 18, 18)
        );
        areaTexto.setForeground(
                new Color(230, 230, 230)
        );
        areaTexto.setCaretColor(Color.WHITE);

        areaTexto.setFont(
                new Font(
                        Font.MONOSPACED,
                        Font.PLAIN,
                        18
                )
        );

        areaTexto.setLineWrap(true);
        areaTexto.setWrapStyleWord(true);

        JScrollPane desplazamiento =
                new JScrollPane(areaTexto);

        desplazamiento.setBorder(
                BorderFactory.createLineBorder(
                        new Color(80, 80, 80)
                )
        );

        desplazamiento.getViewport()
                .setBackground(
                        new Color(18, 18, 18)
                );

        JPanel panelEntrada =
                new JPanel(new BorderLayout(8, 8));

        panelEntrada.setBackground(
                new Color(18, 18, 18)
        );

        etiquetaEntrada =
                new JLabel("Entrada:");

        etiquetaEntrada.setForeground(
                new Color(230, 230, 230)
        );

        etiquetaEntrada.setFont(
                new Font(
                        Font.MONOSPACED,
                        Font.BOLD,
                        16
                )
        );

        campoEntrada =
                new JTextField();

        campoEntrada.setFont(
                new Font(
                        Font.MONOSPACED,
                        Font.PLAIN,
                        18
                )
        );

        campoEntrada.setBackground(
                new Color(35, 35, 35)
        );

        campoEntrada.setForeground(
                Color.WHITE
        );

        campoEntrada.setCaretColor(
                Color.WHITE
        );

        botonAceptar =
                new JButton("Aceptar");

        botonAceptar.setFont(
                new Font(
                        Font.MONOSPACED,
                        Font.BOLD,
                        15
                )
        );

        /*
         * Permite aceptar usando el botón.
         */
        botonAceptar.addActionListener(
                e -> procesarEntrada()
        );

        /*
         * Permite aceptar presionando Enter.
         */
        campoEntrada.addActionListener(
                e -> procesarEntrada()
        );

        panelEntrada.add(
                etiquetaEntrada,
                BorderLayout.WEST
        );

        panelEntrada.add(
                campoEntrada,
                BorderLayout.CENTER
        );

        panelEntrada.add(
                botonAceptar,
                BorderLayout.EAST
        );

        panelPrincipal.add(
                desplazamiento,
                BorderLayout.CENTER
        );

        panelPrincipal.add(
                panelEntrada,
                BorderLayout.SOUTH
        );

        add(panelPrincipal);
    }

    /**
     * Inicia el flujo del juego.
     */
    private void iniciarJuego() {

        if (Persistencia.existePartida()) {

            estadoActual =
                    Estado.CARGAR_PARTIDA;

            mostrarPantalla(
                    titulo("FARMVILLE - CONSOLA")
                            + "\n"
                            + "Se encontró una partida guardada.\n\n"
                            + "1. Cargar partida\n"
                            + "2. Crear una partida nueva",
                    "Seleccione una opción:"
            );

        } else {

            solicitarNombre();
        }
    }

    /**
     * Procesa la entrada según la pantalla actual.
     */
    private void procesarEntrada() {

        String entrada =
                campoEntrada.getText().trim();

        campoEntrada.setText("");

        switch (estadoActual) {

            case CARGAR_PARTIDA:
                procesarCargaPartida(entrada);
                break;

            case INGRESAR_NOMBRE:
                procesarNombre(entrada);
                break;

            case MENU_PRINCIPAL:
                procesarMenuPrincipal(entrada);
                break;

            case SELECCIONAR_PARCELA_SEMBRAR:
                procesarParcelaParaSembrar(entrada);
                break;

            case SELECCIONAR_CULTIVO:
                procesarCultivo(entrada);
                break;

            case SELECCIONAR_PARCELA_COSECHAR:
                procesarParcelaParaCosechar(entrada);
                break;

            case SELECCIONAR_TIPO_ANIMAL:
                procesarTipoAnimal(entrada);
                break;

            case INGRESAR_CANTIDAD_ANIMALES:
                procesarCantidadAnimales(entrada);
                break;

            case SELECCIONAR_ANIMAL_ALIMENTAR:
                procesarAnimalParaAlimentar(entrada);
                break;

            case SELECCIONAR_ANIMAL_RECOLECTAR:
                procesarAnimalParaRecolectar(entrada);
                break;

            case ESPERAR_MENU:
                mostrarMenuPrincipal();
                break;
        }
    }

    /**
     * Procesa la selección de cargar o crear partida.
     *
     * @param entrada texto ingresado
     */
    private void procesarCargaPartida(
            String entrada) {

        Integer opcion =
                convertirEntero(entrada);

        if (opcion == null) {

            mostrarError(
                    "Debe escribir un número entero."
            );

            return;
        }

        if (opcion == 1) {

            try {

                jugador =
                        Persistencia.cargar();

                if (jugador == null) {

                    mostrarError(
                            "No fue posible cargar la partida."
                    );

                    return;
                }

                mostrarResultado(
                        "Partida cargada correctamente.\n\n"
                                + "Jugador: "
                                + jugador.getNombre()
                                + "\nMonedas: "
                                + jugador.verSaldo()
                );

            } catch (IOException
                     | IllegalArgumentException e) {

                estadoActual =
                        Estado.INGRESAR_NOMBRE;

                mostrarPantalla(
                        titulo("NUEVA PARTIDA")
                                + "\n"
                                + "No fue posible cargar la partida.\n"
                                + "Motivo: "
                                + e.getMessage()
                                + "\n\n"
                                + "Ingrese el nombre del jugador:",
                        "Nombre:"
                );
            }

        } else if (opcion == 2) {

            solicitarNombre();

        } else {

            mostrarError(
                    "Seleccione la opción 1 o 2."
            );
        }
    }

    /**
     * Solicita el nombre del jugador.
     */
    private void solicitarNombre() {

        estadoActual =
                Estado.INGRESAR_NOMBRE;

        mostrarPantalla(
                titulo("NUEVA PARTIDA")
                        + "\n"
                        + "El jugador comenzará con 100 monedas.\n"
                        + "La granja tendrá una parcela inicial.\n\n"
                        + "Ingrese el nombre del jugador:",
                "Nombre:"
        );
    }

    /**
     * Crea al jugador.
     *
     * @param entrada nombre ingresado
     */
    private void procesarNombre(
            String entrada) {

        if (entrada.isEmpty()) {

            mostrarError(
                    "El nombre no puede estar vacío."
            );

            return;
        }

        try {

            jugador =
                    new Jugador(entrada);

            mostrarResultado(
                    "Jugador creado correctamente.\n\n"
                            + "Nombre: "
                            + jugador.getNombre()
                            + "\nMonedas: "
                            + jugador.verSaldo()
            );

        } catch (IllegalArgumentException e) {

            mostrarError(
                    e.getMessage()
            );
        }
    }

    /**
     * Muestra el menú principal.
     */
    private void mostrarMenuPrincipal() {

        estadoActual =
                Estado.MENU_PRINCIPAL;

        mostrarPantalla(
                titulo("FARMVILLE - CONSOLA")
                        + "\n"
                        + "Jugador: "
                        + jugador.getNombre()
                        + "\n"
                        + "Monedas: "
                        + jugador.verSaldo()
                        + "\n\n"
                        + "1. Ver estado de la granja\n"
                        + "2. Comprar parcela\n"
                        + "3. Sembrar cultivo\n"
                        + "4. Cosechar cultivo\n"
                        + "5. Comprar animal\n"
                        + "6. Alimentar animal\n"
                        + "7. Recolectar productos\n"
                        + "8. Ver saldo\n"
                        + "9. Simular avance de tiempo\n"
                        + "10. Salir",
                "Seleccione una opción:"
        );
    }

    /**
     * Procesa una opción del menú principal.
     *
     * @param entrada opción ingresada
     */
    private void procesarMenuPrincipal(
            String entrada) {

        Integer opcion =
                convertirEntero(entrada);

        if (opcion == null) {

            mostrarError(
                    "Debe escribir un número entero."
            );

            return;
        }

        switch (opcion) {

            case 1:
                mostrarEstadoGranja();
                break;

            case 2:
                comprarParcela();
                break;

            case 3:
                iniciarSiembra();
                break;

            case 4:
                iniciarCosecha();
                break;

            case 5:
                iniciarCompraAnimal();
                break;

            case 6:
                iniciarAlimentacion();
                break;

            case 7:
                iniciarRecoleccion();
                break;

            case 8:
                mostrarResultado(
                        "SALDO DEL JUGADOR\n\n"
                                + "Jugador: "
                                + jugador.getNombre()
                                + "\nMonedas disponibles: "
                                + jugador.verSaldo()
                );
                break;

            case 9:
                avanzarTiempo();
                break;

            case 10:
                guardarYSalir();
                break;

            default:
                mostrarError(
                        "Seleccione una opción del 1 al 10."
                );
        }
    }

    /**
     * Muestra parcelas y animales.
     */
    private void mostrarEstadoGranja() {

        mostrarResultado(
                titulo("ESTADO DE LA GRANJA")
                        + "\n"
                        + obtenerTextoParcelas()
                        + "\n"
                        + obtenerTextoAnimales()
        );
    }

    /**
     * Compra una parcela.
     */
    private void comprarParcela() {

        int saldoAnterior =
                jugador.verSaldo();

        boolean comprada =
                jugador.comprarParcela();

        if (comprada) {

            int numero =
                    jugador.getGranja()
                            .getParcelas().size();

            mostrarResultado(
                    "COMPRA DE PARCELA\n\n"
                            + "Parcela número "
                            + numero
                            + " comprada correctamente.\n"
                            + "Costo: 20 monedas.\n"
                            + "Saldo anterior: "
                            + saldoAnterior
                            + "\nSaldo restante: "
                            + jugador.verSaldo()
            );

        } else {

            mostrarResultado(
                    "COMPRA DE PARCELA\n\n"
                            + "ERROR: saldo insuficiente.\n"
                            + "Costo: 20 monedas.\n"
                            + "Saldo disponible: "
                            + jugador.verSaldo()
            );
        }
    }

    /**
     * Inicia la selección de parcela para sembrar.
     */
    private void iniciarSiembra() {

        boolean existeParcelaVacia =
                false;

        for (Parcela parcela
                : jugador.getGranja()
                .getParcelas()) {

            if (parcela.estaVacia()) {
                existeParcelaVacia = true;
                break;
            }
        }

        if (!existeParcelaVacia) {

            mostrarResultado(
                    "SEMBRAR CULTIVO\n\n"
                            + "No existen parcelas vacías."
            );

            return;
        }

        estadoActual =
                Estado.SELECCIONAR_PARCELA_SEMBRAR;

        mostrarPantalla(
                titulo("SELECCIONAR PARCELA")
                        + "\n"
                        + obtenerTextoParcelas()
                        + "\nSeleccione una parcela vacía:",
                "Número de parcela:"
        );
    }

    /**
     * Procesa la parcela elegida para sembrar.
     *
     * @param entrada número ingresado
     */
    private void procesarParcelaParaSembrar(
            String entrada) {

        Integer numero =
                convertirEntero(entrada);

        if (numero == null) {

            mostrarError(
                    "Debe escribir un número entero."
            );

            return;
        }

        Parcela parcela =
                buscarParcela(numero);

        if (parcela == null) {

            mostrarError(
                    "La parcela seleccionada no existe."
            );

            return;
        }

        if (!parcela.estaVacia()) {

            mostrarError(
                    "La parcela ya tiene un cultivo."
            );

            return;
        }

        parcelaSeleccionada =
                parcela;

        estadoActual =
                Estado.SELECCIONAR_CULTIVO;

        mostrarPantalla(
                titulo("SELECCIONAR CULTIVO")
                        + "\n"
                        + "Parcela seleccionada: "
                        + parcela.getNumero()
                        + "\n\n"
                        + "1. Trigo - Costo 5 - Ganancia 15\n"
                        + "2. Maíz - Costo 8 - Ganancia 20\n"
                        + "3. Papa - Costo 10 - Ganancia 25\n"
                        + "4. Zanahoria - Costo 12 - Ganancia 30\n"
                        + "5. Lechuga - Costo 14 - Ganancia 35\n"
                        + "6. Tomate - Costo 16 - Ganancia 40\n"
                        + "7. Calabaza - Costo 18 - Ganancia 45",
                "Seleccione un cultivo:"
        );
    }

    /**
     * Procesa el cultivo elegido.
     *
     * @param entrada opción ingresada
     */
    private void procesarCultivo(
            String entrada) {

        Integer opcion =
                convertirEntero(entrada);

        if (opcion == null) {

            mostrarError(
                    "Debe escribir un número entero."
            );

            return;
        }

        Cultivo cultivo =
                crearCultivo(opcion);

        if (cultivo == null) {

            mostrarError(
                    "Seleccione un cultivo del 1 al 7."
            );

            return;
        }

        if (jugador.verSaldo()
                < cultivo.getCosto()) {

            mostrarResultado(
                    "RESULTADO DE LA SIEMBRA\n\n"
                            + "ERROR: saldo insuficiente.\n"
                            + "Cultivo: "
                            + cultivo.getNombre()
                            + "\nCosto: "
                            + cultivo.getCosto()
                            + " monedas.\nSaldo disponible: "
                            + jugador.verSaldo()
            );

            return;
        }

        jugador.descontarMonedas(
                cultivo.getCosto()
        );

        boolean sembrado =
                parcelaSeleccionada
                        .sembrar(cultivo);

        if (!sembrado) {

            jugador.agregarMonedas(
                    cultivo.getCosto()
            );

            mostrarResultado(
                    "RESULTADO DE LA SIEMBRA\n\n"
                            + "No fue posible sembrar el cultivo."
            );

            return;
        }

        mostrarResultado(
                "RESULTADO DE LA SIEMBRA\n\n"
                        + cultivo.getNombre()
                        + " sembrado correctamente.\n"
                        + "Parcela: "
                        + parcelaSeleccionada.getNumero()
                        + "\nCosto: "
                        + cultivo.getCosto()
                        + " monedas.\nSaldo restante: "
                        + jugador.verSaldo()
        );
    }

    /**
     * Inicia la selección para cosechar.
     */
    private void iniciarCosecha() {

        boolean existenCultivos =
                false;

        for (Parcela parcela
                : jugador.getGranja()
                .getParcelas()) {

            if (!parcela.estaVacia()) {
                existenCultivos = true;
                break;
            }
        }

        if (!existenCultivos) {

            mostrarResultado(
                    "COSECHAR CULTIVO\n\n"
                            + "No existen cultivos sembrados."
            );

            return;
        }

        estadoActual =
                Estado.SELECCIONAR_PARCELA_COSECHAR;

        mostrarPantalla(
                titulo("SELECCIONAR PARCELA")
                        + "\n"
                        + obtenerTextoParcelas()
                        + "\nSeleccione la parcela que desea cosechar:",
                "Número de parcela:"
        );
    }

    /**
     * Procesa la parcela seleccionada para cosechar.
     *
     * @param entrada número ingresado
     */
    private void procesarParcelaParaCosechar(
            String entrada) {

        Integer numero =
                convertirEntero(entrada);

        if (numero == null) {

            mostrarError(
                    "Debe escribir un número entero."
            );

            return;
        }

        Parcela parcela =
                buscarParcela(numero);

        if (parcela == null) {

            mostrarError(
                    "La parcela seleccionada no existe."
            );

            return;
        }

        if (parcela.estaVacia()) {

            mostrarError(
                    "La parcela está vacía."
            );

            return;
        }

        String nombreCultivo =
                parcela.getCultivo()
                        .getNombre();

        try {

            int ganancia =
                    parcela.cosechar();

            jugador.agregarMonedas(
                    ganancia
            );

            mostrarResultado(
                    "RESULTADO DE LA COSECHA\n\n"
                            + "Has cosechado "
                            + nombreCultivo
                            + ".\nGanancia: "
                            + ganancia
                            + " monedas.\nSaldo actual: "
                            + jugador.verSaldo()
            );

        } catch (ParcelaVaciaException
                 | CultivoNoListoException e) {

            mostrarResultado(
                    "RESULTADO DE LA COSECHA\n\n"
                            + "ERROR: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Inicia la compra de animales.
     */
    private void iniciarCompraAnimal() {

        estadoActual =
                Estado.SELECCIONAR_TIPO_ANIMAL;

        mostrarPantalla(
                titulo("COMPRAR ANIMALES")
                        + "\n"
                        + "Saldo disponible: "
                        + jugador.verSaldo()
                        + " monedas.\n\n"
                        + "1. Gallina - 30 monedas\n"
                        + "2. Oveja - 40 monedas\n"
                        + "3. Vaca - 50 monedas",
                "Seleccione un animal:"
        );
    }

    /**
     * Procesa el tipo de animal.
     *
     * @param entrada opción ingresada
     */
    private void procesarTipoAnimal(
            String entrada) {

        Integer opcion =
                convertirEntero(entrada);

        if (opcion == null) {

            mostrarError(
                    "Debe escribir un número entero."
            );

            return;
        }

        Animal animal =
                crearAnimal(opcion);

        if (animal == null) {

            mostrarError(
                    "Seleccione un animal del 1 al 3."
            );

            return;
        }

        tipoAnimalSeleccionado =
                opcion;

        animalReferencia =
                animal;

        estadoActual =
                Estado.INGRESAR_CANTIDAD_ANIMALES;

        mostrarPantalla(
                titulo("CANTIDAD DE ANIMALES")
                        + "\n"
                        + "Animal: "
                        + animalReferencia.getNombre()
                        + "\nCosto por unidad: "
                        + animalReferencia.getCosto()
                        + " monedas.\nSaldo disponible: "
                        + jugador.verSaldo()
                        + " monedas.\n\n"
                        + "Ingrese la cantidad que desea comprar:",
                "Cantidad:"
        );
    }

    /**
     * Procesa la cantidad de animales.
     *
     * @param entrada cantidad ingresada
     */
    private void procesarCantidadAnimales(
            String entrada) {

        Integer cantidad =
                convertirEntero(entrada);

        if (cantidad == null) {

            mostrarError(
                    "Debe escribir un número entero."
            );

            return;
        }

        if (cantidad <= 0) {

            mostrarError(
                    "La cantidad debe ser mayor que cero."
            );

            return;
        }

        long costoTotal =
                (long) animalReferencia.getCosto()
                        * cantidad;

        if (costoTotal
                > jugador.verSaldo()) {

            mostrarError(
                    "Saldo insuficiente. "
                            + "Costo total: "
                            + costoTotal
                            + " monedas. Saldo disponible: "
                            + jugador.verSaldo()
                            + " monedas."
            );

            return;
        }

        for (int i = 0;
             i < cantidad;
             i++) {

            Animal nuevoAnimal =
                    crearAnimal(
                            tipoAnimalSeleccionado
                    );

            jugador.comprarAnimal(
                    nuevoAnimal
            );
        }

        mostrarResultado(
                "RESULTADO DE LA COMPRA\n\n"
                        + "Compra realizada correctamente.\n"
                        + "Animal: "
                        + animalReferencia.getNombre()
                        + "\nCantidad: "
                        + cantidad
                        + "\nCosto total: "
                        + costoTotal
                        + " monedas.\nSaldo restante: "
                        + jugador.verSaldo()
        );
    }

    /**
     * Inicia la selección de animal para alimentar.
     */
    private void iniciarAlimentacion() {

        List<Animal> animales =
                jugador.getGranja()
                        .getAnimales();

        if (animales.isEmpty()) {

            mostrarResultado(
                    "ALIMENTAR ANIMAL\n\n"
                            + "No tienes animales en la granja."
            );

            return;
        }

        estadoActual =
                Estado.SELECCIONAR_ANIMAL_ALIMENTAR;

        mostrarPantalla(
                titulo("SELECCIONAR ANIMAL")
                        + "\n"
                        + obtenerTextoAnimales()
                        + "\nSeleccione el animal que desea alimentar:",
                "Número del animal:"
        );
    }

    /**
     * Alimenta al animal seleccionado.
     *
     * @param entrada posición ingresada
     */
    private void procesarAnimalParaAlimentar(
            String entrada) {

        Integer posicion =
                convertirEntero(entrada);

        if (posicion == null) {

            mostrarError(
                    "Debe escribir un número entero."
            );

            return;
        }

        List<Animal> animales =
                jugador.getGranja()
                        .getAnimales();

        if (posicion < 1
                || posicion > animales.size()) {

            mostrarError(
                    "El animal seleccionado no existe."
            );

            return;
        }

        Animal animal =
                animales.get(posicion - 1);

        if (animal.estaAlimentado()) {

            mostrarResultado(
                    "ALIMENTAR ANIMAL\n\n"
                            + animal.getNombre()
                            + " ya se encuentra alimentado."
            );

            return;
        }

        animal.alimentar();

        mostrarResultado(
                "ALIMENTAR ANIMAL\n\n"
                        + animal.getNombre()
                        + " alimentado correctamente."
        );
    }

    /**
     * Inicia la selección para recolectar producto.
     */
    private void iniciarRecoleccion() {

        List<Animal> animales =
                jugador.getGranja()
                        .getAnimales();

        if (animales.isEmpty()) {

            mostrarResultado(
                    "RECOLECTAR PRODUCTO\n\n"
                            + "No tienes animales en la granja."
            );

            return;
        }

        estadoActual =
                Estado.SELECCIONAR_ANIMAL_RECOLECTAR;

        mostrarPantalla(
                titulo("SELECCIONAR ANIMAL")
                        + "\n"
                        + obtenerTextoAnimales()
                        + "\nSeleccione el animal:",
                "Número del animal:"
        );
    }

    /**
     * Recolecta el producto del animal seleccionado.
     *
     * @param entrada posición ingresada
     */
    private void procesarAnimalParaRecolectar(
            String entrada) {

        Integer posicion =
                convertirEntero(entrada);

        if (posicion == null) {

            mostrarError(
                    "Debe escribir un número entero."
            );

            return;
        }

        List<Animal> animales =
                jugador.getGranja()
                        .getAnimales();

        if (posicion < 1
                || posicion > animales.size()) {

            mostrarError(
                    "El animal seleccionado no existe."
            );

            return;
        }

        Animal animal =
                animales.get(posicion - 1);

        try {

            Producto producto =
                    animal.producir();

            int precio =
                    producto.vender();

            jugador.agregarMonedas(
                    precio
            );

            mostrarResultado(
                    "RECOLECTAR PRODUCTO\n\n"
                            + animal.getNombre()
                            + " produjo "
                            + producto.getNombre()
                            + ".\n"
                            + producto.getNombre()
                            + " vendido por "
                            + precio
                            + " monedas.\nSaldo actual: "
                            + jugador.verSaldo()
            );

        } catch (AnimalNoAlimentadoException e) {

            mostrarResultado(
                    "RECOLECTAR PRODUCTO\n\n"
                            + "ERROR: "
                            + e.getMessage()
            );
        }
    }

    /**
     * Simula el avance del tiempo.
     */
    private void avanzarTiempo() {

        int cantidad =
                0;

        for (Parcela parcela
                : jugador.getGranja()
                .getParcelas()) {

            if (!parcela.estaVacia()
                    && !parcela.getCultivo()
                    .estaListo()) {

                parcela.getCultivo()
                        .crecer();

                cantidad++;
            }
        }

        if (cantidad == 0) {

            mostrarResultado(
                    "AVANCE DE TIEMPO\n\n"
                            + "No hay cultivos pendientes "
                            + "de crecimiento."
            );

        } else {

            mostrarResultado(
                    "AVANCE DE TIEMPO\n\n"
                            + "El tiempo avanzó correctamente.\n"
                            + cantidad
                            + " cultivo(s) están listos "
                            + "para cosechar."
            );
        }
    }

    /**
     * Guarda la partida y cierra la ventana.
     */
    private void guardarYSalir() {

        String mensaje;

        try {

            Persistencia.guardar(jugador);

            mensaje =
                    "Partida guardada correctamente.\n"
                            + "Gracias por jugar.";

        } catch (IOException e) {

            mensaje =
                    "No fue posible guardar la partida.\n"
                            + "Motivo: "
                            + e.getMessage();
        }

        mostrarPantalla(
                titulo("SALIR DEL JUEGO")
                        + "\n"
                        + mensaje,
                ""
        );

        campoEntrada.setEnabled(false);
        botonAceptar.setEnabled(false);

        Timer temporizador =
                new Timer(
                        1300,
                        e -> dispose()
                );

        temporizador.setRepeats(false);
        temporizador.start();
    }

    /**
     * Muestra una pantalla de resultado.
     *
     * @param mensaje información mostrada
     */
    private void mostrarResultado(
            String mensaje) {

        estadoActual =
                Estado.ESPERAR_MENU;

        mostrarPantalla(
                mensaje
                        + "\n\n"
                        + "Presione Enter para volver al menú.",
                "Presione Enter:"
        );
    }

    /**
     * Sustituye completamente la pantalla anterior.
     *
     * @param texto contenido nuevo
     * @param indicacion texto mostrado junto a la entrada
     */
    private void mostrarPantalla(
            String texto,
            String indicacion) {

        pantallaActual =
                texto;

        /*
         * Esta línea elimina realmente todo
         * el contenido de la pantalla anterior.
         */
        areaTexto.setText(texto);

        areaTexto.setCaretPosition(0);

        etiquetaEntrada.setText(
                indicacion
        );

        campoEntrada.setText("");

        SwingUtilities.invokeLater(
                () -> campoEntrada
                        .requestFocusInWindow()
        );
    }

    /**
     * Muestra un error sin conservar pantallas anteriores.
     *
     * @param mensaje descripción del error
     */
    private void mostrarError(
            String mensaje) {

        areaTexto.setText(
                pantallaActual
                        + "\n\n"
                        + "ERROR: "
                        + mensaje
        );

        areaTexto.setCaretPosition(0);

        SwingUtilities.invokeLater(
                () -> campoEntrada
                        .requestFocusInWindow()
        );
    }

    /**
     * Obtiene la información de las parcelas.
     *
     * @return texto de parcelas
     */
    private String obtenerTextoParcelas() {

        StringBuilder texto =
                new StringBuilder();

        texto.append("PARCELAS\n");
        texto.append("------------------------------\n");

        for (Parcela parcela
                : jugador.getGranja()
                .getParcelas()) {

            texto.append(
                    parcela.getNumero()
            );

            texto.append(". ");

            if (parcela.estaVacia()) {

                texto.append("Vacía");

            } else {

                Cultivo cultivo =
                        parcela.getCultivo();

                texto.append(
                        cultivo.getNombre()
                );

                if (cultivo.estaListo()) {

                    texto.append(
                            " - Listo para cosechar"
                    );

                } else {

                    texto.append(
                            " - En crecimiento"
                    );
                }
            }

            texto.append("\n");
        }

        return texto.toString();
    }

    /**
     * Obtiene la información de los animales.
     *
     * @return texto de animales
     */
    private String obtenerTextoAnimales() {

        StringBuilder texto =
                new StringBuilder();

        texto.append("ANIMALES\n");
        texto.append("------------------------------\n");

        List<Animal> animales =
                jugador.getGranja()
                        .getAnimales();

        if (animales.isEmpty()) {

            texto.append(
                    "No hay animales en la granja.\n"
            );

            return texto.toString();
        }

        for (int i = 0;
             i < animales.size();
             i++) {

            Animal animal =
                    animales.get(i);

            texto.append(i + 1)
                    .append(". ")
                    .append(
                            animal.getNombre()
                    );

            if (animal.estaAlimentado()) {

                texto.append(
                        " - Alimentado"
                );

            } else {

                texto.append(
                        " - Sin alimentar"
                );
            }

            texto.append("\n");
        }

        return texto.toString();
    }

    /**
     * Busca una parcela por número.
     *
     * @param numero número buscado
     * @return parcela encontrada o null
     */
    private Parcela buscarParcela(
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
     * Convierte texto a entero.
     *
     * @param entrada texto ingresado
     * @return número o null cuando no es válido
     */
    private Integer convertirEntero(
            String entrada) {

        try {

            return Integer.parseInt(
                    entrada
            );

        } catch (NumberFormatException e) {

            return null;
        }
    }

    /**
     * Crea un cultivo según una opción.
     *
     * @param opcion opción seleccionada
     * @return cultivo creado o null
     */
    private Cultivo crearCultivo(
            int opcion) {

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
                return null;
        }
    }

    /**
     * Crea un animal según una opción.
     *
     * @param opcion opción seleccionada
     * @return animal creado o null
     */
    private Animal crearAnimal(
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
     * Crea un encabezado de consola.
     *
     * @param texto título
     * @return encabezado
     */
    private String titulo(
            String texto) {

        return "====================================\n"
                + "        "
                + texto
                + "\n"
                + "====================================\n";
    }
}