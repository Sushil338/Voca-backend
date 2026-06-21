package com.voice.Voca.Controllers;

import com.voice.Voca.DTO.LookupOptionResponse;
import com.voice.Voca.Repositories.DepartmentRepository;
import com.voice.Voca.Repositories.HostelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/lookups")
@RequiredArgsConstructor
public class LookupController {

    private final HostelRepository hostelRepository;
    private final DepartmentRepository departmentRepository;

    @GetMapping("/hostels")
    public ResponseEntity<List<LookupOptionResponse>> getHostels() {
        return ResponseEntity.ok(hostelRepository.findAll().stream()
                .map(hostel -> new LookupOptionResponse(hostel.getId(), hostel.getHostelName()))
                .toList());
    }

    @GetMapping("/departments")
    public ResponseEntity<List<LookupOptionResponse>> getDepartments() {
        return ResponseEntity.ok(departmentRepository.findAll().stream()
                .map(department -> new LookupOptionResponse(department.getId(), department.getDepartmentName()))
                .toList());
    }
}
