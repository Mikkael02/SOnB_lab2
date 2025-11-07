package pl.edu.lab.http;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

public class PolishApisClient {

    private final OkHttpClient client;

    public PolishApisClient() {
        this.client = new OkHttpClient.Builder()
                .addInterceptor(new LoggingInterceptor())
                .build();
    }

    public void getInterpellations(int term, String to, int offset, int limit) throws IOException {
        HttpUrl url = HttpUrl.parse("https://api.sejm.gov.pl/sejm/term" + term + "/interpellations")
                .newBuilder()
                .addQueryParameter("to", to)
                .addQueryParameter("sort_by", "sentDate")
                .addQueryParameter("offset", String.valueOf(offset))
                .addQueryParameter("limit", String.valueOf(limit))
                .build();

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "OkHttp-Lab/1.0")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                System.err.println("Request failed: HTTP " + response.code());
                return;
            }

            String body = response.body() != null ? response.body().string() : "[]";
            JSONArray arr = new JSONArray(body);

            System.out.println("\n=== Interpelacje (term " + term + ", to='" + to + "') ===");
            int toShow = Math.min(arr.length(), limit);
            for (int i = 0; i < toShow; i++) {
                JSONObject it = arr.getJSONObject(i);
                int num = it.optInt("num", -1);
                String sentDate = it.optString("sentDate", it.optString("receiptDate", "?"));
                String lastModified = it.optString("lastModified", "?");
                System.out.printf("#%d  sent:%s  lastModified:%s%n", num, sentDate, lastModified);
            }
            if (arr.length() > toShow) {
                System.out.println("... (" + (arr.length() - toShow) + " więcej pominięto)");
            }
        }
    }

    public void getLatestPrints(int term, int limit) throws IOException {
        HttpUrl url = HttpUrl.parse("https://api.sejm.gov.pl/sejm/term" + term + "/prints")
                .newBuilder()
                .addQueryParameter("sort_by", "lastModified")
                .addQueryParameter("limit", String.valueOf(limit))
                .build();

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "OkHttp-Lab/1.0")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                System.err.println("Request failed: HTTP " + response.code());
                return;
            }

            String body = response.body() != null ? response.body().string() : "[]";
            JSONArray arr = new JSONArray(body);

            System.out.println("\n=== Ostatnio zmienione druki (term " + term + ") ===");
            int toShow = Math.min(arr.length(), limit);
            for (int i = 0; i < toShow; i++) {
                JSONObject p = arr.getJSONObject(i);
                String number = p.optString("number", "?");
                String title = p.optString("title", "(brak tytułu)");
                String documentDate = p.optString("documentDate", "?");
                System.out.printf("druk %s | data pisma: %s%n  %s%n", number, documentDate, title);
            }
            if (arr.length() > toShow) {
                System.out.println("... (" + (arr.length() - toShow) + " więcej pominięto)");
            }
        }
    }
}
