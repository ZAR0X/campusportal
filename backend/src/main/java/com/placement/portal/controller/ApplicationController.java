package com.placement.portal.controller;

import com.placement.portal.entity.Application;
import com.placement.portal.entity.Drive;
import com.placement.portal.entity.User;
import com.placement.portal.exception.ApiException;
import com.placement.portal.repository.ApplicationRepository;
import com.placement.portal.repository.DriveRepository;
import com.placement.portal.security.AuthInterceptor;
import com.placement.portal.security.RequiresRole;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationRepository applications;
    private final DriveRepository drives;

    public ApplicationController(ApplicationRepository applications, DriveRepository drives) {
        this.applications = applications;
        this.drives = drives;
    }

    /** Apply to a drive. Body: {"driveId": 1}. The student is the logged-in user, never taken from the body. */
    @PostMapping
    @RequiresRole("STUDENT")
    public ResponseEntity<Application> apply(@RequestAttribute(AuthInterceptor.CURRENT_USER) User me,
                                             @RequestBody Map<String, Long> body) {
        Long driveId = body.get("driveId");
        Drive drive = driveId == null ? null : drives.findById(driveId).orElse(null);
        if (drive == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown drive");
        if (!drive.getBranch().equals(me.getBranch())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This drive is not open to your branch");
        }
        if (drive.getLastDate().isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The last date for this drive has passed");
        }
        if (applications.existsByUserIdAndDriveId(me.getId(), driveId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already applied to this drive");
        }
        Application app = new Application();
        app.setUser(me);
        app.setDrive(drive);
        app.setStatus("APPLIED");
        app.setAppliedOn(LocalDate.now());
        return ResponseEntity.status(HttpStatus.CREATED).body(applications.save(app));
    }

    /** A student may only see their own applications; an admin may see anyone's. */
    @GetMapping("/user/{userId}")
    public List<Application> byUser(@RequestAttribute(AuthInterceptor.CURRENT_USER) User me,
                                    @PathVariable Long userId) {
        if (!"ADMIN".equals(me.getRole()) && !me.getId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only view your own applications");
        }
        return applications.findByUserIdOrderByIdDesc(userId);
    }

    @GetMapping("/drive/{driveId}")
    @RequiresRole("ADMIN")
    public List<Application> byDrive(@PathVariable Long driveId) {
        return applications.findByDriveIdOrderByIdAsc(driveId);
    }

    /** Withdraw: only the student who owns the application. */
    @DeleteMapping("/{id}")
    @RequiresRole("STUDENT")
    public ResponseEntity<Void> withdraw(@RequestAttribute(AuthInterceptor.CURRENT_USER) User me,
                                         @PathVariable Long id) {
        Application app = applications.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Application not found"));
        if (!app.getUser().getId().equals(me.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only withdraw your own applications");
        }
        applications.delete(app);
        return ResponseEntity.noContent().build();
    }

    /** Change status. Body: {"status": "SHORTLISTED"} */
    @PutMapping("/{id}/status")
    @RequiresRole("ADMIN")
    public Application updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (!"APPLIED".equals(status) && !"SHORTLISTED".equals(status)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status must be APPLIED or SHORTLISTED");
        }
        Application app = applications.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Application not found"));
        app.setStatus(status);
        return applications.save(app);
    }
}
