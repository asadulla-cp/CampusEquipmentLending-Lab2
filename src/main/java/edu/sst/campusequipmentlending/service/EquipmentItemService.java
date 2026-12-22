package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EquipmentItemService {

    private final EquipmentItemRepository repository;
    private final LendingDeskProfileRepository profileRepository;

    public EquipmentItemService(
            EquipmentItemRepository repository,
            LendingDeskProfileRepository profileRepository) {

        this.repository = repository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public EquipmentItemResponse create(
            EquipmentItemCreateRequest request) {

        LendingDeskProfile owner = getOwner(request.ownerId());

        EquipmentItem item = new EquipmentItem();

        item.setName(request.name().trim());
        item.setDescription(request.description().trim());
        item.setTags(Tags.normalize(request.tags()));
        item.setOwner(owner);

        return toResponse(repository.save(item));
    }

    public List<EquipmentItemResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public EquipmentItemResponse findById(Long id) {
        return toResponse(getItem(id));
    }

    @Transactional
    public EquipmentItemResponse replace(
            Long id,
            EquipmentItemReplaceRequest request) {

        EquipmentItem item = getItem(id);
        LendingDeskProfile owner = getOwner(request.ownerId());

        item.setName(request.name().trim());
        item.setDescription(request.description().trim());
        item.setOwner(owner);

        item.getTags().clear();
        item.getTags().addAll(Tags.normalize(request.tags()));

        return toResponse(repository.save(item));
    }

    @Transactional
    public EquipmentItemResponse patch(
            Long id,
            EquipmentItemPatchRequest request) {

        EquipmentItem item = getItem(id);

        if (request.name() != null) {
            item.setName(request.name().trim());
        }

        if (request.description() != null) {
            item.setDescription(request.description().trim());
        }

        if (request.tags() != null) {
            item.getTags().clear();
            item.getTags().addAll(
                    Tags.normalize(request.tags())
            );
        }

        if (request.ownerId() != null) {
            item.setOwner(getOwner(request.ownerId()));
        }

        return toResponse(repository.save(item));
    }

    public List<EquipmentItemResponse> searchByTag(
            String tag) {

        return repository.findDistinctByTag(tag.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<EquipmentItemResponse> findByOwnerId(
            Long ownerId) {

        getOwner(ownerId);

        return repository.findByOwner_Id(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private EquipmentItem getItem(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment item not found"
                ));
    }

    private LendingDeskProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owner profile not found"
                ));
    }

    private EquipmentItemResponse toResponse(
            EquipmentItem item) {

        return new EquipmentItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                Tags.toList(item.getTags()),
                item.getOwner().getId()
        );
    }
}