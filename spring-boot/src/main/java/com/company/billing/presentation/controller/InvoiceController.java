package com.company.billing.presentation.controller;

import com.company.billing.application.dto.InvoiceDTO;
import com.company.billing.application.usecase.CreateInvoiceUseCase;
import com.company.billing.presentation.mapper.InvoiceWebMapper;
import com.company.billing.presentation.request.CreateInvoiceRequest;
import com.company.billing.presentation.response.InvoiceResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Point d'entree HTTP. Ne fait que : valider la requete (via @Valid), la traduire
 * en Command, appeler le Use Case, traduire le resultat en Response. Aucune
 * regle metier ne doit jamais apparaitre ici.
 */
@RestController
@RequestMapping("/api/billing/invoices")
public class InvoiceController {

    private final CreateInvoiceUseCase createInvoiceUseCase;

    public InvoiceController(CreateInvoiceUseCase createInvoiceUseCase) {
        this.createInvoiceUseCase = createInvoiceUseCase;
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> create(@Valid @RequestBody CreateInvoiceRequest request) {
        InvoiceDTO dto = createInvoiceUseCase.execute(InvoiceWebMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(InvoiceResponse.fromDTO(dto));
    }
}
