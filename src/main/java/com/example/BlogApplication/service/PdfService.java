package com.example.BlogApplication.service;

import com.example.BlogApplication.entity.Blog;
import com.example.BlogApplication.entity.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class PdfService {
    private static final Logger logger = LoggerFactory.getLogger(PdfService.class);
    private final FileStorageService fileStorageService;
    public byte[] generateBlogPdf(Blog blog){
        ByteArrayOutputStream byteArrayOutputStream =new ByteArrayOutputStream();
        byte[] image = null;
        PDImageXObject imageXObject = null;
        if(blog.getCoverImagePath()!=null && !blog.getCoverImagePath().isBlank()){
            image = fileStorageService.retrieveImage(blog.getCoverImagePath());
        }
        try (PDDocument pdDocument = new PDDocument()){
            PDPage page = new PDPage(PDRectangle.A4);
            pdDocument.addPage(page);
            PDType1Font titleFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font detailFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE);
            PDType1Font bodyFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            if (image != null) {
                imageXObject = PDImageXObject.createFromByteArray(
                        pdDocument, image, blog.getTitle()
                );
            }
            float margin = 50 ;
            float yPosition= page.getMediaBox().getHeight()-margin;
            float usableWidth = page.getMediaBox().getWidth()-(2*margin);
            PDPageContentStream contentStream = new PDPageContentStream(pdDocument,page);
            try{
                contentStream.beginText();
                contentStream.setFont(titleFont,20);
                contentStream.newLineAtOffset(margin,yPosition);
                contentStream.showText(blog.getTitle() !=null? blog.getTitle() : "Untitled");
                contentStream.newLineAtOffset(0,-25);
                contentStream.setFont(detailFont,11);
                contentStream.showText(blog.getUser() !=null? "Author: "+ blog.getUser().getName(): "No Author");
                contentStream.newLineAtOffset(0,-15);
                contentStream.showText(blog.getCategory()!= null? "Category: "+blog.getCategory().getName():"No Category");
                contentStream.newLineAtOffset(0,-15);
                String tagsName = blog.getTags().stream().map(Tag::getName).collect(Collectors.joining(", "));
                if (tagsName.isBlank()) {
                    tagsName = "No Tags";
                }
                contentStream.showText("Tag: "+tagsName);
                contentStream.newLineAtOffset(0,-15);
                contentStream.showText(blog.getCreatedAt() != null ? "Published: "+ blog.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "Not Published");
                contentStream.endText();
                yPosition -= 125;

                if (imageXObject != null) {
                    float imageHeight = (imageXObject.getHeight() / (float) imageXObject.getWidth()) * usableWidth;
                    contentStream.drawImage(imageXObject, margin, yPosition - imageHeight, usableWidth, imageHeight);
                    yPosition -= imageHeight;
                }
                yPosition -= 25;

                List<String> lines = wrapText(blog.getContent(),bodyFont,12,usableWidth);
                contentStream.beginText();
                contentStream.setFont(bodyFont,12);
                contentStream.setLeading(14f);
                contentStream.newLineAtOffset(margin,yPosition);
                for (String line : lines){
                    if(yPosition<margin){
                        contentStream.endText();
                        contentStream.close();

                        page= new PDPage(PDRectangle.A4);
                        pdDocument.addPage(page);
                        contentStream = new PDPageContentStream(pdDocument,page);
                        yPosition = page.getMediaBox().getHeight() - margin;
                        contentStream.beginText();
                        contentStream.setFont(bodyFont,12);
                        contentStream.setLeading(14f);
                        contentStream.newLineAtOffset(margin,yPosition);
                    }
                    contentStream.showText(line);
                    contentStream.newLine();
                    yPosition-=14;
            }
                contentStream.endText();
            }
            finally {
                contentStream.close();
            }

            pdDocument.save(byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();


        } catch (IOException e) {
            logger.error("Failed to generate PDF of blog={}",blog.getTitle(), e);
            throw new RuntimeException("Failed to generate PDF " ,e);
            }
        }

    private List<String> wrapText (String blog, PDFont font,float fontSize, float maxWidth) throws IOException {
        List<String> list = new ArrayList<>();
        if(blog==null|| blog.isEmpty()){
            return list;
        }
        String[] words =blog.split("\\s+");
        StringBuilder stringBuilder = new StringBuilder();
        for(String word : words){
            String testLine = stringBuilder.isEmpty() ?word :stringBuilder + " " + word;
            float width = font.getStringWidth(testLine)/1000 * fontSize;
            if (width > maxWidth) {
                if(!stringBuilder.isEmpty()){
                list.add(stringBuilder.toString());
                }
                stringBuilder = new StringBuilder(word);
            } else {
                stringBuilder = new StringBuilder(testLine);
            }
        }
        if (!stringBuilder.isEmpty()) {
            list.add(stringBuilder.toString());
        }
        return list;
        }


    }


