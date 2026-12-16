package com.freemode.datos;

import com.freemode.modelo.Pedido;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Lee y guarda el historial de pedidos en un archivo JSON. */
public class PedidoRepositorio {

    private static final Type TIPO_LISTA = new TypeToken<List<Pedido>>() {}.getType();

    private final Path archivo;
    private final Gson gson;

    public PedidoRepositorio(Path archivo) {
        this.archivo = archivo;
        // Gson no sabe convertir LocalDateTime, así que le enseño: se guarda como texto ISO (2026-12-12T13:05)
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new FechaAdapter())
                .setPrettyPrinting()
                .create();
    }

    public List<Pedido> cargar() throws IOException {
        if (!Files.exists(archivo)) {
            return new ArrayList<>();
        }
        try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            return leer(lector);
        }
    }

    /** Lee desde cualquier Reader (lo uso también para cargar el JSON de ejemplo desde resources). */
    public List<Pedido> leer(Reader lector) {
        List<Pedido> pedidos = gson.fromJson(lector, TIPO_LISTA);
        return (pedidos != null) ? pedidos : new ArrayList<>();
    }

    public void guardar(List<Pedido> pedidos) throws IOException {
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }
        try (Writer escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            gson.toJson(pedidos, TIPO_LISTA, escritor);
        }
    }

    private static class FechaAdapter extends TypeAdapter<LocalDateTime> {
        @Override
        public void write(JsonWriter out, LocalDateTime valor) throws IOException {
            if (valor == null) {
                out.nullValue();
            } else {
                out.value(valor.toString());
            }
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            return LocalDateTime.parse(in.nextString());
        }
    }
}
