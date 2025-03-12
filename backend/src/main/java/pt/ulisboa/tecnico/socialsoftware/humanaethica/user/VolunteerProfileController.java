package pt.ulisboa.tecnico.socialsoftware.humanaethica.user;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.VolunteerProfileDto;
import java.security.Principal;


@RestController
@RequestMapping("/volunteers")
public class VolunteerProfileController {
    @Autowired
    private VolunteerProfileService volunteerProfileService;

    @PostMapping("/{volunteer_id}")
    @PreAuthorize("(hasRole('ROLE_VOLUNTEER'))")
    public VolunteerProfileDto createVolunteerProfile(Principal principal, @PathVariable Integer volunteerId, @Valid @RequestBody VolunteerProfileDto volunteerProfileDto){
        return volunteerProfileService.createVolunteerProfile(volunteerId, volunteerProfileDto);
    }

    @GetMapping("/{volunteer_id}")
    public VolunteerProfileDto getVolunteerProfile(@PathVariable Integer volunteer_id){
        return volunteerProfileService.getVolunteerProfile(volunteer_id);
    }
}