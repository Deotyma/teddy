package com.teddy_blue;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

/** Ce que l'API sait faire : ces tests doivent rester verts a chaque evolution. */
class ApiFunctionalTests extends BaseMvcTests {

    @Test
    void visitorCanBrowseAnnonces() throws Exception {
	long id = newAnnonce(newMember(), "Puzzle visible");
	mvc.perform(get("/annonces")).andExpect(status().isOk())
		.andExpect(jsonPath("$[?(@.id == " + id + ")].title").value("Puzzle visible"));
	mvc.perform(get("/annonces/" + id)).andExpect(status().isOk())
		.andExpect(jsonPath("$.title").value("Puzzle visible"))
		.andExpect(jsonPath("$.categoryName").value("book"))
		.andExpect(jsonPath("$.sharingMethodName").value("looking for"))
		.andExpect(jsonPath("$.localityId").isNumber())
		.andExpect(jsonPath("$.dateAdded").isString());
	mvc.perform(get("/annonces/lastest")).andExpect(status().isOk())
		.andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void visitorCanSearchLocalities() throws Exception {
	mvc.perform(get("/localities/search").param("zipCode", "9414")).andExpect(status().isOk())
		.andExpect(jsonPath("$", hasSize(1)))
		.andExpect(jsonPath("$[0].cityCode").value("alfortville"))
		.andExpect(jsonPath("$[0].latitude").isNumber());
	mvc.perform(get("/localities/999999")).andExpect(status().isNotFound());
    }

    @Test
    void memberCanReadFormLists() throws Exception {
	Member member = newMember();
	mvc.perform(get("/categories").header("Authorization", member.bearer()))
		.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(4)))
		.andExpect(jsonPath("$[0].categoryName").isString());
	mvc.perform(get("/sharingMethods").header("Authorization", member.bearer()))
		.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void memberCanReadOwnProfile() throws Exception {
	Member member = newMember();
	mvc.perform(get("/users/" + member.id()).header("Authorization", member.bearer()))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.email").value(member.email()))
		.andExpect(jsonPath("$.nickName").value(member.nickName()))
		.andExpect(jsonPath("$.firstName").value("Test"));
    }

    @Test
    void memberCanPublishWithPhoto() throws Exception {
	Member member = newMember();
	long id = newAnnonce(member, "Lego");
	assertTrue(Files.exists(UPLOADS.resolve(photoOf(id))));
	mvc.perform(get("/annonces/by-user/" + member.id()).header("Authorization", member.bearer()))
		.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
		.andExpect(jsonPath("$[0].id").value((int) id));
    }

    @Test
    void memberCanPublishWithoutPhotoThenAddOne() throws Exception {
	Member member = newMember();
	mvc.perform(annonceForm(multipart("/annonces"), "Sans photo", member.id())
		.header("Authorization", member.bearer())).andExpect(status().isOk());
	long id = jdbc.queryForObject("select id from t_annonces where title = 'Sans photo'", Long.class);
	mvc.perform(get("/annonces/" + id)).andExpect(status().isOk())
		.andExpect(jsonPath("$.photoLink").isEmpty());
	mvc.perform(annonceForm(multipart(HttpMethod.PATCH, "/annonces/update/" + id).file(photo()), "Avec photo",
		member.id()).header("Authorization", member.bearer())).andExpect(status().is2xxSuccessful());
	assertTrue(Files.exists(UPLOADS.resolve(photoOf(id))));
    }

    @Test
    void updateWithoutNewPhotoKeepsTheOldOne() throws Exception {
	Member member = newMember();
	long id = newAnnonce(member, "Photo gardee");
	String before = photoOf(id);
	mvc.perform(annonceForm(multipart(HttpMethod.PATCH, "/annonces/update/" + id), "Photo gardee", member.id())
		.header("Authorization", member.bearer())).andExpect(status().is2xxSuccessful());
	assertEquals(before, photoOf(id));
	assertTrue(Files.exists(UPLOADS.resolve(before)));
    }

    @Test
    void ownerCanUpdateAnnonceAndPhoto() throws Exception {
	Member member = newMember();
	long id = newAnnonce(member, "Avant");
	String before = photoOf(id);
	mvc.perform(annonceForm(multipart(HttpMethod.PATCH, "/annonces/update/" + id).file(photo()), "Apres",
		member.id()).header("Authorization", member.bearer())).andExpect(status().is2xxSuccessful());
	assertEquals("Apres", jdbc.queryForObject("select title from t_annonces where id = ?", String.class, id));
	assertNotEquals(before, photoOf(id));
	assertFalse(Files.exists(UPLOADS.resolve(before)));
    }

    @Test
    void refusedAnnonceLeavesNoPhoto() throws Exception {
	Member member = newMember();
	Set<String> before = uploadedFiles();
	mvc.perform(annonceForm(multipart("/annonces").file(photo()), "Ville inconnue", member.id())
		.with(request -> {
		    request.setParameter("cityCode", "");
		    return request;
		}).header("Authorization", member.bearer())).andExpect(status().isNotFound());
	assertEquals(before, uploadedFiles());
    }

    @Test
    void refusedUpdateKeepsOriginalPhoto() throws Exception {
	Member member = newMember();
	long id = newAnnonce(member, "Photo gardee");
	String photo = photoOf(id);
	Set<String> before = uploadedFiles();
	mvc.perform(annonceForm(multipart(HttpMethod.PATCH, "/annonces/update/" + id).file(photo()), "Refusee",
		member.id()).with(request -> {
		    request.setParameter("cityCode", "");
		    return request;
		}).header("Authorization", member.bearer())).andExpect(status().isNotFound());
	assertEquals(photo, photoOf(id));
	assertEquals(before, uploadedFiles());
    }

    private static Set<String> uploadedFiles() throws Exception {
	try (Stream<Path> files = Files.list(UPLOADS)) {
	    return files.map(file -> file.getFileName().toString()).collect(Collectors.toSet());
	}
    }

    @Test
    void ownerCanDeleteAnnonce() throws Exception {
	Member member = newMember();
	long id = newAnnonce(member, "A supprimer");
	String file = photoOf(id);
	mvc.perform(delete("/annonces/delete/" + id).header("Authorization", member.bearer()))
		.andExpect(status().isOk());
	assertEquals(0, count("t_annonces", id));
	assertFalse(Files.exists(UPLOADS.resolve(file)));
    }

    @Test
    void browserOfTheSiteIsAllowedByCors() throws Exception {
	mvc.perform(options("/annonces/update/1").header("Origin", "http://localhost:5173")
		.header("Access-Control-Request-Method", "PATCH")
		.header("Access-Control-Request-Headers", "authorization")).andExpect(status().isOk())
		.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}
