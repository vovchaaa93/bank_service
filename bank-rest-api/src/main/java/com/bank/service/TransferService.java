package com.bank.service;

import com.bank.dto.TransferRequest;
import com.bank.entity.Card;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.TransferException;
import com.bank.repository.CardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {
    private final CardRepository cardRepository;
    private final CardService cardService;

    public TransferService(CardRepository cardRepository, CardService cardService) {
        this.cardRepository = cardRepository;
        this.cardService = cardService;
    }

    @Transactional
    public void transferBetweenOwnCards(Long userId, TransferRequest transferRequest) {
        Card fromCard = cardService.getCardByNumber(transferRequest.getFromCardNumber());
        Card toCard = cardService.getCardByNumber(transferRequest.getToCardNumber());

        if (!fromCard.getUser().getId().equals(userId) || !toCard.getUser().getId().equals(userId)) {
            throw new TransferException("Both cards must belong to the same user");
        }

        if (fromCard.getId().equals(toCard.getId())) {
            throw new TransferException("Cannot transfer to the same card");
        }

        if (fromCard.getStatus() != Card.CardStatus.ACTIVE) {
            throw new TransferException("Source card is not active");
        }

        if (toCard.getStatus() != Card.CardStatus.ACTIVE) {
            throw new TransferException("Destination card is not active");
        }

        BigDecimal amount = transferRequest.getAmount();
        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds on source card");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);
    }
}