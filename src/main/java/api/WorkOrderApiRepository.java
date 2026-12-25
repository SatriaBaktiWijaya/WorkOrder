package api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.WorkOrder;
import repository.IWorkOrderRepository;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collections;
import java.util.List;

/**
 * Implementasi IWorkOrderRepository menggunakan Java HttpClient (Pure Frontend).
 * Menggantikan akses JDBC langsung pada Modul 8 tanpa mengubah WorkOrderController (prinsip DIP & OCP).
 */
public class WorkOrderApiRepository implements IWorkOrderRepository {

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private String userRole = "ADMIN";

    public WorkOrderApiRepository(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    @Override
    public boolean insert(WorkOrder wo) {
        try {
            String json = objectMapper.writeValueAsString(wo);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/work-orders"))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 201 || response.statusCode() == 200;
        } catch (Exception e) {
            System.err.println("Gagal POST /api/work-orders: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<WorkOrder> getAll() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/work-orders"))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), new TypeReference<>() {});
            }
        } catch (Exception e) {
            System.err.println("Gagal GET /api/work-orders: " + e.getMessage());
        }
        return Collections.emptyList();
    }

    @Override
    public WorkOrder getById(String id) {
        try {
            String encoded = URLEncoder.encode(id, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/work-orders/" + encoded))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), WorkOrder.class);
            }
        } catch (Exception e) {
            System.err.println("Gagal GET /api/work-orders/" + id + ": " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean update(WorkOrder wo) {
        try {
            String encoded = URLEncoder.encode(wo.getId(), StandardCharsets.UTF_8);
            String json = objectMapper.writeValueAsString(wo);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/work-orders/" + encoded))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            System.err.println("Gagal PUT /api/work-orders/" + wo.getId() + ": " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(String id) {
        try {
            String encoded = URLEncoder.encode(id, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/work-orders/" + encoded))
                    .header("X-User-Role", userRole != null ? userRole : "")
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 204 || response.statusCode() == 200;
        } catch (Exception e) {
            System.err.println("Gagal DELETE /api/work-orders/" + id + ": " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<WorkOrder> search(String keyword) {
        try {
            String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/work-orders/search?keyword=" + encoded))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), new TypeReference<>() {});
            }
        } catch (Exception e) {
            System.err.println("Gagal GET /api/work-orders/search: " + e.getMessage());
        }
        return Collections.emptyList();
    }

    @Override
    public String generateId() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/work-orders/next-id"))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode node = objectMapper.readTree(response.body());
                if (node.has("nextId")) {
                    return node.get("nextId").asText();
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal GET /api/work-orders/next-id: " + e.getMessage());
        }
        return "WO-001";
    }
}
