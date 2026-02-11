package com.itk.controllers;

import com.itk.model.dto.CardDto;
import com.itk.model.entities.Card;
import com.itk.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    // Создание карты (SUPER_ADMIN)
    @PostMapping("/create")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<CardDto> createCard(@RequestBody CardDto cardDto) {
        return ResponseEntity.ok(cardService.createCard(cardDto));
    }

    // Показать все карты (SUPER_ADMIN)
    @GetMapping("/all")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<Card>> getAllCards() {
        return ResponseEntity.ok(cardService.getAllCards());
    }

    // Удаление карты (SUPER_ADMIN)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<String> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.ok("Карта успешно удалена");
    }

    // Перевод между картами (USER)
    @PostMapping("/transfer")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> transfer(
            @RequestParam String fromPan,
            @RequestParam String toPan,
            @RequestParam BigDecimal amount) {
        cardService.transfer(fromPan, toPan, amount);
        return ResponseEntity.ok("Перевод выполнен успешно");
    }

    // Смена статуса карты (MODERATOR)
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<String> updateStatus(
            @PathVariable Long id,
            @RequestParam Card.CardStatus status) {
        cardService.updateCardStatus(id, status);
        return ResponseEntity.ok("Статус карты обновлен на " + status);
    }
}

