package br.com.alura.literalura.service;

import org.springframework.stereotype.Component;

import java.net.http.HttpClient;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class ConsumoAPI {

    public String obterDados(String url) {

        HttpClient client = HttpClient.newHttpClient();


        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        HttpResponse<String> response = null;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException("Erro de E/S ao obter dados da API", e);
        } catch (InterruptedException e) {
            throw new RuntimeException("A requisição foi interrompida", e);
        }

        String json = response.body();
        return json;
    }
}

