package com.teddy_blue;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** Sans reglage d'e-mail, l'API demarre et le dit au lieu de faire croire a un envoi. */
class ApiMailNotConfiguredTests extends BaseMvcTests {

    @Test
    void forgottenPasswordSaysItIsUnavailable() throws Exception {
	mvc.perform(post("/auth/forgot-password").contentType(MediaType.APPLICATION_JSON)
		.content("{\"email\":\"inconnu@test.invalid\"}")).andExpect(status().isServiceUnavailable());
    }
}
