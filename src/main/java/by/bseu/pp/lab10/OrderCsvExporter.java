package by.bseu.pp.lab10;

import org.springframework.stereotype.Component;

@Component
public class OrderCsvExporter {
 public String export(OrderResponse order) {
  StringBuilder out = new StringBuilder("orderId,status,productId,sku,name,unitPrice,quantity,lineTotal\r\n");
  for (OrderLine line : order.items()) {
   out.append(order.id()).append(',').append(order.status()).append(',').append(line.productId()).append(',')
           .append(escape(line.sku())).append(',').append(escape(line.name())).append(',')
           .append(line.unitPrice().toPlainString()).append(',').append(line.quantity()).append(',')
           .append(line.lineTotal().toPlainString()).append("\r\n");
  }
  return out.toString();
 }

 String escape(String value) {
  if (value == null) {
   return "";
  }
  boolean needsQuotes = value.indexOf(',') >= 0
          || value.indexOf('"') >= 0
          || value.indexOf('\r') >= 0
          || value.indexOf('\n') >= 0;
  if (!needsQuotes) {
   return value;
  }
  return "\"" + value.replace("\"", "\"\"") + "\"";
 }
}
