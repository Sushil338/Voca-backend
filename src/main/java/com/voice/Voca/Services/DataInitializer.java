package com.voice.Voca.Services;

import com.voice.Voca.Models.Department;
import com.voice.Voca.Models.Hostel;
import com.voice.Voca.Models.Role;
import com.voice.Voca.Models.RoleName;
import com.voice.Voca.Repositories.DepartmentRepository;
import com.voice.Voca.Repositories.HostelRepository;
import com.voice.Voca.Repositories.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final HostelRepository hostelRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    public void run(String... args) throws Exception {
        // Initialize Default Security Roles
        for (RoleName roleName : RoleName.values()) {
            if (roleRepository.findByRoleName(roleName).isEmpty()) {
                roleRepository.save(Role.builder().roleName(roleName).build());
            }
        }

        // Seed NIT Kurukshetra Hostels
        if (hostelRepository.count() == 0) {
            // Boys Bhawans (Named alphabetically after Mahabharata characters)
            hostelRepository.save(Hostel.builder().hostelName("Abhimanyu Bhawan (H1)").build());
            hostelRepository.save(Hostel.builder().hostelName("Bhishma Bhawan (H2)").build());
            hostelRepository.save(Hostel.builder().hostelName("Chakradhar Bhawan (H3)").build());
            hostelRepository.save(Hostel.builder().hostelName("Dronacharya Bhawan (H4)").build());
            hostelRepository.save(Hostel.builder().hostelName("Eklavya Bhawan (H5)").build());
            hostelRepository.save(Hostel.builder().hostelName("Fanibhushan Bhawan (H6)").build());
            hostelRepository.save(Hostel.builder().hostelName("Girivar Bhawan (H7)").build());
            hostelRepository.save(Hostel.builder().hostelName("Harihar Bhawan (H8)").build());
            hostelRepository.save(Hostel.builder().hostelName("Indivar Bhawan (H9)").build());
            hostelRepository.save(Hostel.builder().hostelName("Jagdishwar Bhawan (H10 - Mega Boys)").build());
            hostelRepository.save(Hostel.builder().hostelName("Visveswaraya Mega Boys Hostel").build());
            hostelRepository.save(Hostel.builder().hostelName("Vivekananda Bhawan").build());

            // Girls Bhawans
            hostelRepository.save(Hostel.builder().hostelName("Alaknanda Bhawan").build());
            hostelRepository.save(Hostel.builder().hostelName("Bhagirathi Bhawan").build());
            hostelRepository.save(Hostel.builder().hostelName("Cauvery Bhawan").build());
            hostelRepository.save(Hostel.builder().hostelName("Kalpana Chawla Mega Girls Hostel").build());
        }

        // Seed NIT Kurukshetra Engineering & Core Academic Departments
        if (departmentRepository.count() == 0) {
            departmentRepository.save(Department.builder().departmentName("Computer Engineering").build());
            departmentRepository.save(Department.builder().departmentName("Information Technology").build());
            departmentRepository.save(Department.builder().departmentName("Electronics and Communication Engineering").build());
            departmentRepository.save(Department.builder().departmentName("Electrical Engineering").build());
            departmentRepository.save(Department.builder().departmentName("Mechanical Engineering").build());
            departmentRepository.save(Department.builder().departmentName("Civil Engineering").build());
            departmentRepository.save(Department.builder().departmentName("Production and Industrial Engineering").build());
            departmentRepository.save(Department.builder().departmentName("Mathematics and Computing").build());
            departmentRepository.save(Department.builder().departmentName("Physics").build());
            departmentRepository.save(Department.builder().departmentName("Chemistry").build());
            departmentRepository.save(Department.builder().departmentName("Department of Business Administration").build());
            departmentRepository.save(Department.builder().departmentName("Department of Computer Applications").build());
        }
    }
}