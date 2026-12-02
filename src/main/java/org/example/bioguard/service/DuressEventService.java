
package org.example.bioguard.service;

import org.example.bioguard.entity.DuressEvent;
import org.example.bioguard.repository.DuressEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DuressEventService {

    private final DuressEventRepository duressEventRepository;

    public DuressEventService(
            DuressEventRepository duressEventRepository
    ) {
        this.duressEventRepository = duressEventRepository;
    }

    @Transactional
    public DuressEvent recordDuressEvent(UUID userId) {

        DuressEvent event = new DuressEvent(
                userId,
                "FLAGGED_FOR_REVIEW"
        );

        return duressEventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public List<DuressEvent> getUserDuressEvents(UUID userId) {

        return duressEventRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<DuressEvent> getAllDuressEvents() {

        return duressEventRepository.findAll();
    }
}
