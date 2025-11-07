package pl.edu.lab.http;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.MediaType;
import okhttp3.Headers;

import java.io.IOException;
import java.time.Instant;

public class LoggingInterceptor implements Interceptor {

    private static final boolean LOG_BODY = true;
    private static final int MAX_CHARS = 400; // ile znaków

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();

        long start = System.nanoTime();
        System.out.println("=== HTTP REQUEST ===================================");
        System.out.println("Time:   " + Instant.now());
        System.out.println("Method: " + request.method());
        System.out.println("URL:    " + request.url());
        System.out.println("Headers:");
        Headers reqHeaders = request.headers();
        for (int i = 0; i < reqHeaders.size(); i++) {
            System.out.println("  " + reqHeaders.name(i) + ": " + reqHeaders.value(i));
        }

        Response response = chain.proceed(request);
        long end = System.nanoTime();
        long durationMs = (end - start) / 1_000_000;

        System.out.println("=== HTTP RESPONSE ==================================");
        System.out.println("Status: " + response.code());
        System.out.println("Time:   " + durationMs + " ms");

        if (LOG_BODY) {
            String clHeader = response.header("Content-Length");
            long contentLen = -1;
            try { if (clHeader != null) contentLen = Long.parseLong(clHeader); } catch (NumberFormatException ignored) {}

            ResponseBody peek = response.peekBody(MAX_CHARS);
            String snippet = peek.string();
            boolean truncated = (contentLen > MAX_CHARS) || (snippet.length() >= MAX_CHARS);

            System.out.println("Body " +
                    (contentLen >= 0 ? "(length=" + contentLen + (truncated ? ", TRUNCATED" : "") + ")" : "(snippet" + (truncated ? ", TRUNCATED" : "") + ")")
                    + ":");
            System.out.println(snippet);
        } else {
            System.out.println("Body: (omitted)");
        }
        System.out.println("====================================================");

        return response;
    }
}
