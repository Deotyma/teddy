package com.teddy_blue;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

/** Ce que l'API doit refuser : un test par faille relevee dans la revue. */
class ApiSecurityTests extends BaseMvcTests {

    private static final String PROFILE = """
	    {"firstName":"Nouveau","lastName":"Nom","nickName":"%s","email":"autre@test.invalid","password":"clair"}
	    """;

    // --- Annonces ---

    @Test
    void visitorCannotPublish() throws Exception {
	Member victim = newMember();
	mvc.perform(annonceForm(multipart("/annonces").file(photo()), "Usurpee", victim.id()))
		.andExpect(status().isUnauthorized());
	assertEquals(0, jdbc.queryForObject("select count(*) from t_annonces where title = 'Usurpee'", Integer.class));
    }

    @Test
    void memberCannotPublishInTheNameOfAnother() throws Exception {
	Member victim = newMember();
	Member attacker = newMember();
	mvc.perform(annonceForm(multipart("/annonces").file(photo()), "Au nom d'un autre", victim.id())
		.header("Authorization", attacker.bearer())).andExpect(status().isOk());
	assertEquals(attacker.id(), jdbc.queryForObject(
		"select user_id from t_annonces where title = 'Au nom d''un autre'", Long.class));
    }

    @Test
    void memberCannotUpdateAnnonceOfAnother() throws Exception {
	Member owner = newMember();
	Member attacker = newMember();
	long id = newAnnonce(owner, "Intacte");
	mvc.perform(annonceForm(multipart(HttpMethod.PATCH, "/annonces/update/" + id), "Piratee", attacker.id())
		.header("Authorization", attacker.bearer())).andExpect(status().isForbidden());
	assertEquals("Intacte", jdbc.queryForObject("select title from t_annonces where id = ?", String.class, id));
    }

    @Test
    void memberCannotDeleteAnnonceOfAnother() throws Exception {
	long id = newAnnonce(newMember(), "A garder");
	mvc.perform(delete("/annonces/delete/" + id).header("Authorization", newMember().bearer()))
		.andExpect(status().isForbidden());
	assertEquals(1, count("t_annonces", id));
	assertTrue(Files.exists(UPLOADS.resolve(photoOf(id))));
    }

    @Test
    void annoncesDoNotExposeEmails() throws Exception {
	Member owner = newMember();
	long id = newAnnonce(owner, "Sans e-mail");
	for (String url : new String[] { "/annonces", "/annonces/lastest", "/annonces/" + id }) {
	    mvc.perform(get(url)).andExpect(status().isOk())
		    .andExpect(content().string(not(containsString("@"))));
	}
	mvc.perform(get("/annonces/by-user/" + owner.id()).header("Authorization", newMember().bearer()))
		.andExpect(status().isOk()).andExpect(content().string(not(containsString("@"))));
    }

    @Test
    void onlyMembersCanAskForTheContact() throws Exception {
	Member owner = newMember();
	long id = newAnnonce(owner, "Contact");
	mvc.perform(get("/annonces/" + id + "/contact")).andExpect(status().isUnauthorized());
	mvc.perform(get("/annonces/" + id + "/contact").header("Authorization", newMember().bearer()))
		.andExpect(status().isOk()).andExpect(jsonPath("$.email").value(owner.email()));
    }

    @Test
    void fileThatIsNotAnImageIsRefused() throws Exception {
	Member member = newMember();
	long before = Files.list(UPLOADS).count();
	MockMultipartFile fake = new MockMultipartFile("photoLink", "photo.png", MediaType.IMAGE_PNG_VALUE,
		"<script>alert(1)</script>".getBytes());
	mvc.perform(annonceForm(multipart("/annonces").file(fake), "Fausse image", member.id())
		.header("Authorization", member.bearer())).andExpect(status().isBadRequest());
	assertEquals(before, Files.list(UPLOADS).count());
    }

    // --- Comptes ---

    @Test
    void nobodyCanListMembers() throws Exception {
	mvc.perform(get("/users")).andExpect(status().isUnauthorized());
	mvc.perform(get("/users").header("Authorization", newMember().bearer()))
		.andExpect(status().is4xxClientError()).andExpect(content().string(not(containsString("@"))));
    }

    @Test
    void memberCannotReadProfileOfAnother() throws Exception {
	mvc.perform(get("/users/" + newMember().id()).header("Authorization", newMember().bearer()))
		.andExpect(status().isForbidden());
    }

    @Test
    void ownProfileNeverContainsThePassword() throws Exception {
	Member member = newMember();
	mvc.perform(get("/users/" + member.id()).header("Authorization", member.bearer()))
		.andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotExist())
		.andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void memberCannotUpdateAccountOfAnother() throws Exception {
	Member victim = newMember();
	mvc.perform(put("/users/" + victim.id()).header("Authorization", newMember().bearer())
		.contentType(MediaType.APPLICATION_JSON).content(PROFILE.formatted("vole")))
		.andExpect(status().isForbidden());
	assertEquals(victim.nickName(),
		jdbc.queryForObject("select nick_name from t_users where id = ?", String.class, victim.id()));
    }

    @Test
    void updatingOwnProfileNeverTouchesPasswordOrEmail() throws Exception {
	Member member = newMember();
	String hash = jdbc.queryForObject("select password from t_users where id = ?", String.class, member.id());
	String nickName = "n" + member.id();
	mvc.perform(put("/users/" + member.id()).header("Authorization", member.bearer())
		.contentType(MediaType.APPLICATION_JSON).content(PROFILE.formatted(nickName)))
		.andExpect(status().isOk()).andExpect(jsonPath("$.nickName").value(nickName))
		.andExpect(jsonPath("$.password").doesNotExist());
	assertEquals(hash, jdbc.queryForObject("select password from t_users where id = ?", String.class, member.id()));
	assertEquals(member.email(),
		jdbc.queryForObject("select email from t_users where id = ?", String.class, member.id()));
    }

    @Test
    void memberCannotDeleteAccountOfAnother() throws Exception {
	Member victim = newMember();
	mvc.perform(delete("/users/" + victim.id()).header("Authorization", newMember().bearer()))
		.andExpect(status().isForbidden());
	assertEquals(1, count("t_users", victim.id()));
    }

    @Test
    void deletingOwnAccountRemovesAnnoncesAndPhotos() throws Exception {
	Member member = newMember();
	long id = newAnnonce(member, "Depart");
	String file = photoOf(id);
	mvc.perform(delete("/users/" + member.id()).header("Authorization", member.bearer()))
		.andExpect(status().isOk());
	assertEquals(0, count("t_users", member.id()));
	assertEquals(0, count("t_annonces", id));
	assertFalse(Files.exists(UPLOADS.resolve(file)));
	// Le jeton d'un compte supprime ne donne plus acces a rien
	mvc.perform(get("/categories").header("Authorization", member.bearer()))
		.andExpect(status().isUnauthorized());
    }

    // --- Inscription et connexion ---

    @ParameterizedTest
    @ValueSource(strings = { "1", "azertyuiop", "AZERTY1!", "Azertyuiop!", "Azertyuiop1" })
    void weakPasswordIsRefused(String password) throws Exception {
	mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
		.content(registerJson("faible", "faible@test.invalid", password))).andExpect(status().isBadRequest());
    }

    @Test
    void passwordTooLongForBcryptIsRefused() throws Exception {
	mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
		.content(registerJson("long", "long@test.invalid", "Aa1!" + "é".repeat(40))))
		.andExpect(status().isBadRequest());
    }

    @Test
    void invalidEmailIsRefused() throws Exception {
	mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
		.content(registerJson("pasunemail", "pasunemail", PASSWORD))).andExpect(status().isBadRequest());
    }

    @Test
    void emailOrNickNameAlreadyUsedIsAConflict() throws Exception {
	Member member = newMember();
	mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
		.content(registerJson("libre", member.email(), PASSWORD))).andExpect(status().isConflict());
	mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
		.content(registerJson(member.nickName(), "libre@test.invalid", PASSWORD)))
		.andExpect(status().isConflict());
    }

    @Test
    void wrongPasswordAndUnknownEmailGiveTheSameAnswer() throws Exception {
	Member member = newMember();
	String wrong = mvc.perform(post("/auth/authenticate").contentType(MediaType.APPLICATION_JSON)
		.content(loginJson(member.email(), "Mauvais1!"))).andExpect(status().isUnauthorized())
		.andReturn().getResponse().getContentAsString();
	String unknown = mvc.perform(post("/auth/authenticate").contentType(MediaType.APPLICATION_JSON)
		.content(loginJson("inconnu@test.invalid", "Mauvais1!"))).andExpect(status().isUnauthorized())
		.andReturn().getResponse().getContentAsString();
	assertEquals(wrong, unknown);
    }

    @Test
    void passwordGuessingIsBlocked() throws Exception {
	Member member = newMember();
	for (int i = 0; i < 5; i++) {
	    mvc.perform(post("/auth/authenticate").contentType(MediaType.APPLICATION_JSON)
		    .content(loginJson(member.email(), "Mauvais1!"))).andExpect(status().isUnauthorized());
	}
	// Meme le bon mot de passe est refuse pendant le blocage
	mvc.perform(post("/auth/authenticate").contentType(MediaType.APPLICATION_JSON)
		.content(loginJson(member.email(), PASSWORD))).andExpect(status().isTooManyRequests())
		.andExpect(header().exists("Retry-After"));
	// Un autre membre, ou le meme depuis une autre adresse, n'est pas gene
	newMember();
	mvc.perform(post("/auth/authenticate").contentType(MediaType.APPLICATION_JSON)
		.content(loginJson(member.email(), PASSWORD)).with(request -> {
		    request.setRemoteAddr("203.0.113.9");
		    return request;
		})).andExpect(status().isOk());
    }

    @Test
    void invalidTokenIsRefusedButPublicPagesStillWork() throws Exception {
	mvc.perform(get("/categories").header("Authorization", "Bearer nimporte.quoi.ici"))
		.andExpect(status().isUnauthorized());
	mvc.perform(get("/annonces").header("Authorization", "Bearer nimporte.quoi.ici"))
		.andExpect(status().isOk());
    }
}
