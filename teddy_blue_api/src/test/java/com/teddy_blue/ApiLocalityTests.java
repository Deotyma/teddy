package com.teddy_blue;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Une ville est ajoutee a sa premiere utilisation, puis reutilisee. */
class ApiLocalityTests extends BaseMvcTests {

    @Test
    void newTownIsAddedOnceThenReused() throws Exception {
	Member member = newMember();
	publish(member, "Premiere", "38000", "Grenoble").andExpect(status().isOk());
	publish(member, "Deuxieme", "38000", "GRENOBLE").andExpect(status().isOk());
	assertEquals(1, towns("38000"));
	assertEquals(localityOf("Premiere"), localityOf("Deuxieme"));
	mvc.perform(get("/localities/" + localityOf("Premiere"))).andExpect(status().isOk())
		.andExpect(jsonPath("$.cityCode").value("Grenoble"))
		.andExpect(jsonPath("$.longitude").value(5.7155)).andExpect(jsonPath("$.latitude").value(45.1842));
    }

    @Test
    void knownTownIsFoundWhateverTheSpelling() throws Exception {
	Member member = newMember();
	publish(member, "Vitry", "94400", "Vitry-sur-Seine").andExpect(status().isOk());
	publish(member, "Creteil", "94000", "Créteil").andExpect(status().isOk());
	assertEquals(1, towns("94400"));
	assertEquals(1, towns("94000"));
    }

    @Test
    void unknownTownIsRefused() throws Exception {
	Member member = newMember();
	publish(member, "Refusee", "38000", "Lyon").andExpect(status().isNotFound());
	publish(member, "Refusee", "99999", "Nulle part").andExpect(status().isNotFound());
	assertEquals(0, towns("99999"));
    }

    @Test
    void directoryFailureIsReported() throws Exception {
	publish(newMember(), "Panne", "99500", "Ville").andExpect(status().isServiceUnavailable());
	mvc.perform(get("/localities/search").param("zipCode", "99500")).andExpect(status().isOk())
		.andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void searchOffersEveryTownWithoutSavingThem() throws Exception {
	mvc.perform(get("/localities/search").param("zipCode", "01400")).andExpect(status().isOk())
		.andExpect(jsonPath("$", hasSize(2)))
		.andExpect(jsonPath("$[0].cityCode").value("Châtillon-sur-Chalaronne"))
		.andExpect(jsonPath("$[0].zipCode").value("01400"));
	assertEquals(0, towns("01400"));
	mvc.perform(get("/localities/search").param("zipCode", "94400")).andExpect(status().isOk())
		.andExpect(jsonPath("$", hasSize(1)));
    }

    private ResultActions publish(Member member, String title, String zipCode, String city) throws Exception {
	return mvc.perform(annonceForm(multipart("/annonces").file(photo()), title, member.id()).with(request -> {
	    request.setParameter("zipCode", zipCode);
	    request.setParameter("cityCode", city);
	    return request;
	}).header("Authorization", member.bearer()));
    }

    private int towns(String zipCode) {
	return jdbc.queryForObject("select count(*) from t_localities where zip_code = ?", Integer.class, zipCode);
    }

    private Long localityOf(String title) {
	return jdbc.queryForObject("select locality_id from t_annonces where title = ?", Long.class, title);
    }
}
