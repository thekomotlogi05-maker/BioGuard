
package org.example.bioguard.controller;

import org.example.bioguard.entity.DuressEvent;
import org.example.bioguard.service.DuressEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/duress-events")
public class DuressAdminController {

    private final DuressEventService duressEventService;

    public DuressAdminController(
            DuressEventService duressEventService
    ) {
        this.duressEventService = duressEventService;
    }

    @GetMapping
    public ResponseEntity<List<DuressEvent>> getAllDuressEvents() {

        return ResponseEntity.ok(
                duressEventService.getAllDuressEvents()
        );
    }
}

