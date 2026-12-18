package by.bseu.pp.lab10;

import java.util.List;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class OrderCalculator {
 public BigDecimal total(List<OrderLine> items) {
  return items.stream()
          .map(OrderLine::lineTotal)
          .reduce(new BigDecimal("0.00"), BigDecimal::add);
 }
}
