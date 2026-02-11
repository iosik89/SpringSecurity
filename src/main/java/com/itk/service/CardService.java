package com.itk.service;

import com.itk.exceptions.AdminCardCreationException;
import com.itk.exceptions.DuplicateCardException;
import com.itk.model.dto.CardDto;
import com.itk.model.entities.Card;
import com.itk.model.entities.User;
import com.itk.model.entities.User.Role;
import com.itk.model.repository.CardRepository;
import com.itk.model.repository.UserRepository;
import com.itk.util.CardUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    @Transactional
    public CardDto createCard(CardDto dto) {
        // 1. Поиск пользователя
        User user = findUserForCard(dto);

        // 2. Валидация роли
        if (user.getRole() == Role.SUPER_ADMIN) {
            throw new AdminCardCreationException("Создание карт для администратора запрещено");
        }

        // 3. Работа с чувствительными данными (PAN)
        String rawPan = dto.getPan();
        String panHash = CardUtil.hashPan(rawPan);

        if (cardRepository.existsByPanHash(panHash)) {
            throw new DuplicateCardException("Карта с таким PAN уже существует");
        }

        // 4. Сборка сущности
        Card card = new Card();
        card.setPan(rawPan);
        card.setPanHash(panHash);
        card.setLast4(CardUtil.getLast4(rawPan));
        card.setHolderName(dto.getHolderName());
        card.setExpirationDate(dto.getExpirationDate());
        card.setStatus(dto.getStatus());
        card.setBalance(dto.getBalance());
        card.setUser(user);

        cardRepository.saveAndFlush(card);

        CardDto response = new CardDto();
        response.setId(card.getId());
        response.setHolderName(card.getHolderName());
        response.setLast4(card.getLast4());
        response.setPan(CardUtil.maskCardNumber(rawPan));
        response.setBalance(card.getBalance());
        response.setStatus(card.getStatus());
        response.setExpirationDate(card.getExpirationDate());
        response.setUser(card.getUser());

        return response;
    }

    // Показать все карты (только SUPER_ADMIN)
    @Transactional(readOnly = true)
    public List<Card> getAllCards() {
        return cardRepository.findAll();
    }

    // Удаление карты (только SUPER_ADMIN)
    @Transactional
    public void deleteCard(Long cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new RuntimeException("Карта не найдена");
        }
        cardRepository.deleteById(cardId);
    }

    // Перевод между картами (USER)
    @Transactional
    public void transfer(String fromPan, String toPan, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new RuntimeException("Сумма должна быть > 0");

        Card sourceCard = cardRepository.findByPanHash(CardUtil.hashPan(fromPan))
                .orElseThrow(() -> new RuntimeException("Карта отправителя не найдена"));
        Card targetCard = cardRepository.findByPanHash(CardUtil.hashPan(toPan))
                .orElseThrow(() -> new RuntimeException("Карта получателя не найдена"));

        if (sourceCard.getBalance().compareTo(amount) < 0) throw new RuntimeException("Недостаточно средств");

        sourceCard.setBalance(sourceCard.getBalance().subtract(amount));
        targetCard.setBalance(targetCard.getBalance().add(amount));

        cardRepository.save(sourceCard);
        cardRepository.save(targetCard);
    }

    // ДЛЯ МОДЕРАТОРА: Блокировка/Активация карты
    @Transactional
    public void updateCardStatus(Long cardId, Card.CardStatus newStatus) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));
        card.setStatus(newStatus);
        cardRepository.save(card);
    }

    //поиск владельца карты
    private User findUserForCard(CardDto dto) {
        if (dto.getUser().getId() != null && dto.getUser().getId() > 0) {
            User user = userRepository.findById(dto.getUser().getId())
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            if (dto.getHolderName() == null || dto.getHolderName().isBlank()) {
                dto.setHolderName(user.getUsername());
            }
            return user;
        } else if (dto.getHolderName() != null && !dto.getHolderName().isBlank()) {
            return userRepository.findByUsername(dto.getHolderName())
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        }
        throw new RuntimeException("Необходимо указать либо userId, либо holderName");
    }
}
