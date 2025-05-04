package net.ossama.smartplatformeteacher.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import net.ossama.smartplatformeteacher.Model.Cv;
import net.ossama.smartplatformeteacher.Model.Education;
import net.ossama.smartplatformeteacher.Model.Experience;
import net.ossama.smartplatformeteacher.Model.User;
import net.ossama.smartplatformeteacher.repository.CVRepository;
import net.ossama.smartplatformeteacher.repository.UserRepository;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Text;

import com.itextpdf.layout.element.*;
// Ajoutez ces imports en haut de votre fichier
import com.itextpdf.layout.layout.*;  // Pour les alignements
import java.io.ByteArrayOutputStream;
import java.io.IOException;



@Service
public class CVService {

    @Autowired
    private CVRepository cvRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LlmService llmService;
    /*
    @Autowired
    private ResearchGateConnector researchGateConnector;

    @Autowired
    private HALConnector halConnector;

    @Autowired
    private ORCIDConnector orcidConnector;
*/

    public Cv getCVByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return cvRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("CV not found for this user"));
    }

    public Cv createCV(Cv cv, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        //cv.setUser(user);
        return cvRepository.save(cv);
    }

    public Cv updateCV(Long id, Cv updatedCV) {
        Cv existingCV = cvRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CV not found"));

        // Update properties
        existingCV.setTitle(updatedCV.getTitle());
        existingCV.setSummary(updatedCV.getSummary());
        // Update other properties as needed...

        return cvRepository.save(existingCV);
    }

    public String generateCVSummary(Long cvId) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new ResourceNotFoundException("CV not found"));

        // Create text representing key CV elements
        StringBuilder cvText = new StringBuilder();
        cvText.append("Education: ");
        if (cv.getEducations() != null) {
            cv.getEducations().forEach(edu ->
                    cvText.append(edu.getDegree()).append(" at ").append(edu.getInstitution()).append("\n")
            );
        }

        // Add information for experiences, publications, etc.
        cvText.append("Experience: ");
        if (cv.getExperiences() != null) {
            cv.getExperiences().forEach(exp ->
                    cvText.append(exp.getTitle()).append(" at ").append(exp.getOrganization()).append("\n")
            );
        }

        // Use LLM to generate a summary
        String prompt = "Résumez ce CV académique de manière professionnelle et concise en mettant en valeur "
                + "les compétences principales et les réalisations académiques : \n\n" + cvText;

        String summary = llmService.generateText(prompt);

        // Update the CV summary
        cv.setSummary(summary);
        cvRepository.save(cv);

        return summary;
    }

    public byte[] exportCV(Long cvId, String format) {
        Cv cv = cvRepository.findById(cvId)
                .orElseThrow(() -> new ResourceNotFoundException("CV not found"));

        // Generate document based on requested format
        switch (format.toLowerCase()) {
            case "pdf":
                return generatePDF(cv);
            case "docx":
                return generateDOCX(cv);
            case "json":
                return generateJSON(cv);
            default:
                throw new IllegalArgumentException("Unsupported format: " + format);
        }
    }


    private byte[] generatePDF(Cv cv) {
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(byteArrayOutputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Ajouter un titre avec style
            Paragraph title = new Paragraph(cv.getTitle())
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            // Ajouter une ligne de séparation (version corrigée)
            document.add(new LineSeparator(new SolidLine()));

            // Section Summary
            Paragraph summaryTitle = new Paragraph("Profil Professionnel")
                    .setFontSize(16)
                    .setBold()
                    .setMarginTop(15);
            document.add(summaryTitle);

            Paragraph summaryContent = new Paragraph(cv.getSummary())
                    .setFontSize(12)
                    .setMarginBottom(15);
            document.add(summaryContent);

            // Section Education
            Paragraph educationTitle = new Paragraph("Formation")
                    .setFontSize(16)
                    .setBold();
            document.add(educationTitle);

            if (cv.getEducations() != null) {
                for (Education edu : cv.getEducations()) {
                    Paragraph eduItem = new Paragraph()
                            .add(new Text(edu.getDegree()).setBold())
                            .add(" at ")
                            .add(edu.getInstitution())
                            .setMarginLeft(20)
                            .setMarginBottom(5);
                    document.add(eduItem);

                    if (edu.getStartDate() != null && edu.getEndDate() != null) {
                        Paragraph dates = new Paragraph()
                                .add(edu.getStartDate().toString())
                                .add(" - ")
                                .add(edu.getEndDate().toString())
                                .setFontSize(10)
                                .setItalic()
                                .setMarginLeft(20);
                        document.add(dates);
                    }
                }
            }

            // Section Experience
            Paragraph experienceTitle = new Paragraph("Expérience Professionnelle")
                    .setFontSize(16)
                    .setBold()
                    .setMarginTop(10);
            document.add(experienceTitle);

            if (cv.getExperiences() != null) {
                for (Experience exp : cv.getExperiences()) {
                    Paragraph expItem = new Paragraph()
                            .add(new Text(exp.getTitle()).setBold())
                            .add(" at ")
                            .add(exp.getOrganization())
                            .setMarginLeft(20)
                            .setMarginBottom(5);
                    document.add(expItem);

                    if (exp.getDescription() != null && !exp.getDescription().isEmpty()) {
                        Paragraph desc = new Paragraph(exp.getDescription())
                                .setMarginLeft(20)
                                .setFontSize(11);
                        document.add(desc);
                    }
                }
            }

            document.close();
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }
    private byte[] generateDOCX(Cv cv) {
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {

            // Add CV title
            XWPFParagraph titlePara = doc.createParagraph();
            titlePara.createRun().setText("CV: " + cv.getTitle());

            // Add summary
            XWPFParagraph summaryPara = doc.createParagraph();
            summaryPara.createRun().setText("Summary: " + cv.getSummary());

            // Add Education section
            XWPFParagraph eduTitlePara = doc.createParagraph();
            eduTitlePara.createRun().setText("Education:");
            if (cv.getEducations() != null) {
                for (Education edu : cv.getEducations()) {
                    XWPFParagraph eduPara = doc.createParagraph();
                    eduPara.createRun().setText("- " + edu.getDegree() + " at " + edu.getInstitution());
                }
            }

            // Add Experience section
            XWPFParagraph expTitlePara = doc.createParagraph();
            expTitlePara.createRun().setText("Experience:");
            if (cv.getExperiences() != null) {
                for (Experience exp : cv.getExperiences()) {
                    XWPFParagraph expPara = doc.createParagraph();
                    expPara.createRun().setText("- " + exp.getTitle() + " at " + exp.getOrganization());
                }
            }

            doc.write(byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Error generating DOCX", e);
        }
    }

    private byte[] generateJSON(Cv cv) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writeValueAsBytes(cv);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error generating JSON", e);
        }
    }
    /*
    public Cv importFromExternalSource(String source, String identifier, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Cv cv = cvRepository.findByUser(user)
                .orElse(new Cv());

        cv.setUser(user);

        // Importer depuis différentes sources
        switch (source.toLowerCase()) {
            case "researchgate":
                return importFromResearchGate(cv, identifier);
            case "hal":
                return importFromHAL(cv, identifier);
            case "orcid":
                return importFromORCID(cv, identifier);
            default:
                throw new IllegalArgumentException("Source non prise en charge");
        }
    }


    private Cv importFromResearchGate(Cv cv, String profileUrl) {
        // Utiliser ResearchGateConnector pour récupérer les données
        ResearchGateProfile profile = researchGateConnector.getProfile(profileUrl);

        // Mettre à jour les données du CV
        cv.setTitle(profile.getTitle());
        cv.setSummary(profile.getSummary());
        // Ajouter d'autres données...

        return cvRepository.save(cv);
    }

    private Cv importFromHAL(Cv cv, String identifier) {
        // Utiliser HALConnector pour récupérer les données
        HALProfile profile = halConnector.getProfile(identifier);

        // Mettre à jour les données du CV
        cv.setTitle(profile.getTitle());
        cv.setSummary(profile.getSummary());
        // Ajouter d'autres données...

        return cvRepository.save(cv);
    }

    private Cv importFromORCID(Cv cv, String orcidId) {
        // Utiliser ORCIDConnector pour récupérer les données
        ORCIDProfile profile = orcidConnector.getProfile(orcidId);

        // Mettre à jour les données du CV
        cv.setTitle(profile.getTitle());
        cv.setSummary(profile.getSummary());
        // Ajouter d'autres données...

        return cvRepository.save(cv);
    }
*/
}