package com.stage.recrutementaibackend.dto;

import java.time.LocalDateTime;
import java.util.List;

public final class NotificationDtos {

    private NotificationDtos() {
    }

    public static class NotificationResponse {
        private Long id;
        private String title;
        private String message;
        private String type;
        private String priority;
        private boolean read;
        private LocalDateTime createdAt;
        private Long candidatId;
        private Long candidatureId;
        private Long offreId;
        private Long entretienId;
        private String actionUrl;
        private boolean aiGenerated;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getPriority() {
            return priority;
        }

        public void setPriority(String priority) {
            this.priority = priority;
        }

        public boolean isRead() {
            return read;
        }

        public void setRead(boolean read) {
            this.read = read;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public Long getCandidatId() {
            return candidatId;
        }

        public void setCandidatId(Long candidatId) {
            this.candidatId = candidatId;
        }

        public Long getCandidatureId() {
            return candidatureId;
        }

        public void setCandidatureId(Long candidatureId) {
            this.candidatureId = candidatureId;
        }

        public Long getOffreId() {
            return offreId;
        }

        public void setOffreId(Long offreId) {
            this.offreId = offreId;
        }

        public Long getEntretienId() {
            return entretienId;
        }

        public void setEntretienId(Long entretienId) {
            this.entretienId = entretienId;
        }

        public String getActionUrl() {
            return actionUrl;
        }

        public void setActionUrl(String actionUrl) {
            this.actionUrl = actionUrl;
        }

        public boolean isAiGenerated() {
            return aiGenerated;
        }

        public void setAiGenerated(boolean aiGenerated) {
            this.aiGenerated = aiGenerated;
        }
    }

    /**
     * Requête de création. Le destinataire n'est jamais lu depuis le corps de
     * la requête : il est toujours déduit de l'utilisateur authentifié côté
     * service, pour qu'un appelant ne puisse créer une notification que pour
     * lui-même.
     */
    public static class NotificationCreateRequest {
        private String title;
        private String message;
        private String type;
        private String priority;
        private Long candidatId;
        private Long candidatureId;
        private Long offreId;
        private Long entretienId;
        private String actionUrl;
        private boolean aiGenerated;
        private String eventKey;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getPriority() {
            return priority;
        }

        public void setPriority(String priority) {
            this.priority = priority;
        }

        public Long getCandidatId() {
            return candidatId;
        }

        public void setCandidatId(Long candidatId) {
            this.candidatId = candidatId;
        }

        public Long getCandidatureId() {
            return candidatureId;
        }

        public void setCandidatureId(Long candidatureId) {
            this.candidatureId = candidatureId;
        }

        public Long getOffreId() {
            return offreId;
        }

        public void setOffreId(Long offreId) {
            this.offreId = offreId;
        }

        public Long getEntretienId() {
            return entretienId;
        }

        public void setEntretienId(Long entretienId) {
            this.entretienId = entretienId;
        }

        public String getActionUrl() {
            return actionUrl;
        }

        public void setActionUrl(String actionUrl) {
            this.actionUrl = actionUrl;
        }

        public boolean isAiGenerated() {
            return aiGenerated;
        }

        public void setAiGenerated(boolean aiGenerated) {
            this.aiGenerated = aiGenerated;
        }

        public String getEventKey() {
            return eventKey;
        }

        public void setEventKey(String eventKey) {
            this.eventKey = eventKey;
        }
    }

    /**
     * Préférences de notification exposées au frontend (PHASE 4). Une
     * valeur true = catégorie active, y compris pour un utilisateur n'ayant
     * jamais enregistré de préférences (voir NotificationPreference).
     */
    public static class NotificationPreferenceResponse {
        private boolean candidature;
        private boolean candidat;
        private boolean entretien;
        private boolean offre;
        private boolean ia;
        private boolean systeme;
        private boolean alerte;

        public boolean isCandidature() {
            return candidature;
        }

        public void setCandidature(boolean candidature) {
            this.candidature = candidature;
        }

        public boolean isCandidat() {
            return candidat;
        }

        public void setCandidat(boolean candidat) {
            this.candidat = candidat;
        }

        public boolean isEntretien() {
            return entretien;
        }

        public void setEntretien(boolean entretien) {
            this.entretien = entretien;
        }

        public boolean isOffre() {
            return offre;
        }

        public void setOffre(boolean offre) {
            this.offre = offre;
        }

        public boolean isIa() {
            return ia;
        }

        public void setIa(boolean ia) {
            this.ia = ia;
        }

        public boolean isSysteme() {
            return systeme;
        }

        public void setSysteme(boolean systeme) {
            this.systeme = systeme;
        }

        public boolean isAlerte() {
            return alerte;
        }

        public void setAlerte(boolean alerte) {
            this.alerte = alerte;
        }
    }

    /**
     * Requête de mise à jour des préférences : le formulaire du frontend
     * renvoie systématiquement l'état des 7 catégories (pas de mise à jour
     * partielle), donc pas de champs optionnels ici.
     */
    public static class NotificationPreferenceRequest {
        private boolean candidature = true;
        private boolean candidat = true;
        private boolean entretien = true;
        private boolean offre = true;
        private boolean ia = true;
        private boolean systeme = true;
        private boolean alerte = true;

        public boolean isCandidature() {
            return candidature;
        }

        public void setCandidature(boolean candidature) {
            this.candidature = candidature;
        }

        public boolean isCandidat() {
            return candidat;
        }

        public void setCandidat(boolean candidat) {
            this.candidat = candidat;
        }

        public boolean isEntretien() {
            return entretien;
        }

        public void setEntretien(boolean entretien) {
            this.entretien = entretien;
        }

        public boolean isOffre() {
            return offre;
        }

        public void setOffre(boolean offre) {
            this.offre = offre;
        }

        public boolean isIa() {
            return ia;
        }

        public void setIa(boolean ia) {
            this.ia = ia;
        }

        public boolean isSysteme() {
            return systeme;
        }

        public void setSysteme(boolean systeme) {
            this.systeme = systeme;
        }

        public boolean isAlerte() {
            return alerte;
        }

        public void setAlerte(boolean alerte) {
            this.alerte = alerte;
        }
    }

    public static class PageDto<T> {
        private List<T> content;
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;

        public PageDto() {
        }

        public PageDto(List<T> content, int page, int size, long totalElements, int totalPages) {
            this.content = content;
            this.page = page;
            this.size = size;
            this.totalElements = totalElements;
            this.totalPages = totalPages;
        }

        public List<T> getContent() {
            return content;
        }

        public void setContent(List<T> content) {
            this.content = content;
        }

        public int getPage() {
            return page;
        }

        public void setPage(int page) {
            this.page = page;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public long getTotalElements() {
            return totalElements;
        }

        public void setTotalElements(long totalElements) {
            this.totalElements = totalElements;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }
    }
}
