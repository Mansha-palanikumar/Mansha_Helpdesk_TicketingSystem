package com.helpdesk.ticketing.controller;

import com.helpdesk.ticketing.dto.CommentDto;
import com.helpdesk.ticketing.dto.TicketDto;
import com.helpdesk.ticketing.entity.User;
import com.helpdesk.ticketing.entity.enums.Role;
import com.helpdesk.ticketing.repository.UserRepository;
import com.helpdesk.ticketing.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_SUPPORT_AGENT') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<TicketDto> createTicket(@RequestBody TicketDto ticketDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        TicketDto createdTicket = ticketService.createTicket(ticketDto, currentUsername);
        return ResponseEntity.ok(createdTicket);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_SUPPORT_AGENT') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<TicketDto>> getAllTickets() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();
        User user = userRepository.findByUsername(currentUsername).orElseThrow();

        if (user.getRole() == Role.ROLE_ADMIN) {
            return ResponseEntity.ok(ticketService.getAllTickets());
        } else if (user.getRole() == Role.ROLE_SUPPORT_AGENT) {
            return ResponseEntity.ok(ticketService.getTicketsByAgentId(user.getId()));
        } else {
            return ResponseEntity.ok(ticketService.getTicketsByUserId(user.getId()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_SUPPORT_AGENT') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<TicketDto> getTicketById(@PathVariable Long id) {
        // In a real app, check if user has permission to view this specific ticket
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_SUPPORT_AGENT') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<TicketDto> updateTicket(@PathVariable Long id, @RequestBody TicketDto ticketDto) {
        return ResponseEntity.ok(ticketService.updateTicket(id, ticketDto));
    }

    @PostMapping("/{id}/comments")
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_SUPPORT_AGENT') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> addComment(@PathVariable Long id, @RequestBody CommentDto commentDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        ticketService.addComment(id, commentDto, currentUsername);
        return ResponseEntity.ok("Comment added successfully");
    }
}
