package com.teddy_blue;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;

/**
 * Base des tests de l'API : l'application complete, sur un PostgreSQL
 * temporaire cree avec le vrai schema du projet (teddyDB/schema.ddl.sql).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = { "file:../teddyDB/schema.ddl.sql",
	"classpath:db/data-test.dml.sql" }, executionPhase = ExecutionPhase.BEFORE_TEST_CLASS)
abstract class BaseMvcTests {

    protected static final String PASSWORD = "Azerty1!";

    /** Une image PNG valide de 1 pixel sur 1. */
    protected static final byte[] PNG = Base64.getDecoder().decode(
	    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==");

    protected static final Path UPLOADS;

    private static final EmbeddedPostgres POSTGRES;

    static {
	try {
	    UPLOADS = Files.createTempDirectory("teddy-uploads");
	    POSTGRES = EmbeddedPostgres.start();
	} catch (IOException ex) {
	    throw new UncheckedIOException(ex);
	}
    }

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
	registry.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl("postgres", "postgres"));
	registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
	registry.add("teddy_blue_api.uploads.location", UPLOADS::toString);
	registry.add("teddy_blue.security.jwt.secret",
		() -> Base64.getEncoder().encodeToString(new byte[48]));
	registry.add("teddy_blue.security.jwt.expiration", () -> "3600");
	registry.add("teddyblue.cors.enabled", () -> "true");
	registry.add("teddyblue.cors.allowed-origins", () -> "http://localhost:5173");
	registry.add("teddyblue.cors.allowed-methods", () -> "POST,GET,PUT,PATCH,DELETE");
    }

    /** Un membre inscrit et connecte. */
    protected record Member(long id, String email, String nickName, String token) {
	String bearer() {
	    return "Bearer " + token;
	}
    }

    protected static String registerJson(String nickName, String email, String password) {
	return """
		{"firstName":"Test","lastName":"Test","nickName":"%s","email":"%s","password":"%s"}
		""".formatted(nickName, email, password);
    }

    protected static String loginJson(String email, String password) {
	return """
		{"email":"%s","password":"%s"}
		""".formatted(email, password);
    }

    protected Member newMember() throws Exception {
	String nickName = "m" + UUID.randomUUID().toString().substring(0, 12);
	String email = nickName + "@test.invalid";
	mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
		.content(registerJson(nickName, email, PASSWORD))).andExpect(status().isOk());
	String body = mvc.perform(post("/auth/authenticate").contentType(MediaType.APPLICATION_JSON)
		.content(loginJson(email, PASSWORD))).andExpect(status().isOk())
		.andReturn().getResponse().getContentAsString();
	Number id = JsonPath.read(body, "$.userId");
	return new Member(id.longValue(), email, nickName, JsonPath.read(body, "$.accessToken"));
    }

    protected static MockMultipartFile photo() {
	return new MockMultipartFile("photoLink", "photo.png", MediaType.IMAGE_PNG_VALUE, PNG);
    }

    /** Remplit les champs du formulaire d'annonce, tels que le site les envoie. */
    protected MockMultipartHttpServletRequestBuilder annonceForm(MockMultipartHttpServletRequestBuilder builder,
	    String title, long userId) {
	builder.param("title", title).param("textAnnonce", "En bon etat")
		.param("zipCode", "75001").param("cityCode", "paris")
		.param("categoryId", idOf("t_categories")).param("sharingMethodId", idOf("t_sharing_methods"))
		.param("userId", String.valueOf(userId));
	return builder;
    }

    /** Publie une annonce avec photo et renvoie son identifiant. */
    protected long newAnnonce(Member owner, String title) throws Exception {
	mvc.perform(annonceForm(multipart("/annonces").file(photo()), title, owner.id())
		.header("Authorization", owner.bearer())).andExpect(status().isOk());
	return jdbc.queryForObject("select max(id) from t_annonces where title = ?", Long.class, title);
    }

    protected String photoOf(long annonceId) {
	return jdbc.queryForObject("select photo_link from t_annonces where id = ?", String.class, annonceId);
    }

    protected int count(String table, long id) {
	return jdbc.queryForObject("select count(*) from " + table + " where id = ?", Integer.class, id);
    }

    private String idOf(String table) {
	return jdbc.queryForObject("select min(id) from " + table, String.class);
    }
}
