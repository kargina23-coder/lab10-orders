package by.bseu.pp.lab10;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderService {
 private final ProductRepository products;
 private final OrderRepository orders;
 private final OrderCalculator calculator;
 private final OrderCsvExporter exporter;

 public OrderService(ProductRepository products, OrderRepository orders, OrderCalculator calculator, OrderCsvExporter exporter) {
  this.products = products;
  this.orders = orders;
  this.calculator = calculator;
  this.exporter = exporter;
 }

 @Transactional(readOnly = true)
 public OrderResponse get(long id) {
  return orders.findById(id).orElseThrow(() -> new NotFoundException("Заказ " + id + " не найден"));
 }

 public OrderResponse place(OrderRequest request) {
  Set<Long> seenIds = new HashSet<>();
  List<OrderLine> lines = new ArrayList<>();

  for (OrderItemRequest item : request.items()) {
   long productId = item.productId();
   if (!seenIds.add(productId)) {
    throw new ConflictException("Повтор товара с id=" + productId + " в одном заказе");
   }
   Product product = products.findById(productId)
           .orElseThrow(() -> new NotFoundException(productId));
   lines.add(new OrderLine(product.id(), product.sku(), product.name(), product.price(), item.quantity()));
  }

  BigDecimal total = calculator.total(lines);
  long orderId = orders.insert(total);

  for (OrderLine line : lines) {
   if (!products.changeStock(line.productId(), -line.quantity())) {
    throw new ConflictException("Недостаточно товара с id=" + line.productId());
   }
   orders.insertLine(orderId, line);
  }

  return get(orderId);
 }

 public OrderResponse cancel(long id) {
  OrderResponse order = get(id);
  if (!orders.markCancelled(id)) {
   throw new ConflictException("Нельзя отменить заказ в статусе " + order.status());
  }
  for (OrderLine line : order.items()) {
   if (!products.changeStock(line.productId(), line.quantity())) {
    throw new ConflictException("Превышен допустимый остаток при возврате товара id=" + line.productId());
   }
  }
  return get(id);
 }

 @Transactional(readOnly = true)
 public String export(long id) {
  return exporter.export(get(id));
 }
}
