import java.util.*;

public class Main {

    public static String seleccionarMoneda(Scanner scanner, List<String[]> currencyList, String tipo) {
        while (true) {
            System.out.print("Ingrese parte del nombre o código de la moneda por favor " + tipo + ": ");
            String filtro = scanner.nextLine().trim().toLowerCase();

            List<String[]> coincidencias = new ArrayList<>();
            for (String[] moneda : currencyList) {
                if (moneda[0].toLowerCase().contains(filtro) || moneda[1].toLowerCase().contains(filtro)) {
                    coincidencias.add(moneda);
                }
            }

            if (coincidencias.isEmpty()) {
                System.out.println("No se encontraron monedas con ese filtro. Intente de nuevo.");
                continue;
            }

            for (int i = 0; i < coincidencias.size(); i++) {
                System.out.printf("%d - %s - %s\n", i + 1, coincidencias.get(i)[0], coincidencias.get(i)[1]);
            }

            System.out.print("Seleccione el número de la moneda: ");
            try {
                int opcion = Integer.parseInt(scanner.nextLine());
                if (opcion >= 1 && opcion <= coincidencias.size()) {
                    return coincidencias.get(opcion - 1)[0];
                }
            } catch (NumberFormatException e) {
                // Intenta de nuevo
            }

            System.out.println("Opción inválida. Intente otra vez.\n");
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CurrencyConverter converter = new CurrencyConverter();

        List<String[]> currencyList = converter.getSupportedCurrencyList();
        if (currencyList.isEmpty()) {
            System.out.println("No se pudieron obtener monedas disponibles.");
            return;
        }

        boolean continuar = true;
        while (continuar) {
            System.out.println("\n=== Conversor de Monedas ===");

            String base = seleccionarMoneda(scanner, currencyList, "base");
            String target = seleccionarMoneda(scanner, currencyList, "destino");

            System.out.print("Ingrese cantidad a convertir: ");
            double amount = Double.parseDouble(scanner.nextLine());

            double result = converter.convert(base, target, amount);
            if (result != -1) {
                System.out.printf("%.2f %s = %.2f %s\n", amount, base, result, target);
            }

            System.out.print("\n¿Desea realizar otra conversión? (s/n): ");
            String respuesta = scanner.nextLine().trim().toLowerCase();
            continuar = respuesta.equals("s");
        }

        System.out.println("¡Gracias por usar el conversor de monedas!");
    }
}
