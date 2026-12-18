package by.bseu.pp.lab10;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Эти два теста нужно написать самостоятельно. Контекст Spring здесь не нужен. */
class StudentUnitTest {

 @Test
 void totalIncludesQuantity() {
  OrderCalculator calculator = new OrderCalculator();
  List<OrderLine> items = List.of(
          new OrderLine(1L, "PEN-001", "Ручка", new BigDecimal("2.50"), 3),
          new OrderLine(2L, "BOOK-001", "Блокнот", new BigDecimal("7.90"), 2)
  );

  BigDecimal actual = calculator.total(items);
  BigDecimal expected = new BigDecimal("23.30");

  assertEquals(0, expected.compareTo(actual), "Ожидалась сумма 23.30, но получено: " + actual);
 }

 @Test
 void csvEscapesSpecialCharacters() {
  OrderCsvExporter exporter = new OrderCsvExporter();
  OrderLine line = new OrderLine(
          1L,
          "SET-01",
          "Набор, \"Подарок\"\nХит",
          new BigDecimal("10.00"),
          2
  );
  OrderResponse order = new OrderResponse(7L, "CONFIRMED", new BigDecimal("20.00"), List.of(line));

  String actual = exporter.export(order);
  String expected = "orderId,status,productId,sku,name,unitPrice,quantity,lineTotal\r\n"
          + "7,CONFIRMED,1,SET-01,\"Набор, \"\"Подарок\"\"\nХит\",10.00,2,20.00\r\n";

  assertEquals(expected, actual);
 }
}
