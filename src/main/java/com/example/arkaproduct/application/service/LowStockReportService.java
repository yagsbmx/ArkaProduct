package com.example.arkaproduct.application.service;

import com.example.arkaproduct.config.InventoryProperties;
import com.example.arkaproduct.infraestructure.persistence.entity.ProductEntity;
import com.example.arkaproduct.infraestructure.persistence.repository.ProductJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LowStockReportService {

    private final ProductJpaRepository productRepo;
    private final InventoryProperties props;

    public File generateCsv(LocalDate date) throws Exception {
        List<ProductEntity> low = productRepo.findByStockLessThanEqual(props.getLowStockThreshold());
        File dir = new File(props.getReportsDir());
        dir.mkdirs();
        File out = new File(dir, "low-stock-" + date + ".csv");
        StringBuilder sb = new StringBuilder("id,name,stock,threshold,category,price\n");
        for (ProductEntity p : low) {
            sb.append(p.getId()).append(',')
              .append(escape(p.getName())).append(',')
              .append(p.getStock()).append(',')
              .append(props.getLowStockThreshold()).append(',')
              .append(p.getCategory() != null ? escape(p.getCategory().getName()) : "").append(',')
              .append(p.getPrice()).append('\n');
        }
        java.nio.file.Files.write(out.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
        return out;
    }

    public File generatePdf(LocalDate date) throws Exception {
        List<ProductEntity> low = productRepo.findByStockLessThanEqual(props.getLowStockThreshold());
        File dir = new File(props.getReportsDir());
        dir.mkdirs();
        File out = new File(dir, "low-stock-" + date + ".pdf");

        try (PDDocument pdf = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            pdf.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(pdf, page)) {
                float margin = 50f;
                float y = page.getMediaBox().getHeight() - margin;

                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
                cs.newLineAtOffset(margin, y);
                cs.showText("Reporte de Bajo Stock - " + date);
                cs.endText();

                y -= 24;

                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                cs.newLineAtOffset(margin, y);
                cs.showText("Umbral: " + props.getLowStockThreshold());
                cs.endText();

                y -= 20;

                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 11);
                cs.newLineAtOffset(margin, y);
                cs.showText(String.format("%-6s %-28s %-8s %-18s %-10s", "ID", "Nombre", "Stock", "Categoría", "Precio"));
                cs.endText();

                y -= 16;

                for (ProductEntity p : low) {
                    String cat = p.getCategory() != null ? p.getCategory().getName() : "";
                    cs.beginText();
                    cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                    cs.newLineAtOffset(margin, y);
                    cs.showText(String.format("%-6s %-28s %-8s %-18s %-10s",
                            String.valueOf(p.getId()),
                            safe(p.getName(), 26),
                            String.valueOf(p.getStock()),
                            safe(cat, 16),
                            String.valueOf(p.getPrice())));
                    cs.endText();
                    y -= 14;
                }
            }
            pdf.save(out);
        }
        return out;
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\"", "\"\"");
    }

    private String safe(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1);
    }
}
