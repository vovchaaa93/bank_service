package com.bank.dto;

import com.bank.entity.Card;
import com.bank.util.CardNumberMasker;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CardResponse {
    private Long id;
    private String cardNumber;
    private String cardHolder;
    private LocalDate expirationDate;
    private Card.CardStatus status;
    private BigDecimal balance;
    private Long userId;

    public void setCardNumber(String cardNumber) {
        this.cardNumber = CardNumberMasker.maskCardNumber(cardNumber);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Card.CardStatus getStatus() {
        return status;
    }

    public void setStatus(Card.CardStatus status) {
        this.status = status;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public String getCardHolder() {
        return cardHolder;
    }

    public void setCardHolder(String cardHolder) {
        this.cardHolder = cardHolder;
    }

    public String getCardNumber() {
        return cardNumber;
    }
}