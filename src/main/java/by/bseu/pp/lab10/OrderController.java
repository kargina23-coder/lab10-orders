package by.bseu.pp.lab10;

import java.net.URI;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
 private final OrderService service;

 public OrderController(OrderService service) {
  this.service = service;
 }

 @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
 public ResponseEntity<OrderResponse> place(@Valid @RequestBody OrderRequest request) {
  OrderResponse result = service.place(request);
  URI location = URI.create("/api/orders/" + result.id());
  return ResponseEntity.created(location).body(result);
 }

 @GetMapping("/{id}")
 public OrderResponse get(@PathVariable long id) {
  return service.get(id);
 }

 @PostMapping("/{id}/cancel")
 public OrderResponse cancel(@PathVariable long id) {
  return service.cancel(id);
 }

 @GetMapping(value = "/{id}/export", produces = "text/csv")
 public ResponseEntity<String> export(@PathVariable long id) {
  return ResponseEntity.ok()
          .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"order-" + id + ".csv\"")
          .body(service.export(id));
 }
}
