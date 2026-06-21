package com.voice.Voca.Controllers;

import com.voice.Voca.DTO.AttachmentResponse;
import com.voice.Voca.Services.AttachmentService;
import com.voice.Voca.Services.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService attachmentService;

    @GetMapping("/{ticketId}/attachments")
    public ResponseEntity<List<AttachmentResponse>> listAttachments(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<AttachmentResponse> attachments = attachmentService.listAttachments(ticketId, currentUser).stream()
                .map(AttachmentResponse::from)
                .toList();
        return ResponseEntity.ok(attachments);
    }

    @PostMapping(value = "/{ticketId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<AttachmentResponse> addAttachment(
            @PathVariable Long ticketId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        try {
            return ResponseEntity.ok(AttachmentResponse.from(attachmentService.uploadFile(ticketId, file, currentUser)));
        } catch (IOException e) {
            throw new RuntimeException("Failed to save multi-part attachment payload", e);
        }
    }
}
