package pt.ulisboa.tecnico.socialsoftware.humanaethica.activity;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.dto.ActivitySuggestionDto;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser;

import java.security.Principal;
import java.util.List;

@RestController
public class ActivitySuggestionController {
    @Autowired
    private ActivityService activityService;

    @GetMapping("/institutions/{institutionId}/activitysuggestions")
    @PreAuthorize("hasRole('ROLE_MEMBER') and hasPermission(#institutionId, 'INSTITUTION.MEMBER')")
    public List<ActivitySuggestionDto> getActivitySuggestions(@PathVariable Integer institutionId) {
        return activityService.getActivitySuggestionsByInstitution(institutionId);
    }
    
    @PostMapping("/institutions/{institutionId}/activitysuggestions")
    @PreAuthorize("hasRole('ROLE_VOLUNTEER')")
    public ActivitySuggestionDto createActivitySuggestion(Principal principal, 
            @PathVariable Integer institutionId, 
            @Valid @RequestBody ActivitySuggestionDto activitySuggestionDto) {
            Authentication auth = (Authentication) principal;
            AuthUser authUser = (AuthUser) auth.getPrincipal();
            int userId = authUser.getUser().getId();
        return activityService.createActivitySuggestion(userId, institutionId, activitySuggestionDto);
    }
}
