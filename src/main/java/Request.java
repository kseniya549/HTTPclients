import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class Request {
    private final String rawPath; // например, "/messages?last=10"
    private final String path;    // например, "/messages"
    private final List<NameValuePair> queryParams;

    public Request(String requestLine) {
        // requestLine: "GET /messages?last=10 HTTP/1.1"
        String[] parts = requestLine.split(" ");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid request line");
        }
        this.rawPath = parts[1];

        // Разделяем путь и query
        String pathAndQuery = this.rawPath;
        int queryStart = pathAndQuery.indexOf('?');
        if (queryStart != -1) {
            this.path = pathAndQuery.substring(0, queryStart);
            String query = pathAndQuery.substring(queryStart + 1);
            this.queryParams = URLEncodedUtils.parse(query, StandardCharsets.UTF_8);
        } else {
            this.path = pathAndQuery;
            this.queryParams = Collections.emptyList();
        }
    }

    public String getPath() {
        return path;
    }

    public String getQueryParam(String name) {
        return queryParams.stream()
                .filter(param -> param.getName().equals(name))
                .findFirst()
                .map(NameValuePair::getValue)
                .orElse(null);
    }

    public List<String> getQueryParamValues(String name) {
        return queryParams.stream()
                .filter(param -> param.getName().equals(name))
                .map(NameValuePair::getValue)
                .collect(Collectors.toList());
    }

    public List<NameValuePair> getQueryParams() {
        return new ArrayList<>(queryParams);
    }

    // Альтернатива: Map<String, List<String>>
    public Map<String, List<String>> getQueryParamsAsMap() {
        return queryParams.stream()
                .collect(Collectors.groupingBy(
                        NameValuePair::getName,
                        Collectors.mapping(NameValuePair::getValue, Collectors.toList())
                ));
    }
}
