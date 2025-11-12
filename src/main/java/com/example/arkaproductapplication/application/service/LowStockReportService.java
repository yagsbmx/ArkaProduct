package com.example.arkaproductapplication.application.service;

import com.example.arkaproductapplication.config.InventoryProperties;
import com.example.arkaproductapplication.domain.enums.ProductStatus;
import com.example.arkaproductapplication.infraestructure.persistence.entity.ProductEntity;
import com.example.arkaproductapplication.infraestructure.persistence.repository.ProductJpaRepository;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LowStockReportService {

    private final ProductJpaRepository productRepo;
    private final InventoryProperties props;

    public File generateCsv(LocalDate date) throws Exception {
        List<ProductEntity> low = findLowStock();
        File dir = new File(props.getReportsDir());
        dir.mkdirs();
        File out = new File(dir, "low-stock-" + date + ".csv");

        StringBuilder sb = new StringBuilder();
        sb.append("id,name,stock,threshold,category,price\n");
        for (ProductEntity p : low) {
            sb.append(q(p.getId()))
              .append(',').append(q(p.getName()))
              .append(',').append(q(p.getStock()))
              .append(',').append(q(props.getLowStockThreshold()))
              .append(',').append(q(p.getCategory() != null ? p.getCategory().getName() : ""))
              .append(',').append(q(p.getPrice() != null ? p.getPrice().toPlainString() : ""))
              .append('\n');
        }
        Files.write(out.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return out;
    }

    public byte[] generateCsvBytes(LocalDate date) throws Exception {
        File f = generateCsv(date);
        return Files.readAllBytes(f.toPath());
    }

    public File generatePdf(LocalDate date) throws Exception {
        List<ProductEntity> low = findLowStock();
        File dir = new File(props.getReportsDir());
        dir.mkdirs();
        File out = new File(dir, "low-stock-" + date + ".pdf");

        try (PDDocument pdf = new PDDocument()) {
            // ✅ Compatible con PDFBox 2.x (sin usar rotate)
            PDRectangle pageSize = new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
            float margin = 36f;
            float leading = 14f;

            PDPage page = new PDPage(pageSize);
            pdf.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(pdf, page)) {
                float y = pageSize.getHeight() - margin;

                y = drawTitle(cs, margin, y, "Reporte de Bajo Stock - " + date);
                y = drawSub(cs, margin, y, "Umbral: " + props.getLowStockThreshold());
                y = drawHeader(cs, margin, y);

                for (ProductEntity p : low) {
                    if (y < margin + 40f) {
                        cs.endText();
                        cs.close();

                        page = new PDPage(pageSize);
                        pdf.addPage(page);
                        try (PDPageContentStream cs2 = new PDPageContentStream(pdf, page)) {
                            y = pageSize.getHeight() - margin;
                            y = drawHeader(cs2, margin, y);
                            y = drawRow(cs2, margin, y, p, leading);
                        }
                        continue;
                    }
                    y = drawRow(cs, margin, y, p, leading);
                }
            }
            pdf.save(out);
        }
        return out;
    }

    public byte[] generatePdfBytes(LocalDate date) throws Exception {
        File f = generatePdf(date);
        return Files.readAllBytes(f.toPath());
    }

    private List<ProductEntity> findLowStock() {
        int th = props.getLowStockThreshold();
        List<ProductEntity> list = productRepo.findByStockLessThanEqualAndProductStatus(th, ProductStatus.ACTIVE);
        return list.stream().sorted(Comparator.comparing(ProductEntity::getId)).toList();
    }

    private static String q(Object v) {
        String s = v == null ? "" : String.valueOf(v);
        String esc = s.replace("\"", "\"\"");
        return "\"" + esc + "\"";
    }

    private static float drawTitle(PDPageContentStream cs, float x, float y, String text) throws Exception {
        cs.beginText();
        cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
        return y - 24f;
    }

    private static float drawSub(PDPageContentStream cs, float x, float y, String text) throws Exception {
        cs.beginText();
        cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
        return y - 18f;
    }

    private static float drawHeader(PDPageContentStream cs, float x, float y) throws Exception {
        cs.beginText();
        cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 11);
        cs.newLineAtOffset(x, y);
        cs.showText(String.format("%-6s %-32s %-8s %-22s %-14s", "ID", "Nombre", "Stock", "Categoría", "Precio"));
        cs.endText();
        return y - 16f;
    }

    private static float drawRow(PDPageContentStream cs, float x, float y, ProductEntity p, float leading) throws Exception {
        String cat = p.getCategory() != null ? p.getCategory().getName() : "";
        String price = p.getPrice() != null ? p.getPrice().toPlainString() : "";
        cs.beginText();
        cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
        cs.newLineAtOffset(x, y);
        cs.showText(String.format("%-6s %-32s %-8s %-22s %-14s",
                String.valueOf(p.getId()),
                cut(p.getName(), 30),
                String.valueOf(p.getStock()),
                cut(cat, 20),
                cut(price, 12)));
        cs.endText();
        return y - leading;
    }

    private static String cut(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1);
    }
}
