package com.stage.recrutementaibackend.dto;

import java.util.List;

/**
 * Fonctionnalité ajoutée (refonte page détail offre candidat) : assistant IA
 * conversationnel qui répond aux questions du candidat sur UNE offre précise,
 * en s'appuyant uniquement sur les données réelles de l'offre et sur le score
 * de compatibilité calculé par MatchingService (aucune donnée inventée).
 * Sans état côté serveur : l'historique de la conversation est renvoyé par le
 * frontend à chaque appel (même approche que /api/cv/ai/analyze).
 */
public class AssistantOffreDtos {

    public static class ChatTurn {
        private String role;
        private String content;

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    public static class AssistantOffreRequest {
        private String question;
        private List<ChatTurn> historique;

        public String getQuestion() {
            return question;
        }

        public void setQuestion(String question) {
            this.question = question;
        }

        public List<ChatTurn> getHistorique() {
            return historique;
        }

        public void setHistorique(List<ChatTurn> historique) {
            this.historique = historique;
        }
    }

    public static class AssistantOffreResponse {
        private String reponse;
        private List<String> suggestions;

        public AssistantOffreResponse() {
        }

        public AssistantOffreResponse(String reponse, List<String> suggestions) {
            this.reponse = reponse;
            this.suggestions = suggestions;
        }

        public String getReponse() {
            return reponse;
        }

        public void setReponse(String reponse) {
            this.reponse = reponse;
        }

        public List<String> getSuggestions() {
            return suggestions;
        }

        public void setSuggestions(List<String> suggestions) {
            this.suggestions = suggestions;
        }
    }
}
