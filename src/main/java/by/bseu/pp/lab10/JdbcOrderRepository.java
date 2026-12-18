package by.bseu.pp.lab10;

import java.util.*;
import java.math.BigDecimal;
import java.sql.Statement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcOrderRepository implements OrderRepository {
 private final JdbcTemplate jdbc;

 public JdbcOrderRepository(JdbcTemplate jdbc) {
  this.jdbc = jdbc;
 }

 public long insert(BigDecimal total) {
  var keys = new GeneratedKeyHolder();
  jdbc.update(c -> {
   var ps = c.prepareStatement("INSERT INTO customer_orders(status,total) VALUES('CONFIRMED',?)", Statement.RETURN_GENERATED_KEYS);
   ps.setBigDecimal(1, total);
   return ps;
  }, keys);
  if (keys.getKey() == null) throw new IllegalStateException("Не получен ID заказа");
  return keys.getKey().longValue();
 }

 public void insertLine(long id, OrderLine l) {
  jdbc.update("INSERT INTO order_items(order_id,product_id,sku,name,unit_price,quantity) VALUES(?,?,?,?,?,?)",
          id, l.productId(), l.sku(), l.name(), l.unitPrice(), l.quantity());
 }

 public Optional<OrderResponse> findById(long id) {
  var lines = jdbc.query("SELECT * FROM order_items WHERE order_id=? ORDER BY product_id",
          (r, n) -> new OrderLine(r.getLong("product_id"), r.getString("sku"), r.getString("name"), r.getBigDecimal("unit_price"), r.getInt("quantity")), id);
  return jdbc.query("SELECT * FROM customer_orders WHERE id=?",
          (r, n) -> new OrderResponse(r.getLong("id"), r.getString("status"), r.getBigDecimal("total"), lines), id).stream().findFirst();
 }

 public boolean markCancelled(long id) {
  return jdbc.update("UPDATE customer_orders SET status='CANCELLED' WHERE id=? AND status='CONFIRMED'", id) == 1;
 }
}
