package com.bank.controller;

import com.bank.dto.TransferRequest;
import com.bank.security.UserPrincipal;
import com.bank.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/transfers")
public class TransferController {
    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> transferBetweenOwnCards(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody TransferRequest transferRequest) {

        transferService.transferBetweenOwnCards(userPrincipal.getId(), transferRequest);
        return ResponseEntity.ok("Transfer completed successfully");
    }
}