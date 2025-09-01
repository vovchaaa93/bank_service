package com.bank.repository;

import com.bank.entity.Card;
import com.bank.entity.Card.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findByCardNumber(String cardNumber);

    Page<Card> findByUserId(Long userId, Pageable pageable);

    Page<Card> findByUserIdAndStatus(Long userId, CardStatus status, Pageable pageable);

    @Query("SELECT c FROM Card c WHERE c.user.id = :userId AND " +
            "(LOWER(c.cardHolder) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "c.cardNumber LIKE CONCAT('%', :search, '%'))")
    Page<Card> findByUserIdAndSearch(@Param("userId") Long userId,
                                     @Param("search") String search,
                                     Pageable pageable);

    List<Card> findByUserId(Long userId);

    boolean existsByCardNumber(String cardNumber);
}