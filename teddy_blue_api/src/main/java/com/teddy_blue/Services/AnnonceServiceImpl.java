package com.teddy_blue.Services;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.teddy_blue.Entities.Annonce;
import com.teddy_blue.Entities.Category;
import com.teddy_blue.Entities.Locality;
import com.teddy_blue.Entities.SharingMethod;
import com.teddy_blue.Entities.User;
import com.teddy_blue.Repositories.AnnonceRepository;
import com.teddy_blue.Repositories.AnnonceSpecifications;
import com.teddy_blue.Repositories.CategoryRepository;
import com.teddy_blue.Repositories.SharingMethodRepository;
import com.teddy_blue.Repositories.UserRepository;
import com.teddy_blue.dtos.AnnonceContact;
import com.teddy_blue.dtos.AnnonceCreate;
import com.teddy_blue.dtos.AnnonceItem;
import com.teddy_blue.dtos.AnnonceSearch;
import com.teddy_blue.dtos.AnnonceUpdate;
import com.teddy_blue.dtos.SearchCriteria;
import com.teddy_blue.dtos.SkillItem;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class AnnonceServiceImpl implements AnnonceService {

    private final AnnonceRepository annonceRepository;
    private final LocalityService localityService;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final SharingMethodRepository sharingMethodRepository;
    private final SkillService skillService;
    private final FileStorage fileStorage;

    public AnnonceServiceImpl(FileStorage fileStorage, AnnonceRepository annonceRepository,LocalityService localityService, UserRepository userRepository, CategoryRepository categoryRepository, SharingMethodRepository sharingMethodRepository, SkillService skillService) {
        this.annonceRepository = annonceRepository;
        this.localityService = localityService;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.sharingMethodRepository = sharingMethodRepository;
        this.skillService = skillService;
        this.fileStorage = fileStorage;
    }
    
    private AnnonceItem convertToAnnonceItem(Annonce annonce) {
        AnnonceItem item = new AnnonceItem();
        item.setId(annonce.getId());
        item.setTitle(annonce.getTitle());
        item.setTextAnnonce(annonce.getTextAnnonce());
        item.setPhotoLink(annonce.getPhotoLink());
        item.setDateAdded(annonce.getDateAdded()); 
        
        if (annonce.getLocality() != null) {
            item.setLocalityId(annonce.getLocality().getId());
            item.setLocalityId(annonce.getLocality().getLocalityId()); // Assuming Locality has getName method
        }
        
        if (annonce.getUser() != null) {
            item.setUserId(annonce.getUser().getId());
        }
        if (annonce.getCategory() != null) {
            item.setCategoryId(annonce.getCategory().getId());
            item.setCategoryName(annonce.getCategory().getCategoryName()); // Assuming Category has getName method
        }
        if (annonce.getSharingMethod() != null) {
            item.setSharingMethodId(annonce.getSharingMethod().getId());
            item.setSharingMethodName(annonce.getSharingMethod().getSharingMethodName()); // Assuming SharingMethod has getName method
        }
        item.setSkills(annonce.getSkills().stream().map(SkillItem::of)
                .sorted(Comparator.comparing(SkillItem::id)).toList());
        return item;
    }

    @Override
    public void createAnnonce(AnnonceCreate inputs, Long currentUserId) {
	Annonce entity = new Annonce();
        entity.setTitle(inputs.getTitle());
        entity.setTextAnnonce(inputs.getTextAnnonce());
        
        // Set Locality
        Locality locality = localityService.findOrCreate(inputs.getZipCode(), inputs.getCityCode())
                .orElseThrow(() -> new EntityNotFoundException("Localité introuvable pour les codes fournis."));
            entity.setLocality(locality);

        // Set User
        User user = userRepository.findById(currentUserId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));
        entity.setUser(user);

        // Set SharingMethod
        SharingMethod sharingMethod = sharingMethodRepository.findById(inputs.getSharingMethodId())
            .orElseThrow(() -> new EntityNotFoundException("Sharing Method not found"));
        entity.setSharingMethod(sharingMethod);

        // Set Category
        @SuppressWarnings("null")
        Category category = categoryRepository.findById(inputs.getCategoryId())
            .orElseThrow(() -> new EntityNotFoundException("Category not found"));
        entity.setCategory(category);

        entity.setSkills(skillService.findAllByIds(inputs.getSkillIds()));

        // En dernier : aucune photo ne reste sur le disque si l'annonce est refusee
        if (hasPhoto(inputs.getPhotoLink())) {
            entity.setPhotoLink(fileStorage.store(inputs.getPhotoLink(), UUID.randomUUID().toString()));
        }

        annonceRepository.save(entity);
    }

    @SuppressWarnings("null")
    @Override
    public Optional<AnnonceItem> getAnnonceById(Long id) {
        return annonceRepository.findById(id)
            .map(this::convertToAnnonceItem);
    }

    @Override
    public List<AnnonceItem> searchAnnonces(AnnonceSearch search) {
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "dateAdded", "id");
        return annonceRepository.findAll(AnnonceSpecifications.matching(search), newestFirst).stream()
            .map(this::convertToAnnonceItem)
            .collect(Collectors.toList());
    }

    @Override
    public SearchCriteria getSearchCriteria() {
        Sort byId = Sort.by("id");
        return new SearchCriteria(annonceRepository.findLocalities(), categoryRepository.findAll(byId),
                sharingMethodRepository.findAll(byId), skillService.findAll());
    }

    @Transactional
    @Override
    public void updateAnnonce(Long id, AnnonceUpdate inputs, Long currentUserId) {
        @SuppressWarnings("null")
        Optional<Annonce> annonceOpt = annonceRepository.findById(id);
        if (annonceOpt.isPresent()) {
            Annonce entity = annonceOpt.get();
            checkOwner(entity, currentUserId);
            entity.setTitle(inputs.getTitle());
            entity.setTextAnnonce(inputs.getTextAnnonce());
	 // Set Locality
	    Locality locality = localityService.findOrCreate(inputs.getZipCode(), inputs.getCityCode())
		        .orElseThrow(() -> new EntityNotFoundException("Localité introuvable pour les codes fournis."));
		    entity.setLocality(locality);


	        // Set SharingMethod
	        SharingMethod sharingMethod = sharingMethodRepository.findById(inputs.getSharingMethodId())
	            .orElseThrow(() -> new EntityNotFoundException("Sharing Method not found"));
	        entity.setSharingMethod(sharingMethod);

	        // Set Category
	        @SuppressWarnings("null")
            Category category = categoryRepository.findById(inputs.getCategoryId())
	            .orElseThrow(() -> new EntityNotFoundException("Category not found"));
	        entity.setCategory(category);

	        entity.setSkills(skillService.findAllByIds(inputs.getSkillIds()));

	        // En dernier : l'ancienne photo est gardee si la modification est refusee
	        if (hasPhoto(inputs.getPhotoLink())) {
	            String original = entity.getPhotoLink();
	            String baseName = UUID.randomUUID().toString();
	            entity.setPhotoLink(fileStorage.replace(inputs.getPhotoLink(), baseName, original));
	        }

	        annonceRepository.save(entity);
        }
        else {
            throw new EntityNotFoundException("Annonce with ID " + id + " not found");
        }
    }

    @Transactional
    @Override
    public void deleteAnnonce(Long id, Long currentUserId) {
        @SuppressWarnings("null")
        Optional<Annonce> annonceOpt = annonceRepository.findById(id);
        if (annonceOpt.isPresent()) {
            Annonce entity = annonceOpt.get();
            checkOwner(entity, currentUserId);
            String fullName = entity.getPhotoLink();
            annonceRepository.delete(entity);
            fileStorage.delete(fullName);
        }
        else {
            throw new EntityNotFoundException("Annonce with ID " + id + " not found");
        }
    }

    @Override
    public List<AnnonceItem> getAnnoncesByUserId(Long userId) {
        List<Annonce> annonces = annonceRepository.findByUserId(userId);
        return annonces.stream()
                       .map(this::convertToAnnonceItem)
                       .collect(Collectors.toList());
    }

    @Override
    public List<AnnonceItem> getLatestThreeAnnonces() {
        Pageable pageable = PageRequest.of(0, 3, Sort.by(Sort.Direction.DESC, "dateAdded"));
        Page<Annonce> page = annonceRepository.findAll(pageable);
        return page.getContent()
                   .stream()
                   .map(this::convertToAnnonceItem)
                   .collect(Collectors.toList());
    }

    @Override
    public AnnonceContact getContact(Long id) {
        User owner = annonceRepository.findById(id).map(Annonce::getUser)
                .orElseThrow(() -> new EntityNotFoundException("Annonce with ID " + id + " not found"));
        return new AnnonceContact(owner.getEmail());
    }

    @Override
    public void deletePhotosOfUser(Long userId) {
        annonceRepository.findByUserId(userId).forEach(annonce -> fileStorage.delete(annonce.getPhotoLink()));
    }

    /** La photo est facultative : le formulaire peut ne rien envoyer. */
    private static boolean hasPhoto(MultipartFile photo) {
        return (photo != null) && !photo.isEmpty();
    }

    private static void checkOwner(Annonce annonce, Long currentUserId) {
        if ((annonce.getUser() == null) || !annonce.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Seul l'auteur peut changer cette annonce.");
        }
    }
}
