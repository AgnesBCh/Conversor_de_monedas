import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLOutput;
import java.util.*;

public class CurrencyConverter {

    private final String apiKey = "5cffa96db285f5c87eb9e851"; // Reemplaza con tu API key real
    private final HttpClient client;

    public CurrencyConverter() {
        this.client = HttpClient.newHttpClient();
    }

    public List<String[]> getSupportedCurrencyList() {
        List<String[]> currencyList = new ArrayList<>();
        try {
            String url = "https://v6.exchangerate-api.com/v6/" + apiKey + "/codes";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String body = response.body();

            int start = body.indexOf("[[");
            int end = body.indexOf("]]");
            String data = body.substring(start + 2, end);
            System.out.println("data sin split: " + data);
            String[] pairs = data.split("],\\[");
          //  System.out.println("pairs: " + pairs);

            for (String pair : pairs) {
                System.out.println("pair: " + pair);

                String[] parts = pair.replace("\"", "").split(",");
                if (parts.length >= 2) {
                    currencyList.add(new String[]{parts[0], parts[1]});
                }
            }

        } catch (Exception e) {
            System.out.println("Error al obtener monedas: " + e.getMessage());
        }

        return currencyList;
    }


    public double getExchangeRate(String base, String target) {
        try {
            String url = "https://v6.exchangerate-api.com/v6/" + apiKey + "/latest/" + base;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String body = response.body();

            String search = "\"" + target.toUpperCase() + "\":";
            int index = body.indexOf(search);
            if (index == -1) return -1;

            int start = index + search.length();
            int end = body.indexOf(",", start);
            if (end == -1) end = body.indexOf("}", start);

            String rateStr = body.substring(start, end);
            return Double.parseDouble(rateStr);

        } catch (Exception e) {
            System.out.println("Error al obtener tasa de cambio: " + e.getMessage());
            return -1;
        }
    }

    public double convert(String base, String target, double amount) {
        double rate = getExchangeRate(base, target);
        if (rate == -1) {
            System.out.println("No se pudo obtener la tasa de cambio.");
            return -1;
        }
        return amount * rate;
    }
}
