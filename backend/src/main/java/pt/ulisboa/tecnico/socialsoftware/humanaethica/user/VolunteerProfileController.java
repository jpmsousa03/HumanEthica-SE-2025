package pt.ulisboa.tecnico.socialsoftware.humanaethica.user;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.VolunteerProfileDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser;
import org.springframework.security.core.Authentication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.security.Principal;


@RestController
@RequestMapping("/volunteers")
public class VolunteerProfileController {
    @Autowired
    private VolunteerProfileService volunteerProfileService;

    @PostMapping()
    @PreAuthorize("(hasRole('ROLE_VOLUNTEER'))")
    public VolunteerProfileDto createVolunteerProfile(Principal principal, @Valid @RequestBody VolunteerProfileDto volunteerProfileDto){
        int userId = ((AuthUser) ((Authentication) principal).getPrincipal()).getUser().getId();
        return volunteerProfileService.createVolunteerProfile(userId, volunteerProfileDto);
    }

    @GetMapping("/{volunteer_id}")
    public VolunteerProfileDto getVolunteerProfile(@PathVariable Integer volunteer_id){
        return volunteerProfileService.getVolunteerProfile(volunteer_id);
    }
}