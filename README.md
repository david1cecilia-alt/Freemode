# Freemode

Aplicación de escritorio (JavaFX) para restaurantes de comida rápida: el cliente pide por voz en un quiosco y el cocinero lleva los pedidos y las recetas con voz y gestos.

Proyecto integrador de Desarrollo de Interfaces · 2º DAM · David Cecilia.

## Estado

| Parte | Estado |
|---|---|
| Modelo de la carta (`Plato`, `Paso`) | Hecho |
| Modelo de pedidos (`Pedido`, `LineaPedido`, `EstadoPedido`) y guardado en JSON | Hecho |
| Informe "Resumen del día" (JasperReports, PDF) | Hecho |
| Quiosco y pantallas de cocina | Pendiente |
| Voz (Vosk) y gestos (MediaPipe) | Pendiente |

## Requisitos

- Java 21
- Maven

## Cómo ejecutarlo

```bash
mvn test              # pruebas
mvn javafx:run        # abre la ventana de prueba con el botón "Informes"
mvn compile exec:java # genera informes/resumen_2026-12-12.pdf con los datos de ejemplo
```

Para probar la pantalla de informes con datos, copia `src/main/resources/datos/pedidos_ejemplo.json` a `datos/pedidos.json` (en la raíz del proyecto) y elige el 12/12/2026 o el 13/12/2026.

## Estructura

```
src/main/java/com/freemode/
├── app/            Lanzador y App (arranque de JavaFX)
├── modelo/         Plato, Paso, Pedido, LineaPedido, EstadoPedido
├── datos/          PedidoRepositorio (lee y guarda pedidos.json con Gson)
├── informes/       FilaInforme e InformeServicio (JasperReports)
├── controladores/  PrincipalController, InformeController
└── demo/           GenerarInformeDemo (genera un PDF sin abrir la interfaz)

src/main/resources/
├── vistas/         principal.fxml, informe.fxml
├── informes/       resumen_dia.jrxml (plantilla del informe)
└── datos/          pedidos_ejemplo.json
```

## Tecnologías

Java 21 · JavaFX 21 · Maven · Gson · JasperReports 6.21 · JUnit 5
