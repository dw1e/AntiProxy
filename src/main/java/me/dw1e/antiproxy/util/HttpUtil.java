package me.dw1e.antiproxy.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public final class HttpUtil {

    public static String get(String url, int timeout) throws Exception {
        return get(url, timeout, null, null);
    }

    public static String get(String url, int timeout, String headerKey, String headerValue) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();

        conn.setConnectTimeout(timeout);
        conn.setReadTimeout(timeout);
        conn.setRequestMethod("GET");

        if (headerKey != null) conn.setRequestProperty(headerKey, headerValue);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {

            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) sb.append(line);

            return sb.toString();
        }
    }
}
