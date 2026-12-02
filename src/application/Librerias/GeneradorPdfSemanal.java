package application.Librerias;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

import application.controller.CPrincipal;
import application.modelo.Apartado;

public final class GeneradorPdfSemanal {

    private static final Color AZUL_UAT = new Color(11, 42, 91);
    private static final Color ORO_UAT = new Color(242, 181, 27);
    private static final Color GRIS_FONDO = new Color(244, 246, 250);
    private static final Color GRIS_FILA_PAR = new Color(248, 250, 252);
    private static final Color GRIS_BORDE = new Color(226, 232, 240);
    private static final Color TEXTO_OSCURO = new Color(15, 23, 42);
    private static final Color TEXTO_SECUNDARIO = new Color(100, 116, 139);

    private static final Color VERDE_OK = new Color(22, 101, 52);
    private static final Color NARANJA_AVISO = new Color(154, 52, 18);
    private static final Color ROJO_CANC = new Color(153, 27, 27);

    private static final Font F_INSTITUCION = new Font(Font.HELVETICA, 9, Font.BOLD, ORO_UAT);
    private static final Font F_TITULO = new Font(Font.HELVETICA, 15, Font.BOLD, Color.WHITE);
    private static final Font F_SUBTITULO_HEADER = new Font(Font.HELVETICA, 9.5f, Font.NORMAL, new Color(213, 222, 240));
    private static final Font F_SECCION = new Font(Font.HELVETICA, 11, Font.BOLD, AZUL_UAT);
    private static final Font F_KPI_ETQ = new Font(Font.HELVETICA, 7.5f, Font.BOLD, TEXTO_SECUNDARIO);
    private static final Font F_KPI_VAL = new Font(Font.HELVETICA, 14, Font.BOLD, AZUL_UAT);
    private static final Font F_TH = new Font(Font.HELVETICA, 8.5f, Font.BOLD, Color.WHITE);
    private static final Font F_TD = new Font(Font.HELVETICA, 8, Font.NORMAL, TEXTO_OSCURO);
    private static final Font F_TD_BOLD = new Font(Font.HELVETICA, 8.5f, Font.BOLD, AZUL_UAT);
    private static final Font F_PIE = new Font(Font.HELVETICA, 8, Font.NORMAL, TEXTO_SECUNDARIO);

    private static final Locale ES_MX = Locale.forLanguageTag("es-MX");
    private static final DateTimeFormatter FMT_FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_GENERADO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private GeneradorPdfSemanal() { }

    public static void generar(
            File destino,
            String nombreEdificio,
            LocalDate desde,
            LocalDate hasta,
            List<Apartado> apartadosPeriodo,
            List<CPrincipal.Reportes.FilaReporte> resumenLabs) throws IOException {

        Document doc = new Document(PageSize.LETTER.rotate(), 28, 28, 26, 36);
        try (FileOutputStream fos = new FileOutputStream(destino)) {
            PdfWriter writer = PdfWriter.getInstance(doc, fos);
            writer.setPageEvent(new PiePagina());
            doc.open();

            agregarEncabezado(doc, nombreEdificio, desde, hasta);
            agregarResumenKpi(doc, resumenLabs);
            agregarTablaRegistros(doc, apartadosPeriodo);
            agregarTablaResumenLabs(doc, resumenLabs);

            doc.close();
        } catch (DocumentException e) {
            throw new IOException("No se pudo generar el archivo PDF: " + e.getMessage(), e);
        }
    }

    private static void agregarEncabezado(Document doc, String nombreEdificio, LocalDate desde, LocalDate hasta)
            throws DocumentException {
        PdfPTable header = new PdfPTable(1);
        header.setWidthPercentage(100);
        header.setSpacingAfter(10);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(AZUL_UAT);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColorBottom(ORO_UAT);
        cell.setBorderWidthBottom(3f);
        cell.setPaddingTop(10);
        cell.setPaddingBottom(10);
        cell.setPaddingLeft(14);
        cell.setPaddingRight(14);

        Paragraph pInst = new Paragraph("UNIVERSIDAD AUTÓNOMA DE TAMAULIPAS · FACULTAD DE INGENIERÍA TAMPICO", F_INSTITUCION);
        pInst.setSpacingAfter(2);
        cell.addElement(pInst);

        Paragraph pTit = new Paragraph("Reporte Semanal de Registros de Laboratorios", F_TITULO);
        pTit.setSpacingAfter(4);
        cell.addElement(pTit);

        int numSemana = desde.get(WeekFields.ISO.weekOfWeekBasedYear());
        String rango = desde.format(FMT_FECHA_CORTA) + " al " + hasta.format(FMT_FECHA_CORTA);
        String meta = "Edificio: " + (nombreEdificio == null || nombreEdificio.isBlank() ? "General" : nombreEdificio)
                + "    |    Periodo: " + rango + " (Semana " + numSemana + ")"
                + "    |    Generado: " + LocalDateTime.now().format(FMT_GENERADO);
        cell.addElement(new Paragraph(meta, F_SUBTITULO_HEADER));

        header.addCell(cell);
        doc.add(header);
    }

    private static void agregarResumenKpi(Document doc, List<CPrincipal.Reportes.FilaReporte> resumenLabs)
            throws DocumentException {
        int totAp = 0, totHrs = 0, totAlum = 0, totNoAsist = 0, totCanc = 0;
        for (CPrincipal.Reportes.FilaReporte f : resumenLabs) {
            totAp += f.getApartados();
            totHrs += f.getHoras();
            totAlum += f.getAlumnos();
            totNoAsist += f.getNoAsistio();
            totCanc += f.getCancelados();
        }

        PdfPTable kpis = new PdfPTable(4);
        kpis.setWidthPercentage(100);
        kpis.setSpacingAfter(12);
        kpis.setWidths(new float[]{1f, 1f, 1f, 1f});

        kpis.addCell(celdaKpi("APARTADOS EFECTIVOS", String.valueOf(totAp), AZUL_UAT));
        kpis.addCell(celdaKpi("HORAS APARTADAS", totHrs + " h", ORO_UAT));
        kpis.addCell(celdaKpi("ALUMNOS ATENDIDOS", String.valueOf(totAlum), VERDE_OK));
        kpis.addCell(celdaKpi("NO ASISTIÓ / CANCELADOS", totNoAsist + " / " + totCanc, ROJO_CANC));

        doc.add(kpis);
    }

    private static PdfPCell celdaKpi(String etiqueta, String valor, Color bordeIzq) {
        PdfPCell c = new PdfPCell();
        c.setBackgroundColor(GRIS_FONDO);
        c.setBorder(Rectangle.BOX);
        c.setBorderColor(GRIS_BORDE);
        c.setBorderColorLeft(bordeIzq);
        c.setBorderWidthLeft(3f);
        c.setPadding(8);

        Paragraph pEtq = new Paragraph(etiqueta, F_KPI_ETQ);
        pEtq.setSpacingAfter(2);
        c.addElement(pEtq);
        c.addElement(new Paragraph(valor, F_KPI_VAL));
        return c;
    }

    private static void agregarTablaRegistros(Document doc, List<Apartado> apartadosPeriodo) throws DocumentException {
        Paragraph titulo = new Paragraph("1. Registros de apartados del periodo (" + apartadosPeriodo.size() + ")", F_SECCION);
        titulo.setSpacingAfter(6);
        doc.add(titulo);

        if (apartadosPeriodo.isEmpty()) {
            PdfPTable vacio = new PdfPTable(1);
            vacio.setWidthPercentage(100);
            vacio.setSpacingAfter(12);
            PdfPCell c = new PdfPCell(new Phrase("No se encontraron registros de apartados en este periodo.", F_TD));
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            c.setPadding(12);
            c.setBackgroundColor(GRIS_FILA_PAR);
            c.setBorderColor(GRIS_BORDE);
            vacio.addCell(c);
            doc.add(vacio);
            return;
        }

        List<Apartado> ordenados = apartadosPeriodo.stream()
                .sorted(Comparator.comparing(Apartado::getFecha, Comparator.nullsLast(String::compareTo))
                        .thenComparingInt(Apartado::getHoraInicio)
                        .thenComparing(Apartado::getNombreLab, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList();

        PdfPTable tabla = new PdfPTable(10);
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);
        tabla.setSpacingAfter(14);
        tabla.setWidths(new float[]{0.85f, 0.95f, 1.05f, 1.75f, 1.55f, 1.55f, 0.65f, 0.6f, 0.95f, 1.6f});

        String[] cols = {"Folio", "Fecha", "Horario", "Laboratorio", "Docente", "Materia", "Grupo", "Alum.", "Estado", "Observaciones"};
        for (String col : cols) {
            tabla.addCell(celdaEncabezado(col));
        }

        for (int i = 0; i < ordenados.size(); i++) {
            Apartado a = ordenados.get(i);
            Color fondo = (i % 2 == 1) ? GRIS_FILA_PAR : Color.WHITE;

            LocalDate f = Util.parsearFecha(a.getFecha());
            String fechaTxt = (f != null) ? f.format(FMT_FECHA_CORTA) : Util.textoSeguro(a.getFecha());

            String obs = combinarObs(a.getMotivo(), a.getAnotacion());

            tabla.addCell(celdaDato(Util.textoSeguro(a.getFolio()), fondo, Element.ALIGN_LEFT, F_TD));
            tabla.addCell(celdaDato(fechaTxt, fondo, Element.ALIGN_CENTER, F_TD));
            tabla.addCell(celdaDato(a.getHorario(), fondo, Element.ALIGN_CENTER, F_TD));
            tabla.addCell(celdaDato(Util.textoSeguro(a.getNombreLab()), fondo, Element.ALIGN_LEFT, F_TD));
            tabla.addCell(celdaDato(Util.textoSeguro(a.getNombreMaestro()), fondo, Element.ALIGN_LEFT, F_TD));
            tabla.addCell(celdaDato(Util.textoSeguro(a.getMateria()), fondo, Element.ALIGN_LEFT, F_TD));
            tabla.addCell(celdaDato(Util.textoSeguro(a.getGrupo()), fondo, Element.ALIGN_CENTER, F_TD));
            tabla.addCell(celdaDato(String.valueOf(a.getAlumnos()), fondo, Element.ALIGN_CENTER, F_TD));
            tabla.addCell(celdaDato(Util.textoSeguro(a.getEstado()), fondo, Element.ALIGN_CENTER, fuenteEstado(a.getEstado())));
            tabla.addCell(celdaDato(obs, fondo, Element.ALIGN_LEFT, F_TD));
        }

        doc.add(tabla);
    }

    private static void agregarTablaResumenLabs(Document doc, List<CPrincipal.Reportes.FilaReporte> resumenLabs)
            throws DocumentException {
        Paragraph titulo = new Paragraph("2. Resumen de uso por laboratorio", F_SECCION);
        titulo.setSpacingAfter(6);
        doc.add(titulo);

        PdfPTable tabla = new PdfPTable(6);
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);
        tabla.setWidths(new float[]{2.8f, 1f, 1f, 1f, 1f, 1f});

        String[] cols = {"Laboratorio", "Apartados", "Horas", "Alumnos", "No asistió", "Cancelados"};
        for (String col : cols) {
            tabla.addCell(celdaEncabezado(col));
        }

        int totAp = 0, totHrs = 0, totAlum = 0, totNoAsist = 0, totCanc = 0;
        for (int i = 0; i < resumenLabs.size(); i++) {
            CPrincipal.Reportes.FilaReporte r = resumenLabs.get(i);
            Color fondo = (i % 2 == 1) ? GRIS_FILA_PAR : Color.WHITE;

            tabla.addCell(celdaDato(Util.textoSeguro(r.getNombre()), fondo, Element.ALIGN_LEFT, F_TD));
            tabla.addCell(celdaDato(String.valueOf(r.getApartados()), fondo, Element.ALIGN_CENTER, F_TD));
            tabla.addCell(celdaDato(String.valueOf(r.getHoras()), fondo, Element.ALIGN_CENTER, F_TD));
            tabla.addCell(celdaDato(String.valueOf(r.getAlumnos()), fondo, Element.ALIGN_CENTER, F_TD));
            tabla.addCell(celdaDato(String.valueOf(r.getNoAsistio()), fondo, Element.ALIGN_CENTER, F_TD));
            tabla.addCell(celdaDato(String.valueOf(r.getCancelados()), fondo, Element.ALIGN_CENTER, F_TD));

            totAp += r.getApartados();
            totHrs += r.getHoras();
            totAlum += r.getAlumnos();
            totNoAsist += r.getNoAsistio();
            totCanc += r.getCancelados();
        }

        tabla.addCell(celdaDato("TOTAL", GRIS_FONDO, Element.ALIGN_LEFT, F_TD_BOLD));
        tabla.addCell(celdaDato(String.valueOf(totAp), GRIS_FONDO, Element.ALIGN_CENTER, F_TD_BOLD));
        tabla.addCell(celdaDato(String.valueOf(totHrs), GRIS_FONDO, Element.ALIGN_CENTER, F_TD_BOLD));
        tabla.addCell(celdaDato(String.valueOf(totAlum), GRIS_FONDO, Element.ALIGN_CENTER, F_TD_BOLD));
        tabla.addCell(celdaDato(String.valueOf(totNoAsist), GRIS_FONDO, Element.ALIGN_CENTER, F_TD_BOLD));
        tabla.addCell(celdaDato(String.valueOf(totCanc), GRIS_FONDO, Element.ALIGN_CENTER, F_TD_BOLD));

        doc.add(tabla);
    }

    private static PdfPCell celdaEncabezado(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, F_TH));
        c.setBackgroundColor(AZUL_UAT);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPaddingTop(6);
        c.setPaddingBottom(6);
        c.setPaddingLeft(4);
        c.setPaddingRight(4);
        c.setBorderColor(AZUL_UAT);
        return c;
    }

    private static PdfPCell celdaDato(String texto, Color fondo, int alineacion, Font fuente) {
        PdfPCell c = new PdfPCell(new Phrase(texto == null ? "" : texto, fuente));
        c.setBackgroundColor(fondo);
        c.setHorizontalAlignment(alineacion);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPaddingTop(5);
        c.setPaddingBottom(5);
        c.setPaddingLeft(5);
        c.setPaddingRight(5);
        c.setBorderColor(GRIS_BORDE);
        return c;
    }

    private static Font fuenteEstado(String estado) {
        if ("Confirmado".equalsIgnoreCase(estado)) {
            return new Font(Font.HELVETICA, 8, Font.BOLD, VERDE_OK);
        } else if ("Realizado".equalsIgnoreCase(estado)) {
            return new Font(Font.HELVETICA, 8, Font.BOLD, AZUL_UAT);
        } else if ("No asistió".equalsIgnoreCase(estado)) {
            return new Font(Font.HELVETICA, 8, Font.BOLD, NARANJA_AVISO);
        } else {
            return new Font(Font.HELVETICA, 8, Font.BOLD, ROJO_CANC);
        }
    }

    private static String combinarObs(String motivo, String anotacion) {
        String m = Util.textoSeguro(motivo);
        String a = Util.textoSeguro(anotacion);
        if (m.isEmpty()) return a;
        if (a.isEmpty()) return m;
        return m + " | Nota: " + a;
    }

    private static class PiePagina extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            float y = document.bottom() - 16;
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("Sistema de Apartado de Laboratorios · Facultad de Ingeniería Tampico (UAT)", F_PIE),
                    document.left(), y, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                    new Phrase("Página " + writer.getPageNumber(), F_PIE),
                    document.right(), y, 0);
        }
    }
}
