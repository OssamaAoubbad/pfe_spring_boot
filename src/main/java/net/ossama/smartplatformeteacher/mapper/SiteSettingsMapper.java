package net.ossama.smartplatformeteacher.mapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.ossama.smartplatformeteacher.DTO.site.ColorSchemeDTO;

import net.ossama.smartplatformeteacher.DTO.site.LayoutDTO;
import net.ossama.smartplatformeteacher.DTO.site.SectionDTO;
import net.ossama.smartplatformeteacher.DTO.site.SiteSettingsDTO;
import net.ossama.smartplatformeteacher.DTO.site.TypographyDTO;
import net.ossama.smartplatformeteacher.DTO.site.WebsiteTemplateDTO;
import net.ossama.smartplatformeteacher.Model.Site.ColorScheme;
import net.ossama.smartplatformeteacher.Model.Site.FontSizes;
import net.ossama.smartplatformeteacher.Model.Site.Layout;
import net.ossama.smartplatformeteacher.Model.Site.Section;
import net.ossama.smartplatformeteacher.Model.Site.SiteSettings;
import net.ossama.smartplatformeteacher.Model.Site.Typography;
import net.ossama.smartplatformeteacher.Model.User.User;
import net.ossama.smartplatformeteacher.Model.Site.WebsiteTemplate;
import net.ossama.smartplatformeteacher.exception.DataProcessingException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SiteSettingsMapper {

    private final ObjectMapper objectMapper;

    @Autowired
    public SiteSettingsMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Convertit une entité SiteSettings en DTO
     */
    public SiteSettingsDTO toDTO(SiteSettings entity) {
        if (entity == null) {
            return null;
        }

        SiteSettingsDTO dto = new SiteSettingsDTO();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUser() != null ? entity.getUser().getId() : null);
        dto.setTemplate(entity.getTemplate());
        dto.setColors(toColorSchemeDTO(entity.getColorScheme()));
        dto.setTypography(toTypographyDTO(entity.getTypography()));
        dto.setLayout(toLayoutDTO(entity.getLayout()));
        dto.setSections(entity.getSections().stream()
                .map(this::toSectionDTO)
                .collect(Collectors.toList()));
        dto.setSiteTitle(entity.getSiteTitle());
        dto.setSiteDescription(entity.getSiteDescription());
        dto.setPublishedUrl(entity.getPublishedUrl());
        dto.setLastPublishedDate(entity.getLastPublishedDate());
        dto.setCustomCss(entity.getCustomCss());
      /*  dto.setSupportedLanguages(entity.getSupportedLanguages());
        dto.setDefaultLanguage(entity.getDefaultLanguage());
        dto.setEnhanceWithAI(entity.isEnhanceWithAI());*/

        return dto;
    }

    /**
     * Convertit un DTO SiteSettings en entité
     */
    public SiteSettings toEntity(SiteSettingsDTO dto, User user) {
        if (dto == null) {
            return null;
        }

        SiteSettings entity = new SiteSettings();
        entity.setId(dto.getId());
        entity.setUser(user);
        entity.setTemplate(dto.getTemplate());
        entity.setColorScheme(toColorSchemeEntity(dto.getColors()));
        entity.setTypography(toTypographyEntity(dto.getTypography()));
        entity.setLayout(toLayoutEntity(dto.getLayout()));

        // On ne modifie pas directement la liste des sections ici
        // car il faut gérer les relations bidirectionnelles

        entity.setSiteTitle(dto.getSiteTitle());
        entity.setSiteDescription(dto.getSiteDescription());
        entity.setPublishedUrl(dto.getPublishedUrl());
        entity.setLastPublishedDate(dto.getLastPublishedDate());
        entity.setCustomCss(dto.getCustomCss());
      /*  entity.setSupportedLanguages(dto.getSupportedLanguages());
        entity.setDefaultLanguage(dto.getDefaultLanguage());
        entity.setEnhanceWithAI(dto.isEnhanceWithAI());*/

        return entity;
    }

    /**
     * Met à jour les sections d'un SiteSettings à partir d'une liste de DTO
     */
    public void updateSections(SiteSettings entity, List<SectionDTO> sectionDTOs) {
        // Clear existing sections to avoid orphans
        entity.getSections().clear();

        // Add new sections from DTOs
        if (sectionDTOs != null) {
            sectionDTOs.forEach(dto -> {
                Section section = toSectionEntity(dto);
                section.setSiteSettings(entity);
                entity.getSections().add(section);
            });
        }
    }

    /**
     * Convertit une entité Section en DTO
     */
    public SectionDTO toSectionDTO(Section entity) {
        if (entity == null) {
            return null;
        }

        SectionDTO dto = new SectionDTO();
        dto.setId(entity.getId());
        dto.setType(entity.getType());
        dto.setTitle(entity.getTitle());
        dto.setOrder(entity.getPriority());
        dto.setVisible(entity.isVisible());

        // Conversion du contenu JSON
        try {
            if (entity.getContent() != null && !entity.getContent().isEmpty()) {
                dto.setContent(objectMapper.readTree(entity.getContent()));
            }
        } catch (JsonProcessingException e) {
            throw new DataProcessingException("Erreur lors de la conversion du contenu de la section: " + e.getMessage());
        }

        return dto;
    }

    /**
     * Convertit un DTO Section en entité
     */
    public Section toSectionEntity(SectionDTO dto) {
        if (dto == null) {
            return null;
        }

        Section entity = new Section();
        entity.setId(dto.getId());
        entity.setType(dto.getType());
        entity.setTitle(dto.getTitle());
        entity.setPriority(dto.getOrder());
        entity.setVisible(dto.isVisible());

        // Conversion du contenu JSON en chaîne
        if (dto.getContent() != null) {
            try {
                entity.setContent(objectMapper.writeValueAsString(dto.getContent()));
            } catch (JsonProcessingException e) {
                throw new DataProcessingException("Erreur lors de la conversion du contenu de la section: " + e.getMessage());
            }
        }

        return entity;
    }

    /**
     * Convertit une entité ColorScheme en DTO
     */
    public ColorSchemeDTO toColorSchemeDTO(ColorScheme entity) {
        if (entity == null) {
            return new ColorSchemeDTO("#3B82F6", "#10B981", "#F9FAFB", "#1F2937", "#8B5CF6", null, null);
        }

        return new ColorSchemeDTO(
                entity.getPrimaryColor(),
                entity.getSecondaryColor(),
                entity.getBackground(),
                entity.getText(),
                entity.getAccent(),
                entity.getHeaderBg(),
                entity.getFooterBg()
        );
    }

    /**
     * Convertit un DTO ColorScheme en entité
     */
    public ColorScheme toColorSchemeEntity(ColorSchemeDTO dto) {
        if (dto == null) {
            return new ColorScheme();
        }

        ColorScheme entity = new ColorScheme();
        entity.setPrimaryColor(dto.getPrimary());
        entity.setSecondaryColor(dto.getSecondary());
        entity.setBackground(dto.getBackground());
        entity.setText(dto.getText());
        entity.setAccent(dto.getAccent());
  /*      entity.setHeaderBg(dto.getHeaderBg());
        entity.setFooterBg(dto.getFooterBg());*/

        return entity;
    }

    /**
     * Convertit une entité Typography en DTO
     */
    public TypographyDTO toTypographyDTO(Typography entity) {
        if (entity == null) {
            return new TypographyDTO("font-serif", "font-sans", "font-bold", new TypographyDTO.FontSizesDTO("28", "16"));
        }

        return new TypographyDTO(
                entity.getHeadingFont(),
                entity.getBodyFont(),
                entity.getHeadingWeight(),
                toFontSizesDTO(entity.getFontSizes())
        );
    }

    /**
     * Convertit un DTO Typography en entité
     */
    public Typography toTypographyEntity(TypographyDTO dto) {
        if (dto == null) {
            return new Typography();
        }

        Typography entity = new Typography();
        entity.setHeadingFont(dto.getHeadingFont());
        entity.setBodyFont(dto.getBodyFont());
        entity.setHeadingWeight(dto.getHeadingWeight());
        entity.setFontSizes(toFontSizesEntity(dto.getFontSizes()));

        return entity;
    }

    /**
     * Convertit une entité FontSizes en DTO
     */
    public TypographyDTO.FontSizesDTO toFontSizesDTO(FontSizes entity) {
        if (entity == null) {
            return new TypographyDTO.FontSizesDTO("28", "16");
        }

        return new TypographyDTO.FontSizesDTO(
                entity.getHeadingSize(),
                entity.getBodySize()
        );
    }

    /**
     * Convertit un DTO FontSizes en entité
     */
    public FontSizes toFontSizesEntity(TypographyDTO.FontSizesDTO dto) {
        if (dto == null) {
            return new FontSizes();
        }

        FontSizes entity = new FontSizes();
        entity.setHeadingSize(dto.getHeadingSize());
        entity.setBodySize(dto.getBodySize());

        return entity;
    }

    /**
     * Convertit une entité Layout en DTO
     */
    public LayoutDTO toLayoutDTO(Layout entity) {
        if (entity == null) {
            return new LayoutDTO("max-w-6xl", "standard", "simple", "top", "right", false);
        }

        return new LayoutDTO(
                entity.getContainerWidth(),
                entity.getHeaderStyle(),
                entity.getFooterStyle(),
                entity.getNavigationPosition()
              /*  entity.getSidebarPosition(),
                entity.isShowSidebar()*/
        );
    }

    /**
     * Convertit un DTO Layout en entité
     */
    public Layout toLayoutEntity(LayoutDTO dto) {
        if (dto == null) {
            return new Layout();
        }

        Layout entity = new Layout();
        entity.setContainerWidth(dto.getContainerWidth());
        entity.setHeaderStyle(dto.getHeaderStyle());
        entity.setFooterStyle(dto.getFooterStyle());
        entity.setNavigationPosition(dto.getNavigationPosition());
       /* entity.setSidebarPosition(dto.getSidebarPosition());
        entity.setShowSidebar(dto.isShowSidebar());*/

        return entity;
    }

    /**
     * Convertit une entité WebsiteTemplate en DTO
     */
    public WebsiteTemplateDTO toTemplateDTO(WebsiteTemplate entity) {
        if (entity == null) {
            return null;
        }

        List<String> features = Collections.emptyList();
        if (entity.getFeatures() != null && !entity.getFeatures().isEmpty()) {
            features = Arrays.asList(entity.getFeatures().split(","));
        }

        return new WebsiteTemplateDTO(
                entity.getId(),
                entity.getName(),
                entity.getCode(),
                entity.getDescription(),
                entity.getThumbnailUrl(),
                features,
                toColorSchemeDTO(entity.getDefaultColorScheme()),
                toTypographyDTO(entity.getDefaultTypography()),
        toLayoutDTO(entity.getDefaultLayout())


);
    }
}