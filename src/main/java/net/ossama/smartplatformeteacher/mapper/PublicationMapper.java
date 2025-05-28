package net.ossama.smartplatformeteacher.mapper;

import net.ossama.smartplatformeteacher.DTO.PublicationDTO;
import net.ossama.smartplatformeteacher.Model.Publication;




public class PublicationMapper {

    public static PublicationDTO toDTO(Publication publication) {
        if (publication == null) return null;

        PublicationDTO dto = new PublicationDTO();

        dto.setId(publication.getId());
        dto.setTitle(publication.getTitle());
        dto.setAbstract_(publication.getAbstract_());
        dto.setAiGeneratedSummary(publication.getAiGeneratedSummary());
        dto.setAuthors(publication.getAuthors());
        dto.setJournal(publication.getJournal());
        dto.setConference(publication.getConference());
        dto.setVolume(publication.getVolume());
        dto.setIssue(publication.getIssue());
        dto.setPages(publication.getPages());
        dto.setDoi(publication.getDoi());
        dto.setPublicationDate(publication.getPublicationDate());
        dto.setKeywords(publication.getKeywords());
        dto.setPdfUrl(publication.getPdfUrl());
        dto.setExternalId(publication.getExternalId());
        dto.setExternalSource(publication.getExternalSource());
        dto.setValidated(publication.isValidated());
        dto.setImportDate(publication.getImportDate());
        dto.setLastModifiedDate(publication.getLastModifiedDate());
        dto.setUserId(
                publication.getUser() != null ? publication.getUser().getId() : null
        );

        return dto;
    }
}
