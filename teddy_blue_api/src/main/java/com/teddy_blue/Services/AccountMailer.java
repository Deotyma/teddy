package com.teddy_blue.Services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.teddy_blue.Entities.User;
import com.teddy_blue.config.JwtService;

/** E-mails sur le compte d'un membre. Reglages : voir "E-mails" dans le README. */
@Component
public class AccountMailer {

    private static final Logger LOG = LoggerFactory.getLogger(AccountMailer.class);

    /** Absent tant que spring.mail.host n'est pas rempli. */
    private final JavaMailSender sender;
    private final String siteUrl;
    private final String from;
    private final boolean logOnly;

    public AccountMailer(ObjectProvider<JavaMailSender> sender, @Value("${teddyblue.site-url:}") String siteUrl,
	    @Value("${teddyblue.mail.from:}") String from, @Value("${teddyblue.mail.log-only:false}") boolean logOnly) {
	this.sender = sender.getIfAvailable();
	this.siteUrl = siteUrl.strip().replaceAll("/+$", "");
	this.from = from.strip();
	this.logOnly = logOnly;
    }

    public void checkReady() {
	if (siteUrl.isEmpty() || (!logOnly && ((sender == null) || from.isEmpty()))) {
	    LOG.error("E-mail impossible : remplir teddyblue.site-url, teddyblue.mail.from et spring.mail.host.");
	    throw new MailNotConfiguredException();
	}
    }

    public void sendResetLink(User user, String token) {
	// Apres le # : le navigateur n'envoie pas le jeton au serveur, il n'apparait dans aucun journal
	send(user, "Choisir un nouveau mot de passe", """
		Bonjour %s,

		Pour choisir un nouveau mot de passe Teddy Blue, ouvrez ce lien :

		%s/nouveau-mot-de-passe#%s

		Le lien marche une seule fois, pendant %d minutes.
		Votre adresse de connexion est : %s

		Si vous n'avez rien demandé, ignorez cet e-mail : votre mot de passe ne change pas.

		Teddy Blue
		""".formatted(user.getFirstName(), siteUrl, token, JwtService.RESET_DURATION.toMinutes(), user.getEmail()));
    }

    public void sendPasswordChanged(User user) {
	send(user, "Votre mot de passe a été changé", """
		Bonjour %s,

		Le mot de passe de votre compte Teddy Blue vient d'être changé.
		Les appareils déjà connectés ont été déconnectés.

		Si ce n'est pas vous, choisissez tout de suite un nouveau mot de passe :

		%s/mot-de-passe-oublie

		Teddy Blue
		""".formatted(user.getFirstName(), siteUrl));
    }

    private void send(User user, String subject, String text) {
	if (logOnly) {
	    LOG.info("E-mail non envoye (teddyblue.mail.log-only) : {}\n{}", subject, text);
	    return;
	}
	SimpleMailMessage message = new SimpleMailMessage();
	message.setFrom(from);
	message.setTo(user.getEmail());
	message.setSubject(subject);
	message.setText(text);
	try {
	    sender.send(message);
	} catch (MailException ex) {
	    LOG.error("E-mail non envoye au membre {}", user.getId(), ex);
	}
    }
}
