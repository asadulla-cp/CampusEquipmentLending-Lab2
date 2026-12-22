package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository repository;

    public LendingDeskProfileService(
            LendingDeskProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public LendingDeskProfileResponse create(
            LendingDeskProfileCreateRequest request) {

        String email = request.email()
                .trim().toLowerCase(Locale.ROOT);

        checkEmail(email, null);

        LendingDeskProfile profile = new LendingDeskProfile();

        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setSummary(request.summary().trim());
        profile.setTags(Tags.normalize(request.tags()));

        return toResponse(repository.save(profile));
    }

    public List<LendingDeskProfileResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(
            Long id,
            LendingDeskProfileReplaceRequest request) {

        LendingDeskProfile profile = getProfile(id);

        String email = request.email()
                .trim().toLowerCase(Locale.ROOT);

        checkEmail(email, id);

        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setSummary(request.summary().trim());

        profile.getTags().clear();
        profile.getTags().addAll(Tags.normalize(request.tags()));

        return toResponse(repository.save(profile));
    }

    @Transactional
    public LendingDeskProfileResponse patch(
            Long id,
            LendingDeskProfilePatchRequest request) {

        LendingDeskProfile profile = getProfile(id);

        if (request.name() != null) {
            profile.setName(request.name().trim());
        }

        if (request.email() != null) {
            String email = request.email()
                    .trim().toLowerCase(Locale.ROOT);

            checkEmail(email, id);
            profile.setEmail(email);
        }

        if (request.summary() != null) {
            profile.setSummary(request.summary().trim());
        }

        if (request.tags() != null) {
            profile.getTags().clear();
            profile.getTags().addAll(
                    Tags.normalize(request.tags())
            );
        }

        return toResponse(repository.save(profile));
    }

    public List<LendingDeskProfileResponse> searchByTag(
            String tag) {

        return repository.findDistinctByTag(tag.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private LendingDeskProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Profile not found"
                ));
    }

    private void checkEmail(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email)
                .filter(profile ->
                        !profile.getId().equals(currentId))
                .ifPresent(profile -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Email already exists"
                    );
                });
    }

    private LendingDeskProfileResponse toResponse(
            LendingDeskProfile profile) {

        return new LendingDeskProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getSummary(),
                Tags.toList(profile.getTags())
        );
    }
}