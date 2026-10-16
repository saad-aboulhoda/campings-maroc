package ma.aboulhoda.campings.paymentservice.payment.converter;

import ma.aboulhoda.campings.paymentservice.payment.Payment;
import ma.aboulhoda.campings.paymentservice.payment.dto.response.PaymentDto;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class PaymentConverter {

    public PaymentDto convert(Payment payment) {
        PaymentDto dto = new PaymentDto();
        BeanUtils.copyProperties(payment, dto);
        return dto;
    }
}
