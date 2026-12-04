package com.landledger.controller;

import com.landledger.model.*;
import com.landledger.repository.*;
import com.landledger.service.BlockchainService;
import com.landledger.service.LandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lands")
public class LandController {
    private final LandService landService;
    private final LandParcelRepository lands;
    private final SaleRequestRepository sales;
    private final LienRepository liens;
    private final ConsentRepository consents;
    private final PersonRepository people;
    private final BlockchainService blockchain;

    public LandController(LandService landService, LandParcelRepository lands,
                          SaleRequestRepository sales, LienRepository liens,
                          ConsentRepository consents, PersonRepository people, BlockchainService blockchain) {
        this.landService = landService;
        this.lands = lands;
        this.sales = sales;
        this.liens = liens;
        this.consents = consents;
        this.people = people;
        this.blockchain = blockchain;
    }

    @GetMapping
    public List<LandParcel> myLands(@RequestAttribute("ownerId") String ownerId,
                                   @RequestAttribute("role") String role) {
        if ("OWNER".equals(role) || "BUYER".equals(role)) {
            return landService.landsForOwner(ownerId);
        }
        return lands.findAll();
    }

    @GetMapping("/{landId}")
    public ResponseEntity<?> get(@PathVariable String landId) {
        LandParcel land = landService.getLand(landId);
        if (land == null) return ResponseEntity.status(404).body(Map.of("error", "Land not found"));
        return ResponseEntity.ok(Map.of("land", land, "recordVerified", landService.verify(landId)));
    }

    @PostMapping
    public ResponseEntity<?> register(@RequestBody LandParcel land) {
        if (land.getLandId() == null || land.getLandId().isBlank() ||
            land.getSurveyNumber() == null || land.getSurveyNumber().isBlank() ||
            land.getTotalArea() == null || land.getTotalArea().signum() <= 0 ||
            land.getCurrentOwnerId() == null || land.getCurrentOwnerId().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "landId, surveyNumber, positive totalArea and currentOwnerId are required"));
        }
        if (!people.existsById(land.getCurrentOwnerId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Owner reference does not exist. Ask the owner to create an account first."));
        }
        try {
            LandService.PreparedRegistration prepared = landService.prepareRegistration(land);
            String tx = blockchain.registerLand(prepared.land().getLandId(),
                    prepared.land().getCurrentRecordHash(), prepared.land().getCurrentOwnerId());
            LandParcel saved = landService.register(prepared, tx);
            return ResponseEntity.status(201).body(Map.of(
                "landId", saved.getLandId(),
                "recordHash", saved.getCurrentRecordHash(),
                "chainTxId", tx == null ? "" : tx,
                "blockchainSubmitted", tx != null && !tx.isBlank()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage() == null ? "Land registration failed" : e.getMessage()));
        }
    }

    @PostMapping("/{landId}/sale/initiate")
    @Transactional
    public ResponseEntity<?> initiateSale(@PathVariable String landId,
                                          @RequestAttribute("ownerId") String ownerId,
                                          @RequestBody Map<String, Object> body) {
        LandParcel land = landService.getLand(landId);
        if (land == null) return ResponseEntity.status(404).body(Map.of("error", "Land not found"));
        if (!ownerId.equals(land.getCurrentOwnerId())) {
            return ResponseEntity.status(403).body(Map.of("error", "You are not the owner"));
        }
        String buyerId = body.get("buyerId") == null ? "" : body.get("buyerId").toString().trim();
        if (buyerId.isBlank() || !people.existsById(buyerId) || buyerId.equals(ownerId)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Enter a valid buyer owner reference belonging to another account"));
        }
        BigDecimal requestedPrice;
        try {
            requestedPrice = new BigDecimal(body.get("salePrice").toString());
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "Enter a valid sale price"));
        }
        if (requestedPrice.signum() <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Sale price must be greater than zero"));
        }
        if (!"AVAILABLE".equals(land.getCurrentStatus()) || land.getLienFlag() || land.getDisputeFlag()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Land is not available for sale"));
        }

        SaleRequest sale = new SaleRequest();
        sale.setSaleId("S-" + System.currentTimeMillis());
        sale.setLandId(landId);
        sale.setSellerId(ownerId);
        sale.setBuyerId(buyerId);
        sale.setSalePrice(requestedPrice);
        sale.setSellerSignature(null);
        sale.setExpiresAt(LocalDateTime.now().plusDays(30));
        sales.save(sale);

        land.setCurrentStatus("SALE_PENDING");
        lands.save(land);
        TransactionEvent event = landService.addEvent(landId, "SALE_INITIATE", ownerId, null,
            sale.getBuyerId(), Map.of("saleId", sale.getSaleId()), null);
        return ResponseEntity.status(201).body(Map.of("saleId", sale.getSaleId(), "event", event));
    }

    @PostMapping("/{landId}/sale/accept")
    @Transactional
    public ResponseEntity<?> acceptSale(@PathVariable String landId,
                                        @RequestAttribute("ownerId") String buyerId) {
        SaleRequest sale = sales.findFirstByLandIdAndBuyerIdAndStatusOrderByCreatedAtDesc(
            landId, buyerId, "INITIATED").orElse(null);
        if (sale == null) return ResponseEntity.badRequest().body(Map.of("error", "No active sale request for you"));

        sale.setStatus("ACCEPTED");
        sale.setBuyerSignature(null);
        sales.save(sale);
        TransactionEvent event = landService.addEvent(landId, "SALE_ACCEPT", buyerId, null,
            sale.getSellerId(), Map.of("saleId", sale.getSaleId()), null);
        return ResponseEntity.ok(Map.of("message", "Sale accepted", "event", event));
    }

    @PostMapping("/{landId}/sale/register")
    @Transactional
    public ResponseEntity<?> registerSale(@PathVariable String landId) {
        LandParcel land = landService.getLand(landId);
        if (land == null || !"SALE_PENDING".equals(land.getCurrentStatus()) ||
            land.getLienFlag() || land.getDisputeFlag()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Sale cannot be registered"));
        }
        SaleRequest sale = sales.findFirstByLandIdAndStatusOrderByCreatedAtDesc(landId, "ACCEPTED").orElse(null);
        if (sale == null) return ResponseEntity.badRequest().body(Map.of("error", "Buyer has not accepted the sale"));

        try {
            String tx = blockchain.transferOwnership(landId, sale.getBuyerId());
            land.setCurrentOwnerId(sale.getBuyerId());
            land.setCurrentStatus("AVAILABLE");
            lands.save(land);
            sale.setStatus("COMPLETED");
            sales.save(sale);
            landService.refreshHash(landId);
            TransactionEvent event = landService.addEvent(landId, "TRANSFER", "REGISTRAR", "REGISTRAR",
                sale.getBuyerId(), Map.of("saleId", sale.getSaleId()), tx);
            return ResponseEntity.ok(Map.of("message", "Ownership transferred", "chainTxId", tx, "event", event));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{landId}/lien")
    @Transactional
    public ResponseEntity<?> createLien(@PathVariable String landId,
                                        @RequestAttribute("userId") String bankId,
                                        @RequestBody Map<String, Object> body) {
        LandParcel land = landService.getLand(landId);
        if (land == null || !"AVAILABLE".equals(land.getCurrentStatus()) || land.getDisputeFlag()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Loan cannot be created on this land"));
        }
        boolean consent = consents.findFirstByLandIdAndOwnerIdAndGrantedToAndExpiresAtAfter(
            landId, land.getCurrentOwnerId(), bankId, LocalDateTime.now()).isPresent();
        if (!consent) return ResponseEntity.status(403).body(Map.of("error", "Owner consent is required"));

        try {
            String tx = blockchain.setLien(landId, true);
            Lien lien = new Lien();
            lien.setLienId("L-" + System.currentTimeMillis());
            lien.setLandId(landId);
            lien.setBankId(bankId);
            lien.setLoanReference((String) body.get("loanReference"));
            lien.setLoanAmount(body.get("loanAmount") == null ? null : new BigDecimal(body.get("loanAmount").toString()));
            liens.save(lien);

            land.setLienFlag(true);
            land.setCurrentStatus("MORTGAGED");
            lands.save(land);
            TransactionEvent event = landService.addEvent(landId, "LIEN_CREATE", bankId, null,
                land.getCurrentOwnerId(), Map.of("lienId", lien.getLienId()), tx);
            return ResponseEntity.status(201).body(Map.of("lienId", lien.getLienId(), "chainTxId", tx, "event", event));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{landId}/lien/release")
    @Transactional
    public ResponseEntity<?> releaseLien(@PathVariable String landId,
                                         @RequestAttribute("userId") String bankId) {
        Lien lien = liens.findFirstByLandIdAndBankIdAndStatusOrderByCreatedAtDesc(
            landId, bankId, "ACTIVE").orElse(null);
        if (lien == null) return ResponseEntity.badRequest().body(Map.of("error", "No active lien found"));
        try {
            String tx = blockchain.setLien(landId, false);
            lien.setStatus("RELEASED");
            lien.setReleasedAt(LocalDateTime.now());
            liens.save(lien);

            LandParcel land = landService.getLand(landId);
            land.setLienFlag(false);
            land.setCurrentStatus("AVAILABLE");
            lands.save(land);
            TransactionEvent event = landService.addEvent(landId, "LIEN_RELEASE", bankId, null,
                null, Map.of("lienId", lien.getLienId()), tx);
            return ResponseEntity.ok(Map.of("message", "Lien released", "chainTxId", tx, "event", event));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{landId}/consent")
    @Transactional
    public ResponseEntity<?> consent(@PathVariable String landId,
                                     @RequestAttribute("ownerId") String ownerId,
                                     @RequestBody Map<String, Object> body) {
        LandParcel land = landService.getLand(landId);
        if (land == null || !ownerId.equals(land.getCurrentOwnerId())) {
            return ResponseEntity.status(403).body(Map.of("error", "You are not the owner"));
        }
        Consent consent = new Consent();
        consent.setConsentId("C-" + System.currentTimeMillis());
        consent.setLandId(landId);
        consent.setOwnerId(ownerId);
        consent.setGrantedTo((String) body.get("grantedTo"));
        consent.setPurpose((String) body.getOrDefault("purpose", "LOAN_APPLICATION"));
        consent.setExpiresAt(LocalDateTime.now().plusDays(7));
        consent.setOwnerSignature(null);
        consents.save(consent);
        return ResponseEntity.status(201).body(Map.of("consentId", consent.getConsentId(), "expiresInDays", 7));
    }

    @PostMapping("/{landId}/dispute")
    @Transactional
    public ResponseEntity<?> dispute(@PathVariable String landId, @RequestBody Map<String, Object> body) {
        LandParcel land = landService.getLand(landId);
        if (land == null) return ResponseEntity.status(404).body(Map.of("error", "Land not found"));
        try {
            String tx = blockchain.setDispute(landId, true);
            land.setDisputeFlag(true);
            land.setCurrentStatus("DISPUTED");
            lands.save(land);
            TransactionEvent event = landService.addEvent(landId, "DISPUTE_FLAG", "COURT", "COURT",
                null, Map.of("reason", body.getOrDefault("reason", "Court case")), tx);
            return ResponseEntity.ok(Map.of("message", "Land marked as disputed", "chainTxId", tx, "event", event));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{landId}/dispute/clear")
    @Transactional
    public ResponseEntity<?> clearDispute(@PathVariable String landId) {
        LandParcel land = landService.getLand(landId);
        if (land == null) return ResponseEntity.status(404).body(Map.of("error", "Land not found"));
        try {
            String tx = blockchain.setDispute(landId, false);
            land.setDisputeFlag(false);
            land.setCurrentStatus("AVAILABLE");
            lands.save(land);
            TransactionEvent event = landService.addEvent(landId, "DISPUTE_CLEAR", "COURT", "COURT",
                null, Map.of("note", "Dispute cleared"), tx);
            return ResponseEntity.ok(Map.of("message", "Dispute cleared", "chainTxId", tx, "event", event));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{landId}/mutation")
    @Transactional
    public ResponseEntity<?> mutation(@PathVariable String landId, @RequestBody Map<String, Object> body) {
        if (landService.getLand(landId) == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Land not found"));
        }
        TransactionEvent event = landService.addEvent(landId, "MUTATION", "REVENUE", "REVENUE", null, body, null);
        return ResponseEntity.ok(Map.of("message", "Mutation recorded", "event", event));
    }

    @GetMapping("/{landId}/events")
    public List<TransactionEvent> events(@PathVariable String landId) {
        return landService.history(landId);
    }

    @GetMapping("/{landId}/verify")
    public ResponseEntity<?> verify(@PathVariable String landId) {
        LandParcel land = landService.getLand(landId);
        if (land == null) return ResponseEntity.status(404).body(Map.of("error", "Land not found"));
        return ResponseEntity.ok(Map.of(
            "landId", landId, "verified", landService.verify(landId),
            "currentStatus", land.getCurrentStatus(), "lienFlag", land.getLienFlag(),
            "disputeFlag", land.getDisputeFlag()));
    }
}
