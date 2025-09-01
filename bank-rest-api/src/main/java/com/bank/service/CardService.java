package com.bank.service;

import com.bank.dto.CardRequest;
import com.bank.entity.Card;
import com.bank.entity.User;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.CardRepository;
import com.bank.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class CardService {
    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    public CardService(CardRepository cardRepository, UserRepository userRepository) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<Card> getAllCards(Pageable pageable) {
        return cardRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Card> getUserCards(Long userId, Pageable pageable) {
        return cardRepository.findByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Card> getUserCardsWithSearch(Long userId, String search, Pageable pageable) {
        return cardRepository.findByUserIdAndSearch(userId, search, pageable);
    }

    @Transactional(readOnly = true)
    public Card getCardById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Card getCardByNumber(String cardNumber) {
        return cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with number: " + cardNumber));
    }

    @Transactional
    public Card createCard(CardRequest cardRequest) {
        if (cardRepository.existsByCardNumber(cardRequest.getCardNumber())) {
            throw new RuntimeException("Card number already exists");
        }

        User user = userRepository.findById(cardRequest.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + cardRequest.getUserId()));

        Card card = new Card();
        card.setCardNumber(cardRequest.getCardNumber());
        card.setCardHolder(cardRequest.getCardHolder());
        card.setExpirationDate(cardRequest.getExpirationDate());
        card.setStatus(cardRequest.getStatus() != null ? cardRequest.getStatus() : Card.CardStatus.ACTIVE);
        card.setBalance(cardRequest.getBalance() != null ? cardRequest.getBalance() : BigDecimal.ZERO);
        card.setUser(user);

        return cardRepository.save(card);
    }

    @Transactional
    public Card updateCard(Long id, CardRequest cardRequest) {
        Card card = getCardById(id);

        if (cardRequest.getCardHolder() != null) {
            card.setCardHolder(cardRequest.getCardHolder());
        }
        if (cardRequest.getExpirationDate() != null) {
            card.setExpirationDate(cardRequest.getExpirationDate());
        }
        if (cardRequest.getStatus() != null) {
            card.setStatus(cardRequest.getStatus());
        }
        if (cardRequest.getBalance() != null) {
            card.setBalance(cardRequest.getBalance());
        }

        return cardRepository.save(card);
    }

    @Transactional
    public void deleteCard(Long id) {
        Card card = getCardById(id);
        cardRepository.delete(card);
    }

    @Transactional
    public Card blockCard(Long id) {
        Card card = getCardById(id);
        card.setStatus(Card.CardStatus.BLOCKED);
        return cardRepository.save(card);
    }

    @Transactional
    public Card activateCard(Long id) {
        Card card = getCardById(id);

        if (card.getExpirationDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Cannot activate expired card");
        }

        card.setStatus(Card.CardStatus.ACTIVE);
        return cardRepository.save(card);
    }

    @Transactional(readOnly = true)
    public List<Card> getUserCardsForTransfer(Long userId) {
        return cardRepository.findByUserId(userId);
    }
}