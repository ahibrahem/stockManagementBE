package com.stock.service;

import com.stock.model.Item;
import com.stock.model.Reservation;
import com.stock.repository.ItemRepository;
import com.stock.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ItemRepository itemRepository;
    private final ItemService itemService;

    @Transactional
    public Reservation createReservation(Long itemId, String reservedBy, int quantity, String notes) {
        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new RuntimeException("Item not found with id: " + itemId));

        if (item.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock. Available: " + item.getQuantity());
        }

        // Reduce stock
        item.setQuantity(item.getQuantity() - quantity);
        itemRepository.save(item);

        Reservation reservation = Reservation.builder()
            .item(item)
            .reservedBy(reservedBy)
            .reservedQuantity(quantity)
            .notes(notes)
            .status(Reservation.ReservationStatus.ACTIVE)
            .build();

        return reservationRepository.save(reservation);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Optional<Reservation> getReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    public List<Reservation> getReservationsByItem(Long itemId) {
        return reservationRepository.findByItemId(itemId);
    }

    @Transactional
    public Optional<Reservation> cancelReservation(Long id) {
        return reservationRepository.findById(id).map(res -> {
            if (res.getStatus() == Reservation.ReservationStatus.ACTIVE) {
                // Restore stock
                Item item = res.getItem();
                item.setQuantity(item.getQuantity() + res.getReservedQuantity());
                itemRepository.save(item);
                res.setStatus(Reservation.ReservationStatus.CANCELLED);
                return reservationRepository.save(res);
            }
            return res;
        });
    }
}
