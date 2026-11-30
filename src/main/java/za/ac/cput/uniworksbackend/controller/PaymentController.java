package za.ac.cput.uniworksbackend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.uniworksbackend.dto.Dtos.CheckoutRequest;
import za.ac.cput.uniworksbackend.dto.Dtos.CheckoutResponse;
import za.ac.cput.uniworksbackend.dto.Dtos.PaymentDto;
import za.ac.cput.uniworksbackend.payfast.PayFastItnService;
import za.ac.cput.uniworksbackend.security.AuthContext;
import za.ac.cput.uniworksbackend.service.PaymentService;

import java.util.List;

@RestController
@RequestMapping("/uniworks/payment")
public class PaymentController {

    private final PaymentService service;
    private final PayFastItnService itn;

    public PaymentController(PaymentService service, PayFastItnService itn) {
        this.service = service;
        this.itn = itn;
    }

    /**
     * Client starts paying a job fee. The response holds the PayFast URL and the signed fields:
     * the frontend builds a hidden form with them and submits it, which sends the client to PayFast.
     */
    @PostMapping("/checkout")
    public CheckoutResponse checkout(@Valid @RequestBody CheckoutRequest request) {
        return service.startCheckout(request, AuthContext.require());
    }

    @GetMapping("/mine")
    public List<PaymentDto> mine() {
        return service.mine(AuthContext.require());
    }

    /** The return page polls this until the status is PAID (the ITN can arrive a moment after the redirect). */
    @GetMapping("/{reference}")
    public PaymentDto get(@PathVariable String reference) {
        return service.get(reference, AuthContext.require());
    }

    /**
     * PayFast calls this server-to-server (public - no login token). It always answers 200 for a
     * well-formed call, whether or not we accepted it, so PayFast does not keep retrying forgeries.
     */
    @PostMapping(value = "/payfast/notify", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<Void> notifyFromPayFast(@RequestBody String body, HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        String ip = (forwarded != null && !forwarded.isBlank())
                ? forwarded.split(",")[0].trim()
                : request.getRemoteAddr();
        itn.handle(body, ip);
        return ResponseEntity.ok().build();
    }

    /** Sandbox only, admin only: pretend PayFast confirmed this payment. */
    @PostMapping("/{reference}/simulate-paid")
    public PaymentDto simulatePaid(@PathVariable String reference) {
        return service.simulatePaid(reference, AuthContext.require());
    }
}
