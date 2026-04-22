package xyz.rive.aserver.handler;


import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static xyz.rive.aserver.Utils.isEmpty;
import static xyz.rive.aserver.Utils.stringify;

public abstract class AbstractHandler implements HttpHandler {

    protected String readRequestBody(HttpExchange exchange) {
        try {
            InputStream inputStream = exchange.getRequestBody();
            if (inputStream.available() < 1) {
                return null;
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] data = new byte[1024];
            int nRead;
            while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    protected static Map<String, String> parseUrlEncoded(String input) {
        Map<String, String> map = new HashMap<>();
        if (isEmpty(input)) {
            return map;
        }
        String[] pairs = input.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            try {
                String key = URLDecoder.decode(keyValue[0], "UTF-8");
                String value = keyValue.length > 1 ? URLDecoder.decode(keyValue[1],"UTF-8") : "";
                map.put(key, value);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return map;
    }

    protected Map<String, String> getParameters(HttpExchange exchange) {
        String method = exchange.getRequestMethod();
        Map<String, String> params = new LinkedHashMap<>();
        if ("GET".equalsIgnoreCase(method)) {
            String query = exchange.getRequestURI().getQuery();

            if (query == null || query.isEmpty()) {
                return params;
            }

            for (String pair : query.split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) {
                    try {
                        params.put(kv[0], URLDecoder.decode(kv[1], "UTF-8"));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        } else if ("POST".equalsIgnoreCase(method)) {
            String requestBody = readRequestBody(exchange);
            params.putAll(parseUrlEncoded(requestBody));
        }
        return params;
    }

    protected void responseJson(HttpExchange exchange, Object data) throws IOException {
        exchange.getResponseHeaders()
                .set("Content-Type", "application/json; charset=UTF-8");
        String json = stringify(data);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.flush();
        os.close();
    }

    protected void responseCode(HttpExchange exchange, int code) {
        try {
            exchange.sendResponseHeaders(code, -1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void error404(HttpExchange exchange) {
        responseCode(exchange, 404);
    }

    protected void error500(HttpExchange exchange, Exception e) {
        responseCode(exchange, 500);
        if (e != null) {
            e.printStackTrace();
        }
    }

    protected void error500(HttpExchange exchange) {
        error500(exchange, null);
    }


}
