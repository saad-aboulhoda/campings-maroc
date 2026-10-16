package ma.aboulhoda.campings.paymentservice.payment;

import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.paymentservice.payment.converter.PaymentConverter;
import ma.aboulhoda.campings.paymentservice.payment.dto.request.PaymentCreateRequestDto;
import ma.aboulhoda.campings.paymentservice.payment.dto.response.PaymentDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
public class PaymentWeb {
    private final PaymentService paymentService;
    private final PaymentConverter paymentConverter;

    /**
     * Pays a pending reservation. The response is 200 with status FAILED when the provider declines,
     * so the client can show the reason and retry with a new idempotency key.
     */
    @PostMapping
    public Result<PaymentDto> pay(@RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey,
                                  @Valid @RequestBody PaymentCreateRequestDto dto) {
        Payment payment = paymentService.pay(dto.getReservationId(), dto.getMethod(), dto.getPaymentToken(), idempotencyKey);
        return Result.success(paymentConverter.convert(payment));
    }

    @GetMapping
    public Result<List<PaymentDto>> forReservation(@RequestParam String reservationId) {
        return Result.success(paymentService.findMineForReservation(reservationId).stream().map(paymentConverter::convert).toList());
    }

    @GetMapping("/{id}")
    public Result<PaymentDto> findById(@PathVariable String id) {
        return Result.success(paymentConverter.convert(paymentService.findMine(id)));
    }
}
