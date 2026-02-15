package com.helpdesk.ticketing.service;

import com.helpdesk.ticketing.dto.CommentDto;
import com.helpdesk.ticketing.dto.TicketDto;
import com.helpdesk.ticketing.entity.Comment;
import com.helpdesk.ticketing.entity.Ticket;
import com.helpdesk.ticketing.entity.User;
import com.helpdesk.ticketing.entity.enums.Role;
import com.helpdesk.ticketing.entity.enums.Status;
import com.helpdesk.ticketing.repository.CommentRepository;
import com.helpdesk.ticketing.repository.TicketRepository;
import com.helpdesk.ticketing.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Transactional
    public TicketDto createTicket(TicketDto ticketDto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Ticket ticket = new Ticket();
        ticket.setTitle(ticketDto.getTitle());
        ticket.setDescription(ticketDto.getDescription());
        ticket.setPriority(ticketDto.getPriority());
        ticket.setCategory(ticketDto.getCategory());
        ticket.setStatus(Status.OPEN); // Default status
        ticket.setUser(user);

        Ticket savedTicket = ticketRepository.save(ticket);
        return mapToDto(savedTicket);
    }

    @Transactional(readOnly = true)
    public List<TicketDto> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TicketDto> getTicketsByUserId(Long userId) {
        return ticketRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TicketDto> getTicketsByAgentId(Long agentIdRequest) {
        return ticketRepository.findByAgentId(agentIdRequest).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TicketDto getTicketById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));
        return mapToDto(ticket);
    }

    @Transactional
    public TicketDto updateTicket(Long id, TicketDto ticketDto) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));

        if (ticketDto.getStatus() != null) {
            ticket.setStatus(ticketDto.getStatus());
        }
        if (ticketDto.getPriority() != null) {
            ticket.setPriority(ticketDto.getPriority());
        }

        // Agent assignment
        if (ticketDto.getAgentName() != null && !ticketDto.getAgentName().isEmpty()) {
            User agent = userRepository.findByUsername(ticketDto.getAgentName())
                    .orElseThrow(() -> new RuntimeException("Agent not found: " + ticketDto.getAgentName()));
            // Ideally check if user has AGENT role
            if (agent.getRole() != Role.ROLE_SUPPORT_AGENT && agent.getRole() != Role.ROLE_ADMIN) {
                throw new RuntimeException("User is not a support agent");
            }
            ticket.setAgent(agent);
        }

        Ticket updatedTicket = ticketRepository.save(ticket);
        return mapToDto(updatedTicket);
    }

    @Transactional
    public void addComment(Long ticketId, CommentDto commentDto, String username) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Comment comment = new Comment();
        comment.setContent(commentDto.getContent());
        comment.setTicket(ticket);
        comment.setUser(user);

        commentRepository.save(comment);
    }

    private TicketDto mapToDto(Ticket ticket) {
        TicketDto dto = new TicketDto();
        dto.setId(ticket.getId());
        dto.setTitle(ticket.getTitle());
        dto.setDescription(ticket.getDescription());
        dto.setPriority(ticket.getPriority());
        dto.setCategory(ticket.getCategory());
        dto.setStatus(ticket.getStatus());
        dto.setCreatedDate(ticket.getCreatedDate());
        dto.setUpdatedDate(ticket.getUpdatedDate());

        if (ticket.getUser() != null) {
            dto.setUserName(ticket.getUser().getUsername());
        }
        if (ticket.getAgent() != null) {
            dto.setAgentName(ticket.getAgent().getUsername());
        }

        if (ticket.getComments() != null) {
            List<CommentDto> comments = ticket.getComments().stream()
                    .map(this::mapCommentToDto)
                    .collect(Collectors.toList());
            dto.setComments(comments);
        }

        return dto;
    }

    private CommentDto mapCommentToDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setCreatedDate(comment.getCreatedDate());
        if (comment.getUser() != null) {
            dto.setAuthorName(comment.getUser().getUsername());
        }
        return dto;
    }
}
