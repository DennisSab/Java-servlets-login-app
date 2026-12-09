package com.example;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Server-side proxy for the RapidAPI geocoding service.
 * The API key is read from the RAPIDAPI_KEY environment variable,
 * so it never reaches the browser or the repository.
 */
@WebServlet("/geocode")
public class GeocodeServlet extends HttpServlet {
    private static final String HOST = "forward-reverse-geocoding.p.rapidapi.com";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String apiKey = System.getenv("RAPIDAPI_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.getWriter().write("{\"error\":\"Geocoding is not configured (RAPIDAPI_KEY is missing).\"}");
            return;
        }

        String query = request.getParameter("q");
        if (query == null || query.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\":\"Missing q parameter.\"}");
            return;
        }

        URL url = new URL("https://" + HOST + "/v1/search?q="
                + URLEncoder.encode(query, StandardCharsets.UTF_8.name())
                + "&accept-language=en&limit=5");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("x-rapidapi-key", apiKey);
        conn.setRequestProperty("x-rapidapi-host", HOST);

        int status = conn.getResponseCode();
        response.setStatus(status);
        InputStream in = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
        if (in == null) {
            return;
        }
        try (InputStream body = in; OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = body.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
        } finally {
            conn.disconnect();
        }
    }
}
