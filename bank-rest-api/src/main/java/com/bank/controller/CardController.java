package com.bank.controller;

import com.bank.dto.CardRequest;
import com.bank.dto.CardResponse;
import com.bank.entity.Card;
import com.bank.security.UserPrincipal;
import com.bank.service.CardService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CardController {
    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping("/admin/cards")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<CardResponse>> getAllCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        Page<Card> cards = cardService.getAllCards(pageable);

        Page<CardResponse> response = cards.map(this::convertToResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/cards")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Page<CardResponse>> getUserCards(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(required = false) String search) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        Page<Card> cards;

        if (search != null && !search.trim().isEmpty()) {
            cards = cardService.getUserCardsWithSearch(userPrincipal.getId(), search.trim(), pageable);
        } else {
            cards = cardService.getUserCards(userPrincipal.getId(), pageable);
        }

        Page<CardResponse> response = cards.map(this::convertToResponse);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/cards")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponse> createCard(@Valid @RequestBody CardRequest cardRequest) {
        Card card = cardService.createCard(cardRequest);
        return ResponseEntity.ok(convertToResponse(card));
    }

    @PutMapping("/admin/cards/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponse> updateCard(@PathVariable Long id,
                                                   @Valid @RequestBody CardRequest cardRequest) {
        Card card = cardService.updateCard(id, cardRequest);
        return ResponseEntity.ok(convertToResponse(card));
    }

    @DeleteMapping("/admin/cards/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/admin/cards/{id}/block")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponse> blockCard(@PathVariable Long id) {
        Card card = cardService.blockCard(id);
        return ResponseEntity.ok(convertToResponse(card));
    }

    @PostMapping("/admin/cards/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponse> activateCard(@PathVariable Long id) {
        Card card = cardService.activateCard(id);
        return ResponseEntity.ok(convertToResponse(card));
    }

    @PostMapping("/user/cards/{id}/request-block")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> requestBlockCard(@PathVariable Long id,
                                              @AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ResponseEntity.ok("Block request submitted for review");
    }

    private CardResponse convertToResponse(Card card) {
        CardResponse response = new CardResponse();
        response.setId(card.getId());
        response.setCardNumber(card.getCardNumber());
        response.setCardHolder(card.getCardHolder());
        response.setExpirationDate(card.getExpirationDate());
        response.setStatus(card.getStatus());
        response.setBalance(card.getBalance());
        response.setUserId(card.getUser().getId());
        return response;
    }
}