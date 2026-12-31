package com.teddy_blue;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

/** Competences d'une annonce : de 1 a 3, choisies dans la liste. */
class ApiSkillTests extends BaseMvcTests {

    @Test
    void visitorCanReadTheSkillList() throws Exception {
	mvc.perform(get("/skills")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(6)))
		.andExpect(jsonPath("$[0].id").isNumber())
		.andExpect(jsonPath("$[2].label").value("Motricité fine"));
    }

    @Test
    void annonceAcceptsOneSkill() throws Exception {
	Member member = newMember();
	publish(member, "Une competence", skill("IMITER")).andExpect(status().isOk());
	mvc.perform(get("/annonces/" + idOfAnnonce("Une competence"))).andExpect(status().isOk())
		.andExpect(jsonPath("$.skills[*].label", contains("Imiter")));
    }

    @Test
    void annonceAcceptsThreeSkills() throws Exception {
	Member member = newMember();
	publish(member, "Trois competences", skill("INTERAGIR"), skill("COMMUNIQUER"), skill("IMITER"))
		.andExpect(status().isOk());
	mvc.perform(get("/annonces/" + idOfAnnonce("Trois competences"))).andExpect(status().isOk())
		.andExpect(jsonPath("$.skills[*].label", contains("Communiquer", "Imiter", "Interagir")));
    }

    @Test
    void annonceRefusesNoSkillAndFourSkills() throws Exception {
	Member member = newMember();
	publish(member, "Refusee").andExpect(status().isBadRequest());
	publish(member, "Refusee", "").andExpect(status().isBadRequest());
	publish(member, "Refusee", skill("IMITER"), skill("INTERAGIR"), skill("COMMUNIQUER"),
		skill("MOTRICITE_FINE")).andExpect(status().isBadRequest());
	assertEquals(0, countTitled("Refusee"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "999999", "-1", "abc" })
    void annonceRefusesUnknownSkillAndKeepsNoPhoto(String wrongId) throws Exception {
	Member member = newMember();
	long before = uploads();
	mvc.perform(withSkills(annonceForm(multipart("/annonces").file(photo()), "Inconnue", member.id()),
		skill("IMITER"), wrongId).header("Authorization", member.bearer()))
		.andExpect(status().isBadRequest());
	assertEquals(0, countTitled("Inconnue"));
	assertEquals(before, uploads());
    }

    @Test
    void ownerCanChangeSkills() throws Exception {
	Member member = newMember();
	publish(member, "A changer", skill("IMITER"), skill("INTERAGIR")).andExpect(status().isOk());
	long id = idOfAnnonce("A changer");

	update(member, id, skill("IMITER"), skill("MOTRICITE_GLOBALE")).andExpect(status().is2xxSuccessful());
	mvc.perform(get("/annonces/" + id))
		.andExpect(jsonPath("$.skills[*].label", contains("Imiter", "Motricité globale")));

	update(member, id).andExpect(status().isBadRequest());
	update(member, id, "999999").andExpect(status().isBadRequest());
	mvc.perform(get("/annonces/" + id))
		.andExpect(jsonPath("$.skills[*].label", contains("Imiter", "Motricité globale")));
    }

    @Test
    void visitorCanFilterBySkill() throws Exception {
	Member member = newMember();
	publish(member, "Perles", skill("MOTRICITE_FINE"), skill("IMITER")).andExpect(status().isOk());
	publish(member, "Ballon", skill("MOTRICITE_GLOBALE")).andExpect(status().isOk());

	mvc.perform(get("/annonces").param("skillId", skill("MOTRICITE_FINE"))).andExpect(status().isOk())
		.andExpect(jsonPath("$[*].title", hasItem("Perles")))
		.andExpect(jsonPath("$[*].title", not(hasItem("Ballon"))))
		// l'annonce filtree garde toutes ses competences
		.andExpect(jsonPath("$[?(@.title == 'Perles')].skills[*].label",
			contains("Imiter", "Motricité fine")));
	mvc.perform(get("/annonces").param("skillId", "999999")).andExpect(status().isOk())
		.andExpect(jsonPath("$", empty()));
    }

    @Test
    void olderAnnonceWithoutSkillIsStillShown() throws Exception {
	long id = jdbc.queryForObject("select id from t_annonces where title = 'Sports Equipment'", Long.class);
	mvc.perform(get("/annonces/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.skills", empty()));
    }

    @Test
    void deletingAnAnnonceKeepsTheSkills() throws Exception {
	Member member = newMember();
	publish(member, "Effacee", skill("IMITER")).andExpect(status().isOk());
	long id = idOfAnnonce("Effacee");
	mvc.perform(delete("/annonces/delete/" + id).header("Authorization", member.bearer()))
		.andExpect(status().isOk());
	assertEquals(0, jdbc.queryForObject("select count(*) from t_annonces_skills where annonce_id = ?",
		Integer.class, id));
	assertEquals(6, jdbc.queryForObject("select count(*) from t_skills", Integer.class));
    }

    /** La migration doit pouvoir passer sur une base deja a jour sans rien changer. */
    @Test
    void migrationCanBeRunAgain() throws Exception {
	jdbc.execute(Files.readString(Path.of("../teddyDB/migrations/2026-12-31_skills.sql")));
	assertEquals(6, jdbc.queryForObject("select count(*) from t_skills", Integer.class));
    }

    private ResultActions publish(Member member, String title, String... skillIds) throws Exception {
	return mvc.perform(withSkills(annonceForm(multipart("/annonces"), title, member.id()), skillIds)
		.header("Authorization", member.bearer()));
    }

    private ResultActions update(Member member, long id, String... skillIds) throws Exception {
	return mvc.perform(withSkills(annonceForm(multipart(HttpMethod.PATCH, "/annonces/update/" + id),
		"A changer", member.id()), skillIds).header("Authorization", member.bearer()));
    }

    /** Remplace la competence mise par defaut dans le formulaire. */
    private static MockMultipartHttpServletRequestBuilder withSkills(MockMultipartHttpServletRequestBuilder form,
	    String... skillIds) {
	form.with(request -> {
	    request.removeParameter("skillIds");
	    request.addParameter("skillIds", skillIds);
	    return request;
	});
	return form;
    }

    private String skill(String code) {
	return jdbc.queryForObject("select id from t_skills where code = ?", String.class, code);
    }

    private long idOfAnnonce(String title) {
	return jdbc.queryForObject("select id from t_annonces where title = ?", Long.class, title);
    }

    private int countTitled(String title) {
	return jdbc.queryForObject("select count(*) from t_annonces where title = ?", Integer.class, title);
    }

    private static long uploads() throws Exception {
	try (Stream<Path> files = Files.list(UPLOADS)) {
	    return files.count();
	}
    }
}
