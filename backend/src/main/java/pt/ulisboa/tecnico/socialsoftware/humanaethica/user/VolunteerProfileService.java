package pt.ulisboa.tecnico.socialsoftware.humanaethica.user;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.repository.UserRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.repository.VolunteerProfileRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.VolunteerProfile;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.VolunteerProfileDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.ParticipationRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;

import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.*;

@Service
public class VolunteerProfileService {
    @Autowired
    UserRepository userRepository;
    @Autowired
    VolunteerProfileRepository volunteerProfileRepository;
    @Autowired
    ParticipationRepository participationRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public VolunteerProfileDto getVolunteerProfile(Integer userId) {
        if (userId == null) throw new HEException(USER_NOT_FOUND);

        Volunteer volunteer = (Volunteer) userRepository.findById(userId).orElseThrow(() -> new HEException(USER_NOT_FOUND, userId));

        VolunteerProfile volunteerProfile = volunteerProfileRepository.getVolunteerProfileById(userId);

        return new VolunteerProfileDto(volunteerProfile);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public VolunteerProfileDto createVolunteerProfile(Integer userId, VolunteerProfileDto volunteerProfileDto) {
        if(userId ==null)throw new HEException(USER_NOT_FOUND);
        Volunteer volunteer = (Volunteer) userRepository.findById(userId).orElseThrow(() -> new HEException(USER_NOT_FOUND, userId));

        if (volunteerProfileRepository.getVolunteerProfileById(userId) != null)
            throw new HEException(PROFILE_ALREADY_EXISTS, userId);

        if (volunteerProfileDto.getSelectedParticipations() != null) {
            for (Participation participation : volunteerProfileDto.getSelectedParticipations()) {
                if (!participationRepository.getParticipationsForVolunteerId(userId).contains(participation)) {
                    throw new HEException(INVALID_OR_UNEXISTING_PARTICIPATIONS);
                }
            }
        }

        VolunteerProfile volunteerProfile = new VolunteerProfile(volunteer, volunteerProfileDto);

        volunteerProfileRepository.save(volunteerProfile);

        return new VolunteerProfileDto(volunteerProfile);
    }


}