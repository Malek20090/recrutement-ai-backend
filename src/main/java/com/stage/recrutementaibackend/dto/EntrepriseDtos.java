package com.stage.recrutementaibackend.dto;

import java.time.LocalDateTime;
import java.util.List;

public final class EntrepriseDtos {

    private EntrepriseDtos() {
    }

    public static class EntrepriseSummaryDto {
        private Long id;
        private String nom;
        private String logoUrl;
        private String secteur;
        private String taille;
        private String localisation;
        private boolean active;
        private boolean verified;
        private int activeOffersCount;
        private LocalDateTime createdAt;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }

        public String getSecteur() {
            return secteur;
        }

        public void setSecteur(String secteur) {
            this.secteur = secteur;
        }

        public String getTaille() {
            return taille;
        }

        public void setTaille(String taille) {
            this.taille = taille;
        }

        public String getLocalisation() {
            return localisation;
        }

        public void setLocalisation(String localisation) {
            this.localisation = localisation;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public boolean isVerified() {
            return verified;
        }

        public void setVerified(boolean verified) {
            this.verified = verified;
        }

        public int getActiveOffersCount() {
            return activeOffersCount;
        }

        public void setActiveOffersCount(int activeOffersCount) {
            this.activeOffersCount = activeOffersCount;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }
    }

    public static class EntrepriseDetailDto extends EntrepriseSummaryDto {
        private String siteWeb;
        private String description;
        private Integer anneeCreation;
        private Integer employeeCount;
        private String coverImageUrl;
        private List<String> technologies = List.of();
        private String linkedinUrl;
        private String facebookUrl;
        private String instagramUrl;
        private String twitterUrl;
        private String contactNom;
        private String contactEmail;
        private String contactTelephone;
        private String contactPoste;
        private boolean suivie;

        public String getSiteWeb() {
            return siteWeb;
        }

        public void setSiteWeb(String siteWeb) {
            this.siteWeb = siteWeb;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Integer getAnneeCreation() {
            return anneeCreation;
        }

        public void setAnneeCreation(Integer anneeCreation) {
            this.anneeCreation = anneeCreation;
        }

        public Integer getEmployeeCount() {
            return employeeCount;
        }

        public void setEmployeeCount(Integer employeeCount) {
            this.employeeCount = employeeCount;
        }

        public String getCoverImageUrl() {
            return coverImageUrl;
        }

        public void setCoverImageUrl(String coverImageUrl) {
            this.coverImageUrl = coverImageUrl;
        }

        public List<String> getTechnologies() {
            return technologies;
        }

        public void setTechnologies(List<String> technologies) {
            this.technologies = technologies;
        }

        public String getLinkedinUrl() {
            return linkedinUrl;
        }

        public void setLinkedinUrl(String linkedinUrl) {
            this.linkedinUrl = linkedinUrl;
        }

        public String getFacebookUrl() {
            return facebookUrl;
        }

        public void setFacebookUrl(String facebookUrl) {
            this.facebookUrl = facebookUrl;
        }

        public String getInstagramUrl() {
            return instagramUrl;
        }

        public void setInstagramUrl(String instagramUrl) {
            this.instagramUrl = instagramUrl;
        }

        public String getTwitterUrl() {
            return twitterUrl;
        }

        public void setTwitterUrl(String twitterUrl) {
            this.twitterUrl = twitterUrl;
        }

        public String getContactNom() {
            return contactNom;
        }

        public void setContactNom(String contactNom) {
            this.contactNom = contactNom;
        }

        public String getContactEmail() {
            return contactEmail;
        }

        public void setContactEmail(String contactEmail) {
            this.contactEmail = contactEmail;
        }

        public String getContactTelephone() {
            return contactTelephone;
        }

        public void setContactTelephone(String contactTelephone) {
            this.contactTelephone = contactTelephone;
        }

        public String getContactPoste() {
            return contactPoste;
        }

        public void setContactPoste(String contactPoste) {
            this.contactPoste = contactPoste;
        }

        public boolean isSuivie() {
            return suivie;
        }

        public void setSuivie(boolean suivie) {
            this.suivie = suivie;
        }
    }

    public static class EntrepriseUpsertRequest {
        private String nom;
        private String logoUrl;
        private String coverImageUrl;
        private String secteur;
        private String siteWeb;
        private String localisation;
        private String description;
        private String taille;
        private Integer anneeCreation;
        private Integer employeeCount;
        private List<String> technologies = List.of();
        private String linkedinUrl;
        private String facebookUrl;
        private String instagramUrl;
        private String twitterUrl;
        private String contactNom;
        private String contactEmail;
        private String contactTelephone;
        private String contactPoste;
        private Boolean active;

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }

        public String getCoverImageUrl() {
            return coverImageUrl;
        }

        public void setCoverImageUrl(String coverImageUrl) {
            this.coverImageUrl = coverImageUrl;
        }

        public String getSecteur() {
            return secteur;
        }

        public void setSecteur(String secteur) {
            this.secteur = secteur;
        }

        public String getSiteWeb() {
            return siteWeb;
        }

        public void setSiteWeb(String siteWeb) {
            this.siteWeb = siteWeb;
        }

        public String getLocalisation() {
            return localisation;
        }

        public void setLocalisation(String localisation) {
            this.localisation = localisation;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getTaille() {
            return taille;
        }

        public void setTaille(String taille) {
            this.taille = taille;
        }

        public Integer getAnneeCreation() {
            return anneeCreation;
        }

        public void setAnneeCreation(Integer anneeCreation) {
            this.anneeCreation = anneeCreation;
        }

        public Integer getEmployeeCount() {
            return employeeCount;
        }

        public void setEmployeeCount(Integer employeeCount) {
            this.employeeCount = employeeCount;
        }

        public List<String> getTechnologies() {
            return technologies;
        }

        public void setTechnologies(List<String> technologies) {
            this.technologies = technologies;
        }

        public String getLinkedinUrl() {
            return linkedinUrl;
        }

        public void setLinkedinUrl(String linkedinUrl) {
            this.linkedinUrl = linkedinUrl;
        }

        public String getFacebookUrl() {
            return facebookUrl;
        }

        public void setFacebookUrl(String facebookUrl) {
            this.facebookUrl = facebookUrl;
        }

        public String getInstagramUrl() {
            return instagramUrl;
        }

        public void setInstagramUrl(String instagramUrl) {
            this.instagramUrl = instagramUrl;
        }

        public String getTwitterUrl() {
            return twitterUrl;
        }

        public void setTwitterUrl(String twitterUrl) {
            this.twitterUrl = twitterUrl;
        }

        public String getContactNom() {
            return contactNom;
        }

        public void setContactNom(String contactNom) {
            this.contactNom = contactNom;
        }

        public String getContactEmail() {
            return contactEmail;
        }

        public void setContactEmail(String contactEmail) {
            this.contactEmail = contactEmail;
        }

        public String getContactTelephone() {
            return contactTelephone;
        }

        public void setContactTelephone(String contactTelephone) {
            this.contactTelephone = contactTelephone;
        }

        public String getContactPoste() {
            return contactPoste;
        }

        public void setContactPoste(String contactPoste) {
            this.contactPoste = contactPoste;
        }

        public Boolean getActive() {
            return active;
        }

        public void setActive(Boolean active) {
            this.active = active;
        }
    }

    public static class EntrepriseStatsDto {
        private long total;
        private long actives;
        private long nouvellesCetteSemaine;
        private long secteursCount;

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public long getActives() {
            return actives;
        }

        public void setActives(long actives) {
            this.actives = actives;
        }

        public long getNouvellesCetteSemaine() {
            return nouvellesCetteSemaine;
        }

        public void setNouvellesCetteSemaine(long nouvellesCetteSemaine) {
            this.nouvellesCetteSemaine = nouvellesCetteSemaine;
        }

        public long getSecteursCount() {
            return secteursCount;
        }

        public void setSecteursCount(long secteursCount) {
            this.secteursCount = secteursCount;
        }
    }

    public static class SecteurStatDto {
        private String secteur;
        private long nombre;

        public SecteurStatDto() {
        }

        public SecteurStatDto(String secteur, long nombre) {
            this.secteur = secteur;
            this.nombre = nombre;
        }

        public String getSecteur() {
            return secteur;
        }

        public void setSecteur(String secteur) {
            this.secteur = secteur;
        }

        public long getNombre() {
            return nombre;
        }

        public void setNombre(long nombre) {
            this.nombre = nombre;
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
