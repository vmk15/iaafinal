package de.nordakademie.iaa.library.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BorrowingControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void rejectBorrowingWithoutAvailableCopies() throws Exception {
        String typeBody = mockMvc.perform(post("/api/types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Seminararbeit"))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        MasterDataItemDto type = objectMapper.readValue(typeBody, MasterDataItemDto.class);

        String borrowerBody = mockMvc.perform(post("/api/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "firstName", "Nora",
                                "lastName", "Nord",
                                "matriculationNumber", "456789"))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        BorrowerDto borrower = objectMapper.readValue(borrowerBody, BorrowerDto.class);

        Map<String, Object> publicationPayload = Map.of(
                "pubKey", "PUB-777",
                "title", "REST Tests",
                "authors", List.of("Max Beispiel"),
                "publicationDate", "2024-05-10",
                "publisher", "Campus",
                "typeId", type.id(),
                "isbn", "9783000000000",
                "tagIds", List.of(),
                "stockCount", 0);

        String publicationBody = mockMvc.perform(post("/api/publications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(publicationPayload)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        PublicationDto publication = objectMapper.readValue(publicationBody, PublicationDto.class);

        Map<String, Object> borrowingPayload = Map.of(
                "publicationId", publication.id(),
                "borrowerId", borrower.id(),
                "issueDate", "2024-05-12");

        String borrowingResponse = mockMvc.perform(post("/api/borrowings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowingPayload)))
                .andExpect(status().isBadRequest())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode error = objectMapper.readTree(borrowingResponse);
        assertThat(error.get("message").asText()).isEqualTo("No copies available");
    }
}
