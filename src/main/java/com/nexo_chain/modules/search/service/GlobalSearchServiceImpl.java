package com.nexo_chain.modules.search.service;

import com.nexo_chain.modules.categories.entity.CategoryEntity;
import com.nexo_chain.modules.categories.repository.CategoryRepository;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.incidents.entity.IncidentEntity;
import com.nexo_chain.modules.incidents.repository.IncidentRepository;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.modules.search.dto.GlobalSearchResultDTO;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.repository.ShipmentRepository;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.repository.UserRepository;
import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.boxes.repository.BoxRepository;
import com.nexo_chain.modules.pallets.entity.PalletEntity;
import com.nexo_chain.modules.pallets.repository.PalletRepository;
import com.nexo_chain.shared.security.CurrentUserService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class GlobalSearchServiceImpl implements GlobalSearchService {

    private final CurrentUserService currentUserService;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final LotRepository lotRepository;
    private final BoxRepository boxRepository;
    private final PalletRepository palletRepository;
    private final ShipmentRepository shipmentRepository;
    private final IncidentRepository incidentRepository;

    public GlobalSearchServiceImpl(
            CurrentUserService currentUserService,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            LotRepository lotRepository,
            BoxRepository boxRepository,
            PalletRepository palletRepository,
            ShipmentRepository shipmentRepository,
            IncidentRepository incidentRepository
    ) {
        this.currentUserService = currentUserService;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.lotRepository = lotRepository;
        this.boxRepository = boxRepository;
        this.palletRepository = palletRepository;
        this.shipmentRepository = shipmentRepository;
        this.incidentRepository = incidentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GlobalSearchResultDTO> search(String term, int limit) {
        if (term == null || term.isBlank()) {
            return List.of();
        }

        UUID companyFilter = currentUserService.isSuperAdmin() ? null : currentUserService.requireCurrentCompanyId();
        boolean superAdmin = currentUserService.isSuperAdmin();
        int perType = Math.max(1, Math.min(limit, 10));

        List<GlobalSearchResultDTO> results = new ArrayList<>();
        String pattern = "%" + term.toLowerCase(Locale.ROOT) + "%";

        if (superAdmin) {
            Specification<CompanyEntity> spec = (root, query, cb) ->
                    cb.or(
                            cb.like(cb.lower(root.get("name")), pattern),
                            cb.like(cb.lower(root.get("taxIdentifier")), pattern),
                            cb.like(cb.lower(root.get("email")), pattern)
                    );
            companyRepository.findAll(spec, PageRequest.of(0, perType))
                    .forEach(company -> results.add(new GlobalSearchResultDTO(
                            "COMPANY",
                            company.getId(),
                            company.getName(),
                            company.getTaxIdentifier() + " · " + company.getEmail(),
                            null
                    )));
        } else if (companyFilter != null) {
            companyRepository.findById(companyFilter)
                    .filter(company -> contains(company.getName(), term)
                            || contains(company.getTaxIdentifier(), term)
                            || contains(company.getEmail(), term))
                    .ifPresent(company -> results.add(new GlobalSearchResultDTO(
                            "COMPANY",
                            company.getId(),
                            company.getName(),
                            company.getTaxIdentifier() + " · " + company.getEmail(),
                            null
                    )));
        }

        Specification<UserEntity> userSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("fullName")), pattern),
                    cb.like(cb.lower(root.get("email")), pattern)
            ));
            if (companyFilter != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyFilter));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        userRepository.findAll(userSpec, PageRequest.of(0, perType))
                .forEach(user -> results.add(new GlobalSearchResultDTO(
                        "USER",
                        user.getId(),
                        user.getFullName(),
                        user.getEmail() + " · " + user.getRole().name(),
                        user.getId() != null && user.getImageFileName() != null
                                ? "/users/" + user.getId() + "/image" : null
                )));

        Specification<CategoryEntity> categorySpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
            ));
            if (companyFilter != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyFilter));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        categoryRepository.findAll(categorySpec, PageRequest.of(0, perType))
                .forEach(category -> results.add(new GlobalSearchResultDTO(
                        "CATEGORY",
                        category.getId(),
                        category.getName(),
                        category.getDescription(),
                        category.getId() != null && category.getImageFileName() != null
                                ? "/categories/" + category.getId() + "/image" : null
                )));

        Specification<ProductEntity> productSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("sku")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
            ));
            if (companyFilter != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyFilter));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        productRepository.findAll(productSpec, PageRequest.of(0, perType))
                .forEach(product -> results.add(new GlobalSearchResultDTO(
                        "PRODUCT",
                        product.getId(),
                        product.getName(),
                        product.getSku(),
                        product.getId() != null && product.getImageFileName() != null
                                ? "/products/" + product.getId() + "/image" : null
                )));

        Specification<LotEntity> lotSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.like(cb.lower(root.get("lotCode")), pattern));
            if (companyFilter != null) {
                predicates.add(cb.equal(root.get("originCompany").get("id"), companyFilter));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        lotRepository.findAll(lotSpec, PageRequest.of(0, perType))
                .forEach(lot -> results.add(new GlobalSearchResultDTO(
                        "LOT",
                        lot.getId(),
                        lot.getLotCode(),
                        lot.getProduct() != null ? lot.getProduct().getName() : null,
                        lot.getId() != null && lot.getImageFileName() != null
                                ? "/lots/" + lot.getId() + "/image" : null
                )));

        Specification<BoxEntity> boxSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.like(cb.lower(root.get("boxCode")), pattern));
            if (companyFilter != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyFilter));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        boxRepository.findAll(boxSpec, PageRequest.of(0, perType))
                .forEach(box -> results.add(new GlobalSearchResultDTO(
                        "BOX",
                        box.getId(),
                        box.getBoxCode(),
                        box.getStatus().name(),
                        null
                )));

        Specification<PalletEntity> palletSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.like(cb.lower(root.get("palletCode")), pattern));
            if (companyFilter != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyFilter));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        palletRepository.findAll(palletSpec, PageRequest.of(0, perType))
                .forEach(pallet -> results.add(new GlobalSearchResultDTO(
                        "PALLET",
                        pallet.getId(),
                        pallet.getPalletCode(),
                        pallet.getStatus().name(),
                        null
                )));

        Specification<ShipmentEntity> shipmentSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.like(cb.lower(root.get("shipmentCode")), pattern));
            if (companyFilter != null) {
                predicates.add(cb.or(
                        cb.equal(root.get("originCompany").get("id"), companyFilter),
                        cb.equal(root.get("destinationCompany").get("id"), companyFilter)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        shipmentRepository.findAll(shipmentSpec, PageRequest.of(0, perType))
                .forEach(shipment -> results.add(new GlobalSearchResultDTO(
                        "SHIPMENT",
                        shipment.getId(),
                        shipment.getShipmentCode(),
                        shipment.getStatus().name(),
                        null
                )));

        Specification<IncidentEntity> incidentSpec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("incidentCode")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
            ));
            if (companyFilter != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyFilter));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        incidentRepository.findAll(incidentSpec, PageRequest.of(0, perType))
                .forEach(incident -> results.add(new GlobalSearchResultDTO(
                        "INCIDENT",
                        incident.getId(),
                        incident.getIncidentCode(),
                        incident.getIncidentType().name() + " · " + incident.getSeverity().name(),
                        null
                )));

        return results;
    }

    private boolean contains(String value, String term) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT));
    }
}
