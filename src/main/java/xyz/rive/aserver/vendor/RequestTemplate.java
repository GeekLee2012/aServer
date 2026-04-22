package xyz.rive.aserver.vendor;

import okhttp3.*;

import java.util.Map;

import static xyz.rive.aserver.Utils.*;

public abstract class RequestTemplate<T> {
    private final OkHttpClient CLIENT = new OkHttpClient();
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final MediaType TEXT = MediaType.parse("text/plain; charset=utf-8");

    public abstract String getUrl();
    public String getMethod() {
        return "GET";
    }
    public Map<String, String> getHeaders() {
        return null;
    }
    public Map<String, Object> getParams() {
        return null;
    }
    public boolean isJsonRequestBody() {
        return false;
    }
    public abstract T handleResult(String result);

    public T invoke() {
        try {
            return handleResult(request(getUrl(), getMethod(), getHeaders(), getParams()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    protected String request(
            String url,
            String method,
            Map<String, String> headers,
            Map<String, Object> params ) {
        Request.Builder builder = new Request.Builder();
        HttpUrl httpUrl = HttpUrl.parse(url);
        if (httpUrl == null) {
            return null;
        }
        if (headers != null && !headers.isEmpty()) {
            for (String key : headers.keySet()) {
                builder.addHeader(key, headers.get(key));
            }
        }
        method = isEmpty(method) ? "GET" : method;
        if ("GET".equalsIgnoreCase(method)) {
            HttpUrl.Builder urlBuilder = httpUrl.newBuilder();
            for (String key : params.keySet()) {
                urlBuilder.addQueryParameter(key, String.valueOf(params.get(key)));
            }
            builder.url(urlBuilder.build());
        } else if ("POST".equalsIgnoreCase(method)
                && (params != null && !params.isEmpty())) {
            if (isJsonRequestBody()) {
                builder.post(RequestBody.create(JSON, stringify(params)));
            } else {
                FormBody.Builder formBodyBuilder = new FormBody.Builder();
                for (String key : params.keySet()) {
                    formBodyBuilder.add(key, String.valueOf(params.get(key)));
                }
                builder.post(formBodyBuilder.build());
            }
            builder.url(url);
        }
        Request request = builder.build();
        try(Response response = CLIENT.newCall(request).execute()) {
            ResponseBody respBody = response.body();
            return respBody != null ? respBody.string() : null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
