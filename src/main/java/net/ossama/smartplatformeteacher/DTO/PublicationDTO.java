package net.ossama.smartplatformeteacher.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicationDTO {

    private Long id;
    private String title;
    private String abstract_;
    private String aiGeneratedSummary;
    private List<String> authors;
    private String journal;
    private String conference;
    private String volume;
    private String issue;
    private String pages;
    private String doi;
    private LocalDate publicationDate;
    private List<String> keywords;
    private String pdfUrl;
    private String externalId;
    private String externalSource;
    private boolean validated;
    private LocalDate importDate;
    private LocalDate lastModifiedDate;
    private Long userId; // On ne met pas l'objet User complet, juste l'ID
}

