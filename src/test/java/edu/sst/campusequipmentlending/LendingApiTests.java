package edu.sst.campusequipmentlending;

import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class LendingApiTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private LendingDeskProfileRepository profileRepository;

    @Autowired
    private EquipmentItemRepository itemRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .build();

        itemRepository.deleteAll();
        profileRepository.deleteAll();
    }

    private Long createProfile() throws Exception {

        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Media Lab Lending Desk",
                        "email": "media-desk@example.test",
                        "summary": "Camera and audio equipment",
                        "tags": ["media"]
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        return profileRepository
                .findByEmailIgnoreCase("media-desk@example.test")
                .orElseThrow()
                .getId();
    }

    private Long createItem(Long ownerId) throws Exception {

        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Camera CAM-014",
                        "description": "Mirrorless camera kit",
                        "tags": ["camera"],
                        "ownerId": %d
                    }
                    """.formatted(ownerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.ownerId")
                        .value(ownerId.intValue()));

        return itemRepository.findAll().get(0).getId();
    }

    @Test
    void createAndRetrieveProfile() throws Exception {

        Long id = createProfile();

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/profiles/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Media Lab Lending Desk"))
                .andExpect(jsonPath("$.email")
                        .value("media-desk@example.test"));
    }

    @Test
    void rejectDuplicateEmail() throws Exception {

        createProfile();

        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Another Desk",
                        "email": "MEDIA-DESK@EXAMPLE.TEST",
                        "summary": "Audio equipment",
                        "tags": ["audio"]
                    }
                    """))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectInvalidRequests() throws Exception {

        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "email": "invalid-email",
                        "summary": "",
                        "tags": []
                    }
                    """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "description": "",
                        "tags": [],
                        "ownerId": -1
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void replaceAndPatchProfile() throws Exception {

        Long id = createProfile();

        mockMvc.perform(put("/api/profiles/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Updated Desk",
                        "email": "updated@example.test",
                        "summary": "Updated equipment",
                        "tags": ["audio"]
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Updated Desk"));

        mockMvc.perform(patch("/api/profiles/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Patched Desk"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Patched Desk"))
                .andExpect(jsonPath("$.email")
                        .value("updated@example.test"))
                .andExpect(jsonPath("$.summary")
                        .value("Updated equipment"));
    }

    @Test
    void createAndRetrieveEquipment() throws Exception {

        Long ownerId = createProfile();
        Long itemId = createItem(ownerId);

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/listings/" + itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Camera CAM-014"));

        mockMvc.perform(get("/api/listings/by-owner/" + ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ownerId")
                        .value(ownerId.intValue()));
    }

    @Test
    void replaceAndPatchEquipment() throws Exception {

        Long ownerId = createProfile();
        Long itemId = createItem(ownerId);

        mockMvc.perform(put("/api/listings/" + itemId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Updated Camera",
                        "description": "Updated camera kit",
                        "tags": ["photography"],
                        "ownerId": %d
                    }
                    """.formatted(ownerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Updated Camera"));

        mockMvc.perform(patch("/api/listings/" + itemId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "description": "Camera with tripod"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description")
                        .value("Camera with tripod"))
                .andExpect(jsonPath("$.name")
                        .value("Updated Camera"))
                .andExpect(jsonPath("$.ownerId")
                        .value(ownerId.intValue()));
    }

    @Test
    void searchByTagIgnoringCase() throws Exception {

        Long ownerId = createProfile();
        createItem(ownerId);

        mockMvc.perform(get("/api/profiles/search")
                .param("tag", "MeDiA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/listings/search")
                .param("tag", "CaMeRa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/listings/search")
                .param("tag", "cam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejectMissingRecordsAndOwners() throws Exception {

        mockMvc.perform(get("/api/profiles/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/by-owner/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Camera",
                        "description": "Camera kit",
                        "tags": ["camera"],
                        "ownerId": 999999
                    }
                    """))
                .andExpect(status().isNotFound());
    }
}