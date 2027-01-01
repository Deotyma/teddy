package com.teddy_blue.Controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.teddy_blue.Entities.User;
import com.teddy_blue.Services.AnnonceService;
import com.teddy_blue.dtos.AnnonceContact;
import com.teddy_blue.dtos.AnnonceCreate;
import com.teddy_blue.dtos.AnnonceItem;
import com.teddy_blue.dtos.AnnonceSearch;
import com.teddy_blue.dtos.AnnonceUpdate;
import com.teddy_blue.dtos.SearchCriteria;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/annonces")
public class AnnonceController {

    private final AnnonceService annonceService;

    @Autowired
    public AnnonceController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }

    @PostMapping
    public ResponseEntity<Void> createAnnonce(@AuthenticationPrincipal User user, @ModelAttribute @Valid AnnonceCreate annonceCreate) {
        annonceService.createAnnonce(annonceCreate, user.getId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public Optional<AnnonceItem> getAnnonceById(@PathVariable Long id) {
	 return annonceService.getAnnonceById(id);
       
    }

    /** Public, comme la liste des annonces. */
    @GetMapping("/criteria")
    public SearchCriteria getSearchCriteria() {
        return annonceService.getSearchCriteria();
    }

    @GetMapping
    public List<AnnonceItem> searchAnnonces(AnnonceSearch search) {
        return annonceService.searchAnnonces(search);
    }
    
    /** Reserve aux membres : l'e-mail n'apparait plus dans les annonces publiques. */
    @GetMapping("/{id}/contact")
    public AnnonceContact getContact(@PathVariable Long id) {
        return annonceService.getContact(id);
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<AnnonceItem>> getAnnoncesByUserId(@PathVariable Long userId) {
        List<AnnonceItem> annonces = annonceService.getAnnoncesByUserId(userId);
        return ResponseEntity.ok(annonces);
    }
    
    @GetMapping("/lastest")
    public ResponseEntity<List<AnnonceItem>> getLatestAnnonces() {
        List<AnnonceItem> latestAnnonces = annonceService.getLatestThreeAnnonces();
        return ResponseEntity.ok(latestAnnonces);
    }

    @PatchMapping("/update/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> updateAnnonce(@AuthenticationPrincipal User user, @PathVariable Long id, @ModelAttribute @Valid AnnonceUpdate inputs) {
	annonceService.updateAnnonce(id, inputs, user.getId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteAnnonce(@AuthenticationPrincipal User user, @PathVariable Long id) {
        annonceService.deleteAnnonce(id, user.getId());
        return ResponseEntity.ok().build();
    }

}
