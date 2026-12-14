package com.placement.portal.controller;

import com.placement.portal.entity.Drive;
import com.placement.portal.exception.ApiException;
import com.placement.portal.repository.DriveRepository;
import com.placement.portal.security.RequiresRole;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/drives")
public class DriveController {

    private final DriveRepository drives;

    public DriveController(DriveRepository drives) {
        this.drives = drives;
    }

    /** Any logged-in user. Optional branch and company filters. */
    @GetMapping
    public List<Drive> list(@RequestParam(required = false) String branch,
                            @RequestParam(required = false) String company) {
        return drives.findAll().stream()
                .filter(d -> branch == null || branch.isBlank() || d.getBranch().equalsIgnoreCase(branch))
                .filter(d -> company == null || company.isBlank() || d.getCompany().equalsIgnoreCase(company))
                .toList();
    }

    @GetMapping("/{id}")
    public Drive get(@PathVariable Long id) {
        return drives.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Drive not found"));
    }

    @PostMapping
    @RequiresRole("ADMIN")
    public ResponseEntity<Drive> add(@RequestBody Drive drive) {
        if (isBlank(drive.getCompany()) || isBlank(drive.getRoleTitle()) || drive.getBranch() == null
                || drive.getPackageLpa() == null || drive.getLastDate() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "All fields except description are required");
        }
        if (!AuthController.BRANCHES.contains(drive.getBranch())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown branch");
        }
        if (drive.getPackageLpa() <= 0 || drive.getPackageLpa() > 200) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Package must be between 0 and 200 LPA");
        }
        if (drive.getLastDate().isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Last date cannot be in the past");
        }
        if (drive.getCompany().length() > 100 || drive.getRoleTitle().length() > 100
                || (drive.getDescription() != null && drive.getDescription().length() > 1000)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Text is too long");
        }
        drive.setId(null);
        drive.setCompany(drive.getCompany().trim());
        drive.setRoleTitle(drive.getRoleTitle().trim());
        return ResponseEntity.status(HttpStatus.CREATED).body(drives.save(drive));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
