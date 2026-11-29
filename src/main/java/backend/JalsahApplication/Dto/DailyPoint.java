package backend.JalsahApplication.Dto;


import java.math.BigDecimal;

public record DailyPoint(
        String date,
        BigDecimal amount
){
}
