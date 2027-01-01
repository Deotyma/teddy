package com.teddy_blue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/** Mot de passe oublie : du lien recu par e-mail a la nouvelle connexion. */
@TestPropertySource(properties = { "teddyblue.site-url=https://site.test/", "teddyblue.mail.from=site@site.test" })
class ApiPasswordResetTests extends BaseMvcTests {

    private static final String NEW_PASSWORD = "Nouveau2!";
    private static final String LINK = "https://site.test/nouveau-mot-de-passe#";
    private static int lastAddress = 0;

    @MockitoBean
    private JavaMailSender sender;

    private String address;

    /** Chaque test a sa propre adresse IP, pour ne pas partager les limites. */
    @BeforeEach
    void newAddress() {
	address = "10.0.0." + ++lastAddress;
    }

    private ResultActions send(String url, String json) throws Exception {
	return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json).with(request -> {
	    request.setRemoteAddr(address);
	    return request;
	}));
    }

    private ResultActions ask(String email) throws Exception {
	return send("/auth/forgot-password", "{\"email\":\"%s\"}".formatted(email));
    }

    private ResultActions reset(String token, String password) throws Exception {
	return send("/auth/reset-password", "{\"token\":\"%s\",\"password\":\"%s\"}".formatted(token, password));
    }

    private ResultActions login(Member member, String password) throws Exception {
	return send("/auth/authenticate", loginJson(member.email(), password));
    }

    private SimpleMailMessage nextMail() {
	ArgumentCaptor<SimpleMailMessage> mail = ArgumentCaptor.forClass(SimpleMailMessage.class);
	verify(sender, timeout(5000)).send(mail.capture());
	clearInvocations(sender);
	return mail.getValue();
    }

    private String tokenFor(Member member) throws Exception {
	ask(member.email()).andExpect(status().isNoContent());
	return nextMail().getText().split(LINK)[1].split("\\s")[0];
    }

    @Test
    void memberChoosesANewPasswordWithTheLink() throws Exception {
	Member member = newMember();
	ask(member.email().toUpperCase()).andExpect(status().isNoContent());
	SimpleMailMessage mail = nextMail();
	assertEquals(member.email(), mail.getTo()[0]);
	assertEquals("site@site.test", mail.getFrom());
	assertTrue(mail.getText().contains(member.email()));

	reset(mail.getText().split(LINK)[1].split("\\s")[0], NEW_PASSWORD).andExpect(status().isNoContent());
	login(member, PASSWORD).andExpect(status().isUnauthorized());
	login(member, NEW_PASSWORD).andExpect(status().isOk());
	assertEquals("Votre mot de passe a été changé", nextMail().getSubject());
    }

    @Test
    void unknownEmailGetsTheSameAnswerAndNoMail() throws Exception {
	ask("inconnu-reset@test.invalid").andExpect(status().isNoContent());
	verify(sender, after(500).never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void linkWorksOnlyOnceAndCancelsOlderLinks() throws Exception {
	Member member = newMember();
	String older = tokenFor(member);
	String token = tokenFor(member);
	reset(token, NEW_PASSWORD).andExpect(status().isNoContent());
	reset(token, "Encore33!").andExpect(status().isGone());
	reset(older, "Encore33!").andExpect(status().isGone());
	login(member, NEW_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void weakPasswordIsRefusedAndTheLinkStillWorks() throws Exception {
	String token = tokenFor(newMember());
	reset(token, "faible").andExpect(status().isBadRequest());
	reset(token, NEW_PASSWORD).andExpect(status().isNoContent());
    }

    @Test
    void wrongOrExpiredLinkIsRefused() throws Exception {
	Member member = newMember();
	String token = tokenFor(member);
	reset("", NEW_PASSWORD).andExpect(status().isGone());
	reset("faux", NEW_PASSWORD).andExpect(status().isGone());
	reset(token.substring(0, token.length() - 4) + "AAAA", NEW_PASSWORD).andExpect(status().isGone());
	// Meme cle que BaseMvcTests, avec une date passee
	String expired = Jwts.builder().subject(String.valueOf(member.id())).expiration(new Date(0))
		.signWith(Keys.hmacShaKeyFor(new byte[48]), Jwts.SIG.HS256).compact();
	reset(expired, NEW_PASSWORD).andExpect(status().isGone());
	login(member, PASSWORD).andExpect(status().isOk());
    }

    @Test
    void loginTokenAndResetTokenAreNotInterchangeable() throws Exception {
	Member member = newMember();
	reset(member.token(), NEW_PASSWORD).andExpect(status().isGone());
	mvc.perform(get("/users/" + member.id()).header("Authorization", "Bearer " + tokenFor(member)))
		.andExpect(status().isUnauthorized());
    }

    @Test
    void connectedDevicesAreSignedOut() throws Exception {
	Member member = newMember();
	mvc.perform(get("/users/" + member.id()).header("Authorization", member.bearer())).andExpect(status().isOk());
	reset(tokenFor(member), NEW_PASSWORD).andExpect(status().isNoContent());
	mvc.perform(get("/users/" + member.id()).header("Authorization", member.bearer()))
		.andExpect(status().isUnauthorized());
    }

    @Test
    void memberBlockedByFailedLoginsCanSignInAfterTheReset() throws Exception {
	Member member = newMember();
	for (int i = 0; i < 5; i++) {
	    login(member, "Mauvais1!").andExpect(status().isUnauthorized());
	}
	login(member, PASSWORD).andExpect(status().isTooManyRequests());
	reset(tokenFor(member), NEW_PASSWORD).andExpect(status().isNoContent());
	login(member, NEW_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void requestsAreLimitedEvenForAnUnknownEmail() throws Exception {
	for (int i = 0; i < 3; i++) {
	    ask("limite@test.invalid").andExpect(status().isNoContent());
	}
	ask("limite@test.invalid").andExpect(status().isTooManyRequests());
	// Limite par adresse IP, toutes adresses e-mail confondues
	for (int i = 0; i < 17; i++) {
	    ask("limite" + i + "@test.invalid").andExpect(status().isNoContent());
	}
	ask("autre@test.invalid").andExpect(status().isTooManyRequests());
	verify(sender, never()).send(any(SimpleMailMessage.class));
    }
}
