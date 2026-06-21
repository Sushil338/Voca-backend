package com.voice.Voca.Services;

import com.voice.Voca.Models.Attachment;
import com.voice.Voca.Models.Ticket;
import com.voice.Voca.Repositories.AttachmentRepository;
import com.voice.Voca.Repositories.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TicketRepository ticketRepository;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Transactional(readOnly = true)
    public List<Attachment> listAttachments(Long ticketId, UserPrincipal currentUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket context not found"));

        boolean isOwner = ticket.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_HOSTEL_ADMIN")
                        || a.getAuthority().equals("ROLE_DEPARTMENT_ADMIN")
                        || a.getAuthority().equals("ROLE_DEAN_ADMIN"));

        if (!isOwner && !isAdmin) {
            throw new RuntimeException("Access Denied: cannot view attachments for this ticket");
        }

        return attachmentRepository.findByTicketId(ticketId);
    }

    @Transactional
    public Attachment uploadFile(Long ticketId, MultipartFile file, UserPrincipal currentUser) throws IOException {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket context not found"));

        if (!ticket.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access Denied: only the ticket owner can upload attachments");
        }

        // Establish destination directory boundaries
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Sanitize names to avoid overwrites
        String originalFilename = file.getOriginalFilename();
        String uniqueFilename = UUID.randomUUID().toString() + "_" + originalFilename;
        Path targetPath = Paths.get(uploadDir, uniqueFilename);

        // Commit file stream bytes to permanent storage disk
        Files.copy(file.getInputStream(), targetPath);

        // Build database index meta referencing local asset retrieval paths
        Attachment attachment = Attachment.builder()
                .ticket(ticket)
                .fileUrl("/uploads/" + uniqueFilename)
                .uploadedAt(LocalDateTime.now())
                .build();

        return attachmentRepository.save(attachment);
    }
}
