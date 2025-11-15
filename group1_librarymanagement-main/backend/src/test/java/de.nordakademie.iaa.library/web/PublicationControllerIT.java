package de.nordakademie.iaa.library.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class PublicationControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void createFetchAndDeletePublication() throws Exception {
        String typeResponse = mockMvc.perform(post("/api/types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Fachbuch"))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        MasterDataItemDto createdType = objectMapper.readValue(typeResponse, MasterDataItemDto.class);

        String tagOneResponse = mockMvc.perform(post("/api/tags")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Praxis"))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String tagTwoResponse = mockMvc.perform(post("/api/tags")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Software"))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        MasterDataItemDto tagOne = objectMapper.readValue(tagOneResponse, MasterDataItemDto.class);
        MasterDataItemDto tagTwo = objectMapper.readValue(tagTwoResponse, MasterDataItemDto.class);

        Map<String, Object> payload = Map.of(
                "pubKey", "PUB-999",
                "title", "Testgetriebene Entwicklung",
                "authors", List.of("Lena Beispiel", "Max Muster"),
                "publicationDate", "2024-01-15",
                "publisher", "Campus Verlag",
                "typeId", createdType.id(),
                "isbn", "9783127323999",
                "tagIds", List.of(tagOne.id(), tagTwo.id()),
                "stockCount", 5);

        String createdBody = mockMvc.perform(post("/api/publications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        PublicationDto created = objectMapper.readValue(createdBody, PublicationDto.class);
        assertThat(created.id()).isNotNull();
        assertThat(created.pubKey()).isEqualTo("PUB-999");
        assertThat(created.type().name()).isEqualTo("Fachbuch");
        assertThat(created.tags().stream().map(MasterDataItemDto::name)).containsExactlyInAnyOrder("Praxis", "Software");

        String fetchedBody = mockMvc.perform(get("/api/publications/" + created.id()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        PublicationDto fetched = objectMapper.readValue(fetchedBody, PublicationDto.class);
        assertThat(fetched.title()).isEqualTo("Testgetriebene Entwicklung");
        assertThat(fetched.authors()).containsExactly("Lena Beispiel", "Max Muster");

        Map<String, Object> updatePayload = Map.of(
                "pubKey", "PUB-999",
                "title", "Testgetriebene Entwicklung",
                "authors", List.of("Lena Beispiel", "Max Muster"),
                "publicationDate", "2024-01-15",
                "publisher", "Campus Verlag",
                "typeId", created.type().id(),
                "isbn", "9783127323999",
                "tagIds", List.of(tagOne.id(), tagTwo.id()),
                "stockCount", 7);

        mockMvc.perform(put("/api/publications/" + created.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk());

        String updatedBody = mockMvc.perform(get("/api/publications/" + created.id()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        PublicationDto updated = objectMapper.readValue(updatedBody, PublicationDto.class);
        assertThat(updated.stockCount()).isEqualTo(7);
        assertThat(updated.tags().stream().map(MasterDataItemDto::name)).containsExactlyInAnyOrder("Praxis", "Software");

        mockMvc.perform(delete("/api/publications/" + created.id()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/publications/" + created.id()))
                .andExpect(status().isNotFound());
    }
}
