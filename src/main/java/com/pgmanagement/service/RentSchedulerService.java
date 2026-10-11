package com.pgmanagement.service;

import com.pgmanagement.entity.Rent;
import com.pgmanagement.repository.HostelRepository;
import com.pgmanagement.repository.RentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RentSchedulerService {

    private final RentRepository rentRepository;
    private final RentService rentService;
    private final HostelRepository hostelRepository;

    /**
     * Runs every day at 1:00 AM.
     *
     * Generates rent for the current month.
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void generateMonthlyRentAutomatically() {

        LocalDate today = LocalDate.now();

        var hostels = hostelRepository.findAll();

        for (var hostel : hostels) {

            try {

                rentService.generateMonthlyRent(
                        hostel.getId(),
                        java.time.YearMonth.from(today));

                log.info(
                        "Rent generated for hostel ID: {}",
                        hostel.getId());

            } catch (Exception exception) {

                log.error(
                        "Failed to generate rent for hostel ID: {}",
                        hostel.getId(),
                        exception);
            }
        }
    }

    /**
     * Runs every day at 2:00 AM.
     *
     * Marks pending rents as overdue after their due date.
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void markOverdueRents() {

        LocalDate today = LocalDate.now();

        List<Rent> pendingRents = rentRepository.findByStatus(
                Rent.RentStatus.PENDING);

        int updatedCount = 0;

        for (Rent rent : pendingRents) {

            if (rent.getDueDate() != null &&
                    rent.getDueDate().isBefore(today)) {

                rent.setStatus(
                        Rent.RentStatus.OVERDUE);

                updatedCount++;
            }
        }

        rentRepository.saveAll(pendingRents);

        log.info(
                "Marked {} rents as overdue",
                updatedCount);
    }
}