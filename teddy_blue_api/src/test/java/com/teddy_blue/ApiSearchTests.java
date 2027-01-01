package com.teddy_blue;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Recherche d'annonces par un visiteur, sans compte. */
class ApiSearchTests extends BaseMvcTests {

    private static boolean published;

    @BeforeEach
    void publishOnce() throws Exception {
	if (published) {
	    return;
	}
	Member member = newMember();
	publish(member, "Puzzle Forêt", "75001", "paris", "toy", "give", "IMITER");
	publish(member, "Puzzle Mer", "69001", "lyon", "toy", "sell", "INTERAGIR");
	publish(member, "Livre Été 100%", "75001", "paris", "book", "give", "INTERAGIR");
	published = true;
    }

    @ParameterizedTest
    @ValueSource(strings = { "forêt", "FORET", "  puzzle   foret ", "FORÊT puzzle" })
    void textIgnoresCaseAccentsAndWordOrder(String text) throws Exception {
	expectTitles(contains("Puzzle Forêt"), "q", text);
    }

    @Test
    void textIsAlsoSearchedInTheDescription() throws Exception {
	expectTitles(contains("Sports Equipment"), "q", "special needs");
    }

    @Test
    void specialCharactersAreNotWildcards() throws Exception {
	expectTitles(contains("Livre Été 100%"), "q", "%");
	expectTitles(empty(), "q", "_");
	expectTitles(empty(), "q", "l'ours");
    }

    @Test
    void eachCriterionFilters() throws Exception {
	expectTitles(contains("Livre Été 100%"), "categoryId", id("t_categories", "category", "book"));
	expectTitles(contains("Puzzle Mer"), "sharingMethodId", id("t_sharing_methods", "sharing_method", "sell"));
	expectTitles(contains("Puzzle Forêt"), "skillId", id("t_skills", "code", "IMITER"));
	expectTitles(containsInAnyOrder("Puzzle Mer", "Sports Equipment"), "localityId", town("69001"));
    }

    @Test
    void severalLocalitiesCanBeAsked() throws Exception {
	expectTitles(containsInAnyOrder("Puzzle Mer", "Sports Equipment", "Toys for children with autism"),
		"localityId", town("69001") + "," + town("94000"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "lyon", "LYÔN", "ly", "69001", "69", " Lyon (69) " })
    void placeIsATownOrAZipCode(String place) throws Exception {
	expectTitles(containsInAnyOrder("Puzzle Mer", "Sports Equipment"), "place", place);
    }

    @ParameterizedTest
    @ValueSource(strings = { "Grenoble", "38000", "yon", "9001", "Lyon 75", "%", "l'ours" })
    void unknownPlaceGivesNothingUnlessItHasNoWord(String place) throws Exception {
	expectTitles("%".equals(place) ? hasSize(6) : empty(), "place", place);
    }

    @Test
    void criteriaAddUp() throws Exception {
	expectTitles(contains("Puzzle Forêt"), "q", "puzzle", "localityId", town("75001"), "categoryId",
		id("t_categories", "category", "toy"), "sharingMethodId",
		id("t_sharing_methods", "sharing_method", "give"), "skillId", id("t_skills", "code", "IMITER"));
	expectTitles(empty(), "q", "puzzle", "skillId", id("t_skills", "code", "COMMUNIQUER"));
    }

    @Test
    void emptyCriteriaShowEverythingNewestFirst() throws Exception {
	mvc.perform(get("/annonces").param("q", " ").param("localityId", "").param("categoryId", ""))
		.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(6)))
		.andExpect(jsonPath("$[0].title").value("Livre Été 100%"));
    }

    @Test
    void wrongCriterionIsRefused() throws Exception {
	mvc.perform(get("/annonces").param("categoryId", "abc")).andExpect(status().isBadRequest());
    }

    @Test
    void visitorCanReadTheSearchLists() throws Exception {
	mvc.perform(get("/annonces/criteria")).andExpect(status().isOk())
		.andExpect(jsonPath("$.localities[*].cityCode", contains("creteil", "lyon", "paris")))
		.andExpect(jsonPath("$.categories[*].categoryName",
			contains("book", "toy", "educational material", "sport material")))
		.andExpect(jsonPath("$.sharingMethods[*].sharingMethodName",
			contains("looking for", "exchange", "give", "sell")))
		.andExpect(jsonPath("$.skills", hasSize(6)));
    }

    private void expectTitles(Matcher<?> titles, String... criteria) throws Exception {
	var request = get("/annonces");
	for (int i = 0; i < criteria.length; i += 2) {
	    request.param(criteria[i], criteria[i + 1]);
	}
	mvc.perform(request).andExpect(status().isOk()).andExpect(jsonPath("$[*].title", titles));
    }

    private void publish(Member member, String title, String zipCode, String city, String category, String method,
	    String skill) throws Exception {
	mvc.perform(multipart("/annonces").param("title", title).param("textAnnonce", "En bon etat")
		.param("zipCode", zipCode).param("cityCode", city)
		.param("categoryId", id("t_categories", "category", category))
		.param("sharingMethodId", id("t_sharing_methods", "sharing_method", method))
		.param("skillIds", id("t_skills", "code", skill))
		.header("Authorization", member.bearer())).andExpect(status().isOk());
    }

    private String town(String zipCode) {
	return id("t_localities", "zip_code", zipCode);
    }

    private String id(String table, String column, String value) {
	return jdbc.queryForObject("select id from " + table + " where " + column + " = ?", String.class, value);
    }
}
