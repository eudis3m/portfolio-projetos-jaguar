package br.com.portfolio.api;

import java.io.InputStream;
import java.util.Scanner;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;

@Path("/openapi.yaml")
public class OpenApiResource {
    @GET
    @Produces("application/yaml")
    public String specification() {
        InputStream stream = Thread.currentThread().getContextClassLoader().getResourceAsStream("openapi.yaml");
        if (stream == null) {
            return "openapi: 3.0.3\ninfo:\n  title: Portfolio API\n  version: unavailable\n";
        }
        Scanner scanner = new Scanner(stream, "UTF-8").useDelimiter("\\A");
        try {
            return scanner.hasNext() ? scanner.next() : "";
        } finally {
            scanner.close();
        }
    }
}

